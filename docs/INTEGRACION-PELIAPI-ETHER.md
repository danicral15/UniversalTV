# Revisión PeliApi, Ether y proyectos de películas

- PeliApi (MIT): su README describe consultas concurrentes y resolutores. Se implementa independientemente la recogida de respuestas en orden de finalización con plazo global y cancelación de tareas pendientes en StreamResolver. No se copia el código de scraping o de descarga ni se activa sus proveedores.
- Ether (GPL-3.0): servidor Go que depende de fuentes externas y cuentas del usuario, no aloja películas. Su separación de biblioteca y ficha inspira la vinculación local por identificador de una copia de vídeo propia mediante Storage Access Framework. No se incorpora su código de servidor, debrid, Usenet ni indexadores.
- Tema peliculas: primera página revisada; incluye catálogos TMDB, aplicaciones CRUD y otros plugins sin autorización audiovisual comprobada. No se incorporan automáticamente repositorios de terceros.

## Uso
En la ficha de una película, Vincular archivo de vídeo propio, selecciona un vídeo autorizado correspondiente al título y pulsa Reproducir. La aplicación conserva permiso de lectura y asociación por identificador en preferencias locales, sin duplicar el vídeo. Puede cambiarse o desvincularse. El usuario confirma la identidad de la película; no hay comprobación automática del contenido. No se envía el URI al auditor remoto. Requiere selector Android disponible y permiso persistente. No añade archivos a dispositivos diferentes.

Prueba nueva del resolutor concurrente; compilación y reproducción aún por verificar.

Referencias: https://github.com/FxxMorgan/PeliApi ; https://github.com/braedonsaunders/ether ; https://github.com/topics/peliculas?o=asc&s=forks
