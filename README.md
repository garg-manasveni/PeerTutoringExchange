# Peer Tutoring Exchange API

## Project Overview

Peer Tutoring Exchange is a REST API built using Spring Boot that allows students to create tutor profiles and publish tutoring offers.

The application provides CRUD operations, tag-based searching and owner-based listing retrieval. It uses PostgreSQL for persistent data storage.

## Technologies Used

- Java 25
- Spring Boot 4.2.1
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Jakarta Bean Validation
- Postman (API testing)

## Project Structure

```text
src/main/java/edu/sst/peertutoringexchange/
│
├── PeerTutoringExchangeApplication.java
│
├── controller/
│   ├── TutorProfileController.java
│   └── TutoringOfferController.java
│
├── service/
│   ├── TutorProfileService.java
│   └── TutoringOfferService.java
│
├── repository/
│   ├── TutorProfileRepository.java
│   └── TutoringOfferRepository.java
│
├── entity/
│   ├── TutorProfile.java
│   └── TutoringOffer.java
│
└── dto/
    ├── TutorProfileCreateRequest.java
    ├── TutorProfileReplaceRequest.java
    ├── TutorProfilePatchRequest.java
    ├── TutorProfileResponse.java
    ├── TutoringOfferCreateRequest.java
    ├── TutoringOfferReplaceRequest.java
    ├── TutoringOfferPatchRequest.java
    └── TutoringOfferResponse.java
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
6. Run the application using:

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
| GET | `/api/profiles` | Get all tutor profiles |
| GET | `/api/profiles/{id}` | Get profile by ID |
| PUT | `/api/profiles/{id}` | Replace a tutor profile |
| PATCH | `/api/profiles/{id}` | Partially update a profile |
| GET | `/api/profiles/search?tag=Java` | Search profiles by tag |

### 2. Tutoring Offers

Base URL: `/api/listings`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/listings` | Create a tutoring offer |
| GET | `/api/listings` | Get all tutoring offers |
| GET | `/api/listings/{id}` | Get offer by ID |
| PUT | `/api/listings/{id}` | Replace a tutoring offer |
| PATCH | `/api/listings/{id}` | Partially update an offer |
| GET | `/api/listings/search?tag=Python` | Search offers by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Get offers by tutor ID |

## Data Models

### TutorProfile

- id: Generated unique identifier
- name: Tutor's name
- email: Unique contact email
- bio: Tutor's introduction
- tags: Set of subject tags

### TutoringOffer

- id: Generated unique identifier
- title: Title of the tutoring offer
- description: Topic details and learner level
- tags: Set of topic tags
- owner: Reference to an existing TutorProfile

### Entity Relationship

One tutor profile can have multiple tutoring offers. Each tutoring offer belongs to one existing tutor profile.

The relationship is implemented using JPA `@ManyToOne`.

## DTO Design

Separate DTOs are used for each resource to keep API requests and responses independent of database entities.

For both TutorProfile and TutoringOffer, the project includes:

- Create Request DTO
- Replace Request DTO
- Patch Request DTO
- Response DTO

Controllers accept request DTOs and return response DTOs. Entities are handled by the service and repository layers.

## Validation and Error Handling

The API handles the following cases:

| Scenario | HTTP Status |
|---|---|
| Resource created successfully | 201 Created |
| Successful read or update | 200 OK |
| Invalid input | 400 Bad Request |
| Resource or owner not found | 404 Not Found |
| Duplicate tutor email | 409 Conflict |

Empty search results return an empty JSON array.

Tag searching is case-insensitive and matches complete tags.

## PATCH Behaviour

PATCH updates only the fields provided in the request.

Fields not provided remain unchanged. Explicit `null` values are also treated as unchanged by the current implementation.

An empty string for required fields such as name, email, title or description is rejected.

An empty tags array can be used to clear the existing tags.

## API Verification

The APIs were tested using Postman.

The following scenarios were verified:

- Creating tutor profiles and tutoring offers.
- Retrieving all resources and individual resources.
- Replacing resources using PUT.
- Updating individual fields using PATCH.
- Checking that unchanged fields are preserved.
- Searching by tags using different letter cases.
- Handling searches with no matching results.
- Detecting duplicate email addresses.
- Handling missing profiles and tutoring offers.
- Rejecting invalid input.
- Checking that tutoring offers cannot be created with a nonexistent owner.
- Retrieving tutoring offers by owner ID.
- Verifying database persistence after restarting the application.

## Conclusion

The Peer Tutoring Exchange API demonstrates RESTful API development using Spring Boot, layered architecture, DTO-based request and response handling, JPA entity relationships, PostgreSQL persistence and API validation.