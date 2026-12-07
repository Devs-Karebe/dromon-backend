# DROMOS Backend

Backend API for the DROMOS platform built with Spring Boot 4.2.0, Java 21, PostgreSQL, Redis, and JWT authentication.

## Table of Contents

- [Prerequisites](#prerequisites)
- [Environment Configuration](#environment-configuration)
- [JWT Key Generation](#jwt-key-generation)
- [Local Development](#local-development)
- [Docker Development](#docker-development)
- [Running Tests](#running-tests)
- [Project Structure](#project-structure)
- [API Documentation](#api-documentation)
- [Profiles](#profiles)

## Prerequisites

- **Java 21** - [Download JDK 21](https://www.oracle.com/java/technologies/downloads/#java21)
- **Maven 3.9+** - [Download Maven](https://maven.apache.org/download.cgi) or use the included wrapper
- **PostgreSQL 17** - For local database (optional, can use Docker)
- **Redis 7** - For local cache (optional, can use Docker)
- **Docker & Docker Compose** - For containerized development

## Environment Configuration

### 1. Copy Environment Variables

Copy the example environment file and customize it for your environment:

```bash
cp .env.example .env
```

### 2. Configure Variables

Edit `.env` with your local configuration:

```bash
# PostgreSQL
POSTGRES_DB=dromos
POSTGRES_USER=dromos
POSTGRES_PASSWORD=dromos
POSTGRES_PORT=5433

# Redis
REDIS_PORT=6379

# Application
APP_PORT=8080

# JWT
APP_JWT_ISSUER=dromos
APP_JWT_PRIVATE_KEY_LOCATION=file:./.keys/jwt-private.pem
APP_JWT_PUBLIC_KEY_LOCATION=file:./.keys/jwt-public.pem
APP_JWT_ACCESS_TOKEN_TTL=15m
```

**Important:** Ensure `POSTGRES_PORT` is set to `5433` or another available port if PostgreSQL is already running on the default `5432` port.

## JWT Key Generation

The application requires RSA key pairs for JWT token signing. Generate development keys using the provided PowerShell script:

```powershell
powershell -ExecutionPolicy Bypass -File generate-jwt-keys.ps1
```

This script:
- Creates a `.keys/` directory
- Generates a 2048-bit RSA key pair
- Saves keys as `jwt-private.pem` and `jwt-public.pem`
- Outputs the key locations

**Security Note:** Never commit the `.keys/` directory or private key to version control. The `.keys/` directory is already excluded by `.dockerignore` and should be added to `.gitignore`.

## Local Development

### 1. Start Dependencies

Start PostgreSQL and Redis using Docker Compose (without the application):

```bash
docker compose up postgres redis -d
```

### 2. Generate JWT Keys

```powershell
powershell -ExecutionPolicy Bypass -File generate-jwt-keys.ps1
```

### 3. Run the Application

Using Maven wrapper:

```bash
./mvnw spring-boot:run
```

Or using Maven directly:

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080` with the `dev` profile active.

### 4. Verify Health

Check application health:

```bash
curl http://localhost:8080/actuator/health
```

## Docker Development

### 1. Generate JWT Keys

```powershell
powershell -ExecutionPolicy Bypass -File generate-jwt-keys.ps1
```

### 2. Start All Services

```bash
docker compose --profile app up -d
```

This starts:
- **PostgreSQL** on `127.0.0.1:${POSTGRES_PORT:-5433}`
- **Redis** on `127.0.0.1:${REDIS_PORT:-6379}`
- **Application** on `127.0.0.1:${APP_PORT:-8080}`

The JWT keys are mounted as a read-only volume at `/app/keys` inside the container.

### 3. View Logs

```bash
docker compose logs -f app
```

### 4. Stop Services

```bash
docker compose down
```

## Running Tests

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=JwtServiceTest
```

### Test Coverage

The project includes unit tests for:
- **JwtService**: Token emission, validation, expiration, invalid signature, incorrect issuer
- **SecurityConfig**: Public endpoints, protected routes, authentication requirements

Tests use:
- H2 in-memory database for fast execution
- MockMvc for web layer testing
- Mockito for mocking dependencies
- Spring Security Test for authentication scenarios

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/dromon/api/backend/
│   │   │   ├── core/
│   │   │   │   ├── configs/          # Configuration classes
│   │   │   │   ├── exceptions/       # Custom exceptions
│   │   │   │   ├── handlers/         # Global exception handler
│   │   │   │   ├── jwt/              # JWT service and configuration
│   │   │   │   └── security/         # Security configuration
│   │   │   └── BackendApplication.java
│   │   └── resources/
│   │       ├── application.properties      # Base configuration
│   │       ├── application-dev.properties  # Development profile
│   │       ├── application-test.properties # Test profile
│   │       └── db/migration/               # Flyway migrations
│   └── test/
│       ├── java/dromon/api/backend/
│       │   ├── core/
│       │   │   ├── jwt/
│       │   │   │   └── JwtServiceTest.java
│       │   │   └── security/
│       │   │       └── SecurityConfigTest.java
│       │   └── BackendApplicationTests.java
│       └── resources/
│           └── keys/                     # Test RSA keys
├── .keys/                               # Development JWT keys (not versioned)
├── docs/                                # Project documentation
├── docker-compose.yaml                  # Docker services
├── Dockerfile                           # Application image
├── generate-jwt-keys.ps1               # Key generation script
├── pom.xml                             # Maven configuration
└── README.md                           # This file
```

## API Documentation

### Swagger UI (Dev Profile)

When running with the `dev` profile, Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI specification:

```
http://localhost:8080/v3/api-docs
```

### Actuator Endpoints

Health checks and metrics:

- **Health**: `GET /actuator/health`
- **Liveness**: `GET /actuator/health/liveness`
- **Readiness**: `GET /actuator/health/readiness`
- **Info**: `GET /actuator/info`

## Profiles

### dev (Development)

- PostgreSQL on localhost
- Redis on localhost
- Swagger UI enabled
- JWT keys from `.keys/` directory
- Detailed logging

### test (Testing)

- H2 in-memory database
- Redis disabled
- Swagger UI disabled
- JWT keys from test resources
- Minimal logging

### prod (Production)

- PostgreSQL (configured via environment)
- Redis (configured via environment)
- Swagger UI disabled
- JWT keys from environment or secret management
- Production logging

## Troubleshooting

### Port Already in Use

If you encounter a port conflict:

```bash
# Check what's using the port
netstat -ano | findstr :5433

# Change POSTGRES_PORT in .env to an available port
```

### JWT Key Loading Errors

Ensure:
1. Keys are generated using `generate-jwt-keys.ps1`
2. `.keys/` directory exists in the project root
3. Key paths in `.env` are correct

### Docker Volume Issues

If JWT keys aren't accessible in the container:

```bash
# Check volume mount
docker compose config

# Verify keys exist
ls .keys/
```

### Test Failures

If tests fail:

```bash
# Clean and rebuild
./mvnw clean test

# Check test reports
cat target/surefire-reports/*.txt
```

## Additional Resources

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [JWT (java-jwt) Library](https://github.com/auth0/java-jwt)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Redis Documentation](https://redis.io/docs/)
