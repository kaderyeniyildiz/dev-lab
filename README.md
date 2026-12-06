# DevLab – Development Laboratory

`dev-lab` is a personal software engineering learning and experimentation lab. It explores backend development, distributed systems, cloud technologies, DevOps practices, and AI-assisted development through small, independently evolving modules.

## Repository structure

The repository is a Java 25 Maven multi-module project using Spring Boot 4.1.3 as its parent. The root `pom.xml` aggregates the modules and shares build and test configuration.

| Module | Current purpose and implementation |
| --- | --- |
| [`java-core-lab`](java-core-lab/) | A minimal Java entry point for future core Java experiments. |
| [`user-service`](user-service/) | The most developed module: a Spring Boot REST API for user management with PostgreSQL persistence, validation, caching, Kafka events, Docker configurations, tests, and CI. See its [README](user-service/README.md). |
| [`notification-service`](notification-service/) | A Spring Boot web application starter; notification behavior is not implemented yet. |
| [`spring-integration-lab`](spring-integration-lab/) | A Spring Boot starter module for Spring integration experiments; no integration flows are implemented yet. |
| [`spring-ai-lab`](spring-ai-lab/) | A Spring Boot starter module for AI experiments; no AI integration is implemented yet. |

## Technologies and engineering concepts

- Java 25, Maven, and Spring Boot
- Spring MVC, Spring Data JPA, PostgreSQL, request validation, and structured API error responses in `user-service`
- Spring Cache with Caffeine and Apache Kafka producer/consumer examples
- Docker, Docker Compose, and a Docker Swarm stack with secrets
- GitHub Actions CI for `user-service`, including tests, container build, vulnerability scanning, and image publishing on pushes to `main`
- Automated unit, repository, and controller tests; Actuator health, info, and metrics endpoints

## Development and infrastructure

Build and test all modules from the repository root with the Maven wrapper:

```sh
./mvnw verify
```

For `user-service` setup, local and container-based run instructions, see [`user-service/README.md`](user-service/README.md). Docker, Compose, and Swarm files are located in that module.

## Independent module development

Modules are intended to evolve independently as the lab grows. Some are currently minimal starters, while `user-service` demonstrates a broader set of working application and operations concepts. Descriptions here reflect the code that exists today; planned experiments are not presented as completed features.
