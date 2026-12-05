package com.universaltv.app;
import org.json.*;
import java.net.URI;
import java.util.*;
/** An index of manifest URLs, not a remote-code installer. */
final class AddonRepository {
    static List<String> parse(String raw)throws Exception{
        JSONObject o=new JSONObject(raw);
        if(!"UniversalTV-Repository".equals(o.optString("format"))||o.optInt("schema")!=1)throw new IllegalArgumentException("Índice incompatible");
        JSONArray a=o.getJSONArray("manifests");Set<String> out=new LinkedHashSet<>();
        for(int i=0;i<a.length();i++){String s=a.optString(i).trim();if(!Catalog.valid(s))continue;URI u=URI.create(s);if(u.getPath().endsWith("/manifest.json")&&u.getQuery()==null&&u.getFragment()==null)out.add(s);}
        return new ArrayList<>(out);
    }
}
