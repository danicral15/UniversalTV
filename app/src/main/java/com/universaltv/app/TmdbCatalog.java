package com.universaltv.app;

import java.util.*;
import org.json.*;

/** TMDB's official REST catalogue. Does not supply playback URLs. */
final class TmdbCatalog {
    static final String BASE="https://api.themoviedb.org/3/";
    static final String IMAGE="https://image.tmdb.org/t/p/w500";
    static String url(String kind,String query,int page,String key)throws Exception{
        if(!Arrays.asList("movie","tv","multi").contains(kind)||page<1||page>500||key==null||key.trim().isEmpty())throw new IllegalArgumentException("Consulta TMDB inválida");
        String q=query==null?"":query.trim();
        if("multi".equals(kind)&&q.isEmpty())throw new IllegalArgumentException("La búsqueda requiere texto");
        return BASE+(q.isEmpty()?kind+"/popular":"search/"+kind)+"?api_key="+ProviderEngine.enc(key.trim())+"&language=es-ES&include_adult=false&page="+page+(q.isEmpty()?"":"&query="+ProviderEngine.enc(q));
    }
    static String poster(String path){
        return path.matches("/[A-Za-z0-9_.-]+\\.(?i:jpg|jpeg|png|webp)")?IMAGE+path:"";
    }
    static List<Catalog.Entry> parse(String raw,String kind)throws Exception{
        if(!Arrays.asList("movie","tv","multi").contains(kind))throw new IllegalArgumentException("Tipo inválido");
        JSONArray a=new JSONObject(raw).getJSONArray("results");
        List<Catalog.Entry> out=new ArrayList<>();Set<String> seen=new HashSet<>();
        for(int i=0;i<Math.min(a.length(),100);i++){
            JSONObject o=a.optJSONObject(i);if(o==null||o.optBoolean("adult",false))continue;
            String k="multi".equals(kind)?o.optString("media_type"):kind;
            if(!"movie".equals(k)&&!"tv".equals(k))continue;
            String id=ProviderEngine.value(o,"id"),title=ProviderEngine.value(o,k.equals("movie")?"title":"name").trim();
            if(!id.matches("[1-9][0-9]{0,9}")||title.isEmpty())continue;
            String identity="tmdb:"+k+":"+id;if(!seen.add(identity))continue;
            out.add(ProviderEngine.meta(title,k.equals("movie")?"movies":"series",ProviderEngine.value(o,"overview"),identity,poster(ProviderEngine.value(o,"poster_path")),ProviderEngine.year(ProviderEngine.value(o,k.equals("movie")?"release_date":"first_air_date")),ProviderEngine.value(o,k.equals("movie")?"original_title":"original_name"),"TMDB · This product uses the TMDB API but is not endorsed or certified by TMDB."));
        }
        return out;
    }
}
