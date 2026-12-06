# Diagnóstico de importación de proveedores

El importador masivo identifica cada repositorio por propietario/nombre y diferencia los errores de manifiesto, HTTP, red, TLS y validación. No muestra parámetros de consulta ni cuerpos de respuesta en los errores. Un 404 de las rutas de manifiesto no prueba que el repositorio no exista. Los errores de red se conservan como causa en vez de descartarse.

No modifica las condiciones de compatibilidad, no ejecuta código de repositorios arbitrarios, no activa referencias del inventario y no añade Node.js ni Go. Los módulos autorizados siguen requiriendo manifiestos compatibles y las herramientas existentes.

Se añadieron pruebas unitarias. Su ejecución depende de la compilación CI.
