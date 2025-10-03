# Spring Boot AWS SES Email Project

## Overview

This is a Spring Boot project that allows sending emails via **AWS SES** and stores email records in a MySQL database. The API returns structured JSON responses with `messageId` and `status`.

## Features

* Send emails to any domain (requires SES production access)
* Supports both plain text and HTML emails
* Stores email history in MySQL
* JSON responses for success/failure
* Dockerized MySQL and Spring Boot application support

## Requirements

* Java 17+
* Maven 3.8+
* AWS account with SES access (verify sender or domain)
* Docker (optional for MySQL and containerized app)

## Project Structure

```
spring-ses-email/
├── src/main/java/com/example/springsesemail/
│   ├── config/
│   │   └── AwsSesConfig.java
│   ├── controller/
│   │   └── EmailController.java
│   ├── dto/
│   │   ├── EmailRequest.java
│   │   └── EmailResponse.java
│   ├── entity/
│   │   └── EmailEntity.java
│   ├── repository/
│   │   └── EmailRepository.java
│   └── service/
│       └── EmailService.java
├── src/main/resources/
│   ├── application.yml
│   └── static/
│       └── (optional frontend files)
├── pom.xml
├── Dockerfile
└── docker-compose.yml
```

## Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/emaildb
    username: root
    password: rootpassword
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

aws:
  region: us-east-1
  accessKeyId: YOUR_AWS_ACCESS_KEY
  secretKey: YOUR_AWS_SECRET_KEY

mail:
  source: verified-sender@example.com

server:
  port: 8080
```

**Note:** Replace `YOUR_AWS_ACCESS_KEY`, `YOUR_AWS_SECRET_KEY`, and `mail.source` with valid values. The `mail.source` email must be verified in SES.

## Build & Run

### Locally

```bash
mvn clean package
java -jar target/spring-ses-email-1.0.0.jar
```

### Using Docker Compose

```bash
docker-compose up --build
```

The `docker-compose.yml` should contain services for:

* MySQL database
* Spring Boot app

## API Endpoints

### POST /api/emails/send

Send an email.

**Request:**

```json
{
  "to": "recipient@example.com",
  "subject": "Hello World",
  "body": "This is a test email.",
  "isHtml": false
}
```

**Success Response:**

```json
{
  "messageId": "01020179f1a2c7d3-1234abcd-5678efgh",
  "status": "SENT"
}
```

**Failure Response:**

```json
{
  "messageId": null,
  "status": "FAILED: <error message>"
}
```

## Notes

* If your SES account is in Sandbox, you can only send emails to verified recipients.
* For production, use IAM roles or AWS Secrets Manager instead of storing credentials in `application.yml`.

## License

MIT License
