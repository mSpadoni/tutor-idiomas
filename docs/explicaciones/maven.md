# Maven

## Qué es
Es la herramienta que descarga las librerías de Java, compila el código, ejecuta los tests y arma el programa. Todo se configura en `pom.xml`.

## Para qué la usamos en este proyecto
Cumple el papel de `npm` y de los `scripts` de `package.json`. La alternativa era Gradle, que se configura con código; elegimos Maven porque su configuración es siempre igual y más fácil de leer.

## Cómo funciona
1. `mvn -f backend verify` lee `backend/pom.xml`.
2. Descarga las librerías que falten a una carpeta común de la PC (`.m2`), no a una por proyecto como `node_modules`.
3. Ejecuta las fases en orden: compilar, tests, empaquetar y verificar. Pedir una ejecuta todas las anteriores.
4. En `verify`, Checkstyle revisa el estilo. Si algo falla, el comando termina con error.

## Conceptos
- **`parent`:** configuración que se hereda. La de Spring Boot fija versiones que funcionan juntas, por eso casi ninguna librería lleva versión.
- **BOM (`dependencyManagement`):** lista de versiones sin instalar nada. La usamos para Spring Modulith.
- **`scope`:** cuándo se usa una librería. `test` es solo para los tests, como `devDependencies`; `runtime` se usa al ejecutar, pero no al compilar.
- **Starter:** dependencia de Spring Boot que trae un grupo de librerías ya configuradas.
- **Checkstyle:** revisa el estilo del código, como ESLint. Las reglas están en `backend/checkstyle.xml`.

## Ejemplo de nuestro código
`backend/pom.xml`:
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.2.1</version>
</parent>
```

## Errores comunes
- **"mvn no se reconoce":** la terminal se abrió antes de instalar Maven. Hay que cerrarla y abrir otra.
- **Agregar una versión que ya fija el `parent`:** puede traer librerías que no son compatibles entre sí.

## Preguntas de entrevista
**¿Qué diferencia hay entre `mvn test` y `mvn verify`?**
`test` compila y ejecuta los tests. `verify` hace eso, empaqueta y además ejecuta los controles finales, en nuestro caso Checkstyle.

**¿Para qué sirve un BOM?**
Fija en un solo lugar las versiones de varias librerías que tienen que coincidir. Así cada dependencia se declara sin versión.
