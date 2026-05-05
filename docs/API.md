# Documentación API REST

## Autenticación

Todos los endpoints protegidos requieren header:
```
Authorization: Bearer <jwt-token>
```

### Roles
- **Público**: No requiere autenticación
- **Usuario**: Requiere JWT con role `CUSTOMER` o `ADMIN`
- **Admin**: Requiere JWT con role `ADMIN`

## Endpoints de Autenticación

### POST /api/v1/auth/register

Registrar un nuevo usuario.

**Request:**
```json
{
  "email": "juan@example.com",
  "password": "SecurePass123!",
  "fullName": "Juan Pérez"
}
```

**Response 201:**
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "email": "juan@example.com",
  "fullName": "Juan Pérez",
  "role": "CUSTOMER",
  "createdAt": "2026-05-05T10:00:00Z"
}
```

**Response 409 (email duplicado):**
```json
{
  "error": "EMAIL_ALREADY_EXISTS",
  "message": "El email ya está registrado"
}
```

**curl:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"juan@example.com","password":"SecurePass123!","fullName":"Juan Pérez"}'
```

### POST /api/v1/auth/login

Autenticar usuario y obtener JWT.

**Request:**
```json
{
  "email": "juan@example.com",
  "password": "SecurePass123!"
}
```

**Response 200:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "role": "CUSTOMER"
}
```

**Response 401:**
```json
{
  "error": "INVALID_CREDENTIALS",
  "message": "Email o contraseña incorrectos"
}
```

## Endpoints de Recursos

### GET /api/v1/resources

Listar todos los recursos activos.

**Query Params:**
| Param | Tipo | Descripción |
|---|---|---|
| type | Enum (optional) | Filtrar por tipo: `COURT`, `ROOM`, `SERVICE` |
| page | Integer (default 0) | Página |
| size | Integer (default 20) | Tamaño de página |

**Response 200:**
```json
{
  "content": [
    {
      "id": "res-001",
      "name": "Cancha de Fútbol 1",
      "description": "Cancha sintética tamaño completo",
      "type": "COURT",
      "pricePerSlot": { "amount": 80000, "currency": "COP" },
      "isActive": true
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

### GET /api/v1/resources/{id}

Obtener detalle de un recurso.

**Response 200:**
```json
{
  "id": "res-001",
  "name": "Cancha de Fútbol 1",
  "description": "Cancha sintética tamaño completo",
  "type": "COURT",
  "pricePerSlot": { "amount": 80000, "currency": "COP" },
  "isActive": true,
  "config": {
    "minTime": "08:00",
    "maxTime": "22:00",
    "slotDurationMinutes": 60,
    "autoGenerateSlots": true,
    "generateDaysAhead": 30
  }
}
```

**Response 404:**
```json
{
  "error": "RESOURCE_NOT_FOUND",
  "message": "El recurso no existe"
}
```

### GET /api/v1/resources/{id}/availability

Consultar disponibilidad de un recurso en una fecha.

**Query Params:**
| Param | Tipo | Requerido |
|---|---|---|
| date | LocalDate | Sí (formato: YYYY-MM-DD) |

**Response 200:**
```json
{
  "resourceId": "res-001",
  "date": "2026-05-10",
  "slots": [
    {
      "startTime": "08:00",
      "endTime": "09:00",
      "status": "AVAILABLE"
    },
    {
      "startTime": "09:00",
      "endTime": "10:00",
      "status": "OCCUPIED"
    },
    {
      "startTime": "10:00",
      "endTime": "11:00",
      "status": "BLOCKED",
      "reason": "MAINTENANCE"
    }
  ]
}
```

## Endpoints de Reservas

### POST /api/v1/reservations

Crear una nueva reserva.

**Auth**: Usuario requerido

**Request:**
```json
{
  "resourceId": "res-001",
  "date": "2026-05-10",
  "startTime": "14:00",
  "endTime": "15:00"
}
```

**Response 201:**
```json
{
  "id": "resv-001",
  "resourceId": "res-001",
  "resourceName": "Cancha de Fútbol 1",
  "date": "2026-05-10",
  "startTime": "14:00",
  "endTime": "15:00",
  "status": "PENDING_PAYMENT",
  "totalPrice": { "amount": 80000, "currency": "COP" },
  "expiresAt": "2026-05-05T10:15:00Z",
  "createdAt": "2026-05-05T10:00:00Z"
}
```

**Response 409 (no disponible):**
```json
{
  "error": "RESOURCE_NOT_AVAILABLE",
  "message": "El recurso no está disponible en el horario solicitado"
}
```

**Response 400 (anticipación mínima):**
```json
{
  "error": "MINIMUM_ADVANCE_NOT_MET",
  "message": "La reserva debe crearse con al menos 1 hora de anticipación"
}
```

### GET /api/v1/reservations/{id}

Obtener detalle de una reserva.

**Auth**: Usuario (solo la propia) o Admin

**Response 200:**
```json
{
  "id": "resv-001",
  "resourceId": "res-001",
  "resourceName": "Cancha de Fútbol 1",
  "userId": "user-001",
  "date": "2026-05-10",
  "startTime": "14:00",
  "endTime": "15:00",
  "status": "CONFIRMED",
  "totalPrice": { "amount": 80000, "currency": "COP" },
  "payment": {
    "id": "pay-001",
    "provider": "EPAYCO",
    "status": "APPROVED",
    "paidAt": "2026-05-05T10:05:00Z"
  },
  "createdAt": "2026-05-05T10:00:00Z"
}
```

### GET /api/v1/reservations/my

Listar mis reservas.

**Auth**: Usuario requerido

**Query Params:**
| Param | Tipo | Requerido |
|---|---|---|
| status | Enum (optional) | Filtrar por estado |
| page | Integer (default 0) | Página |
| size | Integer (default 20) | Tamaño |

**Response 200:**
```json
{
  "content": [
    {
      "id": "resv-001",
      "resourceName": "Cancha de Fútbol 1",
      "date": "2026-05-10",
      "startTime": "14:00",
      "endTime": "15:00",
      "status": "CONFIRMED",
      "totalPrice": { "amount": 80000, "currency": "COP" }
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

### POST /api/v1/reservations/{id}/cancel

Cancelar una reserva.

**Auth**: Usuario (solo la propia)

**Response 200:**
```json
{
  "id": "resv-001",
  "status": "CANCELLED",
  "cancelledAt": "2026-05-05T12:00:00Z"
}
```

**Response 400 (no cancelable):**
```json
{
  "error": "RESERVATION_NOT_CANCELABLE",
  "message": "Solo se pueden cancelar reservas confirmadas"
}
```

## Endpoints de Pagos

### POST /api/v1/payments

Crear orden de pago.

**Auth**: Usuario requerido

**Request:**
```json
{
  "reservationId": "resv-001",
  "provider": "EPAYCO",
  "customerEmail": "juan@example.com"
}
```

**Response 200:**
```json
{
  "paymentId": "pay-001",
  "provider": "EPAYCO",
  "amount": { "amount": 80000, "currency": "COP" },
  "redirectUrl": "https://checkout.epayco.co/abc123xyz",
  "expiresAt": "2026-05-05T10:15:00Z"
}
```

**Response 400 (reserva no válida):**
```json
{
  "error": "INVALID_RESERVATION_FOR_PAYMENT",
  "message": "La reserva no está en estado pendiente de pago"
}
```

### POST /api/v1/payments/webhook

Recepción de webhook de la pasarela de pago.

**Auth**: Público (validación por firma)

**Request (ePayco):**
```json
{
  "x_ref_paygate": "EPY-123456",
  "x_transaction_state": "Aceptada",
  "x_amount": "80000.00",
  "x_currency_code": "COP",
  "x_signature": "sha256_hash_here"
}
```

**Response 200:**
```
OK
```

### GET /api/v1/payments/{id}/status

Consultar estado de un pago.

**Auth**: Usuario (solo el propio) o Admin

**Response 200:**
```json
{
  "id": "pay-001",
  "reservationId": "resv-001",
  "provider": "EPAYCO",
  "providerReference": "EPY-123456",
  "amount": { "amount": 80000, "currency": "COP" },
  "status": "APPROVED",
  "paidAt": "2026-05-05T10:05:00Z",
  "createdAt": "2026-05-05T10:00:00Z"
}
```

## Endpoints de Administración

### POST /api/v1/admin/resources

Crear un nuevo recurso.

**Auth**: Admin requerido

**Request:**
```json
{
  "name": "Sala de Juntas A",
  "description": "Sala con capacidad para 10 personas",
  "type": "ROOM",
  "pricePerSlot": { "amount": 50000, "currency": "COP" },
  "config": {
    "minTime": "08:00",
    "maxTime": "20:00",
    "slotDurationMinutes": 60,
    "autoGenerateSlots": true,
    "generateDaysAhead": 30
  }
}
```

**Response 201:**
```json
{
  "id": "res-002",
  "name": "Sala de Juntas A",
  "type": "ROOM",
  "pricePerSlot": { "amount": 50000, "currency": "COP" },
  "slotsGenerated": 360,
  "isActive": true
}
```

### PUT /api/v1/admin/resources/{id}/config

Actualizar configuración de horarios.

**Auth**: Admin requerido

**Request:**
```json
{
  "minTime": "07:00",
  "maxTime": "23:00",
  "slotDurationMinutes": 90,
  "autoGenerateSlots": true,
  "generateDaysAhead": 60
}
```

**Response 200:**
```json
{
  "id": "res-002",
  "config": {
    "minTime": "07:00",
    "maxTime": "23:00",
    "slotDurationMinutes": 90,
    "autoGenerateSlots": true,
    "generateDaysAhead": 60
  },
  "slotsRegenerated": 720
}
```

### POST /api/v1/admin/resources/{id}/blocks

Crear bloqueo de franjas.

**Auth**: Admin requerido

**Request:**
```json
{
  "date": "2026-05-15",
  "startTime": "14:00",
  "endTime": "18:00",
  "reason": "MAINTENANCE"
}
```

**Response 201:**
```json
{
  "id": "block-001",
  "resourceId": "res-002",
  "date": "2026-05-15",
  "startTime": "14:00",
  "endTime": "18:00",
  "reason": "MAINTENANCE",
  "cancelledReservations": 0
}
```

**Response 409 (reserva confirmada):**
```json
{
  "error": "CONFLICT_WITH_CONFIRMED_RESERVATION",
  "message": "Existe una reserva confirmada en el horario solicitado",
  "conflictingReservation": {
    "id": "resv-005",
    "startTime": "15:00",
    "endTime": "16:00"
  }
}
```

### GET /api/v1/admin/reservations

Listar todas las reservas con filtros.

**Auth**: Admin requerido

**Query Params:**
| Param | Tipo | Descripción |
|---|---|---|
| status | Enum (optional) | Filtrar por estado |
| resourceId | UUID (optional) | Filtrar por recurso |
| dateFrom | LocalDate (optional) | Fecha desde |
| dateTo | LocalDate (optional) | Fecha hasta |
| page | Integer (default 0) | Página |
| size | Integer (default 20) | Tamaño |

**Response 200:**
```json
{
  "content": [
    {
      "id": "resv-001",
      "userId": "user-001",
      "userName": "Juan Pérez",
      "resourceName": "Cancha de Fútbol 1",
      "date": "2026-05-10",
      "startTime": "14:00",
      "endTime": "15:00",
      "status": "CONFIRMED",
      "totalPrice": { "amount": 80000, "currency": "COP" },
      "paymentStatus": "APPROVED"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

## Códigos de Error

| Código HTTP | Error Code | Descripción |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Datos de entrada inválidos |
| 400 | `MINIMUM_ADVANCE_NOT_MET` | No cumple anticipación mínima |
| 400 | `INVALID_RESERVATION_FOR_PAYMENT` | Reserva no válida para pago |
| 400 | `RESERVATION_NOT_CANCELABLE` | Reserva no se puede cancelar |
| 401 | `UNAUTHORIZED` | No autenticado |
| 401 | `INVALID_CREDENTIALS` | Credenciales incorrectas |
| 403 | `FORBIDDEN` | Sin permisos suficientes |
| 404 | `RESOURCE_NOT_FOUND` | Recurso no existe |
| 404 | `RESERVATION_NOT_FOUND` | Reserva no existe |
| 404 | `PAYMENT_NOT_FOUND` | Pago no existe |
| 409 | `EMAIL_ALREADY_EXISTS` | Email duplicado |
| 409 | `RESOURCE_NOT_AVAILABLE` | Franja no disponible |
| 409 | `CONFLICT_WITH_CONFIRMED_RESERVATION` | Conflicto con reserva confirmada |
| 422 | `PAYMENT_EXPIRED` | Tiempo de pago expirado |
| 500 | `INTERNAL_ERROR` | Error interno del servidor |
| 502 | `PAYMENT_GATEWAY_ERROR` | Error con pasarela de pago |
