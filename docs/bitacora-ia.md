# Bitácora de IA — VitalVena

## 2026-11-23 — Revisión de documentos y plan del Sprint 2

- **Tarea / HU:** Sprint 1 (revisión) y Sprint 2 (planificación).
- **Herramienta y modelo:** opencode / deepseek-flash.
- **Propósito:** contrastar los 4 documentos con el código y conceptualizar el Sprint 2.
- **Resultado:** se identificaron brechas del Sprint 1 (HU-02, RN-05/06, pruebas,
  Auditor, Flyway, parámetros, estados y UNIQUE). Se aceptaron: Boot 3.5.6,
  correcciones bloqueantes, MySQL de pruebas y descarte de HU-02 por delta del PO.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos pendiente de Melissa.
- **Pruebas:** no aplica (solo análisis).

## 2026-11-23 — Implementación del Sprint 2

- **Tarea / HU:** T-20 a T-30; HU-07, HU-08, HU-09, HU-10, HU-11, HU-12 y HU-18.
- **Herramienta y modelo:** opencode / deepseek-flash.
- **Propósito:** implementar el Sprint 2 completo sobre Spring Boot 3.5.6, con
  migraciones Flyway, Auditor, DTOs, reglas en controlador/entidad/BD y pruebas.
- **Resultado:** se aceptaron las correcciones bloqueantes (stack, Flyway, P-01..P-08,
  cinco estados, Auditor, RN-07 y `@PreAuthorize`). Se implementaron las 7 HU,
  10 repositorios, 8 tablas nuevas y las plantillas por rol. Se rechazó implementar
  HU-02 y las funciones marcadas fuera de alcance.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos pendiente de Melissa.
- **Pruebas:** `.\mvnw.cmd -q test` con `vitalvena_test`: 30 pruebas de Sprint 2 en
  verde y 1 prueba de contexto. Flyway aplicado hasta V2 en `vitalvena` y
  `vitalvena_test`.

## 2026-11-23 — Simplificación a sitio web sin Flyway

- **Tarea / HU:** T-07, T-29 y corrección de IDE; HU-06, HU-12.
- **Herramienta y modelo:** opencode / deepseek-flash.
- **Propósito:** quitar Flyway, dejar `ddl-auto=update` con UNIQUE en `bloque_activo`,
  mantener Spring Boot como sitio web y documentar la corrección de Eclipse.
- **Resultado:** se aceptó el cambio a esquema no versionado (ADR-06) y se mantuvo
  la restricción UNIQUE de RN-07 con una columna normal. Se rechazó eliminar la
  clase principal y se documentó que `mvnw verify` ya pasaba; los 620 errores eran
  de classpath de Eclipse. La solución de Eclipse queda para actualizar/reimportar
  el proyecto Maven en STS.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos pendiente de Melissa.
- **Pruebas:** `.\mvnw.cmd -q test` con `vitalvena_test` recreada: 32 pruebas de
  Sprint 2 y 1 de contexto, todas en verde. Base `vitalvena` actualizada con
  `database/actualizacion_sin_flyway.sql`.

## 2026-11-30 — T-31 (HU-14): catálogo de servicios y precios

- **Tarea / HU:** T-31; HU-14; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** crear el catálogo de servicios con nombre único, precio mayor a cero,
  activación/desactivación y cambio de precio, sin capa de servicio.
- **Resultado:** entidad `Servicio`, repositorio, DTO, controlador, dos plantillas,
  enlace en el panel, dos scripts SQL con sentencias aditivas y siete pruebas HU-14.
  No se agregaron tipos nuevos de evento de auditoría. Las decisiones del equipo
  quedaron en `docs/decisiones-pendientes.md`.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `src/test/java/com/vitalvena/app/Sprint3IntegrationTests.java` con 7 casos.
  Ejecución `.\mvnw.cmd -q test` el 2026-11-30 tras limpiar `DB_PASSWORD` y
  `TEST_DB_PASSWORD` del entorno: 40 pruebas, 0 fallos, 0 errores (32 Sprint 2,
  7 Sprint 3, 1 contexto). No se modificaron pruebas ni se ejecutó `clean verify`.

## 2026-11-30 — T-32 (HU-15): reporte de ocupación de citas

- **Tarea / HU:** T-32; HU-15; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** consultar la ocupación de citas por rango de fechas, contando solo
  citas con `estado != CANCELADA` y agrupando por fecha según D-05.
- **Resultado:** método derivado en `CitaRepository`, DTO `OcupacionDiariaDto`,
  `AdminReporteController`, plantilla `admin/ocupacion.html`, enlace desde el panel
  y cinco pruebas HU-15. Sin capa de servicio, sin eventos nuevos y sin cambios de esquema.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `Sprint3IntegrationTests.java` pasa a 12 casos. Ejecución
  `.\mvnw.cmd -q test` el 2026-11-30 con variables de contraseña limpias:
  45 pruebas, 0 fallos, 0 errores (32 Sprint 2, 12 Sprint 3, 1 contexto).
  No se modificaron pruebas existentes ni se ejecutó `clean verify`.

## 2026-11-30 — T-33 (HU-16): reporte de ingresos por citas atendidas

- **Tarea / HU:** T-33; HU-16; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** sumar citas `ATENDIDAS` por `Cita.fecha` usando el precio copiado
  al agendar, con servicio obligatorio en citas nuevas según D-08.
- **Resultado:** columnas aditivas `citas.servicio_id` y `citas.precio_servicio`,
  selector de servicio en el formulario de recepción, `IngresoDiarioDto`,
  endpoint `/admin/reportes/ingresos`, plantilla, enlace del panel, dos scripts SQL
  y siete pruebas HU-16. Sin capa de servicio ni eventos nuevos.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente de D-08.
- **Pruebas:** `Sprint3IntegrationTests.java` pasa a 19 casos. Ejecución
  `.\mvnw.cmd -q test` el 2026-11-30 con variables de contraseña limpias:
  52 pruebas, 0 fallos, 0 errores (32 Sprint 2, 19 Sprint 3, 1 contexto).
  No se modificaron pruebas existentes ni se ejecutó `clean verify`.

## 2026-11-30 — T-34 (HU-17): inventario de insumos

- **Tarea / HU:** T-34; HU-17; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** registrar insumos con nombre, stock actual y stock mínimo (D-06),
  mostrando alerta cuando el stock actual no supera el mínimo.
- **Resultado:** entidad `Insumo`, repositorio, `InsumoDto`,
  `EnfermeriaInsumoController`, dos plantillas, enlace del panel, sentencia aditiva
  en los dos scripts SQL y seis pruebas HU-17. Sin capa de servicio ni eventos nuevos.
  A petición del PO se acomodaron las cajas de texto de los formularios de Sprint 3
  para dejar etiquetas, anchos y espaciados uniformes, sin cambiar reglas.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `Sprint3IntegrationTests.java` pasa a 25 casos. Ejecución
  `.\mvnw.cmd -q test` el 2026-11-30 con variables de contraseña limpias:
  58 pruebas, 0 fallos, 0 errores (32 Sprint 2, 25 Sprint 3, 1 contexto).
  No se modificaron pruebas existentes ni se ejecutó `clean verify`.

## 2026-11-30 — T-35 (HU-17): consumo de insumos y panel ordenado

- **Tarea / HU:** T-35; HU-17; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** registrar consumo desde el inventario descontando el stock actual
  (D-09), con cantidad entera positiva y no mayor al stock, sin eventos nuevos.
- **Resultado:** endpoint `POST /enfermeria/insumos/{id}/consumo`, validaciones en el
  controlador, formulario por fila en `insumos.html` y cuatro pruebas nuevas.
  A petición del PO se reacomodaron las tarjetas de `dashboard.html` con título y texto
  compactos, botones alineados al pie y columnas `col-12 col-sm-6 col-xl-*`, sin
  cambiar rutas ni permisos.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `Sprint3IntegrationTests.java` pasa a 29 casos. Ejecución
  `.\mvnw.cmd -q test` el 2026-11-30 con variables de contraseña limpias:
  62 pruebas, 0 fallos, 0 errores (32 Sprint 2, 29 Sprint 3, 1 contexto).
  No se modificaron pruebas existentes ni se ejecutó `clean verify`.

## 2026-11-30 — T-36: vista de auditoría para administrador

- **Tarea / HU:** T-36; HU-18; RN-18; CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** mostrar los eventos ya registrados en `/admin/auditoria` (D-07),
  excluyendo `INICIO_CONSULTA` y `FIN_CONSULTA`, sin inventar eventos ni modificar
  registros de auditoría.
- **Resultado:** `AuditoriaController`, `EventoAuditoriaDto`, plantilla
  `admin/auditoria.html`, enlace del panel y cuatro pruebas. No se agregaron columnas,
  dependencias ni funciones de edición/borrado.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `Sprint3IntegrationTests.java` pasa a 33 casos. Ejecución
  `.\mvnw.cmd -q test` el 2026-11-30 con variables de contraseña limpias:
  66 pruebas, 0 fallos, 0 errores (32 Sprint 2, 33 Sprint 3, 1 contexto).
  No se modificaron pruebas existentes ni se ejecutó `clean verify`.

## 2026-11-30 — T-37: portal del paciente con vínculo

- **Tarea / HU:** T-37; portal del paciente (D-03); RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** vincular `Usuario PACIENTE` con `Paciente`, mostrar `/paciente/citas`
  y `/paciente/historial` solo al usuario vinculado; sin vínculo responde 403.
- **Resultado:** `usuarios.paciente_id` nullable en entidad y scripts SQL, selector en
  `admin/usuario-form.html`, enlace del demo `paciente@vitalvena.com`, nuevo
  `PacientePortalController`, dos plantillas y enlaces del panel. Sin capa de servicio.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `Sprint3IntegrationTests.java` pasa a 38 casos. Ejecución
  `.\mvnw.cmd -q test` el 2026-11-30 con variables de contraseña limpias:
  71 pruebas, 0 fallos, 0 errores (32 Sprint 2, 38 Sprint 3, 1 contexto).
  No se modificaron pruebas existentes ni se ejecutó `clean verify`.

## 2026-11-30 — HU-15: sesión de tratamiento

- **Tarea / HU:** HU-15; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** registrar sesiones desde la consulta del médico, con consecutivo por
  paciente+servicio y precio copiado del catálogo; sin edición ni borrado.
- **Resultado:** entidad `SesionTratamiento`, repositorio, DTO, controlador, selector de
  servicios activos y listado en `medico/consulta.html`; scripts SQL aditivos. La cita
  debe ser del médico autenticado y estar `EN_CONSULTA`; el servicio debe estar activo.
  Evento `CREACION_SESION` en la auditoría existente. Sin capa de servicio ni adendas.
- **Corrección de trazabilidad:** `tasks.md` asigna T-32/T-33 a HU-20, T-35 a HU-16
  (parcial, aún sin vínculo a cita), T-36 a HU-19 y T-37 a HU-13 (parcial, falta PDF).
  El consumo ligado a cita de HU-16 **no** está cubierto por las pruebas `HU17_*`.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `Sprint3IntegrationTests.java` pasa a 45 casos. Ejecución
  `.\mvnw.cmd -q test` el 2026-11-30 con variables de contraseña limpias:
  78 pruebas, 0 fallos, 0 errores (32 Sprint 2, 45 Sprint 3, 1 contexto).
  No se modificaron pruebas existentes ni se ejecutó `clean verify`.

## 2026-11-30 — HU-16: consumo de insumos ligado a cita

- **Tarea / HU:** T-41 / HU-16; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** completar el consumo de insumos con `cita_id` obligatoria del día,
  reposición y panel ordenado, sin agregar capa de servicio ni borrar registros.
- **Resultado:** entidad `ConsumoInsumo`, repositorio, controlador y plantilla
  `enfermeria/insumos.html`; scripts SQL aditivos. Se actualizó 1 prueba Sprint 3
  existente (`HU17_CA_s3_consumoRegistraYDescuentaStock`) para enviar `citaId`; no se
  tocaron pruebas del Sprint 2.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `.\mvnw.cmd -q test`: 83/83 (32 Sprint 2, 50 Sprint 3, 1 contexto).

## 2026-11-30 — HU-18: sesiones en historial

- **Tarea / HU:** T-42 / HU-18; RN-12, RN-13, CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** mostrar las sesiones de tratamiento en la consulta médica y en el
  historial del paciente, con control de acceso en servidor.
- **Resultado:** `MedicoAgendaController` y `PacientePortalController` consultan
  `SesionTratamientoRepository`; `medico/consulta.html` y `paciente/historial.html`
  muestran el listado y enlace de descarga.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `.\mvnw.cmd -q test`: 85/85 (32 Sprint 2, 52 Sprint 3, 1 contexto).

## 2026-11-30 — HU-19: auditoría con filtros

- **Tarea / HU:** T-43 / HU-19; RN-18, CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** filtrar auditoría por usuario y acción, manteniendo ocultos los
  eventos excluidos por D-07 y mostrando fechas en `America/Bogota`.
- **Resultado:** `AuditoriaController` y `admin/auditoria.html` aplican los filtros;
  3 pruebas nuevas `HU19_T43_*`.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `.\mvnw.cmd -q test`: 88/88 (32 Sprint 2, 55 Sprint 3, 1 contexto).

## 2026-11-30 — HU-13: descarga de recomendaciones

- **Tarea / HU:** T-44 / HU-13; RF-14, CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** permitir al paciente descargar el PDF post-operatorio solo de sus
  propias sesiones y dejar rastro en auditoría.
- **Resultado:** endpoint `/paciente/documentos/{sesionId}` con 403 para ajenas o sin
  vínculo, `Content-Type: application/pdf`, filename
  `documento-post-operatorio-<id>.pdf`, evento `DESCARGA_DOCUMENTO` y PDF mínimo válido
  en `src/main/resources/documentos/`.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `.\mvnw.cmd -q test`: 91/91 (32 Sprint 2, 58 Sprint 3, 1 contexto).

## 2026-11-30 — HU-20: reportes por sesiones

- **Tarea / HU:** T-38 / HU-20; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** ajustar el reporte de ingresos a la suma de
  `sesion_tratamiento.precio_registrado`, conservar ocupación por citas activas y
  validar el rango de fechas.
- **Resultado:** `AdminReporteController` usa `SesionTratamientoRepository` para
  ingresos; ambos reportes muestran
  «La fecha inicial no puede ser posterior a la fecha final.». Se renombraron las
  pruebas Sprint 3 `HU15_*`/`HU16_*` de reportes a `HU20_T38_*` y se actualizaron sus
  aserciones para usar sesiones. No se modificaron pruebas del Sprint 2. Un primer
  intento falló por número de sesión duplicado en la prueba de ingresos; se corrigió
  el helper de pruebas para usar el consecutivo siguiente.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `.\mvnw.cmd -q test`: 93/93 (32 Sprint 2, 60 Sprint 3, 1 contexto).
  `.\mvnw.cmd -q -DskipTests package`: correcto.

## 2026-11-30 — T-39: versión final y documentación

- **Tarea / HU:** T-39; sin HU propia.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** dejar el entregable con versión `1.0.0`, README, bitácora, matriz y
  decisiones pendientes actualizadas.
- **Resultado:** `pom.xml` usa `1.0.0`; `README.md` documenta MySQL sin contraseña,
  `VV_DEMO_PASSWORD`, ejecución, correos demo sin contraseñas escritas, pruebas y
  compilación sin `clean`. La firma y la aprobación del PO quedan pendientes.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `.\mvnw.cmd -q test`: 93/93. `.\mvnw.cmd -q -DskipTests package`:
  correcto.

## 2026-11-30 — T-45: navegación completa por rol

- **Tarea / HU:** T-45; navegación, sin cambios de reglas de negocio.
- **Herramienta y modelo:** opencode / big-pickle.
- **Propósito:** dejar todos los módulos existentes accesibles con clics desde el panel
  o la barra superior, y crear el listado médico de pacientes con citas propias.
- **Resultado:** `MedicoPacientesController`, DTO `PacienteHistoriaDto`,
  `medico/pacientes.html`, sesiones añadidas a la vista de historia, enlaces en el panel
  y barras por rol; se eliminaron las etiquetas “Próximamente”. No se modificaron
  pruebas existentes.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `NavegacionIntegrationTests.java` con 11 casos nuevos.
  `.\mvnw.cmd -q test`: 104/104 (32 Sprint 2, 60 Sprint 3, 11 navegación, 1 contexto).
  `.\mvnw.cmd -q -DskipTests package`: correcto, sin `clean`.

## 2026-12-01 — T-46: correcciones de formularios y portal

- **Tarea / HU:** T-46; HU-05, HU-13, HU-15, HU-17; RN/RF/CA `[POR CONFIRMAR]`.
- **Herramienta y modelo:** opencode / deepseek-flash.
- **Propósito:** corregir textos con mojibake, alinear el formulario de paciente con
  `tipoDocumento`, nombres y apellidos; agregar zona/observaciones a la sesión;
  registrar observaciones dentro del diagnóstico y mostrarlas al paciente; permitir
  el alta de insumos en enfermería; corregir la navegación del portal.
- **Resultado:** selector `CC/TI/CE/PA`; `Diagnostico.observaciones` visible en
  `paciente/documentos`; alta de insumo en `/enfermeria/inventario`; paciente sin
  carga de archivos; enlace roto `/paciente/historial` retirado de la vista de citas;
  el portal queda en citas, documentos y diagnósticos; `spring.thymeleaf.encoding=UTF-8`
  y encoding UTF-8 en Maven.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; confirmación del PO pendiente.
- **Pruebas:** `.\mvnw.cmd -q test`: 67/67 (32 Sprint 2, 23 Sprint 3, 11 navegación,
  1 contexto). `.\mvnw.cmd -q -DskipTests package`: correcto. Smoke test de login
  administrador y panel sin mojibake.

## 2026-12-01 — HU-02: recuperación de contraseña

- **Tarea / HU:** T-08 / HU-02; RN-02; CA-02.1..4 aprobados en esta sesión.
- **Herramienta y modelo:** opencode / deepseek-flash.
- **Propósito:** reactivar HU-02 y enviar por correo un enlace de recuperación con
  vigencia de 30 minutos y uso único.
- **Resultado:** nueva entidad `PasswordResetToken` y tabla
  `password_reset_token`; token aleatorio con hash SHA-256; `PasswordRecoveryController`;
  `Correo` con `spring-boot-starter-mail`; formularios `/recuperar` y
  `/recuperar/{token}`; enlace en login; permisos anónimos en `SecurityConfig`;
  auditoría de solicitud y cambio. SMTP solo por variables de entorno.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**; aprobación del PO registrada.
- **Pruebas:** `.\mvnw.cmd -q test`: 73/73 (6 HU-02, 32 Sprint 2, 23 Sprint 3,
  11 navegación, 1 contexto). `.\mvnw.cmd -q -DskipTests package` correcto.

## 2026-12-01 — Despliegue Clever Cloud

- **Tarea / HU:** preparación de entrega; sin HU nueva.
- **Propósito:** dejar el proyecto listo para desplegar en Clever Cloud con MySQL 8.
- **Resultado:** `database/clevercloud.sql` sin `CREATE DATABASE/USE`, con todas las
  tablas, `citas.servicio_id`, `precio_servicio`, `password_reset_token`, triggers y
  usuarios demo; `server.port=${PORT:8081}`; `system.properties` con Java 21 y
  `Procfile` para `target/vitalvena-1.0.0.jar`. README documenta variables de entorno.
- **Validación:** script ejecutado en base temporal MySQL 8: 16 tablas, 5 usuarios
  demo, 2 triggers y columnas de servicio presentes; base temporal eliminada.
- **Responsables:** dirigió Daniel; revisión de cuatro ojos **PENDIENTE DE REVISIÓN
  HUMANA**.

## Deuda que no se tocó en esta sesión

- RN-06 (vínculo Paciente↔Usuario) y contraseña temporal.
- Pruebas de los CA del Sprint 1.
- Renombrado de paquete a `edu.uts.vitalvena`.
