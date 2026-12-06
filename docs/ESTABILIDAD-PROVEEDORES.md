# Estabilidad de catálogos

ProviderEngine utiliza CatalogCircuitBreaker para sus tareas de consulta de catálogos existentes. Dos fallos consecutivos abren una pausa de 30 segundos, que aumenta hasta cinco minutos si continúa fallando. Solo una consulta por proveedor a la vez; la respuesta exitosa restablece su estado. El resto de proveedores conserva su propia disponibilidad. No se generan reintentos de red automáticos. Estado temporal en memoria; no controla la reproducción ni todas las importaciones. La caché y SQLite existentes se mantienen sin cambios.

Alternativas de arquitectura: Media3 para HLS y DASH; SQLite para metadatos locales; clientes HTTP Java para APIs documentadas, PeerTube de instancias aprobadas y Wikimedia Commons con licencias por archivo. Jellyfin es una opción para bibliotecas propias si se dispone de servidor, no una solución sin servidor. No se ejecutan los 13 repositorios de referencia.

Tres pruebas unitarias añadidas; falta verificar CI y comportamiento en Android.
