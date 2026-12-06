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
- GitHub Actions CI runs Maven verification (including Checkstyle), builds and scans the Docker image with Trivy, and publishes Docker Hub tags on pushes to `main`.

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

## GitHub Actions and CI/CD

Workflow definitions live in the repository-level `.github/workflows/` directory. The User Service CI workflow targets this module and its root Maven parent.

### User Service CI

`User Service CI` runs on pushes and pull requests targeting `main`, and can also be started manually with GitHub's **Run workflow** button (`workflow_dispatch`). A change filter checks `user-service/**`, root `pom.xml`, and the CI workflow file. The build job runs for matching changes or any manual dispatch; otherwise it is skipped. A stable `CI` job reports success for a successful run or a skipped build, and fails if change detection or the build job fails. Runs for the same workflow and ref are grouped, with older in-progress runs cancelled.

The build job checks out the repository, sets up Temurin JDK 25 with Maven caching, and runs:

```sh
mvn -B -ntp -pl user-service -am clean verify
```

This runs the module's tests and Maven Checkstyle check. Checkstyle uses `user-service/config/checkstyle/checkstyle.xml`, checks main sources (not test sources), and fails verification on violations. CI then builds `user-service:ci` from the repository root using `user-service/Dockerfile`, and scans the image with Trivy for HIGH and CRITICAL OS and library vulnerabilities. Unfixed vulnerabilities are ignored; findings at those severities fail the job.

Only a push to `main` logs in to Docker Hub and publishes the image as both `${DOCKERHUB_USERNAME}/user-service:${GITHUB_SHA}` and `${DOCKERHUB_USERNAME}/user-service:latest`. Pull requests and manual runs still build and scan the image but do not publish it. Configure the repository variable `DOCKERHUB_USERNAME` and secret `DOCKERHUB_TOKEN` for publishing. The workflow grants read access to contents and pull requests.

### Scheduled automation

- **Weekly Image Security Scan** runs Mondays at 00:00 UTC (`0 0 * * 1`) or by manual dispatch. It logs in to Docker Hub, pulls the `latest` User Service image, then applies the same Trivy vulnerability types, severities, and failure policy described above. It requires `DOCKERHUB_USERNAME` and `DOCKERHUB_TOKEN`; its permission is contents read.
- **Stale Issues and PRs** runs daily at 00:00 UTC (`0 0 * * *`) or by manual dispatch. The `actions/stale` action marks issues and pull requests stale after 30 days of inactivity. Automatic closing is disabled (`days-before-close: -1`). It requires issues and pull-request write permissions.
- **Export CI Telemetry** runs when either User Service CI or Weekly Image Security Scan completes, regardless of its conclusion. The OpenTelemetry CI/CD action exports the run trace to Honeycomb over OTLP gRPC at `grpc://api.honeycomb.io:443/`, using `HONEYCOMB_OTLP_HEADERS` and the workflow run ID. It has contents read and actions read permissions.

### Run workflows locally with `act`

[`act`](https://github.com/nektos/act) uses Docker to simulate GitHub Actions locally. From the repository root, list workflows and jobs with:

```sh
act -l
```

Run the User Service CI as a pull request event with:

```sh
act pull_request -W .github/workflows/user-service-ci.yml
```

Docker must be running. Local runner behavior and GitHub-specific services may differ from GitHub-hosted runs. The CI workflow's Docker Hub publishing condition is restricted to a push event on `main`; running it locally does not publish an image under the pull request command above.
