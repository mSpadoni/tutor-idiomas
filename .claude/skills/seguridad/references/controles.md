# Controles para revisar

Ordenados según OWASP Top 10 (2025). Revisá solo los que toca el cambio.

1. **Control de acceso.** Hay un test que entra sin token (401) y otro que pide un dato de otro usuario (404).
2. **Configuración.** CORS permite solo el frontend. No hay contraseñas por defecto ni páginas de error con detalles internos.
3. **Dependencias.** La nueva está aprobada, es mantenida y no tiene vulnerabilidades graves conocidas. GitHub Actions lo controla.
4. **Criptografía.** La clave de IA se guarda con AES-GCM y un valor aleatorio distinto cada vez (IV). La clave maestra viene de una variable de entorno. Fuera de tu PC, todo va por HTTPS.
5. **Inyección.** Ninguna consulta une textos. Un test guarda `<script>alert(1)</script>` como lectura y la app lo muestra como texto.
6. **Diseño.** Las reglas se controlan en el backend, no solo en la pantalla. Las entradas tienen un tamaño máximo.
7. **Autenticación.** El token lo valida Spring contra Keycloak: firma, emisor y vencimiento. Cerrar sesión funciona.
8. **Integridad.** Los archivos y las respuestas externas se validan antes de usarse. No se cargan objetos serializados de origen desconocido.
9. **Registros.** Quedan anotados los accesos denegados y los errores, con fecha y usuario. No hay tokens, claves ni textos personales.
10. **Errores.** Si algo falla en el medio, no queda guardado a medias ni se concede acceso.

## Búsquedas rápidas
- Claves: `git grep -nEi "(password|secret|api[_-]?key|token) *[=:]"`
- HTML sin escapar: `git grep -n "dangerouslySetInnerHTML"`
- Archivos que no deberían estar: `git ls-files | grep -E "\.env$|\.pem$|\.key$"`
