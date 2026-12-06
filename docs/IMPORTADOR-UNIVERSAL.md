# Importador universal de proveedores

Más → Servidores → Importador universal de proveedores. Pegar hasta 30 enlaces HTTPS separados por espacios o saltos de línea. La categoría seleccionada se aplica a listas y enlaces directos. El importador reutiliza los clientes existentes: M3U, M3U8/MP4/DASH y otros medios directos, catálogos JSON UniversalTV, manifiestos UniversalTV, complementos Stremio y paquetes Extension schema 1/2. Los repositorios GitHub requieren un manifiesto declarativo ya compatible. No se clonan ni ejecutan repositorios arbitrarios.

Los paquetes y nuevos complementos se registran inactivos y requieren activación mediante los paneles existentes. Se deduplican los enlaces en la tanda y los registros se guardan localmente. Los catálogos con suscripción conservan su mecanismo de actualización. La pantalla muestra un resultado por enlace. No comprueba reproducción efectiva. Los paquetes pasan por la validación aislada existente. No incorpora rastreadores, extractores protegidos ni elusión de acceso. Los runtimes Node.js y Go nativos siguen pendientes.

Pruebas unitarias añadidas; compilación y dispositivo pendientes.

## Adaptación HLS / M3U8

El importador ahora inspecciona el contenido de las URL .m3u8 en lugar de asumir que siempre contienen una transmisión. Distingue una lista de canales de un manifiesto HLS, conserva una única fuente para el manifiesto maestro o multimedia y no registra segmentos como vídeos independientes. Usa el reproductor HLS existente y respeta las respuestas de acceso del servidor. No descarga vídeos, no busca claves ni integra el repositorio m3u8-downloader. Se añadieron cuatro pruebas de formatos y rechazo de HTML; su ejecución está pendiente de CI.
