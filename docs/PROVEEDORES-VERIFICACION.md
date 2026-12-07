# Proveedores: integración y verificación

Internet Archive ES: consulta avanzada con idioma declarado, filtro temático básico y validación individual de licencia CC BY/BY-SA/CC0, archivo público MP4/WebM. Internacional: opción no seleccionada por defecto en el diálogo. El idioma de metadatos no demuestra el idioma de audio. El filtro adulto no garantiza cobertura completa. No se modifica la política HTTPS ni se añade DRM o torrent.

Muestras locales: demo_catalog.json incluye El Hotel Eléctrico (WebM de Wikimedia, dominio público según su página de archivo) y Big Buck Bunny HLS Mux; demo_playlist.m3u incluye Big Buck Bunny. Se leen desde assets en Películas, sin cargar un catálogo ficticio. Se eligió WebM Commons en vez del MP4 Archive de ElHotelElectrico porque su endpoint de metadatos no pudo verificarse en esta revisión. Los archivos de muestra contienen referencias, no vídeo almacenado. No se verificó reproducción de ambas muestras en este turno.

Cinemeta: existente, catálogo y metadatos, no streams. Se consultó su manifiesto. Public Domain Movies: desactivado una vez por defecto (incluye instalaciones anteriores); el usuario puede cambiarlo; los infoHash siguen sin soporte. M3U, JSON, REST declarativo y Stremio existentes; siguen las restricciones HTTPS y formatos actuales. Se desactivaron 8 registros de fábrica cuyo URL es iptv-org.github.io; los datos ya importados manualmente no se eliminan; otras listas previas se mantienen.

Tres pruebas añadidas. No se copiaron los repositorios no integrados mencionados en la especificación. No se reclama HTTP 206/200 de reproducción basándose solamente en el informe aportado por el usuario. Compilación y verificación en dispositivo pendientes.
