package com.universaltv.app;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

/** Data-only adapters; never runs code or resolves protected streams. */
final class ProviderEngine implements AutoCloseable {
    final ExecutorService workers=Executors.newFixedThreadPool(4);
    final File cache;
    final Map<String,String> status=new ConcurrentHashMap<>();
    private final CatalogCircuitBreaker catalogBreaker=new CatalogCircuitBreaker();
    final Map<String,Integer> failures=new ConcurrentHashMap<>();
    final Map<String,Long> lastRequest=new HashMap<>();
    static final long TTL=30*60*1000L;
    ProviderEngine(File dir){cache=new File(dir,"provider-cache");cache.mkdirs();}
    static String enc(String s)throws Exception{return URLEncoder.encode(s,"UTF-8");}
    static String value(JSONObject o,String k){return o==null||o.isNull(k)?"":o.optString(k,"");}
    static String year(String s){return s.length()>=4?s.substring(0,4):s;}
    static String clean(String s){return s.replaceAll("<[^>]*>"," ").replaceAll("\\s+"," ").trim();}
    static String hash(String s)throws Exception{byte[] b=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));StringBuilder h=new StringBuilder();for(byte x:b)h.append(String.format(Locale.ROOT,"%02x",x&255));return h.toString();}
    static String read(InputStream in,int limit)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(o.size()+n>limit)throw new IOException("Respuesta demasiado grande");o.write(b,0,n);}return o.toString("UTF-8");}
    static HttpURLConnection connect(String u)throws IOException{if(!Catalog.valid(u))throw new IOException("URL no válida");HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setConnectTimeout(7000);c.setReadTimeout(9000);c.setInstanceFollowRedirects(false);c.setRequestProperty("User-Agent","UniversalTV/0.3 (metadata client)");return c;}
    String get(String u)throws Exception{
        if(u.startsWith(OpenFilmAddon.BASE))return OpenFilmAddon.response(u);
        File f=new File(cache,hash(u));if(f.isFile()&&System.currentTimeMillis()-f.lastModified()<TTL){try(InputStream in=new FileInputStream(f)){return read(in,4*1024*1024);}}
        String host=URI.create(u).getHost();synchronized(lastRequest){long wait=400-(System.currentTimeMillis()-lastRequest.getOrDefault(host,0L));if(wait>0)Thread.sleep(wait);lastRequest.put(host,System.currentTimeMillis());}
        HttpURLConnection c=connect(u);try{int code=c.getResponseCode();if(code!=200)throw new IOException("HTTP "+code);String raw;try(InputStream in=c.getInputStream()){raw=read(in,4*1024*1024);}try{File[] files=cache.listFiles();if(files!=null&&files.length>=80){Arrays.sort(files,Comparator.comparingLong(File::lastModified));for(int i=0;i<=files.length-80;i++)files[i].delete();}try(FileOutputStream out=new FileOutputStream(f)){out.write(raw.getBytes(StandardCharsets.UTF_8));}}catch(IOException ignored){}return raw;}finally{c.disconnect();}
    }
    static Catalog.Entry meta(String title,String cat,String desc,String id,String poster,String year,String aliases,String credit){return new Catalog.Entry(title,cat,clean(desc),"metadata",Collections.emptyList(),id,poster,year,aliases,credit);}
    static List<Catalog.Entry> jikan(String raw)throws Exception{List<Catalog.Entry> out=new ArrayList<>();JSONArray arr=new JSONObject(raw).getJSONArray("data");for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);if(value(o,"mal_id").isEmpty()||value(o,"title").isEmpty())continue;JSONObject imgs=o.optJSONObject("images");JSONObject jpg=imgs==null?null:imgs.optJSONObject("jpg");String aliases=value(o,"title_english")+" "+value(o,"title_japanese")+" "+value(o,"title_synonyms");out.add(meta(value(o,"title"),"anime",value(o,"status")+" · Episodios: "+value(o,"episodes")+"\n"+value(o,"synopsis"),"mal:"+value(o,"mal_id"),value(jpg,"image_url"),value(o,"year"),aliases,"Jikan / MyAnimeList · metadatos"));}return out;}
    static List<Catalog.Entry> tvmaze(String raw)throws Exception{JSONArray arr=new JSONArray(raw);List<Catalog.Entry> out=new ArrayList<>();for(int i=0;i<Math.min(arr.length(),60);i++){JSONObject o=arr.getJSONObject(i);if(o.optJSONObject("show")!=null)o=o.getJSONObject("show");if(value(o,"name").isEmpty()||value(o,"id").isEmpty())continue;JSONObject ext=o.optJSONObject("externals");String id=value(ext,"imdb");if(id.isEmpty())id="tvmaze:"+value(o,"id");else id="imdb:"+id;out.add(meta(value(o,"name"),"series",value(o,"summary"),id,value(o.optJSONObject("image"),"medium"),year(value(o,"premiered")),"tvmaze-id:"+value(o,"id"),"TVmaze · CC BY-SA · "+value(o,"url")));}return out;}
    static List<Catalog.Entry> tmdb(String raw)throws Exception{JSONArray arr=new JSONObject(raw).getJSONArray("results");List<Catalog.Entry> out=new ArrayList<>();for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);String t=value(o,"title");if(t.isEmpty()||value(o,"id").isEmpty())continue;String p=value(o,"poster_path");out.add(meta(t,"movies",value(o,"overview"),"tmdb:movie:"+value(o,"id"),p.startsWith("/")?"https://image.tmdb.org/t/p/w342"+p:"",year(value(o,"release_date")),value(o,"original_title"),"TMDB · This product uses the TMDB API but is not endorsed or certified by TMDB."));}return out;}
    /** Native metadata-only implementation of the TMDB television catalog. */
    static List<Catalog.Entry> tmdbTv(String raw)throws Exception{
        JSONArray arr=new JSONObject(raw).getJSONArray("results");List<Catalog.Entry> out=new ArrayList<>();
        for(int i=0;i<arr.length();i++){
            JSONObject o=arr.optJSONObject(i);if(o==null)continue;String title=value(o,"name"),id=value(o,"id"),poster=value(o,"poster_path");
            if(title.trim().isEmpty()||!id.matches("[0-9]+")||o.optBoolean("adult",false))continue;
            out.add(meta(title,"series",value(o,"overview"),"tmdb:tv:"+id,poster.startsWith("/")?"https://image.tmdb.org/t/p/w342"+poster:"",year(value(o,"first_air_date")),value(o,"original_name"),"TMDB · metadatos · This product uses the TMDB API but is not endorsed or certified by TMDB."));
        }
        return out;
    }
    static List<Catalog.Entry> sports(String raw)throws Exception{JSONArray a=new JSONObject(raw).optJSONArray("events");List<Catalog.Entry> out=new ArrayList<>();if(a==null)return out;for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);String name=value(o,"strEvent"),id=value(o,"idEvent");if(name.isEmpty()||id.isEmpty())continue;String when=value(o,"strTimestamp");try{SimpleDateFormat in=new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss",Locale.US);in.setTimeZone(TimeZone.getTimeZone("UTC"));SimpleDateFormat fmt=new SimpleDateFormat("dd/MM HH:mm 'Colombia'",Locale.US);fmt.setTimeZone(TimeZone.getTimeZone("America/Bogota"));when=fmt.format(in.parse(when));}catch(Exception e){when="Fecha del proveedor: "+value(o,"dateEvent")+" · hora local no confirmada";}out.add(meta(name,"football",value(o,"strLeague")+" · "+when+" · "+value(o,"strStatus"),"sportsdb:"+id,value(o,"strThumb"),"",value(o,"strHomeTeam")+" "+value(o,"strAwayTeam"),"TheSportsDB · sin derechos de transmisión incluidos"));}return out;}
    static String ext(JSONObject o,String k){return o==null?"":value(o.optJSONObject(k),"value");}
    static List<Catalog.Entry> commons(String raw)throws Exception{return commons(raw,"documentaries");}
    static List<Catalog.Entry> commons(String raw,String category)throws Exception{
        if(!Arrays.asList("movies","documentaries").contains(category))throw new IOException("Categoría Commons no admitida");
        List<Catalog.Entry> out=new ArrayList<>();JSONObject q=new JSONObject(raw).optJSONObject("query");if(q==null)return out;JSONArray pages=q.optJSONArray("pages");if(pages==null)return out;
        for(int i=0;i<pages.length();i++){JSONObject p=pages.getJSONObject(i);JSONArray infos=p.optJSONArray("imageinfo");if(infos==null||infos.length()==0)continue;JSONObject info=infos.getJSONObject(0), m=info.optJSONObject("extmetadata");String url=value(info,"url"),mime=value(info,"mime"),license=ext(m,"LicenseShortName"),licenseUrl=ext(m,"LicenseUrl"),artist=clean(ext(m,"Artist")),page=value(info,"descriptionurl");
            if(!Catalog.valid(url)||!"upload.wikimedia.org".equals(URI.create(url).getHost())||!Catalog.valid(page)||!"commons.wikimedia.org".equals(URI.create(page).getHost())||!(mime.equals("video/webm")||mime.equals("video/mp4")))continue;
            boolean cc=license.matches("CC BY(-SA)? (2\\.0|2\\.5|3\\.0|4\\.0)")&&Catalog.valid(licenseUrl)&&"creativecommons.org".equals(URI.create(licenseUrl).getHost())&&!artist.isEmpty();boolean pd=license.equals("Public domain")||license.equals("CC0");if(!cc&&!pd)continue;
            String title=value(p,"title").replaceFirst("^File:","").replaceFirst("(?i)\\.(webm|mp4)$","");String credit="Wikimedia Commons · "+artist+" · "+license+" · "+licenseUrl+" · "+page+" · sin modificaciones";
            out.add(new Catalog.Entry(title,category,clean(ext(m,"ImageDescription")),"media",Collections.singletonList(url),"commons:"+value(p,"pageid"),value(info,"thumburl"),"","",credit));
        }return out;
    }
    boolean canEpisodes(Catalog.Entry e){return e.id().matches("mal:[0-9]+")||e.id().matches("tvmaze:[0-9]+")||e.aliases.matches("(?s).*tvmaze-id:[0-9]+.*");}
    List<Catalog.Entry> episodes(Catalog.Entry e)throws Exception{
        List<Catalog.Entry> out=new ArrayList<>();boolean anime=e.id().matches("mal:[0-9]+");String id;
        if(anime)id=e.id().substring(4);else if(e.id().matches("tvmaze:[0-9]+"))id=e.id().substring(7);else {java.util.regex.Matcher m=java.util.regex.Pattern.compile("tvmaze-id:([0-9]+)").matcher(e.aliases);if(!m.find())return out;id=m.group(1);}
        if(anime){JSONArray a=new JSONObject(get("https://api.jikan.moe/v4/anime/"+id+"/episodes?page=1")).getJSONArray("data");for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);String n=value(o,"mal_id");if(n.isEmpty())continue;out.add(meta("Episodio "+n+" · "+value(o,"title"),"anime",value(o,"aired"),"mal:"+id+":episode:"+n,"","",value(o,"title_japanese")+" "+value(o,"title_romanji"),"Jikan · primera página · metadatos"));}}
        else {JSONArray a=new JSONArray(get("https://api.tvmaze.com/shows/"+id+"/episodes"));for(int i=0;i<Math.min(a.length(),500);i++){JSONObject o=a.getJSONObject(i);String n=value(o,"id");if(n.isEmpty())continue;out.add(meta("T"+value(o,"season")+" E"+value(o,"number")+" · "+value(o,"name"),"series",value(o,"summary"),"tvmaze:episode:"+n,value(o.optJSONObject("image"),"medium"),year(value(o,"airdate")),e.id().matches("imdb:tt[0-9]+")&&value(o,"season").matches("[0-9]+")&&value(o,"number").matches("[0-9]+")?"stream-id:"+e.id().substring(5)+":"+value(o,"season")+":"+value(o,"number"):"","TVmaze · CC BY-SA · "+value(o,"url")));}}
        return out;
    }
    static List<Catalog.Entry> radio(String raw)throws Exception{JSONArray a=new JSONArray(raw);List<Catalog.Entry> out=new ArrayList<>();for(int i=0;i<Math.min(a.length(),60);i++){JSONObject o=a.getJSONObject(i);String n=value(o,"name"),id=value(o,"stationuuid"),home=value(o,"homepage");if(n.isEmpty()||id.isEmpty())continue;String detail=value(o,"country")+" · "+value(o,"language")+" · "+value(o,"tags");out.add(new Catalog.Entry(n,"radio",detail,Catalog.valid(home)?"web":"metadata",Catalog.valid(home)?Collections.singletonList(home):Collections.emptyList(),"radio:"+id,value(o,"favicon"),"","","Radio Browser · directorio comunitario, reproducción no certificada"));}return out;}
    String imdbFor(Catalog.Entry e,String tmdbKey){String current=StreamResolver.streamId(e);if(!current.isEmpty())return current;
        if(!tmdbKey.isEmpty()&&e.id().matches("tmdb:movie:[0-9]+"))try{String id=value(new JSONObject(get("https://api.themoviedb.org/3/movie/"+e.id().substring(11)+"/external_ids?api_key="+enc(tmdbKey))),"imdb_id");if(id.matches("tt[0-9]+"))return id;}catch(Exception ignored){}
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?:^|\\s)stream-id:(tt[0-9]+:[0-9]+:[0-9]+)(?:\\s|$)").matcher(e.aliases);return m.find()?m.group(1):"";
    }
    static String today(){SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd",Locale.US);f.setTimeZone(TimeZone.getTimeZone("America/Bogota"));return f.format(new Date());}
    interface Task {List<Catalog.Entry> run()throws Exception;}
    private Future<List<Catalog.Entry>> submit(String name,Task task){return workers.submit(()->{
        long t=android.os.SystemClock.elapsedRealtime();
        if(!catalogBreaker.acquire(name,t)){status.put(name,"Proveedor ocupado o en pausa temporal · "+catalogBreaker.remainingSeconds(name,t)+" s");return Collections.emptyList();}
        boolean ok=false;
        try{List<Catalog.Entry> r=task.run();ok=true;status.put(name,"Respuesta correcta · "+r.size()+" elementos · "+(android.os.SystemClock.elapsedRealtime()-t)+" ms (incluye caché)");return r;}
        catch(Exception e){if(e instanceof InterruptedException)Thread.currentThread().interrupt();status.put(name,"No disponible · "+e.getClass().getSimpleName());return Collections.emptyList();}
        finally{catalogBreaker.complete(name,ok,android.os.SystemClock.elapsedRealtime());}
    });}
    List<Catalog.Entry> query(String q,String section,String tmdbKey,String sportsKey,Set<String> disabled)throws Exception{
        String term=q.trim();boolean all=section.equals("all");List<Future<List<Catalog.Entry>>> fs=new ArrayList<>();
        if((all||section.equals("documentaries"))&&!disabled.contains("Wikimedia Commons"))fs.add(submit("Wikimedia Commons",()->commons(get("https://commons.wikimedia.org/w/api.php?action=query&format=json&formatversion=2&generator=search&gsrnamespace=6&gsrlimit=20&gsrsearch="+enc((term.isEmpty()?"nature documentary":term)+" filetype:video")+"&prop=imageinfo&iiprop=url%7Cmime%7Cextmetadata&iiurlwidth=320&iiextmetadatafilter=LicenseShortName%7CLicenseUrl%7CArtist%7CImageDescription"))));
        if((all||section.equals("anime"))&&!disabled.contains("Jikan"))fs.add(submit("Jikan",()->jikan(get("https://api.jikan.moe/v4/"+(term.isEmpty()?"seasons/now?limit=25&sfw=true":"anime?sfw=true&limit=25&q="+enc(term))))));
        if((all||section.equals("series"))&&!disabled.contains("TVmaze"))fs.add(submit("TVmaze",()->tvmaze(get("https://api.tvmaze.com/"+(term.isEmpty()?"shows?page=0":"search/shows?q="+enc(term))))));
        if((all||section.equals("movies"))&&!disabled.contains("TMDB")&&!tmdbKey.isEmpty())fs.add(submit("TMDB",()->tmdb(get("https://api.themoviedb.org/3/"+(term.isEmpty()?"movie/popular?":"search/movie?query="+enc(term)+"&")+"api_key="+enc(tmdbKey)+"&language=es-MX&include_adult=false"))));
        if((all||section.equals("series"))&&!disabled.contains("TMDB")&&!tmdbKey.isEmpty())fs.add(submit("TMDB Series",()->tmdbTv(get("https://api.themoviedb.org/3/"+(term.isEmpty()?"tv/popular?":"search/tv?query="+enc(term)+"&")+"api_key="+enc(tmdbKey)+"&language=es-MX&include_adult=false"))));
        if((all||section.equals("football")||section.equals("sports"))&&!disabled.contains("TheSportsDB")&&!sportsKey.isEmpty())fs.add(submit("TheSportsDB",()->sports(get("https://www.thesportsdb.com/api/v1/json/"+enc(sportsKey)+"/eventsday.php?d="+today()+"&s=Soccer"))));
        if((all||section.equals("radio"))&&!disabled.contains("Radio Browser"))fs.add(submit("Radio Browser",()->radio(get("https://de1.api.radio-browser.info/json/stations/search?hidebroken=true&limit=40&order=clickcount&reverse=true&"+(term.isEmpty()?"countrycode=CO":"name="+enc(term))))));
        List<Catalog.Entry> out=new ArrayList<>();for(Future<List<Catalog.Entry>> f:fs){try{out.addAll(f.get(22,TimeUnit.SECONDS));}catch(TimeoutException e){f.cancel(true);}}return Catalog.combine(out);
    }
    static String catalogTarget(String manifestUrl,String target)throws IOException{
        if(!Catalog.valid(manifestUrl)||!Catalog.valid(target))throw new IOException("Se requiere HTTPS");
        URI origin=URI.create(manifestUrl),dest=URI.create(target);
        int originPort=origin.getPort()==-1?443:origin.getPort(),destPort=dest.getPort()==-1?443:dest.getPort();
        if(!origin.getHost().equalsIgnoreCase(dest.getHost())||originPort!=destPort||dest.getFragment()!=null)throw new IOException("El catálogo debe estar en el mismo origen HTTPS");
        return target;
    }
    static List<Catalog.Entry> manifest(String raw,String url,Loader loader)throws Exception{
        JSONObject o=new JSONObject(raw);int schema=o.optInt("schema",0);
        if(schema==3)return JsonApiCatalog.load(o,url,loader);
        if((schema!=1&&schema!=2)||o.optInt("version",0)<1||!"UniversalTV".equals(value(o,"format"))||value(o,"name").trim().isEmpty()||value(o,"rights").trim().isEmpty())throw new IOException("Manifiesto incompatible o sin declaración de derechos");
        Set<String> targets=new LinkedHashSet<>();
        if(schema==1)targets.add(catalogTarget(url,value(o,"catalog")));
        else{
            JSONArray catalogs=o.optJSONArray("catalogs");
            if(catalogs==null||catalogs.length()<1||catalogs.length()>12)throw new IOException("Se admiten entre 1 y 12 catálogos declarativos");
            for(int i=0;i<catalogs.length();i++){
                JSONObject item=catalogs.optJSONObject(i);
                if(item==null)throw new IOException("Catálogo inválido");
                targets.add(catalogTarget(url,value(item,"url")));
            }
        }
        List<Catalog.Entry> entries=new ArrayList<>();
        for(String target:targets){
            List<Catalog.Entry> page=Catalog.parseJson(loader.load(target));
            if(entries.size()+page.size()>30000)throw new IOException("Límite de 30.000 fichas por actualización");
            entries.addAll(page);
        }
        return Catalog.combine(entries);
    }
    interface Loader{String load(String url)throws Exception;}
    boolean probe(String u){HttpURLConnection c=null;try{c=connect(u);c.setRequestMethod("HEAD");int code=c.getResponseCode();if(code==405||code==501)return false;boolean ok=code>=200&&code<300;if(ok)record(u,true);else if(code>=500)record(u,false);return ok;}catch(Exception e){record(u,false);return false;}finally{if(c!=null)c.disconnect();}}
    void record(String url,boolean success){if(success)failures.remove(url);else failures.merge(url,1,Integer::sum);}
    List<String> rank(List<String> urls){List<String> out=new ArrayList<>(urls);out.sort(Comparator.comparingInt(u->failures.getOrDefault(u,0)));return out;}
    public void close(){workers.shutdownNow();}
}
