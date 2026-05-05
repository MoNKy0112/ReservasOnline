# Integración de Pagos

## Selección de Pasarela

### ePayco (Implementación Principal)

**Justificación:**
- API REST moderna y bien documentada
- Sandbox completo sin restricciones
- SDK disponible para Java
- Soporte para Colombia (COP) y múltiples monedas
- Webhooks confiables con firma verificable
- Documentación actualizada

### PayU (Soporte Futuro)

El sistema está diseñado con Strategy Pattern para agregar PayU sin modificar el dominio.

## Arquitectura de Pagos

```
┌──────────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                                  │
│                                                                   │
│  interface PaymentGateway {                                       │
│    PaymentOrder createOrder(PaymentRequest request);             │
│    PaymentStatus verifyPayment(String providerReference);        │
│    boolean supports(PaymentProvider provider);                   │
│  }                                                               │
└──────────────────────────┬───────────────────────────────────────┘
                           │
┌──────────────────────────▼───────────────────────────────────────┐
│                  INFRASTRUCTURE LAYER                              │
│                                                                   │
│  ┌──────────────────┐    ┌──────────────────┐                    │
│  │ EPaycoGateway    │    │ PayUGateway      │  (futuro)           │
│  │ implements       │    │ implements       │                     │
│  │ PaymentGateway   │    │ PaymentGateway   │                     │
│  └──────────────────┘    └──────────────────┘                    │
│                                                                   │
│  @Service PaymentGatewayRouter {                                  │
│    route(provider) → delega al gateway correcto                  │
│  }                                                               │
└──────────────────────────────────────────────────────────────────┘
```

## Configuración de Sandbox ePayco

### 1. Crear Cuenta Sandbox

1. Ir a https://sandbox.epayco.co/
2. Registrarse con email
3. Obtener credenciales del dashboard:
   - `API_KEY` (p_key)
   - `PRIVATE_KEY` (private_key)
   - `MERCHANT_ID` (customerId)

### 2. Variables de Entorno

```properties
# application-sandbox.properties
epayco.api-key=TU_P_KEY_SANDBOX
epayco.private-key=TU_PRIVATE_KEY_SANDBOX
epayco.merchant-id=TU_CUSTOMER_ID_SANDBOX
epayco.base-url=https://sandbox.epayco.co
epayco.webhook-secret=TU_WEBHOOK_SECRET
```

## Flujo de Pago Paso a Paso

### Paso 1: Crear Orden

```
Cliente → POST /api/v1/payments
  {
    "reservationId": "resv-001",
    "provider": "EPAYCO",
    "customerEmail": "juan@example.com"
  }

System → EPaycoGateway.createOrder()
  → HTTP POST a sandbox.epayco.co/payment/v1/create
  → Payload: amount, currency, email, redirect URLs

ePayco → Retorna: token, redirectUrl, providerReference

System → Crea Payment(PENDING) con providerReference
System → Retorna redirectUrl al cliente
```

### Paso 2: Redirección al Checkout

```
Cliente → Navega a redirectUrl
  → Ve formulario de pago de ePayco
  → Ingresa datos de tarjeta (sandbox usa tarjetas de prueba)
  → Confirma pago
```

### Paso 3: Webhook de Confirmación

```
ePayco → POST /api/v1/payments/webhook
  {
    "x_ref_paygate": "EPY-123456",
    "x_transaction_state": "Aceptada",
    "x_amount": "80000.00",
    "x_currency_code": "COP",
    "x_signature": "sha256_hash"
  }

System → VerificarFirmaWebhook.execute()
  1. Recalcular firma con private_key
  2. Comparar con x_signature recibido
  3. Si no coincide → 400 Bad Request

System → VerificarIdempotencia.execute()
  1. Buscar Payment por providerReference
  2. Si ya existe y está APPROVED → 200 OK (sin re-procesar)

System → ProcesarResultado.execute()
  Si x_transaction_state == "Aceptada":
    Payment → APPROVED, paidAt = now
    Reservation → CONFIRMED
  Si x_transaction_state == "Rechazada":
    Payment → REJECTED
  Si x_transaction_state == "Pendiente":
    Payment → mantiene PENDING

System → Responde 200 OK (siempre)
```

## Seguridad del Webhook

### 1. Verificación de Firma

ePayco envía una firma SHA-256 calculada con:
```
signature = SHA256(id_transaccion + referencia + metodo_pago + estado + valor + moneda)
```

La firma se verifica usando la `private_key` del merchant.

### 2. Idempotencia

Cada webhook incluye `x_ref_paygate` (referencia única). El sistema debe:
- Buscar si ya existe un Payment con ese providerReference
- Si existe y está en el estado esperado, retornar 200 sin re-procesar
- Esto previene doble-cobro si ePayco reenvía el webhook

### 3. Replay Attack Prevention

- Verificar timestamp del webhook (rechazar si tiene más de 5 minutos)
- Usar HTTPS obligatorio
- Validar que el request venga del IP range de ePayco (opcional)

### 4. Validación de Monto

- Comparar `x_amount` del webhook con el `amount` guardado en Payment
- Si no coinciden, rechazar y loguear como posible fraude

## Manejo de Estados

```
Reservation Status          Payment Status
─────────────────          ────────────────
PENDING_PAYMENT    ◄─────► PENDING
CONFIRMED          ◄─────► APPROVED
EXPIRED            ──────► (sin cambio, pago expira también)
CANCELLED          ──────► REFUNDED (si ya estaba APPROVED)
```

## Tarjetas de Prueba (Sandbox ePayco)

| Tarjeta | Resultado |
|---|---|
| 3782 8224 6310 005 | Aprobada |
| 4000 0000 0000 0002 | Rechazada |
| 5555 5555 5555 4444 | Pendiente (requiere validación adicional) |

- CVV: Cualquier 3 dígitos
- Fecha: Cualquier fecha futura
- Nombre: Cualquier nombre

## Cómo Agregar PayU en el Futuro

1. Crear `PayUGateway implements PaymentGateway`
2. Implementar `createOrder()`, `verifyPayment()`, `supports()`
3. Agregar configuración en `application-payu.properties`
4. Registrar el bean con `@Component`
5. El `PaymentGatewayRouter` lo detectará automáticamente

**No se necesita modificar ningún código del dominio ni aplicación.**
