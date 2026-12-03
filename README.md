# Gym CRM (Hibernate)

Gym CRM back end built with **Spring Boot** and **Hibernate (JPA)**. It manages **Trainee**, **Trainer** and **Training** profiles on top of an in-memory H2 database, with authentication required on every operation except profile creation.

This is the persistence evolution of the Spring Core version of the project: the in-memory maps were replaced by a relational model, and the DAOs now use Hibernate through the JPA `EntityManager`.

(This is a EPAM TASK)

## Features

- Create **Trainee** and **Trainer** profiles with a generated username (`First.Last`, with a numeric suffix when taken) and a random 10-character password.
- Username and password authentication, required by every operation except profile creation.
- Select a profile by username, update it, and change its password.
- Activate / deactivate a profile (a toggle: not idempotent).
- Delete a Trainee by username, with a cascade delete of its trainings.
- List Trainee trainings by username and optional criteria: date range, trainer name, training type.
- List Trainer trainings by username and optional criteria: date range, trainee name.
- Add trainings.
- List the active trainers not yet assigned to a given Trainee.
- Replace a Trainee's list of trainers.
- Required-field validation before creating or updating anything (Bean Validation).
- Logging with SLF4J and Logback, to console and to a rolling file. Passwords are never logged.

## Tech stack

| Technology | Use |
|---|---|
| Java 17 | Language |
| Spring Boot 4 | Application, dependency injection, transactions |
| Hibernate / Jakarta Persistence | ORM, accessed through `EntityManager` |
| H2 | In-memory database |
| Hibernate Validator | Required-field validation |
| Lombok | Boilerplate reduction in entities |
| JUnit 5 and Mockito | Unit and integration tests |
| JaCoCo | Coverage report and 80% line coverage check |
| Gradle | Build |

## Architecture

```
Service (@Transactional, business rules, authentication)  →  DAO (EntityManager)  →  H2
```

| Layer | Responsibility |
|---|---|
| **Service** | Business rules, validation, authentication and transaction boundaries. |
| **DAO** | Persistence access only: JPQL queries and `EntityManager` operations. No transactions. |
| **Model** | JPA entities. |

### Project structure

```
src/main/java/com/gymcrm
├── GymCrmApplication.java
├── config/       # DemoRunner (optional demo, profile "demo")
├── model/        # User, Trainee, Trainer, Training, TrainingType
├── dao/          # DAO interfaces
│   └── impl/     # AbstractDao and the implementations
├── service/      # Service interfaces
│   └── impl/     # Service implementations
└── util/         # PasswordGenerator, UsernameGenerator, EntityValidator

src/main/resources
├── application.properties
├── logback.xml
└── data.sql      # TrainingType seed data
```

## Data model

- `User` has a one-to-one relationship with `Trainee` and with `Trainer` (composition).
- `Trainee` and `Trainer` have a **many-to-many** relationship (`trainee_trainer`).
- `Training` references one `Trainee`, one `Trainer` and one `TrainingType`.
- `TrainingType` is a constant, immutable (`@Immutable`) table seeded from `data.sql`: Fitness, Yoga, Zumba, Stretching, Resistance. The application cannot modify it.
- Each table has its own primary key. Dates use `java.time.LocalDate`, the training duration is a number and `is_active` is a boolean.

## Business rules

- **Username:** `FirstName.LastName`. If it already exists among trainees **or** trainers, a serial number is appended (`John.Smith1`, `John.Smith2`...).
- **Password:** 10 random alphanumeric characters generated with `SecureRandom`.
- **Authentication:** every service method except `create` receives the username and password and fails with `SecurityException` when they do not match.
- **Validation:** required fields are checked before any create or update; invalid data raises `IllegalArgumentException`.
- **Adding a training:** the caller must be the Trainee or the Trainer of that training. The training type is the trainer's specialization.
- **Activation:** each call flips the current state, so it is not idempotent.
- **Deleting a Trainee:** hard delete, with a cascade to its trainings.

## Getting started

### Requirements

- JDK 17 or later.

### Run the tests

```bash
./gradlew test
```

The JaCoCo report is generated at `build/reports/jacoco/test/html/index.html`.

### Full build

```bash
./gradlew clean build
```

The build runs every test and fails if line coverage drops below 80%.

### Run the demo

An optional `CommandLineRunner` creates profiles, adds a training and runs the main operations, logging each step. It only runs with the `demo` profile:

```bash
./gradlew bootRun --args="--spring.profiles.active=demo"
```

Logs are written to the console and to `logs/gym-crm.log`.

## Testing

- **Unit tests (Mockito):** every service in isolation, plus the username generator, the validator and the shared account logic.
- **DAO tests:** `@SpringBootTest` with `@Transactional` (rolled back after each test) against H2, covering the optional-criteria queries.
- **Integration test:** the complete flow through the services against the real database.

## Design decisions

- **`EntityManager` in the DAOs** instead of repositories, with a generic `AbstractDao` that holds the shared CRUD logic.
- **JPQL with optional parameters** for the criteria searches, using `join fetch` so results can be read outside the transaction.
- **`@Transactional` in the services**, with `readOnly = true` on reads.
- **Interface segregation:** `TrainingDao` and `TrainingTypeDao` do not expose operations the application must not perform.
- **Single source of truth for common logic:** `UserAccountSupport` holds what Trainee and Trainer share (credentials, names, activation).
- **Both sides of bidirectional relations** are kept in sync when a training is added.
- **Plain-text passwords:** the requirements do not ask for hashing. A production system would store a salted hash.

