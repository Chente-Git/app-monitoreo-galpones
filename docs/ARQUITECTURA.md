# Arquitectura

## Visión general

```
Pantalla (Compose) → ViewModel → Repositorio ─┬→ Retrofit → Microservicio → H2
        ↑                                     └→ Room
        └──────────── Flow (estado) ──────────────┘
```

## Cómo viaja un dato

**Leer:** el repositorio descarga del servidor (`sincronizar`) y reemplaza la tabla de Room. La pantalla observa Room con `Flow`, así que se redibuja sola.

**Escribir:** el repositorio envía el cambio al servidor y, solo si responde bien, actualiza Room. Si falla, el ViewModel muestra un mensaje y nada cambia.

**Sin servidor:** se muestran los datos guardados y un aviso. No se puede iniciar sesión ni guardar cambios.

**Tiempo real:** Inicio vuelve a pedir datos cada 10 segundos mientras está visible.

**Usuarios:** no pasan por Room. El login, registro, perfil y administración van directo al servidor; el usuario conectado queda en memoria en `SesionActual`.

## Capas de la app

| Paquete | Responsabilidad |
|---|---|
| `domain` | Modelos, roles (`Perfil`), interfaces, validadores, excepciones y cálculo del semáforo |
| `data` | Retrofit, Room y repositorios |
| `platform` | Cámara (`FotoPerfil`), notificaciones y vibración (detrás de las interfaces `Notificador` y `Vibracion`) |
| `di` | `AppContainer` crea y entrega las dependencias |
| `ui` | Pantallas y ViewModels |

## Microservicios

Cada uno tiene `controller` (endpoints), `service` (reglas), `repository` (JPA), `model` (tablas), `dto` (datos de entrada y salida) y `config` (datos iniciales).

## Regla del semáforo (CalculadorEstado)

- Dentro del rango y lejos de los bordes: **Normal**.
- Dentro del rango, en el 10% más cercano a un extremo: **Advertencia**.
- Fuera del rango: **Crítico**.
- El estado del galpón es el peor entre temperatura y humedad.

## Roles (herencia y polimorfismo)

```
Perfil (abstracta)
├── Operario
└── Supervisor            + editar umbrales
    └── Jefatura          + ver resumen
        └── Administrador + administrar usuarios
```

`SesionActual.perfil` crea el objeto que corresponde al rol del usuario. `AppNavHost` le pregunta los permisos y, si no tiene uno, pasa `null` a la pantalla y la opción no aparece.

## Recursos nativos

- `CAMERA`: se pide al tocar "Tomar foto" en Mi perfil. La foto se guarda en la memoria interna.
- `POST_NOTIFICATIONS` (Android 13+): se pide una vez por sesión.
- `VIBRATE`: acompaña a la notificación crítica.
- `ACCESS_NETWORK_STATE`: `MonitorRed` muestra el aviso "sin conexión".

## Decisiones y limitaciones

- **Contenedor manual** en vez de Hilt: menos código que explicar.
- **H2 en archivo**: no hay que instalar un motor de base de datos.
- **HTTP sin cifrar** (`usesCleartextTraffic`): solo porque los microservicios corren en local.
- **Claves en texto plano** en `ms-alertas`: en producción deben guardarse con hash.
- **Sin autenticación en los endpoints**: el login solo identifica al usuario dentro de la app; los permisos por rol se aplican en la app.
- **Recuperar clave simulada**: el servidor devuelve la clave temporal en vez de enviarla por correo.
- **Sesión en memoria**: al cerrar la app hay que volver a entrar.
