# Base de datos de cuentas

Al iniciar el servicio, se crea `usuarios.sqlite` aquí con las cuentas de demostración y las cuentas nuevas. Ábrelo con DB Browser for SQLite. Detén el servicio antes de editarlo y guarda los cambios con **Write Changes**. Después reinicia el servicio y vuelve a iniciar sesión en la app para actualizar el rol cargado.

La columna `contrasena_hash` guarda hashes PBKDF2, no contraseñas legibles. No la edites manualmente. Puedes revisar y cambiar `nombre`, `correo` y `rol`.
