# Universal TV 0.6.0 — cliente de propósito general
## Contrato
El motor Media3 y StreamResolver no están limitados a medios de dominio público. Los catálogos y fuentes son datos configurables; el contenido permanece en servidores externos. La compatibilidad técnica (URL, formato, respuesta, decodificación) no establece autorización de distribución. Registra fuentes y complementos cuyos derechos de integración y condiciones de acceso hayas comprobado. No incluye integraciones verificadas de Cuevana, Gnula ni Fútbol Libre. No se eluden DRM, autenticación ni controles de acceso.
## Protocolos
- Stremio HTTP: manifest.json, catalog, meta y stream (subconjunto HTTPS). Se respetan los tipos, prefijos y extras search/skip declarados. Los catálogos con extras obligatorios no implementados se omiten; paginación independiente por catálogo según número de metas devueltas; los catálogos sin búsqueda remota se filtran localmente. No se admite código remoto, torrents, identificadores YouTube, proxy headers, DRM o configuraciones que requieran autenticación no implementada.
- IDs IMDb compartidos cuando son válidos; los IDs propios se aíslan por SHA256 de URL de manifiesto y tipo para evitar colisiones. Series externas consultan meta/videos, incluyendo URLs directas declaradas dentro de los vídeos. Los catálogos Stremio de tipo series no se clasifican automáticamente como anime; los catálogos UniversalTV sí pueden usar categoría anime.
- Repositorio JSON (formato UniversalTV-Repository, schema 1, manifests array de URLs HTTPS): se eligen explícitamente los proveedores antes de validarlos y registrarlos. No instala automáticamente nuevos miembros del índice. Ejemplo: docs/repository-example.json.
- JSON UniversalTV, M3U/M3U8 remotos y locales, manifiestos declarativos y XMLTV conservados. Se retira el límite fijo de 1500 entradas por lista. Hay límites de bytes por respuesta, tiempos de red, caché y paginación para proteger memoria y estabilidad; algunos adaptadores de metadatos existentes todavía tienen límites por consulta. No hay cupo global de proveedores.
- Fuentes y catálogos se consultan de nuevo sin actualizar APK; caché 30 minutos y actualización periódica mientras la app está abierta.
- Media3 HLS/DASH/MP4; selección/failover interno. Enlaces web voluntarios secundarios; nunca inicio automático del navegador. Repositorios Kodi Python y CloudStream ejecutables no son compatibles de forma nativa.
## Evidencia previa
0.5.0 build #6: compilación y unitarias correctas; Android 9/10 (falló Big Buck Bunny MP4 HTTP 403; los cinco casos NativeNavigationTest no figuraron entre los fallos). FFmpeg: 6/9 decodificados: BBB DASH 120, Spring 96, Tears of Steel 96, Apple HLS fMP4 240 (advertencias), Apple HLS TS 240, Google MP4 120; DASH-IF live timeout; Google BBB/Sintel 403. Se retiran las URLs de Google de esos títulos; BBB conserva DASH y Sintel queda como ficha pendiente. DASH live en emulador no figuró entre los fallos. No se afirma reproducción de contenido comercial.
## Pruebas nuevas
AddonCatalogTest: rutas search/skip, separación de identificadores, metadatos sin vídeo, episodios. AddonRepositoryTest: validación del índice, deduplicación y HTTPS. Las pruebas de 0.6.0 se ejecutan en CI; pendientes de resultados.
## Documentación
https://stremio.github.io/stremio-addon-sdk/protocol.html
https://stremio.github.io/stremio-addon-sdk/api/responses/manifest.html
https://stremio.github.io/stremio-addon-sdk/api/responses/meta.html
https://developer.android.com/media/media3/exoplayer/supported-formats
