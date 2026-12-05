# Universal TV 0.7.1
Aplicación experimental Android / Android TV (Android 7.0+, Java 17, Media3). El botón principal siempre intenta reproducción integrada; nunca abre automáticamente un navegador. Los enlaces externos son voluntarios y no cuentan como reproducción.
## Uso
En Inicio busca contenido. Toca una ficha para resolver sus fuentes; si existen candidatos se inicia Media3. En Servidores puedes agregar manifiestos UniversalTV, JSON, M3U o complementos Stremio de confianza autorizados y repositorios JSON de manifiestos. En Configuración puedes ingresar claves de TMDB y TheSportsDB. No se incluye acceso a catálogos premium ni se eluden controles. El filtro Solo contenido reproducible muestra candidatos declarados o resueltos; una etiqueta diferencia disponibilidad de verificación previa.
## Compilación
Accede a Actions → Compilar Universal TV. Los artefactos son UniversalTV-APK, Media-diagnostics y Android-playback-results; cada etapa puede fallar independientemente. Gradle local: gradle :app:testDebugUnitTest :app:assembleDebug (JDK 17, SDK 35, Gradle 8.9). APK debug; firmas de builds diferentes pueden no coincidir.
## Estado y pruebas
Consulta [Informe 0.7.1](docs/INTEGRACION-0.7.1.md) para alcance, evidencia y pendientes. [Análisis de referencia](docs/INGENIERIA-REFERENCIA.md) y [proveedores](docs/PROVEEDORES.md) son documentos históricos; no sustituyen el informe de versión actual. El APK no se declara completamente funcional hasta comprobar CI y dispositivos. No se confunden metadatos ni enlaces con reproducción verificada.

## Complementos externos
Los catálogos y episodios se descubren automáticamente a partir de los complementos registrados. Consulta el informe 0.7.1 para el subconjunto del protocolo, los límites de seguridad y el formato del repositorio. No se ejecutan complementos binarios o scripts remotos.

## Interfaz 0.7.1
Inicio con destacado, carruseles, cuadrícula adaptativa, ficha con créditos, navegación inferior móvil y lateral TV. Media3 inmersivo con controles superpuestos, orientación horizontal configurable y bloqueo. PeerTube REST opcional por instancia autorizada. Capturas reales en el artefacto UniversalTV-screenshots si el emulador logra generarlas. No incluye integración verificada de Cuevana, Gnula o Fútbol Libre.

## Sincronización 0.7.1
Registro de proveedores inicial, índice SQLite y sincronización automática. Consulta docs/INTEGRACION-0.7.1.md para fuentes activas, límites, referencia externa y pruebas. Las cantidades importadas y reproducidas se distinguen.

## Directorios regionales 0.7.1
Ocho nuevas listas informativas se sincronizan automáticamente. Una ficha de directorio solo adquiere una fuente cuando existe otra fuente autorizada con el mismo identificador exacto. No se instala código CloudStream ni se importan directorios de enlaces de piratería. Ver [informe](docs/INTEGRACION-0.7.1.md). El artefacto Catalog-audit registra conectividad y registros recibidos, no reproducción.
