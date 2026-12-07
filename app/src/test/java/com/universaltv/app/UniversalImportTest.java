package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class UniversalImportTest {
    @Test public void directDoesNotFetch()throws Exception{
        UniversalImport.Found f=UniversalImport.detect("https://example.org/movie.mp4","movies",u->{throw new AssertionError();});
        assertEquals("direct",f.kind);assertEquals(1,f.rows.size());
    }
    @Test public void listDetection()throws Exception{
        UniversalImport.Found f=UniversalImport.detect("https://example.org/list.m3u","tv",u->"#EXTM3U\n#EXTINF:-1,Demo\nhttps://example.org/demo.m3u8\n");
        assertEquals("tv",f.kind);assertEquals(1,f.rows.size());
    }
    @Test public void recognizesExtensionWithoutRunningScript()throws Exception{
        UniversalImport.Found f=UniversalImport.detect("https://example.org/extension.json","tv",u->"{\"format\":\"UniversalTV-Extension\",\"schema\":2}");
        assertEquals("extension",f.kind);assertTrue(f.rows.isEmpty());
    }
    @Test public void refusesUnknownHtml()throws Exception{
        try{UniversalImport.detect("https://example.org/site","tv",u->"<html>page</html>");fail();}catch(java.io.IOException expected){}
    }
    @Test public void rejectsPlainHttp()throws Exception{
        try{UniversalImport.detect("http://example.org/list.m3u","tv",u->{throw new AssertionError();});fail();}catch(java.io.IOException expected){}
    }
    @Test public void hlsMasterIsOnePlayableSource()throws Exception{
        String url="https://example.org/master.m3u8";
        UniversalImport.Found f=UniversalImport.detect(url,"movies",u->"#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000\nlow.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=1600000\nhigh.m3u8\n");
        assertEquals("direct",f.kind);assertEquals(1,f.rows.size());assertEquals(url,f.rows.get(0).urls.get(0));
        assertTrue(f.rows.get(0).description.contains("2 variantes"));
    }
    @Test public void m3u8CatalogIsNotMistakenForHls()throws Exception{
        UniversalImport.Found f=UniversalImport.detect("https://example.org/channels.m3u8","tv",u->"#EXTM3U\n#EXTINF:-1,Uno\nhttps://example.org/uno.m3u8\n#EXTINF:-1,Dos\nhttps://example.org/dos.m3u8\n");
        assertEquals("tv",f.kind);assertEquals(2,f.rows.size());
    }
    @Test public void hlsSegmentsAreNotCatalogEntries(){
        String url="https://example.org/stream";
        java.util.List<Catalog.Entry> rows=Catalog.parseM3u("#EXTM3U\n#EXT-X-MAP:URI=\"init.mp4\"\n#EXTINF:5,\nsegment.m4s\n","movies",url);
        assertEquals(1,rows.size());assertEquals(url,rows.get(0).urls.get(0));
    }
    @Test public void htmlWithM3u8SuffixIsRejected()throws Exception{
        try{UniversalImport.detect("https://example.org/blocked.m3u8","movies",u->"<html>Access denied</html>");fail();}catch(java.io.IOException expected){}
    }
    @Test public void githubBlobListUsesRawData()throws Exception{
        String raw="https://raw.githubusercontent.com/example/provider/main/lists/tv.m3u";
        UniversalImport.Found f=UniversalImport.detect("https://github.com/example/provider/blob/main/lists/tv.m3u","tv",url->{
            assertEquals(raw,url);return "#EXTM3U\n#EXTINF:-1,Demo\nhttps://example.org/demo.m3u8\n";
        });
        assertEquals(raw,f.url);assertEquals("tv",f.kind);assertEquals(1,f.rows.size());
    }
    @Test public void githubBlobJsonUsesRawData()throws Exception{
        String raw="https://raw.githubusercontent.com/example/provider/main/catalog.json";
        UniversalImport.Found f=UniversalImport.detect("https://github.com/example/provider/blob/main/catalog.json","movies",url->{
            assertEquals(raw,url);return "[{\"title\":\"Fixture\",\"category\":\"movies\",\"type\":\"metadata\",\"id\":\"fixture:1\"}]";
        });
        assertEquals(raw,f.url);assertEquals(1,f.rows.size());
    }
    @Test(expected=java.io.IOException.class) public void githubBlobScriptRejectedBeforeFetch()throws Exception{
        UniversalImport.detect("https://github.com/example/provider/blob/main/plugin.py","tv",url->{throw new AssertionError(url);});
    }
    @Test(expected=java.io.IOException.class) public void githubBlobTraversalRejectedBeforeFetch()throws Exception{
        UniversalImport.detect("https://github.com/example/provider/blob/main/../catalog.json","tv",url->{throw new AssertionError(url);});
    }
    @Test(expected=java.io.IOException.class) public void githubBlobQueryRejectedBeforeFetch()throws Exception{
        UniversalImport.detect("https://github.com/example/provider/blob/main/catalog.json?raw=1","tv",url->{throw new AssertionError(url);});
    }
}
