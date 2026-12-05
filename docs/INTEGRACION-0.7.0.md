# Universal TV 0.7.0
Base 0.6.1 build #8: APK y unitarias correctas; Android 9/10, Spring falló por HTTP. Mantener Media3 y diseño anterior.
## Registro inicial
builtin-providers.json registra 14 entradas, 6 activas: LegalFreeIPTVPlaylist (JSON filtrado por licencia y evidencia), Nexonic Colombia y español (excluye x-tier community), Nexonic VOD películas y series (CC BY/SA/CC0 y host archive.org), Radio Browser Colombia (solo directorio). Las otras entradas son referencias o adaptadores ya existentes; no se cuentan como fuentes reproducibles. No se certifica autorización de todos los medios por aparecer en una lista. Los títulos de dominio público únicamente en EE. UU. no se habilitan por esa sola razón.
## Índice
SQLite con índices por categoría e ID, transacciones por proveedor, conservación de última importación válida y estado de error, consulta paginada y deduplicación por identidad. Sincronización al iniciar y cada 30 min con la app abierta, vencimiento por proveedor de 24 horas. No es todavía WorkManager ni FTS; el render consulta páginas acotadas del índice en hilo principal. No hay medición de rendimiento masivo. M3U con categoría VOD declarada; la identificación completa de temporadas/episodios M3U y el enriquecimiento automático de TMDB siguen pendientes. EPG local existente. No se descargan archivos de vídeo.
## Referencia externa solicitada
Igglybuff/awesome-piracy es un índice archivado desde 2023, no un complemento ni un catálogo compatible. Se incorpora como referencia técnica en el registro, desactivado, sin copiar su lista de enlaces. Kodi, Jellyfin y FFmpeg se consideran referencias; FFmpeg ya se usa en CI. Implementación propia adicional de subtítulos locales SRT/WebVTT por Media3 y velocidad de reproducción. No se instala software externo del índice ni se ejecutan scripts. No se incorpora distribución no autorizada.
## Pruebas
BuiltinFeedsTest comprueba rechazo de tier comunitario, filtro CC y conservación de ID/licencia. Los conteos de registros de la app se obtienen tras importación, no de las cifras de las páginas de origen. Pruebas y APK de 0.7.0 pendientes del resultado de Actions. La prueba Spring se mantiene sin ocultar el fallo anterior. Las estadísticas de reproducción de las listas nuevas todavía no están verificadas. 
## Referencias
https://github.com/Igglybuff/awesome-piracy
https://developer.android.com/media/media3/exoplayer/media-items
https://biskyt.github.io/legalFreeIPTVplaylist/credits.html
https://github.com/nexonic-technologies/nexonic-iptv/blob/main/docs/TIERS.md
