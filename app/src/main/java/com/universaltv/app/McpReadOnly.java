package com.universaltv.app;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.*;

/** Limited MCP 2025-06-18 protocol handshake diagnostic.
 * JSON HTTP responses only. No tools, resources, prompts, downloads or authentication. */
final class McpReadOnly {
    static final String VERSION="2025-06-18";
    static JSONObject initialize()throws JSONException{
        return new JSONObject().put("jsonrpc","2.0").put("id",1).put("method","initialize")
            .put("params",new JSONObject().put("protocolVersion",VERSION).put("capabilities",new JSONObject())
                .put("clientInfo",new JSONObject().put("name","UniversalTV-Diagnostic").put("version","1")));
    }
    static JSONObject initialized()throws JSONException{return new JSONObject().put("jsonrpc","2.0").put("method","notifications/initialized");}
    static JSONObject validate(String raw)throws Exception{
        JSONObject response=new JSONObject(raw);
        if(!"2.0".equals(response.optString("jsonrpc"))||!(response.opt("id") instanceof Number)||response.optInt("id")!=1||response.has("error"))throw new IOException("Respuesta JSON-RPC incompatible");
        JSONObject result=response.getJSONObject("result");
        if(!VERSION.equals(result.getString("protocolVersion")))throw new IOException("Versión MCP no compatible");
        JSONObject server=result.getJSONObject("serverInfo");
        if(server.getString("name").isEmpty()||server.getString("version").isEmpty())throw new IOException("Identidad del servidor inválida");
        result.getJSONObject("capabilities");
        return result;
    }
    private static String bounded(String value){return value.replaceAll("[\\p{Cntrl}]"," ").substring(0,Math.min(value.length(),160));}
    static String inspect(String endpoint)throws Exception{
        if(!Catalog.valid(endpoint)||URI.create(endpoint).getFragment()!=null)throw new IOException("Formato no admitido");
        String session=null;JSONObject result;
        HttpURLConnection c=post(endpoint,initialize(),null,false);
        try{
            if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());
            String type=c.getContentType();
            if(type==null||!type.toLowerCase(java.util.Locale.ROOT).startsWith("application/json"))throw new IOException("Solo respuesta MCP JSON");
            session=c.getHeaderField("Mcp-Session-Id");
            if(session!=null&&!session.matches("[!-~]{1,256}"))throw new IOException("Sesión no válida");
            try(InputStream in=c.getInputStream()){result=validate(ProviderEngine.read(in,65536));}
        }finally{c.disconnect();}
        try{
            HttpURLConnection n=post(endpoint,initialized(),session,true);
            try{int status=n.getResponseCode();if(status!=202)throw new IOException("HTTP "+status);}finally{n.disconnect();}
            JSONObject info=result.getJSONObject("serverInfo");
            return "Conexión MCP JSON confirmada\nVersión: "+VERSION+"\nServidor: "+bounded(info.getString("name"))+"\nVersión del servidor: "+bounded(info.getString("version"))+"\nNo se invocaron herramientas ni recursos.";
        }finally{
            if(session!=null){
                HttpURLConnection end=null;
                try{end=ProviderEngine.connect(endpoint);end.setRequestMethod("DELETE");end.setRequestProperty("Mcp-Session-Id",session);end.setRequestProperty("MCP-Protocol-Version",VERSION);end.getResponseCode();}catch(Exception ignored){}finally{if(end!=null)end.disconnect();}
            }
        }
    }
    private static HttpURLConnection post(String url,JSONObject message,String session,boolean negotiated)throws Exception{
        HttpURLConnection c=ProviderEngine.connect(url);
        try{
            c.setRequestMethod("POST");c.setDoOutput(true);
            c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Accept","application/json, text/event-stream");
            if(session!=null)c.setRequestProperty("Mcp-Session-Id",session);
            if(negotiated)c.setRequestProperty("MCP-Protocol-Version",VERSION);
            byte[] bytes=message.toString().getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(bytes.length);
            try(OutputStream out=c.getOutputStream()){out.write(bytes);}
            return c;
        }catch(Exception e){c.disconnect();throw e;}
    }
}
