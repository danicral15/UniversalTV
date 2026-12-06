# Adaptador HLS estándar

Se reutiliza la implementación Android Media3 ya instalada (media3-exoplayer-hls). La documentación oficial describe la compatibilidad con HLS y AES-128 estándar: https://developer.android.com/media/media3/exoplayer/hls . No se ha copiado código ni instalado tekintian/m3u8-downloader; el repositorio exacto no pudo verificarse.

El nuevo HlsProviderAdapter se utiliza en el importador universal para transformar un manifiesto HLS HTTPS explícito en una entrada de reproducción. Valida la presencia de medios declarados y rechaza referencias de segmentos o variantes que no sean HTTPS. No descarga medios, obtiene claves, ejecuta extractores ni activa repositorios. Las características adicionales de playlists de baja latencia y los atributos URI de etiquetas se delegan al reproductor existente; no es un validador exhaustivo del protocolo ni una garantía de reproducción.

Cinco pruebas unitarias añadidas; compilación y ejecución pendientes de CI. Los otros repositorios del inventario no se integran.
