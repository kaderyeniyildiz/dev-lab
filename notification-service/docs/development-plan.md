# Development Plan

This is the proposed order for implementing the agreed initial scope. Update it as work is completed or decisions change.

## Phase 1: Implement the agreed contract

- Implement the agreed routes and request/response shapes in [api.md](api.md): email sending is synchronous and returns `200 OK` when SMTP accepts the message; unsupported SMS and Push return `501 Not Implemented`.
- Implement `NotificationService.send(String to, String subject, String content)` for each channel and dispatch explicitly as described in [architecture.md](architecture.md). Keep HTTP status mapping in the controller/API layer.
- Use the common error fields and error codes defined in [api.md](api.md).
- Use the Gmail account and external SMTP configuration in [decisions/0001-email-delivery.md](decisions/0001-email-delivery.md), including the generated App Password and STARTTLS on port `587`.
- Keep the unauthenticated initial application local by binding the web server to loopback (`127.0.0.1`); do not expose it to the LAN or public networks.
- Spring Boot does not automatically load a plain `.env` file. For local runs, provide the variables through IntelliJ Run Configuration. Keep `.env` ignored; do not add a dotenv loader unless direct `.env` loading is explicitly needed.

## Phase 2: Implement API and channel structure

- Add request models and validation.
- Add the shared notification service abstraction.
- Add Email, SMS, and Push implementations.
- Ensure SMS and Push return the documented unsupported result.

## Phase 3: Implement email transport

- Add external SMTP configuration using environment-backed application properties.
- Configure the Gmail SMTP transport without storing secrets in source control.
- Surface SMTP transport failures as `NotificationDeliveryException` and map them in the controller to the safe `502` `EMAIL_DELIVERY_FAILED` response.

## Phase 4: Add automated tests

- Cover controller validation and response behavior.
- Cover channel dispatch and unsupported channels.
- Cover email success and transport failure using a fake or mocked transport.
- Verify tests can start without real Gmail credentials and that local-only server configuration is explicit.
- Run `./mvnw -pl notification-service test`.

## Phase 5: Review and document

- Check that no database or unrelated module changes were introduced.
- Check secret handling and API exposure assumptions.
- Update the README and these docs if implementation decisions differ from the proposals.

## Future public deployment (not in the initial scope)

- Select and implement an authentication mechanism for every API route.
- Add rate limiting and other basic protections against abusive email sending.
- Verify unauthenticated requests are rejected and protected routes are covered by tests.

## Later work, not in initial scope

- Select and integrate SMS and Push providers.
- Decide later whether delivery retries, persistence, or templates are needed.
- Add a custom-domain sender only after selecting and configuring a provider authorized for that domain.
