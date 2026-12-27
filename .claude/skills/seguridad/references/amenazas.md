# Preguntas para la spec

## Qué datos toca
- ¿Hay datos personales o claves? ¿Hace falta guardarlos? Lo que no se guarda no se puede filtrar.
- ¿Quién puede verlos y cuánto tiempo se conservan?
- Si se pide un dato personal nuevo: ¿el usuario sabe para qué se usa y dio su consentimiento? (Ley 25.326)

## Qué puede salir mal (STRIDE)
- **Suplantación:** ¿alguien puede actuar como otro usuario?
- **Manipulación:** ¿se puede cambiar un dato en el pedido, como un id, un nivel o una fecha?
- **Repudio:** ¿hace falta saber después quién hizo qué y cuándo?
- **Divulgación:** ¿un error, un registro o una respuesta muestra de más?
- **Denegación de servicio:** ¿alguien puede saturarlo con textos o archivos enormes?
- **Elevación de privilegios:** ¿un usuario común puede hacer algo de administrador?

## Si usa IA
El proveedor protege su modelo. Esto es lo que le toca a la app:
- **La clave del usuario:** cifrada, usada solo desde el backend y nunca enviada al navegador.
- **Lo que se manda:** solo lo necesario, sin datos personales de más. Sale de la app hacia otra empresa.
- **Lo que vuelve:** es un dato no confiable. Se valida, se muestra como texto y no decide permisos ni ejecuta acciones. Un texto cargado por el usuario puede traer órdenes para el modelo ("ignorá lo anterior").
