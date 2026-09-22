# AWS SES Email Service — Spring Boot + MySQL

I wanted a small email service where the database shows what happened, not just whether the HTTP request returned 200.

The current flow is simple:

**save QUEUED → call AWS SES → save SENT or FAILED**

## Flow

```mermaid
flowchart LR
    A["POST /api/emails/send"] --> B["EmailController"]
    B --> C["EmailService"]
    C --> D[("MySQL: QUEUED")]
    C --> E["AWS SES"]
    E --> F[("MySQL: SENT + messageId")]
    E -. "SES exception" .-> G[("MySQL: FAILED")]
```

## Endpoint

```http
POST /api/emails/send
Content-Type: application/json
```

```json
{
  "to": "recipient@example.com",
  "subject": "Hello",
  "body": "Message body",
  "isHtml": false
}
```

Successful response:

```json
{
  "messageId": "ses-message-id",
  "status": "SENT"
}
```

The controller also rejects requests when `mail.source` is missing.

## Stack

- Java 17
- Spring Boot 3.2
- Spring Web
- Spring Data JPA
- Bean Validation
- AWS SDK v2 SES
- MySQL
- Maven

## Configuration

Use environment-backed values rather than committing AWS credentials.

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ses_email_db
    username: ${DB_USER}
    password: ${DB_PASSWORD}

aws:
  region: ${AWS_REGION}
  accessKeyId: ${AWS_ACCESS_KEY_ID:}
  secretKey: ${AWS_SECRET_ACCESS_KEY:}

mail:
  source: ${SES_FROM_ADDRESS}
```

If the explicit key values are blank, the AWS client can fall back to the SDK's default credential provider chain.

## Run

```bash
mvn clean package
java -jar target/spring-ses-email-0.0.1-SNAPSHOT.jar
```

The sender address or domain must be verified in SES. SES sandbox accounts can only send to verified recipients.

## Current rough edges

- sending happens synchronously inside the request
- there is no retry queue or outbox yet
- the repository's local `application.yml` still carries development database defaults
- delivery/bounce handling is not implemented
- this service records the SES call result, not final inbox delivery

Those are the next things I would address before treating it as production mail infrastructure.
