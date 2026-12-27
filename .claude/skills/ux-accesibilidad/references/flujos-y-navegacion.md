# Flujos y navegación

## Camino feliz y caminos con problemas
El camino feliz es el recorrido ideal. Para cada paso, preguntá también:
- ¿Qué pasa si no hay datos, si falla el servidor o si se corta la conexión?
- ¿Y si el usuario cierra la app a la mitad? ¿Y si vuelve semanas después?
- ¿Y si entra directo a esta pantalla desde un link?

Cada respuesta va a la spec como caso límite.

## Fricción
Es todo lo que frena al usuario. Contá los pasos hasta la acción principal y sacá los que no aportan. La complejidad que no se puede eliminar la absorbe el sistema, no el usuario: valores por defecto, datos ya cargados, pasos cortos.

## Organizar la información
1. **Agrupar** lo que el usuario usa en el mismo momento o para la misma tarea.
2. **Jerarquizar:** qué se ve al entrar y qué queda a un toque. Demasiados niveles o demasiadas opciones cansan igual.
3. **Nombrar** con las palabras del usuario, no con las del sistema.

- Menú principal de 5 opciones en celular, 7 como máximo. Sin categorías que se pisen.
- Primero, organizá por tarea: qué quiere hacer. Después por tema, y adentro por fecha si sirve.
- Mostrá primero lo necesario y dejá el detalle para el siguiente toque.
- Cada pantalla se entiende sola: dice dónde estás y cómo volver.
- No copies la estructura del backend: los módulos no son secciones del menú.

## Patrones de navegación
- **Barra inferior:** secciones principales del mismo nivel.
- **Lista o cards:** muchos elementos fáciles de recorrer.
- **Volver:** siempre que se entra en un nivel más.
- **Barra de progreso:** procesos de varios pasos.
- **Acordeón:** mucho texto que se consulta por partes.
- **Paginado:** para buscar algo puntual. Scroll infinito, solo para explorar.
- **Menú lateral:** opciones secundarias. Lo oculto se usa menos.

## Patrones de interacción
- **Diálogo:** interrumpe. Solo para decisiones que no pueden esperar.
- **Aviso corto:** confirma sin frenar. Tiene que durar lo suficiente para leerlo.
- **Acciones poco usadas:** en un menú "más".

## Priorizar
Valor para el usuario contra esfuerzo: mucho valor y poco esfuerzo va al MVP; poco valor y mucho esfuerzo se descarta. El valor sale de lo que hacen los usuarios, no de la opinión del equipo. Medí algo que ayude a decidir, como en qué paso abandonan.
