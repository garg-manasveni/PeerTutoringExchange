# Peer Tutoring Exchange API

## Project Overview

Peer Tutoring Exchange is a REST API built using Spring Boot that allows students to create tutor profiles and publish tutoring offers.

The application provides CRUD operations, partial updates, tag-based searching, owner-based listing retrieval, pagination, request validation and structured error handling. PostgreSQL is used for persistent data storage.

## Technologies Used

- Java 25
- Spring Boot 4.2.1
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Jakarta Bean Validation
- Postman / Thunder Client for API testing

## Project Structure

```text
src/main/java/edu/sst/peertutoringexchange/
|
|-- PeerTutoringExchangeApplication.java
|
|-- controller/
|   |-- TutorProfileController.java
|   |-- TutoringOfferController.java
|
|-- service/
|   |-- TutorProfileService.java
|   |-- TutoringOfferService.java
|
|-- repository/
|   |-- TutorProfileRepository.java
|   |-- TutoringOfferRepository.java
|
|-- entity/
|   |-- TutorProfile.java
|   |-- TutoringOffer.java
|
|-- dto/
|   |-- TutorProfileCreateRequest.java
|   |-- TutorProfileReplaceRequest.java
|   |-- TutorProfilePatchRequest.java
|   |-- TutorProfileResponse.java
|   |-- TutorProfilePageResponse.java
|   |-- TutoringOfferCreateRequest.java
|   |-- TutoringOfferReplaceRequest.java
|   |-- TutoringOfferPatchRequest.java
|   |-- TutoringOfferResponse.java
|   |-- TutoringOfferPageResponse.java
|   |-- ErrorResponse.java
|
|-- exception/
    |-- TutorProfileNotFoundException.java
    |-- TutoringOfferNotFoundException.java
    |-- DuplicateTutorProfileEmailException.java
    |-- InvalidRequestException.java
    |-- GlobalExceptionHandler.java
```

## Database Configuration

The project uses PostgreSQL.

Create a database named:

```sql
CREATE DATABASE peer_tutoring_exchange;
```

Configure the database connection in `src/main/resources/application.properties`:

```properties
spring.application.name=PeerTutoringExchange
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/peer_tutoring_exchange
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Set the database password as an environment variable before running the application.

For Windows PowerShell:

```powershell
$env:DB_PASSWORD = 'your_postgresql_password'
```

## How to Run the Project

1. Clone the repository.
2. Open the project in VS Code or another Java IDE.
3. Make sure Java 25 and PostgreSQL are installed.
4. Create the PostgreSQL database.
5. Configure the database password environment variable.
6. Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Endpoints

### 1. Tutor Profiles

Base URL: `/api/profiles`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/profiles` | Create a tutor profile |
| GET | `/api/profiles` | Get paginated tutor profiles |
| GET | `/api/profiles/{id}` | Get profile by ID |
| PUT | `/api/profiles/{id}` | Replace a tutor profile |
| PATCH | `/api/profiles/{id}` | Partially update a profile |
| GET | `/api/profiles/search?tag=Java` | Search profiles by tag with pagination |

### 2. Tutoring Offers

Base URL: `/api/listings`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/listings` | Create a tutoring offer |
| GET | `/api/listings` | Get paginated tutoring offers |
| GET | `/api/listings/{id}` | Get offer by ID |
| PUT | `/api/listings/{id}` | Replace a tutoring offer |
| PATCH | `/api/listings/{id}` | Partially update an offer |
| GET | `/api/listings/search?tag=Python` | Search offers by tag with pagination |
| GET | `/api/listings/by-owner/{ownerId}` | Get paginated offers by tutor ID |

## Pagination

GET collection, search and owner-based endpoints support pagination.

| Parameter | Default | Validation |
|---|---|---|
| page | 0 | Must be 0 or greater |
| size | 10 | Must be between 1 and 100 |

Example requests:

```text
GET /api/profiles?page=0&size=10
GET /api/profiles/search?tag=Java&page=0&size=5
GET /api/listings?page=0&size=10
GET /api/listings/search?tag=Python&page=0&size=5
GET /api/listings/by-owner/1?page=0&size=10
```

Paginated responses contain:

- content: List of resources on the current page.
- page: Current page number.
- size: Requested page size.
- totalElements: Total matching records.
- totalPages: Total number of pages.
- first: Whether this is the first page.
- last: Whether this is the last page.

For empty results, totalPages is 0 and both first and last are true.

Results are sorted by ID in ascending order.

## Data Models

### TutorProfile

- id: Generated unique identifier.
- name: Tutor's name.
- email: Unique contact email.
- bio: Tutor's introduction.
- tags: Set of subject tags.

### TutoringOffer

- id: Generated unique identifier.
- title: Title of the tutoring offer.
- description: Topic details and learner level.
- tags: Set of topic tags.
- owner: Reference to an existing TutorProfile.

### Entity Relationship

One tutor profile can have multiple tutoring offers. Each tutoring offer belongs to one existing tutor profile.

The relationship is implemented using JPA `@ManyToOne`.

## DTO Design

Separate DTOs are used for each resource to keep API requests and responses independent of database entities.

The project includes:

- Create Request DTOs.
- Replace Request DTOs.
- Patch Request DTOs.
- Response DTOs.
- Pagination Response DTOs.
- Error Response DTO.

Controllers accept request DTOs and return response DTOs. Entities are handled by the service and repository layers.

## Request Validation

Jakarta Bean Validation is used to validate incoming requests.

| Field | Validation |
|---|---|
| Profile name | Required, 2–100 characters |
| Contact email | Required, valid email, maximum 254 characters |
| Bio | Required, 5–1000 characters |
| Listing title | Required, 2–100 characters |
| Listing description | Required, 5–1000 characters |
| Tags | Required for create/replace, maximum 10 tags |
| Individual tag | Nonblank, 1–40 characters |
| Owner ID | Required and positive |

String values are trimmed before processing.

Invalid request bodies, path variables and query parameters are rejected with appropriate HTTP 400 responses before data mutation.

## PATCH Behaviour

PATCH updates only the fields provided in the request.

- Fields not provided remain unchanged.
- Explicit null values for required fields are rejected.
- An empty tags array clears the existing tags.
- An empty JSON object is accepted as a no-op.
- Invalid supplied values are rejected before updating the entity.

## Error Handling

Custom exceptions and a global exception handler provide consistent error responses.

| Scenario | HTTP Status |
|---|---|
| Resource created successfully | 201 Created |
| Successful read or update | 200 OK |
| Invalid input or validation failure | 400 Bad Request |
| Resource or owner not found | 404 Not Found |
| Duplicate tutor email | 409 Conflict |
| Unsupported HTTP method | 405 Method Not Allowed |
| Unsupported media type | 415 Unsupported Media Type |
| Unexpected server error | 500 Internal Server Error |

Error responses contain:

- status: HTTP status code.
- message: Description of the error.
- path: Request URI.
- errors: Field-level validation details when applicable.

## Database Pagination and Searching

Spring Data JPA repositories are used for database-level pagination.

Tag-based searches use distinct results and count queries to avoid duplicate records. Searching is case-insensitive and matches complete tags.

Owner-based listing retrieval supports pagination and returns a 404 response if the specified owner does not exist.

## API Verification

API verification should cover the following scenarios:

- Creating, retrieving and updating tutor profiles.
- Creating, retrieving and updating tutoring offers.
- Pagination with default and custom page and size values.
- Tag-based searches and empty search results.
- Owner-based tutoring offer retrieval.
- Invalid request bodies and field validation.
- Invalid path variables and query parameters.
- PATCH requests with omitted fields, explicit nulls and empty tags.
- Empty PATCH requests.
- Duplicate tutor email handling.
- Missing profiles, tutoring offers and owners.
- Malformed JSON and incorrect parameter types.
- Consistent error response structure.

## Conclusion

The Peer Tutoring Exchange API demonstrates RESTful API development using Spring Boot, layered architecture, DTO-based request and response handling, JPA entity relationships, PostgreSQL persistence, request validation, database pagination and centralized exception handling.