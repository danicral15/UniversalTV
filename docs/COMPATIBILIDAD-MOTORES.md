# Pruebas de compatibilidad de productores externos

Los módulos de muestra propios en tools/compat producen paquetes declarativos schema 1, no código ejecutable para Android. Node.js y Go se ejecutan en el entorno de desarrollo, no en la APK. Los proyectos no tienen dependencias externas; el lockfile npm y go mod verify son verificaciones de desarrollo, no un gestor npm/pip/Go en Android.

Ejecutar desde el repositorio: bash tools/compat/check.sh (Node.js 18+, npm, Go 1.22+, Python 3). No requiere red para dependencias. Las pruebas de Node, Go y cuatro pruebas de integridad SHA-1 de piezas de BitTorrent v1 se ejecutaron localmente sobre los módulos equivalentes antes del commit. La verificación de piezas es una prueba offline, no un motor BitTorrent, tracker ni cliente de descarga. El diagnóstico MCP de la APK está descrito en MCP.md y su compilación y prueba real quedan pendientes.

No se modifican ni se instalan las referencias del inventario. No se incorpora un runtime nativo Node.js o Go, ni un cliente BitTorrent completo, ni un gestor de dependencias ejecutables.
