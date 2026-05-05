# Panel de Administración

## Roles y Permisos

| Rol | Permisos |
|---|---|
| **CUSTOMER** | Ver recursos, crear reservas, pagar, cancelar propias reservas |
| **ADMIN** | Todos los permisos de CUSTOMER + gestión completa del sistema |

## Gestión de Recursos

### Crear Recurso con Franjas Automáticas

Un admin puede crear un recurso y configurar la generación automática de franjas horarias.

**Flujo:**
```
Admin → POST /api/v1/admin/resources
  {
    "name": "Cancha de Tenis 1",
    "description": "Cancha de arcilla",
    "type": "COURT",
    "pricePerSlot": { "amount": 60000, "currency": "COP" },
    "config": {
      "minTime": "06:00",
      "maxTime": "22:00",
      "slotDurationMinutes": 90,
      "autoGenerateSlots": true,
      "generateDaysAhead": 30
    }
  }

System:
  1. Crea Resource
  2. Crea ResourceConfig
  3. Genera franjas:
     - De 06:00 a 22:00 con intervalos de 90 min
     - Franjas: 06:00-07:30, 07:30-09:00, 09:00-10:30, ... 20:30-22:00
     - Total: ~10 franjas/día × 30 días = 300 franjas
  4. Crea TimeSlots en base de datos

Response:
  201 Created con slotsGenerated: 300
```

### Configurar Horarios Existentes

Un admin puede modificar la configuración de horarios de un recurso existente.

**Flujo:**
```
Admin → PUT /api/v1/admin/resources/{id}/config
  {
    "minTime": "07:00",
    "maxTime": "23:00",
    "slotDurationMinutes": 60,
    "generateDaysAhead": 60
  }

System:
  1. Actualiza ResourceConfig
  2. Si autoGenerateSlots=true, regenera franjas
  3. Franjas existentes que no entran en conflicto se mantienen
  4. Nuevas franjas se crean para el nuevo rango

Response:
  200 OK con slotsRegenerated: 960
```

## Gestión de Bloqueos

### Crear Bloqueo de Franjas

Un admin puede bloquear franjas horarias por mantenimiento, festivos, u otras razones.

**Razones válidas:**
- `MAINTENANCE`: Mantenimiento del recurso
- `HOLIDAY`: Día festivo
- `ADMIN_OVERRIDE`: Bloqueo administrativo especial
- `OTHER`: Otro (requiere descripción adicional)

**Flujo con validaciones:**
```
Admin → POST /api/v1/admin/resources/{id}/blocks
  {
    "date": "2026-05-15",
    "startTime": "14:00",
    "endTime": "18:00",
    "reason": "MAINTENANCE"
  }

System valida:
  1. ¿Hay reserva CONFIRMED en este rango?
     → SÍ: Rechazar con 409 Conflict
         {
           "error": "CONFLICT_WITH_CONFIRMED_RESERVATION",
           "conflictingReservation": {
             "id": "resv-005",
             "startTime": "15:00",
             "endTime": "16:00"
           }
         }

  2. ¿Hay otro ScheduleBlock solapado?
     → SÍ: Rechazar con 400 Bad Request

  3. ¿Hay reserva PENDING_PAYMENT en este rango?
     → SÍ: Cancelar automáticamente esa(s) reserva(s)
         Reservation status → CANCELLED

System:
  4. Crea ScheduleBlock
  5. Marca TimeSlots afectados como bloqueados

Response:
  201 Created con cancelledReservations: 1
```

### Eliminar Bloqueo

Un admin puede eliminar un bloqueo existente.

```
Admin → DELETE /api/v1/admin/resources/{id}/blocks/{blockId}

System:
  1. Elimina ScheduleBlock
  2. Desmarca TimeSlots como bloqueados
  3. Si hay reservas que fueron canceladas por este bloqueo,
     NO las restaura automáticamente (requiere nueva reserva)

Response:
  204 No Content
```

## Supervisión de Reservas

### Ver Todas las Reservas

Un admin puede ver todas las reservas del sistema con filtros.

```
Admin → GET /api/v1/admin/reservations
  ?status=CONFIRMED
  &resourceId=res-001
  &dateFrom=2026-05-01
  &dateTo=2026-05-31
  &page=0
  &size=20

Response: Lista paginada con detalles completos:
  - Información del usuario (nombre, email)
  - Información del recurso
  - Estado de reserva y pago
  - Montos
```

## Reglamentación de Bloqueos

El sistema aplica las siguientes reglas automáticamente:

| Regla | Descripción |
|---|---|
| **No afectar confirmadas** | Nunca se puede bloquear una franja con reserva CONFIRMED |
| **Cancelar pendientes** | Las reservas PENDING_PAYMENT en franjas bloqueadas se cancelan |
| **No solapar bloqueos** | Dos bloqueos no pueden tener horarios solapados |
| **Razón obligatoria** | Todo bloqueo debe tener una razón válida |
| **Registro inmutable** | Un bloqueo creado no se puede modificar, solo eliminar y crear uno nuevo |

## Endpoints de Administración

| Method | Path | Descripción |
|---|---|---|
| POST | `/api/v1/admin/resources` | Crear recurso |
| PUT | `/api/v1/admin/resources/{id}/config` | Configurar horarios |
| POST | `/api/v1/admin/resources/{id}/blocks` | Crear bloqueo |
| DELETE | `/api/v1/admin/resources/{id}/blocks/{blockId}` | Eliminar bloqueo |
| GET | `/api/v1/admin/reservations` | Ver todas las reservas |
| GET | `/api/v1/admin/resources/{id}/slots` | Ver franjas de un recurso |
| POST | `/api/v1/admin/resources/{id}/slots/regenerate` | Forzar regeneración |
