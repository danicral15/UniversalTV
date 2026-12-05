package com.universaltv.app;

import java.net.URI;
import java.util.*;
import org.json.*;

final class Catalog {
    static final List<String> CATEGORIES = Arrays.asList("tv","sports","movies","series","anime","radio","football","documentaries","cartoons");
    static final class Entry {
        final String title, category, description, type, key, poster, year, aliases, credit;
        final List<String> urls;
        Entry(String title,String category,String description,String type,List<String> urls) {
            this(title,category,description,type,urls,"","","","","");
        }
        Entry(String title,String category,String description,String type,List<String> urls,String key,String poster,String year,String aliases,String credit) {
            this.title=title;this.category=category;this.description=description;this.type=type;this.urls=Collections.unmodifiableList(new ArrayList<>(urls));this.key=key;this.poster=valid(poster)?poster:"";this.year=year;this.aliases=aliases;this.credit=credit;
        }
        String id(){return key.isEmpty()?category+"|"+(urls.isEmpty()?normalize(title):urls.get(0)):key;}
        String searchText(){return normalize(title+" "+aliases+" "+description+" "+year);}
        JSONObject json() throws JSONException {return new JSONObject().put("title",title).put("category",category).put("description",description).put("type",type).put("urls",new JSONArray(urls)).put("id",key).put("poster",poster).put("year",year).put("aliases",aliases).put("credit",credit);}
    }
    static String normalize(String s){return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT).trim();}
    static List<Entry> combine(Collection<Entry> entries){
        Map<String,Entry> out=new LinkedHashMap<>();
        for(Entry e:entries){String id=e.id();Entry old=out.get(id);if(old==null){out.put(id,e);continue;}
            if(!old.category.equals(e.category)||(!old.year.isEmpty()&&!e.year.isEmpty()&&!old.year.equals(e.year)))continue;
            Entry base=(e.type.equals("media")&&!old.type.equals("media"))||(old.type.equals("metadata")&&!e.type.equals("metadata"))?e:old;
            List<String> urls=new ArrayList<>(base.urls);
            Entry other=base==old?e:old;
            if(base.type.equals(other.type))for(String u:other.urls)if(!urls.contains(u))urls.add(u);
            out.put(id,new Entry(base.title,base.category,base.description.isEmpty()?other.description:base.description,base.type,urls,id,base.poster.isEmpty()?other.poster:base.poster,base.year.isEmpty()?other.year:base.year,base.aliases+" "+other.aliases,base.credit.isEmpty()?other.credit:base.credit));
        }return new ArrayList<>(out.values());
    }
    static boolean valid(String s){try{URI u=URI.create(s);return "https".equalsIgnoreCase(u.getScheme()) && u.getHost()!=null && u.getUserInfo()==null;}catch(Exception e){return false;}}
    // Cleartext is restricted to the local development server; provider APIs stay HTTPS.
    static boolean validMedia(String s){if(valid(s))return true;try{URI u=URI.create(s);return "http".equalsIgnoreCase(u.getScheme())&&("localhost".equalsIgnoreCase(u.getHost())||"127.0.0.1".equals(u.getHost()))&&u.getUserInfo()==null&&u.getRawQuery()==null&&u.getRawFragment()==null;}catch(Exception e){return false;}}
    static List<Entry> parseJson(String raw) throws JSONException {
        JSONArray a=new JSONArray(raw); List<Entry> out=new ArrayList<>();
        for(int i=0;i<a.length();i++){
            JSONObject o=a.optJSONObject(i);if(o==null)continue;
            String title=o.optString("title","").trim(), cat=o.optString("category","tv"), type=o.optString("type","media");
            if(title.isEmpty()||!CATEGORIES.contains(cat)||!(type.equals("media")||type.equals("web")||type.equals("metadata")))continue;
            JSONArray u=o.optJSONArray("urls");List<String> urls=new ArrayList<>();
            if(u!=null)for(int j=0;j<u.length();j++){String s=u.optString(j).trim();if((type.equals("media")?validMedia(s):valid(s))&&!urls.contains(s))urls.add(s);}
            if(type.equals("metadata"))urls.clear();
            if(!urls.isEmpty()||type.equals("metadata"))out.add(new Entry(title,cat,o.optString("description",""),type,urls,o.optString("id",""),o.optString("poster",""),o.optString("year",""),o.optString("aliases",""),o.optString("credit","")));
        }return out;
    }
    static int titleComma(String line){boolean quoted=false;for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"')quoted=!quoted;else if(c==','&&!quoted)return i;}return -1;}
    static List<Entry> parseM3u(String raw,String category,String base){
        List<Entry> out=new ArrayList<>();String name=null, channelId="", logo="",group="",country="";
        if(!raw.trim().replace("\uFEFF","").startsWith("#EXTM3U"))return out;
        if(raw.contains("#EXT-X-TARGETDURATION")||raw.contains("#EXT-X-STREAM-INF")||raw.contains("#EXT-X-MEDIA-SEQUENCE")||raw.contains("#EXT-X-VERSION")){
            if(validMedia(base))out.add(new Entry("Transmisión HLS",category,"Fuente importada","media",Collections.singletonList(base)));return out;
        }
        for(String l:raw.split("\\r?\\n")){String s=l.trim().replace("\uFEFF","");if(s.isEmpty())continue;
            if(s.startsWith("#EXTINF:")){int c=titleComma(s);name=c>=0?s.substring(c+1).trim():null;channelId=attribute(s,"tvg-id");logo=attribute(s,"tvg-logo");group=attribute(s,"group-title");country=attribute(s,"tvg-country");continue;}
            if(s.startsWith("#"))continue;
            if(s.matches(".*\\s.*")||s.startsWith("<")){name=null;continue;}
            String url=s;try{if(base!=null&&!base.isEmpty())url=URI.create(base).resolve(s).toString();}catch(Exception ignored){}
            if(validMedia(url)){out.add(new Entry(name==null||name.isEmpty()?"Fuente "+(out.size()+1):name,category,"Lista importada"+(group.isEmpty()?"":" · "+group)+(country.isEmpty()?"":" · "+country),"media",Collections.singletonList(url),channelId.isEmpty()?"":category+"|tvg:"+channelId,logo,"", (group.isEmpty()?"":"group:"+group.replace(" ","_"))+" "+(country.isEmpty()?"":"country:"+country),""));}name=null;channelId="";logo="";group="";country="";
        }return out;
    }
    static String attribute(String s,String name){java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?:^|\\s)"+name+"=\"([^\"]*)\"").matcher(s);return m.find()?m.group(1):"";}
    static String encode(Collection<Entry> entries) throws JSONException {JSONArray a=new JSONArray();for(Entry e:entries)a.put(e.json());return a.toString();}
}
