# ADR 0001: Meglévő monolit és PostgreSQL megtartása

- **Állapot:** elfogadva.
- **Döntés:** az Angular + Spring Boot REST API + PostgreSQL felosztás marad; a helyi telepítést Docker Compose írja le.
- **Indok:** a jelenlegi kvízállapot és pontozás egy tranzakcióval, JPA-val megoldható. Egy külön mikroszolgáltatás, broker vagy worker egyetlen fejlesztőnél növelné az üzemeltetési költséget, de nem adna mérhető hasznot.
- **Alternatíva:** SQLite egyszerűbb lenne lokálisan, de eltérne a PostgreSQL-es futtatási adattárolástól. Kubernetes/Terraform is lehetséges, de egy fő által kezelt beadandóhoz túlméretezett; Compose ugyanakkor deklaratív, megismételhető környezetet nyújt.
- **Következmény:** az alkalmazás és az adatbázis horizontális skálázása nem cél; a próbálkozás mentése és pontozása tranzakciós, szinkron művelet marad.
