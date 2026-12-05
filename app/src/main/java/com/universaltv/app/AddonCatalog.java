package com.universaltv.app;
import org.json.*;
import java.net.URI;
import java.util.*;
import java.util.concurrent.*;

/** Stremio HTTP data protocol, no downloaded executable code. */
final class AddonCatalog {
    static final String[] PLATFORM_IDS={"netflix","prime","disney","max","apple","paramount","crunchyroll","hulu","peacock","mubi","mgm"};
    static final String[] PLATFORM_NAMES={"Netflix","Prime Video","Disney+","HBO Max","Apple TV+","Paramount+","Crunchyroll","Hulu","Peacock","MUBI","MGM+"};
    static String platformLabel(String id){for(int i=0;i<PLATFORM_IDS.length;i++)if(PLATFORM_IDS[i].equals(id))return PLATFORM_NAMES[i];return id;}
    static String platform(JSONObject c){String n=Catalog.normalize(c.optString("name")).replaceAll("[^a-z0-9]","");String id=c.optString("id").toLowerCase(Locale.ROOT);String[] codes={"nfx","amp","dnp","hbm","atp"};String[] mapped={"netflix","prime","disney","max","apple"};for(int i=0;i<codes.length;i++)if(id.equals(codes[i])||id.endsWith("_"+codes[i]))return mapped[i];if(id.endsWith("_prv")||n.contains("primevideo"))return "prime";if(n.contains("netflix"))return "netflix";if(n.contains("disney"))return "disney";if(n.contains("hbomax")||n.equals("max")||n.startsWith("maxpopular")||n.startsWith("maxtendencias")||n.startsWith("maxnuevo"))return "max";if(n.contains("appletv"))return "apple";if(n.contains("paramount"))return "paramount";if(n.contains("crunchyroll"))return "crunchyroll";if(n.contains("hulu"))return "hulu";if(n.contains("peacock"))return "peacock";if(n.contains("mubi"))return "mubi";if(n.contains("mgm"))return "mgm";return "";}
    static boolean searchable(JSONObject c){JSONArray x=c.optJSONArray("extra");if(x!=null)for(int i=0;i<x.length();i++){JSONObject e=x.optJSONObject(i);if(e!=null&&"search".equals(e.optString("name")))return true;}return false;}
    static String category(String type){switch(type){case "movie":return "movies";case "series":return "series";case "anime":return "anime";case "tv":case "channel":return "tv";default:return "";}}
    static String scope(String manifest)throws Exception{return "addon:"+ProviderEngine.hash(manifest)+":";}
    static boolean owns(Catalog.Entry e,String manifest)throws Exception{return e.id().startsWith(scope(manifest));}
    static String rawId(Catalog.Entry e,String manifest)throws Exception{String prefix=scope(manifest);if(!e.id().startsWith(prefix))return "";String s=e.id().substring(prefix.length());int pos=s.indexOf(':');return pos<0?"":s.substring(pos+1);}
    static String rawType(Catalog.Entry e,String manifest)throws Exception{String prefix=scope(manifest);if(!e.id().startsWith(prefix))return "";String s=e.id().substring(prefix.length());int pos=s.indexOf(':');return pos<0?"":s.substring(0,pos);}
    static String id(String manifest,String type,String id)throws Exception{
        if(type.equals("movie")&&id.matches("tt[0-9]+")||type.equals("series")&&id.matches("tt[0-9]+(?::[0-9]+:[0-9]+)?"))return "imdb:"+id;
        return scope(manifest)+type+":"+id;
    }
    static Catalog.Entry preview(JSONObject o,String type,String manifest,String name,boolean episode)throws Exception{
        String raw=o.optString("id"),title=o.optString("name",o.optString("title")),cat=category(type);
        if(!StreamResolver.safeId(raw)||title.isEmpty()||cat.isEmpty())return null;
        String year=o.optString("releaseInfo",o.optString("year"));if(year.matches("[0-9]{4}.*"))year=year.substring(0,4);else year="";
        String aliases=episode?"addon-video":"";
        if(!episode&&type.equals("series"))aliases="addon-series";
        return new Catalog.Entry(title,cat,ProviderEngine.clean(o.optString("description")),"metadata",Collections.emptyList(),id(manifest,type,raw),o.optString("poster",o.optString("thumbnail")),year,aliases,"Catálogo: "+name+" · derechos de integración según el proveedor");
    }
    static List<Catalog.Entry> parse(String json,String type,String url,String name)throws Exception{
        JSONArray a=new JSONObject(json).optJSONArray("metas");List<Catalog.Entry> out=new ArrayList<>();if(a==null)return out;
        for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null||!type.equals(o.optString("type",type)))continue;Catalog.Entry e=preview(o,type,url,name,false);if(e!=null)out.add(e);}return out;
    }
    static String catalogUrl(StreamResolver.Addon a,JSONObject c,String query,int skip)throws Exception{
        String type=c.optString("type"),id=c.optString("id");if(category(type).isEmpty()||!StreamResolver.safeId(id))return null;
        JSONArray extras=c.optJSONArray("extra");boolean search=false,page=false;boolean requiredSearch=false;
        if(extras!=null)for(int i=0;i<extras.length();i++){JSONObject x=extras.optJSONObject(i);if(x==null)continue;String n=x.optString("name");boolean required=x.optBoolean("isRequired");if(n.equals("search")){search=true;requiredSearch=required;}else if(n.equals("skip"))page=true;else if(required)return null;}
        if(requiredSearch&&query.isEmpty()||skip>0&&!page)return null;
        // For catalogs without search, filter locally; don't claim remote search support.
        List<String> args=new ArrayList<>();if(search&&!query.isEmpty())args.add("search="+ProviderEngine.enc(query).replace("+","%20"));if(page&&skip>0)args.add("skip="+skip);
        return a.base+"catalog/"+type+"/"+id+(args.isEmpty()?"":"/"+String.join("&",args))+".json";
    }
    static List<Catalog.Entry> queryOne(String manifest,String section,String term,boolean more,Map<String,Integer> offsets,StreamResolver.Loader loader)throws Exception{
        StreamResolver.Addon a=new StreamResolver.Addon(manifest,loader.get(manifest));List<Catalog.Entry> out=new ArrayList<>();JSONArray catalogs=a.manifest.optJSONArray("catalogs");if(catalogs==null)return out;
        for(int i=0;i<catalogs.length();i++){JSONObject c=catalogs.optJSONObject(i);if(c==null)continue;String type=c.optString("type");String platform=platform(c);if(section.startsWith("platform:")){if(!section.equals("platform:"+platform))continue;}else if(!section.equals("all")&&!section.equals(category(type)))continue;if(!term.isEmpty()&&!section.startsWith("platform:")&&!searchable(c))continue;String k=manifest+"|"+type+"|"+c.optString("id");int skip=more?offsets.getOrDefault(k,0):0;if(skip<0||(more&&skip==0))continue;String u=catalogUrl(a,c,term,skip);if(u==null){offsets.put(k,-1);continue;}
            try{String body=loader.get(u);List<Catalog.Entry> items=parse(body,type,manifest,a.name);JSONArray raw=new JSONObject(body).optJSONArray("metas");int count=raw==null?0:raw.length();offsets.put(k,count==0?-1:skip+count);for(Catalog.Entry e:items){if(platform.isEmpty())out.add(e);else out.add(new Catalog.Entry(e.title,e.category,e.description,e.type,e.urls,e.key,e.poster,e.year,e.aliases+" platform:"+platform,e.credit+" · "+c.optString("name")));}}catch(Exception ignored){/* a failed catalog does not disable other catalogs */}}
        return Catalog.combine(out);
    }
    static List<Catalog.Entry> query(Collection<String> manifests,String section,String term,boolean more,Map<String,Integer> offsets,StreamResolver.Loader loader,ExecutorService pool,Map<String,String> status){
        List<Future<List<Catalog.Entry>>> jobs=new ArrayList<>();
        for(String u:manifests)jobs.add(pool.submit(()->{try{List<Catalog.Entry> result=queryOne(u,section,term,more,offsets,loader);status.put(u,"Catálogo consultado · "+result.size()+" fichas");return result;}catch(Exception e){status.put(u,"Catálogo: "+e.getClass().getSimpleName());return Collections.emptyList();}}));
        List<Catalog.Entry> out=new ArrayList<>();long until=System.nanoTime()+TimeUnit.SECONDS.toNanos(30);
        for(Future<List<Catalog.Entry>> f:jobs)try{out.addAll(f.get(Math.max(1,until-System.nanoTime()),TimeUnit.NANOSECONDS));}catch(Exception e){f.cancel(true);}
        return Catalog.combine(out);
    }
    static boolean canEpisodes(Catalog.Entry e){return e.category.equals("series")&&Arrays.asList(e.aliases.split("\\s+")).contains("addon-series");}
    static List<Catalog.Entry> episodes(Catalog.Entry e,Collection<String> manifests,StreamResolver.Loader loader)throws Exception{
        List<Catalog.Entry> out=new ArrayList<>();
        for(String u:manifests){try{String raw=owns(e,u)?rawId(e,u):StreamResolver.streamId(e);if(raw.isEmpty()||!StreamResolver.safeId(raw))continue;
            StreamResolver.Addon a=new StreamResolver.Addon(u,loader.get(u));if(!a.supportsResource("meta","series",raw))continue;JSONObject m=new JSONObject(loader.get(a.base+"meta/series/"+raw+".json")).optJSONObject("meta");if(m==null||!raw.equals(m.optString("id")))continue;JSONArray videos=m.optJSONArray("videos");if(videos==null)continue;
            for(int i=0;i<videos.length();i++){JSONObject v=videos.optJSONObject(i);if(v==null)continue;Catalog.Entry item=preview(v,"series",u,a.name,true);if(item!=null){JSONArray streams=v.optJSONArray("streams");if(streams!=null){List<String> urls=new ArrayList<>();for(StreamResolver.Candidate c:StreamResolver.parseStreams(new JSONObject().put("streams",streams).toString(),a.name))urls.add(c.url);if(!urls.isEmpty())item=new Catalog.Entry(item.title,item.category,item.description,"media",urls,item.key,item.poster,item.year,item.aliases,item.credit);}out.add(item);}}
        }catch(Exception ignored){}}
        return Catalog.combine(out);
    }
}
