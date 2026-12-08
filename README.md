# Rivalia para Android

App nativa en Kotlin y Jetpack Compose con el diseño del frontend de Tennis Duels. Incluye acceso, registro, alta de jugador, Inicio, Ranking, ficha de rival y consulta de retos. La API comparte el perfil, ranking y actividad. El token se mantiene en memoria.

## Ejecutar

1. Abre este directorio en Android Studio con el SDK 35 y JDK 17.
2. En `~/.gradle/gradle.properties` agrega `TENNIS_DUELS_API_URL=https://tu-api.example/api` con la URL HTTPS del entorno de pruebas.
3. Sincroniza Gradle y ejecuta `app` en un dispositivo o emulador con Android 8.0 o posterior.

La app usa los endpoints de acceso, jugadores, ranking y consulta de retos de la API de Tennis Duels. Al ingresar envía `device_name`. Las rutas privadas usan un token Sanctum como Bearer.

## Energía y actualizaciones de retos

La app usa la energía del servidor y consulta la fecha del encuentro en la zona horaria del catálogo. La actualización en primer plano funciona por consulta periódica. Para activar también los eventos de Reverb, configura `TENNIS_DUELS_REVERB_URL` con el WebSocket seguro del entorno y la clave pública de la aplicación. Define la propiedad de Gradle con un valor como `wss://host/app/clave-publica?protocol=7`.
