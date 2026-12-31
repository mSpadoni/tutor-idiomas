---
name: diseno-de-codigo
description: "Usala siempre que planees, escribas, revises o refactorices clases e interfaces. Dice cuándo una clase hace falta, cómo repartir responsabilidades, cuándo usar un patrón y qué señales muestran un mal diseño."
---
# Diseño de código

El objetivo es código simple, que se pueda explicar en una entrevista. Dónde va cada clase lo dice `arquitectura-modulos`; cómo se escribe un patrón, `123-java-design-patterns`. Si se contradicen con esta, mandan `AGENTS.md` y `arquitectura-modulos`.

## Antes de crear una clase o una interfaz
1. **¿Quién tiene los datos para resolverlo?** El método va ahí, no en una clase nueva que se los pide.
2. **¿Qué pasa si la borro?** Si solo le pasaba el pedido a otra, no hace falta. Si la lógica aparecería repetida en quienes la usan, sí.
3. **¿Se puede decir qué hace en una frase, sin "y"?** Si no, son dos.
4. **¿La interfaz tiene dos implementaciones?** La de los tests cuenta. Con una sola, no la crees. Excepción: los puertos de un módulo hexagonal.

## Principios, como preguntas
- **Una responsabilidad:** ¿quién pediría cambiar esta clase? Si son dos personas por motivos distintos, separala.
- **Abierto/cerrado:** ¿un caso nuevo obliga a tocar código que ya andaba? Vale desde el segundo caso real, no antes.
- **Sustitución:** ¿alguna hija deja un método vacío, o lanza un error que la madre no lanza? Usá composición.
- **Interfaces chicas:** ¿alguien recibe métodos que no usa?
- **Dependencias hacia adentro:** ¿una regla nombra a Spring, a la base o a HTTP?

## Patrones
Un patrón se usa si resuelve un problema que ya está en la spec. Decí tres cosas: qué problema es, cómo quedaría sin el patrón y qué cuesta. Si sin el patrón se lee mejor, no lo uses. Un `if` con dos casos que no van a crecer está bien.

## Señales de mal diseño
La lista, con ejemplos de esta app, está en `references/senales.md`. Una señal es un motivo para mirar, no una falta.

## Al refactorizar
1. No cambia lo que hace la app. Si cambia, es otra tarea.
2. Primero, los tests que muestran lo que hace hoy. Si faltan, escribilos antes.
3. Un cambio por vez, con los tests en verde después de cada uno.
4. No borres un test que cubre una regla, aunque la clase cambie de nombre.
5. No toques lo que una spec aprobada va a reemplazar.

## En el plan
Por cada clase nueva: qué hace, qué pasaría sin ella y con cuáles se relaciona. Si no podés contestar lo segundo, sacala.

## Al revisar
**Bloquea:**
- Un test de `DesignRulesTest` o de `ModuleBoundariesTest` que falla, o que se cambió para que pase.
- Una regla del negocio en un controller o en un adaptador.
- La misma regla escrita en dos lugares.
- Una clase, una interfaz o un patrón que el plan no pedía y que solo pasa pedidos.

**Es una sugerencia:** el resto de las señales.

Basada en las clases y el resumen de Diseño de Sistemas del usuario. Las preguntas 2 y 4 y parte de las señales vienen de las skills `codebase-design` y `code-review`, de Matt Pocock (licencia MIT).
