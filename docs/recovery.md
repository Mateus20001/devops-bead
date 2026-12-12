# Helyi helyreállítási eljárás

> **Bizonyíték státusza:** 2026-12-12-én a helyi PostgreSQL stop/start gyakorlat során API-n keresztül végigvittem egy kvízkitöltést, majd az adatbázis újraindítása után ellenőriztem a kvíz és a pontszám megmaradását. Ez API-ellenőrzés, nem böngészős UI-próba.

## PostgreSQL szolgáltatás kiesése

1. Állítsd le az adatbázist, majd figyeld meg a health állapotát:

   ```powershell
   docker compose stop db
   docker compose ps
   curl.exe -i http://localhost:8080/actuator/health
   ```

2. Nézd meg az API és adatbázis naplóit; a kérésazonosítót a kliens válaszfejléce (`X-Request-Id`) és a JSON napló `requestId` mezője köti össze:

   ```powershell
   docker compose logs --tail 100 backend db
   ```

   DB-hiba esetén ne ismételgesd automatikusan a választ beküldő kérést: a kitöltés műveleteinek idempotenciáját az API nem garantálja.

3. Indítsd újra az adatbázist, majd várd meg a healthcheck sikerét:

   ```powershell
   docker compose start db
   docker compose ps
   curl.exe -fsS http://localhost:8080/actuator/health
   ```

4. Ellenőrizd a kvízlista betöltését, a válasz mentését, a befejezést és a ranglistát. API-ellenőrzésnél a következő útvonalakon végezhető el: `GET /api/quizzes`, `GET /api/quizzes/{id}/play`, `POST /api/quizzes/attempt/{attemptId}/validate`, `POST /api/quizzes/attempt/{attemptId}/finish`, `GET /api/quizzes/{id}/leaderboard`. Nézd meg a `docker compose logs backend` kimenetét és az új `requestId`-t.

5. Ha a volume adatsérült, először állítsd le a szolgáltatásokat és készíts volume-szintű biztonsági másolatot a helyi Docker-adatokból, majd az intézményi/üzemeltetési mentésből állítsd vissza. A `docker compose down -v` törli az adatbázis állapotát, ezért adatmegőrzési célra **ne** használd.

## Verziófrissítés és visszaállítás

1. Kiadáskor a CI által készített `vX.Y.Z` és commit SHA címkéjű image-ek közül rögzítsd a telepíteni kívánt SHA-t az adott környezet `.env` fájljában (`APP_IMAGE_TAG`).
2. `docker compose pull` után `docker compose up -d` frissít; a `docker compose ps`, `/actuator/health`, a dashboard és egy kvízkitöltés alapján ellenőrizd.
3. Hiba esetén állítsd vissza az előző, ismert jó `APP_IMAGE_TAG` értéket, majd futtasd újra a `docker compose pull` és `docker compose up -d` parancsokat.
4. A jelenlegi Hibernate `ddl-auto=update` beállítás nem biztosít adatbázis-séma rollbacket. Séma-visszafelé inkompatibilis változás előtt külön mentés szükséges; production migrációhoz verziózott Flyway migrációkra kell áttérni.

Ez az eljárás deklaratív és reprodukálható. Külön helyi Compose-projektben egy korábbi, működő backend-artifactról az aktuális image-re váltottam, majd visszaállítottam az előző artifactot; mindkét változat health állapota `UP` lett, a tesztsor megmaradt. Ez a helyi image-csere próbája, nem GitHub/GHCR release vagy staging/production telepítés; távoli célkörnyezet nincs beállítva.

## Helyi PostgreSQL kiesési gyakorlat

2026-12-12-én az elkülönített `quiz-verify` Compose-projektben egy ideiglenes felhasználóval API-n keresztül létrehoztam egy kvízt, hozzáadtam egy egyválasztós kérdést, elindítottam a próbálkozást, helyes választ mentettem, majd befejeztem a kitöltést. A befejezés `1/1` pontot és egy ranglista-bejegyzést adott (`topScore=1`).

Ezután leállítottam a PostgreSQL-t. Az `/actuator/health` kérés `curl --max-time 10` mellett 28-as curl kilépési kóddal és HTTP `000`-val időtúllépett; nem kaptam DOWN JSON választ. Az adatbázis újraindítása után a konténer healthcheckje `healthy`, az API health `UP` lett. API-n keresztül újra lekérdeztem a kvízt és a ranglistát: a kvíz címe megmaradt, a felhasználó `topScore=1` eredménye visszaolvasható volt. A kvízt és a hozzá tartozó próbálkozást az ellenőrzés után töröltem. Ez API-ellenőrzés volt, böngészős UI-teszt nem történt. A backend integrációs teszt emellett a Quiz mentését és külön repository-tranzakcióból történő visszaolvasását ellenőrzi.

Ellenőrzési parancsok:

```powershell
docker compose stop db
curl.exe --max-time 10 -i http://localhost:8080/actuator/health
docker compose start db
curl.exe --max-time 10 -i http://localhost:8080/actuator/health
docker compose ps
```

Ez a gyakorlat a szolgáltatás újraindulása mellett az API-n mentett kvíz, próbálkozás és pontszám adatmegőrzését is igazolja; a böngészős UI-folyamatot nem ellenőriztem. A gyakorlat után az elkülönített ellenőrző Compose-projekteket, azok ideiglenes volume-jait és a Trivy cache-t eltávolítottam.
