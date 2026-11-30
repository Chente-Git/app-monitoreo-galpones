# App Monitoreo de Galpones

App Android para monitorear galpones y gestionar alertas y acciones. Desarrollada en Kotlin con Jetpack Compose y Material 3 para el ramo DSY1105.

## Integrantes

Proyecto de DSY1105 · Desarrollo de Aplicaciones Móviles.

| Integrante | Usuario de GitHub |
|---|---|
| Vicente Mendoza | [Chente-Git](https://github.com/Chente-Git) |

## Descripción

La app permite al personal de una granja avícola vigilar la temperatura y la humedad de sus galpones. Cada galpón se muestra con un semáforo (normal, advertencia o crítico) calculado a partir de umbrales configurables. Cuando un galpón pasa a estado crítico, la app envía una notificación y hace vibrar el teléfono.

Los datos vienen de dos microservicios propios en Spring Boot y se copian en Room, por lo que se pueden leer aunque el servidor no responda. Además se muestra el clima exterior desde la API externa Open-Meteo.

## Funcionalidades

- **Inicio de sesión** con tres perfiles (operario, supervisor y jefatura) y validación por campo.
- **Inicio**: clima exterior y lista de galpones con su estado, temperatura, humedad y hora de la última medición. Se actualiza cada 10 segundos.
- **Detalle de galpón**: valores actuales, umbrales configurados y últimas observaciones.
- **Historial** de mediciones con filtro por galpón.
- **Umbrales**: formulario para definir la temperatura y la humedad mínima y máxima de cada galpón, con validación de rangos.
- **Observaciones (CRUD)**: crear, ver, editar y eliminar, con validación (galpón y descripción de 10 a 200 caracteres).
- **Alertas** activas, **registro de acciones** sobre una alerta y **resumen para jefatura**.
- **Notificación local y vibración** al detectar un galpón en estado crítico (permiso `POST_NOTIFICATIONS`).
- **Estado de red** con aviso de "sin conexión", aviso de servidor sin respuesta y lectura desde Room.
- **Animaciones**: transiciones entre pantallas, pulso del semáforo en estado crítico, cambio animado de color del semáforo y retroalimentación en los formularios.

## Capturas

| Inicio | Detalle | Umbrales |
|---|---|---|
| ![Pantalla de inicio con la lista de los cuatro galpones y sus semáforos](docs/capturas/inicio.png) | ![Detalle de un galpón con temperatura, humedad, umbrales configurados y observaciones recientes](docs/capturas/detalle.png) | ![Formulario de umbrales con los campos de temperatura y humedad](docs/capturas/umbrales.png) |

| Historial | Observación | Notificación |
|---|---|---|
| ![Historial de mediciones con filtro por galpón](docs/capturas/historial.png) | ![Formulario para registrar una observación](docs/capturas/observacion.png) | ![Notificación local avisando que un galpón entró en estado crítico](docs/capturas/notificacion.png) |

## Cómo usar la app

1. **Iniciar sesión.** Escribe el correo y la clave de un usuario de prueba (tabla más abajo) y elige el perfil que corresponde a ese usuario.
2. **Aceptar el permiso de notificaciones** cuando la app lo pida. Sin él no llegan los avisos de estado crítico.
3. **Inicio.** Muestra los galpones con su semáforo: verde (normal), amarillo (advertencia, cerca del límite de los umbrales) y rojo (crítico, fuera de los umbrales). El punto rojo pulsa. Toca un galpón para ver su detalle.
4. **Alertas.** El ícono de campana abre las alertas activas. Al tocar una alerta se abre el formulario para registrar una acción.
5. **Menú de tres puntos** (arriba a la derecha en Inicio):
   - *Historial*: mediciones de todos los galpones; los botones superiores filtran por galpón.
   - *Umbrales*: elige un galpón, ajusta la temperatura y la humedad mínima y máxima, y guarda. Si el valor actual queda fuera del rango, el galpón pasa a crítico y llega una notificación con vibración.
   - *Registrar observación*: elige un galpón y escribe entre 10 y 200 caracteres. La observación aparece luego en el detalle del galpón, donde se puede editar (lápiz) o eliminar (basurero).
   - *Resumen para jefatura*: solo visible con el perfil de jefatura.
   - *Cerrar sesión*.
6. **Sin conexión.** Si el dispositivo pierde internet aparece un aviso en la parte inferior y la app sigue mostrando los datos guardados en Room.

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
| POST | `/api/usuarios/login` | Iniciar sesión |
| GET | `/api/alertas` | Listar alertas |
| PUT | `/api/alertas/{id}/estado` | Cambiar el estado de una alerta |
| GET | `/api/acciones` | Listar acciones |
| POST | `/api/acciones` | Registrar una acción |

### API externa

`GET https://api.open-meteo.com/v1/forecast?latitude=-33.45&longitude=-70.66&current=temperature_2m,relative_humidity_2m`

Datos de [Open-Meteo](https://open-meteo.com). No requiere clave. La respuesta no se guarda en la base de datos.

## Pasos de ejecución

Requisitos: Android Studio reciente (incluye el JDK) y un emulador con Android 8.0 (API 26) o superior. Para las notificaciones, Android 13 o superior. La primera vez se necesita internet para descargar dependencias.

1. Clonar el repositorio.
2. Levantar los microservicios, cada uno en su propia terminal:
   ```
   cd backend
   ./gradlew :ms-galpones:bootRun
   ```
   ```
   cd backend
   ./gradlew :ms-alertas:bootRun
   ```
   Si en Mac la terminal no encuentra Java, ejecutar antes:
   `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"`
3. Comprobar que responden: http://localhost:8081/api/galpones y http://localhost:8082/api/alertas
4. Abrir la carpeta raíz en Android Studio, esperar la sincronización y presionar Run.
5. Iniciar sesión con un usuario de prueba. El perfil elegido debe coincidir con su rol.

**Celular físico:** cambiar `SERVIDOR` en `data/remote/ClienteRetrofit.kt` por la IP del computador (misma red wifi).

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

## APK firmado

- Llave: `firma/galpones-release.jks` (alias `galpones`).
- Configuración: `keystore.properties` y el bloque `signingConfigs` de `app/build.gradle.kts`.
- Generar: `./gradlew assembleRelease`. El archivo queda en `app/build/outputs/apk/release/app-release.apk`.
- Para subirlo al repositorio: `mkdir -p apk && cp app/build/outputs/apk/release/app-release.apk apk/`
- Verificar la firma: `apksigner verify --print-certs apk/app-release.apk` (está en `build-tools` del Android SDK).

La llave y su clave están en el repositorio porque la evaluación lo pide. No deben usarse en una app real.

**Archivos generados** (APK firmado y llave .jks):

![Archivo galpones-release.jks en la carpeta firma y app-release.apk en la carpeta apk](docs/capturas/apk-y-jks.png)

**Verificación de la firma del APK** con `apksigner`:

![Salida de apksigner con el certificado del APK](docs/capturas/firma-apk.png)

## Estructura de carpetas

```
backend
├── ms-galpones      Spring Boot: controller → service → repository → H2
└── ms-alertas       Spring Boot: alertas, acciones y usuarios
firma                Llave .jks del APK
app/src/main/java/com/duoc/galpones
├── data
│   ├── local        Room (AppDatabase, dao, entity)
│   ├── mapper       Conversión entre entidades y modelos
│   ├── red          MonitorRed: estado de la conexión
│   ├── remote       Retrofit: los dos microservicios y Open-Meteo
│   └── repository   Implementaciones de los repositorios
├── di               AppContainer: dependencias manuales
├── domain           Modelos, contratos, validaciones y reglas
├── platform         Notificaciones y vibración
└── ui               Pantallas y ViewModels (Compose, Material 3)
```

## Pruebas

81 pruebas unitarias con JUnit y kotlinx-coroutines-test, en `app/src/test/`:

| Carpeta | Qué prueba |
|---|---|
| `viewmodel/` | Los ViewModels, con repositorios falsos en memoria |
| `repository/` | Los repositorios, con DAOs y APIs falsos |
| `domain/` | Validadores y cálculo del semáforo |
| `dobles/` | Las implementaciones falsas (no son pruebas) |

- Ejecutar: `./gradlew testDebugUnitTest`
- Cobertura: en Android Studio, clic derecho en `test` → *Run Tests with Coverage*. La pauta pide 80% de la lógica: revisar los paquetes `ViewModel` y `data.repository` (las pantallas Compose no se cuentan como lógica).

## Arquitectura

MVVM con contenedor de dependencias manual. La pantalla observa el estado del ViewModel; el ViewModel usa un repositorio; el repositorio habla con el servidor (Retrofit) y guarda en Room. La pantalla siempre lee desde Room. Más detalle en [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md).
