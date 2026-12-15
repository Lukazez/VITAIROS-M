# Microservicio de recursos

Servicio independiente Spring Boot en el puerto `8080`.

Desde la raíz del proyecto, inicia con:

```powershell
.\gradlew.bat -p backend bootRun
```

Su base SQLite se crea en `backend/data/recursos.sqlite`. Se puede editar con DB Browser for SQLite; detén el servicio antes de guardar cambios manuales.

Endpoints: `GET /api/recursos`, `GET /api/recursos/{id}`, `POST /api/recursos`, `PUT /api/recursos/{id}` y `DELETE /api/recursos/{id}`.
