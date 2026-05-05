# Arquitectura del Sistema

## Visión General

El sistema está diseñado siguiendo **Clean Architecture** (Robert C. Martin), donde las dependencias fluyen hacia adentro: desde las capas externas (HTTP, base de datos, servicios externos) hacia el núcleo del dominio (entidades, reglas de negocio).

```
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                            │
│  REST Controllers  │  Request/Response DTOs  │  Exception Handler│
├─────────────────────────────────────────────────────────────────┤
│                    APPLICATION LAYER                             │
│  Use Case Services  │  Command/Query Objects  │  DTO Mappers     │
├─────────────────────────────────────────────────────────────────┤
│                      DOMAIN LAYER                                │
│  Entities  │  Value Objects  │  Domain Services  │  Port Interfaces│
│  (NO dependencias externas)                                      │
├─────────────────────────────────────────────────────────────────┤
│                   INFRASTRUCTURE LAYER                           │
│  JPA Repositories  │  Payment Gateway Impl  │  Email Impl        │
│  Security Config   │  Scheduler Jobs        │  DB Migrations     │
└─────────────────────────────────────────────────────────────────┘

Dirección de dependencia: Presentation → Application → Domain ← Infrastructure
```

## Capas en Detalle

### Domain Layer (Núcleo)

**Responsabilidad**: Contener toda la lógica de negocio pura. Sin dependencias de frameworks, bases de datos, ni HTTP.

**Contenido**:
- **Entities**: Objetos con identidad y ciclo de vida (`User`, `Resource`, `Reservation`, `Payment`)
- **Value Objects**: Objetos inmutables sin identidad (`Money`, `TimeRange`)
- **Enums**: `ReservationStatus`, `PaymentStatus`, `ResourceType`, `UserRole`, `BlockReason`
- **Domain Exceptions**: `ResourceNotAvailableException`, `DoubleBookingException`, `PaymentExpiredException`
- **Port Interfaces**: Interfaces que definen contratos (`ReservationRepository`, `PaymentGateway`, `UserRepository`)

**Regla**: Esta capa NO puede importar nada de Spring, JPA, ni librerías externas. Solo Java puro.

### Application Layer

**Responsabilidad**: Orquestar los casos de uso. Coordinar entidades, repositorios y servicios externos.

**Contenido**:
- **Use Case Services**: `CreateReservationService`, `ProcessPaymentService`, `CancelReservationService`
- **DTOs de entrada/salida**: `CreateReservationCommand`, `ReservationResponse`
- **Mappers**: Conversión entre DTOs y entidades

**Regla**: Esta capa depende solo del Domain. No conoce de REST, JPA, ni implementaciones concretas.

### Presentation Layer

**Responsabilidad**: Exponer la API REST, validar requests, formatear responses.

**Contenido**:
- **Controllers**: `AuthController`, `ResourceController`, `ReservationController`, `PaymentController`, `AdminController`
- **Exception Handlers**: `@RestControllerAdvice` para manejo centralizado de errores
- **DTOs de request/response**: Validados con Jakarta Validation (`@NotNull`, `@Email`, etc.)

**Regla**: Sin lógica de negocio. Solo delegar a Application Services.

### Infrastructure Layer

**Responsabilidad**: Implementar los puertos definidos en Domain con tecnología concreta.

**Contenido**:
- **Persistence**: Entidades JPA (`@Entity`), repositorios Spring Data (`JpaRepository`), implementaciones de las interfaces del dominio
- **Payment**: `EPaycoGateway`, `PayUGateway` implementando `PaymentGateway`
- **Security**: `JwtTokenProvider`, `SecurityFilter`, `PasswordEncoder`
- **Config**: `DataSourceConfig`, `WebConfig`, `SchedulerConfig`

**Regla**: Esta capa depende del Domain. Inversión de dependencia.

## Patrones de Diseño Clave

### Repository Pattern (Dependency Inversion)

El dominio define interfaces, infrastructure implementa:

```
Domain:          interface ReservationRepository { ... }
Infrastructure:  class JpaReservationRepository implements ReservationRepository { ... }
Application:     Recibe ReservationRepository (interfaz) por inyección
```

### Strategy Pattern (Pasarelas de Pago)

Permite cambiar de proveedor sin tocar el dominio:

```java
// Domain: interfaz del puerto
public interface PaymentGateway {
    PaymentOrder createOrder(PaymentRequest request);
    PaymentStatus verifyPayment(String providerReference);
    boolean supports(PaymentProvider provider);
}

// Infrastructure: implementaciones concretas
@Component
public class EPaycoGateway implements PaymentGateway { ... }

@Component
public class PayUGateway implements PaymentGateway { ... }

// Application: router
@Service
public class PaymentGatewayRouter {
    private final List<PaymentGateway> gateways;

    public PaymentGateway route(PaymentProvider provider) {
        return gateways.stream()
            .filter(g -> g.supports(provider))
            .findFirst()
            .orElseThrow(() -> new UnsupportedProviderException(provider));
    }
}
```

### Value Object: Money

```java
public record Money(BigDecimal amount, String currency) {
    public Money {
        Objects.requireNonNull(amount);
        Objects.requireNonNull(currency);
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add different currencies");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
}
```

## Manejo de Excepciones

```
┌──────────────────────────────────────────────────────────────┐
│                    @RestControllerAdvice                     │
│                                                              │
│  DomainException         → 409 Conflict                      │
│  NotFoundException       → 404 Not Found                     │
│  ValidationException     → 400 Bad Request                   │
│  AuthenticationException → 401 Unauthorized                  │
│  AuthorizationException  → 403 Forbidden                     │
│  PaymentException        → 502 Bad Gateway                   │
│  Exception (genérica)    → 500 Internal Server Error         │
└──────────────────────────────────────────────────────────────┘
```

## Evolución a Microservicios

### Bounded Contexts Identificados

| Microservicio | Responsabilidad | Base de Datos |
|---|---|---|
| **User Service** | Registro, login, perfiles, roles | PostgreSQL |
| **Reservation Service** | Recursos, franjas, reservas, bloqueos | PostgreSQL |
| **Payment Service** | Órdenes de pago, webhooks, reembolsos | PostgreSQL |
| **Notification Service** | Emails, notificaciones push | MongoDB |

### Cuándo Separar

1. **Carga desigual**: Si el módulo de reservas recibe 10x más tráfico que otros
2. **Equipos separados**: Si diferentes equipos trabajan en pagos vs reservas
3. **Disponibilidad diferente**: Si pagos necesita 99.99% y admin puede tolerar downtime
4. **Escalado independiente**: Si necesitas escalar solo la consulta de disponibilidad

### Cómo Separar

1. **Fase 1** (actual): Monolito modular con límites claros de paquetes
2. **Fase 2**: Event-driven con Spring Events (`ApplicationEventPublisher`)
3. **Fase 3**: Reemplazar Spring Events por Kafka/RabbitMQ
4. **Fase 4**: Extraer cada módulo a su propio repositorio y deploy

### Comunicación Entre Servicios (Futuro)

```
Reservation Service ──(publica)──► Kafka ──(consume)──► Payment Service
     │                                                    │
     │   Event: ReservationCreated                        │   Event: PaymentConfirmed
     │   Payload: {reservationId, userId, amount}         │   Payload: {reservationId, paymentId}
     ▼                                                    ▼
Payment Service ◄──(consume)─── Kafka ◄──(publica)─── Reservation Service
```

## Decisiones Técnicas

| Decisión | Elección | Justificación |
|---|---|---|
| Clean Architecture | Sí | Separación clara, fácil testing, escalable a microservicios |
| Spring Boot 3.3+ | Sí | Framework maduro, ecosistema rico, soporte Java 21 |
| PostgreSQL | Sí | ACID, JSONB, excelente para datos relacionales y transaccionales |
| JWT | Sí | Stateless, fácil escalado horizontal |
| ePayco primero | Sí | API REST moderna, sandbox fácil, documentación clara |
| Strategy Pattern para pagos | Sí | Abierto a nuevos proveedores sin modificar dominio |
| Testcontainers | Sí | Tests de integración reales con PostgreSQL real |
| Maven | Sí | Estándar en enterprise Java, mejor soporte para multi-módulo futuro |
