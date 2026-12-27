# Agent Instructions

These instructions apply to work in `notification-service/` for Codex and Claude Code.

## Read before working

- Read `README.md` for the project overview and local commands.
- Read `docs/notification.md` for the agreed requirements and scope.
- Read the relevant documents under `docs/` when changing architecture, API behavior, email delivery, or tests.
- If code and documentation disagree, inspect the implementation and report the mismatch before silently changing an established behavior.

## Project rules

- Keep this service small and focused on sending notifications.
- Do not add a database or persistence layer.
- Model Email, SMS, and Push behind one notification service abstraction; keep channel-specific behavior in separate implementations.
- Email is the only channel in the initial implementation. SMS and Push must return a clear, consistent unsupported response until implemented.
- Keep SMTP details and credentials in external configuration. Never commit passwords, app passwords, tokens, or real `.env` files.
- The initial application is for local development. Before exposing it to a public network, require authentication and basic abuse protections.
- Follow SOLID principles where they make the design clearer; avoid unnecessary layers and speculative abstractions.
- Add or update JUnit tests for changed behavior. Tests must not send real email or require live Gmail credentials.
- Do not broaden the task into unrelated modules or files.

## Verification

- From the repository root, use `./mvnw -pl notification-service test` for the service tests.
- Use `./mvnw -pl notification-service package` when a package build is needed.
- Report the exact checks run and any check that could not be run. Do not claim a check passed unless it ran successfully.

## Documentation

- Keep `README.md` as the human-facing entry point and `docs/` as the detailed project reference.
- Update documentation in the same change when an agreed requirement, API contract, architecture, or technical decision changes.
- Keep `CLAUDE.md` as a small Claude Code entry point that imports this file; do not duplicate these rules there.
