package com.universaltv.app;
import org.json.*;
import java.util.*;

/** Parse public channel directories as metadata. URLs are not retained as playback rights. */
final class ChannelDirectory {
    static String cleanTitle(String s){return s.replaceAll("\\s*[Ⓐ-ⓩ]+\\s*$","").trim();}
    static String tags(String value,String prefix){StringBuilder out=new StringBuilder();for(String s:value.split("[;,]"))if(!s.trim().isEmpty())out.append(' ').append(prefix).append(s.trim().replace(" ","_"));return out.toString();}
    static List<Catalog.Entry> parse(JSONObject p,String raw)throws Exception{
        String trimmed=raw.trim().replace("\uFEFF","");if(!trimmed.startsWith("#EXTM3U"))throw new IllegalArgumentException("Cabecera M3U inválida");
        if(trimmed.contains("#EXT-X-TARGETDURATION")||trimmed.contains("#EXT-X-STREAM-INF"))throw new IllegalArgumentException("No es un directorio de canales");
        String source=p.getString("id"),name=p.getString("name");List<Catalog.Entry> out=new ArrayList<>();
        for(String line:trimmed.split("\\r?\\n")){String s=line.trim();if(!s.startsWith("#EXTINF:"))continue;
            int pos=Catalog.titleComma(s);if(pos<0)continue;String title=cleanTitle(s.substring(pos+1)),id=Catalog.attribute(s,"tvg-id"),logo=Catalog.attribute(s,"tvg-logo"),group=Catalog.attribute(s,"group-title"),country=Catalog.attribute(s,"tvg-country"),lang=Catalog.attribute(s,"tvg-language"),number=Catalog.attribute(s,"tvg-chno"),alias=Catalog.attribute(s,"tvg-name");
            if(title.isEmpty()||group.toLowerCase(Locale.ROOT).matches(".*\\b(adult|xxx|nsfw|adultos)\\b.*"))continue;
            // Keep feeds distinct; unknown IDs are namespaced, never merged by title alone.
            String key=id.matches("[A-Za-z0-9_.-]+(?:@[A-Za-z0-9_.-]+)?")?"tv|tvg:"+id:"directory:"+source+":"+out.size()+":"+Catalog.normalize(title);
            String aliases=alias+tags(group,"group:")+tags(country,"country:")+tags(lang,"lang:")+(number.isEmpty()?"":" chno:"+number)+BuiltinFeeds.tags(p.optJSONArray("countries"),"country:");
            out.add(new Catalog.Entry(title,"tv",group+(country.isEmpty()?"":" · "+country),"metadata",Collections.emptyList(),key,logo,"",aliases,name+" · directorio informativo · sin permiso de reproducción confirmado"));
        }
        return Catalog.combine(out);
    }
    static String repositoryKind(String raw)throws Exception{
        String t=raw.trim();if(t.startsWith("#EXTM3U"))return "M3U";
        if(t.startsWith("{")){JSONObject o=new JSONObject(t);if("UniversalTV-Repository".equals(o.optString("format")))return "UniversalTV";if(o.optJSONArray("pluginLists")!=null&&o.has("manifestVersion"))return "CloudStream (código ejecutable no admitido)";if(o.optJSONArray("resources")!=null&&o.has("id"))return "Stremio";}
        if(t.startsWith("<")||t.startsWith("# "))return "Página o documentación; no es un complemento";
        return "Formato no reconocido";
    }
}
