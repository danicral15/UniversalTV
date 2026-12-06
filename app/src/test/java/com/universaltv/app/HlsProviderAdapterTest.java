package com.universaltv.app;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class HlsProviderAdapterTest {
    private static final String URL="https://example.org/own/master.m3u8";
    @Test public void keepsMasterAsSingleSource()throws Exception{
        Catalog.Entry e=HlsProviderAdapter.adapt(URL,"movies","#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000\nlow.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=1600000\nhigh.m3u8\n");
        assertEquals(1,e.urls.size());assertEquals(URL,e.urls.get(0));assertTrue(e.description.contains("2 variantes"));
    }
    @Test public void doesNotConvertSegmentsIntoIndependentMovies()throws Exception{
        Catalog.Entry e=HlsProviderAdapter.adapt(URL,"movies","#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXTINF:6,\npart.ts\n#EXT-X-ENDLIST\n");
        assertEquals(URL,e.urls.get(0));
    }
    @Test public void rejectsMissingVariantUri()throws Exception{
        try{HlsProviderAdapter.adapt(URL,"movies","#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000\n");fail();}catch(IOException expected){}
    }
    @Test public void rejectsCleartextMediaReference()throws Exception{
        try{HlsProviderAdapter.adapt(URL,"movies","#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXTINF:6,\nhttp://example.org/part.ts\n");fail();}catch(IOException expected){}
    }
    @Test public void rejectsNonHls()throws Exception{
        try{HlsProviderAdapter.adapt(URL,"movies","#EXTM3U\n#EXTINF:-1,Channel\nhttps://example.org/a.mp4");fail();}catch(IOException expected){}
    }
}
