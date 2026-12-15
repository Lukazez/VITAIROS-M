# VITAIROS-M

Aplicación Android académica de orientación y acompañamiento emocional para **DSY1105**. Está desarrollada en Kotlin y Jetpack Compose. Permite crear una cuenta local, registrar estados de ánimo, consultar ejercicios de autocuidado y probar integraciones con APIs. El microservicio propio administra un catálogo de recursos; la app también consulta una API externa de frases.

> **Alcance de la demostración:** VITAIROS-M no diagnostica, no reemplaza la atención profesional ni ofrece contacto real con profesionales. El chat usa respuestas predefinidas y las reservas son simulaciones. Las cuentas y los registros se guardan en el dispositivo. Usa datos ficticios durante presentaciones y pruebas.

## Integrantes

- David Perez
- Lukas Valdes

## Funciones

### Bienvenida y cuentas

- La bienvenida explica el alcance académico de la aplicación y pide confirmarlo antes de continuar.
- El registro y el inicio de sesión funcionan localmente en el dispositivo; no se crea una cuenta en un servidor.
- El formulario valida nombre, formato del correo y contraseña. Para cuentas nuevas, la contraseña debe tener al menos 8 caracteres.
- `PasswordHasher` no guarda la contraseña como texto legible: genera una huella con PBKDF2-HMAC-SHA256, una sal aleatoria por cuenta y 600.000 iteraciones. En el inicio de sesión se vuelve a calcular y comparar la huella; no se puede recuperar la contraseña original desde ella.
- Al cerrar sesión se limpia la sesión activa. Los datos locales de cada cuenta se conservan para el próximo inicio de sesión.

### Registro emocional

- Permite seleccionar uno de cinco estados: **Muy desanimado, Desanimado, Neutral, Bien** y **Muy bien**.
- La categoría es opcional. Las opciones incluyen estudios, trabajo, relaciones, familia, sueño, bienestar y otro.
- La nota personal también es opcional y admite hasta 600 caracteres.
- El historial pertenece a la cuenta local. La pantalla permite consultar el resumen, filtrar registros y eliminar uno con confirmación.

### Perfil y foto

- El perfil permite seleccionar una imagen de la galería o tomar una foto con una aplicación de cámara instalada.
- La foto se guarda en el almacenamiento privado de la app y se asocia al ID de la cuenta. No se sube al microservicio ni a la API externa.
- La imagen se reduce para limitar su tamaño, se orienta usando sus datos EXIF y se recodifica antes de guardarla. Al recodificarla no se conservan metadatos de ubicación.
- Para la cámara se comparte únicamente un archivo temporal mediante `FileProvider`. La app no solicita un permiso propio de cámara ni permiso general de almacenamiento.
- Cancelar la captura o seleccionar una imagen no válida conserva la foto anterior.

### Recordatorios

- Se puede activar un recordatorio diario en el dispositivo o probar una notificación inmediata desde la pantalla de inicio.
- La programación se realiza con WorkManager y se repite aproximadamente cada 24 horas. Android puede retrasarla; no es una alarma a una hora exacta.
- En Android 13 o posterior se solicita permiso de notificaciones. Si se rechaza, las demás funciones de la app siguen disponibles.
- La notificación usa un texto genérico y no incluye datos del historial. La preferencia se guarda en el dispositivo y se puede desactivar desde Inicio.

### Biblioteca de recursos

- Incluye cinco ejercicios locales con búsqueda, filtros por categoría y pasos desplegables. Estos recursos están disponibles desde la propia app.
- Presenta además un catálogo remoto administrado por el microservicio Spring Boot. Desde la biblioteca se pueden listar, agregar, editar y eliminar recursos del catálogo remoto.
- Si no existe contenido en la base del microservicio, al primer inicio se cargan cinco recursos de demostración. La base H2 se conserva en un archivo local del backend.
- La pantalla consulta una API externa de frases y permite cargar otra frase. La app no traduce automáticamente el texto recibido; el idioma depende del contenido que entregue esa API y algunas frases pueden aparecer en inglés.
- La biblioteca requiere conexión a internet para la API externa y conexión al equipo que ejecuta el microservicio para el catálogo remoto. Si el catálogo no está disponible, la app presenta el error y conserva los ejercicios locales.

### Chat y catálogo de profesionales

- El chat presenta temas y mensajes predefinidos. No permite escribir texto libre ni utiliza inteligencia artificial generativa; cada opción activa una respuesta preparada.
- La pantalla de profesionales permite recorrer un catálogo de demostración y simular una solicitud de reserva. Las citas se guardan localmente y se pueden revisar o cancelar desde la app; no se envían a una persona ni a una agenda real.

## Tecnologías y arquitectura

- **Android:** Kotlin, Jetpack Compose, Material 3 y Navigation Compose.
- **Estado y lógica:** ViewModels y corrutinas.
- **Base local:** Room para cuentas, registros emocionales y citas simuladas.
- **Imágenes:** `FileProvider`, selector de imágenes del sistema y AndroidX ExifInterface.
- **Recordatorios:** WorkManager y notificaciones de Android.
- **Red móvil:** Retrofit y Gson para consumir las APIs REST.
- **Microservicio propio:** Java 21, Spring Boot, Spring Data JPA, validación y H2.

### Estructura principal

```text
app/src/main/java/cl/duoc/vitairosm/
├── MainActivity.kt               Navegación y sesión compartida
├── model/                        Entidades, DAO, Room y repositorios
│   └── remote/RecursoApi.kt       Interfaces Retrofit y configuración HTTP
├── ui/screens/                   Pantallas y componentes Compose
├── ui/theme/                     Colores, tema y tipografía
├── viewmodel/                    Estado, validaciones y operaciones de pantalla
└── worker/                       Programación y entrega de recordatorios

app/src/test/                     Pruebas locales de JVM
app/src/androidTest/              Pruebas instrumentadas en Android
backend/src/main/java/            API REST y lógica del microservicio
backend/src/main/resources/       Configuración de Spring Boot y H2
```

## Ejecutar la aplicación Android

1. Abre en Android Studio la carpeta raíz del proyecto, donde se encuentra `settings.gradle.kts`.
2. Usa el JDK incluido con Android Studio e instala Android SDK Platform 37. La app admite Android 8.0 (API 26) o posterior.
3. Sincroniza Gradle. La primera sincronización necesita acceso a los repositorios de dependencias.
4. Inicia un emulador o conecta un dispositivo y selecciona la configuración `app`.
5. Pulsa **Run**. Acepta la bienvenida y crea una cuenta de prueba.

Para probar la selección de fotos, usa un emulador con una app que permita seleccionar imágenes. Para probar la cámara, habilita una cámara en la configuración del emulador.

## Ejecutar el microservicio

El backend necesita JDK 21. Desde una terminal en la raíz del proyecto, ejecuta:

```powershell
.\gradlew.bat -p backend bootRun
```

El servicio escucha en el puerto `8080`. La URL configurada en `ClientesRetrofit.kt` es `http://10.0.2.2:8080/`, que permite al emulador Android acceder al computador anfitrión. Mantén el microservicio ejecutándose mientras pruebas el catálogo remoto.

En un teléfono físico, cambia `URL_MICROSERVICIO` en `app/src/main/java/cl/duoc/vitairosm/model/remote/RecursoApi.kt` por la dirección IP local del computador, conecta ambos dispositivos a la misma red y permite el tráfico del puerto 8080 en el firewall de desarrollo. En Android 17 (API 37), la app solicita permiso de acceso a la red local antes de consultar el catálogo.

El backend usa H2 en modo archivo. La base se crea junto al proceso del backend como `backend/vitairos_recursos.mv.db`, se conserva entre ejecuciones y está excluida del control de versiones. El servicio es para demostración local: no incorpora autenticación ni debe publicarse directamente en internet. La variante `debug` permite HTTP sin cifrar para esta conexión local; un despliegue real debe usar HTTPS y configurar medidas de seguridad adecuadas.

### Endpoints del catálogo

Base URL para el emulador: `http://10.0.2.2:8080/api/recursos`.

| Método | Ruta | Operación |
|---|---|---|
| `GET` | `/api/recursos` | Lista los recursos |
| `GET` | `/api/recursos/{id}` | Consulta un recurso |
| `POST` | `/api/recursos` | Crea un recurso |
| `PUT` | `/api/recursos/{id}` | Actualiza un recurso |
| `DELETE` | `/api/recursos/{id}` | Elimina un recurso |

Las solicitudes de creación y actualización usan JSON con `titulo`, `descripcion`, `categoria`, `emoji`, `duracion` y `pasos`. El backend valida los campos y guarda el catálogo en H2.

## API externa de frases

La aplicación consume la API de Frases Estoicas mediante Retrofit usando `https://frasesestoicas.com/api/v1/` y el endpoint `GET /quotes/`. La integración lee texto, autor y, cuando está disponible, obra. La respuesta es contenido externo: su idioma y disponibilidad dependen de esa API. La aplicación no envía a este servicio cuentas, contraseñas, estados de ánimo, notas ni fotos.

## Pruebas y generación del APK

Pruebas unitarias de Android:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Pruebas instrumentadas (requieren un emulador iniciado o un dispositivo conectado):

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Generar el APK de depuración:

```powershell
.\gradlew.bat :app:assembleDebug
```

El archivo queda en `app/build/outputs/apk/debug/app-debug.apk` y se firma con la clave de depuración de Android. La versión release usa el keystore del equipo y carga sus datos desde `C:\Users\david\Documents\vitairos_key\release-signing.properties`, que queda fuera del repositorio. Para configurarlo localmente, crea ese archivo con:

```properties
storeFile=../vitairos_key/key_vitairos
storePassword=TU_CONTRASEÑA
keyAlias=TU_ALIAS
keyPassword=TU_CONTRASEÑA
```

La ruta `storeFile` se interpreta desde la carpeta raíz del proyecto. No incluyas este archivo ni las contraseñas en Git. El `versionCode` actual es `2` y el `versionName` es `1.1`, para que Android reconozca esta compilación como una actualización de la versión `1.0`. Genera la variante `release` y verifica el APK con `apksigner verify --verbose --print-certs` antes de distribuirlo. Conserva siempre el mismo keystore para que la actualización pueda instalarse sobre versiones anteriores.

## Datos y privacidad de la demostración

- Las cuentas, sus hashes de contraseña, los registros emocionales y las citas simuladas se guardan localmente con Room.
- Las fotos quedan en almacenamiento privado, separadas por cuenta. Las copias de seguridad automáticas y la transferencia de datos de la app están excluidas en la configuración Android.
- La preferencia de recordatorios pertenece al dispositivo, no a una cuenta.
- El catálogo remoto contiene recursos de demostración en el backend. La API de frases entrega contenido público externo.
- El chat es una simulación. La app no realiza diagnósticos, no contacta profesionales ni confirma reservas reales.

## Planificación

- Trello: [VITAIROS-M DSY1105](https://trello.com/invite/b/6adea38be83b0cc61cab2dff/ATTI88b650a4dac4d6aa61f1d3b5f4bac650F15ED530/vitairos-m-dsy1105)
- Repositorio GitHub: - : [VITAIROS-M](https://github.com/Lukazez/VITAIROS-M.git)
