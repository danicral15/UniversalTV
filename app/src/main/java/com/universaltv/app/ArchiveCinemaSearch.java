package com.universaltv.app;

import java.util.*;
import org.json.*;

/** Search the official Archive API, then verify every selected item independently. */
final class ArchiveCinemaSearch {
    static final int SIZE=6;
    static String url(String term,int page)throws Exception{return url(term,page,false);}
    static String url(String term,int page,boolean spanish)throws Exception{
        if(page<1||page>100)throw new IllegalArgumentException("Página inválida");
        String t=term==null?"":term.replaceAll("[^\\p{L}\\p{N} ]"," ").trim();
        if(t.length()>80)t=t.substring(0,80);
        String q="mediatype:movies AND collection:(feature_films OR animationandcartoons) AND licenseurl:creativecommons.org";
        if(spanish)q+=" AND language:(spa OR Spanish OR esp OR es OR español)";
        q+=" AND NOT (subject:adult OR subject:pornography OR subject:xxx)";
        if(!t.isEmpty())q+=" AND title:\""+t+"\"";
        return "https://archive.org/advancedsearch.php?q="+ProviderEngine.enc(q)+"&fl%5B%5D=identifier&rows="+SIZE+"&page="+page+"&output=json";
    }
    static List<String> ids(String raw)throws Exception{
        JSONArray a=new JSONObject(raw).getJSONObject("response").getJSONArray("docs");
        Set<String> out=new LinkedHashSet<>();
        for(int i=0;i<a.length()&&out.size()<SIZE;i++){
            JSONObject row=a.optJSONObject(i);if(row==null)continue;
            String id=row.optString("identifier");
            if(id.matches("[A-Za-z0-9_.-]{1,150}"))out.add(id);
        }
        return new ArrayList<>(out);
    }
    static List<Catalog.Entry> query(String term,int page,ProviderEngine.Loader loader)throws Exception{return query(term,page,false,loader);}
    static List<Catalog.Entry> query(String term,int page,boolean spanish,ProviderEngine.Loader loader)throws Exception{
        List<Catalog.Entry> out=new ArrayList<>();
        List<String> ids=ids(loader.load(url(term,page,spanish)));
        for(String id:ids){
            if(Thread.currentThread().isInterrupted())break;
            try{String raw=loader.load("https://archive.org/metadata/"+id);if(!spanish||ArchiveFilmProvider.spanish(raw))out.addAll(ArchiveFilmProvider.discover(id,raw));}
            catch(Exception ex){if(ex instanceof InterruptedException){Thread.currentThread().interrupt();break;}}
        }
        return Catalog.combine(out);
    }
}
