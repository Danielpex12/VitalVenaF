# tasks.md — VitalVena

Convención: cada tarea cita HU, RN y CA. La columna «Hace / Valida» respeta el
principio de cuatro ojos (nunca la misma persona).

## Sprint 1 — Seguridad, usuarios y agendamiento

| Tarea | HU | RN | CA | Estado | Hace / Valida |
|---|---|---|---|---|---|
| T-01 Seguridad, login y logout con BCrypt | HU-01 | RN-01..04 | CA-01.1..3 | Hecho (sin prueba S1) | Daniel / Melissa |
| T-02 Gestión de usuarios y roles | HU-03 | RN-01, RN-02, RN-06 | CA-03.1..4 | Parcial: falta vínculo paciente y contraseña temporal | Melissa / Daniel |
| T-03 Menú por rol y 403 | HU-04 | RN-03 | CA-04.1..3 | Hecho (pruebas negativas S2) | Daniel / Melissa |
| T-04 Registro de pacientes | HU-05 | RN-03, RN-05, RN-20 | CA-05.1..3 | Hecho: selector de tipo doc, nombres, apellidos, fecha nacimiento y validaciones | Melissa / Daniel |
| T-05 Agendamiento básico | HU-06 | RN-03, RN-07 | CA-06.1..5 | Hecho con P-01/P-02/P-07, solape y UNIQUE | Melissa / Daniel |
| T-06 Auditor único | Todas | RN-18 | — | Hecho | Daniel / Melissa |
| T-07 Esquema, parámetros y perfil de pruebas | Todas | ADR-06, P-01..P-08 | — | Hecho (sin Flyway) | Daniel / Melissa |
| T-08 Recuperación de contraseña | HU-02 | RN-02 | CA-02.1..4 | Implementada: enlace por correo, 30 min y uso único | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-09 Pruebas del Sprint 1 | HU-01..06 | — | CA-01..06 | Deuda: cubrir CA del S1 | Melissa / Daniel |

## Sprint 2 — Historia clínica, agenda y triaje

| Tarea | HU | RN | CA | Estado | Hace / Valida |
|---|---|---|---|---|---|
| T-20 Agenda del médico | HU-07 | RN-03, RN-13 | CA-07.1..3 | Hecho y probado | Daniel / Melissa |
| T-21 Triaje y preparación | HU-08 | RN-09, RN-12 | CA-08.1..5 | Hecho y probado | Melissa / Daniel |
| T-22 Iniciar y finalizar consulta | HU-09 | RN-10 | CA-09.1..4 | Hecho y probado | Daniel / Melissa |
| T-23 Diagnóstico CEAP | HU-10 | RN-10, RN-11, RN-12, RN-18 | CA-10.1..4 | Hecho y probado | Daniel / Melissa |
| T-24 Adjunto Eco-Doppler | HU-11 | RN-10, RN-12 | CA-11.1..3 | Hecho y probado | Melissa / Daniel |
| T-25 Reprogramar y cancelar | HU-12 | RN-07, RN-08 | CA-12.1..5 | Hecho y probado | Melissa / Daniel |
| T-26 Historia clínica y acceso auditado | HU-18 | RN-12, RN-13, RN-18 | CA-18.1..4 | Hecho y probado | Daniel / Melissa |
| T-27 Plantillas y navegación por rol | HU-07..18 | RN-03 | CA-04.1 | Hecho | Daniel / Melissa |
| T-28 Pruebas de integración S2 (MySQL) | HU-07..18 | RN-03, RN-07..13, RN-18 | 28 CA | Hecho: 32 pruebas S2 + contexto | Melissa / Daniel |
| T-29 Script SQL manual (sin Flyway) | Todas | ADR-06 | — | Hecho | Daniel / Melissa |
| T-30 Documentación, matriz y bitácora | Todas | §3.5, S9, S10 | — | Hecho | Daniel / Melissa |

## Sprint 3 — Tratamientos, inventario, auditoría y portal

Los identificadores RN/RF/CA de este sprint están `[POR CONFIRMAR]` según
`docs/decisiones-pendientes.md`. No se inventan IDs.

| Tarea | HU | RN | CA | Estado | Hace / Valida |
|---|---|---|---|---|---|
| T-31 Catálogo de servicios y precios | HU-14 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; 7/7 pruebas HU-14 | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-32 Reporte de ocupación de citas | HU-20 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; 5/5 pruebas de ocupación | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-33 Reporte de ingresos por citas atendidas | HU-20 | [POR CONFIRMAR] | [POR CONFIRMAR] | Parcial; se reemplaza en T-38 por sesiones | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-34 Inventario de insumos | HU-17 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; incluye alta de insumos y 7/7 pruebas de inventario | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-35 Consumo de insumos y panel ordenado | HU-16 | [POR CONFIRMAR] | [POR CONFIRMAR] | Parcial; se completa en T-41 con cita | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-36 Vista de auditoría para administrador | HU-19 | RN-18 | [POR CONFIRMAR] | Completada con T-43 | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-37 Portal del paciente con vínculo | HU-13 | [POR CONFIRMAR] | [POR CONFIRMAR] | Completada con T-44; citas, documentos y diagnósticos visibles | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-38 Reportes por sesiones de tratamiento | HU-20 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; 93/93 pruebas OK | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-39 Versión final | — | — | — | Implementada; 93/93 pruebas OK; paquete 1.0.0 | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-40 Sesión de tratamiento | HU-15 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; formulario con zona y observaciones; 7/7 pruebas HU-15 | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-41 Consumo de insumos ligado a cita | HU-16 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; 83/83 pruebas OK | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-42 Historial con sesiones de tratamiento | HU-18 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; 85/85 pruebas OK | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-43 Auditoría con filtros | HU-19 | RN-18 | [POR CONFIRMAR] | Implementada; 88/88 pruebas OK | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-44 Descarga de PDF post-operatorio | HU-13 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; 91/91 pruebas OK | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-45 Navegación completa por rol | — | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; 73/73 pruebas OK | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-46 Correcciones de formularios y portal | HU-05, HU-13, HU-15, HU-17 | [POR CONFIRMAR] | [POR CONFIRMAR] | Implementada; encoding, zona/observaciones, diagnóstico visible y alta de insumos | IA / PENDIENTE DE REVISIÓN HUMANA |
| T-47 Preparación Clever Cloud | — | — | — | Implementada; SQL Clever, puerto PORT, system.properties y Procfile | IA / PENDIENTE DE REVISIÓN HUMANA |

## Deuda registrada (no bloqueante del Sprint 2)

- HU-03: vínculo obligatorio Paciente↔Usuario (RN-06), contraseña temporal y cambio
  en el primer inicio.
- HU-05: tipo de documento, apellidos, fecha de nacimiento no futura y unicidad
  compuesta (tipo + número).
- HU-01: timeout P-04 ya configurado; falta prueba específica de expiración.
- Refactor de pruebas y DTOs del Sprint 1.
- Renombrado de paquete a `edu.uts.vitalvena`.
- Privilegios de base de datos separados para la aplicación y para las tareas DDL.

## Comandos

```powershell
.\mvnw.cmd -q -DskipTests package
$env:TEST_DB_PASSWORD="<clave-local>"
.\mvnw.cmd -q test
```
