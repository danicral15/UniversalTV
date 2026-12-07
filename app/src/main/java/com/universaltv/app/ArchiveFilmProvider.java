package com.universaltv.app;

import java.net.URI;
import java.util.*;
import org.json.*;

/** Native Archive item metadata adapter. Does not infer rights from age or collection. */
final class ArchiveFilmProvider {
    static String license(String raw){
        try{
            URI u=URI.create(raw);
            if(!"creativecommons.org".equalsIgnoreCase(u.getHost())||u.getUserInfo()!=null||u.getQuery()!=null||u.getFragment()!=null||!("https".equalsIgnoreCase(u.getScheme())||"http".equalsIgnoreCase(u.getScheme())))return "";
            String path=u.getPath();
            if(path.matches("/(?:licenses/(?:by|by-sa)/(?:2\\.0|2\\.5|3\\.0|4\\.0)|publicdomain/zero/1\\.0)/?"))return "https://creativecommons.org"+(path.endsWith("/")?path:path+"/");
        }catch(Exception ignored){}
        return "";
    }
    static boolean restricted(JSONObject o,String field){
        String s=o.optString(field,"").trim();return !s.isEmpty()&&!"false".equalsIgnoreCase(s)&&!"0".equals(s);
    }
    static boolean videoName(String name){return name.matches("[A-Za-z0-9_. -]{1,200}")&&(name.toLowerCase(Locale.ROOT).endsWith(".mp4")||name.toLowerCase(Locale.ROOT).endsWith(".webm"));}
    static boolean spanish(String raw)throws Exception{
        JSONObject meta=new JSONObject(raw).optJSONObject("metadata");if(meta==null)return false;
        Object lang=meta.opt("language");JSONArray arr=lang instanceof JSONArray?(JSONArray)lang:new JSONArray().put(lang);
        for(int i=0;i<arr.length();i++){String x=arr.optString(i).trim().toLowerCase(Locale.ROOT);if(Arrays.asList("spa","es","esp","spanish","español","castellano","es-es","es-mx","es-419").contains(x))return true;}return false;
    }
    static boolean adult(JSONObject meta){
        for(String field:Arrays.asList("subject","title","description","collection")){String x=meta.optString(field,"").toLowerCase(Locale.ROOT);if(x.matches("(?s).*\\b(pornography|pornographic|pornografía|xxx|adult film|adult video)\\b.*"))return true;}
        return restricted(meta,"adult")||restricted(meta,"adult_content");
    }
    static List<Catalog.Entry> discover(String identifier,String raw)throws Exception{
        JSONObject root=new JSONObject(raw),meta=root.optJSONObject("metadata");
        if(meta==null||!identifier.equals(meta.optString("identifier")))return Collections.emptyList();
        String title=meta.optString("title").trim();
        if(title.isEmpty()||title.length()>300)return Collections.emptyList();
        JSONArray files=root.optJSONArray("files");if(files==null)return Collections.emptyList();
        JSONObject best=null;long bestSize=0;
        for(int i=0;i<Math.min(files.length(),1000);i++){
            JSONObject f=files.optJSONObject(i);if(f==null)continue;
            String name=f.optString("name");long size=f.optLong("size",0);
            if(!videoName(name)||restricted(f,"private")||size<=0)continue;
            // Prefer substantial files over preview clips; keep bounded resolution/size heuristics.
            if(size>bestSize){best=f;bestSize=size;}
        }
        if(best==null)return Collections.emptyList();
        return parse(new JSONObject().put("identifier",identifier).put("file",best.getString("name")).put("title",title),raw);
    }
    static List<Catalog.Entry> parse(JSONObject p,String raw)throws Exception{
        JSONObject root=new JSONObject(raw),meta=root.optJSONObject("metadata");
        if(meta==null)return Collections.emptyList();
        String id=p.getString("identifier"),file=p.getString("file");
        if(!id.matches("[A-Za-z0-9_.-]{1,150}")||!videoName(file))return Collections.emptyList();
        if(!id.equals(meta.optString("identifier"))||!"movies".equals(meta.optString("mediatype"))||adult(meta)||restricted(meta,"access-restricted-item")||restricted(meta,"is_dark")||restricted(root,"is_dark"))return Collections.emptyList();
        String rights=license(meta.optString("licenseurl"));
        String creator=ProviderEngine.clean(meta.optString("creator"));
        if(rights.isEmpty()||(!rights.contains("/zero/")&&creator.trim().isEmpty()))return Collections.emptyList();
        JSONArray files=root.optJSONArray("files");
        if(files==null)return Collections.emptyList();
        for(int i=0;i<files.length();i++){
            JSONObject f=files.optJSONObject(i);
            if(f==null||!file.equals(f.optString("name"))||restricted(f,"private")||f.optLong("size",0)<=0)continue;
            String url="https://archive.org/download/"+id+"/"+new URI(null,null,"/"+file,null).getRawPath().substring(1);
            String title=p.getString("title");
            return Collections.singletonList(new Catalog.Entry(title,"movies",ProviderEngine.clean(meta.optString("description")),"media",Collections.singletonList(url),"archive:"+id,"https://archive.org/services/img/"+id,ProviderEngine.year(meta.optString("date")),meta.optString("language"),"Internet Archive · "+creator+" · "+rights+" · https://archive.org/details/"+id+" · licencia declarada por el registro"));
        }
        return Collections.emptyList();
    }
}
