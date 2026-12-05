package com.universaltv.app;

import org.json.*;
import java.io.StringReader;
import java.net.URI;
import java.util.*;
import java.util.regex.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

/** Imports public structured metadata only. No crawling, script execution or video extraction. */
final class WebCatalog {
    private static final int LIMIT=200;
    private static final Pattern JSONLD=Pattern.compile("(?is)<script\\b[^>]*\\btype\\s*=\\s*['\"]application/ld\\+json['\"][^>]*>(.*?)</script\\s*>");
    private static String clean(String s){return ProviderEngine.clean(s).replace("&amp;","&").replace("&quot;","\"").replace("&#39;","'");}
    private static String url(String base,String value){try{if(value==null||value.trim().isEmpty())return "";String u=URI.create(base).resolve(value.trim()).toString();return Catalog.valid(u)?u:"";}catch(Exception e){return "";}}
    private static String first(JSONObject o,String... keys){for(String k:keys){Object v=o.opt(k);if(v instanceof String&&!((String)v).trim().isEmpty())return (String)v;}return "";}
    private static String image(Object o){if(o instanceof String)return (String)o;if(o instanceof JSONObject)return first((JSONObject)o,"url","contentUrl");if(o instanceof JSONArray&&((JSONArray)o).length()>0)return image(((JSONArray)o).opt(0));return "";}
    private static String category(Object types,String fallback){String s=types==null?"":types.toString();if(s.contains("TVSeries")||s.contains("TVEpisode")||s.contains("TVSeason"))return fallback.equals("anime")?"anime":"series";if(s.contains("Movie"))return "movies";if(s.contains("VideoObject"))return fallback;return "";}
    private static void add(List<Catalog.Entry> out,String base,String cat,String title,String desc,String poster,String date,String identity)throws Exception{
        title=clean(title);if(title.isEmpty()||out.size()>=LIMIT)return;String year=date.matches("[0-9]{4}.*")?date.substring(0,4):"";
        String key="webmeta:"+ProviderEngine.hash(base+"|"+(identity.isEmpty()?cat+"|"+title+"|"+year:identity));
        out.add(new Catalog.Entry(title,cat,clean(desc),"metadata",Collections.emptyList(),key,url(base,poster),year,"","Metadatos públicos · "+URI.create(base).getHost()+" · sin vídeo importado"));
    }
    private static void visit(Object value,String base,String fallback,List<Catalog.Entry> out,int depth)throws Exception{
        if(depth>12||out.size()>=LIMIT)return;
        if(value instanceof JSONArray){JSONArray a=(JSONArray)value;for(int i=0;i<a.length()&&out.size()<LIMIT;i++)visit(a.opt(i),base,fallback,out,depth+1);return;}
        if(!(value instanceof JSONObject))return;JSONObject o=(JSONObject)value;String cat=category(o.opt("@type"),fallback);
        if(!cat.isEmpty())add(out,base,cat,first(o,"name","headline"),first(o,"description"),image(o.has("image")?o.opt("image"):o.opt("thumbnailUrl")),first(o,"datePublished","uploadDate"),first(o,"@id","url"));
        for(String key:new String[]{"@graph","itemListElement","item","mainEntity","hasPart"})if(o.has(key))visit(o.opt(key),base,fallback,out,depth+1);
    }
    private static String child(Element e,String name){NodeList nodes=e.getChildNodes();for(int i=0;i<nodes.getLength();i++){Node n=nodes.item(i);if(n instanceof Element&&(name.equals(n.getLocalName())||name.equals(n.getNodeName())))return n.getTextContent();}return "";}
    private static String link(Element e){NodeList nodes=e.getChildNodes();for(int i=0;i<nodes.getLength();i++){Node n=nodes.item(i);if(n instanceof Element&&("link".equals(n.getLocalName())||"link".equals(n.getNodeName()))){Element el=(Element)n;String rel=el.getAttribute("rel");if(rel.isEmpty()||rel.equals("alternate"))return el.hasAttribute("href")?el.getAttribute("href"):el.getTextContent();}}return "";}
    static List<Catalog.Entry> parse(String raw,String base,String fallback)throws Exception{
        if(!Catalog.valid(base)||!Catalog.CATEGORIES.contains(fallback))throw new IllegalArgumentException("Fuente o categoría inválida");
        List<Catalog.Entry> out=new ArrayList<>();String trimmed=raw.trim();
        if(trimmed.startsWith("{")||trimmed.startsWith("[")){visit(new JSONTokener(trimmed).nextValue(),base,fallback,out,0);}
        else if(trimmed.matches("(?is)^(?:<\\?xml[^>]*\\?>\\s*)?<(?:rss|feed)(?:\\s|>).*")){
            if(Pattern.compile("(?i)<!\\s*(DOCTYPE|ENTITY)").matcher(trimmed).find())throw new IllegalArgumentException("XML con entidades no permitido");
            DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setNamespaceAware(true);f.setExpandEntityReferences(false);
            javax.xml.parsers.DocumentBuilder b=f.newDocumentBuilder();b.setEntityResolver((p,s)->{throw new org.xml.sax.SAXException("Entidad externa no permitida");});
            Document doc=b.parse(new InputSource(new StringReader(trimmed)));NodeList items=doc.getElementsByTagNameNS("*","item");if(items.getLength()==0)items=doc.getElementsByTagNameNS("*","entry");
            for(int i=0;i<items.getLength()&&out.size()<LIMIT;i++){Element item=(Element)items.item(i);String desc=child(item,"description");if(desc.isEmpty())desc=child(item,"summary");String id=child(item,"guid");if(id.isEmpty())id=child(item,"id");if(id.isEmpty())id=link(item);add(out,base,fallback,child(item,"title"),desc,"",child(item,"published"),id);}
        }else{Matcher m=JSONLD.matcher(raw);while(m.find()&&out.size()<LIMIT){try{visit(new JSONTokener(m.group(1)).nextValue(),base,fallback,out,0);}catch(JSONException ignored){}}}
        return Catalog.combine(out);
    }
}
