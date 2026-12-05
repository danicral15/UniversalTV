package com.universaltv.app;
import android.content.*;
import androidx.work.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Durable catalog refresh. No media downloads. A failed/empty response preserves the snapshot. */
public final class CatalogWorker extends Worker {
 public CatalogWorker(Context c,WorkerParameters p){super(c,p);}
 static void schedule(Context c){
  Constraints constraints=new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).setRequiresBatteryNotLow(true).build();
  WorkManager.getInstance(c).enqueueUniquePeriodicWork("universal-catalog-refresh",ExistingPeriodicWorkPolicy.KEEP,new PeriodicWorkRequest.Builder(CatalogWorker.class,6,TimeUnit.HOURS).setConstraints(constraints).build());
 }
 @Override public Result doWork(){
  Context c=getApplicationContext();SharedPreferences prefs=c.getSharedPreferences("universal",Context.MODE_PRIVATE);
  Set<String> off=new HashSet<>(prefs.getStringSet("disabled",Collections.emptySet()));ProviderEngine engine=new ProviderEngine(c.getCacheDir());BuiltinStore db=new BuiltinStore(c);int ok=0,failed=0;
  try(InputStream in=c.getAssets().open("builtin-providers.json")){
   JSONArray a=new JSONArray(ProviderEngine.read(in,4*1024*1024));
   for(int i=0;i<a.length()&&!isStopped();i++){JSONObject p=a.getJSONObject(i);String id=p.getString("id");if(!p.optBoolean("enabled")||off.contains("builtin:"+id))continue;
    if(System.currentTimeMillis()-db.updated(id)<p.optLong("refreshHours",24)*3600000L)continue;
    try{List<Catalog.Entry> list=BuiltinFeeds.parse(p,engine.get(p.getString("url")));if(list.isEmpty())throw new IOException("Catálogo vacío");db.replace(id,list);ok++;}catch(Exception e){db.error(id,"Actualización en segundo plano: "+e.getClass().getSimpleName());failed++;}
   }
   // User subscriptions are refreshed into separate atomic SQLite snapshots.
   JSONObject subscriptions=new JSONObject(prefs.getString("subscriptions","{}"));Iterator<String> it=subscriptions.keys();
   while(it.hasNext()&&!isStopped()){String url=it.next(),category=subscriptions.getString(url);if(!Catalog.valid(url)||off.contains(url))continue;
    try{String id="subscription:"+ProviderEngine.hash(url);String raw=engine.get(url).trim();List<Catalog.Entry> list=category.equals("manifest")?ProviderEngine.manifest(raw,url,engine::get):raw.startsWith("[")?Catalog.parseJson(raw):Catalog.parseM3u(raw,category,url);if(list.isEmpty())throw new IOException("Catálogo vacío");db.replace(id,list);ok++;}catch(Exception e){failed++;}
   }
   prefs.edit().putLong("lastBackgroundSync",System.currentTimeMillis()).putString("backgroundSummary",ok+" actualizados · "+failed+" errores").apply();
   return Result.success();
  }catch(Exception e){return Result.retry();}finally{engine.close();db.close();}
 }
}
