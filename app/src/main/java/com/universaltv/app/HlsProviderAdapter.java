package com.universaltv.app;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

/** Adapts an explicit authorized HTTPS HLS manifest to the existing Media3 player.
 * Does not fetch keys, download media or extract links from websites. */
final class HlsProviderAdapter {
    static boolean recognizes(String raw){
        return raw!=null&&MediaProbe.detect("",raw.getBytes(StandardCharsets.UTF_8))==MediaProbe.Kind.HLS;
    }
    static Catalog.Entry adapt(String url,String category,String raw)throws IOException{
        if(!Catalog.valid(url)||URI.create(url).getFragment()!=null||!Catalog.CATEGORIES.contains(category))
            throw new IOException("Formato no admitido");
        if(!recognizes(raw))throw new IOException("No es un manifiesto HLS");
        boolean hasMedia=false, pendingVariant=false;
        URI base=URI.create(url);
        for(String line:raw.split("\\r?\\n")){
            String s=line.trim();
            if(s.isEmpty())continue;
            if(s.startsWith("#EXT-X-STREAM-INF:")){pendingVariant=true;continue;}
            if(s.startsWith("#EXT-X-PART:")||s.startsWith("#EXT-X-PRELOAD-HINT:")){
                // Low-latency playlists may have parts before complete segments.
                if(s.startsWith("#EXT-X-PART:"))hasMedia=true;
                continue;
            }
            if(s.startsWith("#"))continue;
            URI media;
            try{media=base.resolve(s);}catch(IllegalArgumentException e){throw new IOException("Referencia HLS inválida");}
            if(!Catalog.valid(media.toString())||media.getFragment()!=null)throw new IOException("Referencia HLS no HTTPS");
            hasMedia=true;pendingVariant=false;
        }
        if(pendingVariant||!hasMedia)throw new IOException("Manifiesto HLS sin medios completos declarados");
        String host=base.getHost();
        String info=MediaProbe.manifestInfo(MediaProbe.Kind.HLS,raw.getBytes(StandardCharsets.UTF_8));
        return new Catalog.Entry("Transmisión HLS · "+host,category,info+" · reproducción no verificada","media",Collections.singletonList(url));
    }
}
