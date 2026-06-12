# Reglas de Negocio y Flujos de Usuario

## Descripción del Negocio

La Plataforma de Reservas permite a usuarios finales reservar recursos (canchas deportivas, salas de reuniones, servicios profesionales) de forma online, con pago integrado. Los administradores pueden gestionar recursos, horarios, bloqueos y supervisar todas las reservas.

## Actores del Sistema

| Actor | Descripción |
|---|---|
| **Customer** | Usuario final que consulta, reserva y paga |
| **Admin** | Administrador que gestiona recursos, horarios, bloqueos y reservas |
| **System** | Procesos automáticos (generación de franjas, expiración de pagos) |

## Entidades del Dominio

### User

Representa a un usuario del sistema.

| Campo | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador único |
| email | String | Email único para login |
| password | String (BCrypt) | Contraseña hasheada |
| fullName | String | Nombre completo |
| role | Enum | `CUSTOMER` o `ADMIN` |
| createdAt | Instant | Fecha de creación |
| updatedAt | Instant | Última actualización |

### Resource

Recurso reservable (cancha, sala, servicio).

| Campo | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador único |
| name | String | Nombre del recurso |
| description | String | Descripción detallada |
| type | Enum | `COURT`, `ROOM`, `SERVICE` |
| pricePerSlot | Money | Precio por franja horaria |
| isActive | Boolean | Si está disponible para reservas |
| createdAt | Instant | Fecha de creación |
| updatedAt | Instant | Última actualización |

### ResourceConfig

Configuración de horarios de un recurso.

| Campo | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador único |
| resourceId | UUID | FK al recurso |
| minTime | LocalTime | Hora mínima de operación |
| maxTime | LocalTime | Hora máxima de operación |
| slotDurationMinutes | Integer | Duración de cada franja (30, 60, 90, 120) |
| autoGenerateSlots | Boolean | Generar franjas automáticamente |
| generateDaysAhead | Integer | Días hacia adelante para generar |

### TimeSlot

Franja horaria disponible para reserva.

| Campo | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador único |
| resourceId | UUID | FK al recurso |
| date | LocalDate | Fecha de la franja |
| startTime | LocalTime | Hora inicio |
| endTime | LocalTime | Hora fin |
| isBlocked | Boolean | Si está bloqueada administrativamente |

### Reservation

Reserva realizada por un usuario.

| Campo | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador único |
| userId | UUID | FK al usuario |
| resourceId | UUID | FK al recurso |
| date | LocalDate | Fecha de la reserva |
| startTime | LocalTime | Hora inicio |
| endTime | LocalTime | Hora fin |
| status | Enum | Ver máquina de estados |
| totalPrice | Money | Precio total calculado |
| createdAt | Instant | Fecha de creación |
| expiresAt | Instant | Expiración si no se paga |

### Payment

Registro de pago asociado a una reserva.

| Campo | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador único |
| reservationId | UUID | FK a la reserva |
| provider | Enum | `PAYU`, `EPAYCO` |
| providerReference | String | ID en la pasarela externa |
| amount | Money | Monto cobrado |
| currency | String | `COP`, `USD` |
| status | Enum | Ver máquina de estados |
| paidAt | Instant | Fecha de aprobación |
| createdAt | Instant | Fecha de creación |

### ScheduleBlock

Bloqueo administrativo de franjas.

| Campo | Tipo | Descripción |
|---|---|---|
| id | UUID | Identificador único |
| resourceId | UUID | FK al recurso |
| date | LocalDate | Fecha del bloqueo |
| startTime | LocalTime | Hora inicio |
| endTime | LocalTime | Hora fin |
| reason | Enum | `MAINTENANCE`, `HOLIDAY`, `ADMIN_OVERRIDE`, `OTHER` |
| createdAt | Instant | Fecha de creación |

## Relaciones

```
User (1) ──────── (*) Reservation
Resource (1) ──── (*) Reservation
Resource (1) ──── (1) ResourceConfig
Resource (1) ──── (*) TimeSlot
Resource (1) ──── (*) ScheduleBlock
Reservation (1) ─ (0..1) Payment
```

## Reglas de Negocio

### RN-01: No Double-Booking
No pueden existir dos reservas con estado `CONFIRMED` para el mismo recurso en horarios que se solapen. La validación se realiza al momento de crear la reserva.

### RN-02: Window de Pago
Una reserva tiene **15 minutos** para ser pagada desde su creación. Si no se recibe confirmación de pago antes de `expiresAt`, la reserva pasa automáticamente a `EXPIRED`.

### RN-03: Cancelación por Usuario
Solo las reservas en estado `CONFIRMED` pueden ser canceladas por el usuario. Las reservas `PENDING_PAYMENT` se cancelan automáticamente al expirar.

### RN-04: Anticipación Mínima
No se puede crear una reserva con menos de **1 hora** de anticipación respecto a la hora actual.

### RN-05: Duración Máxima por Reserva
No se puede reservar más de **2 horas consecutivas** por franja horaria.

### RN-06: Generación Automática de Franjas
Al crear un recurso con `autoGenerateSlots=true`, el sistema genera franjas desde `minTime` hasta `maxTime` con intervalos de `slotDurationMinutes`, por `generateDaysAhead` días.

### RN-07: Regeneración de Franjas
Un proceso programado diario genera franjas para los días que hacen falta según `generateDaysAhead`.

### RN-08: Bloqueo de Franjas con Reserva Confirmada
No se puede crear un `ScheduleBlock` que solape una franja con reserva `CONFIRMED`. La operación debe rechazar con error 409 Conflict.

### RN-09: Bloqueo de Franjas con Reserva Pendiente
Si un `ScheduleBlock` solapa una franja con reserva `PENDING_PAYMENT`, la reserva se cancela automáticamente con estado `CANCELLED`.

### RN-10: Pago Único por Reserva
Una reserva solo puede tener un pago asociado. Si el pago falla, la reserva expira y debe crearse una nueva.

### RN-11: Idempotencia de Webhook
El webhook de la pasarela de pago debe ser idempotente. Si se recibe el mismo `providerReference` más de una vez, se ignora sin error.

### RN-12: Recursos Activos
Solo los recursos con `isActive=true` pueden ser consultados y reservados por los usuarios.

## Máquina de Estados: Reservation

```
                  [INICIO]
                      │
                  crear_reserva
                      │
                      ▼
            ┌───────────────────┐
            │  PENDING_PAYMENT  │────────── 15 min sin pago ──────► EXPIRED
            └────────┬──────────┘
                     │
              pago_confirmado (webhook)
                     │
                     ▼
            ┌───────────────────┐
            │     CONFIRMED     │
            └────────┬──────────┘
                     │
              ┌──────┴──────┐
              │             │
       usuario_cancela   fecha_pasada
              │             │
              ▼             ▼
            ┌───────────────────┐
            │     CANCELLED     │
            └───────────────────┘

Estados terminales: EXPIRED, CANCELLED
```

## Máquina de Estados: Payment

```
                  [INICIO]
                      │
                  crear_orden
                      │
                      ▼
            ┌───────────────────┐
            │      PENDING      │
            └────────┬──────────┘
                     │
              ┌──────┴──────┐
              ▼             ▼
       ┌───────────┐ ┌───────────┐
       │ APPROVED  │ │ REJECTED  │
       └─────┬─────┘ └───────────┘
             │
       reembolso_admin
             │
             ▼
       ┌───────────┐
       │ REFUNDED  │
       └───────────┘

Estados terminales: APPROVED (con reembolso posible), REJECTED, REFUNDED
```

## Flujos de Usuario

### Flujo 1: Registro de Usuario

```
1. Usuario envía POST /api/v1/auth/register con email, password, fullName
2. System valida que el email no exista
3. System hashea la contraseña con BCrypt
4. System crea User con role=CUSTOMER
5. System retorna 201 con datos del usuario (sin password)
```

### Flujo 2: Login

```
1. Usuario envía POST /api/v1/auth/login con email, password
2. System busca User por email
3. System verifica contraseña con BCrypt
4. Si es correcto, genera JWT con userId, role, exp
5. System retorna JWT en response body
```

### Flujo 3: Consultar Disponibilidad

```
1. Usuario envía GET /api/v1/resources/{id}/availability?date=2026-05-10
2. System verifica que el recurso exista y esté activo
3. System obtiene TimeSlots para esa fecha
4. System obtiene reservas CONFIRMED para esa fecha
5. System marca franjas ocupadas/bloqueadas
6. System retorna lista de franjas con estado disponible/ocupado
```

### Flujo 4: Crear Reserva

```
1. Usuario autenticado envía POST /api/v1/reservations
2. System valida:
   - Recurso existe y está activo
   - No hay reserva CONFIRMED en ese horario (RN-01)
   - No hay ScheduleBlock en ese horario (RN-08)
   - Anticipación mínima de 1 hora (RN-04)
   - Duración máxima de 2 horas (RN-05)
3. System calcula totalPrice basado en pricePerSlot y duración
4. System crea Reservation con status=PENDING_PAYMENT
5. System calcula expiresAt = now + 15 minutos
6. System retorna 201 con datos de reserva
```

### Flujo 5: Pago Completo (ePayco)

```
1. Usuario envía POST /api/v1/payments con reservationId, provider
2. System valida que la reserva exista y esté en PENDING_PAYMENT
3. System verifica que no haya otro pago en proceso
4. System llama al PaymentGateway (ePayco) para crear orden
5. ePayco retorna providerReference y redirectUrl
6. System crea Payment con status=PENDING
7. System retorna redirectUrl al usuario
8. Usuario es redirigido a ePayco checkout
9. Usuario completa pago en ePayco
10. ePayco envía webhook a POST /api/v1/payments/webhook
11. System valida firma del webhook
12. System verifica idempotencia (RN-11)
13. Si pago APROBADO:
    - Payment → APPROVED, paidAt = now
    - Reservation → CONFIRMED
14. Si pago RECHAZADO:
    - Payment → REJECTED
    - Reservation mantiene PENDING_PAYMENT hasta expirar
15. System retorna 200 OK al webhook (siempre)
16. Usuario retorna al frontend y consulta estado
```

### Flujo 6: Cancelar Reserva

```
1. Usuario envía POST /api/v1/reservations/{id}/cancel
2. System valida que la reserva pertenezca al usuario
3. System valida que status sea CONFIRMED (RN-03)
4. System cambia Reservation → CANCELLED
5. Si existe Payment APPROVED, inicia proceso de reembolso
6. System retorna 200 con reserva cancelada
```

### Flujo 7: Crear Recurso con Franjas Automáticas (ADMIN)

```
1. Admin autenticado envía POST /api/v1/admin/resources
2. System crea Resource
3. Si config.autoGenerateSlots=true:
   - Crea ResourceConfig
   - Genera franjas desde minTime hasta maxTime
   - Intervalo: slotDurationMinutes
   - Para generateDaysAhead días
   - Crea TimeSlots en base de datos
4. System retorna 201 con recurso y cantidad de franjas creadas
```

### Flujo 8: Bloquear Franjas (ADMIN)

```
1. Admin envía POST /api/v1/admin/resources/{id}/blocks
2. System valida:
   - No hay reserva CONFIRMED en el rango (RN-08) → 409 si sí
   - No hay otro ScheduleBlock solapado
3. Si hay reserva PENDING_PAYMENT en el rango:
   - Cancela la reserva (RN-09)
4. System crea ScheduleBlock
5. System retorna 201 con bloqueo creado
```
