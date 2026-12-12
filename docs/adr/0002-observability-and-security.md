# ADR 0002: Actuator, Prometheus és szerepkör-alapú API-védelem

- **Állapot:** elfogadva.
- **Döntés:** Spring Actuator + Micrometer Prometheus export, Prometheus és Grafana Compose profil, JSON strukturált konzolnapló és kérésazonosító. Az API-hoz hitelesítés szükséges a bejelentkezés/regisztráció kivételével; `@PreAuthorize` szerepkör-szabályai aktívak. CORS eredete környezeti változóval szűkíthető.
- **Indok:** a rendszernek saját HTTP-, JVM- és health metrikáihoz nincs szüksége külső SaaS-ra. A Prometheus/Grafana helyben is reprodukálható.
- **Alternatíva:** ELK/OpenTelemetry teljes nyomkövetés és központi logtárolás kis terhelésnél felesleges; a `X-Request-Id` és a Docker stdout napló elegendő a helyi hibakereséshez.
- **Következmény:** a Prometheus/Grafana csak `--profile observability` használatakor indul. A `TOKEN_KEY`, adatbázis-jelszó és Grafana jelszó környezeti titok; a verziózott `.env.example` csak helyi demonstrációs értékeket tartalmaz.
