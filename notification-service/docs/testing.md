# Testing

## Principles

- Use JUnit tests for application behavior.
- Tests must be repeatable and must not depend on a live Gmail account, network access, or real SMTP delivery.
- Never put real credentials in test configuration or fixtures.
- Prefer testing behavior through public service/API boundaries; use mocks or a fake email transport for external delivery.

## Initial test coverage

### Email API

- A valid request is accepted and dispatched to the email service.
- Missing or blank `to`, `subject`, or `content` is rejected with `400 Bad Request`.
- An invalid recipient email address is rejected with `400 Bad Request`.
- A successful fake transport produces the documented `200 OK` response.
- An SMTP transport failure surfaces as `NotificationDeliveryException` and produces `502 Bad Gateway` with `code: EMAIL_DELIVERY_FAILED`; the response does not reveal SMTP details.

### Other channels

- SMS returns `501 Not Implemented` with `status: error`, `code: CHANNEL_NOT_SUPPORTED`, and the common error fields, regardless of request body.
- Push returns `501 Not Implemented` with `status: error`, `code: CHANNEL_NOT_SUPPORTED`, and the common error fields, regardless of request body.
- Neither unsupported channel is reported as successfully delivered.

### Configuration and boundaries

- SMTP settings are read from external configuration.
- Tests do not require or print a real `MAIL_PASSWORD`.
- No test expects database availability or persistent notification history.

### Before any future public deployment

- Requests without valid authentication are rejected on Email, SMS, and Push routes.
- Rate limiting or other configured abuse protections are exercised without making real email requests.

## Running tests

From the repository root:

```bash
./mvnw -pl notification-service test
```

When a test requires the Spring application context, replace the real transport with a test double. Do not invoke the real Gmail SMTP transport in automated tests.
