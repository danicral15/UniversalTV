package com.universaltv.app;

import java.util.*;
import org.json.*;

/** Native TMDB discovery using official endpoints. Metadata only. */
final class TmdbExplore {
    private static final String BASE="https://api.themoviedb.org/3/";
    private static String kind(String category){
        if("movies".equals(category))return "movie";
        if("series".equals(category))return "tv";
        throw new IllegalArgumentException("Categoría no admitida");
    }
    private static String auth(String key)throws Exception{
        if(key==null||key.trim().isEmpty())throw new IllegalArgumentException("Clave requerida");
        return "api_key="+ProviderEngine.enc(key)+"&language=es-ES";
    }
    static String genreUrl(String category,String key)throws Exception{
        return BASE+"genre/"+kind(category)+"/list?"+auth(key);
    }
    static String url(String category,String mode,int genre,int page,String key)throws Exception{
        String k=kind(category),path,extra="";
        if(page<1||page>500)throw new IllegalArgumentException("Página fuera de rango");
        switch(mode){
            case "day":case "week":path="trending/"+k+"/"+mode;break;
            case "current":path=k+("movie".equals(k)?"/now_playing":"/on_the_air");break;
            case "upcoming":path=k+("movie".equals(k)?"/upcoming":"/airing_today");break;
            case "top":path=k+"/top_rated";break;
            case "genre":if(genre<=0)throw new IllegalArgumentException("Género inválido");path="discover/"+k;extra="&with_genres="+genre+"&sort_by=popularity.desc";break;
            default:throw new IllegalArgumentException("Modo no admitido");
        }
        return BASE+path+"?"+auth(key)+"&page="+page+"&include_adult=false"+("movie".equals(k)?"&region=CO":"")+extra;
    }
    static final class Genre {
        final int id;final String name;
        Genre(int id,String name){this.id=id;this.name=name;}
    }
    static List<Genre> genres(String raw)throws Exception{
        JSONArray a=new JSONObject(raw).getJSONArray("genres");List<Genre> out=new ArrayList<>();
        for(int i=0;i<Math.min(a.length(),100);i++){
            JSONObject o=a.optJSONObject(i);if(o==null)continue;int id=o.optInt("id");String n=o.optString("name").trim();
            if(id>0&&!n.isEmpty())out.add(new Genre(id,n));
        }
        return out;
    }
    static final class Page {
        final List<Catalog.Entry> rows;final List<String> ratings;final int totalPages;
        Page(List<Catalog.Entry> rows,List<String> ratings,int totalPages){this.rows=rows;this.ratings=ratings;this.totalPages=totalPages;}
    }
    static Page parse(String category,String raw)throws Exception{
        String k=kind(category);JSONObject root=new JSONObject(raw);JSONArray results=root.getJSONArray("results");
        List<Catalog.Entry> entries=new ArrayList<>();List<String> ratings=new ArrayList<>();Set<String> ids=new HashSet<>();
        for(int i=0;i<Math.min(results.length(),100);i++){
            JSONObject o=results.optJSONObject(i);if(o==null||o.optBoolean("adult",false))continue;
            String id=ProviderEngine.value(o,"id");if(!id.matches("[0-9]+")||!ids.add(id))continue;
            String title=ProviderEngine.value(o,k.equals("movie")?"title":"name").trim();if(title.isEmpty())continue;
            String poster=ProviderEngine.value(o,"poster_path");String date=ProviderEngine.value(o,k.equals("movie")?"release_date":"first_air_date");
            double vote=o.optDouble("vote_average",-1);int count=o.optInt("vote_count",0);
            String rating=vote>=0&&vote<=10&&count>0?String.format(Locale.US,"%.1f/10",vote):"Sin calificación";
            String desc="TMDB: "+rating+(count>0?" ("+count+" votos)":"")+"\n"+ProviderEngine.value(o,"overview");
            entries.add(ProviderEngine.meta(title,category,desc,"tmdb:"+k+":"+id,poster.startsWith("/")?"https://image.tmdb.org/t/p/w342"+poster:"",ProviderEngine.year(date),ProviderEngine.value(o,k.equals("movie")?"original_title":"original_name"),"TMDB · This product uses the TMDB API but is not endorsed or certified by TMDB."));
            ratings.add(rating);
        }
        return new Page(entries,ratings,Math.max(1,Math.min(500,root.optInt("total_pages",1))));
    }
}
