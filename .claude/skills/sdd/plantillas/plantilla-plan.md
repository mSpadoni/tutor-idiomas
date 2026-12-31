# Plan NNN — <Nombre de la funcionalidad>

Estado: borrador | aprobado

## Resumen
<Cómo se va a resolver, en 2 o 3 frases.>

## Archivos y responsabilidades
- <archivo>: <se crea o se modifica, y qué hace>. RF-x

## Clases y patrones
- <clase>: <de qué se ocupa y con cuáles se relaciona>.
- <Patrón, si hace falta>: <qué problema de esta spec resuelve, qué clases lo forman y qué cuesta>. Si no se usa ninguno, decir por qué alcanza sin patrones.

## Datos
- `<tabla>`: <para qué está>. Clave primaria, claves foráneas, reglas (`NOT NULL`, `UNIQUE`, `CHECK`) e índices, cada uno con la consulta que lo necesita.
- Normalización: <si cumple la tercera forma normal y, si algo se repite a propósito, por qué>.
- Datos que ya existen: <qué pasa con ellos al migrar>.

## Lógica principal
- <función o componente>: <qué recibe, qué devuelve y qué regla aplica>. RF-x

<Algoritmo en pseudocódigo, si hace falta.>

## Conexión con lo que ya existe
<Datos, servicios, pantallas o partes del sistema que usa o cambia.>

## Decisiones técnicas
- <Qué se eligió>, en lugar de <alternativa descartada>, porque <motivo>.

## Estrategia de tests
- <Qué se prueba y cómo>. RF-x

## Cobertura
- RF-1: <partes del plan que lo cubren>.
