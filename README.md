# Gym CRM

A Spring Core module that handles a gym CRM system. It manages **Trainee**, **Trainer** and **Training** profiles, using in-memory storage that is initialized at startup from a JSON file.

The project is built with plain Spring (no Spring Boot), configured with Java config and annotations, and covered with unit tests.

(EPAM TASK - JAVA SPECIALIZATION)

## Features

- Three services with the operations required by the task:
  - **Trainee:** create, update, delete and select.
  - **Trainer:** create, update and select.
  - **Training:** create and select.
- One DAO per entity, backed by an in-memory `Map`. Each `Map` is an independent Spring bean.
- Initial data loaded from a JSON file through a `BeanPostProcessor`. The file path is set in a `.properties` file using a property placeholder.
- Automatic **username** and **password** generation when creating a Trainee or Trainer profile.
- A **facade** as the single entry point to the services.
- Console interface with one submenu per entity.
- Logging with SLF4J and Logback.
- Unit tests with JUnit 5 and Mockito.

## Tech stack

| Technology | Purpose |
|---|---|
| Java 17 | Language |
| Gradle | Build and dependency management |
| Spring Context 7 | Dependency injection container, annotations and property placeholder |
| Jackson (databind and jsr310) | JSON parsing and date handling |
| SLF4J + Logback | Logging |
| JUnit 5 | Unit testing |
| Mockito | Mocking dependencies in tests |
| Lombok | Configured in the build |

## Architecture

The project follows a layered architecture. Each layer only knows the layer directly below it:

```
ConsoleView  →  GymFacade  →  Services  →  DAOs  →  Map (storage)
                                  ↘
                      UsernameGenerator / PasswordGenerator
```

| Layer | Responsibility |
|---|---|
| **View** | Shows the menu, reads user input and calls the facade. Contains no business logic. |
| **Facade** | Single entry point. Delegates each operation to the corresponding service. |
| **Service** | Business logic: generates ids, usernames and passwords, and validates input. Uses the DAOs. |
| **DAO** | The only access to the storage. Saves, finds, updates, deletes and lists. |
| **Storage** | One `Map<Integer, Entity>` per entity, declared as a Spring bean. |

### Project structure

```
src/main/java/com/gymcrm
├── GymCrmApplication.java       # Entry point
├── config/                      # AppConfig: Spring context and storage beans
├── model/                       # User (abstract), Trainee, Trainer, Training
├── dao/                         # DAO interfaces
│   └── impl/                    # DAO implementations
├── service/                     # Service interfaces
│   └── impl/                    # Service implementations
├── facade/                      # GymFacade
├── storage/                     # DataGym and the initial-data post-processor
├── util/                        # PasswordGenerator and UsernameGenerator
└── view/                        # ConsoleView (console interface)

src/main/resources
├── application.properties       # Path to the data file
└── DataGym.json                 # Initial data

src/test/java/com/gymcrm         # Unit tests, mirroring the main package structure
```

## Task requirements coverage

| Requirement | Implementation |
|---|---|
| Three services with their operations | `TraineeService`, `TrainerService`, `TrainingService` |
| Spring context configured with annotations or Java config | `AppConfig` with `@Configuration` and `@ComponentScan` |
| One DAO per entity on an in-memory `Map`, separate namespace per entity | Three DAOs, each with its own map |
| Storage as a Spring bean, one per `Map` | `traineeStorage`, `trainerStorage` and `trainingStorage` declared with `@Bean` |
| Initialization from a file using bean post-processing | A `BeanPostProcessor` that fills each map according to the bean name |
| File path set with a property placeholder and an external properties file | `@PropertySource` and `@Value("${app.data.file}")` |
| DAOs injected into services with autowiring | `@Autowired` on the service setters |
| Services injected into the facade through the constructor | `GymFacade` constructor |
| Remaining injections done through setters | `@Autowired` setters in DAOs, services, generators and the view |
| Unit tests | Tests for DAOs, services, facade, generators and data loading |
| Proper logging | SLF4J with `debug`, `info`, `warn` and `error` levels |
| Username and password calculation on profile creation | `UsernameGenerator` and `PasswordGenerator` |

## Business rules

### Username

Built from the first name and last name joined by a dot, for example `John.Smith`.

If a Trainee or Trainer with that username already exists, a serial number is appended: `John.Smith1`, `John.Smith2`, and so on. The check is made against **both** profile types.

### Password

A random 10-character alphanumeric string, generated with `SecureRandom`.

### Identifiers

Ids are generated by the system. Each entity has its own numbering: the new id is the highest existing id plus one. Because of this, numbering continues correctly after the initial data is loaded.

## Initial data

At startup the system loads its data from a JSON file whose path is defined in `src/main/resources/application.properties`:

```properties
app.data.file=classpath:DataGym.json
```

File structure, with three lists:

```json
{
  "trainees": [
    {
      "userId": 1,
      "firstName": "Juan",
      "lastName": "Perez",
      "username": "Juan.Perez",
      "password": "aB3dE5gH7j",
      "active": true,
      "specialization": "Cardio",
      "dateOfBirth": "15/03/1995",
      "address": "Calle 1"
    }
  ],
  "trainers": [
    {
      "userId": 1,
      "firstName": "Ana",
      "lastName": "Lopez",
      "username": "Ana.Lopez",
      "password": "xY6zW8vU1t",
      "active": true,
      "specialization": "Yoga"
    }
  ],
  "trainings": [
    {
      "trainingId": 1,
      "traineeId": 1,
      "trainerId": 1,
      "trainingName": "Basic yoga",
      "trainingType": "Yoga",
      "trainingDate": "2026-12-05",
      "trainingDuration": 60
    }
  ]
}
```

The data in the file is sample data. If the file does not exist, is not valid JSON, or contains records without an id or with duplicate ids, **startup fails** with a clear error message.

## Getting started

### Prerequisites

- JDK 17 or higher.

### Steps

```bash
git clone <repository-url>
cd gym-crm
```

Run the tests:

```bash
./gradlew test
```

To start the application, run the `com.gymcrm.GymCrmApplication` class from your IDE.

## Console usage

On startup the main menu is displayed:

```
=== GYM CRM ===
1. Trainees
2. Trainers
3. Trainings
0. Exit
```

Each option opens a submenu:

| Entity | Actions |
|---|---|
| Trainees | Create, list, find by ID, update and delete |
| Trainers | Create, list, find by ID and update |
| Trainings | Create, list and find by ID |

- When a Trainee or Trainer is **created**, the generated id, username and password are displayed.
- When **updating**, the current value is shown in brackets, and leaving a field empty keeps it unchanged.
- Errors (for example, an id that does not exist) are shown as messages and do not stop the program.
- Listings never display the password.

## Testing

The unit tests cover every layer:

| Group | What they verify |
|---|---|
| DAOs | Create, update, delete, find and list, including duplicates, missing ids and null values. They use a real `HashMap`, without Spring. |
| Services | Id, username, password and active-status assignment, and delegation to the DAOs. They use Mockito. |
| Facade | Each method delegates to the right service. |
| Generators | Password length and characters, and username serial suffixes across Trainees and Trainers. |
| Data loading | Filling each map, missing lists, invalid JSON, duplicate ids and missing ids. |

To run them:

```bash
./gradlew test
```

## Design decisions

- **One map per entity, each as a separate bean.** Explicit generic types avoid casts, and each bean name lets the post-processor know which map to fill.
- **Create and update are separate operations.** The DAO validates before inserting: create fails if the id already exists, and update fails if it does not.
- **Lookups return `Optional`.** It forces the caller to handle the "not found" case.
- **`toList` returns a copy.** It prevents callers from modifying the storage by accident.
- **An interface and an implementation for each DAO and service.** It makes it possible to replace dependencies with mocks in tests.
- **The password is never written to logs or listings.** It is shown only once, when the profile is created.
- **Startup fails if the initial data is invalid.** It is better to detect the problem immediately than to work with incomplete data.
