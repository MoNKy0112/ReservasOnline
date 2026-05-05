# Roadmap de Desarrollo

## Fase 1: MVP - Estructura Base y CRUD

**Objetivo**: Tener la estructura del proyecto funcional con entidades, repositorios y endpoints básicos.

### Tareas
- [ ] Inicializar proyecto Spring Boot 3.3+ con Java 21
- [ ] Configurar PostgreSQL con docker-compose
- [ ] Crear estructura de paquetes (Clean Architecture)
- [ ] Implementar entidades del dominio:
  - [ ] User
  - [ ] Resource
  - [ ] ResourceConfig
  - [ ] TimeSlot
  - [ ] Reservation
  - [ ] Payment
  - [ ] ScheduleBlock
- [ ] Implementar repositorios JPA
- [ ] CRUD de Recursos (admin)
- [ ] CRUD de Reservas (usuario)
- [ ] Consulta de disponibilidad
- [ ] Generación automática de franjas
- [ ] Sistema de excepciones centralizado

### Criterios de Aceptación
- La API levanta correctamente
- Se pueden crear, listar y consultar recursos
- Se pueden crear reservas con validación de disponibilidad
- Las franjas se generan automáticamente
- Los errores se manejan correctamente

### Estimación: 3-4 días

---

## Fase 2: Autenticación y Seguridad

**Objetivo**: Proteger la API con JWT y roles.

### Tareas
- [ ] Configurar Spring Security
- [ ] Implementar registro de usuarios
- [ ] Implementar login con JWT
- [ ] Crear filtros de autenticación
- [ ] Implementar control de acceso por roles
- [ ] Proteger endpoints de usuario
- [ ] Proteger endpoints de administración

### Criterios de Aceptación
- Los usuarios pueden registrarse y loguearse
- Los endpoints protegidos requieren token válido
- Los admins pueden acceder a endpoints de admin
- Los customers no pueden acceder a endpoints de admin

### Estimación: 2-3 días

---

## Fase 3: Integración de Pagos

**Objetivo**: Flujo completo de pago con ePayco.

### Tareas
- [ ] Configurar cuenta sandbox de ePayco
- [ ] Implementar EPaycoGateway
- [ ] Implementar PaymentGatewayRouter
- [ ] Crear endpoint de creación de orden de pago
- [ ] Implementar webhook handler
- [ ] Validación de firma del webhook
- [ ] Idempotencia de webhooks
- [ ] Actualización de estados (Payment + Reservation)
- [ ] Preparar soporte para PayU (interfaz lista)

### Criterios de Aceptación
- Se puede crear una orden de pago
- El usuario es redirigido a ePayco
- El webhook se procesa correctamente
- La reserva se confirma tras pago exitoso
- Los pagos rechazados se manejan correctamente
- El webhook es idempotente

### Estimación: 4-5 días

---

## Fase 4: Testing

**Objetivo**: Cobertura de tests en componentes críticos.

### Tareas
- [ ] Tests unitarios de entidades (reglas de negocio)
- [ ] Tests unitarios de servicios de aplicación
- [ ] Tests de integración con Testcontainers
- [ ] Tests de endpoints REST con MockMvc
- [ ] Tests de seguridad (auth, roles)
- [ ] Tests de webhook (idempotencia, firma)
- [ ] Tests de concurrencia (double-booking)

### Casos Críticos a Testear
- No se pueden crear dos reservas en el mismo horario
- Una reserva expira si no se paga en 15 minutos
- El webhook es idempotente
- No se puede bloquear una franja con reserva confirmada
- Las reservas pendientes se cancelan al bloquear

### Criterios de Aceptación
- Cobertura mínima del 80% en domain y application
- Todos los tests pasan en CI
- Tests de integración con PostgreSQL real

### Estimación: 3-4 días

---

## Fase 5: Deploy

**Objetivo**: Desplegar la aplicación en un entorno de producción.

### Tareas
- [ ] Crear Dockerfile optimizado (multi-stage build)
- [ ] Configurar docker-compose para producción
- [ ] Configurar variables de entorno
- [ ] Configurar health checks
- [ ] Configurar logs estructurados
- [ ] Configurar métricas (Actuator)
- [ ] Preparar para despliegue en cloud (AWS/GCP/Railway)
- [ ] Configurar CI/CD básico (GitHub Actions)

### Criterios de Aceptación
- La aplicación corre en Docker sin configuración local
- Health endpoint responde correctamente
- Logs estructurados para monitoreo
- Pipeline CI/CD ejecuta tests automáticamente

### Estimación: 2-3 días

---

## Fase 6: Escalabilidad y Mejoras

**Objetivo**: Preparar el sistema para crecimiento.

### Tareas
- [ ] Implementar event-driven con Spring Events
- [ ] Caché de disponibilidad con Redis
- [ ] Job programado para expirar reservas no pagadas
- [ ] Job programado para regenerar franjas
- [ ] Paginación optimizada en listas grandes
- [ ] Índices de base de datos para queries frecuentes
- [ ] Documentar plan de migración a microservicios

### Criterios de Aceptación
- Los jobs se ejecutan correctamente
- La caché reduce latencia de consultas
- Eventos de dominio se publican y consumen

### Estimación: 3-4 días

---

## Resumen de Fases

| Fase | Duración | Complejidad |
|---|---|---|
| 1. MVP | 3-4 días | Media |
| 2. Auth | 2-3 días | Media |
| 3. Pagos | 4-5 días | Alta |
| 4. Testing | 3-4 días | Media |
| 5. Deploy | 2-3 días | Baja |
| 6. Escalabilidad | 3-4 días | Alta |
| **Total** | **17-23 días** | |

---

## Dependencias entre Fases

```
Fase 1 (MVP) ──► Fase 2 (Auth) ──► Fase 3 (Pagos)
     │                                    │
     ▼                                    ▼
Fase 6 (Escalabilidad) ◄── Fase 4 (Testing) ◄──┘
                              │
                              ▼
                        Fase 5 (Deploy)
```

Fases 1 y 2 son prerequisito para todo lo demás. Fases 4 y 5 pueden solaparse parcialmente.
