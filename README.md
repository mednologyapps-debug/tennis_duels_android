# Tennis Duels para Android

Primer flujo nativo en Kotlin y Jetpack Compose. Inicia sesión con una cuenta existente, consulta su perfil y cierra sesión. El token se mantiene en memoria durante esta primera etapa.

## Ejecutar

1. Abre este directorio en Android Studio con el SDK 35 y JDK 17.
2. En `~/.gradle/gradle.properties` agrega `TENNIS_DUELS_API_URL=https://tu-api.example/api` con la URL HTTPS del entorno de pruebas.
3. Sincroniza Gradle y ejecuta `app` en un dispositivo o emulador con Android 8.0 o posterior.

El backend debe exponer `POST /api/login`, `GET /api/profile` y `POST /api/logout`. Se usa `device_name` al ingresar y un token Sanctum como Bearer para perfil y cierre de sesión.
