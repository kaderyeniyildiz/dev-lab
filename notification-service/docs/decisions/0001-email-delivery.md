# Decision 0001: Initial Email Delivery

- Status: Accepted for the initial implementation
- Date: 2026-12-25

## Context

The service needs a simple way to send email without adding a database. The user will supply a personal Gmail account privately through local environment configuration and leave SMS and Push for later.

## Decision

- Use Gmail SMTP (`smtp.gmail.com`) as the initial email transport.
- Read the Gmail account from `MAIL_USERNAME` and the sender from `MAIL_FROM`; initially, `MAIL_FROM` must be the authenticated account's authorized address.
- Supply SMTP host, port, username, sender, and credential through external configuration/environment variables.
- Authenticate SMTP with the generated Gmail App Password. Do not use the account's normal password or OAuth 2.0 for the initial implementation. Never store the App Password in the repository.
- Use `smtp.gmail.com` on port `587` with STARTTLS.
- Keep transport access behind an application component that can be replaced by a fake in tests.
- Do not send real email from automated tests.

## Consequences

- A Gmail account and valid SMTP authorization are needed for live delivery.
- The Google account must have 2-Step Verification enabled to create an App Password. The generated App Password is a secret and must be supplied through external configuration.
- The visible sender must be authorized for that account/provider. `noreply@example.com` is only a documentation placeholder and is not authorized by this decision.
- This choice is suitable for initial development; delivery limits and account policies should be checked before relying on it for production volume.

## Verification note

- Environment-backed SMTP settings are implemented. Live Gmail delivery must be checked locally with the user's own credentials; automated tests use a fake transport and do not send real email.
