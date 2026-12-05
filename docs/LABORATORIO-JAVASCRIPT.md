# Laboratorio JavaScript local

En Servidores → Laboratorio JavaScript · extensión local se ejecuta un script integrado en la APK con Rhino 1.7.15 en modo interpretado. El script devuelve tres identificadores de muestras técnicas, no URL arbitrarias. Java valida los IDs y los transforma en fichas que utiliza el reproductor existente. No se exponen red, archivos, Java ni credenciales a los scripts. Se limitan las instrucciones mediante un plazo de dos segundos y el tamaño de entradas y salidas. No es un aislamiento de proceso ni un entorno certificado para código hostil. Solo se ejecuta el script fijo distribuido en la aplicación; no hay importador de JavaScript externo. No implementa el protocolo Nuvio ni conecta CB Providers o StreamProvider.

Se añadieron cinco pruebas unitarias de ejecución, validación, ausencia de interfaces de red/Java, deduplicación y límite temporal. CI y reproducción en dispositivo pendientes.
