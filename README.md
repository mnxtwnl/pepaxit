# PEPA XIT 2.0 — Proyecto Android Java

Proyecto Android completo de ejemplo, preparado para Android 10+ y compilación con GitHub Actions.

## Funciones incluidas
- Interfaz Android nativa de pantalla completa con tema negro, verde neón y rosa.
- Icono vectorial original de mascota porcina estilizada (no incluye archivos oficiales de Peppa Pig).
- Acceso para abrir Free Fire y Free Fire MAX si están instalados.
- Botón flotante movible que abre un pequeño panel rápido.
- Activación y detención del panel desde la aplicación.
- Preferencia de modo streamer guardada localmente.
- Modo streamer detiene el panel flotante y aplica FLAG_SECURE a la ventana de PEPA XIT.
- Información de Android, fabricante, modelo y frecuencia de refresco reportada.
- Lectura de temperatura de batería si el sistema la proporciona.
- Flujo GitHub Actions para compilar un APK de depuración.

## Estructura
- `app/src/main/java/com/pepaxit/app/` — código Java.
- `app/src/main/res/drawable/ic_pepa.xml` — icono vectorial.
- `app/src/main/AndroidManifest.xml` — permisos y actividades.
- `.github/workflows/build-apk.yml` — compilación automática.

## Crear el APK desde Android con GitHub
1. Descarga y descomprime el ZIP.
2. Crea un repositorio vacío llamado `PEPA-XIT`.
3. En el repositorio elige **Add file → Upload files**.
4. Sube TODO el contenido descomprimido a la raíz, incluida la carpeta oculta `.github`.
5. Confirma los cambios en la rama `main`.
6. Abre **Actions → Compilar APK PEPA XIT**.
7. Si no empezó automáticamente, pulsa **Run workflow**.
8. Cuando finalice correctamente, abre la ejecución y descarga el artefacto `PEPA-XIT-APK`.
9. Descomprime el artefacto y encontrarás `app-debug.apk`.

## Permisos
El botón flotante requiere permiso explícito de Android para mostrar sobre otras aplicaciones. La aplicación te lleva a la pantalla de ajustes correspondiente.

## Limitaciones importantes
- No incluye ESP, aimbot, manipulación del cliente, bypass, evasión de anticheat ni funciones para obtener ventaja injusta.
- El modo streamer aplica `FLAG_SECURE` a las ventanas de PEPA XIT y detiene el botón flotante. No controla las capturas de Discord ni puede ocultar elementos de otras aplicaciones.
- Android no expone de forma general los FPS reales de Free Fire a una aplicación externa. La frecuencia de refresco de la pantalla no equivale a los FPS del juego.
- La temperatura mostrada es la de batería reportada por Android, no necesariamente la temperatura del procesador.
- El APK generado por este flujo es una compilación debug, no una versión firmada para distribución en Play Store.
