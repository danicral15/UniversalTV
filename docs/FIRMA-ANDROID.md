# Firma estable de Universal TV

El APK UniversalTV-APK es debug; los runners efímeros pueden firmarlo con certificados distintos. Para instalar actualizaciones sin desinstalar, usar exclusivamente UniversalTV-APK-Stable una vez configurada la firma.

## Configuración única
En un equipo de confianza con Java y GitHub CLI autenticado y permisos sobre el repositorio:
```sh
umask 077
keytool -genkeypair -keystore universaltv-signing.p12 -storetype PKCS12 -alias universaltv -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=UniversalTV"
base64 < universaltv-signing.p12 | tr -d '\n' | gh secret set UNIVERSALTV_KEYSTORE_BASE64 --repo danicral15/UniversalTV
gh secret set UNIVERSALTV_STORE_PASSWORD --repo danicral15/UniversalTV
gh workflow run build-apk.yml --repo danicral15/UniversalTV --ref main
```
Introducir la misma contraseña del almacén PKCS12 cuando gh la solicite. No subir el almacén ni la contraseña al repositorio. Conservar una copia segura de ambos. No regenerar la clave entre compilaciones. Base64 no es cifrado: su almacenamiento debe ser como secreto.

La tarea android conserva el APK debug de pruebas y genera el artefacto UniversalTV-APK-Stable únicamente si existen ambos secretos; verifica la firma con apksigner. El identificador com.universaltv.app se mantiene; versionCode de la versión estable aumenta con el número de ejecución del workflow. El código visible de versión no cambia por esta modificación.

Si la versión anterior está firmada con una clave debug diferente y no se dispone de esa clave, habrá que desinstalarla una última vez (con pérdida potencial de datos locales). No alternar APK debug y estable. Si se dispone de la clave original, evaluar reutilizarla en lugar de generar otra.

Documentación: https://developer.android.com/studio/publish/app-signing
