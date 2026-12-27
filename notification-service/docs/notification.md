# Notification Service Requirements

This document records the initial functional scope for `notification-service`.

## Goal

Provide a simple HTTP-accessible notification service with one channel abstraction and separate Email, SMS, and Push implementations. Email is the first working channel. The design should allow SMS and Push to be implemented later without changing the overall request handling model.

## In scope

- Send an email when a caller supplies a recipient (`to`), subject, and content.
- Use Gmail SMTP with `smtp.gmail.com` for the initial email transport, after credentials are configured.
- Read the authenticated Gmail account and sender address from local environment configuration; do not include personal addresses in tracked files.
- Provide HTTP API support for Email, SMS, and Push requests.
- Return a clear unsupported response for SMS and Push until those channels are implemented.
- Use a common notification service abstraction with channel-specific implementations.
- Add JUnit tests for API validation, dispatch, successful behavior, and error behavior.
- Keep the initial application for local development; public deployment is not in scope.
- Keep the initial service stateless and database-free.

## Out of scope for the initial version

- SMS provider integration or real SMS delivery.
- Push provider integration or real push delivery.
- Database storage, notification history, queues, scheduled delivery, and retry persistence.
- User accounts, recipient management, and templates.
- Custom-domain sending. `noreply@example.com` is a documentation placeholder only and is not a usable sender. A custom-domain address may be configured later only when its owner and mail provider authorize it.

## Initial behavior

1. A caller submits a channel-specific notification request to the API.
2. The controller validates the request and delegates to the shared notification abstraction.
3. The matching channel implementation handles the request.
4. Email sends through the configured Gmail SMTP account.
5. SMS and Push report that the channel is not supported yet; they must not pretend delivery succeeded.
6. The service returns an appropriate HTTP response and does not persist the request.

## Security and configuration

- SMTP credentials are secrets and must be supplied through environment configuration.
- Supply SMTP credentials only through external environment configuration.
- Authenticate Gmail SMTP with the generated Gmail App Password. Never use the account's normal password or put the App Password in Git, Markdown, tests, or application source.
- Bind the unauthenticated API to loopback (`127.0.0.1`) during initial local development. If it is later exposed to another network, require authentication on every route and implement abuse protections before deployment.
- Avoid logging message content, credentials, or other sensitive data.

## Quality expectations

- Keep channel-specific delivery code separate from HTTP concerns.
- Use clear request validation and consistent error responses.
- Test email behavior with a mock/fake transport; automated tests must not send real email.
- See [architecture.md](architecture.md), [api.md](api.md), [testing.md](testing.md), and [development-plan.md](development-plan.md).
