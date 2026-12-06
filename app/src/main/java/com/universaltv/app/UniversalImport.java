package com.universaltv.app;
import java.io.IOException;
import java.net.URI;
import java.util.*;
import org.json.*;

/** Central router for the existing authorized data formats; not a code installer. */
final class UniversalImport {
    static final class Found {
        final String kind,url,label; final List<Catalog.Entry> rows;
        Found(String k,String u,String l,List<Catalog.Entry> r){kind=k;url=u;label=l;rows=r;}
    }
    static Found detect(String u,String category,ProviderEngine.Loader loader)throws Exception{
        if(!Catalog.valid(u)||URI.create(u).getFragment()!=null||!Catalog.CATEGORIES.contains(category))throw new IOException("Formato no admitido");
        URI uri=URI.create(u);String host=uri.getHost(),path=uri.getPath().toLowerCase(Locale.ROOT);
        if("github.com".equalsIgnoreCase(host)){
            GithubProvider.Found r=GithubProvider.discover(u,loader);
            return new Found("github-manifest",r.url,host,r.entries);
        }
        if(path.matches(".*\\.(mp4|webm|mpd|mp3|aac|m4a)$")){
            return new Found("direct",u,host,Collections.singletonList(new Catalog.Entry("Fuente · "+host,category,"Enlace multimedia declarado","media",Collections.singletonList(u))));
        }
        String raw=loader.load(u).trim().replace("\uFEFF","");
        if(raw.startsWith("#EXTM3U")){
            if(MediaProbe.detect("",raw.getBytes(java.nio.charset.StandardCharsets.UTF_8))==MediaProbe.Kind.HLS){
                String info=MediaProbe.manifestInfo(MediaProbe.Kind.HLS,raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                return new Found("direct",u,host+" · HLS",Collections.singletonList(new Catalog.Entry("Transmisión HLS · "+host,category,info+" · reproducción no verificada","media",Collections.singletonList(u))));
            }
            return checked(category,u,host,Catalog.parseM3u(raw,category,u));
        }
        if(raw.startsWith("["))return checked(category,u,host,Catalog.parseJson(raw));
        if(raw.startsWith("{")){
            JSONObject obj=new JSONObject(raw);String format=obj.optString("format");
            if("UniversalTV".equals(format))return checked("manifest",u,host,ProviderEngine.manifest(raw,u,loader));
            if("UniversalTV-Extension".equals(format))return new Found("extension",u,host,Collections.emptyList());
            if(path.endsWith("/manifest.json")&&obj.has("resources")){
                StreamResolver.Addon addon=new StreamResolver.Addon(u,raw);
                return new Found("addon",u,addon.name,Collections.emptyList());
            }
        }
        throw new IOException("Se requiere un formato de proveedor compatible");
    }
    private static Found checked(String kind,String u,String label,List<Catalog.Entry> rows)throws IOException{
        if(rows.isEmpty())throw new IOException("Sin fichas compatibles");
        return new Found(kind,u,label,Catalog.combine(rows));
    }
}
