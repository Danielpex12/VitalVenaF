# AGENTS.md — Instrucciones para la IA en VitalVena

## Contexto

VitalVena es un sitio web para una clínica de flebología (UTS, Programación Java).
Objetivo: «Un expediente vascular seguro, inalterable y auditable, donde cada empleado
usa solo las herramientas que su función requiere».

Documentos fuente, en orden de autoridad:

1. `VitalVena_Constitucion_v1.1.docx`
2. `VitalVena_Especificacion_v1.1.docx` + `VitalVena_Reglas_de_Negocio_v1.0.docx`
3. Plan técnico (ADR) — ver `docs/decisiones.md`
4. `tasks.md`
5. Código y pruebas

## Stack vigente (ADR-01)

- Java 21 (release), Spring Boot **3.5.6**, Spring Security 6, Spring Data JPA, MySQL 8.
- Thymeleaf + Bootstrap 5, Jakarta Bean Validation, Maven.
- `spring-boot-starter-mail` para HU-02; SMTP por variables de entorno (ADR-07).
- Esquema con Hibernate `ddl-auto=update` y scripts SQL en `database/` (ADR-06).
- Sin Lombok. Sin frameworks SPA.
- Paquete actual: `com.vitalvena.app`. El renombrado a `edu.uts.vitalvena` queda pendiente
  y registrado como deuda; no mezclar paquetes nuevos.

## Reglas obligatorias

1. Trabaja solo sobre la tarea indicada y cita HU, RN, RF y CA.
2. No inventes requisitos, campos, estados ni roles. Si falta algo, escribe
   `[POR CONFIRMAR]` y pregunta antes de continuar.
3. No modifiques la Constitución, la especificación ni las reglas de negocio.
   Todo cambio va primero como delta y lo aprueba el Product Owner.
4. Escribe primero las pruebas derivadas de los criterios Given/When/Then y luego
   el código mínimo para que pasen.
5. **No existe capa de servicio.** Las reglas se aplican en el controlador (métodos
   privados que citan su RN), en la entidad y en la base de datos.
6. El acceso se verifica siempre en el servidor (`SecurityFilterChain` y `@PreAuthorize`).
7. Los registros clínicos y de auditoría no se editan ni se borran. Las correcciones
   se hacen con adendas o registros nuevos.
8. No uses datos reales, secretos ni contraseñas en el código.
9. No agregues dependencias sin ADR aprobado.
10. No implementes lo que la especificación marca como fuera de alcance.

## Fuera de alcance (no implementar)

- Bloqueo de cuenta por intentos fallidos.
- Estado «En sala de espera» y registro de llegada.
- «No asistió».
- Formatos y tamaño máximo de adjuntos como regla de negocio (solo límites técnicos
  en configuración).
- HU-02: implementada con token de 30 minutos, un solo uso y SMTP por variables de
  entorno (ADR-07); no agregar bloqueo por intentos.

## Arquitectura implementada

- `controller` → `repository` → `model` (entidades JPA), sin `service`.
- `auditoria.Auditor` es el único punto de registro de eventos (RN-18).
- `comun.UsuarioActual` resuelve el usuario autenticado.
- DTO `record` para las vistas; no enviar entidades JPA a Thymeleaf.
- Parámetros P-01 a P-08 en `application.properties` y `config.Parametros`.
- Sin Flyway: `ddl-auto=update` y scripts en `database/vitalvena.sql` (instalación) y
  `database/actualizacion_sin_flyway.sql` (bases existentes). ADR-06.
- Fechas de agenda en `LocalDate/LocalTime`; marcas clínicas y de auditoría en UTC
  (`Instant`) y se muestran en America/Bogota.

## Estados de la cita

`AGENDADA → EN_TRIAJE → EN_CONSULTA → ATENDIDA`; `AGENDADA → CANCELADA`.
No existen otros cambios de estado.

## Comandos

Compilar:

```powershell
.\mvnw.cmd -q -DskipTests package
```

Pruebas (esquema MySQL `vitalvena_test`):

```powershell
$env:TEST_DB_PASSWORD="<clave-local>"
.\mvnw.cmd -q test
```

Ejecutar (credenciales por entorno, nunca en el repositorio):

```powershell
$env:DB_PASSWORD="<clave-local>"
$env:VV_DEMO_PASSWORD="<clave-demo-ficticia>"
java -jar target/vitalvena-0.0.1-SNAPSHOT.jar
```

## Base de datos

- `DB_URL`, `DB_USER`, `DB_PASSWORD` para la aplicación.
- `TEST_DB_URL`, `TEST_DB_USER`, `TEST_DB_PASSWORD` para pruebas.
- Para un despliegue controlado, ejecutar `database/vitalvena.sql` con un usuario DDL
  y dar a la aplicación solo INSERT/SELECT en tablas clínicas y de auditoría.
  Con `ddl-auto=update` la aplicación necesita permisos DDL mientras crea el esquema.
- Para Clever Cloud ejecutar `database/clevercloud.sql` en la base del add-on: no
  incluye `CREATE DATABASE` ni `USE`, y trae el esquema completo más datos demo.
- Datos ficticios únicamente (RN-20).

## Flujo por tarea

1. Leer tarea T-xx y las reglas/criterios que aplican.
2. Proponer las pruebas.
3. Implementar lo mínimo.
4. Ejecutar pruebas y leer todo el diff.
5. PR revisado por otra persona (cuatro ojos).
6. Registrar en `docs/bitacora-ia.md` y actualizar `docs/matriz-trazabilidad.md`.

## Dudas abiertas

- Subclases CEAP (C4a/C4b) y descriptor sintomático: `[POR CONFIRMAR]`.
- Alcance del médico para consultar historias ajenas: propuesta de la spec, pendiente
  de confirmación del PO.
