package com.universaltv.app;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import javax.net.ssl.SSLException;

/** Bounded, non-executing media diagnostic. A successful probe is NOT playback. */
final class MediaProbe {
    enum Kind { HLS, DASH, MP4, M3U, AUDIO, WEBM, HTML, JSON, UNKNOWN }
    static Kind detect(String type, byte[] bytes) {
        String mime=type==null?"":type.toLowerCase(Locale.ROOT);
        String body=new String(bytes,StandardCharsets.UTF_8).replace("\uFEFF","").trim();
        if(body.startsWith("#EXTM3U")) {
            return body.contains("#EXT-X-")?Kind.HLS:Kind.M3U;
        }
        if(body.matches("(?s).*<(?:(?:\\w+):)?MPD(?:\\s|>).*"))return Kind.DASH;
        if(body.matches("(?is)^(?:<!doctype html|<html|<head|<body).*")||mime.contains("text/html"))return Kind.HTML;
        if(body.startsWith("[")||body.startsWith("{")||mime.contains("application/json"))return Kind.JSON;
        if(bytes.length>=8&&bytes[4]=='f'&&bytes[5]=='t'&&bytes[6]=='y'&&bytes[7]=='p')return Kind.MP4;
        if(mime.contains("dash+xml"))return Kind.DASH;
        if(mime.contains("mpegurl"))return Kind.UNKNOWN; // playlist needs inspection
        if(mime.contains("video/mp4"))return Kind.MP4;
        if(mime.contains("webm"))return Kind.WEBM;
        if(mime.startsWith("audio/"))return Kind.AUDIO;
        return Kind.UNKNOWN;
    }
    /** Inspect only the returned manifest, not keys, segments or access controls. */
    static String manifestInfo(Kind kind, byte[] bytes) {
        String body=new String(bytes,StandardCharsets.UTF_8).replace("\uFEFF","");
        if(kind==Kind.HLS) {
            int variants=0, audio=0, subs=0;
            boolean segments=false, ended=false, protectedMedia=false;
            for(String line:body.split("\\r?\\n")) {
                line=line.trim();
                if(line.startsWith("#EXT-X-STREAM-INF:"))variants++;
                if(line.startsWith("#EXT-X-MEDIA:")) {
                    if(line.matches(".*(?:[:,])TYPE=AUDIO(?:,|$).*"))audio++;
                    if(line.matches(".*(?:[:,])TYPE=SUBTITLES(?:,|$).*"))subs++;
                }
                if(line.startsWith("#EXTINF:")||line.startsWith("#EXT-X-PART:"))segments=true;
                if(line.equals("#EXT-X-ENDLIST"))ended=true;
                if(line.startsWith("#EXT-X-KEY:")||line.startsWith("#EXT-X-SESSION-KEY:")) {
                    if(!line.matches(".*(?:[:,])METHOD=NONE(?:,|$).*"))protectedMedia=true;
                }
            }
            String info=variants>0?"HLS maestro · "+variants+" variantes · "+audio+" pistas de audio declaradas · "+subs+" de subtítulos":segments?(ended?"HLS multimedia · lista finalizada":"HLS multimedia · lista abierta"):"HLS · manifiesto parcial o sin segmentos declarados";
            return info+(protectedMedia?" · cifrado declarado":"");
        }
        if(kind==Kind.DASH) {
            String info=body.matches("(?is).*<(?:(?:\\w+):)?MPD\\b[^>]*\\btype\\s*=\\s*['\"]dynamic['\"].*")?"DASH dinámico":body.matches("(?is).*<(?:(?:\\w+):)?MPD\\b[^>]*\\btype\\s*=\\s*['\"]static['\"].*")?"DASH estático":"DASH · tipo no confirmado";
            if(body.matches("(?s).*<(?:(?:\\w+):)?ContentProtection(?:\\s|/|>).*"))info+=" · protección declarada";
            return info;
        }
        return "";
    }
    static String mime(Kind kind) {
        switch(kind){case HLS:return "application/x-mpegURL";case DASH:return "application/dash+xml";case MP4:return "video/mp4";case WEBM:return "video/webm";default:return null;}
    }
    static String httpReason(int c){
        if(c==401)return "Autenticación requerida";
        if(c==403)return "Acceso denegado (permiso, región o política del proveedor; causa exacta no confirmada)";
        if(c==451)return "Restricción legal declarada por servidor";
        if(c==429)return "Límite de solicitudes";
        if(c==404||c==410)return "Recurso no encontrado o retirado";
        if(c>=300&&c<400)return "Redirección: no seguida por el diagnóstico";
        if(c>=500)return "Error del servidor";
        return "Respuesta HTTP";
    }
    static final class Result {
        final Kind kind; final int code; final long ms; final String message;
        Result(Kind k,int c,long t,String m){kind=k;code=c;ms=t;message=m;}
        String display(){return (code==0?"":("HTTP "+code+" · "))+kind+" · "+ms+" ms · "+message;}
    }
    static Result inspect(String url){
        long start=System.nanoTime(); HttpURLConnection c=null; int code=0;
        try {
            URI uri=URI.create(url);
            if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null||uri.getUserInfo()!=null)throw new IOException("Solo HTTPS sin credenciales en URL");
            c=(HttpURLConnection)uri.toURL().openConnection();
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(5000);c.setReadTimeout(5000);
            c.setRequestProperty("Range","bytes=0-16383");c.setRequestProperty("Accept-Encoding","identity");
            c.setRequestProperty("User-Agent","UniversalTV/0.4 media diagnostic");
            code=c.getResponseCode();
            if(code<200||code>=300)return result(Kind.UNKNOWN,code,start,httpReason(code));
            byte[] b=new byte[16384];int n=0;
            try(InputStream in=c.getInputStream()){while(n<b.length){int k=in.read(b,n,b.length-n);if(k<=0)break;n+=k;if((System.nanoTime()-start)>8_000_000_000L)break;}}
            byte[] sample=java.util.Arrays.copyOf(b,n);
            Kind kind=detect(c.getContentType(),sample);
            String detail=manifestInfo(kind,sample);
            return result(kind,code,start,(detail.isEmpty()?"":detail+" · ")+"Respuesta inspeccionada; reproducción no verificada");
        } catch(UnknownHostException e){return result(Kind.UNKNOWN,code,start,"DNS: no se pudo resolver el host");}
        catch(SSLException e){return result(Kind.UNKNOWN,code,start,"TLS: conexión segura fallida");}
        catch(SocketTimeoutException e){return result(Kind.UNKNOWN,code,start,"Tiempo de conexión/lectura agotado");}
        catch(Exception e){return result(Kind.UNKNOWN,code,start,e.getClass().getSimpleName());}
        finally{if(c!=null)c.disconnect();}
    }
    private static Result result(Kind k,int code,long start,String m){return new Result(k,code,(System.nanoTime()-start)/1_000_000L,m);}
}
