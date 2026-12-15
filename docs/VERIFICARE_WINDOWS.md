# Curs 26 – verificare JMeter + Gatling pe Windows

Durată: ~20 de minute prima dată (instalări + descărcarea dependențelor Maven), apoi ~3 minute.
Parola conturilor de curs o primești de la trainer (sau folosești contul tău de candidat, vezi Curs 26, 4.4). NU o scrii în repo și NU o urci pe GitHub.

---

## 1. Ce trebuie instalat

| Unealtă | De unde | Verificare (PowerShell) | Ce trebuie să vezi |
|---|---|---|---|
| Java 21 (JDK) | https://adoptium.net/ (Temurin 21, MSI, bifezi „Set JAVA_HOME”) | `java -version` | `openjdk version "21..."` |
| Maven 3.9+ | https://maven.apache.org/download.cgi (zip, apoi `bin` în PATH) | `mvn -v` | `Apache Maven 3.9...` și `Java version: 21...` |
| Apache JMeter 5.6.3 | https://jmeter.apache.org/download_jmeter.cgi (`apache-jmeter-5.6.3.zip`) | `C:\Tools\apache-jmeter-5.6.3\bin\jmeter.bat -v` | logo-ul JMeter și `5.6.3` |
| Git (opțional, include Git Bash) | https://git-scm.com/download/win | `git --version` | `git version 2...` |

Dezarhivează JMeter în `C:\Tools\apache-jmeter-5.6.3` (calea folosită mai jos). Dacă îl pui în altă parte, schimbă calea în comenzi.
După instalarea Java/Maven, **deschide o fereastră PowerShell nouă** (PATH-ul se citește doar la deschidere).

---

## 2. Codul

```powershell
cd $HOME\Desktop
git clone https://github.com/gdatcu/sl3-s26-practice.git
cd sl3-s26-practice
```

Fără Git: descarci `https://github.com/gdatcu/sl3-s26-practice/archive/refs/heads/main.zip` și îl dezarhivezi.

---

## 3. Parola, fără probleme de ghilimele

Creează cu Notepad fișierul **în afara proiectului**: `C:\Tools\hapible-secret.properties`, cu o singură linie:

```
pass=PAROLA
```

Așa parola nu trece prin PowerShell/cmd (caracterele speciale nu se mai strică) și nu ajunge din greșeală în Git.

---

## 4. Test rapid al serverului (30 de secunde)

```powershell
Invoke-RestMethod "https://apps.qualiadept.eu/hapible/api/jobs?page=1&per_page=1" | Select-Object -ExpandProperty items | Select-Object id, title
```

Trebuie să vezi un job (ex. `965`). Dacă primești HTML cu „One moment, please...”, e protecția anti-bot a hostingului: încearcă din nou peste câteva minute.

---

## 5. JMeter (din folderul `jmeter`)

**PowerShell:**

```powershell
cd jmeter
C:\Tools\apache-jmeter-5.6.3\bin\jmeter.bat -n -t hapible-load.jmx -q hapible.properties -q C:\Tools\hapible-secret.properties -Jusers=5 -Jramp=30 -Jduration=60 -l results.jtl -e -o raport_html -f
```

**Git Bash (varianta echivalentă):**

```bash
cd jmeter
/c/Tools/apache-jmeter-5.6.3/bin/jmeter -n -t hapible-load.jmx -q hapible.properties -q /c/Tools/hapible-secret.properties -Jusers=5 -Jramp=30 -Jduration=60 -l results.jtl -e -o raport_html -f
```

- `-q` de două ori: setările de conexiune (`hapible.properties`, din repo) + parola (fișierul tău).
- `-f` șterge rezultatele rulării anterioare (altfel JMeter refuză un `raport_html` existent).

**Ce trebuie să vezi** după ~1 minut, la final:

```
summary =     ~70 in 00:01:00 = ... Err:     0 (0.00%)
```

Apoi deschide `jmeter\raport_html\index.html`. În tabelul „Statistics” trebuie să apară 4 request-uri, toate cu 0% erori:
`POST /auth` (5), `GET /users (profil, cu token)` (5), `GET /jobs (lista)`, `GET /jobs?id (detalii)`.

---

## 6. Gatling (din rădăcina proiectului)

**PowerShell** (ghilimele simple = textul exact, fără interpretare):

```powershell
cd ..
$env:HAPIBLE_PASS = 'PAROLA'
mvn gatling:test -Dusers=5 -Dramp=30 -Dduration=60
```

**Git Bash:**

```bash
cd ..
export HAPIBLE_PASS='PAROLA'
mvn gatling:test -Dusers=5 -Dramp=30 -Dduration=60
```

Variabila trebuie setată **în aceeași fereastră** în care rulezi `mvn`. Prima rulare descarcă dependențele (câteva minute).

**Ce trebuie să vezi** la final:

```
> GET /users (profil, cu token)      |   5 |   5 |   0
Global: 95th percentile of response time is less than 3000.0 : true
Global: percentage of failed events is 0.0 : true
[INFO] BUILD SUCCESS
```

Raportul: `target\gatling\hapibleloadsimulation-<data>\index.html`.

---

## 7. Dacă ceva nu merge

| Simptom | Cauză | Ce faci |
|---|---|---|
| `java` / `mvn` „is not recognized” | PATH neactualizat | Fereastră PowerShell nouă; verifică JAVA_HOME și `bin` din Maven în PATH |
| `POST /auth` 401 „Invalid credentials” | Parolă greșită sau lipsă | Verifică linia `pass=` din `C:\Tools\hapible-secret.properties` (fără spații la final) |
| 429 la login | 5 login-uri greșite în 15 min de pe același IP | Aștepți 15 minute; corectezi parola înainte |
| Răspuns HTML „One moment, please...” | Anti-bot-ul hostingului | Rulezi din nou peste câteva minute (Curs 25, FAQ 2.7) |
| `NoHttpResponseException ... failed to respond` | Lipsește `-q hapible.properties` | Rulezi din folderul `jmeter`, cu ambele `-q` |
| `GET /users` pică pe „Rol = candidate” | Contul nu are rolul `candidate` în baza de date | Verifici cu `GET /hapible/api/users` + token; e bug-ul din caseta 🐞 (4.4) |
| Gatling: „Lipseste parola” | `HAPIBLE_PASS` nesetată în fereastra curentă | Setezi variabila și rulezi `mvn` în aceeași fereastră |
| `Problem loading XML from ... hapible-load.jmx` | Rulezi din alt folder / fișier vechi | `cd jmeter`; `git pull` pentru ultima versiune |

---

## 8. La curs

- Toată clasa iese pe același IP: **maximum 10 utilizatori virtuali în total**, nu 5 per cursant.
- Ideal, fiecare cursant își creează propriul cont de candidat (Curs 26, 4.4) și îl pune în `users.csv`; altfel o parolă greșită poate bloca un cont de curs pentru toți (429).
- Nu urca fișierul cu parola și nici `results.jtl` / `raport_html` (sunt deja în `.gitignore`).

---

> Notă: comenzile au fost verificate în GitHub Actions (Linux). Dacă JMeter nu preia parola din al doilea `-q`, adaugă local linia `pass=...` în `jmeter/hapible.properties` (fără commit) sau rulează cu `-Jpass=...`.
