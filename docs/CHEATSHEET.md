# Cheatsheet – Sesiunea 26

Proiectul final, pregătirea pentru interviu și testarea de performanță pe hapible (Apache JMeter 5.6.3, Gatling 3.16.1). Coloana „Unde” trimite la secțiunea din *Curs 26 – Material auxiliar*.

Versiunea HTML (cu butoane de copiere): https://gdatcu.github.io/sl3-s26-practice/

## C.1 Proiectul final: build, raport, Git

| Comandă | Ce face | Unde |
|---|---|---|
| `mvn clean test` | Compilează și rulează toate testele. Primul pas al auditului. | 1.7 |
| `mvn clean test -Dsurefire.suiteXmlFiles=src/test/resources/testng.xml` | Rulează o suită TestNG anume (dacă nu e fixată deja în pom.xml). | 1.7 |
| `mvn allure:serve` | Generează și deschide raportul Allure (cere pluginul allure-maven). | 1.7 |
| `allure serve target/allure-results` | Același raport, cu Allure CLI (varianta din Sesiunea 22). | 1.7 |
| `git status` | Ce fișiere sunt modificate sau neurmărite înainte de commit. | 1.7 |
| `git ls-files &#124; grep -E "target/&#124;\.idea/&#124;\.class$"` | Verifică dacă ai urcat din greșeală fișiere generate (nu trebuie să afișeze nimic). | 1.7 |
| `git log --all -S "parola" --oneline` | Caută un text (ex. o parolă) în tot istoricul Git, nu doar în versiunea curentă. | 1.7 |

> Comenzile `grep` merg în Git Bash (Windows), macOS și Linux.

## C.2 TestNG: rulare în paralel

| Cod / setare | Ce face | Unde |
|---|---|---|
| `<suite name="hapifyMe" parallel="methods" thread-count="5">` | Rulează metodele de test în paralel, pe 5 thread-uri (în `testng.xml`). | 3.1 |
| `ThreadLocal<WebDriver>` | Un browser separat pentru fiecare thread (Selenium). Selenide face asta automat. | 3.1 |

## C.3 Apache JMeter: linia de comandă

| Comandă | Ce face | Unde |
|---|---|---|
| `bin\jmeter.bat`  /  `sh bin/jmeter` | Pornește interfața grafică (doar pentru creare și debug). | 4.2 |
| `jmeter -v` | Afișează versiunea instalată (5.6.3). | 4.2 |
| `jmeter -n -t hapible-load.jmx -l results.jtl` | Rulează testul fără GUI (`-n`), cu fișierul de test (`-t`) și salvează rezultatele (`-l`). | 4.5 |
| `jmeter -n -t hapible-load.jmx -q hapible.properties -Jpass=PAROLA -Jusers=5 -Jramp=30 -Jduration=60 -l results.jtl -e -o raport_html` | Rulare completă: parametri din linia de comandă (`-J`) și dashboard HTML imediat după test (`-e -o`). | 4.5 |
| `jmeter -g results.jtl -o raport_html` | Generează dashboard-ul HTML dintr-o rulare anterioară (folderul trebuie să nu existe). | 4.5 |

> Comenzile `jmeter` presupun că folderul `bin` din JMeter este în PATH. Altfel, scrie calea completă (ex. `C:\Tools\apache-jmeter-5.6.3\bin\jmeter`).

## C.4 JMeter: funcții și setări folosite

| Setare | Ce face | Unde |
|---|---|---|
| `${__P(users,5)}` | Citește proprietatea `users` dată cu `-Jusers=...`; 5 dacă lipsește. | 4.4 |
| `${__Random(1,5)}` | Număr aleator între 1 și 5 (pagina de joburi). | 4.4 |
| `${username}` | Valoarea din coloana `username` a fișierului `users.csv` (CSV Data Set Config). | 4.4 |
| `$.token` | JSON Path pentru token-ul din răspunsul `POST /hapible/api/auth`. | 4.4 |
| `$.items[*].id`  + Match No. `0` | Alege un id de job aleator din listă. | 4.4 |
| `Authorization: Bearer ${authToken}` | Header-ul pentru endpoint-urile protejate; în script doar la `GET /users` (nu la `GET /jobs`, care e public). | 4.4 |
| `Content-Type: application/json` | Header obligatoriu la `POST /auth`, ca serverul să citească JSON-ul. | 4.4 |
| `httpclient4.validate_after_inactivity=500`  +  `httpclient4.retrycount=1` | Din `hapible.properties`: evită `NoHttpResponseException` pe conexiuni keep-alive închise de server. | 4.5 |
| JSON Assertion: `$.role` = `candidate` | Verifică și conținutul profilului, nu doar statusul 200. | 4.4 |

## C.5 Gatling: rulare

| Comandă | Ce face | Unde |
|---|---|---|
| `mvn gatling:test` | Rulează simularea configurată în pom.xml și generează raportul. | 4.6 |
| `mvn gatling:test -Dpass=PAROLA -Dusers=5 -Dramp=30 -Dduration=60` | Aceeași rulare, cu parametrii (aceleași nume ca la JMeter). | 4.6 |
| `export HAPIBLE_PASS=PAROLA` | Parola ca variabilă de mediu (Git Bash / Linux), în loc de `-Dpass`. | 4.6 |
| `$env:HAPIBLE_PASS="PAROLA"` | Același lucru în PowerShell. | 4.6 |
| `target/gatling/<simulare>-<data>/index.html` | Unde găsești raportul HTML după rulare. | 4.6 |

## C.6 Gatling: fragmente din simulare

| Cod | Ce face | Unde |
|---|---|---|
| `http.baseUrl("https://apps.qualiadept.eu/hapible/api")` | Adresa de bază (echivalentul HTTP Request Defaults). | 4.6 |
| `csv("data/users.csv").circular()` | Citește utilizatorii din CSV, reluând lista de la capăt. | 4.6 |
| `jsonPath("$.token").saveAs("authToken")` | Extrage token-ul (corelare) și îl folosește ca `#{authToken}`. | 4.6 |
| `jsonPath("$.items[*].id").findRandom().saveAs("jobId")` | Alege un job aleator din listă. | 4.6 |
| `pause(Duration.ofSeconds(2), Duration.ofSeconds(5))` | Think time între 2 și 5 secunde. | 4.6 |
| `injectOpen(rampUsers(5).during(Duration.ofSeconds(30)))` | Model deschis: 5 utilizatori noi sosesc în 30 de secunde. | 4.6, 4.7 |
| `global().responseTime().percentile(95.0).lt(3000)` | KPI: p95 sub 3 secunde, altfel build-ul pică. | 4.6 |
| `global().failedRequests().percent().is(0.0)` | KPI: 0% erori. | 4.6 |
| `.header("Authorization", "Bearer #{authToken}")` | Trimite token-ul doar la request-ul protejat (`GET /users`). | 4.6 |
| `jsonPath("$.role").is("candidate")` | Verifică rolul din profil (prinde bug-ul cu rolul gol). | 4.6 |

## C.7 hapible API: endpoint-urile folosite

| Endpoint | Ce face | Unde |
|---|---|---|
| `POST /hapible/api/register` | Creează un cont (name, username, email, password ≥ 8, role = candidate). | 4.4 |
| `POST /hapible/api/auth` | Login cu username + password; întoarce `token` (valabil 7 zile). | 4.4 |
| `GET /hapible/api/users` | Profilul propriu (cere `Authorization: Bearer <token>`); rolul trebuie să fie `candidate`. | 4.4 |
| `GET /hapible/api/jobs?page=1&per_page=10` | Lista de joburi (publică, paginată). | 4.4 |
| `GET /hapible/api/jobs?id=965` | Detaliile unui job. | 4.4 |
| `POST /hapible/api/apply` | Aplicare cu CV (multipart: job_id, message, resume). Doar candidat, o dată per job. | 4.4 |
| `DELETE /hapible/api/apply` | Șterge propria aplicație (parametrul `id`). | 4.4 |

> După 5 login-uri greșite pentru același utilizator, de pe același IP, în 15 minute, `POST /auth` întoarce 429. Pe serverul de curs nu depășim 10 utilizatori virtuali.

## C.8 KPI-uri: formula și țintele

| Formulă / țintă | Ce înseamnă | Unde |
|---|---|---|
| Concurenți = utilizatori pe oră × durata sesiunii (ore) | 3.000 × 0,3 h = 900 utilizatori concurenți (ținta de producție). | 4.3 |
| Timp de răspuns < 3 s | Verificat cu Duration Assertion (JMeter) și `percentile(95.0).lt(3000)` (Gatling). | 4.3, 4.6 |
| Rata de erori 0% | Prima coloană pe care o citești în raport (Err / KO). | 4.3, 4.5 |

