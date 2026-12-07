package com.universaltv.app;

import java.net.URI;
import java.io.IOException;
import java.util.*;
import org.json.JSONObject;

/** Discovers only explicit UniversalTV declarative manifests at known repository paths. */
final class GithubProvider {
    static final class Found{
        final String url;final List<Catalog.Entry> entries;
        Found(String url,List<Catalog.Entry> entries){this.url=url;this.entries=entries;}
    }
    /** Convert an explicit GitHub file link to its raw data URL. Never fetch executable files. */
    static String rawDataFile(String input)throws IOException{
        if(!Catalog.valid(input))throw new IOException("URL HTTPS de GitHub requerida");
        URI uri=URI.create(input);
        if(!"github.com".equalsIgnoreCase(uri.getHost())||(uri.getPort()!=-1&&uri.getPort()!=443)
            ||uri.getRawQuery()!=null||uri.getRawFragment()!=null)throw new IOException("Enlace GitHub inválido");
        String path=uri.getRawPath();
        if(path==null||!path.matches("/[A-Za-z0-9-]{1,39}/[A-Za-z0-9_.-]{1,100}/blob/[A-Za-z0-9_.-]+(/[A-Za-z0-9_.-]+)+"))
            throw new IOException("Usa un enlace blob de GitHub con referencia simple (sin barras ni espacios)");
        String[] parts=path.substring(1).split("/");
        for(String part:parts)if(part.equals(".")||part.equals(".."))throw new IOException("Ruta GitHub inválida");
        if(!parts[parts.length-1].toLowerCase(Locale.ROOT).matches(".+\\.(m3u|m3u8|json)"))
            throw new IOException("Solo archivos declarativos JSON, M3U o M3U8; no scripts");
        return "https://raw.githubusercontent.com/"+parts[0]+"/"+parts[1]+"/"+String.join("/",Arrays.copyOfRange(parts,3,parts.length));
    }
    static String prefix(String input)throws IOException{
        if(!Catalog.valid(input))throw new IOException("Se requiere enlace HTTPS de GitHub");
        URI uri=URI.create(input);
        if(!"github.com".equalsIgnoreCase(uri.getHost())||(uri.getPort()!=-1&&uri.getPort()!=443)||uri.getQuery()!=null||uri.getFragment()!=null)throw new IOException("Introduce la raíz de un repositorio público de GitHub");
        String path=uri.getRawPath();
        if(path==null||!path.matches("/[A-Za-z0-9-]{1,39}/[A-Za-z0-9_.-]{1,100}/?"))throw new IOException("Formato: github.com/usuario/repositorio");
        if(path.endsWith("/"))path=path.substring(0,path.length()-1);
        if(path.endsWith(".git"))path=path.substring(0,path.length()-4);
        String name=path.substring(path.lastIndexOf('/')+1);
        if(name.isEmpty()||name.equals(".")||name.equals(".."))throw new IOException("Repositorio inválido");
        return "https://raw.githubusercontent.com"+path+"/HEAD/";
    }
    static List<Catalog.Entry> reload(String url,String raw,ProviderEngine.Loader loader)throws Exception{
        URI u=URI.create(url);String path=u.getRawPath();
        if(!Catalog.valid(url)||!"raw.githubusercontent.com".equalsIgnoreCase(u.getHost())||u.getQuery()!=null||u.getFragment()!=null||!path.matches("/[A-Za-z0-9-]{1,39}/[A-Za-z0-9_.-]{1,100}/HEAD/(universaltv|manifest)\\.json"))throw new IOException("Manifiesto GitHub inválido");
        String base=url.substring(0,url.lastIndexOf('/')+1);
        return ProviderEngine.manifest(raw,url,target->{
            if(!target.startsWith(base)||!URI.create(target).normalize().toString().equals(target)||URI.create(target).getRawPath().contains("%"))throw new IOException("El catálogo debe pertenecer al mismo repositorio y referencia HEAD");
            return loader.load(target);
        });
    }
    static Found discover(String input,ProviderEngine.Loader loader)throws Exception{
        String base=prefix(input);
        boolean received=false; int missing=0; Exception failure=null;
        for(String filename:Arrays.asList("universaltv.json","manifest.json")){
            String url=base+filename;String raw;
            try{raw=loader.load(url);received=true;}catch(Exception e){if("HTTP 404".equals(e.getMessage()))missing++;else failure=e;continue;}
            JSONObject obj;
            try{obj=new JSONObject(raw);}catch(Exception e){continue;}
            if(!"UniversalTV".equals(obj.optString("format")))continue;
            List<Catalog.Entry> rows=reload(url,raw,loader);
            if(rows.isEmpty())throw new IOException("El proveedor no contiene fichas compatibles");
            return new Found(url,rows);
        }
        if(failure!=null)throw new IOException("No se pudo completar la consulta de manifiestos",failure);
        if(!received&&missing==2)throw new IOException("No se encontraron los manifiestos requeridos (HTTP 404)");
        throw new IOException("No se encontró un manifiesto UniversalTV compatible");
    }
}
