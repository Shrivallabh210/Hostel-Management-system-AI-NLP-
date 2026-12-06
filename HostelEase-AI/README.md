# HostelEase AI — Smart Hostel Complaint Management

React + Spring Boot 3 (Java 21) + MySQL 8. AI/NLP runs inside the Java backend. No Docker, no Python.

## Status: read this first
| Area | Verified in the build environment | Not verified |
|---|---|---|
| React frontend | `npm install`, `npm run build`, `npm test` (9 tests) all passed | Visual check in a real browser; end-to-end flow against a live backend |
| Java NLP engine (`NlpService`) | Compiled and executed on JDK 21; 20 English/Hindi/Marathi sample checks all pass (including Devanagari and romanized text) | JUnit run via Maven |
| Spring Boot backend | Whole source tree parsed by `javac` with no syntax errors | **Not compiled, started or tested with Maven**; MySQL and Maven Central were unavailable. Expect to fix a few compile or JPA/query errors on first run. |
| Flyway SQL | Written for MySQL 8 | Not executed against MySQL |
| Maven Wrapper | — | Not included (it needs Maven to generate). Install Maven or run `mvn -N wrapper:wrapper` once in `backend/`. |

## Install on Windows 11
1. JDK 21 (e.g. Temurin) — check `java -version`
2. Apache Maven 3.9+ — check `mvn -v` (add `bin` to PATH)
3. Node.js LTS — check `node -v`
4. MySQL Server 8 (MySQL Installer). Remember the root password and port (default 3306).

## 1. Database
Open "MySQL 8.0 Command Line Client" (or `mysql -u root -p`) and run the SQL in `database/README.md`
(creates database `hostelease` and user `hostelease_user`). Flyway creates all tables on first backend start. Keep `utf8mb4` so Hindi/Marathi text is stored correctly.

## 2. Configure backend
Copy `.env.example` to `.env` and edit: `DB_URL` (change port if not 3306), `DB_USERNAME`, `DB_PASSWORD`,
and a random `JWT_SECRET` (32+ chars). The backend refuses to start with a missing or short secret.
```powershell
copy .env.example .env
notepad .env
```

## 3. Start the backend (PowerShell, from the project root)
```powershell
.\run-backend.ps1
```
This loads `.env` into the session and runs `mvn spring-boot:run` (uses `mvnw.cmd` if you generated the wrapper).
API: http://localhost:8080 · Swagger UI: http://localhost:8080/swagger-ui.html

Manual alternative:
```powershell
cd backend
$env:DB_PASSWORD="your-password"; $env:JWT_SECRET="a-long-random-string-of-32-or-more-chars"
$env:APP_SEED_ENABLED="true"; $env:APP_DEMO_MODE="true"
mvn spring-boot:run
```

## 4. Start the frontend (second terminal)
```powershell
cd frontend
npm install
npm run dev
```
Open http://localhost:5173. To use another API URL: copy `frontend/.env.example` to `frontend/.env` and edit `VITE_API_URL`.

## Demo accounts (development only, created when `APP_SEED_ENABLED=true`)
| Role | Email | Password |
|---|---|---|
| Student | student@demo.hostelease.local | Demo@12345 |
| Warden | warden@demo.hostelease.local | Demo@12345 |
| Admin | admin@demo.hostelease.local | Demo@12345 |

Never enable seeding in production. Sample complaints cover an electrical hazard, water, food, Wi-Fi, cleanliness, a
positive message, a neutral anonymous one, and Hindi and Marathi complaints. Use Admin → Users to promote other registered users.

## Forgot-password (demo flow)
No email server is used. With `APP_DEMO_MODE=true` the backend returns the reset token in the response and the page fills it in.
With demo mode off, the token is generated but not delivered, so the flow cannot complete. Tokens last 15 minutes and are kept in memory (lost on restart).

## Tests
```powershell
cd backend;  mvn test          # NlpServiceTest, ComplaintServiceTest (Mockito), JwtServiceTest
cd frontend; npm test          # Vitest + React Testing Library
```
## Build for production
```powershell
cd frontend; npm run build     # output in frontend/dist
cd backend;  mvn clean package # target/hostelease-backend-1.0.0.jar, run with java -jar and the same env vars
```

## How the AI works (honest summary)
`backend/.../nlp/NlpService.java` (v2.0.0) is a **rule-based** engine for **English, Hindi and Marathi** (Devanagari and romanized/Latin spellings). It is not a trained model and gives no confidence scores:
* **Languages**: word lists, category keywords and hazard phrases for all three languages are applied together, so code-mixed text works (e.g. "Wifi नहीं चल रहा"). Hindi vs Marathi share Devanagari, so the detected language is a heuristic from marker words (है/नहीं vs आहे/नाही); it is shown for transparency and stored in `sentiment_analyses.language`.
* **Negation**: English negates before the word ("not good"); Hindi/Marathi negate after it ("अच्छा नहीं", "चांगले नाही"); both are handled. Devanagari words are matched by prefix to tolerate inflection.
* **Sentiment**: word-weight lexicon with negation and intensifiers. `score = round((tanh(Σweights / 3) + 1) / 2 × 100)`; 50 = neutral.
  Labels: 0–19 Very Negative, 20–39 Negative, 40–59 Neutral, 60–79 Positive, 80–100 Very Positive. The emoji follows the label.
* **Category**: the category with the most keyword matches (falls back to "Other"). The student can change it.
* **Urgency**: explicit hazard phrases (sparks, exposed wire, contaminated, no water/electricity, threat…). Negative tone alone never raises urgency.
  Final complaint priority = higher of the student's choice and the suggestion; wardens can override it (audit-logged).
* Every analysis is stored in `sentiment_analyses` with model name and version `1.0.0`. No downloads, licences or API keys are needed.
Limits: coverage is limited to the word lists (a few hundred entries), so unlisted words, dialects, sarcasm and heavy code-mixing are missed; romanized spelling varies a lot and only common variants are listed; the Hindi/Marathi lists were written without native-speaker review, so have a Marathi/Hindi speaker check them before a demo. The app UI itself (menus, buttons) is still English; only the complaint text analysis is multilingual. Extend the word lists at the top of `NlpService` or swap in OpenNLP/CoreNLP behind the same class.

## Security notes
BCrypt passwords; stateless JWT (HS256, configurable expiry); roles enforced with `@PreAuthorize` and ownership checks in `ComplaintService`;
self-registration creates students only; configurable CORS; secrets only from environment variables; audit log of logins, status and role changes.
The JWT is kept in `localStorage` (simple, but exposed to XSS; use httpOnly cookies for production).
**Anonymous complaints:** the student id is still stored in `complaints.student_id`; wardens see "Anonymous student"; admins with API/database access can still identify the submitter.

## Not implemented (honest gap list)
* File attachments (UI says so; no upload endpoint).
* Separate Room Management, Warden Management and System Settings pages (rooms exist in the DB and as seed data; wardens are managed via Admin → Users).
* Separate "Update Status" / "Resolution Notes" pages: these are panels on the complaint details page. Complaint tracking is the stepper and timeline there.
* Pagination in user/audit lists is basic; dashboards aggregate in Java, fine for college scale, not for huge data.
* UI translation (i18n) into Hindi/Marathi.
* `ddl-auto=none`: entity/SQL mismatches will only show at runtime.
* Backend integration tests (`@SpringBootTest`/MockMvc against MySQL) and an automated test for dashboard aggregation are not written.

## Troubleshooting
* `JWT_SECRET must be set…`: define it in `.env` (32+ chars).
* `Access denied for user` / `Communications link failure`: check `DB_USERNAME`, `DB_PASSWORD`, port in `DB_URL`, and that the "MySQL80" service is running (`services.msc`).
* `Unknown database 'hostelease'`: run the CREATE DATABASE statement.
* Flyway checksum or failed migration: drop and recreate the dev database, then restart.
* Port 8080 or 5173 busy: set `SERVER_PORT` / `npx vite --port 5174` (and add the new origin to `CORS_ORIGINS`).
* Browser shows "Cannot reach the server": backend not running or CORS origin mismatch.
* `.ps1` blocked: `Set-ExecutionPolicy -Scope Process Bypass`.


## Emoji mood input and Devanagari keyboard
* **Mood emoji:** on the Submit Complaint page, tap an emoji (😡 😟 😐 🙂 😄 and extras) to add it at the cursor. The NLP engine scores emoji like sentiment words (repeating an emoji strengthens it), so a complaint needs no sentiment word.
* **Devanagari keyboard:** the "Show Devanagari keyboard" button opens an on-screen keyboard (consonants, vowels, matras, digits) that types into the Title or Description, whichever is focused.
