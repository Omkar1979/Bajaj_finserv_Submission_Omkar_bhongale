# BFHL REST API

Spring Boot 3 REST API that processes a mixed array of strings and returns categorized numeric, alphabetic, and special-character data.

## Tech Stack

- Java 17
- Spring Boot 3.4
- Spring Web, Validation, Lombok
- JUnit 5, Mockito, JaCoCo
- Docker + Render

## API Endpoints

| Method | Endpoint  | Description              |
|--------|-----------|--------------------------|
| POST   | `/bfhl`   | Process input data array |
| GET    | `/health` | Health check             |

### POST `/bfhl`

**Header:** `X-Request-Id` (required)

**Request:**
```json
{
  "data": ["A", "1", "22", "$", "B", "7"]
}
```

**Response:** Returns `is_success`, `request_id`, categorized values, counts, `summary`, and `processing_time_ms`.

## Local Setup

```bash
./mvnw clean verify
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd clean verify
java -jar target\Bajaj_Finserv_Submission-0.0.1-SNAPSHOT.jar
```

**Test request:**

```bash
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -H "X-Request-Id: REQ-1001" \
  -d '{"data": ["A", "1", "22", "$", "B", "7"]}'
```

## Deploy on Render

1. Push this repository to GitHub.
2. In Render, create a new **Blueprint** and connect the repo.
3. Render uses `render.yaml` and `Dockerfile` to build and deploy the service.
4. Health check path: `/health`

## Project Structure

```
src/main/java/.../
├── controller/     # REST endpoints
├── service/        # Business logic
├── dto/            # Request/response models
└── exception/      # Global exception handling
```
