package com.universaltv.app;
import java.io.IOException;
import java.util.*;
import org.json.*;

/** Data-only mapping for authorized HTTPS JSON catalogs; no remote code execution. */
final class JsonApiCatalog {
    private static String path(JSONObject o,String field,boolean required)throws IOException{
        String s=o.optString(field,"");
        if(s.isEmpty()&&!required)return "";
        if(!s.matches("[A-Za-z0-9_-]+(?:\\.[A-Za-z0-9_-]+){0,7}"))throw new IOException("Campo JSON inválido: "+field);
        return s;
    }
    private static Object at(Object node,String path){
        if(path.isEmpty())return null;
        for(String key:path.split("\\.")){if(!(node instanceof JSONObject))return null;node=((JSONObject)node).opt(key);}
        return node;
    }
    private static String str(Object v){return v instanceof String||v instanceof Number?String.valueOf(v).trim():"";}
    private static void add(Set<String> urls,String u){if(Catalog.valid(u))urls.add(u);}
    private static final class Spec{
        final String url,category,array,id,title,media,poster,description,year;
        Spec(String u,String c,String a,JSONObject fields)throws IOException{
            url=u;category=c;array=a;id=path(fields,"id",true);title=path(fields,"title",true);
            media=path(fields,"media",true);poster=path(fields,"poster",false);description=path(fields,"description",false);year=path(fields,"year",false);
        }
    }
    static List<Catalog.Entry> load(JSONObject manifest,String origin,ProviderEngine.Loader loader)throws Exception{
        if(!"UniversalTV".equals(manifest.optString("format"))||manifest.optInt("version")<1||manifest.optString("name").trim().isEmpty()||manifest.optString("rights").trim().isEmpty())throw new IOException("Manifiesto API incompatible o sin declaración de derechos");
        JSONArray cats=manifest.optJSONArray("catalogs");
        if(cats==null||cats.length()<1||cats.length()>12)throw new IOException("Se admiten entre 1 y 12 catálogos");
        List<Spec> specs=new ArrayList<>();
        for(int i=0;i<cats.length();i++){
            JSONObject c=cats.getJSONObject(i);
            String endpoint=ProviderEngine.catalogTarget(origin,c.getString("url")),category=c.getString("category");
            if(!Catalog.CATEGORIES.contains(category))throw new IOException("Categoría inválida");
            specs.add(new Spec(endpoint,category,path(c,"array",false),c.getJSONObject("fields")));
        }
        List<Catalog.Entry> result=new ArrayList<>();int seen=0;
        String scope="jsonapi:"+ProviderEngine.hash(origin)+":";
        for(Spec s:specs){
            Object root=new JSONTokener(loader.load(s.url)).nextValue();
            Object array=s.array.isEmpty()?root:at(root,s.array);
            if(!(array instanceof JSONArray))throw new IOException("El catálogo API no devuelve una lista");
            JSONArray rows=(JSONArray)array;
            if(rows.length()>30000-seen)throw new IOException("Límite de 30.000 fichas por actualización");
            seen+=rows.length();
            for(int i=0;i<rows.length();i++){
                JSONObject row=rows.optJSONObject(i);if(row==null)continue;
                String id=str(at(row,s.id)),title=str(at(row,s.title));
                if(!id.matches("[A-Za-z0-9_.:-]{1,120}")||title.isEmpty())continue;
                Object values=at(row,s.media);Set<String> urls=new LinkedHashSet<>();
                if(values instanceof JSONArray){JSONArray a=(JSONArray)values;for(int j=0;j<Math.min(a.length(),32);j++)add(urls,str(a.opt(j)));}
                else add(urls,str(values));
                String poster=str(at(row,s.poster));
                result.add(new Catalog.Entry(title,s.category,str(at(row,s.description)),urls.isEmpty()?"metadata":"media",new ArrayList<>(urls),scope+s.category+":"+id,Catalog.valid(poster)?poster:"",str(at(row,s.year)),"",manifest.optString("name")+" · "+manifest.optString("rights")));
            }
        }
        return Catalog.combine(result);
    }
}
