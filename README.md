# Universal TV 0.5.0
Aplicación experimental Android / Android TV (Android 7.0+, Java 17, Media3). El botón principal siempre intenta reproducción integrada; nunca abre automáticamente un navegador. Los enlaces externos son voluntarios y no cuentan como reproducción.
## Uso
En Inicio busca contenido. Toca una ficha para resolver sus fuentes; si existen candidatos se inicia Media3. En Servidores puedes agregar manifiestos UniversalTV, JSON, M3U o complementos Stremio de confianza autorizados. En Configuración puedes ingresar claves de TMDB y TheSportsDB. No se incluye acceso a catálogos premium ni se eluden controles. El filtro Solo contenido reproducible muestra candidatos declarados o resueltos; una etiqueta diferencia disponibilidad de verificación previa.
## Compilación
Accede a Actions → Compilar Universal TV. Los artefactos son UniversalTV-APK, Media-diagnostics y Android-playback-results; cada etapa puede fallar independientemente. Gradle local: gradle :app:testDebugUnitTest :app:assembleDebug (JDK 17, SDK 35, Gradle 8.9). APK debug; firmas de builds diferentes pueden no coincidir.
## Estado y pruebas
Consulta [Informe 0.5.0](docs/INTEGRACION-0.5.0.md) para alcance, evidencia y pendientes. [Análisis de referencia](docs/INGENIERIA-REFERENCIA.md) y [proveedores](docs/PROVEEDORES.md) son documentos históricos; no sustituyen el informe de versión actual. El APK no se declara completamente funcional hasta comprobar CI y dispositivos. No se confunden metadatos ni enlaces con reproducción verificada.
