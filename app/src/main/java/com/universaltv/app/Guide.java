package com.universaltv.app;

import java.io.*;
import java.text.*;
import java.util.*;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;

/** XMLTV subset: no external entities, no DTD, bounded input. */
final class Guide {
    static final class Programme {
        final String channel,title; final long start,stop;
        Programme(String c,String t,long a,long b){channel=c;title=t;start=a;stop=b;}
    }
    static long date(String s){
        if(s==null||!s.matches("\\d{14} [+-]\\d{4}"))return -1;
        SimpleDateFormat f=new SimpleDateFormat("yyyyMMddHHmmss Z",Locale.ROOT);f.setLenient(false);
        try{return f.parse(s).getTime();}catch(Exception e){return -1;}
    }
    static List<Programme> parse(String xml)throws Exception{
        if(xml.length()>4*1024*1024||xml.toUpperCase(Locale.ROOT).contains("<!DOCTYPE")||xml.toUpperCase(Locale.ROOT).contains("<!ENTITY"))throw new IOException("XMLTV: DTD y entidades no admitidas");
        SAXParserFactory f=SAXParserFactory.newInstance();f.setNamespaceAware(false);
        f.setFeature("http://xml.org/sax/features/external-general-entities",false);
        f.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
        List<Programme> list=new ArrayList<>();
        DefaultHandler handler=new DefaultHandler(){String channel;long a,b;StringBuilder title;boolean inTitle;int depth,progDepth=-1;
            @Override public InputSource resolveEntity(String publicId,String systemId)throws SAXException{throw new SAXException("Entidad externa rechazada");}
            @Override public void startElement(String uri,String local,String q,Attributes attrs)throws SAXException{depth++;if(depth>32)throw new SAXException("XML demasiado profundo");if(depth==1&&!q.equals("tv"))throw new SAXException("No es XMLTV");if(depth==2&&q.equals("programme")){channel=attrs.getValue("channel");a=date(attrs.getValue("start"));b=date(attrs.getValue("stop"));title=new StringBuilder();progDepth=depth;}else if(progDepth==2&&depth==3&&q.equals("title")&&title.length()==0)inTitle=true;}
            @Override public void characters(char[] c,int s,int n){if(inTitle&&title!=null&&title.length()<512)title.append(c,s,Math.min(n,512-title.length()));}
            @Override public void endElement(String uri,String local,String q)throws SAXException{if(depth==3&&q.equals("title"))inTitle=false;if(depth==progDepth&&q.equals("programme")){if(channel!=null&&a>=0&&b>a&&title.length()>0){if(list.size()>=30000)throw new SAXException("Demasiados programas");list.add(new Programme(channel,title.toString().trim(),a,b));}progDepth=-1;}depth--;}
        };
        f.newSAXParser().parse(new InputSource(new StringReader(xml)),handler);
        list.sort(Comparator.comparingLong(p->p.start));return list;
    }
    static List<Programme> forChannel(List<Programme> all,String id,long now){List<Programme> out=new ArrayList<>();for(Programme p:all)if(p.channel.equals(id)&&p.stop>now){out.add(p);if(out.size()==12)break;}return out;}
    static String format(Programme p){SimpleDateFormat f=new SimpleDateFormat("dd/MM HH:mm",Locale.ROOT);f.setTimeZone(TimeZone.getTimeZone("America/Bogota"));return f.format(new Date(p.start))+" – "+f.format(new Date(p.stop))+" · "+p.title;}
}
