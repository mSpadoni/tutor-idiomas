# Spring Modulith

## Qué es
Es una librería de Spring para dividir una sola aplicación en módulos. Comprueba con un test que cada módulo respete los límites y guarda los avisos (eventos) que se mandan entre ellos.

## Para qué la usamos en este proyecto
Queremos una sola app, porque trabaja una persona, pero sin que todo dependa de todo. La alternativa eran microservicios, que agregan red, despliegues y varias bases. Otra era ordenar en carpetas sin control, y nada avisaría cuando alguien rompe un límite.

## Cómo funciona
Los límites:
1. Cada carpeta directa de `com.mateo.tutor` es un módulo: hoy, `cards`, `progress` y `shared`.
2. Lo que está suelto en la carpeta es público. Lo que está en subcarpetas es interno.
3. `ModuleBoundariesTest` lee las clases y falla si un módulo usa la parte interna de otro.

Los avisos:
1. `cards` publica `CardReviewed` dentro de una transacción.
2. Modulith guarda el aviso en `event_publication`, en esa misma transacción. Si se cancela, el aviso tampoco queda.
3. Al confirmarse, lo entrega en otro hilo a `ReviewRecorder`, de `progress`, que tiene su propia transacción y agrega una fila al historial.
4. Si sale bien, lo marca `COMPLETED`. Si falla, `FAILED`, y la fila queda para reintentarlo.

`cards` no nombra a `progress` en ningún lado. `progress` conoce de `cards` solo lo público: `CardReviewed` y `ReviewType`.

## Conceptos
- **Evento:** objeto que cuenta algo que ya pasó. Quien lo publica no sabe quién lo recibe. Se parece a `EventEmitter` de Node, pero queda guardado en la base.
- **`@ApplicationModuleListener`:** método que recibe un evento después de confirmada la transacción, en otro hilo y con una transacción nueva.
- **`@ApplicationModule(type = OPEN)`:** el módulo no tiene parte interna. Lo usa `shared`, configurado en `package-info.java`, un archivo que guarda datos sobre la carpeta.
- **Idempotencia:** recibir dos veces lo mismo tiene el mismo efecto que una. Como un aviso se puede reintentar, `CardReviewed` lleva un `reviewId`, que es la clave del historial: si llega otra vez, `ON CONFLICT DO NOTHING` no agrega otra fila.

## Ejemplo de nuestro código
`backend/src/main/java/com/mateo/tutor/cards/CardReviewed.java`:
```java
public record CardReviewed(
        UUID reviewId, long cardId, ReviewType type, Instant reviewedAt,
        int levelBefore, int levelAfter,
        int intervalBefore, int intervalAfter,
        int easeBefore, int easeAfter) {
```

Quien lo escucha, en `backend/src/main/java/com/mateo/tutor/progress/command/ReviewRecorder.java`:
```java
@ApplicationModuleListener
void recordReview(CardReviewed review) {
    reviewRecords.addIfAbsent(new ReviewRecord(
            review.reviewId(), review.cardId(), review.type(), review.reviewedAt(),
            review.levelBefore(), review.levelAfter(),
            review.intervalBefore(), review.intervalAfter(),
            review.easeBefore(), review.easeAfter()));
}
```

## Errores comunes
- **Publicar sin transacción:** el aviso no se entrega, porque espera una confirmación que nunca llega.
- **Suponer que llega una sola vez:** si falla a la mitad se puede entregar de nuevo. Quien escucha tiene que comprobar el `reviewId`.
- **Leer un campo de un bean con `@ApplicationModuleListener`:** Spring entrega un *proxy*, un objeto que envuelve al real, y sus campos están vacíos. Hay que usar un método.

## Preguntas de entrevista
**¿Por qué un monolito modular y no microservicios?**
Porque trabaja una sola persona y no necesito escalar partes por separado. Los límites están comprobados por un test, así que separar un módulo más adelante sigue siendo posible.

**¿Qué pasa si falla el módulo que escucha el evento?**
La respuesta del usuario ya está guardada y no se pierde. El evento queda en la base como fallido y se puede volver a entregar.
