package com.universaltv.app;

import org.json.*;
import java.io.IOException;
import java.util.*;

/** Data packages only. No executable payload, remote code, proxy or credential handling. */
final class ExtensionPackage {
    static final int MAX_BYTES=64*1024;
    final String id,name,rights,producer;
    final int version;
    final Map<String,Integer> dependencies;
    final List<Catalog.Entry> entries;
    ExtensionPackage(String id,String name,String rights,String producer,int version,Map<String,Integer> dependencies,List<Catalog.Entry> entries){
        this.id=id;this.name=name;this.rights=rights;this.producer=producer;this.version=version;this.dependencies=Collections.unmodifiableMap(new LinkedHashMap<>(dependencies));this.entries=Collections.unmodifiableList(new ArrayList<>(entries));
    }
    static boolean validId(String id){return id.matches("[a-z][a-z0-9._-]{1,79}");}
    static ExtensionPackage parse(String raw)throws Exception{
        if(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>MAX_BYTES)throw new IOException("Paquete demasiado grande");
        JSONObject o=new JSONObject(raw);String id=o.getString("id"),name=o.getString("name").trim(),rights=o.getString("rights").trim(),producer=o.optString("producer","json");int version=o.getInt("version");
        if(!"UniversalTV-Extension".equals(o.optString("format"))||o.optInt("schema")!=1||!validId(id)||name.isEmpty()||name.length()>120||rights.isEmpty()||rights.length()>500||version<1||!Arrays.asList("json","node","go","python","java","javascript").contains(producer))throw new IOException("Manifiesto incompatible");
        Iterator<String> keys=o.keys();Set<String> allowed=new HashSet<>(Arrays.asList("format","schema","id","name","rights","producer","version","dependencies","entries"));
        while(keys.hasNext())if(!allowed.contains(keys.next()))throw new IOException("Campo de paquete no admitido");
        JSONObject d=o.optJSONObject("dependencies");Map<String,Integer> deps=new LinkedHashMap<>();
        if(o.has("dependencies")&&d==null)throw new IOException("Dependencias inválidas");
        if(d!=null){if(d.length()>16)throw new IOException("Demasiadas dependencias");Iterator<String> it=d.keys();while(it.hasNext()){String key=it.next();int v=d.getInt(key);if(!validId(key)||key.equals(id)||v<1)throw new IOException("Dependencia inválida");deps.put(key,v);}}
        JSONArray rows=o.getJSONArray("entries");if(rows.length()>250)throw new IOException("Demasiadas fichas");
        List<Catalog.Entry> output=new ArrayList<>();Set<String> ids=new HashSet<>();
        for(int i=0;i<rows.length();i++){
            JSONObject row=rows.getJSONObject(i);String key=row.getString("id"),title=row.getString("title").trim(),cat=row.getString("category");
            if(!key.matches("[A-Za-z0-9_.:-]{1,100}")||!ids.add(key)||title.isEmpty()||title.length()>300||!Catalog.CATEGORIES.contains(cat))throw new IOException("Ficha inválida o duplicada");
            JSONArray a=row.optJSONArray("urls");List<String> urls=new ArrayList<>();
            if(a!=null){if(a.length()>16)throw new IOException("Demasiadas fuentes");for(int j=0;j<a.length();j++){String u=a.getString(j);if(!Catalog.valid(u)||java.net.URI.create(u).getFragment()!=null)throw new IOException("Fuente HTTPS inválida");if(!urls.contains(u))urls.add(u);}}
            String poster=row.optString("poster");
            output.add(new Catalog.Entry(title,cat,row.optString("description"),urls.isEmpty()?"metadata":"media",urls,"extension:"+id+":"+key,poster,row.optString("year"),"",name+" · "+rights));
        }
        return new ExtensionPackage(id,name,rights,producer,version,deps,output);
    }
    String encode()throws JSONException{
        JSONArray rows=new JSONArray();
        for(Catalog.Entry e:entries){JSONObject row=e.json();row.put("id",e.id().substring(("extension:"+id+":").length()));rows.put(row);}
        return new JSONObject().put("format","UniversalTV-Extension").put("schema",1).put("id",id).put("name",name).put("rights",rights).put("producer",producer).put("version",version).put("dependencies",new JSONObject(dependencies)).put("entries",rows).toString();
    }
}
