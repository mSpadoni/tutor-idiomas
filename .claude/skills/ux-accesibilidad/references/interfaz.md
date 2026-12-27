# Interfaz

## Orden
- **Espacios en múltiplos de 8** (4 para ajustes finos). Margen lateral en celular: 16 o 24 px.
- **Cerca = relacionado.** El espacio entre grupos es mayor que dentro del grupo.
- **Grilla:** 4 columnas en celular, 8 en tablet y 12 en escritorio.
- **Todo alineado** a un mismo eje. Texto a la izquierda, nunca justificado.
- El espacio en blanco es parte del diseño: no lo llenes.

## Medidas de referencia
- Campos y botón principal: 56 px de alto.
- Barra superior e inferior: 56 px. Íconos: 24 px, con área para tocar de 44 px o más.
- Cards: 16 px de relleno.
- Texto: 16 px. Secundario: 14 px. Mínimo: 12 px.

## Jerarquía
- El tamaño, el peso y el color dicen qué es importante. Un solo elemento manda por pantalla.
- **Un botón principal** por pantalla; los demás, secundarios.
- Lo que se destaca del resto se recuerda. Si todo se destaca, nada se destaca.
- En una lista se recuerdan más el primero y el último: poné ahí lo importante.
- Se lee en forma de F: lo clave, arriba y a la izquierda.

## Botones y opciones
- Grandes y cerca del pulgar los que más se usan. Los peligrosos, separados.
- Menos opciones, decisión más rápida. Si son muchas, agrupá o filtrá.
- Tiene que parecer lo que es: un botón parece botón y un link parece link.
- Los estados se distinguen: normal, foco, presionado, deshabilitado y cargando.

## Color
- **60 / 30 / 10:** neutro, secundario y acento. El acento se reserva para la acción principal.
- Estados: verde éxito, rojo error, amarillo o naranja advertencia, azul información. Siempre con texto o ícono.
- Los colores se definen una vez como variables. No escribas valores sueltos en los componentes.

## Texto
- Una o dos familias, sin serifa para la interfaz.
- Interlineado de 1,5 y líneas de hasta 80 caracteres.
- Frases en mayúscula y minúscula, no todo en mayúsculas.
- Tamaños en `rem`, para que respeten la configuración del usuario.
- Los botones dicen la acción: "Guardar cambios", no "Enviar".

## Íconos
Simples, del mismo estilo y de significado conocido. Si hay duda, con texto al lado.

## Componentes
De chico a grande: átomo (botón), molécula (campo con su etiqueta y error), organismo (formulario), plantilla y página. Antes de crear uno, buscá si ya existe. Un componente compartido no tiene reglas de negocio.
