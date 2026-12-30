# URL Shortener

A production-ready URL Shortener service built with Java 17 and Spring Boot. The application supports JWT authentication, Redis caching, rate limiting, click analytics, Docker deployment, and comprehensive test coverage.

---

## Overview

This project provides a scalable URL shortening service that allows users to create shortened URLs, define custom aliases, set expiration dates, track click analytics, and manage URLs securely.

---

## Live Demo

**API Base URL**

```text
http://localhost:8085
```

**Swagger UI**

```text
http://localhost:8085/swagger-ui.html
```

---

## Features

* Generate short URLs using Base62 encoding
* Support for custom aliases
* Expiring short URLs
* Redis-based caching for fast URL resolution
* Click analytics and usage tracking
* Rate limiting using Redis
* JWT-based authentication and authorization
* Interactive Swagger/OpenAPI documentation
* Docker and Docker Compose support
* Unit and integration test coverage

---

## Tech Stack

| Layer             | Technology                             |
| ----------------- | -------------------------------------- |
| Language          | Java 17                                |
| Framework         | Spring Boot 3.5                        |
| Security          | Spring Security, JWT (JJWT 0.12.x)     |
| Database          | MySQL 8, Spring Data JPA, Hibernate    |
| Cache             | Redis 7                                |
| Build Tool        | Maven                                  |
| Containerization  | Docker, Docker Compose                 |
| API Documentation | SpringDoc OpenAPI                      |
| Testing           | JUnit 5, Mockito, MockMvc, H2 Database |
| Utilities         | Lombok                                 |

---

## Project Structure

```text
src/main/java/com/example/urlshortener/
├── config/
│   ├── SecurityConfig.java
│   └── RedisConfig.java
│
├── controller/
│   ├── AuthController.java
│   ├── UrlController.java
│   └── AnalyticsController.java
│
├── dto/
│   ├── auth/
│   └── url/
│
├── entity/
│   ├── User.java
│   ├── UrlMapping.java
│   └── ClickAnalytics.java
│
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── Custom Exceptions
│
├── rate_limit/
│   └── RedisRateLimiter.java
│
├── repository/
│   ├── UserRepository.java
│   ├── UrlRepository.java
│   └── AnalyticsRepository.java
│
├── security/
│   ├── JwtFilter.java
│   ├── JwtService.java
│   └── JwtAuthenticationEntryPoint.java
│
├── service/
│   ├── cache/
│   └── impl/
│
└── util/
    ├── Base62Encoder.java
    └── UserAgentParser.java
```

---

## API Reference

### Authentication

| Method | Endpoint                | Description                 | Authentication |
| ------ | ----------------------- | --------------------------- | -------------- |
| POST   | `/api/v1/auth/register` | Register a new user         | No             |
| POST   | `/api/v1/auth/login`    | Login and receive JWT token | No             |

### Register Request

```json
{
  "username": "john",
  "email": "john@example.com",
  "password": "secret123"
}
```

### Login Response

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "john"
}
```

---

### URL Operations

| Method | Endpoint                   | Description              | Authentication |
| ------ | -------------------------- | ------------------------ | -------------- |
| POST   | `/api/v1/urls/shorten`     | Create a short URL       | No             |
| GET    | `/r/{shortCode}`           | Redirect to original URL | No             |
| DELETE | `/api/v1/urls/{shortCode}` | Delete a short URL       | Yes            |

### Shorten Request

```json
{
  "originalUrl": "https://www.example.com/very/long/url",
  "customAlias": "mylink",
  "expiresAt": "2026-12-31T23:59:59"
}
```

### Shorten Response

```json
{
  "originalUrl": "https://www.example.com/very/long/url",
  "shortCode": "mylink",
  "shortUrl": "http://localhost:8085/r/mylink",
  "createdAt": "2026-06-01T10:00:00",
  "expiresAt": "2026-12-31T23:59:59"
}
```

---

### Analytics

| Method | Endpoint                               | Description        | Authentication |
| ------ | -------------------------------------- | ------------------ | -------------- |
| GET    | `/api/v1/analytics/{shortCode}`        | Retrieve analytics | No             |
| GET    | `/api/v1/analytics/top?page=0&size=10` | Top URLs by clicks | No             |

### Analytics Response

```json
{
  "shortCode": "mylink",
  "originalUrl": "https://www.example.com",
  "totalClicks": 42,
  "chromeClicks": 30,
  "firefoxClicks": 5,
  "mobileClicks": 10,
  "desktopClicks": 32
}
```

---

### Health Check

| Method | Endpoint  |
| ------ | --------- |
| GET    | `/health` |

---

## Database Schema

### URL Mappings

```sql
CREATE TABLE url_mappings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_url VARCHAR(5000) NOT NULL,
    short_code VARCHAR(20) NOT NULL UNIQUE,
    click_count BIGINT DEFAULT 0,
    created_at DATETIME NOT NULL,
    expires_at DATETIME,
    INDEX idx_short_code (short_code)
);
```

### Click Analytics

```sql
CREATE TABLE click_analytics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    browser VARCHAR(100),
    device VARCHAR(100),
    clicked_at DATETIME,
    url_mapping_id BIGINT NOT NULL,
    FOREIGN KEY (url_mapping_id) REFERENCES url_mappings(id)
);
```

### Users

```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    created_at DATETIME
);
```

---

## Configuration

### application.properties

```properties
server.port=8085

spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/url_shortener}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:root}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:root}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.data.redis.host=${SPRING_DATA_REDIS_HOST:localhost}
spring.data.redis.port=${SPRING_DATA_REDIS_PORT:6379}

jwt.secret=your-secret-key-here
```

---

## Docker Setup

### Prerequisites

* Docker Desktop installed and running

### Start Services

```bash
docker-compose up --build
```

### Running Containers

| Service     | Port |
| ----------- | ---- |
| Application | 8085 |
| MySQL       | 3307 |
| Redis       | 6379 |

### Stop Services

```bash
docker-compose down
```

### Remove Containers and Volumes

```bash
docker-compose down -v
```

---

## Local Development Setup

### Prerequisites

* Java 17+
* Maven 3.9+
* MySQL 8
* Redis 7

### Clone Repository

```bash
git clone https://github.com/Madhan-D-01/urlshortener.git
cd urlshortener
```

### Create Database

```sql
CREATE DATABASE url_shortener;
```

### Start Redis

```bash
docker run -d -p 6379:6379 redis:7
```

### Run Application

```bash
mvn spring-boot:run
```

---

## Running Tests

### Run All Tests

```bash
mvn test
```

### Run Unit Tests

```bash
mvn test -Dtest=UrlServiceImplTest
```

### Run Integration Tests

```bash
mvn test -Dtest=UrlIntegrationTest
```

### Run Controller Tests

```bash
mvn test -Dtest=UrlControllerTest
```

### Test Summary

```text
Tests Run: 36
Failures : 0
Errors   : 0
Skipped  : 0

BUILD SUCCESS
```

| Test Class                   | Type         | Count |
| ---------------------------- | ------------ | ----- |
| UrlServiceImplTest           | Unit         | 14    |
| UrlControllerTest            | Controller   | 4     |
| UrlIntegrationTest           | Integration  | 17    |
| UrlshortenerApplicationTests | Context Load | 1     |

---

## Security

* BCrypt password hashing
* JWT token-based authentication
* Stateless session management
* 24-hour token expiration
* Protected endpoints secured via Spring Security

### Protected Endpoint Usage

```http
Authorization: Bearer <jwt-token>
```

---

## Caching Strategy

| Event        | Action                             |
| ------------ | ---------------------------------- |
| URL Created  | Store in Redis with 7-day TTL      |
| URL Accessed | Cache lookup before database query |
| URL Deleted  | Remove entry from Redis            |

---

## Rate Limiting

* Limit: 10 requests per minute per IP
* Backed by Redis counters
* Distributed deployment friendly

### Response

```json
{
  "status": 429,
  "message": "Rate limit exceeded. Try again later.",
  "timestamp": "2026-06-01T10:00:00"
}
```

---

## Architecture

```text
Client
  │
  ▼
Spring Security (JWT Filter)
  │
  ▼
Controller Layer
  │
  ▼
Service Layer ───────── Redis Cache
  │
  ▼
Repository Layer
  │
  ▼
MySQL Database
```

---

## Design Decisions

| Decision                 | Reason                               |
| ------------------------ | ------------------------------------ |
| Base62 Encoding          | Short URLs without collisions        |
| Redis Caching            | Faster URL resolution                |
| Redis Rate Limiting      | Scalable distributed throttling      |
| Stateless JWT            | No server-side session storage       |
| Separate Analytics Table | Better scalability                   |
| Transactional Deletes    | Atomic deletion of URL and analytics |

---

## Error Responses

| Status Code | Description                          |
| ----------- | ------------------------------------ |
| 400         | Validation failed or duplicate alias |
| 401         | Invalid or missing JWT               |
| 404         | Short URL not found                  |
| 410         | URL expired                          |
| 429         | Rate limit exceeded                  |

---

## Future Enhancements

* QR code generation
* User dashboard
* Custom domains
* URL update functionality
* Geo-location analytics
* Admin monitoring dashboard

---

## Author

**Madhan D**

Backend Developer specializing in Java, Spring Boot, MySQL, Redis, and Docker.

---

