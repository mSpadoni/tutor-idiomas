---
name: diseno-de-base
description: "Usala siempre que diseñes, cambies o revises tablas, columnas o migraciones. Dice cómo normalizar, qué claves poner, qué no guardar y cómo mostrarle el diseño al usuario."
---
# Diseño de la base

Esta skill dice cómo decidir las tablas y cómo mostrarlas. Para los tipos de datos y los índices, usá `postgresql-table-design`. Si se contradicen, manda esta.

## Reglas
1. **Toda tabla tiene clave primaria.** Decí qué repetición impide. En `day_card` es sesión + tarjeta: "house" no se puede contar dos veces el mismo día.
2. **Cada dato va en un solo lugar.** Las tablas cumplen la tercera forma normal:
   - Un solo valor por celda. "right" tiene dos significados: son dos filas de `card_meaning`, no "correcto; derecha".
   - Cada dato depende de toda la clave, no de una parte.
   - Ningún dato depende de otro que no sea clave.
3. **Lo que se puede calcular no se guarda.** Cuántas tarjetas se hicieron hoy se cuenta. Se guarda solo si no se puede volver a calcular, como una fecha que salió de un sorteo.
4. **Si algo se repite a propósito, se dice por qué** y qué impide que las dos copias se contradigan. Que sea más rápido vale solo si se midió que hace falta.
5. **La base cuida sus datos.** Lo que apunta a otra tabla lleva clave foránea, salvo que sea de otro módulo. Lo obligatorio, los límites y lo que no se repite van también como reglas de la base, aunque el código los valide.

## Cómo mostrársela al usuario
Por cada tabla nueva o que cambia:
- Para qué está, con una frase.
- Dos o tres **filas de ejemplo**, con datos reales de la app.
- Su clave primaria y qué impide.
- Con cuáles se une.
- Por qué ese dato va ahí y no en otra tabla.

## Al revisar
Escribí dos o tres filas de ejemplo por tabla y buscá:
- El mismo dato escrito dos veces, sin un motivo en el plan.
- Una tabla sin clave primaria.
- Varios valores en una misma celda.
- Un dato guardado que se puede calcular.

Cualquiera de los cuatro es motivo de rechazo.
