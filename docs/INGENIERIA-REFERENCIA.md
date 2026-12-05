# Ingeniería de referencia — 5 diciembre 2026

Inspección no ejecutable de los ocho APK: ZIP, manifiesto AXML, recursos, archivos nativos, tipos DEX. Inventario reproducible en APK-AUDIT.json y apk_audit.py (sin extracción de credenciales o direcciones privadas). No se inspeccionaron flujos de red ni se descompiló la lógica propietaria. Los conteos de referencias son indicios, no una comprobación funcional. Dos pares son idénticos por SHA-256; una copia 4.99.20 no tiene ZIP legible. 5.2.0 declara LEANBACK_LAUNCHER, 28 actividades; 6.5.7 no declara LEANBACK_LAUNCHER, 60 actividades y referencias Cast. Ambas contienen IJK/FFmpeg y AndroidX/Room. No se identificó DataStore por sus nombres de tipos. No se puede inferir la arquitectura exacta del backend.

## Traslado a código propio
- Media3, sin bibliotecas de las APK de referencia. Preferencias de pistas y calidad, posición VOD persistida, controles de mando sujetos a prueba.
- Interfaz TV con barra vertical, dos columnas y controles grandes; interfaz móvil con barra horizontal y listas. Comparten ProviderEngine y Catalog.
- XMLTV local asociado a tvg-id, fechas explícitas con zona, sin DTD/entidades, límite 4 MiB. XMLTV con DOCTYPE debe eliminarlo antes de importar. No se deducen finales ausentes.
- Archivos M3U locales: HTTPS y URLs absolutas; importación por selector del sistema.
- TVmaze (hasta 500 episodios) y Jikan (primera página) con identificadores enlazables a catálogos autorizados; no suministran vídeos.
- Radio Browser: directorio con página de la emisora; no se incorporan indiscriminadamente los streams comunitarios. Se conservan fuentes directas anteriores.
- Spring y Tears of Steel: archivos identificados en Commons, licencia CC BY y atribución incluida. Prueba real de reproducción pendiente. No se extraen streams de Gnula, Cuevana, Fútbol Libre, AnimeFLV o JKAnime sin autorización demostrada.

## Documentación técnica externa
- https://developer.android.com/training/tv/get-started/navigation
- https://developer.android.com/media/media3/exoplayer/track-selection
- https://github.com/xmltv/xmltv/blob/master/xmltv.dtd
- https://www.tvmaze.com/api (CC BY-SA, atribución)
- https://docs.api.jikan.moe/ (metadatos)
- https://docs.radio-browser.info/ (directorio)
- https://stremio.github.io/stremio-addon-sdk/ (manifiestos y recursos; no se integra todavía el protocolo nativo)
- https://docs.joinpeertube.org/api-rest-reference/api/video.html (candidato para proveedores con licencia explícita; pendiente)
- https://commons.wikimedia.org/wiki/File:Spring_-_Blender_Open_Movie.webm
- https://commons.wikimedia.org/wiki/File:Tears_of_Steel_1080p.webm

## Compilación
La ejecución 47490054830 de 0.2.0 falló en setup-android@v3 al buscar `tools`; no alcanzó Gradle. Se reemplazó ese paso por sdkmanager del runner preinstalado. No se certifica compilación de 0.3.0 hasta comprobar Actions. No hay SDK Android local.
