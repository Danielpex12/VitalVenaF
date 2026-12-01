# Decisiones pendientes — Sprint 3

Estado general: **decididas por el equipo, pendientes de confirmación del PO**.
Estas decisiones no modifican la Constitución, la especificación ni las reglas de
negocio aprobadas; se registran aquí para su elevación al Product Owner.

## D-01 — Identificadores RN/RF/CA del Sprint 3

- Decisión del equipo: usar el marcador `[POR CONFIRMAR]` en `tasks.md`, bitácora,
  matriz de trazabilidad y código de pruebas. No inventar IDs.
- Estado: decidida por el equipo, pendiente de confirmación del PO.
- Se completarán cuando se disponga de la especificación del profesor.

## D-02 — Alcance del médico sobre historias ajenas

- Decisión del equipo: el médico puede consultar la historia de un paciente solo si
  tiene al menos una cita propia con ese paciente, en cualquier estado de la cita.
- Estado: decidida por el equipo, pendiente de confirmación del PO.
- Si esta regla rompe alguna prueba del Sprint 2, no se modifica la prueba: se avisa
  al equipo para decidir.

## D-03 — Vínculo Paciente↔Usuario para el portal

- Decisión del equipo: agregar `usuarios.paciente_id` nullable.
- En `/admin/usuarios/nuevo`, cuando el rol sea `PACIENTE`, el administrador elige el
  paciente a vincular. No se aplica la regla «solo tras cita ATENDIDA».
- El usuario demo `paciente@vitalvena.com` queda vinculado a un paciente demo en
  `DataLoader`.
- Un usuario `PACIENTE` sin paciente vinculado recibe 403 en el portal.
- Estado: decidida por el equipo, pendiente de confirmación del PO.

## D-04 — PDF de recomendaciones post-operatorias

- Decisión del equipo: no agregar librerías ni dependencias nuevas.
- Endpoint `/paciente/documentos/{sesionId}`: verifica que la sesión pertenece al
  paciente autenticado; si no, responde 403.
- El archivo se sirve desde
  `src/main/resources/documentos/recomendaciones-postoperatorias.pdf`.
- Se creó un PDF mínimo válido sin dependencias nuevas, con recomendaciones generales.
- Estado: decidida por el equipo, pendiente de confirmación del PO.

## D-05 — Definición de ocupación para reportes

- Decisión del equipo: ocupación = citas con `estado != CANCELADA`, agrupadas por
  fecha dentro del rango solicitado.
- Estado: decidida por el equipo, pendiente de confirmación del PO.

## D-06 — Campos de insumo

- Decisión del equipo: `Insumo` tiene solo nombre, stock actual y stock mínimo.
- No se agregan código ni unidad.
- Estado: decidida por el equipo, pendiente de confirmación del PO.

## D-07 — Eventos visibles en la auditoría

- Decisión del equipo: mostrar los eventos ya existentes, más `CREACION_SESION` y
  `CREACION_ADENDA`.
- Se incluyen diagnóstico o adjunto solo si ya generan evento, o si agregarlo es un
  cambio de una línea.
- No se incluyen inicio ni fin de consulta.
- Estado: decidida por el equipo, pendiente de confirmación del PO.

## D-08 — Regla de ingresos del reporte

- Decisión del equipo: ingresos = suma de `sesion_tratamiento.precio_registrado` para
  las sesiones cuya cita está dentro del rango de `Cita.fecha`.
- El precio se copia al registrar cada sesión; las citas sin sesión no generan ingreso.
- Un rango con fecha inicial posterior a la fecha final muestra un mensaje y no consulta.
- Estado: decidida por el equipo, pendiente de confirmación del PO.

## D-09 — Alerta y consumo de insumos

- Decisión del equipo: alerta de stock bajo cuando `stockActual <= stockMinimo`.
- El consumo lo registra `AUXILIAR_ENFERMERIA`, descuenta la cantidad del stock actual
  y no crea eventos de auditoría nuevos.
- La cantidad debe ser entera, mayor a cero y no mayor al stock actual.
- Estado: decidida por el equipo, pendiente de confirmación del PO.

## D-10 — Correcciones de formularios y portal

- Tipo de documento del paciente: selector con `CC`, `TI`, `CE` y `PA`.
- Las observaciones de la consulta se guardan dentro de `Diagnostico` y el paciente
  puede verlas en `Mis documentos`.
- El paciente no sube archivos; solo descarga documentos y PDF post-operatorios.
- `AUXILIAR_ENFERMERIA` puede dar de alta insumos desde el inventario.
- Estado: decisión registrada en la sesión de corrección; confirmación formal y
  revisión de cuatro ojos pendientes.

## D-11 — Reactivación de HU-02

- Decisión del PO: se revoca el descarte de HU-02 y se implementa recuperación de
  contraseña con enlace al correo.
- El enlace vence a los 30 minutos y es de un solo uso.
- SMTP por variables de entorno; sin secretos en el repositorio.
- Estado: aprobada en esta sesión; ADR-07 y pruebas de integración registradas.
