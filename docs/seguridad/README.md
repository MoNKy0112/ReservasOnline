# Seguridad

## Autenticación (JWT)

- **Login**: `POST /api/v1/auth/login` → devuelve `accessToken` (Bearer JWT)
- **Registro**: `POST /api/v1/auth/register` → crea usuario con role `CUSTOMER`
- **Admin**: Se crea automáticamente al iniciar (admin@reservas.com / Admin123!)

### Token JWT

- Claims: `sub` (userId), `role`, `iat`, `exp`
- Expiración: configurable via `JWT_EXPIRATION_MS` (default 1 hora)
- Firma: HMAC-SHA256 con `JWT_SECRET`
- Se envía en header: `Authorization: Bearer <token>`

## CORS

Configurado en `SecurityConfig.java`:

| Origen | Métodos | Headers |
|--------|---------|---------|
| `http://localhost:4200` | GET, POST, PUT, DELETE, OPTIONS | Todos |

En producción, cambiar `allowedOrigins` al dominio del frontend.

## Security Headers

Spring Security agrega automáticamente:

| Header | Valor |
|--------|-------|
| `X-Content-Type-Options` | `nosniff` |
| `X-Frame-Options` | `DENY` |
| `X-XSS-Protection` | `0` |
| `Referrer-Policy` | `no-referrer` |
| `Strict-Transport-Security` | `max-age=31536000 ; includeSubDomains` (solo HTTPS) |

## Rate Limiting

Los endpoints de autenticación tienen rate-limit:

- `POST /api/v1/auth/login`: máx 5 intentos por IP por minuto
- `POST /api/v1/auth/register`: máx 3 por IP por minuto

## Webhook (ePayco)

- Endpoint público: `POST /api/v1/payments/webhook`
- Se recomienda configurar IP whitelist de ePayco en producción
- Validación de firma SHA-256 pendiente de implementar
- Idempotencia por `providerReference`

## Buenas Prácticas

1. **Nunca exponer `JWT_SECRET`** en repositorio (usar variable de entorno)
2. **Usar HTTPS** en producción (localtunnel/ngrok para pruebas locales)
3. **Rotar JWT_SECRET** periódicamente
4. **Password hashing** con BCrypt (strength 10+)
5. **Validar inputs** en DTOs con Jakarta Validation (`@NotNull`, `@Email`, `@Size`, etc.)

## Variables de Entorno Sensibles

```bash
JWT_SECRET=tu_clave_secreta_base64
EPAYCO_PUBLIC_KEY=tu_public_key
EPAYCO_PRIVATE_KEY=tu_private_key
```
