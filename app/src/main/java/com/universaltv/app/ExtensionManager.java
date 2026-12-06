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
    /** Plans activation only for locally installed, validated catalog packages. Never downloads code. */
    static List<String> activationPlan(String id,Map<String,Installed> map)throws IOException{
        List<String> plan=new ArrayList<>();
        planVisit(id,1,map,new HashSet<>(),new HashSet<>(),plan);
        return plan;
    }
    private static void planVisit(String id,int min,Map<String,Installed> map,Set<String> visiting,Set<String> done,List<String> plan)throws IOException{
        Installed x=map.get(id);
        if(x==null)throw new IOException("Falta instalar "+id+" v"+min);
        if(x.pkg.version<min)throw new IOException("Actualiza "+id+" a v"+min+" o superior");
        if(done.contains(id))return;
        if(!visiting.add(id))throw new IOException("Dependencia circular: "+id);
        for(Map.Entry<String,Integer> dep:x.pkg.dependencies.entrySet())planVisit(dep.getKey(),dep.getValue(),map,visiting,done,plan);
        visiting.remove(id);done.add(id);
        if(!x.enabled)plan.add(id);
    }
    synchronized List<String> pendingActivation(String id)throws IOException{return activationPlan(id,installed);}
    synchronized void activatePlan(String id,List<String> approved)throws Exception{
        List<String> current=activationPlan(id,installed);
        if(!current.equals(approved))throw new IOException("El plan cambió; vuelve a revisarlo");
        Map<String,Installed> next=new LinkedHashMap<>(installed);
        for(String key:current){Installed x=next.get(key);next.put(key,new Installed(x.pkg,x.source,true));}
        persist(next);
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
    /** Local schema-1 data-only packages. */
    void installLocal(String raw)throws Exception{
        ExtensionPackage declared=LocalExtensionInput.parse(raw);
        ExtensionPackage p=ExtensionPackage.parse(validateIsolated(declared.encode()));
        String source="local:"+p.id;
        synchronized(this){
            Installed old=installed.get(p.id);
            if(old!=null&&(!source.equals(old.source)||p.version<=old.pkg.version))throw new IOException("Origen distinto o versión local no superior");
            if(old==null&&installed.size()>=24)throw new IOException("Límite de extensiones instaladas");
            Map<String,Installed> next=new LinkedHashMap<>(installed);
            next.put(p.id,new Installed(p,source,old!=null&&old.enabled));
            persist(next);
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
