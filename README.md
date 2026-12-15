# SL3 – Sesiunea 26: Testare de performanță pe hapible (JMeter + Gatling)

Proiect folosit în **Curs 26 – Material auxiliar, Capitolul 4**: **același scenariu de încărcare**
pe API-ul **hapible** (https://apps.qualiadept.eu/hapible/api-docs/), construit în două unelte:

| | Apache JMeter 5.6.3 | Gatling 3.16 (Java DSL) |
|---|---|---|
| Fișier | `jmeter/hapible-load.jmx` | `src/test/java/ro/hapible/perf/HapibleLoadSimulation.java` |
| Date de test | `jmeter/users.csv` | `src/test/resources/data/users.csv` |
| Rulare | `jmeter -n -t hapible-load.jmx -Jpass=... -l results.jtl -e -o raport_html` | `mvn gatling:test -Dpass=...` |
| Raport | `jmeter/raport_html/index.html` | `target/gatling/*/index.html` |

**Scenariul:** Login (`POST /hapible/api/auth`, o dată per utilizator) → lista de joburi (`GET /jobs?page=..`) → detaliile unui job ales aleator (`GET /jobs?id=..`), cu think time de 2–5 secunde.

**KPI-uri verificate automat:** p95 < 3 s și 0% erori (Capitolul 4.3).

## Cheatsheet

- 🌍 **Online (pentru cursanți):** https://gdatcu.github.io/sl3-s26-practice/

## Fără parole în cod

Parola conturilor de test vine din linia de comandă (`-Jpass` / `-Dpass`) sau din variabila de mediu / GitHub Secret `HAPIBLE_PASS`.
Usernamele din `users.csv` sunt conturi de **candidat** create special pentru curs.

## Atenție: serverul de curs

hapible este un server de hosting partajat, nu un mediu dedicat de performanță: **maximum 10 utilizatori virtuali**.
Nu rula teste de încărcare pe site-uri care nu sunt ale tale sau fără acordul administratorilor.
