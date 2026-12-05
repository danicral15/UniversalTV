package com.universaltv.app;
import java.util.*;
import java.net.URI;
final class BulkImport {
    static List<String> urls(String raw){
        Set<String> out=new LinkedHashSet<>();
        for(String line:raw.split("\\r?\\n")){String s=line.trim();if(s.isEmpty()||s.startsWith("#"))continue;for(String u:s.split("\\s+")){if(u.startsWith("https://")||u.startsWith("http://"))out.add(u);if(out.size()>=200)return new ArrayList<>(out);}}
        return new ArrayList<>(out);
    }
    static List<Catalog.Entry> direct(String raw,String cat){
        if(!Catalog.CATEGORIES.contains(cat))throw new IllegalArgumentException("Categoría inválida");
        String s=raw.trim().replace("\uFEFF","");
        if(s.startsWith("#EXTM3U")||s.contains("#EXTINF:"))return Catalog.combine(Catalog.parseM3u(s.startsWith("#EXTM3U")?s:"#EXTM3U\n"+s,cat,""));
        List<Catalog.Entry> out=new ArrayList<>();
        for(String u:urls(s))if(Catalog.validMedia(u))out.add(new Catalog.Entry("Fuente "+(out.size()+1)+" · "+URI.create(u).getHost(),cat,"Importación masiva","media",Collections.singletonList(u)));
        return Catalog.combine(out);
    }
}
