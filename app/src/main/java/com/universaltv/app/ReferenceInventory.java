package com.universaltv.app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

/** Inert inventory importer. No network, package activation, or executable fields. */
final class ReferenceInventory {
    private static JSONObject object(String raw)throws Exception{
        if(raw==null||raw.getBytes(StandardCharsets.UTF_8).length>ExtensionPackage.MAX_BYTES)throw new IOException("Paquete demasiado grande o vacío");
        raw=raw.trim();if(raw.startsWith("\uFEFF"))raw=raw.substring(1).trim();
        return new JSONObject(raw);
    }
    static boolean recognizes(String raw){
        try{String f=object(raw).optString("format");return "UniversalTV-ReferenceInventory".equals(f)||"UniversalTV-ProviderRegistry".equals(f);}
        catch(Exception e){return false;}
    }
    static JSONArray parse(String raw)throws Exception{
        JSONObject o=object(raw);String format=o.optString("format");
        boolean registry="UniversalTV-ProviderRegistry".equals(format)&&o.optInt("schema")==3;
        if(!registry&&!("UniversalTV-ReferenceInventory".equals(format)&&o.optInt("schema")==1))throw new IOException("Formato de inventario incompatible");
        JSONArray input=o.getJSONArray(registry?"providers":"repositories");
        if(input.length()>100)throw new IOException("Inventario demasiado grande");
        JSONArray out=new JSONArray();Set<String> seen=new HashSet<>();
        for(int i=0;i<input.length();i++){
            JSONObject row=input.getJSONObject(i);
            String repo=row.optString(registry?"repository":"repository_url").trim();
            if(repo.startsWith("https://github.com/"))repo=repo.substring("https://github.com/".length());
            if(!repo.matches("[A-Za-z0-9-]{1,39}/[A-Za-z0-9_.-]{1,100}"))throw new IOException("Referencia inválida");
            if(!seen.add(repo.toLowerCase(Locale.ROOT)))continue;
            String name=row.optString("name",repo).trim();
            if(name.isEmpty()||name.length()>120||name.matches("(?s).*[\\p{Cntrl}].*"))name=repo;
            JSONObject clean=new JSONObject().put("name",name).put("repository",repo);
            for(String key:new String[]{"language","license_detected","dependency_summary"}){String value=row.optString(key,"").trim();if(!value.isEmpty()&&value.length()<=160&&!value.matches("(?s).*[\\p{Cntrl}].*"))clean.put(key,value);}
            out.put(clean);
        }
        return out;
    }
}
