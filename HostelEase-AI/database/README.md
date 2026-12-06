# Database

MySQL 8 only. Install it directly on Windows (MySQL Installer); no Docker.

| File | Purpose |
|---|---|
| `schema.sql` | Flyway migrations V1 (tables) + V3 (`language` column) combined |
| `seed.sql` | Identical copy of `V2__reference_data.sql` (2 hostels, 8 rooms, 2 announcements) |

**You normally do not run these by hand**: Flyway applies both migrations when the backend starts.
Run them manually only if you want to inspect the schema (then set `spring.flyway.enabled=false`).

Demo users and sample complaints are created by the Java `DemoDataSeeder` (it needs BCrypt hashing and the NLP engine so every
sample complaint gets a real stored analysis). It only runs when `APP_SEED_ENABLED=true`.

Create the database and a dedicated user (replace the password):

```sql
CREATE DATABASE hostelease CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER 'hostelease_user'@'localhost' IDENTIFIED BY 'YOUR_PASSWORD';
GRANT ALL PRIVILEGES ON hostelease.* TO 'hostelease_user'@'localhost';
FLUSH PRIVILEGES;
```
