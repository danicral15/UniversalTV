package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class UniversalImportTest {
    @Test public void directDoesNotFetch()throws Exception{
        UniversalImport.Found f=UniversalImport.detect("https://example.org/movie.m3u8","movies",u->{throw new AssertionError();});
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
}
