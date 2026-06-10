# sit-api-round

> A production-ready Spring Boot 3.x REST API implementing the BFHL (Bajaj Finserv Health) API specification.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Running Locally](#running-locally)
- [Running Tests](#running-tests)
- [API Reference](#api-reference)
  - [POST /bfhl](#post-bfhl)
- [Deployment](#deployment)
  - [Render](#render)
  - [Railway](#railway)
- [Code Quality](#code-quality)

---

## Project Overview

Processes an array of mixed-type strings and returns:
- **odd\_numbers** / **even\_numbers** — numeric tokens split by parity (as strings, original order)
- **alphabets** — purely alphabetic tokens, uppercased
- **special\_characters** — tokens that are neither numeric nor alphabetic
- **sum** — total of all numeric values (as String)
- **concat\_string** — all alpha chars collected → reversed → alternating case (starting uppercase)

---

## Tech Stack

| Layer        | Technology                              |
|--------------|-----------------------------------------|
| Language     | Java 17                                 |
| Framework    | Spring Boot 3.2.5                       |
| Build tool   | Maven 3.x                              |
| Lombok       | Boilerplate reduction                   |
| Validation   | Jakarta Bean Validation (Spring Boot)   |
| Testing      | JUnit 5, MockMvc, Mockito, AssertJ      |
| Coverage     | JaCoCo (≥ 90% line coverage enforced)  |

---

## Project Structure

```
src/main/java/com/sushant/sitapi/
├── SitApiApplication.java          # Spring Boot entry point
├── config/
│   └── UserProperties.java         # @ConfigurationProperties binding
├── controller/
│   └── BfhlController.java         # POST /bfhl endpoint
├── dto/
│   ├── BfhlRequest.java
│   └── BfhlResponse.java
├── exception/
│   └── GlobalExceptionHandler.java # @RestControllerAdvice
├── service/
│   └── BfhlService.java            # Interface
├── service/impl/
│   └── BfhlServiceImpl.java        # Business logic
└── util/
    └── DataUtil.java               # Pure helper methods

src/test/java/com/sushant/sitapi/
├── SitApiApplicationTest.java
├── config/UserPropertiesTest.java
├── controller/BfhlControllerIntegrationTest.java
├── service/BfhlServiceImplTest.java
└── util/DataUtilTest.java
```

---

## Prerequisites

- **Java 17** — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/download.cgi)

---

## Configuration

Edit `src/main/resources/application.properties`:

```properties
app.user.full-name=Sushant Kumar Yadav
app.user.email=sushant@example.com
app.user.roll-number=21BCE1234
app.user.dob=17091999
```

> The `user_id` is auto-derived as `fullname_ddmmyyyy` (lowercase, spaces → underscores).

---

## Running Locally

```bash
# Clone the repo
git clone <repo-url>
cd sit-api-round

# Build and start
./mvnw spring-boot:run
```

The server starts on **http://localhost:8080** by default.  
Set the `PORT` environment variable to override:

```bash
PORT=9090 ./mvnw spring-boot:run
```

---

## Running Tests

```bash
# Run tests only
./mvnw test

# Run tests + generate JaCoCo HTML coverage report
./mvnw verify

# Coverage report is at:
# target/site/jacoco/index.html
```

---

## API Reference

### POST /bfhl

**URL:** `POST /bfhl`  
**Content-Type:** `application/json`

#### Request Body

```json
{
    "data": ["a", "1", "334", "4", "R", "$"]
}
```

| Field  | Type            | Required | Description                       |
|--------|-----------------|----------|-----------------------------------|
| `data` | `Array<String>` | Yes      | Mixed array of strings to process |

#### Response Body (HTTP 200)

```json
{
    "is_success": true,
    "user_id": "sushant_kumar_yadav_17091999",
    "email": "sushant@example.com",
    "roll_number": "21BCE1234",
    "odd_numbers": ["1"],
    "even_numbers": ["334", "4"],
    "alphabets": ["A", "R"],
    "special_characters": ["$"],
    "sum": "339",
    "concat_string": "Ra"
}
```

#### Error Responses

| Status | Condition                       |
|--------|---------------------------------|
| `400`  | Missing body / null data / invalid JSON |
| `500`  | Unexpected server error         |

**400 Example:**

```json
{
    "is_success": false,
    "status": 400,
    "error": "Validation Failed",
    "message": "One or more fields are invalid",
    "details": { "data": "data field must not be null" },
    "timestamp": "2024-01-01T00:00:00Z"
}
```

#### Additional Examples

**Only numbers:**
```bash
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -d '{"data":["1","334","4"]}'
# sum: "339", odd: ["1"], even: ["334","4"]
```

**Concat string algorithm:**
```bash
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -d '{"data":["A","ABCD","DOE"]}'
# collected: "AABCDDOE" → reversed: "EODDDCBAA" → alternating: "EoDdCbAa"
```

---

## Deployment

The app builds to a self-contained fat JAR:

```bash
./mvnw clean package -DskipTests
# Output: target/sit-api-round.jar
```

### Render

1. Create a new **Web Service** on [render.com](https://render.com)
2. Connect your GitHub repo
3. Set **Build Command:** `./mvnw clean package -DskipTests`
4. Set **Start Command:** `java -jar target/sit-api-round.jar`
5. Add environment variable: `PORT=8080` (Render injects `PORT` automatically)
6. Set environment variables for user config:
   ```
   APP_USER_FULL_NAME=Sushant Kumar Yadav
   APP_USER_EMAIL=sushant@example.com
   APP_USER_ROLL_NUMBER=21BCE1234
   APP_USER_DOB=17091999
   ```

### Railway

1. Create a new project on [railway.app](https://railway.app)
2. Connect your GitHub repo
3. Railway auto-detects Maven — set the **Start Command** to:
   ```
   java -jar target/sit-api-round.jar
   ```
4. Set the same environment variables as above  
5. Railway injects `PORT` automatically — the app reads it via `${PORT:8080}`

> **Note:** Both Render and Railway require no `Dockerfile` — the Maven fat JAR approach works out of the box.

---

## Code Quality

- **Clean Architecture** — Controller → Service Interface → Service Impl → Util
- **SOLID** — Single responsibility per class, dependency inversion via interfaces
- **Constructor injection** — No `@Autowired` field injection anywhere
- **No code duplication** — Classification logic centralised in `DataUtil`
- **Java Streams** — Used where it improves readability
- **Meaningful naming** — No abbreviations, no magic numbers
- **JaCoCo** enforces ≥ 90% line coverage at `mvn verify`
