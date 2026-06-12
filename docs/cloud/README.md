# Despliegue en Cloud

## Opciones

| Proveedor | Backend | Frontend | Base de Datos |
|-----------|---------|----------|---------------|
| **Railway** | Docker | Docker | PostgreSQL |
| **Render** | Docker | Static Site | PostgreSQL |
| **Fly.io** | Docker | Docker | PostgreSQL |
| **AWS** | ECS/Beanstalk | S3+CloudFront | RDS |

## Railway (Recomendado)

### 1. Preparar

```bash
# Asegurarse de tener Dockerfile en backend/ y frontend/
# Ver docker-compose.prod.yml
```

### 2. Deploy

1. Conectar repositorio a Railway
2. Agregar PostgreSQL como servicio
3. Configurar variables de entorno en Railway Dashboard
4. Deploy automático en cada push a main

### Variables de Entorno en Railway

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://<railway-host>:5432/<db>
SPRING_DATASOURCE_USERNAME=<user>
SPRING_DATASOURCE_PASSWORD=<password>
JWT_SECRET=<base64-secret>
JWT_EXPIRATION_MS=3600000
EPAYCO_PUBLIC_KEY=<key>
EPAYCO_PRIVATE_KEY=<key>
APP_BASE_URL=https://<railway-app>.up.railway.app
```

### 3. Webhook

Configurar ePayco dashboard para enviar webhook a:
```
https://<railway-app>.up.railway.app/api/v1/payments/webhook
```

## URL Base Dinámica

La propiedad `app.base-url` se configura vía `APP_BASE_URL`. Esto asegura que:
- Las URLs de callback (responseUrl, confirmationUrl) apunten al dominio correcto
- En local: `APP_BASE_URL=http://localhost:8080`
- En producción: `APP_BASE_URL=https://tu-dominio.com`

## CI/CD (GitHub Actions)

```yaml
name: Deploy

on:
  push:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
      - run: mvn test -f backend/pom.xml

  deploy:
    needs: test
    runs-on: ubuntu-latest
    if: success()
    steps:
      - uses: actions/checkout@v4
      - uses: superfly/flyctl-actions@1.3
        with:
          args: "deploy"
```
