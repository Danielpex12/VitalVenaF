# Matriz de trazabilidad — VitalVena

Actualizada al 2026-12-01. Las pruebas viven en
`PasswordRecoveryIntegrationTests`, `Sprint2IntegrationTests`, `Sprint3IntegrationTests`,
`NavegacionIntegrationTests` y `VitalvenaApplicationTests`.

| HU | Sprint | RN | CA | Prueba(s) | Tarea | Estado |
|---|---|---|---|---|---|---|
| HU-01 | 1 | RN-01..04 | CA-01.1..3 | Contexto y login manual | T-01 | Parcial: prueba de timeout pendiente |
| HU-02 | 1 | RN-02 | CA-02.1..4 | `HU02_*` (6 casos) | T-08 | Implementada: enlace por correo, 30 min y uso único |
| HU-03 | 1 | RN-01, RN-02, RN-06 | CA-03.1..4 | — | T-02 | Parcial: RN-06 y contraseña temporal pendientes |
| HU-04 | 1 | RN-03 | CA-04.1..3 | `RN03_*`, `HU18_RN13_*` | T-03 | Hecho |
| HU-05 | 1 | RN-03, RN-05, RN-20 | CA-05.1..3 | `HU05_RN05_*`, `HU05_formulario*` | T-04 | Hecho: selector tipo doc, nombres, apellidos, fecha nacimiento y validaciones |
| HU-06 | 1 | RN-03, RN-07 | CA-06.1..5 | `HU12_RN07_*` | T-05 | Hecho (P-01/P-02/P-07, solape y UNIQUE) |
| HU-07 | 2 | RN-03, RN-13 | CA-07.1..3 | `HU07_RN13_*`, `HU07_CA07_2_*`, `HU07_CA07_3_*` | T-20 | Hecho |
| HU-08 | 2 | RN-09, RN-12 | CA-08.1..5 | `HU08_CA08_1_*`, `HU08_RN09_*`, `HU08_RF08_4_*`, `HU08_CA08_5_*` | T-21 | Hecho |
| HU-09 | 2 | RN-10 | CA-09.1..4 | `HU09_RN10_*`, `HU09_CA09_1_*`, `HU09_CA09_3_*` | T-22 | Hecho |
| HU-10 | 2 | RN-10..12, RN-18 | CA-10.1..4 | `HU10_RN11_*`, `HU10_CA10_1_*`, `HU10_RN10_*`, `HU10_CA10_3_*` | T-23 | Hecho |
| HU-11 | 2 | RN-10, RN-12 | CA-11.1..3 | `HU11_RN10_adjunta*`, `HU11_RN10_rechaza*` | T-24 | Hecho (CA-11.3 es estructural: no existe endpoint de borrado) |
| HU-12 | 2 | RN-07, RN-08 | CA-12.1..5 | `HU12_CA12_1_*`, `HU12_RN08_*`, `HU12_CA12_3_*`, `HU12_CA12_5_*`, `HU12_RN07_*` | T-25 | Hecho |
| HU-18 | 2 | RN-12, RN-13, RN-18 | CA-18.1..4 | `HU18_CA18_3_*`, `HU18_CA18_4_*`, `HU18_RN13_*` | T-26 | Hecho |
| HU-13..17, 19, 20 | 3 | — | — | — | — | Fuera del Sprint 2 |

## Sprint 3 (en curso)

Los IDs RN/CA están `[POR CONFIRMAR]` en `docs/decisiones-pendientes.md`.

| HU | Sprint | RN | CA | Prueba(s) | Tarea | Estado |
|---|---|---|---|---|---|---|
| HU-13 | 3 | [POR CONFIRMAR] | [POR CONFIRMAR] | `PORT_s3_*` (5), `HU13_T44_*` (3), `HU13_documentosMuestranObservacionesDelDiagnostico` | T-37, T-44 | Implementada; citas, documentos y diagnósticos visibles |
| HU-14 | 3 | [POR CONFIRMAR] | [POR CONFIRMAR] | `HU14_*` (7 casos) | T-31 | Implementada; 7/7 pruebas OK |
| HU-15 | 3 | [POR CONFIRMAR] | [POR CONFIRMAR] | `HU15_T40_*` (7 casos) | T-40 | Implementada; 7/7 pruebas OK |
| HU-16 | 3 | [POR CONFIRMAR] | [POR CONFIRMAR] | `HU17_*consumo*` (4), `HU16_T41_*` (5), `HU16_enfermeriaCreaInsumoYRechazaDuplicado` | T-35, T-41 | Implementada; incluye alta de insumos |
| HU-17 | 3 | [POR CONFIRMAR] | [POR CONFIRMAR] | `HU17_*` de inventario (6 casos) | T-34 | Implementada; 6/6 pruebas OK |
| HU-18 | 3 | RN-12, RN-13 | [POR CONFIRMAR] | `HU18_T42_*` (2) | T-42 | Implementada; 2/2 pruebas OK |
| HU-19 | 3 | RN-18 | [POR CONFIRMAR] | `AUD_s3_*` (4), `HU19_T43_*` (3) | T-36, T-43 | Implementada; 7/7 pruebas OK |
| HU-20 | 3 | [POR CONFIRMAR] | [POR CONFIRMAR] | `HU20_T38_*` (13) | T-32, T-33, T-38 | Implementada; 13/13 pruebas OK |

## Pruebas negativas de acceso

| Regla | Prueba |
|---|---|
| Recepcionista no entra a agenda médica | `RN03_recepcionistaNoAccedeAgendaMedica` |
| Médico no entra a triaje de Enfermería | `RN03_medicoNoAccedeTriajeDeEnfermeria` |
| Recepcionista no ve historia clínica | `HU18_RN13_recepcionistaNoVeHistoria` |
| Médico no ve reporte de ocupación | `HU20_RN03_medicoNoAccedeReporteDeOcupacion` |
| Recepción no ve reporte de ingresos | `HU20_RN03_recepcionNoAccedeReporteDeIngresos` |
| Administrador no ve inventario de enfermería | `HU17_RN03_adminNoAccedeInventarioDeEnfermeria` |
| Administrador no registra consumo de insumos | `HU17_RN03_adminNoRegistraConsumoDeInsumos` |
| Recepción no ve auditoría | `AUD_s3_RN03_recepcionNoAccedeAuditoria` |
| Usuario PACIENTE sin vínculo no entra al portal | `PORT_s3_usuarioSinVinculoRecibe403` |
| Administrador no entra al portal del paciente | `PORT_s3_adminNoAccedePortalDelPaciente` |
| Otros roles no acceden a `/medico/pacientes` | `NAV_*_noAccedeListaMedicaDePacientes` (4 casos) |

## Resultado de la última ejecución

- HU-02: 6 pruebas, 0 fallos, 0 errores.
- Sprint 2: 32 pruebas, 0 fallos, 0 errores.
- Sprint 3: 23 pruebas, 0 fallos, 0 errores.
- Navegación T-45: 11 pruebas, 0 fallos, 0 errores.
- Contexto: 1 prueba, 0 fallos.
- Total: 73/73 con `.\mvnw.cmd -q test`; `package` correcto.
- Base: MySQL `vitalvena_test`, esquema creado con `ddl-auto=update` (sin Flyway).
- Estado y revisión de cuatro ojos aún pendientes.
