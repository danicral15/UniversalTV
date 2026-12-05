package com.universaltv.app;
import android.content.SharedPreferences;
import org.json.*;
import java.util.*;
import java.io.IOException;

/** Portable, versioned backup. Never exports keys, session tokens or provider URLs. */
final class UserBackup {
 static final Set<String> BOOL=new HashSet<>(Arrays.asList("landscapeVideo","autoNext","onlyPlayable","autoAudit"));
 static final Set<String> TEXT=new HashSet<>(Arrays.asList("audio","sub"));
 static String export(SharedPreferences p)throws Exception{
  JSONObject settings=new JSONObject(),positions=new JSONObject();
  for(Map.Entry<String,?> x:p.getAll().entrySet()){
   String k=x.getKey();Object v=x.getValue();if(BOOL.contains(k)&&v instanceof Boolean||TEXT.contains(k)&&v instanceof String||k.equals("height")&&v instanceof Integer)settings.put(k,v);
   if(k.startsWith("position:")&&v instanceof Long&&!k.contains("://"))positions.put(k,v);
  }
  JSONArray bookmarks=new JSONArray();for(Catalog.Entry e:Catalog.parseJson(p.getString("saved","[]"))){if(e.id().contains("://"))continue;JSONObject b=new JSONObject().put("title",e.title).put("category",e.category).put("id",e.id()).put("type","metadata").put("year",e.year);bookmarks.put(b);}
  return new JSONObject().put("format","UniversalTV-backup").put("schema",1).put("settings",settings).put("positions",positions).put("favorites",safeIds(p.getStringSet("favorites",Collections.emptySet()))).put("history",safeIds(p.getStringSet("history",Collections.emptySet()))).put("saved",bookmarks).toString(2);
 }
 static JSONArray safeIds(Set<String> ids){JSONArray a=new JSONArray();for(String s:ids)if(!s.contains("://")&&s.length()<512)a.put(s);return a;}
 static Set<String> ids(JSONArray a)throws Exception{Set<String> out=new HashSet<>();for(int i=0;i<a.length();i++){String s=a.getString(i);if(!s.contains("://")&&s.length()<512)out.add(s);}return out;}
 static void restore(SharedPreferences p,String raw)throws Exception{
  JSONObject o=new JSONObject(raw);if(!"UniversalTV-backup".equals(o.optString("format"))||o.optInt("schema")!=1)throw new IllegalArgumentException("Copia incompatible");
  JSONObject s=o.getJSONObject("settings"),pos=o.getJSONObject("positions");Set<String> f=ids(o.getJSONArray("favorites")),h=ids(o.getJSONArray("history"));
  List<Catalog.Entry> saved=Catalog.parseJson(o.getJSONArray("saved").toString());List<Catalog.Entry> clean=new ArrayList<>();for(Catalog.Entry e:saved)if(!e.id().contains("://"))clean.add(new Catalog.Entry(e.title,e.category,"","metadata",Collections.emptyList(),e.id(),"",e.year,"",""));
  SharedPreferences.Editor ed=p.edit();for(String k:BOOL)if(s.has(k))ed.putBoolean(k,s.getBoolean(k));for(String k:TEXT)if(s.has(k))ed.putString(k,s.getString(k));if(s.has("height"))ed.putInt("height",Math.max(0,Math.min(2160,s.getInt("height"))));
  Iterator<String> it=pos.keys();while(it.hasNext()){String k=it.next();if(k.startsWith("position:")&&!k.contains("://"))ed.putLong(k,Math.max(0,pos.getLong(k)));}
  f.addAll(p.getStringSet("favorites",Collections.emptySet()));h.addAll(p.getStringSet("history",Collections.emptySet()));clean.addAll(Catalog.parseJson(p.getString("saved","[]")));ed.putStringSet("favorites",f).putStringSet("history",h).putString("saved",Catalog.encode(Catalog.combine(clean)));if(!ed.commit())throw new IOException("No se pudo guardar");
 }
}
