# Túneles para Webhooks (ePayco)

ePayco requiere URLs HTTPS públicas para `responseUrl` y `confirmationUrl`. Como estamos en desarrollo local, necesitamos un túnel.

## Opciones

| Herramienta | Cuenta | Velocidad | Recomendado |
|-------------|--------|-----------|-------------|
| **localtunnel** | No requiere | Rápida | Sí |
| **ngrok** | Cuenta gratis (limitado) | Rápida | Alternativa |
| **Cloudflare Tunnel** | Cuenta Cloudflare | Media | Producción |

## localtunnel

### Instalación

```bash
npm install -g localtunnel
```

### Uso

```powershell
# Terminal 1: Iniciar backend
cd backend
mvn spring-boot:run

# Terminal 2: Iniciar túnel (nueva terminal)
lt --port 8080
# → https://some-random.loca.lt
```

### Con subdominio fijo (opcional)

```bash
lt --port 8080 --subdomain reservas-online
# → https://reservas-online.loca.lt
```

## Configurar APP_BASE_URL

Una vez que el túnel está corriendo, obtener la URL (ej: `https://reservas-online.loca.lt`).

### Opción 1: Variable de entorno (recomendado)

```bash
$env:APP_BASE_URL = "https://reservas-online.loca.lt"
mvn spring-boot:run
```

### Opción 2: Script automático

Los scripts en `scripts/` inician el túnel:

```powershell
.\scripts\tunnel.ps1 -Subdomain reservas -Port 8080
```

Luego en otra terminal iniciar el backend con:

```powershell
$env:APP_BASE_URL = "https://reservas-online.loca.lt"
cd backend; mvn spring-boot:run
```

## Configurar ePayco Dashboard

1. Ir a [ePayco Sandbox Dashboard](https://sandbox.epayco.co/)
2. Configurar URL de confirmación:
   - `https://<tunnel-url>/api/v1/payments/webhook`
3. Configurar URL de respuesta:
   - `https://<tunnel-url>/api/v1/payments/response`

## Notas

- localtunnel a veces bloquea ciertos países (Brasil, India). Si falla, probar ngrok.
- La conexión es HTTP sobre un proxy. No apta para producción.
- Si el túnel se cae, los webhooks fallarán → reiniciar túnel y backend.
