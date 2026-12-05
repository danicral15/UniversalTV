# Universal TV 0.2.0 — inventario de fuentes y límites
Fecha de investigación: 5 diciembre 2026. Documentación consultada en web; no se pudo reproducir ni hacer peticiones desde el contenedor (DNS restringido). Una API de datos no confiere derechos sobre los vídeos.

| Fuente | Uso en 0.2.0 | Referencia y condiciones |
|---|---|---|
| TVmaze | Catálogo/búsqueda de series, sin reproducción | https://www.tvmaze.com/api — CC BY-SA, atribución y enlace a ficha. |
| Jikan | Anime de temporada, búsqueda, títulos alternativos | https://docs.api.jikan.moe/ y https://github.com/jikan-me/jikan-rest — API no oficial, 3 solicitudes/s y 60/min; metadatos solamente. |
| TMDB | Películas populares y búsqueda es-MX, necesita clave propia | https://developer.themoviedb.org/docs/faq — uso no comercial con atribución; no entrega películas. |
| TheSportsDB | Fútbol del día, hora UTC convertida a Colombia cuando hay timestamp; necesita clave | https://www.thesportsdb.com/docs/api y https://www.thesportsdb.com/docs_terms_of_use.php — revisar plan y uso; no proporciona derechos audiovisuales. Cobertura variable. |
| IPTV-org | Investigación, no importado automáticamente | https://github.com/iptv-org/iptv — enlaces aportados por usuarios; revisar permisos canal por canal. |
| Radio Browser | Candidato para directorio de emisoras | https://docs.radio-browser.info/ — verificar autorización de reproducción por emisora; no integrado todavía. |
| Blender Open Movies | Muestras originales de la 0.1.0 | https://peach.blender.org/about/ — Big Buck Bunny CC BY 3.0, © 2008 Blender Foundation / www.bigbuckbunny.org. |
| Stremio | Referencia de protocolo: manifest/catalog/meta/stream | https://stremio.github.io/stremio-addon-sdk/protocol.html — no se ejecutan complementos Stremio ni se importan addons de terceros automáticamente. |
| Kodi | Referencia: addon.xml, versiones, separación modular | https://kodi.wiki/view/Addon.xml — GPL-2.0-or-later en Kodi, no se copió su código. |
| CloudStream | Referencia modular de extensiones | https://github.com/recloudstream/cloudstream — GPL-3.0, no se copió código ni extensiones; no equivalen a autorización de contenidos. |
| Tubi, Pluto, Plex, Rakuten, RTVCPlay | Experiencia FAST y portales; no resolutores incluidos | Solo usar acuerdos o integraciones oficiales de reproducción; no se verificó una API pública que autorice reproducir todo su catálogo externamente. |

Fútbol Libre, Cuevana, Gnula, AnimeFLV, JKAnime, Hydra TV y Xuper TV son referencias de UX (agenda, categorías, fichas, temporadas y selección de servidores), no proveedores incorporados; no se inspeccionaron sus catálogos en vivo ni se extrajeron enlaces. No se implementó elusión de DRM o restricciones.

## Manifiestos propios
Formato JSON declarativo `format: UniversalTV`, `schema: 1`, `version` entero positivo, `name`, `rights` y `catalog` (URL HTTPS del mismo host). El catálogo es una matriz de entradas como la de 0.1.0; se añaden `id`, `poster`, `year`, `aliases`, `credit`. `type: metadata` no tiene reproducción; `type: media` requiere URLs directas autorizadas; `web` abre el portal. El usuario confirma permiso antes de importar. HTTPS y declaración de derechos no son una auditoría de titularidad ni firma criptográfica. No instalar fuentes de confianza desconocida. No se ejecuta código remoto. No se admiten aún manifiestos Stremio/Kodi/CloudStream directamente. Para asociar un stream a una ficha use el mismo identificador verificado (por ejemplo `tmdb:movie:<id>` o `mal:<id>`); no se unen películas únicamente por el nombre. Para canales M3U, `tvg-id` agrupa alternativas.

Wikimedia Commons: adaptador de archivos audiovisuales (sección Documentales / material abierto). Consulta `imageinfo` y `extmetadata`, selecciona MP4/WebM, filtra CC BY/CC BY-SA, CC0 y dominio público, muestra atribución, licencia y página de origen. No garantiza que todos sean documentales de larga duración ni sustituye la comprobación de la licencia individual. https://www.mediawiki.org/wiki/API:Imageinfo ; https://commons.wikimedia.org/wiki/Commons:Reusing_content_outside_Wikimedia . Stremio SDK: MIT https://github.com/Stremio/stremio-addon-sdk/blob/master/LICENSE.md .
