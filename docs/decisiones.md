# Decisiones de arquitectura (ADR)

## ADR-01 — Stack y versiones

**Estado:** aceptada para el Sprint 2.

**Decisión:** Java 21 como release, Spring Boot 3.5.6, Spring Security 6,
Spring Data JPA, MySQL 8, Thymeleaf + Bootstrap 5 y Maven.
Se retira la configuración de Spring Boot 4.1.2 del Sprint 1.

**Consecuencias:**

- `pom.xml` usa `spring-boot-starter-web` (no `starter-webmvc`) y
  `spring-boot-starter-test` + `spring-security-test`.
- Se agrega `spring-boot-starter-validation`.
- El paquete sigue en `com.vitalvena.app`; el renombrado a `edu.uts.vitalvena`
  queda como deuda registrada en `tasks.md`.

## ADR-02 — Migraciones y privilegios

**Estado:** reemplazada por ADR-06.

**Decisión original:** el esquema se creaba con Flyway y `ddl-auto=validate`.

## ADR-06 — Esquema sin Flyway

**Estado:** aceptada para el prototipo; requiere delta del PO porque la
Constitución §6.2 exige migraciones versionadas.

**Decisión:** se retira Flyway. Hibernate usa `spring.jpa.hibernate.ddl-auto=update`.
El esquema de entrega queda en `database/vitalvena.sql` y las bases existentes se
actualizan con `database/actualizacion_sin_flyway.sql`.

**Consecuencias:**

- No hay historial de versiones del esquema.
- La aplicación necesita permisos DDL mientras crea o actualiza tablas.
- Para un despliegue controlado se ejecuta el script con un usuario DDL y se limita
  la aplicación a INSERT/SELECT sobre tablas clínicas y de auditoría.
- No se permiten UPDATE/DELETE sobre registros clínicos ni sobre `evento_auditoria`.

## ADR-03 — Base de datos de pruebas

**Estado:** aceptada.

**Decisión:** las pruebas de integración usan el esquema MySQL `vitalvena_test`,
configurado en `src/test/resources/application-test.properties` con las variables
`TEST_DB_URL`, `TEST_DB_USER` y `TEST_DB_PASSWORD`.

**Consecuencias:**

- Las pruebas limpian sus propias tablas antes de cada caso.
- No se usa H2 porque el proyecto necesita validar restricciones reales de MySQL
  (UNIQUE y tipos).

## ADR-04 — Fechas y zona horaria

**Estado:** aceptada.

**Decisión:** las fechas de agenda se guardan como `LocalDate`/`LocalTime`
(hora de la clínica). Las marcas clínicas y de auditoría se guardan como `Instant`
en UTC (`hibernate.jdbc.time_zone=UTC`) y se muestran en `America/Bogota`.

**Consecuencias:**

- La agenda no sufre desplazamientos por zona horaria.
- La auditoría conserva un instante único e inalterable.

## ADR-05 — Unicidad del bloque de cita

**Estado:** aceptada.

**Decisión:** `citas` tiene la columna normal `bloque_activo`
(1 si la cita está activa, NULL si está cancelada) y la restricción
UNIQUE `(medico_id, fecha, hora, bloque_activo)`.

**Consecuencias:**

- Dos solicitudes simultáneas para el mismo bloque no pueden crear dos citas activas.
- Al cancelar, el controlador pone `bloque_activo` en NULL y MySQL permite reutilizar
  el bloque.
- La regla se aplica también en el controlador para dar un mensaje claro (RN-07).

## ADR-07 — Correo transaccional y recuperación de contraseña

**Estado:** aceptada por el PO tras reactivar HU-02.

**Decisión:** se agrega `spring-boot-starter-mail` para enviar el enlace de
recuperación. El SMTP se configura solo por variables de entorno
(`SPRING_MAIL_*`, `VITALVENA_MAIL_FROM`, `VITALVENA_APP_URL`). Los tokens vencen a
los 30 minutos, son de un solo uso y se guardan únicamente como hash SHA-256.

**Consecuencias:**

- No se guardan credenciales SMTP ni tokens en texto plano en el repositorio.
- Las pruebas usan un `JavaMailSender` simulado; no envían correos reales.
- La solicitud responde de forma genérica exista o no el correo.
- No se implementa bloqueo por intentos fallidos.
