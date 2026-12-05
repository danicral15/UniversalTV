# Universal TV 0.4.0 — proyecto experimental
Aplicación Android / Android TV en español, con interfaz oscura. Java 17 y AndroidX Media3. Android 7.0 (API 24) o superior como objetivo mínimo; la compatibilidad efectiva depende del hardware, firmware, códecs y conectividad. No requiere cuenta propia ni servidor central.

## Obtener el APK desde GitHub (sin Android Studio)
1. Descomprime este ZIP. Crea un repositorio privado en GitHub (puede ser gratuito).
2. Sube el contenido completo de la carpeta UniversalTV a la raíz del repositorio, incluida la carpeta oculta `.github/workflows`. Si usas Git en un equipo: `git init -b main`, `git add .`, `git commit -m "Universal TV 0.4.0"`, `git remote add origin URL_DE_TU_REPOSITORIO`, `git push -u origin main`.
3. En GitHub abre Actions → Compilar Universal TV → Run workflow (o espera el resultado del push). Si Actions está desactivado, habilítalo.
4. Si el trabajo termina correctamente, abre la ejecución y descarga el artefacto UniversalTV-APK; descomprime ese archivo para obtener UniversalTV-0.4.0-debug.apk.
5. En Android instala el APK y concede permiso de instalar aplicaciones desconocidas solo a la aplicación que lo abre. En Android TV puedes copiarlo a una memoria USB o transferirlo por tu método habitual. Si el televisor no utiliza Android, no funcionará.

El APK de depuración está firmado con una clave de pruebas. Para conservar actualizaciones instalables en sucesivas compilaciones, genera y conserva una clave de firma propia antes de distribuir versiones; las claves de depuración generadas en distintos runners pueden variar.

## Compilación local
Instala JDK 17, Android SDK plataforma 35 y Gradle 8.9. Abre la carpeta del proyecto en Android Studio o ejecuta `gradle :app:testDebugUnitTest :app:assembleDebug`. El resultado se genera en `app/build/outputs/apk/debug/app-debug.apk`. No se incluye Gradle Wrapper binario; el flujo de GitHub configura Gradle automáticamente.

## Funcionalidad
- Secciones TV, Deportes, Películas, Series, Anime, Radio y Servidores; búsqueda y favoritos locales.
- Reproducción directa MP4, HLS, DASH y audio compatible mediante Media3; alternancia de URLs en caso de error o espera de conexión de 25 segundos. No se elude DRM ni restricciones regionales.
- Importa URL HTTPS directa, listas M3U remotas y catálogos JSON. Actualización manual de listas guardadas, sin recompilar. El refresco de esta versión agrega/actualiza entradas, no retira entradas antiguas eliminadas del servidor; se pueden borrar todas las importadas.
- Secciones TV/deportes/series/anime incluyen enlaces a portales oficiales que se abren en el navegador o aplicación asociada; no prometen reproducción integrada ni acceso gratuito a todo. Las películas abiertas y radio se ofrecen como muestras directas.
- Diseño con controles enfocables para mando, banner de Android TV y soporte táctil. No se ha probado en un dispositivo físico.
- No incluye scraping de sitios, catálogo premium sin autorización, anuncios propios, calendario deportivo, EPG, historial, login, descarga de videos ni actualizaciones en segundo plano. Sin credenciales ni datos de los servidores de multas.

## Fuentes y permisos
Utiliza únicamente fuentes para las que tengas autorización. Los portales oficiales pueden pedir cuenta, suscripción o limitar regiones. No se garantiza que los enlaces externos permanezcan activos. Muestras: Blender Foundation (Big Buck Bunny y Sintel), https://studio.blender.org/films/ ; archivos MP4 de demostración alojados en el bucket público de Google; radio https://somafm.com/live/directstreamlinks.html y https://somafm.com/groovesalad/directstreamlinks.html ; portales https://rtvcplay.co/ , https://www.rtve.es/play/teledeporte/ y https://www.crunchyroll.com/es/ .

## Formato JSON de un servidor
La URL HTTPS debe devolver un arreglo JSON como `catalog-example.json`. Categorías: tv, sports, movies, series, anime, radio. Tipo media para enlace directo y web para portal. Cada elemento acepta hasta ocho URLs. Se admiten listas M3U normales, no encabezados personalizados, credenciales, PLS ni listas DRM. No se siguen redirecciones al importar listas: usa la URL HTTPS final. No publiques tokens privados en el catálogo.

## Estado de validación
Proyecto fuente y configuración CI creados; no compilados ni ejecutados en el entorno de entrega por ausencia de Android SDK/Gradle y acceso de red a sus repositorios. Las pruebas unitarias se ejecutan al compilar en GitHub. Se requiere probar instalación, control remoto, reproducción y cambio de fuentes en hardware real.

## Ampliación 0.2.0
Se conserva la app y el identificador de paquete de 0.4.0. Nuevo `ProviderEngine` con consulta paralela, caché temporal, fichas de series y anime, películas TMDB (clave opcional), agenda de fútbol TheSportsDB (clave opcional), manifiestos JSON e importación de listas con snapshots reemplazables. En Servidores puedes activar/desactivar los adaptadores y administrar las suscripciones; Configuración permite introducir claves de API propias. No es necesario servidor. Las fichas sin vídeo se distinguen de las fuentes directas. Los resultados externos son metadatos, no películas disponibles. No se han validado derechos de fuentes que el usuario añada; importa exclusivamente fuentes autorizadas.

Consulte `docs/PROVEEDORES.md` y `docs/PRUEBAS.md`. Compilación: `gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug` (JDK 17, SDK 35, Gradle 8.9), o GitHub Actions. APK debug para pruebas, no lanzamiento firmado de producción. Los catálogos se actualizan al entrar y cada 30 minutos mientras la actividad permanece abierta. Los manifiestos son propios (no son todavía addons Stremio). No se ha verificado la compilación ni la reproducción en este entorno.

Nuevo adaptador Wikimedia Commons: archivos de vídeo abiertos filtrados por licencia declarada, con créditos; no es un catálogo exclusivo de largometrajes. Android mínimo 7.0 (API 24). El motor de clasificación actual utiliza fallos observados durante la sesión; no evalúa aún bitrate, idioma o estabilidad histórica. 

## Cambios 0.3.0
Continúa sobre 0.2.0. Ver `docs/INGENIERIA-REFERENCIA.md`, inventario `docs/APK-AUDIT.json` y `docs/PRUEBAS.md`. Nueva interfaz TV y móvil, importación local M3U y XMLTV, episodios, preferencias de pistas, calidad y posición VOD. La compilación sigue pendiente de validación. Los vídeos de fuentes con licencia abierta se distinguen de fichas y portales. Las APK adjuntas no forman parte del proyecto.

## Laboratorio 0.4.0
[Informe y pruebas](docs/INTEGRACION-0.4.0.md). En Servidores abre Diagnóstico o Laboratorio. Actions genera UniversalTV-APK y los informes independientes de FFmpeg y emulador. Los informes no equivalen a prueba en televisor físico.
