package com.universaltv.app;
import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.view.View;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.work.WorkManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class AcceptanceNavigationTest {
 @Test public void allSectionsAndCapture()throws Exception{
  Instrumentation inst=InstrumentationRegistry.getInstrumentation();
  Activity a=inst.startActivitySync(new Intent(inst.getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  try{
   Field keys=MainActivity.class.getDeclaredField("keys");keys.setAccessible(true);String[] sections=(String[])keys.get(a);
   assertEquals(15,sections.length);assertTrue(Arrays.asList(sections).containsAll(Arrays.asList("anime","novelas","series","radio","football","history","servers")));
   Method navigate=MainActivity.class.getDeclaredMethod("navigate",String.class);navigate.setAccessible(true);
   Field section=MainActivity.class.getDeclaredField("section");section.setAccessible(true);
   File dir=a.getExternalFilesDir("screenshots");if(dir!=null)dir.mkdirs();
   for(String key:sections){
    inst.runOnMainSync(()->{try{navigate.invoke(a,key);}catch(Exception e){throw new RuntimeException(e);}});
    inst.waitForIdleSync();Thread.sleep(250);
    assertEquals(key,section.get(a));
    Bitmap bmp=inst.getUiAutomation().takeScreenshot();if(bmp!=null&&dir!=null){try(FileOutputStream out=new FileOutputStream(new File(dir,"section-"+key+".png"))){bmp.compress(Bitmap.CompressFormat.PNG,100,out);}bmp.recycle();}
   }
   assertFalse(WorkManager.getInstance(a).getWorkInfosForUniqueWork("universal-catalog-refresh").get(10,TimeUnit.SECONDS).isEmpty());
  }finally{inst.runOnMainSync(a::finish);}
 }
 @Test public void backupExcludesCredentials()throws Exception{
  Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
  SharedPreferences src=c.getSharedPreferences("fixture-backup-src",0),dst=c.getSharedPreferences("fixture-backup-dst",0);
  src.edit().clear().putString("tmdbKey","fixture-secret").putString("subscriptions","https://example.org/private?token=fixture-secret").putStringSet("favorites",Collections.singleton("imdb:tt1234567")).putStringSet("history",Collections.singleton("imdb:tt1234567")).putLong("position:imdb:tt1234567",1234).putBoolean("autoNext",false).commit();
  String data=UserBackup.export(src);assertFalse(data.contains("fixture-secret"));UserBackup.restore(dst,data);assertTrue(dst.getStringSet("favorites",Collections.emptySet()).contains("imdb:tt1234567"));assertEquals(1234,dst.getLong("position:imdb:tt1234567",0));assertFalse(dst.getBoolean("autoNext",true));src.edit().clear().commit();dst.edit().clear().commit();
 }
}
