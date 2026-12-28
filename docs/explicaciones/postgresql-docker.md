# PostgreSQL en Docker

## Qué es
PostgreSQL es una base de datos relacional: guarda filas en tablas con columnas y tipos definidos. Docker la ejecuta en un contenedor, sin instalarla en Windows.

## Para qué la usamos en este proyecto
Guarda las tarjetas, el progreso y el historial. Con MongoDB cada documento puede tener otra forma; acá los datos son siempre iguales y conviene que la base rechace los incompletos. También permite guardar varios cambios juntos o ninguno, y dar permisos por tabla.

## Cómo funciona
1. `docker compose` lee `infra/docker-compose.yml` y las claves de `infra/.env`.
2. La primera vez crea la base `tutor` y el usuario `tutor_owner`.
3. Después ejecuta `create-app-user.sql`, que crea `tutor_app`.
4. Los datos quedan en un volumen: siguen ahí aunque se borre el contenedor.

| Usuario | Quién lo usa | Qué puede hacer |
|---|---|---|
| `tutor_owner` | Flyway | crear y cambiar tablas |
| `tutor_app` | la app | leer y escribir filas, donde una migración le dio permiso |

## Conceptos
- **Mínimo privilegio:** cada usuario tiene solo los permisos que necesita. Si alguien lograra ejecutar SQL desde la app, no podría borrar tablas.
- **`GRANT`:** da un permiso sobre una tabla. Está al final de cada migración.
- **`127.0.0.1:5432:5432`:** el puerto se abre solo para esta PC, no para la red.
- **`healthcheck`:** comando que dice si la base ya acepta conexiones. `--wait` espera a que dé bien.
- **`${VARIABLE:?mensaje}`:** si falta la variable, Docker se detiene y muestra el mensaje.
- **`\getenv`:** instrucción de `psql` que lee una variable de entorno. Así la clave no está escrita en el script.

## Ejemplo de nuestro código
`infra/postgres/create-app-user.sql`:
```sql
\getenv app_password DB_APP_PASSWORD
CREATE ROLE tutor_app LOGIN PASSWORD :'app_password';
```

## Errores comunes
- **Cambiar una clave en `.env` y que no funcione:** los usuarios se crean solo cuando la base está vacía. Se cambia con `ALTER ROLE`. Borrar el volumen (`down -v`) también sirve, pero borra todos los datos.
- **`permission denied for table`:** falta el `GRANT` en la migración que creó la tabla.
- **`invalid value for parameter "TimeZone"`:** Windows usa el nombre `America/Buenos_Aires`, que esta imagen no acepta. Por eso la app fija UTC al arrancar.
- **`port is already allocated`:** otro proyecto usa el 5432.

## Preguntas de entrevista
**¿Por qué dos usuarios de base de datos?**
Para separar quién cambia la estructura de quién usa los datos. La app no puede crear ni borrar tablas, y el historial va a poder agregar filas pero no modificarlas.

**¿Por qué PostgreSQL y no MongoDB?**
Los datos tienen siempre la misma forma y se relacionan entre sí. Las restricciones y las transacciones me ayudan a no guardar un repaso a medias.
