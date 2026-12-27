# Architecture

## Design goals

- Keep the service small, stateless, and database-free.
- Separate HTTP handling, notification dispatch, and channel delivery.
- Make Email, SMS, and Push follow the same service abstraction.
- Keep the first implementation focused on email while leaving clear extension points for the other channels.

## Logical components

```text
HTTP request
    -> Notification controller
        -> Notification dispatcher
            -> NotificationService (Email) -> Email transport -> Gmail SMTP
            -> NotificationService (SMS)   -> Unsupported result (initial version)
            -> NotificationService (Push)  -> Unsupported result (initial version)
```

The controller owns HTTP concerns such as request mapping, request validation, and response status. It should not contain SMTP logic. The dispatcher selects the channel implementation explicitly and does not silently fall back to Email. Each channel implementation owns its own delivery behavior. Email transport configuration should be isolated behind configuration and transport components so unit tests can replace the real transport. The controller maps `NOT_SUPPORTED` to `501 Not Implemented` and `NotificationDeliveryException` to `502 Bad Gateway` with code `EMAIL_DELIVERY_FAILED`. Service implementations and the dispatcher must not depend on HTTP status codes or expose raw SMTP errors.

## Shared abstraction

Use one `NotificationService` interface implemented by `EmailNotificationService`, `SmsNotificationService`, and `PushNotificationService`. Its operation is `NotificationResult send(String to, String subject, String content)`. `NotificationResult` distinguishes `ACCEPTED` from `NOT_SUPPORTED`; it must not contain or depend on an HTTP status. `to` is the destination for the selected channel (email address, phone number, or push target). Email uses all three arguments. The SMS and Push implementations initially return `NOT_SUPPORTED` without attempting delivery. The dispatcher only selects and invokes the matching service; it does not map application results to HTTP responses. An email transport failure is surfaced from the email service as an application-level `NotificationDeliveryException`.

Email sends recipient, subject, and content through the configured transport. Unsupported behavior must not be represented as successful delivery.

Avoid building a generic plugin framework or provider registry until the project needs one.

## HTTP layer

The agreed API is documented in [api.md](api.md): `POST /api/v1/notifications/email`, `/sms`, and `/push`. A single notification controller delegates to the dispatcher. Keep the common error response shape consistent across routes.

## Email delivery

The initial transport uses Gmail SMTP at `smtp.gmail.com`, configured with external settings. The authenticated Gmail account and authorized sender are supplied privately through environment configuration. The transport should use authenticated, encrypted SMTP configuration supported by the account. Keep provider-specific details out of the controller and domain request model.

The sender address must be authorized by the configured mail account/provider. A custom-domain sender needs separate domain/provider authorization and is not part of the initial setup.

## State and failure handling

- No database or persistent delivery history is used.
- Email sending is synchronous in the initial version. A `200 OK` response means the configured transport accepted the send operation; it does not guarantee final inbox delivery.
- Invalid requests should be rejected before attempting delivery.
- Delivery failures should return a safe error response without exposing credentials or internal exception details.
- No automatic retry mechanism is included in the initial scope.

## Security boundary

The initial application is for local development and does not include API authentication. Bind the unauthenticated web server to loopback (`127.0.0.1`) and do not expose the send endpoint to the LAN or public networks. If deployment becomes a goal, first select and implement authentication, rate limiting, and abuse prevention.
