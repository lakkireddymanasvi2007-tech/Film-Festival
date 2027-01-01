# Film Festival Submission Portal (Lab 03)

A RESTful Spring Boot backend for managing **Filmmaker Profiles** and **Film Entries**, featuring Jakarta Bean Validation, database-level pagination, custom domain exceptions, and centralized `ErrorResponse` handling backed by PostgreSQL and Spring Data JPA/Hibernate.

---

## 1. Project Overview

The Film Festival Submission Portal allows filmmakers to register profiles (with unique contact emails, biographies, and genre tags) and submit/manage film entries linked to their profiles. Lab 03 extends Lab 02 with strict request/parameter validation, consistent whitespace trimming, PATCH null-vs-omitted enforcement, paginated collection endpoints sorted by ID ascending, custom exception classes, and standardized error responses.

## 2. Technology Stack

- **Java:** 17 target compatibility
- **Framework:** Spring Boot `4.1.2`
- **Web:** Spring WebMVC (`spring-boot-starter-webmvc`)
- **Validation:** Jakarta Bean Validation (`spring-boot-starter-validation`)
- **Persistence:** Spring Data JPA + Hibernate (`spring-boot-starter-data-jpa`)
- **Database:** PostgreSQL (`org.postgresql:postgresql`)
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
    │   │   │   ├── ErrorResponse.java
    │   │   │   ├── FilmEntryCreateRequest.java
    │   │   │   ├── FilmEntryPageResponse.java
    │   │   │   ├── FilmEntryPatchRequest.java
    │   │   │   ├── FilmEntryReplaceRequest.java
    │   │   │   ├── FilmEntryResponse.java
    │   │   │   ├── FilmmakerProfileCreateRequest.java
    │   │   │   ├── FilmmakerProfilePageResponse.java
    │   │   │   ├── FilmmakerProfilePatchRequest.java
    │   │   │   ├── FilmmakerProfileReplaceRequest.java
    │   │   │   └── FilmmakerProfileResponse.java
    │   │   ├── entity/
    │   │   │   ├── FilmEntry.java
    │   │   │   └── FilmmakerProfile.java
    │   │   ├── exception/
    │   │   │   ├── DuplicateFilmmakerProfileEmailException.java
    │   │   │   ├── FilmEntryNotFoundException.java
    │   │   │   ├── FilmmakerProfileNotFoundException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── InvalidRequestException.java
    │   │   ├── repository/
    │   │   │   ├── FilmEntryRepository.java
    │   │   │   └── FilmmakerProfileRepository.java
    │   │   ├── service/
    │   │   │   ├── FilmEntryService.java
    │   │   │   ├── FilmmakerProfileService.java
    │   │   │   └── ServiceValidationHelper.java
    │   │   └── validation/
    │   │       ├── PatchNonNullFieldsValidator.java
    │   │       ├── TrimmedSize.java
    │   │       ├── TrimmedSizeValidator.java
    │   │       └── ValidPatchNonNullFields.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/edu/sst/filmfestivalsubmissionportal/
        │   ├── FilmFestivalPortalIntegrationTest.java
        │   ├── exception/
        │   │   └── GlobalExceptionHandlerTest.java
        │   └── service/
        │       ├── FilmEntryServiceTest.java
        │       └── FilmmakerProfileServiceTest.java
        └── resources/
            └── application-test.properties
```

## 4. Prerequisites & PostgreSQL Setup

- JDK 17 or higher
- Apache Maven 3.9+ (or Maven wrapper distribution)
- PostgreSQL 15+ running locally on port `5432`
- Postman or `curl` for manual API verification

Verify PostgreSQL is accepting connections and create the database:

```powershell
pg_isready -h localhost -p 5432
psql -h localhost -p 5432 -U postgres -c "CREATE DATABASE film_festival_submission_portal;"
```

Copy `.env.example` to `.env` in the project root (`.env` is git-ignored) and set your PostgreSQL credentials:

```properties
DB_URL=jdbc:postgresql://localhost:5432/film_festival_submission_portal
DB_USERNAME=postgres
DB_PASSWORD=<your_postgres_password>
SERVER_PORT=8081
```

Or set OS environment variables in PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/film_festival_submission_portal"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<your_postgres_password>"
```

## 5. How to Run the Application

```powershell
mvn clean package
mvn spring-boot:run
```

The application starts on `http://localhost:8081` (configurable via `SERVER_PORT`).

## 6. Validation Rules

All string inputs are validated after trimming whitespace:

| Field | Create (`POST`) & Replace (`PUT`) | Patch (`PATCH`) |
|---|---|---|
| `name` / `title` | Required, nonblank, 2–100 chars after trimming | Optional; if provided, non-null, nonblank, 2–100 chars after trimming |
| `contactEmail` | Required, nonblank, valid email format, max 254 chars | Optional; if provided, non-null, nonblank, valid email, max 254 chars |
| `bio` / `synopsis` | Required, nonblank, 5–1000 chars after trimming | Optional; if provided, non-null, nonblank, 5–1000 chars after trimming |
| `genreTags` / `tags` | Array required, 0–10 elements; each tag nonblank, 1–40 chars after trimming | Optional; if provided, non-null (`[]` clears tags), 0–10 elements, each 1–40 chars after trimming |
| `filmmakerId` | Required, positive integer (`> 0`) | Optional; if provided, non-null and positive integer (`> 0`) |

Additional PATCH and endpoint rules:
- Empty JSON object `{}` on `PATCH` is a valid no-op returning HTTP `200 OK`.
- Omitted PATCH properties remain unchanged; explicit `null` for required fields is rejected with HTTP `400 Bad Request`.
- Path variables (`id`, `ownerId`) must be positive integers (`> 0`).
- Search `tag` query parameter is required, nonblank, and 1–40 characters after trimming.

## 7. Pagination Rules

All 5 collection endpoints perform database-level pagination sorted by generated `id` ascending:

- `GET /api/profiles`
- `GET /api/profiles/search`
- `GET /api/listings`
- `GET /api/listings/search`
- `GET /api/listings/by-owner/{ownerId}`

Query parameters:
- `page`: default `0`, minimum `0`
- `size`: default `10`, minimum `1`, maximum `100`

Out-of-range pages return HTTP `200 OK` with an empty `content` array and accurate `totalElements` and `totalPages`. When there are zero matching records, `totalPages` is `0`, `first` is `true`, and `last` is `true`.

## 8. All API Endpoints (13 Routes)

### Filmmaker Profiles (`/api/profiles`)

| Method | Endpoint | Controller Method | Success Status |
|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `201 Created` |
| `GET` | `/api/profiles?page=0&size=10` | `findAll` | `200 OK` |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` |
| `GET` | `/api/profiles/search?tag={tag}&page=0&size=10` | `searchByTag` | `200 OK` |

### Film Entries (`/api/listings`)

| Method | Endpoint | Controller Method | Success Status |
|---|---|---|---|
| `POST` | `/api/listings` | `create` | `201 Created` |
| `GET` | `/api/listings?page=0&size=10` | `findAll` | `200 OK` |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` |
| `GET` | `/api/listings/search?tag={tag}&page=0&size=10` | `searchByTag` | `200 OK` |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | `findByOwnerId` | `200 OK` |

## 9. Request & Paginated Response Examples

**Create Filmmaker (`POST /api/profiles`)**

```json
{
  "name": "Asha Rao",
  "contactEmail": "asha.rao@indiefilms.org",
  "bio": "Independent director focused on coastal stories.",
  "genreTags": ["Drama", "Documentary"]
}
```

**Paginated Filmmaker Response (`GET /api/profiles?page=0&size=10`)**

```json
{
  "content": [
    {
      "id": 1,
      "name": "Asha Rao",
      "contactEmail": "asha.rao@indiefilms.org",
      "bio": "Independent director focused on coastal stories.",
      "genreTags": ["drama", "documentary"]
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

**Create Film Entry (`POST /api/listings`)**

```json
{
  "title": "Monsoon Echoes",
  "synopsis": "A short drama set along the Western Ghats.",
  "tags": ["Short", "Documentary"],
  "filmmakerId": 1
}
```

**Paginated Film Entry Response (`GET /api/listings/search?tag=documentary&page=0&size=10`)**

```json
{
  "content": [
    {
      "id": 1,
      "title": "Monsoon Echoes",
      "synopsis": "A short drama set along the Western Ghats.",
      "tags": ["short", "documentary"],
      "filmmakerId": 1,
      "filmmakerName": "Asha Rao"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

**Clear Tags via PATCH (`PATCH /api/profiles/1`)**

```json
{
  "genreTags": []
}
```

## 10. Error Response Format

All errors return `edu.sst.filmfestivalsubmissionportal.dto.ErrorResponse` with exact fields `status`, `message`, `path`, and `errors`:

**`400 Bad Request` (Body Validation Failure)**
```json
{
  "status": 400,
  "message": "Request validation failed",
  "path": "/api/profiles",
  "errors": {
    "name": "Filmmaker name must be between 2 and 100 characters after trimming",
    "contactEmail": "Contact email must be a valid email address"
  }
}
```

**`404 Not Found` (Missing Profile, Film Entry, or Owner)**
```json
{
  "status": 404,
  "message": "Filmmaker profile not found with id: 99999",
  "path": "/api/listings/by-owner/99999",
  "errors": {}
}
```

**`409 Conflict` (Duplicate Contact Email)**
```json
{
  "status": 409,
  "message": "A filmmaker profile already exists with contact email: asha.rao@indiefilms.org",
  "path": "/api/profiles",
  "errors": {}
}
```

**`500 Internal Server Error` (`catchAll`)**
```json
{
  "status": 500,
  "message": "Internal server error",
  "path": "/api/profiles",
  "errors": {}
}
```

## 11. How to Run Automated Tests

Automated tests run against an isolated H2 in-memory database (`MODE=PostgreSQL`) configured in `src/test/resources/application-test.properties`:

```powershell
mvn clean test
mvn clean package
```

## 12. Postman Collection Instructions

1. Start the application on `http://localhost:8081`.
2. Open Postman and import [postman/Film-Festival-Submission-Portal.postman_collection.json](postman/Film-Festival-Submission-Portal.postman_collection.json).
3. Ensure the `baseUrl` collection variable is set to `http://localhost:8081`.
4. Run the collection sequentially via **Collection Runner**. Requests `1`, `4a`, and `4b` automatically populate `profileId`, `filmId1`, and `filmId2`.
   *(If re-running against the same PostgreSQL database, clear tables or use a fresh email in Request `1`.)*
