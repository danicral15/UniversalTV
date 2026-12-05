# Universal TV 0.5.0 — reproducción nativa
## Cambios
El toque principal de todas las fichas resuelve fuentes y abre Media3 si hay candidatos. Si no hay ninguno, muestra indisponibilidad; una ficha externa ofrece un botón secundario explícito. No hay redirección automática. HTML5 sigue siendo una herramienta voluntaria del menú Servidores.
El filtro Solo contenido reproducible muestra fichas con URL multimedia declarada o resultado de resolución en la sesión, excluye las externas y los fallos agotados. Es un filtro de candidatos, NO una garantía de reproducción. La etiqueta distingue verificación previa en el dispositivo, pendiente, externo y temporalmente no disponible. Inicio ordena candidatos primero.
Resolver: IDs exactos de catálogos, TMDB->IMDb por API oficial cuando hay clave, IMDb temporada/episodio desde TVmaze, MAL y otros IDs exactos en catálogos declarativos. El subconjunto Stremio admite recursos stream HTTPS con filtros de tipo/prefijo, películas IMDb y episodios IMDb:S:E. El usuario registra únicamente proveedores autorizados. No incluye torrents, credenciales, proxy headers, DRM ni código remoto. Sin addon registrado, las fichas solo tienen fuentes aportadas por catálogos autorizados ya disponibles. No se inventan URLs ni se promete acceso a estrenos.
Selección por fallos recientes, límite preferido de resolución, idioma latino/español cuando se declara, resolución. Latencia aún no participa en el ranking. No se garantiza el idioma. Episodios: cola y siguiente automático, progreso local. El catálogo deportivo puede vincular IDs exactos mediante manifiestos, no identifica automáticamente derechos de transmisión por partido. Jellyfin nativo, GraphQL genérico, integración de catálogos Stremio completos, carruseles y pruebas físicas de mando siguen pendientes.
## Evidencia 0.4.0
Build #4: APK compilado y pruebas unitarias pasaron. FFmpeg Apple fMP4 240 fotogramas (advertencias NAL), Apple TS 240, Google MP4 120; DASH-IF HTTP 200, tiempo agotado tras 50 s. Android 2/3 pruebas pasaron; DASH-IF recibió primer fotograma, pero posición relativa cambió de 28000 a 26766 ms. En 0.5 se mide actividad de fotogramas en directo y avance de posición para VOD. Se añade DASH VOD.
## Pruebas 0.5.0
StreamResolverTest verifica IDs, rechazo de títulos ambiguos, episodios, formato de respuestas, prioridad y resolución por proveedor simulado. NativeNavigationTest usa muestras técnicas autorizadas (no episodios ni canales comerciales) para ruta principal, alternativa y ausencia de ACTION_VIEW. ExternalPlaybackTest mide renderizado real y avance. Resultados pendientes de CI; no afirmar que pasan hasta verificar. El monitor prueba la ruta interna open(), no todos los gestos de interfaz. El filtro cuenta candidatos, no transmisiones certificadas; las verificaciones anteriores no garantizan disponibilidad actual.
## Referencias
- https://github.com/Stremio/stremio-addon-sdk/blob/master/docs/protocol.md
- https://github.com/Stremio/stremio-addon-sdk/blob/master/docs/api/responses/stream.md
- https://developer.android.com/media/media3/exoplayer/live-streaming
- https://github.com/jellyfin/jellyfin (integración futura con autenticación legítima)
- docs/INGENIERIA-REFERENCIA.md (análisis de APK 0.3; no se reutilizan credenciales ni código)
## Compilar
JDK 17, Gradle 8.9, SDK 35. Android 7.0 mínimo. GitHub Actions compila APK debug y genera artefactos de pruebas separados. Las firmas debug pueden variar; si Android rechaza actualización por firma, guardar datos antes de desinstalar. No se recomienda distribuir públicamente un APK debug.
