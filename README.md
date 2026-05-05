# Plataforma de Reservas con Pagos Integrados

> Sistema backend para gestión de reservas de recursos (canchas, salas, servicios) con integración de pagos en línea.

## Descripción

Plataforma que permite a los usuarios consultar disponibilidad de recursos, crear reservas y realizar pagos a través de pasarelas externas (ePayco/PayU). Incluye un panel de administración para gestionar recursos, horarios y reservas.

## Tecnologías

| Componente | Tecnología |
|---|---|
| **Lenguaje** | Java 21 |
| **Framework** | Spring Boot 3.3+ |
| **Base de datos** | PostgreSQL 15+ |
| **Autenticación** | JWT + Spring Security |
| **Pagos** | ePayco (abstraído para soporte múltiple) |
| **Testing** | JUnit 5, Mockito, Testcontainers |
| **Build** | Maven |
| **Contenedores** | Docker + Docker Compose |

## Estructura del Proyecto

```
com.reservas
├── presentation/          → Controllers, DTOs, ExceptionHandlers
├── application/           → Services (casos de uso)
├── domain/                → Entidades, reglas de negocio, interfaces de repositorio
│   ├── model/
│   ├── exception/
│   └── repository/
└── infrastructure/        → Implementaciones concretas
    ├── persistence/       → JPA entities, repositorios Spring Data
    ├── payment/           → Pasarela de pagos (ePayco/PayU)
    ├── security/          → JWT, Spring Security
    └── config/            → Configuraciones de Spring
```

## Arquitectura

El proyecto sigue **Clean Architecture** con capas concéntricas:

- **Presentation**: REST API, validación, DTOs
- **Application**: Casos de uso, orquestación
- **Domain**: Entidades, reglas de negocio, interfaces de repositorio
- **Infrastructure**: JPA, pagos, seguridad, configuración

La dependencia siempre fluye hacia adentro. El dominio no depende de nada externo.

> Ver [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) para detalles completos.

## Quick Start

### Prerrequisitos

- Java 21+
- Maven 3.9+
- Docker + Docker Compose
- PostgreSQL (o usar Docker Compose incluido)

### Ejecutar

```bash
# 1. Clonar repositorio
git clone <repo-url>
cd ReservasOnline

# 2. Levantar PostgreSQL
docker-compose up -d

# 3. Compilar
./mvnw clean install

# 4. Ejecutar
./mvnw spring-boot:run

# 5. API disponible en http://localhost:8080
```

### Swagger UI

```
http://localhost:8080/swagger-ui.html
```

## Endpoints Principales

### Autenticación
| Method | Path | Auth |
|---|---|---|
| POST | `/api/v1/auth/register` | Público |
| POST | `/api/v1/auth/login` | Público |

### Recursos
| Method | Path | Auth |
|---|---|---|
| GET | `/api/v1/resources` | Público |
| GET | `/api/v1/resources/{id}` | Público |
| GET | `/api/v1/resources/{id}/availability` | Público |

### Reservas
| Method | Path | Auth |
|---|---|
| POST | `/api/v1/reservations` | Usuario |
| GET | `/api/v1/reservations/{id}` | Usuario |
| GET | `/api/v1/reservations/my` | Usuario |
| POST | `/api/v1/reservations/{id}/cancel` | Usuario |

### Pagos
| Method | Path | Auth |
|---|---|
| POST | `/api/v1/payments` | Usuario |
| POST | `/api/v1/payments/webhook` | Público |
| GET | `/api/v1/payments/{id}/status` | Usuario |

### Administración
| Method | Path | Auth |
|---|---|
| POST | `/api/v1/admin/resources` | ADMIN |
| PUT | `/api/v1/admin/resources/{id}/config` | ADMIN |
| POST | `/api/v1/admin/resources/{id}/blocks` | ADMIN |
| GET | `/api/v1/admin/reservations` | ADMIN |

> Ver [docs/API.md](docs/API.md) para documentación completa con request/response.

## Flujo de Usuario

1. **Registro** → El usuario crea una cuenta
2. **Explorar** → Consulta recursos disponibles
3. **Reservar** → Selecciona fecha/hora y crea reserva
4. **Pagar** → Es redirigido a la pasarela de pago
5. **Confirmación** → Recibe confirmación por email

> Ver [docs/BUSINESS.md](docs/BUSINESS.md) para flujos detallados.

## Posibles Mejoras Futuras

- [ ] Notificaciones por email (SendGrid, AWS SES)
- [ ] App móvil (React Native / Flutter)
- [ ] Panel de administración frontend
- [ ] Sistema de membresías y descuentos
- [ ] Lista de espera para franjas ocupadas
- [ ] Recurrencia de reservas (semanal, mensual)
- [ ] Migración a microservicios con Kafka
- [ ] Caché con Redis para consultas de disponibilidad

## Documentación Adicional

- [Arquitectura](docs/ARCHITECTURE.md)
- [Reglas de Negocio](docs/BUSINESS.md)
- [API REST](docs/API.md)
- [Integración de Pagos](docs/PAYMENTS.md)
- [Panel de Administración](docs/ADMIN.md)
- [Roadmap](docs/ROADMAP.md)

## Licencia

MIT
