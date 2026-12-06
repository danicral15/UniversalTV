package com.universaltv.app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.*;

/** Diagnose local package formats before reading their required fields. */
final class LocalExtensionInput {
    static ExtensionPackage parse(String raw)throws Exception{
        if(raw==null||raw.getBytes(StandardCharsets.UTF_8).length>ExtensionPackage.MAX_BYTES)
            throw new IOException("Paquete demasiado grande o vacío");
        raw=raw.trim();
        if(raw.startsWith("\uFEFF"))raw=raw.substring(1).trim();
        JSONObject o;
        try{o=new JSONObject(raw);}catch(JSONException e){throw new IOException("El archivo no contiene un objeto JSON válido");}
        String f=o.optString("format","");
        if("UniversalTV-ReferenceInventory".equals(f)||"UniversalTV-ProviderRegistry".equals(f)||o.has("repositories")||o.has("providers"))
            throw new IOException("Este archivo es un inventario de repositorios, no un paquete instalable");
        if(!"UniversalTV-Extension".equals(f)||o.optInt("schema")!=1)
            throw new IOException("Se requiere UniversalTV-Extension schema 1");
        for(String key:new String[]{"id","name","rights","version","entries"})
            if(!o.has(key)||o.isNull(key))throw new IOException("Falta el campo obligatorio: "+key);
        try{return ExtensionPackage.parse(raw);}catch(JSONException e){throw new IOException("Uno de los campos del paquete tiene un tipo o estructura incorrectos");}
    }
    static String sample()throws JSONException{
        JSONObject row=new JSONObject().put("id","sample").put("title","Muestra técnica MP4")
          .put("category","movies").put("description","Vídeo de prueba de ExoPlayer")
          .put("urls",new JSONArray().put("https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"));
        return new JSONObject().put("format","UniversalTV-Extension").put("schema",1).put("id","demo.local.sample")
          .put("name","Muestra incluida").put("rights","Muestra pública de desarrollo").put("producer","json")
          .put("version",1).put("dependencies",new JSONObject()).put("entries",new JSONArray().put(row)).toString();
    }
    static String error(Exception e){
        String m=e.getMessage();
        if(e instanceof IOException&&m!=null&&(m.startsWith("Falta el campo obligatorio: ")||
          java.util.Arrays.asList("Este archivo es un inventario de repositorios, no un paquete instalable","Se requiere UniversalTV-Extension schema 1","El archivo no contiene un objeto JSON válido","Uno de los campos del paquete tiene un tipo o estructura incorrectos","Paquete demasiado grande o vacío","Respuesta demasiado grande","Origen distinto o versión local no superior","Validación aislada no disponible","Paquete rechazado","No se pudo guardar","Límite de extensiones instaladas","No se pudo abrir el archivo").contains(m)))return m;
        return "No se pudo validar el paquete ("+e.getClass().getSimpleName()+"). Comprueba su estructura y versión.";
    }
}
