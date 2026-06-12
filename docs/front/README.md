# Frontend - Angular 19

## Stack

- **Angular 19** standalone components
- **Angular Material** (UI components)
- **RxJS** (state management)

## Estructura

```
frontend/src/app/
├── app.component.ts/html      # Layout + toolbar
├── app.config.ts              # Providers (HttpClient, auth interceptor, animations)
├── app.routes.ts              # Lazy-loaded routes
├── core/
│   ├── auth.interceptor.ts    # Inyecta JWT automáticamente en cada request
│   ├── models/                # Interfaces: auth, resource, reservation, payment
│   └── services/              # Auth, Resource, Reservation, Payment services
└── pages/
    ├── login/                 # Login + registro + acceso rápido admin
    ├── resource-list/         # GET /api/v1/resources
    ├── availability/          # GET /api/v1/resources/:id/availability + reservar
    ├── reservation/           # Mis reservas + pagar/cancelar
    └── payment/               # Modal ePayco Smart Checkout v2
```

## Servicios

| Service | Endpoint | Descripción |
|---------|----------|-------------|
| `AuthService` | `/api/v1/auth/*` | Login, register, token management |
| `ResourceService` | `/api/v1/resources/*` | Listar recursos, consultar disponibilidad |
| `ReservationService` | `/api/v1/reservations/*` | CRUD de reservas |
| `PaymentService` | `/api/v1/payments/*` | Crear pago, consultar estado |

## Páginas y Rutas

| Ruta | Componente | Auth |
|------|------------|------|
| `/resources` | ResourceListComponent | No |
| `/resources/:id/availability` | AvailabilityComponent | Sí |
| `/reservation` | ReservationComponent | Sí |
| `/payment/:id` | PaymentComponent | Sí |
| `/login` | LoginComponent | No |

## ePayco Smart Checkout v2

El checkout se integra vía SDK de ePayco (`checkout-v2.js`) cargado en `index.html`:

1. Backend crea sesión en Apify → devuelve `sessionId`
2. Frontend abre modal con `ePayco.checkout.open({ sessionId })`
3. ePayco llama a `responseUrl` tras pago exitoso
4. ePayco llama a `confirmationUrl` (webhook) para confirmación asíncrona

## Desarrollo

```bash
cd frontend
npm install
ng serve  # → http://localhost:4200
ng build  # → dist/reservas-online
```
