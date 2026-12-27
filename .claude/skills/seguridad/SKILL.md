---
name: seguridad
description: "Usala siempre que escribas la spec, programes o revises algo con login, permisos, datos de usuarios, claves, formularios, textos cargados por el usuario, endpoints, dependencias o llamadas a la IA. Dice qué proteger y cómo comprobarlo."
---
# Seguridad

Esta skill dice qué proteger y cómo comprobarlo. Para escribir el código en Spring, usá `304-frameworks-spring-boot-security`, sin su parte de contraseñas: las maneja Keycloak.

## Al escribir una spec
Abrí `references/amenazas.md` y hacé sus preguntas. Cada respuesta importante pasa a ser un RF o un caso límite. Lo que quede afuera se anota como riesgo aceptado, con su motivo.

## Al programar
1. **Todo cerrado por defecto.** Un endpoint es público solo si la spec lo dice.
2. **El usuario sale del token, nunca del pedido.** No uses un id de usuario que venga en la URL o en el cuerpo.
3. **Cada dato se busca junto con su dueño.** Si no es suyo, respondé 404: así no se sabe si existe.
4. **Toda entrada se valida en el backend**, aunque el frontend ya la valide: tipo, largo y valores permitidos.
5. **Las consultas llevan parámetros.** Nunca armes SQL uniendo textos.
6. **Los textos del usuario se muestran como texto**, nunca como HTML. En React, no uses `dangerouslySetInnerHTML`.
7. **Ante un error, denegá y deshacé la operación.** El mensaje dice qué puede hacer el usuario, sin detalles internos.
8. **Las claves no aparecen** en el código, los registros, las respuestas ni los eventos.
9. **Mínimo privilegio.** El usuario de la base que usa la app no puede crear ni borrar tablas: eso lo hace otro, el de las migraciones.
10. **No inventes seguridad.** Ni cifrado ni login propios: usá librerías conocidas y mantenidas.

## Al revisar
Abrí `references/controles.md` y comprobá los puntos que correspondan al cambio, con un test o con el resultado de un comando. "Parece seguro" no alcanza.
Son motivo de rechazo: acceso a datos de otro usuario, una clave expuesta, una consulta sin parámetros o un endpoint público que la spec no pide.

## Si encontrás una clave expuesta
Pará y avisá. Borrarla del código no alcanza, porque queda en el historial de Git: hay que anularla y crear otra.
