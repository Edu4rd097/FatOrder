# Scorpion Combat — App Android (esqueleto)

Proyecto Android nativo (Kotlin, sin librerías externas) que consume:

- `POST /accounts/login/` — Login
- `POST /accounts/register/` — Registro (⚠️ path supuesto, verifícalo en `/api/docs/`)
- `GET /accounts/me/` — Perfil (autenticado, con Bearer token)
- `GET /gyms/` — Catálogo de gyms (autenticado)
- `GET /notifications/` — Notificaciones (autenticado)

No incluye compilación previa: es **código fuente**, no un `.apk` ya compilado.
Necesitas Android Studio para generar el APK (yo no tengo acceso a internet
ni al SDK de Android en este entorno para compilarlo por ti).

## Cómo generar el APK

1. Abre **Android Studio** → `Open` → selecciona esta carpeta
   (`ScorpionCombatApp`).
2. Deja que Android Studio sincronice Gradle (te pedirá crear el
   `gradle wrapper`, acepta / usa el que trae Android Studio).
3. Con el backend Django corriendo (`python manage.py runserver 0.0.0.0:8000`):
   - Si usas el **emulador** de Android Studio: no cambies nada,
     `ApiConfig.kt` ya apunta a `http://10.0.2.2:8000/api`
     (así ve el emulador el `localhost` de tu PC).
   - Si usas un **celular físico** en la misma WiFi: edita
     `app/src/main/java/com/scorpioncombat/app/ApiConfig.kt` y pon la IP
     de tu PC, ej. `http://192.168.1.50:8000/api`, y agrega esa IP en
     `app/src/main/res/xml/network_security_config.xml`.
4. `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`.
5. El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.
6. Instálalo en el emulador/celular y prueba con los usuarios de
   `seed_demo` (`alumno1` / `alumno1234`, etc.).

## Qué revisar antes de usarlo en serio

- **Nombres de campos reales**: en `LoginActivity.kt` se asume que la
  respuesta trae `access` / `refresh`. En `RegisterActivity.kt` se asume el
  path `/accounts/register/` y los campos `username`/`email`/`password`.
  Revisa Swagger (`http://localhost:8000/api/docs/`) y ajusta si tu backend
  usa otros nombres.
- **Gyms / Notificaciones**: como en el frontend Angular, aquí no se asume
  el esquema — simplemente se muestra el JSON crudo formateado (equivalente
  simple a tu `DataTableComponent`). Cambia los paths en `MainActivity.kt`
  si en tu backend son distintos (ej. `/catalog/gyms/`).
- Este esqueleto **no** implementa refresh automático de token en 401 (a
  diferencia del interceptor Angular) — al expirar el token, hay que volver
  a iniciar sesión. Es fácil de añadir después en `ApiClient.kt`.

## Estructura

```
app/src/main/java/com/scorpioncombat/app/
├── ApiConfig.kt        URL base de la API
├── ApiClient.kt         GET/POST genérico con HttpURLConnection
├── Session.kt            Guarda el access token en SharedPreferences
├── LoginActivity.kt        POST /accounts/login/
├── RegisterActivity.kt      POST /accounts/register/
└── MainActivity.kt           GET /accounts/me/, /gyms/, /notifications/
```
