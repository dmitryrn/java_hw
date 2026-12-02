# Media Portal CMS

Spring Boot backend for a multi-format media portal.

## Stack

- Java 21 and Spring Boot 4.0.8
- PostgreSQL for persistent content and users
- Redis for caching, view counters, and popularity rankings
- Spring Security with JWT authentication
- Swagger/OpenAPI documentation

## Start dependencies

Docker is required for PostgreSQL and Redis:

```bash
docker compose up -d
```

## Run the application

```bash
./mvnw spring-boot:run
```

Run all tests (requires a running Docker daemon for the PostgreSQL integration tests):

```bash
./mvnw test
```

Run only the registration integration tests:

```bash
./mvnw -Dtest=RegistrationIntegrationTest test
```

Testcontainers starts a temporary PostgreSQL container; the tests use a real HTTP
server and clear the test users before and after each scenario. Redis is not
needed for registration. The malformed JSON scenario currently exposes a bug:
the endpoint returns 401 instead of the expected 400.

## Documentation

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Authentication endpoints

### Register

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "username": "editor",
  "password": "password123"
}
```

The response has status `201 Created` and contains the new user's ID and username:

```json
{
  "id": "7c7a5b12-7cbe-4a02-9c4d-65c0d3076a3e",
  "username": "editor"
}
```

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "editor",
  "password": "password123"
}
```

Use the returned token for content management requests:

```text
Authorization: Bearer <token>
```

## Content endpoints

| Method | Endpoint | Access |
|---|---|---|
| `POST` | `/api/content` | Authenticated |
| `GET` | `/api/content` | Public |
| `GET` | `/api/content/{id}` | Public |
| `PUT` | `/api/content/{id}` | Authenticated |
| `DELETE` | `/api/content/{id}` | Authenticated |
| `POST` | `/api/content/{id}/views` | Public |
| `GET` | `/api/content/popular` | Public |

Filter the list by type:

```text
GET /api/content?type=ARTICLE
GET /api/content?type=VIDEO
GET /api/content?type=PODCAST
```

### Article

```json
{
  "type": "ARTICLE",
  "title": "Introduction to Spring Boot",
  "text": "Article content",
  "author": "John Doe",
  "publicationDate": "2026-10-20"
}
```

### Video

```json
{
  "type": "VIDEO",
  "title": "Spring Boot Tutorial",
  "url": "https://example.com/video",
  "durationSeconds": 1200
}
```

### Podcast

```json
{
  "type": "PODCAST",
  "title": "Java Podcast",
  "audioUrl": "https://example.com/podcast.mp3",
  "episodes": [
    {
      "number": 1,
      "title": "Introduction",
      "durationSeconds": 1800
    }
  ]
}
```

`POST /api/content/{id}/views` increments both the total view counter and
the current-hour Redis sorted-set ranking. `GET /api/content/popular` returns
the most-viewed content for the current UTC hour.
