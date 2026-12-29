-- Usuario con el que se conecta la app. No puede crear ni borrar tablas:
-- cada migración le da permiso solo sobre lo que necesita.
-- \getenv lee la clave de una variable de entorno y :'app_password' la usa entre comillas.
-- Así la clave no queda escrita en este archivo.
\getenv app_password DB_APP_PASSWORD
CREATE ROLE tutor_app LOGIN PASSWORD :'app_password';
