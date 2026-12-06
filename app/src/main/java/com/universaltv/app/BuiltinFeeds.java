package com.universaltv.app;
import org.json.*;
import java.net.URI;
import java.util.*;
final class BuiltinFeeds {
    static String tags(JSONArray a,String prefix){StringBuilder b=new StringBuilder();if(a!=null)for(int i=0;i<a.length();i++)b.append(' ').append(prefix).append(a.optString(i).replace(" ","_"));return b.toString();}
    static boolean host(String url,String expected){try{return expected.equalsIgnoreCase(URI.create(url).getHost());}catch(Exception e){return false;}}
    static List<Catalog.Entry> legal(String raw)throws Exception{
        JSONArray a=new JSONObject(raw).getJSONArray("items");List<Catalog.Entry> out=new ArrayList<>();
        for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;String kind=o.optString("kind"),src=o.optString("source"),license=o.optString("license"),url=o.optString("url"),title=o.optString("title"),id=o.optString("id"),page=o.optString("page");JSONObject legal=o.optJSONObject("legal");
            if(legal==null||id.isEmpty()||title.isEmpty()||!Catalog.valid(url)||!Catalog.valid(page))continue;
            String basis=legal.optString("basis"),cat;boolean allow=false;
            if(kind.equals("live")){cat="tv";allow=basis.equals("permission");}else if(kind.equals("movie")||kind.equals("series")){cat=kind.equals("movie")?"movies":"series";boolean cc=license.matches("(?i)CC(?:0| BY(?:-SA)?)(?: [0-9.]+)?");allow=cc&&((src.equals("blender")&&basis.equals("source:blender")&&host(url,"archive.org"))||(src.equals("wikimedia-commons")&&basis.equals("source:wikimedia-commons")&&host(url,"upload.wikimedia.org")));}else continue;
            if(!allow)continue;String imdb=o.optString("imdb"),tmdb=o.optString("tmdb"),year=o.optString("year"),key="biskyt:"+id;
            if(cat.equals("movies")&&imdb.matches("tt[0-9]+"))key="imdb:"+imdb;else if(cat.equals("movies")&&tmdb.matches("[0-9]+"))key="tmdb:movie:"+tmdb;else if(cat.equals("tv"))key="tv|tvg:"+id;
            String aliases=tags(o.optJSONArray("languages"),"lang:")+tags(o.optJSONArray("countries"),"country:")+" group:"+o.optString("group").replace(" ","_")+(tmdb.matches("[0-9]+")?" tmdb-id:"+tmdb:"");
            out.add(new Catalog.Entry(title,cat,o.optString("description"),"media",Collections.singletonList(url),key,o.optString("logo"),year,aliases,o.optString("attribution")+" · "+license+" · "+page+" · LegalFreeIPTVPlaylist · "+basis));
        }return out;
    }
    static String approvedPlaylist(String raw,boolean vod){
        StringBuilder out=new StringBuilder("#EXTM3U\n");String header="";
        for(String line:raw.split("\\r?\\n")){String s=line.trim();if(s.startsWith("#EXTINF:")){header=s;continue;}if(s.isEmpty()||s.startsWith("#"))continue;
            if(!header.isEmpty()&&Catalog.valid(s)){String tier=Catalog.attribute(header,"x-tier"),lic=Catalog.attribute(header,"x-licence");boolean ok=vod?host(s,"archive.org")&&lic.matches("(?i)(https://creativecommons\\.org/(?:licenses/by(?:-sa)?/[0-9.]+|publicdomain/zero/1\\.0)/?|CC(?:0| BY(?:-SA)?)(?: [0-9.]+)?)"):tier.equals("official");if(ok)out.append(header).append('\n').append(s).append('\n');}
            header="";
        }return out.toString();
    }
    static List<Catalog.Entry> parse(JSONObject p,String raw)throws Exception{
        String type=p.getString("type");if(type.equals("commons-open-cinema"))return ProviderEngine.commons(raw,"movies");if(type.equals("archive-licensed-film"))return ArchiveFilmProvider.parse(p,raw);if(type.equals("legal-json")){List<Catalog.Entry> out=legal(raw);JSONArray categories=p.getJSONArray("categories");Set<String> allowed=new HashSet<>();for(int i=0;i<categories.length();i++)allowed.add(categories.getString(i));out.removeIf(e->!allowed.contains(e.category));return out;}if(type.equals("channel-directory"))return ChannelDirectory.parse(p,raw);
        if(type.equals("radio-directory")){JSONArray a=new JSONArray(raw);List<Catalog.Entry> out=new ArrayList<>();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;String id=o.optString("stationuuid"),name=o.optString("name");if(id.isEmpty()||name.isEmpty())continue;out.add(new Catalog.Entry(name,"radio",o.optString("tags"),"metadata",Collections.emptyList(),"radio:"+id,o.optString("favicon"),"","country:"+o.optString("countrycode")+" lang:"+o.optString("language"),"Radio Browser · directorio, no autorización de reproducción"));}return out;}
        if(type.equals("nexonic-official")||type.equals("nexonic-vod"))raw=approvedPlaylist(raw,type.equals("nexonic-vod"));
        if(type.equals("m3u")||type.equals("nexonic-official")||type.equals("nexonic-vod")){List<Catalog.Entry> out=new ArrayList<>();for(Catalog.Entry e:Catalog.parseM3u(raw,p.getJSONArray("categories").getString(0),p.getString("url")))out.add(new Catalog.Entry(e.title,e.category,e.description,e.type,e.urls,e.key,e.poster,e.year,e.aliases+" "+tags(p.optJSONArray("countries"),"country:")+tags(p.optJSONArray("languages"),"lang:"),p.getString("name")+" · "+p.getString("terms")+" · disponibilidad y derechos sujetos al emisor"));return out;}
        return Collections.emptyList();
    }
}
