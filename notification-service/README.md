# Notification Service

`notification-service` is a small Spring Boot service for sending notifications through Email, SMS, and Push channels. The initial implementation will send email through Gmail SMTP. SMS and Push will have the shared service structure but will report that they are not supported yet.

The service has no database and does not persist notification requests.

## Scope and behavior

- Email requests provide a recipient (`to`), a `subject`, and a `content` body.
- Configure the Gmail account and authorized sender privately through environment variables; do not put personal addresses in tracked documentation.
- SMS and Push are planned extension points; they do not send messages in the initial version.
- The initial application is for local development, not public deployment.
- See [notification requirements](docs/notification.md), [architecture](docs/architecture.md), and the [API contract](docs/api.md).

## Requirements

- JDK 25, matching the repository Maven configuration.
- Maven Wrapper included at the repository root.
- The generated Gmail App Password configured outside source control before live email delivery is attempted.

## Configuration

The application is intended to read SMTP settings from environment variables. The planned names are:

| Variable | Purpose | Example / note |
|---|---|---|
| `MAIL_HOST` | SMTP server | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP port | `587` |
| `MAIL_USERNAME` | Gmail account used to authenticate | Set in the IntelliJ Run Configuration |
| `MAIL_PASSWORD` | Generated Gmail App Password | Set as a secret in the IntelliJ Run Configuration |
| `MAIL_FROM` | Authorized sender address shown on the message | Initially use the authenticated Gmail address |

These names are bound by the application. The initial SMTP authentication method is the generated Gmail App Password. Spring Boot does not automatically load a plain `.env` file, so provide values through the IntelliJ Run Configuration. Keep `.env` ignored by Git and do not rely on it unless a loader is explicitly configured. A `.env.example` may list variable names with blank values for reference.

Gmail must authorize the account and sender address. The real address belongs only in ignored local configuration. `noreply@example.com` is a documentation placeholder only, not a configured or usable sender. The initial `MAIL_FROM` must be an address authorized for the authenticated Gmail account.

The unauthenticated local server should bind to `127.0.0.1` and should not be exposed to the LAN or public networks. Use Postman or `curl` for manual local API requests. Swagger UI/OpenAPI is optional and is not required for the initial implementation; see [docs/api.md](docs/api.md).

## Run and verify

From the repository root:

```bash
./mvnw -pl notification-service spring-boot:run
./mvnw -pl notification-service test
./mvnw -pl notification-service package
```

The API contract is documented in [docs/api.md](docs/api.md). Tests should use a fake or mocked email transport and must not send real messages.

## Current implementation status

The local MVP is implemented. Email delivery requires valid Gmail SMTP settings from the environment. Automated tests use a fake transport and do not send real email. The service binds to `127.0.0.1` and is not intended for public deployment.
