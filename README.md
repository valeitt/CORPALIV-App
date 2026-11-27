# CORPALIV App

Aplicación móvil de CORPALIV desarrollada en **Kotlin + Jetpack Compose**. Difunde los programas de la organización, permite enviar mensajes y solicitudes de colaboración, consulta datos protegidos con JWT e integra una API externa chilena.

Repositorio: <https://github.com/valeitt/CORPALIV-App>

---

## Integrantes

- Diego Berríos
- Valentina Osses

## Descripción

CORPALIV es una aplicación móvil desarrollada como parte de la asignatura **Desarrollo de Aplicaciones Móviles**. Su objetivo es dar a conocer la labor de CORPALIV, promover la inclusión de personas con discapacidad múltiple y acercar a la comunidad a sus programas y oportunidades de colaboración.

La interfaz es intuitiva, accesible y coherente con la identidad visual de la organización.

---

## Funcionalidades principales

- **Inicio:** presentación de CORPALIV y accesos a las secciones principales.
- **Programas:** lista cargada desde `GET /api/programas` con búsqueda en el servidor (`?q=`).
- **Impacto social:** historias y productos obtenidos desde `GET /api/historias` y `GET /api/productos`.
- **Colaborar:** formulario de aporte enviado a `POST /api/solicitudes`, con Room como respaldo offline.
- **Contacto:** formulario enviado a `POST /api/contacto`, con Room como respaldo offline.
- **Accesibilidad:** ajustes de tamaño de texto y contraste.
- **Login ADMIN:** autenticación contra `POST /auth/login`, guardado de token/rol con `SharedPreferences`.
- **Panel administrativo:** listado protegido de contactos y solicitudes, con cambio de estado vía `PATCH`.
- **API externa:** dólar observado desde <https://mindicador.cl/api/dolar> en la pantalla Colaborar.
- **Notificaciones locales** y **animaciones**.

---

## Tecnologías utilizadas

- Kotlin
- Android Studio
- Jetpack Compose + Material Design 3
- Arquitectura MVVM
- Retrofit 2.11 + Gson + OkHttp Interceptor
- Kotlin Coroutines
- Room para persistencia local
- SharedPreferences para la sesión
- mindicador.cl como API externa
- Git y GitHub

---

## Arquitectura del proyecto

Paquetes principales:

```text
app/src/main/java/com/example/corpaliv/
├── App.kt                     Navegación y menú lateral
├── MainActivity.kt
├── data/
│   ├── local/                 Room y SessionManager
│   └── remote/                Retrofit, DTOs, repositorios e interceptor JWT
├── ui/
│   ├── components/            AppTopBar y AppDrawer
│   ├── screens/               Pantallas Compose
│   └── viewmodel/             Programas, Catálogo, Contacto, Colaborar, Auth, Admin e Indicador
└── theme/
```

---

## Requisitos

- Android Studio con Android SDK instalado
- `compileSdk = 37`, `minSdk = 24`
- JDK compatible (se usó el JBR de Android Studio)
- Backend CORPALIV corriendo en Docker

> La app usa `http://localhost:8080/`. `INICIAR.bat` ejecuta `adb reverse tcp:8080 tcp:8080` para que el `localhost` del emulador apunte al `localhost` de la máquina. El Manifest habilita `android:usesCleartextTraffic="true"` para permitir HTTP.

---

## Ejecutar

### Forma fácil: `INICIAR.bat`

Desde la raíz de `CORPALIV-App`, haz doble clic en `INICIAR.bat`. El script:

- Detecta automáticamente el JBR de Android Studio y el SDK de Android.
- Configura `adb reverse tcp:8080 tcp:8080` para que la app alcance el backend.
- Clona `CORPALIV-Backend` si no está al lado de esta carpeta.
- Crea `corpaliv-mysql` y las tres bases de datos si no existen.
- Levanta los 4 servicios con `docker compose up -d --build`.
- Carga el usuario administrador y los datos de prueba con `semilla.sql` si aún no existen.
- Compila e instala el APK en el emulador.

Necesitas **Docker Desktop abierto** y un **emulador encendido**. Funciona igual en esta PC que en otra.

### 1. Levantar el backend manualmente

En el repositorio `CORPALIV-Backend`:

```powershell
docker compose up --build
```

Verificar:

```powershell
curl http://localhost:8080/api/programas
```

### 2. Compilar la app

Desde la raíz de `CORPALIV-App`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = 'C:\Users\walit\AppData\Local\Android\Sdk'

.\gradlew.bat compileDebugKotlin
.\gradlew.bat assembleDebug
```

El APK debug queda en:

```text
app\build\outputs\apk\debug\app-debug.apk
```

Para instalarlo en un emulador conectado:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

---

## Login y consumo protegido

Usuario de prueba:

```text
admin@corpaliv.cl / Admin123!
```

Después de iniciar sesión:

- Se guardan `token`, `rol` y `email` en `SharedPreferences`.
- El interceptor de OkHttp agrega automáticamente:

```http
Authorization: Bearer <token>
```

- El menú muestra **Administración** solo si el rol es `ADMIN`.
- El botón **Validar token contra el servidor** consulta `GET /api/contacto`.
- El panel permite cambiar estados:

```text
RECIBIDA → EN_REVISION → ACEPTADA
RECIBIDA → DESCARTADO
EN_REVISION → DESCARTADO
```

Si el backend no está disponible, los formularios siguen guardando en Room y muestran un mensaje de sin conexión.

---

## API externa integrada

`ColaborarScreen` consulta:

```text
GET https://mindicador.cl/api/dolar
```

Muestra:

- Nombre del indicador.
- Valor en CLP con formato chileno.
- Fecha del dato.
- Conversión aproximada del monto de donación a USD.

No depende de Docker; requiere conexión a internet del emulador/dispositivo.

---

## Pruebas

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat testDebugUnitTest
```

La prueba `AdminViewModelTest` verifica las transiciones permitidas de estados de solicitud.

---

## Permisos

El Manifest declara:

- `android.permission.INTERNET`
- `android.permission.POST_NOTIFICATIONS`

Las funciones que requieren permisos se solicitan en tiempo de ejecución cuando corresponde.

---

## Repositorio

Backend: <https://github.com/valeitt/CORPALIV-Backend>  
App: <https://github.com/valeitt/CORPALIV-App>

## Contexto académico

Proyecto desarrollado para la asignatura **Desarrollo de Aplicaciones Móviles**, como propuesta tecnológica orientada a la difusión de los programas de CORPALIV y la promoción de la inclusión social.
