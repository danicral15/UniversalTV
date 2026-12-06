# Motor de proveedores local

Universal TV incorpora un servidor NanoHTTPD dentro del proceso Android. Al abrir la actividad se inicia en 127.0.0.1, con puerto dinámico y ruta aleatoria por instancia. No escucha en la LAN ni expone un proxy genérico. Se cierra al destruir la actividad. No requiere VPS.

En Más → Servidores → Abrir catálogo del motor local se pueden seleccionar tres módulos empaquetados:

- Java: cortometraje abierto de Blender.
- JavaScript: módulo Rhino existente, con ejecución interpretada y límites; sin acceso a Java ni carga remota.
- Python: Chaquopy 17.2.0, Python 3.10; módulo local de ejemplo con una muestra MP4. Inicio diferido en el hilo de trabajo.

Los tres módulos devuelven catálogos JSON mediante HTTP local; la selección usa el reproductor Media3 existente. Las URLs multimedia de prueba son externas, por lo que el vídeo requiere conexión a Internet. La ejecución de los módulos no necesita VPS.

Se añaden ABI ARM 32 y 64 bits, x86 y x86_64; Python incrementará el tamaño de la APK y el consumo de memoria. No se modifica applicationId ni el sistema de firma. No hay instalación automática de repositorios GitHub arbitrarios, Node.js, Go, pip en tiempo de ejecución ni ejecución de scripts descargados. Los módulos deben desarrollarse, revisarse y empaquetarse con la app.

Prueba instrumentada: acceso real al servicio por loopback, catálogos de tres lenguajes y rechazo de ruta sin token. No equivale a prueba de reproducción completa ni a compatibilidad de televisores físicos. CI pendiente.

Documentación: https://www.chaquo.com/chaquopy/doc/current/android.html
