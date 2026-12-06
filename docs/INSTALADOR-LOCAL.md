# Instalación local

Más → Servidores → Gestionar extensiones → Instalar archivo JSON local. Seleccionar paquete UniversalTV-Extension schema 1 de contenido autorizado (64 KiB máximo). Validación aislada, registro inicialmente inactivo y activación manual. Las actualizaciones locales requieren el mismo ID, origen local y versión superior. No ejecuta scripts locales ni instala repositorios. El inventario no es un paquete instalable. Compilación pendiente de CI.

## Muestra incluida y pegado de JSON

El gestor permite instalar una muestra MP4 pública incluida, sin seleccionar archivos externos, y pegar texto de un paquete declarativo schema 1. Ambos utilizan la validación aislada y las reglas de versiones existentes. Se identifica explícitamente el inventario de repositorios, se reconoce BOM UTF-8 y se muestra un diálogo con errores de formato. Cinco pruebas unitarias añadidas. No se transforma el inventario en proveedores ejecutables ni se instala software de terceros. Compilación y reproducción pendientes de comprobar.
