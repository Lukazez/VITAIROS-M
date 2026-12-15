# Microservicio de cuentas y roles

Spring Boot en el puerto `8082`. Guarda cuentas y roles en `data/usuarios.sqlite`, un archivo SQLite que puedes abrir con DB Browser for SQLite. Detén el servicio antes de modificar la base; al reiniciarlo, vuelve a iniciar sesión en la app para cargar el rol actualizado.

## Cuentas de demostración

Estas cuentas se crean automáticamente si no existen. Comparten la clave `Vitairos2026`:

| Rol | Correo |
|---|---|
| Administrador | `admin@vitairos.cl` |
| Orientador | `orientador@vitairos.cl` |
| Profesional | `profesional@vitairos.cl` |
| Usuario | `usuario@vitairos.cl` |

Toda cuenta creada desde el registro de la app obtiene el rol `USUARIO`.

## Ejecutar

Desde la raíz del proyecto:

```powershell
.\gradlew.bat -p backend-usuarios bootRun
```

Endpoints: `POST /api/usuarios/registro`, `POST /api/usuarios/login`, `GET /api/usuarios`, `PUT /api/usuarios/{id}/rol`, `PUT /api/usuarios/{id}/perfil` y `DELETE /api/usuarios/{id}`. La lista, los cambios de rol y la eliminación requieren sesión de Administrador. El administrador no puede eliminarse a sí mismo. Las contraseñas se guardan con PBKDF2.
