# Base SQLite del catálogo de recursos

Al iniciar el servicio se crea `recursos.sqlite` en esta carpeta. Si la tabla está vacía, el servicio carga recursos de demostración.

Para editar el catálogo manualmente:

1. Detén el servicio con `Ctrl+C`.
2. Abre `recursos.sqlite` con DB Browser for SQLite.
3. Edita la tabla `recursos`. Los pasos se guardan en `recurso_pasos`.
4. Guarda los cambios y vuelve a iniciar el servicio.

Se recomienda detener el backend antes de editar para evitar que una escritura simultánea sobrescriba cambios.
