# AI-használat és szakmai felülvizsgálat

## Használat

VS Code Copilot SDK segítségével készült a projektfeladat megvalósításának egy része: a meglévő kvízfolyamat áttekintése, Compose/CI/megfigyelhetőség konfiguráció, dokumentáció és célzott tesztek. A kód és a konfiguráció a repository-ban marad; titkokat nem küldtünk külső szolgáltatásba.

## Kritikus ellenőrzés

- A Spring Security konfigurációban az összes `/api/**` útvonal `permitAll` volt, ezért a controllerben deklarált `@PreAuthorize` ellenőrzések sem voltak engedélyezve. Módosítás: a nyilvános belépési útvonalak külön engedélyezettek, a többi kérést hitelesíteni kell, és bekapcsoltuk a method security-t.
- Többválasztós válasz esetén a `Set.copyOf` duplikált ID-ra kivételt dobott, egyválasztós ellenőrzés pedig figyelmen kívül hagyta a második választást. Módosítás: a duplikált ID elutasítása és pontosan egy választás megkövetelése; a szolgáltatás tesztek ezt ellenőrzik.
- A CI/recovery dokumentumban különválasztottam a helyi és távoli bizonyítékokat. A helyi backend- és frontend-tesztek, Trivy-vizsgálat, Prometheus scrape, dashboard-metrikák, adatbázis stop/start és helyi image-visszaállítás lefutottak; a GitHub Actions távoli futása és a célkörnyezetbe telepítés nem igazolt.

## Fennmaradó ellenőrzések

További review-t igényel a teljes API jogosultsági modell és az attempt ID tulajdonos-ellenőrzése. A dashboard PromQL-jét valós helyi forgalommal ellenőriztem, a képernyőkép a `docs/evidence/grafana-dashboard.png` fájlban van. A helyi image-visszaállítás nem helyettesíti a tagelt GitHub release és a staging/production telepítés próbáját.
