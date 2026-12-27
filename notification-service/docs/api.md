# API Contract

This is the implemented API contract for the local MVP. The endpoints are available when the service is running; live email delivery requires valid Gmail SMTP environment settings.

## Email

`POST /api/v1/notifications/email`

Request:

```json
{
  "to": "recipient@example.com",
  "subject": "Example subject",
  "content": "Example message body"
}
```

All three fields are required and must contain non-blank values. `to` must be a valid email address. The initial body format is plain text; HTML support can be added as a separate requirement.

Successful response: `200 OK` with a small confirmation body, for example:

```json
{
  "status": "accepted",
  "channel": "email"
}
```

The SMTP send runs during the request. `200 OK` means the configured transport accepted the message; it does not confirm that the recipient's mail server delivered it to an inbox. If sending becomes asynchronous later, revisit the status code and response contract.

## SMS and Push

Agreed routes:

- `POST /api/v1/notifications/sms`
- `POST /api/v1/notifications/push`

Until each provider is implemented, these routes return `501 Not Implemented` with the common error shape defined below, without validating or depending on a request body. For example:

```json
{
  "status": "error",
  "code": "CHANNEL_NOT_SUPPORTED",
  "channel": "sms",
  "message": "SMS notifications are not supported yet.",
  "details": []
}
```

The `channel` and message should match the requested channel. Do not return a success status for an unsupported channel. The application service reports an unsupported result; the HTTP layer maps it to `501 Not Implemented`. Channel implementations should not depend on HTTP status codes.

## Error responses

All API errors use the same JSON fields:

```json
{
  "status": "error",
  "code": "VALIDATION_ERROR",
  "channel": "email",
  "message": "Request validation failed.",
  "details": [
    {
      "field": "to",
      "message": "must be a valid email address"
    }
  ]
}
```

`status` is always `error`; `code` is a stable machine-readable category; `channel` identifies the route's channel; `message` is safe for clients; and `details` is always an array, empty when no field-level detail applies. Do not include credentials, raw SMTP responses, or internal exception text.

Use these codes and HTTP statuses:

| Condition | HTTP status | Notes |
|---|---:|---|
| Invalid or missing request fields | `400 Bad Request` | `VALIDATION_ERROR`; include safe field details |
| Email transport rejects or fails the send | `502 Bad Gateway` | `EMAIL_DELIVERY_FAILED`; do not expose SMTP/provider internals |
| SMS or Push not implemented | `501 Not Implemented` | `CHANNEL_NOT_SUPPORTED`; state that the channel is unsupported |
| Unexpected internal failure | `500 Internal Server Error` | `INTERNAL_ERROR`; return a generic message and keep details in safe server logs |

For an SMTP delivery failure, return this safe response and do not include the provider's raw error:

```json
{
  "status": "error",
  "code": "EMAIL_DELIVERY_FAILED",
  "channel": "email",
  "message": "Email could not be sent.",
  "details": []
}
```

The initial application is for local development and is not intended for public deployment. If it is exposed to a public network later, require authentication and abuse protections before deployment.

## Manual API requests and optional Swagger UI

Swagger UI/OpenAPI is optional and is not required for the initial implementation. The request and response examples in this document are the API contract. Use Postman or `curl` to make manual requests against the locally running service.

If an interactive API page is useful later, add the Springdoc WebMVC UI starter compatible with the project's Spring Boot 4 version (`org.springdoc:springdoc-openapi-starter-webmvc-ui`). The usual local paths are `/swagger-ui.html` and `/v3/api-docs`. Any generated specification must match this contract. Do not expose Swagger UI or OpenAPI endpoints publicly unless the API's authentication and exposure policy is implemented too.
