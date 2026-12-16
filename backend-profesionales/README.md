# Microservicio de profesionales

Servicio independiente Spring Boot en el puerto `8081`.

Desde la raíz del proyecto, inicia con:

```powershell
.\gradlew.bat -p backend-profesionales bootRun
```

Su base SQLite se crea en `backend-profesionales/data/profesionales.sqlite`. Se puede editar con DB Browser for SQLite; detén el servicio antes de guardar cambios manuales. El microservicio crea y utiliza las tablas `profesionales`, `profesional_horarios` y `citas`.

La tabla `citas` guarda el usuario que reservó, el profesional elegido, especialidad, fecha, hora, motivo y estado. Una combinación de profesional, fecha y hora no se puede reservar dos veces. Las reservas hechas desde el perfil Usuario aparecen en la agenda de Profesional y Administrador.

Endpoints de profesionales: `GET /api/profesionales`, `GET /api/profesionales/{id}`, `POST /api/profesionales`, `PUT /api/profesionales/{id}` y `DELETE /api/profesionales/{id}`.

Endpoints de citas: `GET /api/citas` (agenda del personal), `GET /api/citas?usuarioId=ID` (reservas de una cuenta), `POST /api/citas` y `DELETE /api/citas/{id}`.
