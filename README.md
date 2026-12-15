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

## Rulare locală

```bash
# JMeter (din folderul jmeter/)
jmeter -n -t hapible-load.jmx -q hapible.properties -Jpass=PAROLA -Jusers=5 -Jramp=30 -Jduration=60 -l results.jtl -e -o raport_html

# Gatling (din rădăcina proiectului)
mvn gatling:test -Dpass=PAROLA -Dusers=5 -Dramp=30 -Dduration=60
```

`jmeter/hapible.properties` rezolvă erorile `NoHttpResponseException` apărute în CI (conexiuni keep-alive închise de server după think time).

## Rezultate în GitHub Actions (15 decembrie 2026, 5 utilizatori, 60 s)

| | Request-uri | Erori | p95 global |
|---|---|---|---|
| JMeter 5.6.3 | 69 | 0% | 519 ms |
| Gatling 3.16.1 | 86 | 0% | 490 ms |

Rapoartele HTML complete sunt în artifactele fiecărui run (`jmeter-report`, `gatling-report`).

## Fără parole în cod

Parola conturilor de test vine din linia de comandă (`-Jpass` / `-Dpass`) sau din variabila de mediu / GitHub Secret `HAPIBLE_PASS`.
Usernamele din `users.csv` sunt conturi de **candidat** create special pentru curs.

În CI, dacă secretul `HAPIBLE_PASS` lipsește, workflow-ul își creează singur 3 conturi de candidat de unică folosință (`POST /hapible/api/register`, parolă aleatoare mascată în log). Dacă serverul răspunde cu pagina anti-bot a hostingului („One moment, please...”), run-ul se oprește cu un mesaj clar: rulează-l din nou peste câteva minute.

## Atenție: serverul de curs

hapible este un server de hosting partajat, nu un mediu dedicat de performanță: **maximum 10 utilizatori virtuali**.
Nu rula teste de încărcare pe site-uri care nu sunt ale tale sau fără acordul administratorilor.
