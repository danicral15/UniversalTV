package com.universaltv.app;
import android.app.Activity;
import android.content.Intent;
import android.view.SurfaceView;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ExternalPlaybackTest {
    @Test public void hlsApple() throws Exception { play("https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"); }
    @Test public void mp4Google() throws Exception { play("https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"); }
    @Test public void dashIF() throws Exception { play("https://livesim2.dashif.org/livesim2/testpic_2s/Manifest.mpd"); }
    @Test public void dashVod() throws Exception { play("https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd"); }
    @Test public void springFilm() throws Exception { play("https://upload.wikimedia.org/wikipedia/commons/a/a5/Spring_-_Blender_Open_Movie.webm"); }
    private void play(String url) throws Exception {
        android.app.Instrumentation inst=InstrumentationRegistry.getInstrumentation();
        Intent intent=new Intent(inst.getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Activity activity=inst.startActivitySync(intent);
        AtomicReference<ExoPlayer> ref=new AtomicReference<>();
        AtomicReference<String> error=new AtomicReference<>();
        java.util.concurrent.atomic.AtomicInteger frames=new java.util.concurrent.atomic.AtomicInteger();
        CountDownLatch firstFrame=new CountDownLatch(1);
        try{
            inst.runOnMainSync(()->{
                SurfaceView view=new SurfaceView(activity);
                activity.setContentView(view);
                ExoPlayer player=new ExoPlayer.Builder(activity).build();
                ref.set(player);player.setVideoSurfaceView(view);player.setVideoFrameMetadataListener((presentationTimeUs,releaseTimeNs,format,mediaFormat)->frames.incrementAndGet());
                player.addListener(new Player.Listener(){
                    @Override public void onRenderedFirstFrame(){firstFrame.countDown();}
                    @Override public void onPlayerError(PlaybackException e){error.set(e.getErrorCodeName()+" : "+e.getMessage());firstFrame.countDown();}
                });
                player.setMediaItem(MediaItem.fromUri(url));player.prepare();player.play();
            });
            assertTrue("No hubo primer fotograma en 45 s",firstFrame.await(45,TimeUnit.SECONDS));
            assertNull("Media3: "+error.get(),error.get());
            long[] pos=new long[2];boolean[] live=new boolean[1];int before=frames.get();
            inst.runOnMainSync(()->{pos[0]=ref.get().getCurrentPosition();live[0]=ref.get().isCurrentMediaItemLive();});
            Thread.sleep(1500);
            inst.runOnMainSync(()->pos[1]=ref.get().getCurrentPosition());
            assertNull("Media3: "+error.get(),error.get());
            assertTrue("Sin nuevos fotogramas",frames.get()>before);
            if(!live[0])assertTrue("Sin avance de reproducción VOD: "+pos[0]+" -> "+pos[1],pos[1]-pos[0]>=500);
            android.util.Log.i("UniversalTVTest","FIRST_FRAME_OK frames="+frames.get()+" live="+live[0]+" progress_ms="+(pos[1]-pos[0])+" "+url);
        }finally{inst.runOnMainSync(()->{if(ref.get()!=null)ref.get().release();activity.finish();});}
    }
}
