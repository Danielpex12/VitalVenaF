# VitalVena

Sitio web de la clínica de flebología VitalVena. El objetivo del sistema es mantener un
expediente vascular seguro, inalterable y auditable, donde cada empleado usa solo las
herramientas que su función requiere.

## Requisitos

- Java 21 o superior.
- MySQL 8 (o el MySQL local disponible con el usuario `root` sin contraseña).
- Maven Wrapper incluido en el repositorio (`mvnw` / `mvnw.cmd`).

## Instalación con MySQL sin contraseña

1. Crear la base de datos y el esquema inicial:

   ```powershell
   mysql -u root -e "source database/vitalvena.sql"
   ```

2. Para una base ya existente, aplicar solo el script aditivo:

   ```powershell
   mysql -u root -e "source database/actualizacion_sin_flyway.sql"
   ```

3. Cargar los usuarios demo con contraseñas ya cifradas:

   ```powershell
   mysql -u root vitalvena -e "source database/usuarios_demo.sql"
   ```

4. La aplicación usa `jdbc:mysql://localhost:3306/vitalvena`, usuario `root` y
   contraseña vacía por defecto. Si se necesita otra configuración, usar `DB_URL`,
   `DB_USER` y `DB_PASSWORD`.

## Ejecución

Definir la contraseña de MySQL solo en el entorno local. Opcionalmente, definir la
contraseña ficticia para que `DataLoader` cree usuarios si la base está vacía:

```powershell
$env:DB_PASSWORD="<clave-local>"
$env:VV_DEMO_PASSWORD="<clave-demo-ficticia>"
java -jar target/vitalvena-1.0.0.jar
```

La aplicación queda disponible en `http://localhost:8081`.

### Usuarios demo

Los correos son fijos. Las contraseñas demo se cargan cifradas con
`database/usuarios_demo.sql`; si la base está vacía y se define `VV_DEMO_PASSWORD`,
`DataLoader` crea los usuarios con esa clave. No se guardan contraseñas en texto plano
en el repositorio:

| Correo | Rol |
|---|---|
| `admin@vitalvena.com` | `ADMINISTRADOR` |
| `medico@vitalvena.com` | `MEDICO` |
| `recepcion@vitalvena.com` | `RECEPCIONISTA` |
| `enfermeria@vitalvena.com` | `AUXILIAR_ENFERMERIA` |
| `paciente@vitalvena.com` | `PACIENTE` |

Si no se ejecutó `database/usuarios_demo.sql` y `VV_DEMO_PASSWORD` no está definida,
no se crean usuarios demo automáticamente.

## Recuperación de contraseña

El enlace de recuperación vence a los 30 minutos y solo puede usarse una vez. El envío
se configura por variables de entorno; no se guardan credenciales en el repositorio:

```powershell
$env:SPRING_MAIL_HOST="<servidor-smtp>"
$env:SPRING_MAIL_PORT="587"
$env:SPRING_MAIL_USERNAME="<usuario-smtp>"
$env:SPRING_MAIL_PASSWORD="<clave-smtp>"
$env:SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH="true"
$env:SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE="true"
$env:VITALVENA_MAIL_FROM="no-reply@vitalvena.com"
$env:VITALVENA_APP_URL="http://localhost:8081"
```

Para desarrollo local se puede usar MailHog en `localhost:1025` o cualquier SMTP de
pruebas. La solicitud responde igual exista o no el correo registrado.

## Despliegue en Clever Cloud

1. Crear un add-on MySQL 8 y abrir su consola SQL.
2. Ejecutar `database/clevercloud.sql`. Ese archivo **no** crea ni selecciona una base:
   usa la base asignada por Clever Cloud. Incluye los usuarios demo al final; si no los
   quieres, omite esa sección.
3. Configurar las variables de entorno de la aplicación:

```text
DB_URL=jdbc:mysql://<host>:<puerto>/<base>?serverTimezone=America/Bogota&useSSL=true&allowPublicKeyRetrieval=true
DB_USER=<usuario-del-addon>
DB_PASSWORD=<clave-del-addon>
VITALVENA_APP_URL=https://<tu-app>.clever-cloud.com
SPRING_MAIL_HOST=<smtp-host>
SPRING_MAIL_PORT=<smtp-port>
SPRING_MAIL_USERNAME=<smtp-user>
SPRING_MAIL_PASSWORD=<smtp-password>
SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH=true
SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE=true
VITALVENA_MAIL_FROM=<correo-remitente>
```

4. `system.properties` fija Java 21 y `Procfile` arranca
   `target/vitalvena-1.0.0.jar`.
5. No subir `target/`, `uploads/` ni archivos locales con credenciales.
6. Si el add-on restringe DDL, ejecutar primero el SQL y definir
   `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` en Clever Cloud.

## Publicación en Git

Subir el contenido de `vitalvenaF`, pero no `target/` ni `uploads/` (ya están en
`.gitignore`). Incluir `database/clevercloud.sql`, `system.properties` y `Procfile`.
No commitear `application-local.properties` ni credenciales SMTP.

## Pruebas

Las pruebas usan el esquema `vitalvena_test`. Con MySQL local sin contraseña:

```powershell
Remove-Item Env:DB_PASSWORD, Env:TEST_DB_PASSWORD -ErrorAction SilentlyContinue
$env:TEST_DB_URL='jdbc:mysql://localhost:3306/vitalvena_test?createDatabaseIfNotExist=true&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&useSSL=false'
$env:TEST_DB_USER='root'
.\mvnw.cmd -q test
```

## Compilación

```powershell
.\mvnw.cmd -q -DskipTests package
```

No usar `clean` ni `clean verify` mientras el proyecto esté abierto en Spring Tools.

## Decisiones y trazabilidad

- `docs/decisiones.md`: decisiones técnicas aprobadas (ADR).
- `docs/decisiones-pendientes.md`: decisiones del equipo pendientes de confirmación del PO.
- `docs/bitacora-ia.md`: bitácora de trabajo asistido.
- `docs/matriz-trazabilidad.md`: relación HU/RN/RF/CA, tareas y pruebas.

Los identificadores RN/RF/CA del Sprint 3 permanecen como `[POR CONFIRMAR]` hasta que
el Product Owner confirme la especificación.
