# CI és ellenőrzési bizonyítékok

## Automatizált ellenőrzések

`.github/workflows/ci.yml` minden push és pull request esetén:

- Java 23 + PostgreSQL 16 mellett `mvn verify` (JUnit egységtesztek és Spring kontextus/integrációs teszt);
- Angular production build és Karma tesztek ChromeHeadless módban;
- Maven CycloneDX és npm CycloneDX SBOM generálás;
- Trivy dependency, misconfiguration és secret vizsgálat; HIGH/CRITICAL találat blokkolja a pipeline-t;
- a build, SBOM és Trivy SARIF artifact feltöltése.

Az első helyi ellenőrzés során a `mvn verify` 7 teszttel (4 service unit + 3 Spring/API teszt) sikeres volt PostgreSQL 16-tal; az Angular teszt 18/18 sikeres, a production build elkészült (548.84 kB induló csomag, a 1 MB-os hibaküszöb alatt). A Java SBOM helye `backend/target/classes/META-INF/sbom/application.cdx.json`; az npm CycloneDX SBOM `frontend.cdx.json` néven keletkezik.

`.github/workflows/release.yml` `v*` git tagre SHA-val és verzióval címkézett GHCR image-eket publikál, build SBOM attestációkkal. A Compose környezet `APP_IMAGE_TAG`-gel rögzíti a kiadást.

## Futási eredmények

**Első CI futás még nincs rögzítve.** A beadás előtt pusholj egy branch-et, várd meg a CI futást, majd cseréld le ezt a blokkot a konkrét GitHub Actions run URL-re, a commit SHA-ra, a teszteredményre, a scan eredményére és az artifact nevekre. Ne állítsd be teljesítettnek, amíg a workflow nem futott végig sikeresen. A ChromeHeadless és a security scan esetleges környezeti/függőségi hibáit javítani kell, nem elrejteni.

## Helyi ellenőrzés

```powershell
Set-Location backend
mvn verify
Set-Location ..\frontend
npm ci
npx ng test --watch=false --browsers=ChromeHeadless
npx ng build --configuration=production
```

Backend integrációs teszthez futó PostgreSQL és a README-ben megadott környezeti változók szükségesek.

## Aktuális helyi ellenőrzés

2026-12-12-én az Angular 18-ról Angular 22-re végrehajtott migráció után a frontend teszt 18/18 sikeres, a production build elkészült 501.37 kB induló csomaggal (500 kB figyelmeztetési budget fölött 1.37 kB-tal, 1 MB hibaküszöb alatt). A build új `@angular/build` alkalmazás-buildert használ. A futtatáshoz Node.js 22.22.3 vagy újabb 22.x szükséges.

Az `npm audit` 7 MODERATE és 0 HIGH/CRITICAL találatot jelzett; a production függőségek auditja 0 találatot adott. Ez az eredmény a korábbi Angular 18-as állapotban talált 98 sérülékenység után, kompatibilis függőségfrissítést és Angular főverzió-migrációt követően készült. A Trivy GitHub Actions futás továbbra sincs távolról igazolva; a helyi npm audit nem helyettesíti a Trivy eredményt.

A Spring Boot 4.2.0-ra történő backend frissítés után a helyi `mvn verify` PostgreSQL 16 mellett 8/8 teszttel sikeres; a teszt a kvíz mentését és másik repository-tranzakcióból történő visszaolvasását is ellenőrzi. A Maven CycloneDX SBOM 120, a generált frontend CycloneDX SBOM 442 komponenst tartalmaz. Azonos Trivy 0.77.0 CI-konfigurációval végzett helyi projektvizsgálat 0 HIGH/CRITICAL függőségi találatot és 0 HIGH/CRITICAL Dockerfile misconfiguration találatot jelzett.

Az elkülönített `quiz-verify` és `quiz-production-check` Compose-projektek külön PostgreSQL volume-ot és hálózatot kaptak; az egyik adatbázisba írt marker a másikban nem jelent meg. Egy korábbi, helyben ellenőrzött backend-artifact → aktuális backend image váltás, majd rollback során mindkét konténer health állapota `UP` volt és a tesztadat megmaradt. Ez helyi Compose-próba, nem távoli release vagy production telepítés.

A `docker compose config -q` és backend image build sikerült; az API health HTTP 200, a frontend HTTP 200, az auth nélküli API-proxy HTTP 401 választ adott. A Prometheus `quiz-backend` target `up` volt, az SLI- és p95-hisztogram lekérdezések élő forgalommal adatot adtak. A [Grafana dashboard képernyőképe](grafana-dashboard.png) rögzíti a request rate, sikeres kérések aránya, p95 késleltetés és JVM heap paneleket. A PostgreSQL kiesése előtt API-n végigvitt kvízkitöltés, majd a kvíz és `topScore=1` ranglista-eredmény újraindítás utáni visszaolvasásának részletei a [helyreállítási útmutatóban](../recovery.md) vannak. Ez nem böngészős UI-teszt.

A GitHub Actions futás, a GHCR tagelt release és a production kiadás/rollback továbbra sincs távolról igazolva; a repositoryban nincs beállított deploy-cél. A helyi tesztek és scan nem helyettesítik ezeket a távoli bizonyítékokat.
