package com.universaltv.app;
import android.app.*;
import android.content.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.*;
import java.util.*;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class NativeNavigationTest {
    private static final String VIDEO="https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4";
    private void check(String category,boolean external,boolean brokenFirst)throws Exception{
        Instrumentation inst=InstrumentationRegistry.getInstrumentation();
        IntentFilter filter=new IntentFilter(Intent.ACTION_VIEW);
        filter.addCategory(Intent.CATEGORY_DEFAULT);filter.addDataScheme("https");
        Instrumentation.ActivityMonitor monitor=inst.addMonitor(filter,null,true);
        Activity activity=inst.startActivitySync(new Intent(inst.getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        try {
            Method open=MainActivity.class.getDeclaredMethod("open",Catalog.Entry.class);open.setAccessible(true);
            Field playerField=MainActivity.class.getDeclaredField("player");playerField.setAccessible(true);
            Field resolving=MainActivity.class.getDeclaredField("resolving");resolving.setAccessible(true);
            Field source=MainActivity.class.getDeclaredField("source");source.setAccessible(true);
            List<String> urls=external?Collections.singletonList("https://example.org/"):brokenFirst?Arrays.asList("https://example.org/not-a-video.mp4",VIDEO):Collections.singletonList(VIDEO);
            Catalog.Entry item=new Catalog.Entry("Fixture autorizado · "+category,category,"Muestra técnica",external?"web":"media",urls,"fixture:"+category,"","","","");
            inst.runOnMainSync(()->{try{open.invoke(activity,item);}catch(Exception e){throw new RuntimeException(e);}});
            boolean ok=false;long deadline=android.os.SystemClock.elapsedRealtime()+60000;
            while(android.os.SystemClock.elapsedRealtime()<deadline){
                boolean[] done={false};
                inst.runOnMainSync(()->{try{ExoPlayer player=(ExoPlayer)playerField.get(activity);done[0]=external?!resolving.getBoolean(activity)&&player==null:player!=null&&player.isPlaying()&&player.getCurrentPosition()>500&&(!brokenFirst||source.getInt(activity)==1);}catch(Exception e){throw new RuntimeException(e);}});
                if(done[0]){ok=true;break;}Thread.sleep(250);
            }
            assertTrue("No se alcanzó el estado nativo esperado: "+category,ok);assertEquals("No debe iniciar navegador",0,monitor.getHits());
            if(category.equals("movies")&&!external&&!brokenFirst){inst.runOnMainSync(()->{try{Field view=MainActivity.class.getDeclaredField("playerView");view.setAccessible(true);((androidx.media3.ui.PlayerView)view.get(activity)).showController();}catch(Exception e){throw new RuntimeException(e);}});Thread.sleep(300);android.graphics.Bitmap bitmap=inst.getUiAutomation().takeScreenshot();if(bitmap!=null){java.io.File dir=activity.getExternalFilesDir("screenshots");if(dir!=null){dir.mkdirs();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(dir,"02-reproductor.png"))){bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);}}bitmap.recycle();}}
        }finally{inst.runOnMainSync(activity::finish);inst.removeMonitor(monitor);}
    }
    @Test public void movieUsesNative()throws Exception{check("movies",false,false);}
    @Test public void episodeUsesNative()throws Exception{check("series",false,false);}
    @Test public void channelUsesNative()throws Exception{check("tv",false,false);}
    @Test public void externalRequiresExplicitAction()throws Exception{check("football",true,false);}
    @Test public void animeFixtureUsesNative()throws Exception{check("anime",false,false);}
    @Test public void sportFixtureUsesNative()throws Exception{check("sports",false,false);}
    @Test public void novelaFixtureUsesNative()throws Exception{check("novelas",false,false);}
    @Test public void failedSourceUsesAlternative()throws Exception{check("movies",false,true);}
}
