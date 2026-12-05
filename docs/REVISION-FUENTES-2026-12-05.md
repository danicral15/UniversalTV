# Revisión técnica de fuentes — 5 diciembre 2026

Se revisaron seis enlaces únicos. No se ejecutó software remoto.

- rtagliaviaz/video-streaming-service: servidor propio MIT; HLS/DASH, múltiples pistas, subtítulos y estados de disponibilidad. Se implementó independientemente la inspección de manifiestos en MediaProbe, sin desplegar servicios ni copiar código.
- SA7ANI/cb-providers: colección GPL-3.0 de extractores; no instalada ni ejecutada. No se establecieron derechos de distribución de sus videos.
- byteful/StreamProvider: API extractora HLS; no instalada ni consultada para obtener videos. Licencia no establecida.
- iptv-org/iptv: ya integrado como directorio de canales. No se duplicaron listas ni se activaron transmisiones sin revisión.
- Gist weskerty: contenido inaccesible durante la revisión.
- GitHub Topics m3u8-videos: índice de proyectos, no proveedor audiovisual.

Cambios: MediaProbe informa variantes HLS, pistas declaradas, listas abiertas/finalizadas y señales de cifrado o protección; para DASH distingue tipo estático/dinámico cuando está explícito. Las cinco pruebas nuevas usan manifiestos sintéticos y no efectúan solicitudes. No se obtienen claves, no se descargan segmentos y no se altera la selección o autorización de fuentes. Un manifiesto reconocido no prueba reproducción.

No se añadieron títulos comerciales, servidores remotos ni nuevas dependencias. Pendiente: ejecución de CI y validación en dispositivo.
