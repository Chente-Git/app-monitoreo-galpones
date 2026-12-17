# Guía para la defensa

Documento de estudio. Explica dónde está cada requisito de la pauta, cómo viaja un dato y qué responder a las preguntas más probables.

---

## 1. El proyecto en 30 segundos

> "Es una app para una granja avícola. Muestra la temperatura y humedad de cada galpón con un semáforo, avisa con notificación y vibración cuando uno se pone crítico y registra quién atendió cada alerta. Tiene 4 roles con permisos distintos. La app está hecha en Kotlin con Compose y MVVM, se conecta a dos microservicios Spring Boot propios con base de datos H2, guarda una copia local en Room para funcionar sin internet y consume la API externa Open-Meteo para el clima."

---

## 2. Dónde está cada punto de la pauta

| Pauta | Qué mostrar | Archivo |
|---|---|---|
| POO: clases, herencia, polimorfismo (10 %) | Jerarquía de roles | `domain/model/Perfil.kt` |
| | Se usa sin saber la clase concreta | `ui/navigation/AppNavHost.kt` (ruta INICIO) |
| | Excepción propia | `domain/Errores.kt` → `CorreoEnUsoException` |
| | Interfaces con 2 implementaciones | `domain/repository/*` (real en `data/repository`, falsa en `test/dobles`) |
| Modularidad + persistencia local (10 %) | Carpetas `data`, `domain`, `ui`, `platform`, `di` | árbol del proyecto |
| | Room | `data/local/AppDatabase.kt`, `dao/`, `entity/` |
| | Foto guardada en el teléfono | `platform/camara/FotoPerfil.kt` |
| GitHub + Trello (10 %) | Commits por persona, PRs, tablero | GitHub → Insights → Contributors; Trello |
| 2 recursos nativos (15 %) | Cámara | `ui/perfil/PerfilScreen.kt` → `FotoConCamara` |
| | Notificación + vibración | `platform/notificaciones/NotificadorCritico.kt`, `platform/vibracion/Vibrador.kt` |
| | Permisos | `ui/permisos/ManejadorPermiso.kt`, `AndroidManifest.xml` |
| Pantallas y formularios completos (15 %) | Login, registro, recuperar, perfil, usuarios, inicio, detalle, historial, umbrales, observación, alertas, acción, resumen | `ui/**/…Screen.kt` |
| | Validación por campo con ícono | `ui/components/CampoFormulario.kt` |
| | Reglas fuera de la pantalla | `domain/validation/*.kt` |
| Microservicios (20 %) | Controller → Service → Repository → H2 | `backend/ms-alertas`, `backend/ms-galpones` |
| API externa (5 %) | Retrofit a Open-Meteo, tarjeta de clima | `data/remote/ClimaApiService.kt`, `ui/components/TarjetaClima.kt` |
| Pruebas unitarias 80 % (10 %) | 120 pruebas, 93 % de la lógica | `app/src/test/` |
| APK firmado (5 %) | `.jks`, `signingConfigs`, APK | `firma/`, `keystore.properties`, `app/build.gradle.kts`, `apk/` |

---

## 3. MVVM explicado con el registro de usuario

Sigue este ejemplo de punta a punta; todos los demás formularios funcionan igual.

```
RegistroScreen ──(onRegistrar)──▶ RegistroViewModel ──▶ ValidadorUsuario
      ▲                                  │
      │ collectAsState                   ▼
      └──── StateFlow<RegistroUiState> ◀── UsuarioRepository ──▶ Retrofit ──▶ ms-alertas ──▶ H2
```

1. **Pantalla** (`ui/registro/RegistroScreen.kt`): solo dibuja. Cada campo llama a `viewModel.onNombreChange(...)`. El botón llama a `viewModel.onRegistrar()`. No tiene ningún `if` de validación.
2. **ViewModel** (`RegistroViewModel.kt`):
   - Guarda el estado en un `MutableStateFlow<RegistroUiState>` (lo escrito, los errores, `cargando`, `registroExitoso`).
   - `onRegistrar()` primero valida con `ValidadorUsuario`. Si hay errores, los pone en el estado y **no llama al servidor**.
   - Si todo está bien, usa `viewModelScope.launch` (corrutina) para llamar al repositorio sin congelar la pantalla.
   - Atrapa `CorreoEnUsoException` → error en el campo correo; cualquier otra excepción → "No se pudo conectar con el servidor".
3. **Validador** (`domain/validation/ValidadorUsuario.kt`): funciones puras que devuelven el mensaje de error o `null`. No usan Android, por eso se prueban fácil.
4. **Repositorio** (`data/repository/UsuarioRepositoryImpl.kt`): llama a Retrofit y traduce los códigos HTTP: 409 → `CorreoEnUsoException`.
5. **Retrofit** (`data/remote/UsuariosApiService.kt`): `@POST("api/usuarios/registro")`. Gson convierte el objeto a JSON.
6. **Microservicio** (`backend/ms-alertas`): `UsuarioController` recibe el JSON y valida con `@Valid` → `UsuarioService.registrar` revisa que el correo no exista y crea el usuario como OPERARIO → `UsuarioRepository` (JPA) lo guarda en H2.
7. Vuelve la respuesta, el ViewModel pone `registroExitoso = true`, la pantalla lo ve (porque observa el `StateFlow`), muestra el check animado y regresa al login.

**¿Por qué MVVM?** Separa responsabilidades: la pantalla dibuja, el ViewModel decide, el repositorio trae datos. Así se puede probar la lógica sin teléfono y cambiar la pantalla sin tocar las reglas.

**¿Qué es "gestión de estado desacoplada"?** El estado vive en el ViewModel (`StateFlow`), no en la pantalla. Si giras el teléfono la pantalla se recrea, pero el ViewModel y su estado siguen vivos.

---

## 4. POO: qué decir

**Herencia** (`Perfil.kt`):
```
Perfil (abstracta)
├── Operario
└── Supervisor            override puedeEditarUmbrales() = true
    └── Jefatura          override puedeVerResumen() = true
        └── Administrador override puedeAdministrarUsuarios() = true
```
- `Perfil` es `abstract`: no se puede crear un "Perfil" a secas.
- `open` permite heredar o sobrescribir; en Kotlin las clases son cerradas por defecto.
- `Jefatura` hereda de `Supervisor`, por eso también puede editar umbrales sin repetir código.
- `permisos()` usa `super.permisos() + "..."`: reutiliza la lista del padre y agrega lo suyo.

**Polimorfismo**: en `AppNavHost.kt` la variable es de tipo `Perfil` y se llama `perfil.puedeVerResumen()`. Kotlin ejecuta la versión de la clase real (Operario, Jefatura…). No hay `if (rol == JEFATURA)`.

**Interfaces**: `UsuarioRepository` es un contrato. La app usa `UsuarioRepositoryImpl` (Retrofit) y las pruebas usan `UsuarioRepositoryFalso` (lista en memoria). El ViewModel no sabe cuál recibe.

**Excepciones**:
- `CorreoEnUsoException` es una excepción propia (hereda de `Exception`).
- `try/catch` en ViewModels y repositorios.
- `CancellationException` se vuelve a lanzar porque es cómo Kotlin cancela corrutinas; no es un error.
- `intentar { }` (`domain/Intentar.kt`) devuelve `true` o `false` para que la app no se cierre si el servidor está apagado.

---

## 5. Recursos nativos

| Recurso | Cómo funciona |
|---|---|
| **Cámara** | En Mi perfil, "Tomar foto" → `rememberManejadorPermiso(CAMERA)` pide el permiso → si se concede, `TakePicturePreview` abre la cámara y devuelve un `Bitmap` → `FotoPerfil.guardar` lo guarda como JPG en `filesDir` → se muestra con `Crossfade`. |
| **Notificaciones** | `InicioViewModel` detecta un galpón que pasa a crítico → `NotificadorCritico` crea la notificación en el canal `alertas_criticas`. Permiso `POST_NOTIFICATIONS` en Android 13+. |
| **Vibración** | `Vibrador` vibra junto con la notificación. |

"Integración segura": se declara el permiso en el `AndroidManifest`, se pide en el momento de usarlo, se revisa si ya estaba concedido y se maneja el rechazo (mensaje o abrir ajustes).

---

## 6. Almacenamiento local vs externo

- **Externo (H2 en los microservicios)**: la verdad oficial. Todos los teléfonos ven lo mismo.
- **Local (Room)**: copia de galpones, mediciones, observaciones, alertas y acciones. La pantalla siempre lee de Room; el repositorio la actualiza desde el servidor. Sin internet se siguen viendo los últimos datos.
- **Local (archivo)**: la foto de perfil, porque es del teléfono.
- **Usuarios**: no se guardan en Room por seguridad (datos personales). Solo el usuario conectado queda en memoria (`SesionActual`).

---

## 7. Microservicios

Cada uno tiene la misma estructura:

| Capa | Qué hace | Ejemplo |
|---|---|---|
| `controller` | Expone los endpoints REST | `@PostMapping("/registro")` |
| `service` | Reglas de negocio | "toda cuenta nueva es OPERARIO", "correo repetido = 409" |
| `repository` | Acceso a la base de datos (JPA) | `findByCorreoIgnoreCase` |
| `model` | Tablas (`@Entity`) | `Usuario` |
| `dto` | Lo que entra y sale en JSON (`record`) | `RegistroRequest` con `@NotBlank`, `@Email` |
| `config` | Datos iniciales | `DatosIniciales` |

- **ms-galpones** (8081): galpones, mediciones y observaciones. Se levanta con `cd backend/ms-galpones && ./gradlew bootRun`.
- **ms-alertas** (8082): usuarios, alertas y acciones. Se levanta con `cd backend/ms-alertas && ./gradlew bootRun`.
- Cada microservicio es un proyecto Gradle independiente, con su propio `build.gradle.kts` y `gradlew`.
- La clave nunca se devuelve: el servicio responde con `UsuarioResponse`, que no la incluye.
- Consola de la base de datos: http://localhost:8082/h2-console (URL `jdbc:h2:file:./datos/alertas`, usuario `sa`).

---

## 8. Pruebas

- Ejecutar: `./gradlew testDebugUnitTest`, o en Android Studio clic derecho en la carpeta `test` → Run.
- Cobertura: clic derecho en `test` → *Run 'Tests' with Coverage*. Mirar los paquetes de ViewModel, `data.repository` y `domain`: dan 93 %.
- **Dobles de prueba** (`test/dobles`): repositorios y APIs falsos que guardan datos en listas. Con `sinServidor = true` simulan el servidor apagado.
- `ReglaCorrutinas` reemplaza el hilo principal de Android, que no existe en las pruebas.

Ejemplo para explicar (`UsuariosViewModelTest`):
```kotlin
@Test
fun `no puede eliminarse a si mismo`() {
    val vm = UsuariosViewModel(repositorio)   // Arrange: ViewModel con repositorio falso
    vm.eliminar(admin)                         // Act
    assertEquals("No puedes eliminar tu propia cuenta", vm.estado.value.mensaje) // Assert
}
```

---

## 9. APK firmado

1. La llave está en `firma/galpones-release.jks` y sus claves en `keystore.properties`.
2. `app/build.gradle.kts` lee ese archivo en `signingConfigs { create("release") {...} }` y lo usa en `buildTypes.release`.
3. `./gradlew assembleRelease` (o *Build → Generate Signed App Bundle / APK* en Android Studio).
4. `apksigner verify --print-certs apk/app-release.apk` muestra el certificado (CN=Monitoreo Galpones).

---

## 10. Guion de demostración (unos 10 minutos)

1. Mostrar los dos microservicios corriendo y abrir http://localhost:8082/api/usuarios en el navegador.
2. **Registro**: dejar campos vacíos → errores por campo. Escribir claves distintas → "Las claves no coinciden". Crear la cuenta.
3. **Recuperar clave** con ese correo → aparece la clave temporal → entrar con ella.
4. Mostrar que el **operario** no ve "Umbrales" ni "Administrar usuarios" en el menú.
5. **Mi perfil**: tomar foto (permiso de cámara), cambiar el nombre y guardar.
6. Cerrar sesión y entrar como **admin@galpones.cl / Admin1234** → Administrar usuarios → subir al usuario nuevo a Supervisor.
7. Entrar como ese usuario → ahora sí aparece "Umbrales".
8. **Tiempo real**: ejecutar el `curl` del README con temperatura 40 → a los 10 s el galpón se pone rojo, llega la notificación y vibra.
9. **Sin conexión**: activar modo avión → banner "Sin conexión" y los datos siguen visibles (Room).
10. Correr las pruebas y mostrar la cobertura.

---

## 11. Preguntas probables

**¿Por qué el rol no se elige en el login?**
Porque lo decide el servidor. Si el usuario pudiera elegirlo, cualquiera entraría como administrador.

**¿Por qué una cuenta nueva es Operario?**
Es el rol con menos permisos. Subir de rol es una decisión del administrador.

**¿Qué pasa si el servidor está apagado?**
Las lecturas muestran lo guardado en Room y un aviso. Login, registro y guardar muestran "No se pudo conectar con el servidor". La app no se cierra porque todas las llamadas están en `try/catch` o `intentar`.

**¿Dónde se valida, en la app o en el servidor?**
En los dos. La app valida para dar respuesta inmediata por campo (`domain/validation`). El servidor vuelve a validar con `@Valid`, `@NotBlank`, `@Email`, porque nunca hay que confiar solo en el cliente.

**¿Qué es un StateFlow?**
Un valor observable. El ViewModel lo cambia y la pantalla, que lo observa con `collectAsState()`, se redibuja sola.

**¿Para qué sirve el `Factory` de cada ViewModel?**
Android crea los ViewModels y no sabe pasarles parámetros. La fábrica le entrega el repositorio.

**¿Qué es `AppContainer`?**
Inyección de dependencias manual: crea una vez los repositorios, Retrofit y Room, y los entrega a quien los pida. Se eligió en vez de Hilt para tener menos código que explicar.

**¿Por qué `10.0.2.2`?**
Es la IP con la que el emulador llega al `localhost` del computador.

**¿Cómo evitas que un operario entre a Umbrales?**
`AppNavHost` pregunta `perfil.puedeEditarUmbrales()`. Si es `false`, pasa `null` y la pantalla no muestra la opción ni el botón.

**¿Qué limitaciones tiene?**
Las claves se guardan en texto plano y los endpoints no tienen token. En producción se usaría BCrypt y JWT. Recuperar clave es una simulación de un correo.

---

## 12. Cambios en vivo que te pueden pedir

**"Exige que el nombre tenga al menos 5 letras."**
`domain/validation/ValidadorUsuario.kt` → `validarNombre` → cambiar `< 3` por `< 5` y el mensaje. Actualizar el número en `ValidadorUsuarioTest` y correr las pruebas.

**"Haz que el Supervisor también vea el resumen."**
`domain/model/Perfil.kt` → en `Supervisor` agregar `override fun puedeVerResumen() = true`. Como Jefatura hereda de Supervisor, no hay que tocar nada más. Ajustar `PerfilTest`.

**"Agrega un quinto rol, por ejemplo Veterinario."**
1. Backend: agregar `VETERINARIO` en `model/Rol.java`.
2. App: agregar `VETERINARIO` en `domain/model/Rol.kt`.
3. Crear `class Veterinario : Perfil()` en `Perfil.kt` con sus `override`.
4. Agregar `Rol.VETERINARIO -> Veterinario()` en `desdeRol` (Kotlin obliga, porque el `when` debe cubrir todos los casos).

**"Cambia el color principal."**
`ui/theme/Color.kt` → `VerdePrimario`.

**"Agrega un campo teléfono al registro."**
1. `RegistroUiState`: `telefono` y `errorTelefono`.
2. `RegistroViewModel`: `onTelefonoChange` y validarlo en `onRegistrar`.
3. `RegistroScreen`: otro `CampoFormulario` con `KeyboardType.Phone`.
4. (Si se debe guardar) agregarlo en `RegistroRequest` de la app y del backend, y en `Usuario.java`.

**"Cambia cada cuánto se actualiza Inicio."**
`ui/galpones/inicio/InicioScreen.kt` → `delay(10_000)`.

---

## 13. Revisar antes de la defensa

- [ ] Borrar `backend/ms-alertas/datos` si tenías datos de la versión anterior.
- [ ] Los dos microservicios arrancan (`./gradlew bootRun` dentro de `backend/ms-galpones` y de `backend/ms-alertas`).
- [ ] La app corre en el emulador y puede entrar con los 4 usuarios.
- [ ] El emulador tiene cámara configurada (AVD → Advanced settings → Camera).
- [ ] `./gradlew testDebugUnitTest` pasa.
- [ ] El README tiene los nombres de ambos integrantes.
- [ ] Trello con las tareas de esta entrega movidas a "Hecho".
- [ ] Todo subido a GitHub **antes de la fecha límite** (cambios después = nota 1.0).
