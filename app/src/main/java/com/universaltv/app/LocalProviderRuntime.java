package com.universaltv.app;

import android.content.Context;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;
import fi.iki.elonen.NanoHTTPD;
import java.io.*;
import java.net.*;
import java.util.*;

/** Private loopback HTTP service for bundled, trusted modules only.
 * No remote code loading, arbitrary URL proxy, or public network listener. */
final class LocalProviderRuntime implements AutoCloseable {
    private final Context context;
    private final String token=UUID.randomUUID().toString();
    private NanoHTTPD server;
    private boolean closed=false;
    LocalProviderRuntime(Context c){context=c.getApplicationContext();}
    interface Module { List<Catalog.Entry> catalog() throws Exception; }

    private static List<Catalog.Entry> javaCatalog(){
        return Collections.singletonList(new Catalog.Entry("Big Buck Bunny · Java local","movies","Cortometraje abierto de prueba técnica","media",
            Collections.singletonList("https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd"),"localruntime:java:bbb","","2008","","Blender Foundation · CC BY 3.0"));
    }
    private List<Catalog.Entry> pythonCatalog()throws Exception{
        synchronized(LocalProviderRuntime.class){
            if(!Python.isStarted())Python.start(new AndroidPlatform(context));
        }
        String json=Python.getInstance().getModule("utv_provider").callAttr("catalog").toString();
        if(json.length()>64*1024)throw new IOException("Respuesta Python demasiado grande");
        return Catalog.parseJson(json);
    }
    synchronized void start()throws IOException{
        if(closed)throw new IOException("Motor cerrado");
        if(server!=null)return;
        final Map<String,Module> modules=new LinkedHashMap<>();
        modules.put("java",LocalProviderRuntime::javaCatalog);
        modules.put("javascript",ScriptLab::entries);
        modules.put("python",this::pythonCatalog);
        NanoHTTPD candidate=new NanoHTTPD("127.0.0.1",0){
            @Override public Response serve(IHTTPSession session){
                if(session.getMethod()!=Method.GET)return newFixedLengthResponse(Response.Status.METHOD_NOT_ALLOWED,MIME_PLAINTEXT,"GET only");
                String route=session.getUri(),prefix="/"+token+"/";
                if(!route.startsWith(prefix))return newFixedLengthResponse(Response.Status.NOT_FOUND,MIME_PLAINTEXT,"Not found");
                if((prefix+"health").equals(route))return newFixedLengthResponse(Response.Status.OK,"application/json","{\"status\":\"ready\"}");
                Module module=modules.get(route.substring(prefix.length()));
                if(module==null)return newFixedLengthResponse(Response.Status.NOT_FOUND,MIME_PLAINTEXT,"Not found");
                try{
                    String json=Catalog.encode(module.catalog());
                    if(json.length()>256*1024)throw new IOException("Catálogo local demasiado grande");
                    Response response=newFixedLengthResponse(Response.Status.OK,"application/json; charset=utf-8",json);
                    response.addHeader("Cache-Control","no-store");
                    return response;
                }catch(Exception|LinkageError ex){return newFixedLengthResponse(Response.Status.INTERNAL_ERROR,MIME_PLAINTEXT,"Module unavailable");}
            }
        };
        try{candidate.start(5000,true);server=candidate;}catch(IOException e){candidate.stop();throw e;}
    }
    synchronized String base()throws IOException{
        start();
        return "http://127.0.0.1:"+server.getListeningPort()+"/"+token+"/";
    }
    List<Catalog.Entry> catalog(String module)throws Exception{
        if(!Arrays.asList("java","javascript","python").contains(module))throw new IOException("Módulo no registrado");
        HttpURLConnection c=(HttpURLConnection)new URL(base()+module).openConnection(Proxy.NO_PROXY);
        c.setConnectTimeout(3000);c.setReadTimeout(30000);c.setInstanceFollowRedirects(false);
        try{
            if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());
            try(InputStream in=c.getInputStream()){return Catalog.parseJson(ProviderEngine.read(in,256*1024));}
        }finally{c.disconnect();}
    }
    @Override public synchronized void close(){closed=true;if(server!=null){server.stop();server=null;}}
}
