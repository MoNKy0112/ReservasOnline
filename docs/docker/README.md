# Docker

## Desarrollo

```bash
# Iniciar PostgreSQL
docker compose up -d

# Verificar
docker compose ps
```

## Producción

### Backend

```bash
cd backend

# Construir imagen
docker build -t reservas-online:latest .

# Ejecutar
docker run -p 8080:8080 ^
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/reservas_db ^
  -e SPRING_DATASOURCE_USERNAME=reservas_user ^
  -e SPRING_DATASOURCE_PASSWORD=reservas_pass ^
  reservas-online:latest
```

### Frontend

```bash
cd frontend

# Construir imagen con NGINX
docker build -t reservas-online-frontend:latest .

# Ejecutar
docker run -p 80:80 reservas-online-frontend:latest
```

### docker-compose.yml (producción)

```yaml
services:
  db:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: reservas_db
      POSTGRES_USER: reservas_user
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    volumes:
      - pgdata:/var/lib/postgresql/data

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/reservas_db
      SPRING_DATASOURCE_USERNAME: reservas_user
      SPRING_DATASOURCE_PASSWORD: ${POSTGRES_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      EPAYCO_PUBLIC_KEY: ${EPAYCO_PUBLIC_KEY}
      EPAYCO_PRIVATE_KEY: ${EPAYCO_PRIVATE_KEY}

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  pgdata:
```
