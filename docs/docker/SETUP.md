# Guía de Configuración del Proyecto

## Requisitos Previos

| Herramienta | Versión | Cómo verificar |
|---|---|---|
| Java JDK | 21+ | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| Docker | 20.10+ | `docker --version` |
| Docker Compose | 2.0+ | `docker compose version` |
| Git | 2.30+ | `git --version` |

### Instalar Dependencias

**Windows (winget):**
```powershell
winget install OpenJDK.21
winget install Apache.Maven
winget install Docker.DockerDesktop
winget install Git.Git
```

**macOS (Homebrew):**
```bash
brew install openjdk@21 maven docker git
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install openjdk-21-jdk maven docker.io docker-compose git
```

---

## 1. Clonar el Repositorio

```bash
git clone <repository-url>
cd ReservasOnline
```

---

## 2. Configurar Base de Datos (PostgreSQL)

### 2.1. Iniciar PostgreSQL con Docker Compose

```bash
docker compose up -d
```

Esto levanta un contenedor PostgreSQL con la configuración definida en `docker-compose.yml`.

### 2.2. Verificar que el contenedor está corriendo

```bash
docker compose ps
```

Deberías ver el contenedor en estado `Up` con el puerto `5432` expuesto.

### 2.3. Verificar conexión (opcional)

```bash
docker compose exec postgres psql -U reservas_user -d reservas_db
```

---

## 3. Configurar Variables de Entorno

### 3.1. Crear archivo de configuración

```bash
cp src/main/resources/application.properties src/main/resources/application-dev.properties
```

### 3.2. Configurar propiedades de desarrollo

Editar `src/main/resources/application-dev.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/reservas_db
spring.datasource.username=reservas_user
spring.datasource.password=tu_password_aqui

# JWT
app.jwt.secret=una_clave_secreta_muy_larga_y_segura
app.jwt.expirationMs=3600000

# ePayco (Sandbox)
app.payment.epayco.pkey=<tu_pkey_sandbox>
app.payment.epayco.privateKey=<tu_private_key_sandbox>

# Server
server.port=8080
spring.profiles.active=dev
```

### 3.3. Variables para producción

Crear `application-prod.properties` o usar variables de entorno en el servidor:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
app.jwt.secret=${JWT_SECRET}
app.payment.epayco.pkey=${EPAYCO_PKEY}
app.payment.epayco.privateKey=${EPAYCO_PRIVATE_KEY}
```

---

## 4. Construir el Proyecto

```bash
mvn clean package -DskipTests
```

Esto compila el proyecto y genera el JAR ejecutable en `target/`.

---

## 5. Ejecutar Tests

### 5.1. Ejecutar todos los tests

```bash
mvn test
```

### 5.2. Ejecutar tests unitarios (rápido)

```bash
mvn test -Dtest=*Test
```

### 5.3. Ejecutar tests de integración (requiere Docker)

```bash
mvn verify -Dtest=*IntegrationTest
```

> **Nota:** Los tests de integración usan Testcontainers, por lo que Docker debe estar corriendo.

### 5.4. Ejecutar tests con cobertura (si está configurado)

```bash
mvn test jacoco:report
```

El reporte se genera en `target/site/jacoco/index.html`.

### 5.5. Ejecutar un test específico

```bash
mvn test -Dtest=NombreDeLaClaseTest
```

---

## 6. Ejecutar la Aplicación

### 6.1. Modo desarrollo (con Spring Boot Maven Plugin)

```bash
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`.

### 6.2. Con perfil específico

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 6.3. Con JAR ejecutable

```bash
java -jar target/reservas-online-*.jar --spring.profiles.active=dev
```

### 6.4. Verificar que la aplicación está corriendo

```bash
curl http://localhost:8080/actuator/health
```

Respuesta esperada:
```json
{"status":"UP"}
```

---

## 7. Probar la API

### 7.1. Registrar un usuario

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"SecurePass123!","fullName":"Test User"}'
```

### 7.2. Iniciar sesión

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"SecurePass123!"}'
```

Copia el `accessToken` de la respuesta para usar en endpoints protegidos.

### 7.3. Listar recursos

```bash
curl http://localhost:8080/api/v1/resources
```

---

## 8. Docker (Producción)

### 8.1. Construir imagen

```bash
docker build -t reservas-online:latest .
```

### 8.2. Ejecutar con Docker Compose

```bash
docker compose -f docker-compose.yml up -d
```

### 8.3. Ver logs

```bash
docker compose logs -f app
```

### 8.4. Detener

```bash
docker compose down
```

---

## 9. Solución de Problemas Comunes

### Puerto 5432 en uso

```bash
# Windows
netstat -ano | findstr :5432
taskkill /PID <PID> /F

# Linux/macOS
lsof -i :5432
kill -9 <PID>
```

### Error de conexión a base de datos

1. Verificar que Docker está corriendo: `docker ps`
2. Verificar credenciales en `application-dev.properties`
3. Probar conexión manual: `docker compose exec postgres psql -U reservas_user -d reservas_db`

### Tests fallan por Docker

- Asegurar que Docker Desktop está corriendo
- En Windows, verificar que WSL2 está habilitado
- Revisar logs de Testcontainers: `mvn test -Dorg.slf4j.simpleLogger.log.org.testcontainers=debug`

### Error de memoria en compilación

```bash
export MAVEN_OPTS="-Xmx512m"
mvn clean package
```

### JWT no funciona

- Verificar que `app.jwt.secret` tiene al menos 32 caracteres
- El token expira en 1 hora por defecto (`app.jwt.expirationMs=3600000`)

---

## 10. Estructura del Proyecto

```
ReservasOnline/
├── docs/                    # Documentación
│   ├── README.md            # Índice general
│   ├── ROADMAP.md           # Plan de desarrollo
│   ├── tunnels.md           # Túneles para webhooks
│   ├── back/                # Backend: API, arquitectura, reglas de negocio
│   ├── front/               # Frontend Angular
│   ├── seguridad/           # Seguridad y autenticación
│   ├── docker/              # Docker y contenedores
│   └── cloud/               # Despliegue en cloud
├── scripts/                 # Scripts de utilidad (túneles, etc.)
├── backend/
│   ├── src/main/java/
│   │   └── com/reservas/
│   │       ├── domain/      # Entidades, value objects, enums
│   │       ├── application/ # Casos de uso, servicios
│   │       ├── presentation/# Controllers, DTOs, handlers
│   │       └── infrastructure/ # JPA, security, payment gateways
│   ├── src/main/resources/  # Configuración
│   └── pom.xml              # Dependencias Maven
├── frontend/                # Aplicación Angular
├── docker-compose.yml       # PostgreSQL para desarrollo
└── .env.example             # Variables de entorno
```
