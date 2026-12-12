# Architektúra és folyamatok

## Rendszer

A Quiz alkalmazás Angular 22 kliensből, Spring Boot 4.2.0 REST API-ból és PostgreSQL 16 adatbázisból áll. Az Angular a HTTP API-n keresztül kommunikál; a backend JPA entitásokban tárolja a kvízeket, kérdéseket, válaszokat és próbálkozásokat. A feladatok és pontozás jelenleg szinkron, egy adatbázis-tranzakcióban történik; külön worker vagy üzenetsor ehhez az egyfelhasználós terheléshez nem indokolt.

A kiegészítő feldolgozás nem puszta CRUD: a kérdések és válaszlehetőségek összekeverése, az egy-/többválasztós és szöveges válaszok ellenőrzése, a próbálkozás állapotának (folyamatban/befejezve) kezelése, a pontszámítás és a legjobb eredményekből képzett ranglista adja az üzleti logikát.

```text
Browser (Angular) ── HTTP + JWT ──> Spring Boot REST API ── JPA ──> PostgreSQL
                                             ├── Actuator / Prometheus metrikák
                                             └── JSON konzolnaplók + X-Request-Id
Prometheus ── scrape ──> /actuator/prometheus
Grafana ── PromQL ──> Prometheus
```

Helyi futtatáskor a Docker Compose adja az API-t és PostgreSQL-t, az Angular fejlesztői szerver külön is indítható. A Compose az egész rendszert is indítja konténerekből. Az alkalmazás route-onként tölti be a standalone Angular komponenseket, így a profil Chart.js függősége nem terheli az induló csomagot.

## Felhasználói és helyreállítási folyamatok

1. **Kitöltés és pontozás:** játékos regisztrál/bejelentkezik, megnyit egy kvízt, a szerver folytatja vagy létrehozza a próbálkozást, véletlen sorrendű kérdéseket ad vissza, minden választ ellenőriz és tartósan ment. Befejezéskor a pontszám és a ranglista kiszámítható.
2. **Kvíz összeállítása:** admin bejelentkezik, kvízt hoz létre, kérdéseket és válaszokat ad hozzá. Az API ellenőrzi a kérdéstípus feltételeit (például az egyválasztós kérdéshez pontosan egy helyes válasz tartozik), hibás bemenetre 4xx választ ad.
3. **Adatbázis-kiesés:** a health endpoint/Compose healthcheck jelzi az adatbázis elérhetetlenségét; az API nem tekinti sikeresnek a mentést. Az operátor ellenőrzi a konténer és a napló állapotát, helyreállítja a PostgreSQL-t, majd ellenőrzi az egészségi állapotot és egy olvasási/írási folyamatot. A helyi stop/start gyakorlatban egy tesztsor adatbázisban maradása és az API helyreállása igazolt; a teljes felhasználói kvízkitöltés, pontozás és ranglista-olvasás kiesés utáni ellenőrzése még nyitott. Részletek: [helyreállítási útmutató](recovery.md).

## API és megfigyelhetőség

- UI: `http://localhost:4200`; API: `http://localhost:8080/api`.
- Health: `/actuator/health`; Prometheus metrikák: `/actuator/prometheus` (csak ezek a management endpointok vannak kiexponálva).
- JSON logok stdout-ra kerülnek; a szerver által generált `X-Request-Id` válaszfejléc azonosítja ugyanassa kéréshez tartozó naplóbejegyzéseket.
- A Grafana dashboard legfontosabb paneljei HTTP kérésszám, sikeres kérések aránya, p95 késleltetés és JVM heap.

## Környezetek és konfiguráció

Ugyanaz a deklaratív Compose leíró használható lokális, staging és production környezetben, eltérő `.env` fájllal, Compose projektazonosítóval és külön névterű volume-okkal. Így a szolgáltatások és adatok elkülönülnek anélkül, hogy külön konfigurációs fájlok sodródnának el. A környezeti változók és titkok szabályait a README tartalmazza.

## SLI/SLO javaslat

Kis forgalmú tanulmányi rendszerhez, 30 napos gördülő ablakon:

- **Elérhetőség SLI:** sikeres (nem 5xx) HTTP válaszok / összes HTTP kérés; **SLO:** legalább 99%.
- **Késleltetés SLI:** HTTP kérés p95 késleltetése; **SLO:** 95% legyen 500 ms alatt.
- **Adatbázis SLI:** Spring health `UP` percek aránya; **SLO:** legalább 99%.

A lekérdezések a `Quiz application overview` dashboardon láthatók; alacsony forgalomnál a százalékos SLI-k statisztikailag zajosak, ezért ezeket célként, nem garantált rendelkezésreállásként kell kezelni.
