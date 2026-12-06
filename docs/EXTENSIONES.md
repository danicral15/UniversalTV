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

## Extensiones JavaScript aisladas (schema 2)

El mismo gestor acepta ahora una transformación JavaScript declarada dentro del paquete. Se ejecuta durante la instalación o actualización exclusivamente dentro del servicio Android aislado, mediante Rhino interpretado, sin objetos Java, API de red, Node.js, sistema de archivos, imports o ejecución de procesos. Se guarda el catálogo normalizado schema 1, no el script. Los destinos de vídeo e imágenes deben figurar previamente en la entrada; no se permite generar otros destinos. El script transforma datos de una fuente autorizada, no es un extractor web. Hay límites de tamaño, instrucciones, tiempo y profundidad de pila; no se garantiza un límite estricto de memoria en Rhino.

Ejemplo de prueba (enlace ficticio):
```json
{
  "format": "UniversalTV-Extension",
  "schema": 2,
  "id": "educacion.javascript",
  "name": "Biblioteca educativa",
  "rights": "Contenido propio",
  "producer": "javascript",
  "version": 1,
  "input": [
    {
      "id": "clase1",
      "name": "Clase 1",
      "video": "https://example.org/clase.mp4"
    }
  ],
  "script": "return input.map(function(x){return {id:x.id,title:x.name,category:'documentaries',urls:[x.video]};});"
}
```

No hay instalación arbitraria de repositorios GitHub, motores Node.js/Go nativos ni gestor npm/pip/go. No se integran extractores que eluden controles de acceso. Compilación y pruebas de dispositivo pendientes.

## Revisión de dependencias y activación conjunta

Más → Servidores → Gestionar extensiones → seleccionar paquete → Revisar dependencias. Muestra dependencias directas ausentes, inactivas o de versión insuficiente, y calcula un plan transitivo en orden de dependencias antes del paquete principal. La activación conjunta requiere confirmación y se persiste como una única operación; si cambia el plan se cancela. No descarga dependencias automáticamente ni activa código externo. Solo funciona con paquetes de catálogo ya instalados y validados. Node.js, Go, BitTorrent, MCP y los adaptadores de repositorios externos no se añaden en este cambio. Cinco pruebas unitarias cubren orden, estados, versiones y ciclos.
