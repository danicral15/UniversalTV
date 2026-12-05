# Universal TV 1.0.0
Cliente multimedia experimental Android/Android TV, Android 7.0+, Media3. Catálogos externos, reproducción nativa, proveedores declarativos y SQLite. No abre navegador automáticamente. La disponibilidad de metadatos no demuestra reproducción ni autorización.
## Instalación
GitHub Actions → Compilar Universal TV → UniversalTV-APK si la etapa termina correctamente. APK debug. Puede requerir firma coincidente para actualizar sin perder datos. 
## Uso
Inicio sincroniza proveedores preconfigurados. Busca, abre ficha y reproduce cuando exista una fuente compatible. Servidores administra M3U, JSON, Stremio y PeerTube autorizados, diagnóstico y auditoría. No incluye credenciales o fuentes privadas de otras aplicaciones.
## Desarrollo y evidencia
[Informe 1.0.0](docs/INTEGRACION-1.0.0.md) contiene resultados previos, capacidad sintética, alcance y pendientes. Los informes anteriores son históricos. Gradle 8.9, JDK 17, SDK 35. `gradle :app:testDebugUnitTest :app:assembleDebug`. Actions genera APK, capturas, resultados Android, Media-diagnostics, Catalog-audit y Capacity-report. No considerar terminada la versión por el solo hecho de compilar.

## Licencia
El código propio de Universal TV se distribuye bajo la [licencia MIT](LICENSE). Las dependencias, componentes de terceros y contenidos audiovisuales conservan sus respectivas licencias y condiciones de uso.
