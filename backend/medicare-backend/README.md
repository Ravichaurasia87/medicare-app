# MediCare backend

Spring Boot 4.2, Java 17, Maven, Spring MVC, Spring Data JPA, Spring Security, and MySQL.

## Run locally

The default profile uses an in-memory H2 database in MySQL compatibility mode, so the application can start without a local MySQL server:

```powershell
mvn spring-boot:run
```

The health endpoint is `GET http://localhost:8080/api/health`. Medicine and category catalog reads are public. Customer data endpoints require a JWT returned by register or login.

## Run with MySQL

Set `SPRING_PROFILES_ACTIVE=mysql`, then set `MEDICARE_DB_URL`, `MEDICARE_DB_USERNAME`, and `MEDICARE_DB_PASSWORD` for the local MySQL instance. The same variables are listed in `.env.example` as a reference; Maven does not load that file automatically.

## Package layout

- `controller`: HTTP endpoints
- `service`: business service interfaces
- `serviceimpl`: service implementations
- `repository`: Spring Data repositories
- `entity`: persistence entities
- `dto`: API request and response models
- `exception`: application error handling
- `config`: application and framework configuration
- `security`: authentication and authorization components

The request path is documented in [BACKEND_ARCHITECTURE.md](../docs/BACKEND_ARCHITECTURE.md). Route methods, payloads, and roles are listed in [API_DOCUMENTATION.md](../docs/API_DOCUMENTATION.md).

Implemented API areas are authentication, medicines, categories, cart, orders, and prescriptions. JWT authentication is stateless, and catalog mutations and pharmacist actions enforce their required roles.
