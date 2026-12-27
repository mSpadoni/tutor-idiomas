# Constitución — Tutor de Idiomas

Principios innegociables. Toda spec, plan y tarea debe cumplirlos. Si dos documentos se contradicen, el orden es: esta constitución, `AGENTS.md` y las skills. Se avisa el conflicto.

1. **La spec manda**: nada se programa si no está en la spec activa. Si falta una decisión, se para y se pregunta. No necesitan spec los cambios que no modifican lo que hace la app (textos, configuración, documentación) ni los arreglos para que cumpla una spec ya aprobada.
2. **Una sola app, con límites claros**: cada módulo es dueño de sus tablas. Los demás usan su API pública o sus eventos, y el test de límites siempre pasa. Un módulo o una dependencia nueva requiere aprobación.
3. **Reglas separadas de la tecnología**: los cálculos (repasos, niveles, racha) son funciones puras, sin Spring ni base de datos, y reciben "hoy" como parámetro.
4. **Tests como puerta**: cada regla y cada endpoint tiene su test. El de un endpoint cubre el caso correcto, sus errores y el intento de acceder a datos de otro usuario. Nada entra a `main` con un test en rojo.
5. **Los datos del usuario se protegen**: los repasos nunca se pierden y cada usuario accede solo a lo suyo. Su clave de IA se guarda cifrada; las claves del sistema van en variables de entorno.
6. **Lo externo puede fallar**: toda llamada a un servicio externo (IA, voz, Keycloak) tiene tiempo límite, y la respuesta de la IA se valida antes de usarse. Sin IA, las tarjetas y el lector siguen funcionando.
7. **Idioma**: código en inglés; interfaz y documentación en español.
