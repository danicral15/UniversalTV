# Cine abierto nativo

Nuevo proveedor de fábrica habilitado por defecto, sin cuenta, API key ni servidor propio. Consulta la API Imageinfo de Wikimedia Commons para ocho archivos concretos de la categoría Blender movies. Usa el parser existente de licencias por archivo y URLs directas HTTPS MP4/WebM. Las entradas se guardan en la base SQLite existente bajo Películas, con créditos y fuente. El refresco conserva la última instantánea válida si falla la consulta. La reproducción usa Media3 en Android y Android TV.

Fuentes: https://commons.wikimedia.org/wiki/Category:Blender_movies y https://commons.wikimedia.org/wiki/Commons:API . Los títulos de archivos se consultaron el 6 de diciembre de 2026. No se ha comprobado aún la respuesta exacta de la API desde el dispositivo ni el primer fotograma de cada película. Los ocho títulos son solicitudes de catálogo, no ocho reproducciones verificadas. Cuatro pruebas de parser añadidas. No integra los 13 repositorios ni sustituye sus funciones de acceso a catálogos comerciales.

