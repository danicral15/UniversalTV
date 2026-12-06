package com.universaltv.app;
import android.content.*;
import android.os.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** Installs bounded declarative catalogs, never executable downloads. */
final class ExtensionManager {
    static final class Installed {
        final ExtensionPackage pkg;final String source;final boolean enabled;
        Installed(ExtensionPackage p,String s,boolean e){pkg=p;source=s;enabled=e;}
    }
    private final Context context;private final SharedPreferences prefs;
    private Map<String,Installed> installed=new LinkedHashMap<>();
    ExtensionManager(Context c){
        context=c.getApplicationContext();prefs=context.getSharedPreferences("extensions_v1",Context.MODE_PRIVATE);
        try{JSONArray a=new JSONArray(prefs.getString("packages","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);ExtensionPackage p=ExtensionPackage.parse(o.getString("package"));installed.put(p.id,new Installed(p,o.getString("source"),o.getBoolean("enabled")));}}catch(Exception e){installed.clear();}
    }
    synchronized List<Installed> list(){return new ArrayList<>(installed.values());}
    synchronized List<Catalog.Entry> entries(){
        List<Catalog.Entry> rows=new ArrayList<>();
        for(Installed x:installed.values())if(x.enabled)rows.addAll(x.pkg.entries);
        return rows;
    }
    private synchronized void persist(Map<String,Installed> proposed)throws Exception{
        for(Installed x:proposed.values())if(x.enabled)validateDeps(x.pkg,proposed,new HashSet<>());
        JSONArray a=new JSONArray();
        for(Installed x:proposed.values())a.put(new JSONObject().put("source",x.source).put("enabled",x.enabled).put("package",x.pkg.encode()));
        if(!prefs.edit().putString("packages",a.toString()).commit())throw new IOException("No se pudo guardar");
        installed=proposed;
    }
    static void validateDeps(ExtensionPackage p,Map<String,Installed> map,Set<String> visiting)throws IOException{
        if(!visiting.add(p.id))throw new IOException("Dependencia circular");
        try{for(Map.Entry<String,Integer> dep:p.dependencies.entrySet()){
            Installed x=map.get(dep.getKey());
            if(x==null||!x.enabled||x.pkg.version<dep.getValue())throw new IOException("Requiere "+dep.getKey()+" v"+dep.getValue()+" activo");
            validateDeps(x.pkg,map,visiting);
        }}finally{visiting.remove(p.id);}
    }
    synchronized void enable(String id,boolean value)throws Exception{
        Installed x=installed.get(id);if(x==null)throw new IOException("No instalado");
        Map<String,Installed> next=new LinkedHashMap<>(installed);next.put(id,new Installed(x.pkg,x.source,value));persist(next);
    }
    synchronized void remove(String id)throws Exception{
        Map<String,Installed> next=new LinkedHashMap<>(installed);next.remove(id);persist(next);
    }
    void install(String source,String expectedId)throws Exception{
        if(!Catalog.valid(source)||URI.create(source).getFragment()!=null)throw new IOException("Se requiere URL HTTPS");
        HttpURLConnection c=ProviderEngine.connect(source);String raw;
        try{if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());try(InputStream in=c.getInputStream()){raw=ProviderEngine.read(in,ExtensionPackage.MAX_BYTES);}}finally{c.disconnect();}
        ExtensionPackage p=ExtensionPackage.parse(validateIsolated(raw));
        synchronized(this){
            Installed old=installed.get(p.id);
            if(expectedId!=null&&!expectedId.equals(p.id))throw new IOException("Identidad de actualización distinta");
            if(expectedId==null&&old!=null)throw new IOException("Ya instalado; utiliza Actualizar");
            if(expectedId!=null&&(old==null||!old.source.equals(source)||p.version<=old.pkg.version))throw new IOException("No hay una versión nueva del mismo origen");
            if(old==null&&installed.size()>=24)throw new IOException("Límite de extensiones instaladas");
            Map<String,Installed> next=new LinkedHashMap<>(installed);next.put(p.id,new Installed(p,source,old!=null&&old.enabled));persist(next);
        }
    }
    private String validateIsolated(String raw)throws Exception{
        if(Looper.myLooper()==Looper.getMainLooper())throw new IOException("Validación fuera del hilo principal");
        HandlerThread thread=new HandlerThread("extension-validation");thread.start();
        CountDownLatch done=new CountDownLatch(1);AtomicReference<String> result=new AtomicReference<>(),error=new AtomicReference<>();
        Messenger reply=new Messenger(new Handler(thread.getLooper(),msg->{if(msg.what==2){result.set(msg.getData().getString("package"));error.set(msg.getData().getString("error"));done.countDown();}return true;}));
        ServiceConnection connection=new ServiceConnection(){
            public void onServiceConnected(ComponentName name,IBinder binder){
                try{Message m=Message.obtain(null,1);Bundle b=new Bundle();b.putString("package",raw);m.setData(b);m.replyTo=reply;new Messenger(binder).send(m);}
                catch(Exception e){error.set("Error del proceso aislado");done.countDown();}
            }
            public void onServiceDisconnected(ComponentName name){error.set("Proceso aislado desconectado");done.countDown();}
        };
        boolean bound=false;
        try{
            bound=context.bindService(new Intent(context,ExtensionValidationService.class),connection,Context.BIND_AUTO_CREATE);
            if(!bound||!done.await(10,TimeUnit.SECONDS)||result.get()==null)throw new IOException(error.get()==null?"Validación aislada no disponible":error.get());
            return result.get();
        }finally{if(bound)context.unbindService(connection);thread.quitSafely();}
    }
}
