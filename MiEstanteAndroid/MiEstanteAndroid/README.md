# Mi Estante — App Android de Seguimiento de Lectura

Aplicación nativa en **Kotlin + Jetpack Compose** con almacenamiento **100 % local (Room + DataStore)**, modo oscuro permanente y acentos naranja.

## Cómo generar tu archivo `.apk`

### Opción 1: Con Android Studio (Recomendada)
1. Descomprime este proyecto y ábrelo en **Android Studio** (*File > Open*).
2. Espera a que Gradle sincronice las dependencias.
3. Conecta tu teléfono Android por USB (con *Depuración USB* activada) y pulsa **Run**, o ve a **Build > Build Bundle(s) / APK(s) > Build APK(s)** para obtener el archivo `app-debug.apk`.

### Opción 2: Sin instalar nada (GitHub Actions)
1. Sube esta carpeta a un repositorio privado o público en GitHub.
2. Ve a la pestaña **Actions** en GitHub y ejecuta el flujo **Compilar APK Debug**.
3. Al finalizar, descarga el artefacto `MiEstante-debug-apk` que contiene tu `app-debug.apk` listo para instalar en Android.
