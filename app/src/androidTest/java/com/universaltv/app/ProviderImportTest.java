package com.universaltv.app;
import android.content.Context;
import android.util.Log;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.json.*;
import java.io.*;
import java.util.*;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class ProviderImportTest {
 @Test public void auditRealImportCounts()throws Exception{
 Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();ProviderEngine engine=new ProviderEngine(c.getCacheDir());
 try(InputStream in=c.getAssets().open("builtin-providers.json")){
 ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)b.write(buf,0,n);
 JSONArray registry=new JSONArray(b.toString("UTF-8"));JSONArray report=new JSONArray();
 for(int i=0;i<registry.length();i++){JSONObject p=registry.getJSONObject(i);if(!p.optBoolean("enabled"))continue;JSONObject row=new JSONObject().put("id",p.getString("id"));try{
 List<Catalog.Entry> raw=BuiltinFeeds.parse(p,engine.get(p.getString("url")));List<Catalog.Entry> unique=Catalog.combine(raw);int candidates=0;for(Catalog.Entry e:unique)if(e.type.equals("media")&&!e.urls.isEmpty())candidates++;
 row.put("parsed",raw.size()).put("unique",unique.size()).put("declared",candidates).put("verified_playback",0);
 }catch(Exception e){row.put("error",e.getClass().getSimpleName());}report.put(row);Log.i("UniversalTVImport",row.toString());}
 File dir=c.getExternalFilesDir("screenshots");if(dir!=null){dir.mkdirs();try(FileOutputStream out=new FileOutputStream(new File(dir,"provider-import.json"))){out.write(report.toString(2).getBytes("UTF-8"));}}
 assertTrue(report.length()>0); // evidence collector, not proof all imports succeeded
 }finally{engine.close();}
 }
}
