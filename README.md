# SL3 – Sesiunea 26: Testare de performanță pe hapible (JMeter + Gatling)

Proiect folosit în **Curs 26 – Material auxiliar, Capitolul 4**: **același scenariu de încărcare**
pe API-ul **hapible** (https://apps.qualiadept.eu/hapible/api-docs/), construit în două unelte:

| | Apache JMeter 5.6.3 | Gatling 3.16 (Java DSL) |
|---|---|---|
| Fișier | `jmeter/hapible-load.jmx` | `src/test/java/ro/hapible/perf/HapibleLoadSimulation.java` |
| Date de test | `jmeter/users.csv` | `src/test/resources/data/users.csv` |
| Rulare | `jmeter -n -t hapible-load.jmx -q hapible.properties -Jpass=... -l results.jtl -e -o raport_html` | `mvn gatling:test -Dpass=...` |
| Raport | `jmeter/raport_html/index.html` | `target/gatling/*/index.html` |

**Scenariul:** Login (`POST /hapible/api/auth`, o dată per utilizator) → profilul propriu cu token (`GET /hapible/api/users` + header `Authorization: Bearer <token>`, o dată per utilizator; verifică statusul 200 și `role = candidate`) → lista de joburi (`GET /jobs?page=..`) → detaliile unui job ales aleator (`GET /jobs?id=..`), cu think time de 2–5 secunde.

**KPI-uri verificate automat:** p95 < 3 s și 0% erori (Capitolul 4.3).

## Cheatsheet

- 🌍 **Online (pentru cursanți):** https://gdatcu.github.io/sl3-s26-practice/

## Rulare locală

🪟 **Pe Windows, pas cu pas** (instalări, parola, comenzi PowerShell și Git Bash, depanare): [docs/VERIFICARE_WINDOWS.md](docs/VERIFICARE_WINDOWS.md)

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
| JMeter 5.6.3 | 72 | 0% | 590 ms |
| Gatling 3.16.1 | 89 | 0% | 647 ms |

Cifrele includ pasul autentificat `GET /users` (5/5 OK în ambele unelte). Fără el, în rularea de dimineață: JMeter 69 request-uri / p95 519 ms, Gatling 86 / p95 490 ms (Fig. 6 din material).

Rapoartele HTML complete sunt în artifactele fiecărui run (`jmeter-report`, `gatling-report`).

## Fără parole în cod

Parola conturilor de test vine din linia de comandă (`-Jpass` / `-Dpass`) sau din variabila de mediu / GitHub Secret `HAPIBLE_PASS`.
Usernamele din `users.csv` sunt conturi de **candidat** create special pentru curs.

În CI, dacă secretul `HAPIBLE_PASS` lipsește, workflow-ul își creează singur 3 conturi de candidat de unică folosință (`POST /hapible/api/register`, parolă aleatoare mascată în log). Dacă serverul răspunde cu pagina anti-bot a hostingului („One moment, please...”), run-ul se oprește cu un mesaj clar: rulează-l din nou peste câteva minute.

## Atenție: serverul de curs

hapible este un server de hosting partajat, nu un mediu dedicat de performanță: **maximum 10 utilizatori virtuali**.
Nu rula teste de încărcare pe site-uri care nu sunt ale tale sau fără acordul administratorilor.

## Pasul Apply (POST /apply) și rulările repetate

Scriptul din CI acoperă **Login → Profil (cu token) → Lista joburi → Detalii job** și nu aplică la joburi, ca să nu creeze aplicări reale la fiecare rulare.
Dacă adaugi pasul Apply, ține cont că un candidat poate aplica **o singură dată** la un job:

- prima aplicare → `201 {"success":"Application submitted","id":...}`
- a doua, la același job → `409 {"error":"You have already applied to this job."}`

La rulări repetate vei vedea 409 chiar de la prima iterație pentru joburile la care candidatul a aplicat deja (ex. `sl3_s26_cand1_eb58a4` are o aplicare la jobul 965). E comportamentul corect, nu un bug. Ștergi aplicarea cu `DELETE /hapible/api/apply` (parametrul `id`).

## Bug-uri reale găsite pe hapible (decembrie 2026) – reparate

1. **Schema drift (cod mai nou decât baza de date):** orice request cu token **valid** primea `500 {"error":"Database schema is out of date: run the SQL files in database/migrations/."}`, pentru că lipsea coloana `users.token_version`. Un token invalid era ignorat (request tratat ca anonim). Reparat prin rularea `database/migrations/001_job_details_and_security.sql`.
2. **Rol gol pentru candidați:** login-ul răspundea `"role":"candidate"`, dar `GET /users` arăta `"role":""`, iar `POST /apply` dădea `403 You do not have permission to do that.` Coloana `users.role` de pe server nu accepta valoarea `candidate`. Reparat prin actualizarea coloanei și a conturilor.

Ambele sunt descrise în Curs 26, secțiunea 4.4, ca exemple de bug report.
