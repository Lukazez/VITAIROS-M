# Base SQLite del catálogo de profesionales

Al iniciar este servicio se crea `profesionales.sqlite` en esta carpeta y se agregan datos de demostración solo si la tabla está vacía.

Para editar el catálogo manualmente:

1. Detén el servicio con `Ctrl+C`.
2. Abre `profesionales.sqlite` con DB Browser for SQLite.
3. Modifica la tabla `profesionales` y los horarios en `profesional_horarios`.
4. Guarda los cambios y vuelve a iniciar el servicio.

Los registros son datos ficticios para demostración. Las citas simuladas permanecen en la base local de Android.
# Base del catálogo y las reservas

El servicio guarda la agenda en `profesionales.sqlite`. Al iniciarlo se crea la tabla `citas` junto a las tablas del catálogo. Abre este archivo en DB Browser for SQLite y usa **Browse Data → citas** para revisar las reservas.

`schema.sql` es el esquema SQL rastreable en GitHub. El archivo real `.sqlite` se genera localmente y está excluido de Git.

Guarda cambios con **Write Changes** y cierra la base en DB Browser antes de iniciar o reiniciar el microservicio. Las reservas nuevas de la aplicación se guardan automáticamente en esta tabla.
