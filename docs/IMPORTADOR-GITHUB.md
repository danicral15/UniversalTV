# Instalación declarativa desde GitHub

En Servidores → Mis proveedores → Instalar desde GitHub se pega la raíz HTTPS de un repositorio público. El importador consulta universaltv.json o manifest.json en HEAD, acepta exclusivamente el formato UniversalTV con declaración de derechos y valida que los catálogos iniciales pertenezcan al mismo repositorio. Guarda el manifiesto y las fichas mediante el mecanismo existente de suscripciones. No clona repositorios, instala dependencias ni ejecuta scripts. No admite CB Providers ni StreamProvider por el solo hecho de compartir su enlace. Las cinco pruebas utilizan respuestas locales. Compilación y validación en dispositivo pendientes.

## Enlaces de archivos declarativos

El importador universal/masivo acepta enlaces explícitos `https://github.com/usuario/repositorio/blob/main/ruta/lista.m3u`, `.m3u8` y `.json`; los normaliza a `raw.githubusercontent.com` y aplica los validadores existentes. Debe elegirse un archivo de una fuente autorizada. Las referencias con barras o espacios, parámetros, rutas ambiguas y scripts no se admiten. La opción de instalar desde la raíz sigue requiriendo un manifiesto UniversalTV. Cinco pruebas unitarias añadidas; pendientes de CI al realizar el cambio.
