# Quiz alkalmazás

Angular 22 frontend és Java 23 / Spring Boot 4.2.0 REST backend kvízek készítéséhez és kitöltéséhez. A rendszer a kvízeket, válaszokat és próbálkozásokat PostgreSQL-ben tárolja; a szerver pontozza a válaszokat és ranglistát számít.

## Előfeltételek

- Docker Desktop és Docker Compose v2 (a teljes alkalmazás indításához)
- Vagy Java 23+, Maven, Node.js 22.22.3+ és PostgreSQL 16+ (külön fejlesztői futtatáshoz)
- A ChromeHeadless tesztekhez telepített Chrome/Chromium

## Teljes helyi indítás

PowerShellből, a repository gyökeréből:

```powershell
Copy-Item .env.example .env
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$key = [Convert]::ToBase64String($bytes)
(Get-Content .env) -replace '^TOKEN_KEY=.*$', "TOKEN_KEY=$key" | Set-Content .env
$rng.Dispose()
docker compose up --build -d
docker compose ps
```

Ez elindítja a PostgreSQL-t, Spring Boot API-t és a statikus Angular klienst. A `.env.example` jelszavai csak helyi placeholder értékek; állíts be egyedi PostgreSQL/Grafana jelszavakat, és generálj véletlen JWT kulcsot a fenti paranccsal. Soha ne használd őket megosztott környezetben. A `.env` ki van zárva a Gitből.

- UI: <http://localhost:4200>
- API: <http://localhost:8080/api>
- Egészségi állapot: <http://localhost:8080/actuator/health>
- DB: `localhost:15432` (helyi fejlesztői elérés; `.env`-ben módosítható)

Regisztrálj a felületen, majd jelentkezz be. A kvíz kitöltése mentett próbálkozást, pontozást és ranglista-frissítést végez. A regisztráció játékos szerepkört ad, adminisztrációhoz admin szerepkörrel rendelkező fiók szükséges; nincs beégetett admin jelszó. Helyi fejlesztéshez regisztráció után egyszer add az admin szerepkört az első saját fiókodhoz:

```powershell
docker compose exec db psql -U quiz -d quiz -c "INSERT INTO user_roles (role_name, user_id) SELECT 'ROLE_ADMIN', username FROM users WHERE username = 'YOUR_USERNAME' AND NOT EXISTS (SELECT 1 FROM user_roles WHERE role_name = 'ROLE_ADMIN' AND user_id = 'YOUR_USERNAME');"
```

Éles környezetben csak jóváhagyott üzemeltető végezzen szerepkör-módosítást.

Megfigyelhetőségi környezet (Prometheus + Grafana):

```powershell
docker compose --profile observability up --build -d
```

- Prometheus: <http://localhost:9090>
- Grafana: <http://localhost:3000> (alapértelmezett felhasználó `admin`; a jelszó a helyi `.env`-ből jön)
- Dashboard: Grafana → Quiz → Quiz application overview
- JSON naplók: `docker compose logs -f backend`; a `requestId` mező a válasz `X-Request-Id` fejlécével korrelál.

Leállítás adatvesztés nélkül: `docker compose down`. A PostgreSQL állapotát a Compose named volume őrzi. **Ne** adj `-v` kapcsolót, ha az adatokat meg akarod tartani.

## Elkülönített környezetek és kiadások

Staging és production külön Compose projektazonosítóval és külön `.env` fájllal futtatható. Másold az `.env.example` fájlt például `.env.staging` néven, állíts be egyedi jelszavakat/portokat és a release image címeket (`BACKEND_IMAGE`, `FRONTEND_IMAGE`, `APP_IMAGE_TAG`), majd:

```powershell
docker compose --env-file .env.staging -p quiz-staging up --build -d
```

Másik környezethez használj külön `.env.production` fájlt és `-p quiz-production` nevet. A projektnevek eltérő hálózatokat és adatvolume-okat hoznak létre; állíts eltérő host portokat, ha egyszerre futnak. A frontend relatív `/api` útvonalakat használ, ezért a konfigurált UI port mögötti proxy továbbítja a kéréseket a backendnek. Környezeti titok nem kerülhet Gitbe; a production titkokat telepítési környezetben/secret store-ban add át. A `v*` tagre induló release workflow SHA-val és taggel címkézett GHCR image-eket publikál. Frissítés és rollback: [recovery runbook](docs/recovery.md). Távoli GitOps controller vagy automatikus production deploy célpont nincs beállítva.

## Fejlesztői futtatás külön terminálokban

```powershell
Copy-Item .env.example .env
docker compose up -d db
```

Backendhez a `backend` mappából futtasd a `mvn spring-boot:run` parancsot a következő környezeti változók megadása után: `POSTGRES_DATABASE_URL=jdbc:postgresql://localhost:15432/quiz`, `POSTGRES_USERNAME`, `POSTGRES_PASSWORD` és `TOKEN_KEY`. Frontendhez a `frontend` mappában `npm ci`, majd `npm start`; a fejlesztői szerver címe `http://localhost:4200`, az `/api` kéréseket a proxy a `localhost:8080` backendhez továbbítja.

## Tesztek és build

```powershell
Set-Location backend
mvn verify
Set-Location ..\frontend
npm ci
npx ng test --watch=false --browsers=ChromeHeadless
npx ng build --configuration=production
```

A backend kontextus/integrációs tesztje PostgreSQL-t és a backend környezeti változóit igényli (Compose esetén `jdbc:postgresql://localhost:15432/quiz`). SBOM-ot a Maven CycloneDX plugin és `npm sbom --sbom-format cyclonedx` készít; GitHub Actionsben build, teszt, Trivy dependency/config/secret scan és artifact feltöltés automatikusan fut push/PR eseményre.

## Konfiguráció és biztonság

- Kód és nem titkos alapértelmezések: repositoryban.
- Helyi beállítások: `.env` (`.env.example` a reprodukálható minta).
- Éles titkok: környezeti titkok/secret store; rotáláskor új JWT kulcs és adatbázis-jelszó, majd a régi visszavonása szükséges.
- A default CORS origin `http://localhost:4200`; telepítéskor az `APP_CORS_ALLOWED_ORIGINS` változóval szűkítsd a konkrét UI eredetére.
- A bejelentkezés és regisztráció nyilvános, a többi API hitelesítést és a deklarált `@PreAuthorize` műveleteknél megfelelő szerepkört kíván.
- A Hibernate sémafrissítése fejlesztési egyszerűsítés (`ddl-auto=update`); éles, rollbackelhető sémaváltáshoz verziózott adatbázis-migráció szükséges.

## Dokumentáció

- [Architektúra, folyamatok, SLI/SLO](docs/architecture.md)
- [ADR 0001 – tárolás és architektúra](docs/adr/0001-architecture-and-storage.md)
- [ADR 0002 – megfigyelhetőség és biztonság](docs/adr/0002-observability-and-security.md)
- [CI, teszt- és artifact-bizonyítékok](docs/evidence/ci.md)
- [Helyreállítás, kiadás és rollback](docs/recovery.md)
- [AI-használat és szakmai felülvizsgálat](docs/ai-usage.md)
