package com.universaltv.app;

import org.json.*;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.ContextFactory;
import org.mozilla.javascript.Scriptable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Schema 2: pure, bounded JS catalog transformation in the isolated service.
 * All media and image destinations must already appear in the input data.
 * No require, network API, native modules, Java interop, or filesystem API. */
final class ExtensionScript {
    private static final int MAX_SCRIPT=8192, MAX_INPUT=32*1024;
    private static final class Budget extends ContextFactory {
        final long end=System.nanoTime()+1_000_000_000L;
        int instructions=0;
        @Override protected Context makeContext(){
            Context c=super.makeContext();
            c.setOptimizationLevel(-1);
            c.setMaximumInterpreterStackDepth(128);
            c.setClassShutter(name->false);
            c.setInstructionObserverThreshold(1000);
            return c;
        }
        @Override protected void observeInstructionCount(Context c,int n){
            instructions+=n;
            if(instructions>200000||System.nanoTime()>end||Thread.currentThread().isInterrupted())throw new BudgetExceeded();
        }
    }
    private static final class BudgetExceeded extends Error {
        BudgetExceeded(){super("Tiempo o instrucciones agotados");}
    }
    private static int bytes(String s){return s.getBytes(StandardCharsets.UTF_8).length;}
    static String normalize(String raw)throws Exception{
        if(bytes(raw)>ExtensionPackage.MAX_BYTES)throw new IOException("Paquete demasiado grande");
        JSONObject o=new JSONObject(raw);
        if(o.optInt("schema")!=2)return ExtensionPackage.parse(raw).encode();
        Set<String> allowed=new HashSet<>(Arrays.asList("format","schema","id","name","rights","producer","version","dependencies","input","script"));
        Iterator<String> keys=o.keys();
        while(keys.hasNext())if(!allowed.contains(keys.next()))throw new IOException("Campo no admitido");
        if(!"UniversalTV-Extension".equals(o.optString("format"))||!"javascript".equals(o.optString("producer")))throw new IOException("Formato JS incompatible");
        String body=o.getString("script"),input=o.get("input").toString();
        if(body.isEmpty()||bytes(body)>MAX_SCRIPT||bytes(input)>MAX_INPUT)throw new IOException("Script o datos demasiado grandes");
        Object payload=o.get("input");
        if(!(payload instanceof JSONArray||payload instanceof JSONObject))throw new IOException("Entrada JSON inválida");
        // Validate package identity/dependencies before running any code.
        JSONObject compiled=new JSONObject(o.toString());
        compiled.remove("script");compiled.remove("input");compiled.put("schema",1).put("entries",new JSONArray());
        ExtensionPackage.parse(compiled.toString());
        Set<String> destinations=new HashSet<>();
        collect(payload,destinations,0);
        String rows;
        try{
            rows=new Budget().call(c->{
                Scriptable scope=c.initSafeStandardObjects(null,true);
                // No host objects are placed in the scope.
                String source="JSON.stringify((function(input){'use strict';\n"+body+"\n})(JSON.parse("+JSONObject.quote(input)+")))";
                Object result=c.evaluateString(scope,source,"isolated-extension",1,null);
                if(!(result instanceof CharSequence))throw new IllegalArgumentException("Se esperaba una lista JSON");
                String text=result.toString();
                if(bytes(text)>ExtensionPackage.MAX_BYTES)throw new IllegalArgumentException("Salida demasiado grande");
                return text;
            });
        }catch(BudgetExceeded|RuntimeException e){throw new IOException("Transformación JS rechazada");}
        JSONArray entries=new JSONArray(rows);
        if(entries.length()>250)throw new IOException("Demasiadas fichas");
        for(int i=0;i<entries.length();i++){
            JSONObject entry=entries.getJSONObject(i);
            JSONArray urls=entry.optJSONArray("urls");
            if(urls!=null)for(int j=0;j<urls.length();j++)if(!destinations.contains(urls.getString(j)))throw new IOException("Destino no declarado en la entrada");
            String poster=entry.optString("poster","");
            if(!poster.isEmpty()&&!destinations.contains(poster))throw new IOException("Imagen no declarada en la entrada");
        }
        compiled.put("entries",entries);
        String normalized=ExtensionPackage.parse(compiled.toString()).encode();
        if(bytes(normalized)>ExtensionPackage.MAX_BYTES)throw new IOException("Paquete normalizado demasiado grande");
        return normalized;
    }
    private static void collect(Object x,Set<String> urls,int depth)throws IOException{
        if(depth>20)throw new IOException("Entrada demasiado anidada");
        if(x instanceof String){String u=(String)x;if(Catalog.valid(u)&&java.net.URI.create(u).getFragment()==null)urls.add(u);}
        else if(x instanceof JSONObject){JSONObject o=(JSONObject)x;Iterator<String> i=o.keys();while(i.hasNext())collect(o.opt(i.next()),urls,depth+1);}
        else if(x instanceof JSONArray){JSONArray a=(JSONArray)x;for(int i=0;i<a.length();i++)collect(a.opt(i),urls,depth+1);}
    }
}
