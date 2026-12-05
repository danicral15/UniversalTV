# Universal TV 0.4.0 — laboratorio multimedia
Base: commit 78b4efef642c2e1457267c3e276c0c9132e54174 (0.3.0; build #2 exitoso).
## Uso
En Servidores: Laboratorio, Diagnóstico de una URL multimedia, reproductor HTML5 autorizado, importación de fuentes JSON/M3U/manifiestos. El motor Media3 conserva el cambio de fuente y el historial. Las listas se pueden actualizar manualmente y mantienen el último catálogo válido si falla la actualización. No hay límite fijo de 20 proveedores ni de 8 alternativas; el tamaño de cada respuesta y los elementos por lista siguen acotados por seguridad y memoria. Los resultados de metadatos no certifican derechos ni reproducción.
## Fuentes de desarrollo
- Apple: https://developer.apple.com/streaming/examples/ (HLS de desarrollo, fMP4 y TS).
- Google ExoPlayer: https://github.com/google/ExoPlayer/blob/release-v2/demos/main/src/main/assets/media.exolist.json (MP4 de prueba).
- DASH-IF: https://dashif.org/tools/testassets/ (DASH).
- https://developer.android.com/media/media3/exoplayer/supported-formats
## Niveles de prueba
1. GET parcial de hasta 16 KiB: HTTP, MIME, formato, latencia; no prueba reproducción. El diagnóstico no sigue redirecciones. HTTP 401/403/451/429 se separan de DNS/TLS/timeout y de HTML devuelto en vez de vídeo.
2. FFmpeg: tools/media_lab.py intenta decodificar cuatro fuentes externas; artefacto Media-diagnostics. No certifica Media3. No se eluden DRM o controles de acceso.
3. Android: ExternalPlaybackTest verifica un fotograma renderizado y avance >=500 ms para tres muestras en emulador. Artefacto Android-playback-results. No certifica todos los dispositivos, navegación por mando ni compatibilidad con códecs del televisor.
## Pruebas locales 5 diciembre 2026
- Se generó un vídeo sintético de 5 s 320x180 25fps (H.264), empaquetado MP4, HLS TS y DASH con SegmentList. FFmpeg decodificó 50 fotogramas en cada uno (2 s), leyendo archivos locales; no APK. DASH inicialmente falló al usar ruta relativa, pasó con ruta absoluta.
- Apple HLS, Google MP4, DASH-IF: curl local código 6 (DNS), HTTP 000; no se obtuvo respuesta ni se comprobó reproducción externa. El intento de servidor loopback fue rechazado (conexión rehusada). No atribuir los fallos a los proveedores.
- APK 0.4.0: CI debe confirmar resultados. Pruebas unitarias nuevas de MediaProbe y pruebas instrumentadas incluidas; no afirmar éxito antes de recibir logs.
## Seguridad y limitaciones
HTTPS; manifestos declarativos, sin ejecución de código remoto; HTML5 opcional en actividad no exportada con proceso separado, JS y acceso local deshabilitados, navegación y solicitudes a otros orígenes restringidas en WebView. No es un aislamiento de seguridad absoluto: no se afirma que WebView permita todos los embeds, ni controla cada redirección de subrecursos. Solo usar páginas de confianza con autorización explícita; no se integran extractores propietarios. No se incorporan claves, credenciales, servidores privados o código de Hydra. Inspección repetida de APK 5.2.0 y 6.5.7: bibliotecas IJK/FFmpeg y SDL para ARM 32/64 detectadas; no se infiere el backend exacto.
## Compilar
JDK 17, SDK 35 y Gradle 8.9. Actions -> Compilar Universal TV. APK debug: UniversalTV-APK. Firma de depuración efímera; puede requerirse desinstalar una versión anterior (perder datos locales) si no coincide la firma. Mantener una clave propia para releases.
