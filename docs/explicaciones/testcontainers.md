# Testcontainers

## Qué es
Es una librería de Java que levanta contenedores de Docker desde los tests y los borra al terminar.

## Para qué la usamos en este proyecto
Los tests usan la misma versión de PostgreSQL que la app, vacía y separada de la de uso diario. La alternativa era H2, una base en memoria: arranca más rápido, pero no se comporta igual y no serviría para probar los permisos.

## Cómo funciona
1. Un test con `@SpringBootTest` importa `TestDatabaseConfig`.
2. Se levanta `postgres:18` en un puerto libre y se ejecuta el mismo `create-app-user.sql` que usa Docker Compose.
3. La configuración del test reemplaza la dirección y las claves de `application.yml`.
4. Flyway crea las tablas, corren los tests y se borra el contenedor.

Los tests que no tocan la base, como `StudyDayTest`, no levantan nada y tardan milisegundos.

## Conceptos
- **`@SpringBootTest`:** arranca la aplicación completa para el test.
- **`@Import`:** agrega una configuración al test. Todo test que use la base tiene que importar `TestDatabaseConfig`.
- **`DynamicPropertyRegistrar`:** cambia valores de la configuración cuando se conocen recién al ejecutar, como el puerto.
- **`await().untilAsserted(...)`:** repite una comprobación hasta que se cumple o se acaba el tiempo. Hace falta porque los avisos se entregan en otro hilo.

## Ejemplo de nuestro código
`backend/src/test/java/com/mateo/tutor/TestDatabaseConfig.java`:
```java
properties.add("spring.datasource.url", postgres::getJdbcUrl);
properties.add("spring.datasource.password", () -> APP_PASSWORD);
```

## Errores comunes
- **`Could not find a valid Docker environment`:** Docker Desktop está cerrado.
- **Usar `@ServiceConnection`:** conecta la app con el dueño de la base, y los tests pasarían aunque falte un permiso.

## Preguntas de entrevista
**¿Por qué no usás una base en memoria para los tests?**
Porque puede aceptar algo que PostgreSQL rechaza. Con Testcontainers pruebo contra la misma versión que uso, incluidos los permisos de cada usuario.
