package com.universaltv.app;
import java.io.IOException;
/** Packaged Stremio-protocol fixture; actual licensed video URLs are remote HTTPS. */
final class OpenFilmAddon {
    static final String BASE="https://openfilm.universaltv.invalid/";
    static final String MANIFEST=BASE+"manifest.json";
    static String response(String url)throws IOException{
        if(!url.startsWith(BASE))throw new IOException("Origen no permitido");
        switch(url.substring(BASE.length())){
            case "manifest.json": return "{\"id\":\"org.universaltv.openfilm.test\",\"name\":\"Universal TV · Cine abierto (prueba local)\",\"version\":\"1.0.0\",\"resources\":[\"catalog\",\"stream\"],\"types\":[\"movie\"],\"idPrefixes\":[\"tt\"],\"catalogs\":[{\"type\":\"movie\",\"id\":\"openfilm\",\"name\":\"Cine abierto de prueba\"}]}";
            case "catalog/movie/openfilm.json": return "{\"metas\":[{\"id\":\"tt1254207\",\"name\":\"Big Buck Bunny\",\"year\":\"2008\",\"description\":\"Cortometraje animado de Blender Foundation.\",\"poster\":\"https://upload.wikimedia.org/wikipedia/commons/c/c5/Big_buck_bunny_poster_big.jpg\",\"type\":\"movie\"},{\"id\":\"tt1727587\",\"name\":\"Sintel\",\"year\":\"2010\",\"description\":\"Cortometraje de fantasía de Blender Foundation.\",\"type\":\"movie\"},{\"id\":\"tt2285752\",\"name\":\"Tears of Steel\",\"year\":\"2012\",\"description\":\"Cortometraje de ciencia ficción de Blender Foundation.\",\"type\":\"movie\"}]}";
            case "stream/movie/tt1254207.json": return "{\"streams\":[{\"name\":\"Mux HLS\",\"title\":\"HLS adaptativo\",\"url\":\"https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8\"},{\"name\":\"Akamai DASH\",\"title\":\"DASH adaptativo\",\"url\":\"https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd\"}]}";
            case "stream/movie/tt1727587.json": return "{\"streams\":[{\"name\":\"Shaka DASH\",\"title\":\"DASH MP4\",\"url\":\"https://storage.googleapis.com/shaka-demo-assets/sintel-mp4-only/dash.mpd\"},{\"name\":\"Shaka DASH alternativo\",\"title\":\"DASH\",\"url\":\"https://storage.googleapis.com/shaka-demo-assets/sintel/dash.mpd\"}]}";
            case "stream/movie/tt2285752.json": return "{\"streams\":[{\"name\":\"Xiph\",\"title\":\"WebM 1080p\",\"url\":\"https://media.xiph.org/tearsofsteel/tears_of_steel_1080p.webm\"},{\"name\":\"Wikimedia\",\"title\":\"WebM 1080p\",\"url\":\"https://upload.wikimedia.org/wikipedia/commons/c/cb/Tears_of_Steel_1080p.webm\"}]}";
            default: if(url.matches("https://openfilm\\.universaltv\\.invalid/stream/movie/tt[0-9]+\\.json"))return "{\"streams\":[]}";throw new IOException("Recurso de prueba desconocido");
        }
    }
}
