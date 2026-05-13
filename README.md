# TicketFlow API

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

RESTful helpdesk ticket management API built with Spring Boot. Create, assign, and track support tickets with role-based access control.

## Features

- **Authentication & Authorization** — JWT-based login with roles (USER, AGENT, ADMIN)
- **Ticket Management** — Full CRUD with status workflow (OPEN → IN_PROGRESS → CLOSED)
- **Assignment System** — Admins assign tickets to agents
- **Comments** — Threaded comments on tickets with author tracking
- **Role-Based Access** — Granular permissions per endpoint
- **Interactive API Docs** — Swagger UI at `/swagger-ui.html`

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT (jjwt) |
| Database | PostgreSQL 16 |
| ORM | JPA / Hibernate |
| API Docs | Springdoc OpenAPI 2.5 |
| Container | Docker / Docker Compose |
| Testing | JUnit 5, Mockito, H2 |

## Quick Start

### Prerequisites

- Docker & Docker Compose (recommended)
- Or: Java 17+, Maven, PostgreSQL 16

### Using Docker (recommended)

```bash
# Build and start
docker compose up --build

# The API will be available at:
http://localhost:8080
```

### Without Docker

```bash
# Start PostgreSQL and update application.yml if needed

# Build
mvn clean package

# Run
java -jar target/ticketflow-api-1.0.0.jar
```

## Seed Data

When the application starts, it automatically creates demo data:

### Users

| Email | Password | Role |
|-------|----------|------|
| admin@ticketflow.com | admin123 | ADMIN |
| agent@ticketflow.com | agent123 | AGENT |
| john@example.com | user123 | USER |
| jane@example.com | user123 | USER |

### Sample Tickets

- "Cannot access company email" (OPEN, HIGH) — assigned to Alice Agent
- "Password reset not working" (IN_PROGRESS, MEDIUM) — assigned to Alice Agent
- "VPN connection issues" (OPEN, CRITICAL) — unassigned
- "New laptop request" (CLOSED, LOW) — assigned to Alice Agent
- "Printer not responding" (OPEN, MEDIUM) — unassigned

## API Endpoints

### Authentication

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | No | Register a new user |
| POST | `/api/auth/login` | No | Login, returns JWT token |

### Tickets

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/tickets` | Any | List tickets (supports `?status=`, `?priority=`, `?assignedTo=`) |
| GET | `/api/tickets/{id}` | Any | Get ticket details |
| POST | `/api/tickets` | Any | Create a ticket |
| PUT | `/api/tickets/{id}` | AGENT, ADMIN | Update ticket |
| PATCH | `/api/tickets/{id}/status` | Any | Update status |
| PATCH | `/api/tickets/{id}/assign/{agentId}` | ADMIN | Assign ticket to agent |
| DELETE | `/api/tickets/{id}` | ADMIN | Delete ticket |

### Comments

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/tickets/{id}/comments` | Any | List comments |
| POST | `/api/tickets/{id}/comments` | Any | Add a comment |

### Users

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/api/users` | ADMIN | List all users |

## Status Workflow

```
OPEN ───→ IN_PROGRESS ───→ CLOSED
  ↑                          │
  └──────── ADMIN ───────────┘
```

- Any authenticated user can transition OPEN → IN_PROGRESS
- Any authenticated user can transition IN_PROGRESS → CLOSED
- Only ADMIN can reopen a CLOSED ticket → OPEN

## Example Usage

```bash
# 1. Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@ticketflow.com", "password": "admin123"}'

# Save the token
TOKEN="<your-jwt-token>"

# 2. List tickets
curl http://localhost:8080/api/tickets \
  -H "Authorization: Bearer $TOKEN"

# 3. Create a ticket
curl -X POST http://localhost:8080/api/tickets \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title": "Keyboard not working", "description": "USB keyboard not detected", "priority": "MEDIUM"}'

# 4. Add a comment
curl -X POST http://localhost:8080/api/tickets/1/comments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content": "I am looking into this issue."}'

# 5. Update status
curl -X PATCH http://localhost:8080/api/tickets/1/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}'
```

## API Documentation (Swagger)

Once running, visit:

```
http://localhost:8080/swagger-ui.html
```

## Testing

```bash
mvn test
```

## Project Structure

```
src/main/java/com/portfolio/ticketflow/
├── TicketFlowApplication.java    # Entry point
├── auth/                         # Authentication (JWT, login, register)
├── ticket/                       # Ticket management
├── comment/                      # Comments on tickets
├── user/                         # User management
├── config/                       # Security, Swagger, CORS, seeding
└── exception/                    # Global error handling
```

## License

MIT
