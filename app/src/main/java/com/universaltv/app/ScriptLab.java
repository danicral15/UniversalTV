package com.universaltv.app;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.ContextFactory;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.Undefined;
import org.json.JSONArray;
import java.util.*;

/** Built-in extension experiment only. Never loads remote or user-supplied scripts. */
final class ScriptLab {
    private static final String SCRIPT="JSON.stringify(['hls','mp4','dash'].map(function(x){return x;}))";
    private static final String[] IDS={"hls","mp4","dash"};
    private static final String[] TITLES={"Apple · HLS de prueba","Google · MP4 de prueba","DASH-IF · DASH de prueba"};
    private static final String[] URLS={
        "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
        "https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4",
        "https://livesim2.dashif.org/livesim2/testpic_2s/Manifest.mpd"
    };
    private static final class LimitedFactory extends ContextFactory {
        private final long deadline=System.nanoTime()+2_000_000_000L;
        @Override protected Context makeContext(){
            Context c=super.makeContext();c.setOptimizationLevel(-1);
            c.setClassShutter(name->false);c.setInstructionObserverThreshold(1000);return c;
        }
        @Override protected void observeInstructionCount(Context c,int count){
            if(System.nanoTime()>deadline||Thread.currentThread().isInterrupted())throw new IllegalStateException("Tiempo de prueba excedido");
        }
    }
    // Package-private for unit tests; runtime callers only execute the constant SCRIPT.
    static String evaluateFixture(String script){
        if(script.length()>8192)throw new IllegalArgumentException("Script de prueba demasiado grande");
        return new LimitedFactory().call(c->{
            Scriptable scope=c.initSafeStandardObjects();
            Object result=c.evaluateString(scope,script,"local-test",1,null);
            if(result==null||result==Undefined.instance||!(result instanceof CharSequence))throw new IllegalArgumentException("Se esperaba JSON textual");
            String raw=result.toString();if(raw.length()>8192)throw new IllegalArgumentException("Respuesta demasiado grande");
            return raw;
        });
    }
    static List<Catalog.Entry> decode(String raw)throws Exception{
        JSONArray a=new JSONArray(raw);if(a.length()>3)throw new IllegalArgumentException("Demasiados resultados");
        List<Catalog.Entry> out=new ArrayList<>();Set<String> seen=new HashSet<>();
        for(int i=0;i<a.length();i++){
            String id=a.getString(i);int index=Arrays.asList(IDS).indexOf(id);
            if(index<0)throw new IllegalArgumentException("Identificador de prueba no admitido");
            if(!seen.add(id))continue;
            out.add(new Catalog.Entry(TITLES[index],index==2?"tv":"movies","Extensión JavaScript local: muestra técnica de desarrollo","media",Collections.singletonList(URLS[index]),"scriptlab:"+id,"","","","Muestra pública de desarrollo; no es catálogo comercial"));
        }
        return out;
    }
    static List<Catalog.Entry> entries()throws Exception{return decode(evaluateFixture(SCRIPT));}
}
