# User Service

`user-service` is a Spring Boot REST application for managing users. It demonstrates a layered Java service architecture and practical backend concerns including persistence, validation, caching, asynchronous events, containerisation, and CI.

## Implemented features

- REST CRUD operations, paginated listing and criteria search, lookup by email, and password changes under `/api/v1/users`.
- PostgreSQL persistence through Spring Data JPA. The service maps request and entity data to DTOs, hashes passwords, and tracks entity audit fields.
- Jakarta request validation and centralized problem-detail responses for validation and domain errors.
- Spring Cache with Caffeine for lookups by user ID and email, with relevant cache eviction on updates and deletes.
- Apache Kafka producer and consumer examples for user-created and user-deleted events.
- Spring Security is configured for stateless requests, but the current configuration permits all routes; authentication and authorization are not implemented.
- Actuator health, info, and metrics endpoints. The Docker image includes a Java health-check helper.
- JUnit, Mockito, Spring MVC, and JPA tests using H2 for repository tests.
- Docker image built as a non-root runtime image; Compose configurations cover standard, development, test, and remote-debug workflows. A Swarm stack configuration uses Docker secrets.
- GitHub Actions CI runs Maven verification, builds and scans the image with Trivy, and publishes Docker Hub tags on pushes to `main`.

## Main technologies

Java 25, Spring Boot 4.1.3, Maven, Spring MVC, Spring Data JPA, PostgreSQL, Spring Validation, Spring Security, Caffeine, Apache Kafka, Docker, and GitHub Actions.

## Run with Docker Compose

From this directory, create a local environment file and set database credentials:

```sh
cp .env.example .env
```

Then start the service, PostgreSQL, Kafka, and Kafka UI:

```sh
docker compose up --build -d
```

The API is available at `http://localhost:8080`; Kafka UI is at `http://localhost:8081`. PostgreSQL is published on host port `5433`. Check service health at `http://localhost:8080/actuator/health` and API documentation through `http://localhost:8080/swagger-ui.html`.

Stop the Compose services with:

```sh
docker compose down
```

## Run locally

The default `local` profile connects to PostgreSQL at `jdbc:postgresql://localhost:5432/devlab`; Kafka defaults to `localhost:9092`. Start those services and configure any required datasource credentials in the environment, then run from the repository root:

```sh
./mvnw -pl user-service -am spring-boot:run
```

## Development and deployment configurations

The `Makefile` provides Compose targets for development, remote debugging, and running tests in a container (`make dev`, `make debug`, and `make test`). The Swarm stack is defined in `docker-compose-swarm.yml`; it expects an initialized Swarm and externally created `db_username` and `db_password` secrets. Application settings use Spring profiles and environment variables such as `DB_USERNAME`, `DB_PASSWORD`, and `KAFKA_BOOTSTRAP_SERVERS`.

## Run GitHub Actions Locally with `act`

You can use [`act`](https://github.com/nektos/act) to run GitHub Actions workflows locally without pushing changes to GitHub.

**Run User Service CI as a pull request event:**

```bash
act pull_request \
  -W .github/workflows/user-service-ci.yml
```

This simulates a `pull_request` event and executes the corresponding workflow locally using Docker.

**List available workflows and jobs:**

```bash
act -l
```

**Notes:**
- Docker must be running.
- `act` uses Docker containers to simulate GitHub-hosted runners.
- Some GitHub-specific features and services may behave differently locally.
- Local execution does not create an actual GitHub pull request.