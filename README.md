# BEST RECORDS — Android starter

Primera base de la aplicación musical para Android.

## Qué incluye esta versión

- Aplicación Android nativa con Kotlin y Jetpack Compose.
- Solicitud de permiso para leer archivos de audio.
- Escaneo de la biblioteca mediante Android MediaStore.
- Listado de título, artista, álbum y duración.
- Búsqueda local.
- Pantallas iniciales para AI DJ y Playlists.
- Workflow de GitHub Actions para compilar un APK debug.

## Qué todavía no está conectado

- OpenAI API: requiere un backend seguro. **No pegues una API key dentro del APK ni en el repositorio.**
- Exportación M3U portable compatible con Lark Player: todavía no está implementada. El botón actual comparte una lista de prueba; la exportación real se añadirá con Storage Access Framework.
- Reproducción/control directo de Lark Player.

## Compilar desde GitHub usando el teléfono

1. Crea un repositorio nuevo en GitHub llamado `best-records`.
2. Descarga este ZIP y extrae su contenido.
3. Sube todos los archivos y carpetas a la raíz del repositorio (incluida `.github`).
4. Abre la pestaña **Actions** del repositorio.
5. Selecciona **Build BEST RECORDS APK** y toca **Run workflow** si no comenzó automáticamente.
6. Cuando termine, abre la ejecución y descarga el artefacto `best-records-debug-apk`.
7. Extrae el APK del ZIP descargado e instálalo en tu Android.

## Requisitos

- Android 8.0 o superior (minSdk 26).
- Para Android 13 o superior se solicita `READ_MEDIA_AUDIO`.
- En Android 12 o anterior se solicita `READ_EXTERNAL_STORAGE`.

## Siguientes hitos

1. Persistir biblioteca escaneada con Room.
2. Implementar exportación mediante Storage Access Framework y probar con Lark Player.
3. Crear backend privado para OpenAI Responses API.
4. Añadir preferencias, historial de recomendaciones y generador de playlists.

## Privacidad

La primera versión escanea metadatos localmente. No envía canciones ni metadatos a ningún servidor.
