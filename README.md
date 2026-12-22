# Film Festival Submission Portal (Lab 02)

A RESTful Spring Boot backend for managing **Filmmaker Profiles** and **Film Entries** backed by PostgreSQL, Spring Data JPA/Hibernate, and Jakarta Bean Validation.

---

## 1. Project Overview

The Film Festival Submission Portal allows filmmakers to register their profiles (with unique contact emails, bios, and genre tags) and submit/manage film entries linked to their profiles, while supporting exact case-insensitive tag searches and owner-based lookups.

## 2. Technology Stack

- **Java:** 17 target compatibility (verified with JDK 21)
- **Framework:** Spring Boot `4.1.2`
- **Web:** Spring WebMVC (`spring-boot-starter-webmvc`)
- **Persistence:** Spring Data JPA + Hibernate (`spring-boot-starter-data-jpa`)
- **Database:** PostgreSQL (`org.postgresql:postgresql`)
- **Validation:** Jakarta Bean Validation (`spring-boot-starter-validation`)
- **Testing:** JUnit 5, Mockito, Spring MockMvc, H2 in PostgreSQL mode (`test` scope)
- **Build Tool:** Apache Maven

## 3. Project Structure

```text
Film-Festival-Submission-SpringBoot/
├── .env.example
├── .gitignore
├── pom.xml
├── README.md
├── postman/
│   └── Film-Festival-Submission-Portal.postman_collection.json
└── src/
    ├── main/
    │   ├── java/edu/sst/filmfestivalsubmissionportal/
    │   │   ├── FilmFestivalSubmissionPortalApplication.java
    │   │   ├── controller/
    │   │   │   ├── FilmEntryController.java
    │   │   │   └── FilmmakerProfileController.java
    │   │   ├── dto/
    │   │   │   ├── FilmEntryCreateRequest.java
    │   │   │   ├── FilmEntryPatchRequest.java
    │   │   │   ├── FilmEntryReplaceRequest.java
    │   │   │   ├── FilmEntryResponse.java
    │   │   │   ├── FilmmakerProfileCreateRequest.java
    │   │   │   ├── FilmmakerProfilePatchRequest.java
    │   │   │   ├── FilmmakerProfileReplaceRequest.java
    │   │   │   └── FilmmakerProfileResponse.java
    │   │   ├── entity/
    │   │   │   ├── FilmEntry.java
    │   │   │   └── FilmmakerProfile.java
    │   │   ├── exception/
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/
    │   │   │   ├── FilmEntryRepository.java
    │   │   │   └── FilmmakerProfileRepository.java
    │   │   └── service/
    │   │       ├── FilmEntryService.java
    │   │       └── FilmmakerProfileService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/edu/sst/filmfestivalsubmissionportal/
        │   ├── FilmFestivalPortalIntegrationTest.java
        │   └── service/
        │       ├── FilmEntryServiceTest.java
        │       └── FilmmakerProfileServiceTest.java
        └── resources/
            └── application-test.properties
```

## 4. Prerequisites

- JDK 17 or higher (JDK 21 supported)
- Maven 3.9+ (or the Maven wrapper distribution if configured on `PATH`)
- PostgreSQL 15+ running locally (default port `5432`)
- Postman or `curl` for manual API verification

## 5. Java and Maven Setup

Verify Java and Maven in your terminal:

```powershell
java -version
mvn -version
```

If `mvn` is not on your global `PATH`, point to your local Maven `bin` folder or run via IntelliJ IDEA's Maven tool window.

## 6. PostgreSQL Installation / Setup

Ensure PostgreSQL is running and accepting TCP connections on port `5432`:

```powershell
pg_isready -h localhost -p 5432
```

*(Note: On this machine PostgreSQL runs an auxiliary service on port `8080`, so this application runs on port `8081` by default.)*

## 7. Database Creation Instructions

Create the dedicated database `film_festival_submission_portal` using `psql` or pgAdmin (this project does **not** reuse any other database):

```sql
CREATE DATABASE film_festival_submission_portal;
```

Or from PowerShell:

```powershell
psql -h localhost -p 5432 -U postgres -c "CREATE DATABASE film_festival_submission_portal;"
```

Tables (`filmmaker_profiles`, `filmmaker_profile_genre_tags`, `film_entries`, `film_entry_tags`) and foreign keys/unique constraints are automatically created/updated by Hibernate (`spring.jpa.hibernate.ddl-auto=update`) when the app connects.

## 8. Environment Variable Configuration

Never hardcode credentials. Either:

**Option A — Create a local `.env` file (recommended, git-ignored):**

Copy `.env.example` to `.env` in the project root and replace `your_postgres_password_here` with your real PostgreSQL password:

```properties
DB_URL=jdbc:postgresql://localhost:5432/film_festival_submission_portal
DB_USERNAME=postgres
DB_PASSWORD=your_postgres_password_here
SERVER_PORT=8081
```

`application.properties` automatically imports `optional:file:.env[.properties]`.

**Option B — Export OS environment variables in PowerShell:**

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/film_festival_submission_portal"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your_password>"
```

## 9. How to Run the Project

```powershell
mvn clean package
mvn spring-boot:run
```

If PostgreSQL credentials are missing or the database does not exist, startup fails fast within ~5 seconds with a clear connection/authentication message instead of hanging requests.

## 10. Application URL and Port

- **Base URL:** `http://localhost:8081`
- **Port:** `8081` (configurable via `SERVER_PORT`)

## 11. All API Endpoints

### Filmmaker Profiles (`/api/profiles`)

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/profiles` | Create filmmaker profile | `201 Created` |
| `GET` | `/api/profiles` | List all filmmaker profiles | `200 OK` |
| `GET` | `/api/profiles/{id}` | Get filmmaker profile by ID | `200 OK` |
| `PUT` | `/api/profiles/{id}` | Replace full filmmaker profile | `200 OK` |
| `PATCH` | `/api/profiles/{id}` | Partially update filmmaker profile | `200 OK` |
| `GET` | `/api/profiles/search?tag={tag}` | Exact, case-insensitive tag search | `200 OK` |

### Film Entries (`/api/listings`)

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/listings` | Create film entry for existing filmmaker | `201 Created` |
| `GET` | `/api/listings` | List all film entries | `200 OK` |
| `GET` | `/api/listings/{id}` | Get film entry by ID | `200 OK` |
| `PUT` | `/api/listings/{id}` | Replace full film entry | `200 OK` |
| `PATCH` | `/api/listings/{id}` | Partially update film entry | `200 OK` |
| `GET` | `/api/listings/search?tag={tag}` | Exact, case-insensitive tag search | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}` | List film entries owned by filmmaker | `200 OK` |

## 12. Request and Response Examples

**Create Filmmaker (`POST /api/profiles`)**

Request:
```json
{
  "name": "Asha Rao",
  "contactEmail": "asha.rao@indiefilms.org",
  "bio": "Independent director focused on coastal stories.",
  "genreTags": ["Drama", "Sci-Fi"]
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "name": "Asha Rao",
  "contactEmail": "asha.rao@indiefilms.org",
  "bio": "Independent director focused on coastal stories.",
  "genreTags": ["drama", "sci-fi"]
}
```

**Create Film Entry (`POST /api/listings`)**

Request:
```json
{
  "title": "Monsoon Echoes",
  "synopsis": "A short drama set along the Western Ghats.",
  "tags": ["Short", "Drama"],
  "filmmakerId": 1
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "title": "Monsoon Echoes",
  "synopsis": "A short drama set along the Western Ghats.",
  "tags": ["short", "drama"],
  "filmmakerId": 1,
  "filmmakerName": "Asha Rao"
}
```

**PATCH Clearing Optional `bio` (`PATCH /api/profiles/1`)**

Request:
```json
{
  "bio": null
}
```
Preserves `name`, `contactEmail`, and `genreTags`, while explicitly setting `bio` to `null`.

## 13. Validation and Error Response Examples

All error responses use a consistent structure without exposing stack traces:

**`400 Bad Request` (Validation failure):**
```json
{
  "timestamp": "2026-12-22T17:45:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/profiles",
  "fieldErrors": {
    "name": "Filmmaker name is required",
    "contactEmail": "Contact email must be a valid email address"
  }
}
```

**`404 Not Found` (Missing profile/entry/owner):**
```json
{
  "timestamp": "2026-12-22T17:45:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Filmmaker profile not found with id: 99999",
  "path": "/api/listings",
  "fieldErrors": {}
}
```

**`409 Conflict` (Duplicate contact email):**
```json
{
  "timestamp": "2026-12-22T17:45:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "A filmmaker profile already exists with contact email: asha.rao@indiefilms.org",
  "path": "/api/profiles",
  "fieldErrors": {}
}
```

## 14. Database Entity Relationships

- `FilmmakerProfile` (`filmmaker_profiles`):
  - `id` (`BIGSERIAL PRIMARY KEY`)
  - `name`, `contact_email` (`UNIQUE NOT NULL`), `bio`
  - `genreTags` stored in `@CollectionTable(name = "filmmaker_profile_genre_tags")` with FK `filmmaker_profile_id` and `UNIQUE (filmmaker_profile_id, genre_tag)`.
- `FilmEntry` (`film_entries`):
  - `id` (`BIGSERIAL PRIMARY KEY`)
  - `title`, `synopsis`
  - `tags` stored in `@CollectionTable(name = "film_entry_tags")` with FK `film_entry_id` and `UNIQUE (film_entry_id, tag)`.
  - `@ManyToOne(fetch = FetchType.LAZY, optional = false)` to `FilmmakerProfile` via non-null foreign key `filmmaker_profile_id`.
- **One-to-Many:** One `FilmmakerProfile` can own many `FilmEntry` rows; queries use `@EntityGraph` to avoid N+1 SQL overhead and map to immutable DTOs without exposing lazy proxies.

## 15. How to Run Automated Tests

Automated tests run against an isolated H2 in-memory database (`MODE=PostgreSQL`) via `src/test/resources/application-test.properties` so your local PostgreSQL database is never modified or wiped:

```powershell
mvn clean test
```

## 16. Postman Collection Instructions

1. Make sure the Spring Boot application is running on `http://localhost:8081`.
2. Open Postman and click **Import** (top left).
3. Choose **Upload Files** (or drag and drop) and select [postman/Film-Festival-Submission-Portal.postman_collection.json](postman/Film-Festival-Submission-Portal.postman_collection.json).
4. Verify the collection variable `baseUrl` is set to `http://localhost:8081`.
5. Click the `...` menu next to **Film Festival Submission Portal (Lab 02)** → **Run collection** → **Run Film Festival Submission Portal (Lab 02)** (or run requests **1 through 10g** sequentially).
   - Requests `1`, `4a`, and `4b` automatically save `profileId`, `filmId1`, and `filmId2` into collection variables so subsequent requests use real database IDs.
   - *(Note: If you run the collection a second time against the same database, change `contactEmail` in Request `1` to a new email so it does not trigger a `409 Conflict` duplicate-email error.)*

## 17. Known Limitations

- PostgreSQL connection must be configured locally via `.env` or environment variables (`DB_USERNAME`, `DB_PASSWORD`) and the `film_festival_submission_portal` database must be created before running against PostgreSQL.
- Delete endpoints are not exposed per Lab 02 specification (`POST`, `GET`, `PUT`, `PATCH`, `search`, and `by-owner` only).
