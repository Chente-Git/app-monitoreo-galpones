# App Monitoreo de Galpones

App Android para monitorear la temperatura y la humedad de los galpones de una granja avícola, gestionar sus alertas y administrar a las personas que la usan. Hecha en Kotlin con Jetpack Compose y Material 3, conectada a dos microservicios propios en Spring Boot. Proyecto de DSY1105 · Desarrollo de Aplicaciones Móviles (Evaluación Final Transversal).

## Integrantes

| Integrante | Usuario de GitHub |
|---|---|
| Vicente Mendoza | [Chente-Git](https://github.com/Chente-Git) |

Planificación en Trello: https://trello.com/b/aUlxq4HZ

## Problema que resuelve

En una granja avícola, si un galpón se calienta o se humedece demasiado, las aves pueden morir en pocas horas. La app muestra cada galpón con un semáforo (normal, advertencia o crítico), avisa con notificación y vibración cuando un galpón pasa a crítico y deja registro de quién atendió cada alerta.

## Roles de usuario

Hay 4 roles. Cada uno hereda los permisos del anterior y agrega uno nuevo (ver `domain/model/Perfil.kt`).

| Rol | Qué puede hacer |
|---|---|
| Operario | Ver galpones, historial y alertas. Registrar observaciones y acciones. |
| Supervisor | Lo del operario + configurar umbrales. |
| Jefatura | Lo del supervisor + ver el resumen de alertas. |
| Administrador | Lo de jefatura + administrar usuarios (cambiar rol y eliminar). |

Toda cuenta nueva parte como **Operario**. Solo el administrador puede cambiar el rol.

## Funcionalidades

- **Inicio de sesión** con correo y clave. El rol lo devuelve el servidor.
- **Registro de usuarios** con nombre, correo, clave y confirmación.
- **Recuperar clave**: el servidor genera una clave temporal (simula el correo que llegaría).
- **Mi perfil**: ver el rol y sus permisos, editar nombre, correo y clave, y **tomar una foto de perfil con la cámara**.
- **Administrar usuarios** (solo administrador): lista, cambio de rol y eliminación con confirmación.
- **Inicio**: clima exterior (API externa) y lista de galpones con su semáforo. Se actualiza cada 10 segundos.
- **Detalle de galpón**: valores actuales, umbrales y observaciones.
- **Historial** de mediciones con filtro por galpón.
- **Umbrales** (supervisor o superior): formulario con validación de rangos.
- **Observaciones (CRUD)**: crear, ver, editar y eliminar.
- **Alertas** activas, **registro de acciones** y **resumen para jefatura**.
- **Notificación local y vibración** cuando un galpón entra en estado crítico.
- **Modo sin conexión**: aviso de "sin conexión" y lectura de los datos guardados en Room.
- **Animaciones**: transiciones entre pantallas, logo que aparece al abrir el login, pulso del semáforo crítico, errores de formulario que aparecen y desaparecen, cambio suave de la foto de perfil y tarjetas de usuarios que se reordenan.

Todos los formularios muestran un **ícono de error y un mensaje debajo de cada campo** con problemas. Las reglas están en `domain/validation`, fuera de las pantallas.

## Recursos nativos

| Recurso | Permiso | Dónde se usa |
|---|---|---|
| Cámara | `CAMERA` (se pide al tocar "Tomar foto") | Mi perfil → foto de perfil |
| Notificaciones | `POST_NOTIFICATIONS` (Android 13+) | Aviso de galpón crítico |
| Vibración | `VIBRATE` | Acompaña al aviso crítico |
| Estado de red | `ACCESS_NETWORK_STATE` | Banner "sin conexión" |

Si la persona rechaza un permiso, la app muestra un mensaje y, si el rechazo es permanente, ofrece abrir los ajustes.

## Almacenamiento local y externo

| Dónde | Qué guarda | Por qué |
|---|---|---|
| **Externo**: H2 de cada microservicio | Todo: galpones, mediciones, observaciones, alertas, acciones y usuarios | Es la fuente oficial, compartida por todos los teléfonos. |
| **Local**: Room (SQLite) | Copia de galpones, mediciones, observaciones, alertas y acciones | Para seguir viendo los datos sin conexión. |
| **Local**: archivo en memoria interna | Foto de perfil | Es personal del teléfono; no hace falta subirla. |
| **Solo memoria** (`SesionActual`) | Usuario conectado | Los datos de usuarios no se copian al teléfono por seguridad. |

## Endpoints utilizados

### ms-galpones (puerto 8081)

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/galpones` | Listar galpones y umbrales |
| PUT | `/api/galpones/{id}/umbrales` | Cambiar umbrales |
| GET | `/api/mediciones` | Listar mediciones |
| POST | `/api/mediciones` | Registrar una medición (simula un sensor) |
| GET | `/api/observaciones` | Listar observaciones |
| POST | `/api/observaciones` | Crear observación |
| PUT | `/api/observaciones/{id}` | Editar observación |
| DELETE | `/api/observaciones/{id}` | Eliminar observación |

### ms-alertas (puerto 8082)

| Método | Ruta | Uso |
|---|---|---|
| POST | `/api/usuarios/login` | Iniciar sesión (401 si las credenciales son incorrectas) |
| POST | `/api/usuarios/registro` | Crear cuenta como Operario (409 si el correo existe) |
| POST | `/api/usuarios/recuperar-clave` | Generar clave temporal (404 si el correo no existe) |
| GET | `/api/usuarios` | Listar usuarios |
| PUT | `/api/usuarios/{id}` | Editar perfil (nombre, correo y clave opcional) |
| PUT | `/api/usuarios/{id}/rol` | Cambiar rol |
| DELETE | `/api/usuarios/{id}` | Eliminar usuario |
| GET | `/api/alertas` | Listar alertas |
| PUT | `/api/alertas/{id}/estado` | Cambiar el estado de una alerta |
| GET | `/api/acciones` | Listar acciones |
| POST | `/api/acciones` | Registrar una acción |

### API externa (consumida con Retrofit)

`GET https://api.open-meteo.com/v1/forecast?latitude=-33.45&longitude=-70.66&current=temperature_2m,relative_humidity_2m`

Datos de [Open-Meteo](https://open-meteo.com). No requiere clave. Se muestra en la tarjeta de clima de Inicio y no se guarda en ninguna base de datos.

## Pasos de ejecución

Requisitos: Android Studio reciente (incluye el JDK) y un emulador con Android 8.0 (API 26) o superior. Para las notificaciones, Android 13 o superior. La primera vez se necesita internet para descargar dependencias.

1. Clonar el repositorio.
2. **Si ya habías ejecutado la versión anterior**, borrar la carpeta `backend/ms-alertas/datos` (la tabla de usuarios cambió).
3. Levantar los microservicios, cada uno en su propia terminal:
   ```
   cd backend/ms-galpones
   ./gradlew bootRun
   ```
   ```
   cd backend/ms-alertas
   ./gradlew bootRun
   ```
   Si en Mac la terminal no encuentra Java, ejecutar antes:
   `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"`
4. Comprobar que responden: http://localhost:8081/api/galpones y http://localhost:8082/api/usuarios
5. Abrir la carpeta raíz en Android Studio, esperar la sincronización y presionar Run.
6. Iniciar sesión con un usuario de prueba.

**Celular físico:** cambiar `SERVIDOR` en `data/remote/ClienteRetrofit.kt` por la IP del computador (misma red wifi).

**Cámara en el emulador:** en el AVD, la cámara trasera "VirtualScene" o "Emulated" muestra una imagen de prueba.

**Base de datos:** H2 en archivo (`backend/<servicio>/datos/`). Consola en http://localhost:8081/h2-console con URL `jdbc:h2:file:./datos/galpones` (alertas: puerto 8082 y `./datos/alertas`), usuario `sa`, sin clave. Para volver a los datos iniciales, detener el servicio y borrar su carpeta `datos`.

**Demostrar datos en tiempo real:** con la app en Inicio, ejecutar y esperar hasta 10 segundos:
```
curl -X POST http://localhost:8081/api/mediciones -H "Content-Type: application/json" -d '{"galponId":4,"temperatura":40,"humedad":60}'
```

### Usuarios de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Operario | operario@galpones.cl | Operario123 |
| Supervisor | supervisor@galpones.cl | Supervisor123 |
| Jefatura | jefatura@galpones.cl | Jefatura123 |
| Administrador | admin@galpones.cl | Admin1234 |

## APK firmado

- APK: `apk/app-release.apk`
- Llave: `firma/galpones-release.jks` (alias `galpones`).
- Configuración: `keystore.properties` y el bloque `signingConfigs` de `app/build.gradle.kts`.
- Generar: `./gradlew assembleRelease`. El archivo queda en `app/build/outputs/apk/release/app-release.apk`.
- Para subirlo al repositorio: `mkdir -p apk && cp app/build/outputs/apk/release/app-release.apk apk/`
- Verificar la firma: `apksigner verify --print-certs apk/app-release.apk` (está en `build-tools` del Android SDK).

La llave y su clave están en el repositorio porque la evaluación lo pide. No deben usarse en una app real.

![Archivo galpones-release.jks en la carpeta firma y app-release.apk en la carpeta apk](docs/capturas/apk-y-jks.png)

![Salida de apksigner con el certificado del APK](docs/capturas/firma-apk.png)

## Capturas

| Login | Registro con errores | Recuperar clave |
|---|---|---|
| ![Login con el logo del galpón, campos de correo y clave y enlaces para registrarse y recuperar la clave](docs/capturas/login.png) | ![Formulario de registro con un ícono y un mensaje de error rojo bajo cada campo inválido](docs/capturas/registro_errores.png) | ![Recuperar clave mostrando la clave temporal generada por el servidor](docs/capturas/recuperar.png) |

| Mi perfil | Administrar usuarios |
|---|---|
| ![Mi perfil con botón para tomar foto, el rol Administrador y sus cinco permisos, y el formulario de datos](docs/capturas/perfil.png) | ![Lista de usuarios con su rol y botón para eliminar](docs/capturas/usuarios.png) |

| Inicio | Detalle | Umbrales |
|---|---|---|
| ![Pantalla de inicio con la lista de los cuatro galpones y sus semáforos](docs/capturas/inicio.png) | ![Detalle de un galpón con temperatura, humedad, umbrales configurados y observaciones recientes](docs/capturas/detalle.png) | ![Formulario de umbrales con los campos de temperatura y humedad](docs/capturas/umbrales.png) |

| Historial | Observación | Notificación |
|---|---|---|
| ![Historial de mediciones con filtro por galpón](docs/capturas/historial.png) | ![Formulario para registrar una observación](docs/capturas/observacion.png) | ![Notificación local avisando que un galpón entró en estado crítico](docs/capturas/notificacion.png) |

## Estructura de carpetas

```
backend
├── ms-galpones      Spring Boot: galpones, mediciones y observaciones
└── ms-alertas       Spring Boot: usuarios, alertas y acciones
firma                Llave .jks del APK
apk                  APK firmado
docs                 Arquitectura, guía de defensa y capturas
app/src/main/java/com/duoc/galpones
├── data
│   ├── local        Room (AppDatabase, dao, entity)
│   ├── mapper       Conversión entre entidades y modelos
│   ├── red          MonitorRed: estado de la conexión
│   ├── remote       Retrofit: los dos microservicios y Open-Meteo
│   └── repository   Implementaciones de los repositorios
├── di               AppContainer: dependencias manuales
├── domain           Modelos, roles (Perfil), contratos, validaciones y reglas
├── platform         Cámara, notificaciones y vibración
└── ui               Pantallas y ViewModels (Compose, Material 3)
```

## Programación orientada a objetos

- **Herencia y polimorfismo**: `Perfil` es una clase abstracta. `Operario`, `Supervisor`, `Jefatura` y `Administrador` la heredan y sobrescriben (`override`) los permisos. La navegación pregunta `perfil.puedeEditarUmbrales()` sin saber qué clase concreta es.
- **Interfaces**: cada repositorio es una interfaz (`domain/repository`) con una implementación real (`data/repository`) y otra falsa para las pruebas.
- **Excepciones**: `CorreoEnUsoException` (propia) cuando el servidor responde 409; `try/catch` en ViewModels y repositorios; `intentar { }` para que la app no se cierre sin servidor.

## Pruebas

120 pruebas unitarias con JUnit y kotlinx-coroutines-test, en `app/src/test/`:

| Carpeta | Qué prueba |
|---|---|
| `viewmodel/` | Los ViewModels, con repositorios falsos en memoria |
| `repository/` | Los repositorios, con DAOs y APIs falsos |
| `domain/` | Validadores, roles (herencia y polimorfismo) y cálculo del semáforo |
| `dobles/` | Las implementaciones falsas (no son pruebas) |

- Ejecutar: `./gradlew testDebugUnitTest`
- Cobertura: `./gradlew createDebugUnitTestCoverageReport` y abrir `app/build/reports/coverage/test/debug/index.html`. También en Android Studio: clic derecho en `test` → *Run Tests with Coverage*.
- Resultado: **93 % de las líneas de lógica** (ViewModels, repositorios, mapeadores y `domain`). Las pantallas Compose, Room generado y el tema no se cuentan como lógica.

## Trabajo colaborativo

- Commits por persona: https://github.com/Chente-Git/app-monitoreo-galpones/graphs/contributors
- Pull requests: https://github.com/Chente-Git/app-monitoreo-galpones/pulls?q=is%3Apr
- Tareas: https://trello.com/b/aUlxq4HZ

## Arquitectura

MVVM con contenedor de dependencias manual. La pantalla observa el estado del ViewModel; el ViewModel usa un repositorio; el repositorio habla con el servidor (Retrofit) y guarda en Room. Más detalle en [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md). Para preparar la defensa: [docs/GUIA_DEFENSA.md](docs/GUIA_DEFENSA.md).
