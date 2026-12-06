# Manifiesto UniversalTV v3: APIs JSON

Adaptador declarativo para catálogos REST HTTPS de contenido propio o autorizado. No ejecuta código de terceros ni altera controles de acceso. Compatible con el importador existente de manifiestos y el importador GitHub con sus restricciones actuales.

Ejemplo (URLs ficticias):

```json
{
  "format": "UniversalTV",
  "schema": 3,
  "version": 1,
  "name": "Biblioteca educativa",
  "rights": "Contenido propio o con licencia de distribución",
  "catalogs": [
    {
      "url": "https://example.org/catalog.json",
      "category": "documentaries",
      "array": "data.items",
      "fields": {
        "id": "id",
        "title": "name",
        "media": "video.urls",
        "poster": "poster",
        "description": "description",
        "year": "year"
      }
    }
  ]
}
```

Cada campo es una ruta de propiedades JSON separadas por puntos. Omitir array para una respuesta con lista en la raíz. media admite una cadena o lista de cadenas HTTPS. Las fichas sin fuente quedan como metadatos; la presencia de una URL no implica reproducción comprobada. Límites: 12 catálogos del mismo origen, 30.000 filas totales y hasta 32 enlaces por fila. Se preservan IDs dentro del ámbito de cada manifiesto.

Uso: Más → Servidores → Añadir proveedor personalizado → Manifiesto UniversalTV. El reproductor Media3 conserva el soporte HLS, DASH y MP4. No se incorporan extractores de sitios protegidos, rastreadores privados ni elusión de tokens. Pruebas unitarias con datos sintéticos añadidas; compilación y pruebas reales pendientes.
