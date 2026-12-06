# Gestor de extensiones declarativas

Más → Servidores → Gestionar extensiones. El botón instala paquetes JSON HTTPS de proveedores autorizados. Los paquetes nuevos quedan inactivos. Se permite activar, desactivar, actualizar manualmente y eliminar. Se conserva la versión anterior si falla la validación. Las dependencias son otros paquetes instalados activos con versión mínima, no paquetes npm/pip/go; se rechazan dependencias ausentes o cíclicas al activar. La actualización exige mismo origen, mismo ID y versión mayor.

La validación ocurre en un servicio Android no exportado con UID aislado y sin permisos de la aplicación. La descarga HTTPS ocurre en el proceso principal. Los paquetes no incluyen código ejecutable, y las fichas se reproducen mediante Media3. Límites: 64 KiB por descarga, 250 fichas por paquete, 24 paquetes. No se incorpora un runtime Node.js ni Go dentro de Android; un servicio escrito en esos lenguajes puede emitir el mismo JSON. Python y JavaScript locales ya existentes conservan sus módulos empaquetados.

Ejemplo de paquete de una biblioteca educativa propia (URL ficticia):
```json
{
  "format": "UniversalTV-Extension",
  "schema": 1,
  "id": "educacion.demo",
  "name": "Biblioteca educativa",
  "rights": "Contenido propio",
  "producer": "node",
  "version": 1,
  "dependencies": {},
  "entries": [
    {
      "id": "clase1",
      "title": "Clase 1",
      "category": "documentaries",
      "urls": [
        "https://example.org/clase.mp4"
      ]
    }
  ]
}
```
Se puede usar producer=go o node para identificar el servidor productor; no ejecuta ese lenguaje. No hay descarga ni instalación de repositorios arbitrarios. El gestor no importa extractores de sitios protegidos o rastreadores de contenido no autorizado. Se añaden pruebas unitarias; pendiente CI y pruebas del aislamiento en Android físico.
