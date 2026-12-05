# Manifiesto declarativo v2

Universal TV admite la versión 1 existente y la versión 2 del formato propio. V2 permite agrupar hasta 12 catálogos JSON de un proveedor con un máximo de 30.000 entradas por actualización antes de deduplicar. Los catálogos usan el mismo formato de fichas de UniversalTV. Se validan todos los destinos antes de solicitarlos: mismo origen HTTPS, sin credenciales ni fragmentos. Se conservan los IDs y se combinan las fuentes declaradas de una misma ficha. Se requiere declaración de derechos. No se ejecutan scripts ni se incorporan adaptadores específicos de terceros.

En Servidores → Mis proveedores → Añadir proveedor personalizado → Manifiesto UniversalTV se utiliza el importador existente. Las pruebas unitarias usan respuestas sintéticas sin conexión a servicios reales. CI y prueba de dispositivo pendientes.
