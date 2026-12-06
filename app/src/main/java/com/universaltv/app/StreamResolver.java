package com.universaltv.app;
import org.json.*;
import java.net.URI;
import java.util.*;
import java.util.concurrent.*;

/** Declarative resolution. IDs, not title guesses, select playable content. */
final class StreamResolver {
    interface Loader { String get(String url) throws Exception; }
    static final class Candidate {
        final String url, provider, label; final int height, language;
        Candidate(String u,String p,String l){url=u;provider=p;label=l;String s=Catalog.normalize(l);
            java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?<!\\d)(2160|1080|720|480|360)p(?!\\d)").matcher(s);height=m.find()?Integer.parseInt(m.group(1)):0;
            language=s.matches("(?s).*\\b(latino|latam|es-mx|es-419)\\b.*")?2:s.matches("(?s).*\\b(espanol|spanish|castellano)\\b.*")?1:0;}
    }
    static final class Addon {
        final String base,name; final JSONObject manifest;
        Addon(String url,String raw)throws Exception{
            if(!Catalog.valid(url)||!URI.create(url).getPath().endsWith("/manifest.json")||URI.create(url).getQuery()!=null||URI.create(url).getFragment()!=null)throw new IllegalArgumentException("Manifiesto HTTPS sin parámetros");
            manifest=new JSONObject(raw);name=manifest.getString("name");manifest.getString("id");manifest.getString("version");
            if(manifest.optJSONArray("resources")==null||(!hasStream(manifest.optJSONArray("resources"))&&manifest.optJSONArray("catalogs")==null))throw new IllegalArgumentException("Sin recursos multimedia compatibles");
            if(manifest.optJSONObject("behaviorHints")!=null&&manifest.getJSONObject("behaviorHints").optBoolean("configurationRequired"))throw new IllegalArgumentException("Proveedor requiere configuración oficial previa");
            base=url.substring(0,url.length()-"manifest.json".length());
        }
        static boolean hasStream(JSONArray a){for(int i=0;i<a.length();i++){Object x=a.opt(i);if("stream".equals(x)||(x instanceof JSONObject&&"stream".equals(((JSONObject)x).optString("name"))))return true;}return false;}
        static boolean contains(JSONArray a,String val,boolean prefix){if(a==null)return true;for(int i=0;i<a.length();i++){String s=a.optString(i);if(!s.isEmpty()&&(prefix?val.startsWith(s):val.equals(s)))return true;}return false;}
        boolean supports(String type,String id){return supportsResource("stream",type,id);}
        boolean supportsResource(String resource,String type,String id){
            JSONArray a=manifest.optJSONArray("resources");for(int i=0;i<a.length();i++){Object x=a.opt(i);JSONObject r=x instanceof JSONObject?(JSONObject)x:null;if(!resource.equals(x)&&(r==null||!resource.equals(r.optString("name"))))continue;
                JSONArray types=r==null?null:r.optJSONArray("types"),prefix=r==null?null:r.optJSONArray("idPrefixes");
                if(contains(types==null?manifest.optJSONArray("types"):types,type,false)&&contains(prefix==null?manifest.optJSONArray("idPrefixes"):prefix,id,true))return true;
            }return false;
        }
        List<Candidate> streams(String type,String id,Loader l)throws Exception{
            if(!safeId(id)||!supports(type,id))return Collections.emptyList();
            return parseStreams(l.get(base+"stream/"+type+"/"+id+".json"),name);
        }
    }
    static boolean safeId(String id){return id!=null&&id.matches("[A-Za-z0-9_-]+(?::[A-Za-z0-9_-]+)*")&&id.length()<=150;}
    static List<Candidate> parseStreams(String raw,String provider)throws Exception{
        List<Candidate> out=new ArrayList<>();JSONArray a=new JSONObject(raw).optJSONArray("streams");if(a==null)return out;
        for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;String u=o.optString("url");JSONObject hints=o.optJSONObject("behaviorHints");
            if(!Catalog.valid(u)||o.has("infoHash")||o.has("ytId")||o.has("externalUrl")||o.has("drm")||(hints!=null&&(hints.has("proxyHeaders")||hints.optBoolean("notWebReady"))))continue;
            out.add(new Candidate(u,provider,o.optString("name")+" "+o.optString("title")+" "+o.optString("description")));
        }return out;
    }
    static String streamId(Catalog.Entry e){
        String id=e.id();if(id.matches("imdb:tt[0-9]+(?::[0-9]+:[0-9]+)?"))return id.substring(5);
        if(id.matches("tt[0-9]+(?::[0-9]+:[0-9]+)?"))return id;
        return "";
    }
    static String type(Catalog.Entry e,String id){
        if(e.category.equals("movies")&&id.matches("tt[0-9]+"))return "movie";
        if(e.category.equals("series")&&id.matches("tt[0-9]+:[0-9]+:[0-9]+"))return "series";
        return ""; // do not request whole series or guess episode identity
    }
    static boolean matches(Catalog.Entry a,Catalog.Entry b){
        return a.category.equals(b.category)&&a.id().equals(b.id())&&
            (a.year.isEmpty()||b.year.isEmpty()||a.year.equals(b.year));
    }
    static List<Candidate> local(Catalog.Entry e,Collection<Catalog.Entry> entries){
        List<Candidate> out=new ArrayList<>();
        for(Catalog.Entry x:entries)if(matches(e,x)&&x.type.equals("media"))for(String u:x.urls)if(Catalog.validMedia(u))out.add(new Candidate(u,"Catálogo", ""));
        return out;
    }
    static List<Candidate> rank(Collection<Candidate> input,Map<String,Integer> failures,int maxHeight,boolean spanish){
        Map<String,Candidate> unique=new LinkedHashMap<>();for(Candidate c:input)unique.putIfAbsent(c.url,c);
        List<Candidate> out=new ArrayList<>(unique.values());out.sort(Comparator.comparingInt((Candidate c)->failures.getOrDefault(c.url,0))
            .thenComparingInt(c->maxHeight>0&&c.height>maxHeight?1:0)
            .thenComparingInt(c->spanish?-c.language:0)
            .thenComparingInt(c->-c.height));return out;
    }
    static List<Candidate> resolve(Catalog.Entry e,Collection<Catalog.Entry> entries,Collection<String> manifests,String imdb,Loader loader,ExecutorService executor,Map<String,String> status)throws Exception{
        List<Candidate> out=local(e,entries);String id=imdb.isEmpty()?streamId(e):imdb,type=type(e,id);
        if(type.isEmpty()&&!e.id().startsWith("addon:"))return out;
        // Crosswalk authorized identifiers, not title similarity.
        if(!id.isEmpty()&&!type.isEmpty()&&!id.equals(streamId(e))){Catalog.Entry mapped=new Catalog.Entry(e.title,e.category,e.description,e.type,e.urls,"imdb:"+id,e.poster,e.year,e.aliases,e.credit);out.addAll(local(mapped,entries));}
        CompletionService<List<Candidate>> completed=new ExecutorCompletionService<>(executor);List<Future<List<Candidate>>> jobs=new ArrayList<>();
        for(String url:manifests)jobs.add(completed.submit(()->{try{Addon a=new Addon(url,loader.get(url));String t=type,raw=id;if(e.id().startsWith("addon:")){if(!AddonCatalog.owns(e,url))return Collections.emptyList();t=AddonCatalog.rawType(e,url);raw=AddonCatalog.rawId(e,url);}if(t.isEmpty()||raw.isEmpty())return Collections.emptyList();List<Candidate> c=a.streams(t,raw,loader);status.put(url,"Consulta stream · "+c.size()+" candidatos (no verificados)");return c;}catch(Exception ex){status.put(url,"Error stream · "+ex.getClass().getSimpleName());return Collections.emptyList();}}));
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(18);
        try{
            for(int i=0;i<jobs.size();i++){long remaining=end-System.nanoTime();if(remaining<=0)break;
                Future<List<Candidate>> f=completed.poll(remaining,TimeUnit.NANOSECONDS);if(f==null)break;
                try{out.addAll(f.get());}catch(ExecutionException|CancellationException ignored){}
            }
        }catch(InterruptedException ex){Thread.currentThread().interrupt();}
        finally{for(Future<List<Candidate>> f:jobs)if(!f.isDone())f.cancel(true);}

        return out;
    }
}
