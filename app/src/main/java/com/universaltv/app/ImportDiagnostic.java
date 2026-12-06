package com.universaltv.app;

import java.net.URI;
import java.net.UnknownHostException;
import java.net.SocketTimeoutException;
import javax.net.ssl.SSLException;

/** Human readable import feedback without printing credentials or remote response bodies. */
final class ImportDiagnostic {
    static String label(String raw){
        try{
            URI u=URI.create(raw);String host=u.getHost();
            if(host==null)return "Enlace inválido";
            String p=u.getRawPath();
            if("github.com".equalsIgnoreCase(host)&&p!=null&&p.matches("/[A-Za-z0-9-]{1,39}/[A-Za-z0-9_.-]{1,100}/?"))
                return p.substring(1);
            return host;
        }catch(Exception e){return "Enlace inválido";}
    }
    static String reason(Throwable error){
        for(Throwable e=error;e!=null;e=e.getCause()){
            if(e instanceof SocketTimeoutException)return "Tiempo de conexión agotado";
            if(e instanceof UnknownHostException)return "No se pudo resolver el servidor";
            if(e instanceof SSLException)return "Error de conexión TLS";
            String s=e.getMessage();
            if(s==null)continue;
            if(s.equals("HTTP 401")||s.equals("HTTP 403"))return "Acceso no autorizado o restringido";
            if(s.equals("HTTP 429"))return "Límite de solicitudes del servidor";
            if(s.matches("HTTP 5[0-9]{2}"))return "Error del servidor ("+s+")";
            if(s.matches("HTTP 3[0-9]{2}"))return "Redirección no admitida";
            if(s.equals("HTTP 404"))return "Recurso no encontrado (HTTP 404)";
            if(s.equals("No se encontraron los manifiestos requeridos (HTTP 404)"))return "Sin manifiesto compatible en las rutas requeridas (HTTP 404)";
            if(s.equals("No se encontró un manifiesto UniversalTV compatible"))return "Manifiesto UniversalTV ausente o incompatible";
            if(s.equals("Sin fichas compatibles")||s.equals("El proveedor no contiene fichas compatibles"))return "Sin fichas compatibles";
            if(s.equals("Ya instalado; utiliza Actualizar"))return "Ya instalado; utiliza Actualizar";
            if(s.equals("Formato no admitido")||s.equals("Se requiere un formato de proveedor compatible"))return "Formato no compatible";
            if(s.equals("Paquete rechazado"))return "Paquete rechazado por la validación";
        }
        return "No se pudo importar; consulta el formato y la conexión";
    }
}
