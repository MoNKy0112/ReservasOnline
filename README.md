# ReservasOnline 🏟️

Multi-tenant reservation platform where any authenticated user can create resources (courts, rooms, services) and book them. Built with **Java 21 + Spring Boot 3** (Clean Architecture) and **Angular 19 + Material**.

## Quick Start

```bash
# 1. Clone and enter
git clone <repo-url> && cd reservas-online

# 2. Configure environment
cp .env.example .env
# Edit .env — at minimum set JWT_SECRET to a long random string

# 3. Start everything
docker compose up -d

# 4. Open browser
open http://localhost
```

The first startup seeds an admin and test user:

| Email | Password | Role |
|---|---|---|
| `admin@reservas.com` | `Admin123!` | ADMIN |
| `user@reservas.com` | `User123!` | CUSTOMER |

> **Note**: Payment requires ePayco credentials in `.env`. Without them, reservations are created in `PENDING_PAYMENT` status and expire after 15 minutes (the scheduler handles expiry automatically). The app works for browsing and testing the full flow; payment will log a warning in the backend logs.

## Architecture

```
┌──────────┐     ┌──────────┐     ┌──────────┐
│  Nginx   │────▶│  Spring  │────▶│PostgreSQL│
│ (80)     │     │ (8080)   │     │ (5432)   │
└──────────┘     └──────────┘     └──────────┘
     │
     ▼
  Angular SPA
  (static files)
```

- **Nginx** serves the Angular SPA and proxies `/api/` requests to the Spring backend
- **Spring Boot** exposes a REST API at `/api/v1/` using Clean Architecture (Domain → Application → Presentation → Infrastructure)
- **PostgreSQL** stores all data; schema auto-managed by Hibernate (`ddl-auto=update`)

### Key design decisions

| Decision | Why |
|---|---|
| Clean Architecture | Domain layer has zero dependencies; easy to swap infrastructure |
| On-the-fly availability | No pre-generated time slots. Every request calculates from schedule + reservations + blocks — avoids storing thousands of empty rows |
| Resource ownership | Every resource tracks its creator (`createdBy` UUID). Users manage their own via `/api/v1/my/resources` |
| Multi-slot booking | Users select a start and end slot; backend accepts full time ranges, not single slots |
| ePayco Smart Checkout | Client-side checkout with server-side signature verification. 15-minute payment window with automatic expiry |

## Development

### Prerequisites

- Java 21
- Node.js 20
- PostgreSQL 16
- Maven 3.9+

### Backend

```bash
cd backend
mvn spring-boot:run
# API at http://localhost:8080
```

### Frontend

```bash
cd frontend
npm install
ng serve
# UI at http://localhost:4200
```

### Environment variables

See [.env.example](.env.example) for all options. The backend reads from environment variables with sensible defaults for local development.

## Project Structure

```
├── backend/
│   └── src/main/java/com/reservas/
│       ├── domain/          # Entities, value objects, repository interfaces
│       │   ├── model/       # Resource, Reservation, ScheduleBlock, etc.
│       │   ├── repository/  # Interface contracts
│       │   └── exception/   # Domain exceptions
│       ├── application/     # Use cases / services
│       │   └── service/     # ResourceService, ReservationService, etc.
│       ├── infrastructure/  # Framework adapters
│       │   ├── config/      # SecurityConfig, AdminSeeder
│       │   ├── persistence/ # JPA entities & repositories
│       │   └── security/    # JWT filter, RateLimit filter
│       └── presentation/    # REST controllers & DTOs
│           ├── controller/  # ResourceController, ReservationController, etc.
│           └── dto/         # Request/response records
│
├── frontend/
│   └── src/app/
│       ├── core/            # Services, models, guards
│       ├── pages/           # Standalone route components
│       │   ├── resource-list/
│       │   ├── availability/
│       │   ├── reservation/
│       │   ├── payment/
│       │   ├── login/
│       │   ├── admin/       # Dashboard, create form, detail view
│       │   └── my-resources/ # Edit form
│       └── app.component.*  # Shell (nav, router-outlet)
├── docker-compose.yml
└── .env.example
```

## API Overview

| Endpoint | Auth | Description |
|---|---|---|
| `POST /api/v1/auth/login` | — | Login |
| `POST /api/v1/auth/register` | — | Register |
| `GET /api/v1/resources` | — | List active resources |
| `GET /api/v1/resources/{id}` | — | Resource detail |
| `GET /api/v1/resources/{id}/availability?date=YYYY-MM-DD` | — | Available slots |
| `POST /api/v1/reservations` | JWT | Create reservation |
| `GET /api/v1/reservations/my` | JWT | My reservations |
| `POST /api/v1/reservations/{id}/cancel` | JWT | Cancel reservation |
| `POST /api/v1/payments/checkout` | JWT | Initiate ePayco checkout |
| `POST /api/v1/payments/webhook` | — | ePayco confirmation |
| `GET /api/v1/my/resources` | JWT | My resources |
| `POST /api/v1/my/resources` | JWT | Create resource |
| `PATCH /api/v1/my/resources/{id}` | JWT | Update resource |
| `PATCH /api/v1/my/resources/{id}/config` | JWT | Update schedule/config |
| `PATCH /api/v1/my/resources/{id}/suspend` | JWT | Toggle active |
| `GET /api/v1/admin/resources` | ADMIN | All resources (read-only) |

## Deployment

For a real deployment, you would:

1. Set up a VM with Docker and Docker Compose
2. Configure a domain with DNS pointing to the VM
3. Add SSL via Let's Encrypt (use `nginx-proxy` + `acme-companion` or Caddy)
4. Set strong `JWT_SECRET` and ePayco credentials in `.env`
5. Use a production-grade PostgreSQL setup (managed DB or with proper backups)
6. Consider adding rate limiting at the Nginx level and a WAF

## License

MIT
