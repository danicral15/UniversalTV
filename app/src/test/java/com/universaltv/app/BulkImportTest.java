package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class BulkImportTest {
 @Test public void multipleUrls(){assertEquals(2,BulkImport.direct("https://example.org/a.m3u8\nhttps://example.org/b.mp4\nhttps://example.org/a.m3u8","tv").size());}
 @Test public void m3uWithNames(){assertEquals("Canal A",BulkImport.direct("#EXTINF:-1,Canal A\nhttps://example.org/a.m3u8","tv").get(0).title);}
 @Test public void httpLocalOnly(){assertTrue(Catalog.validMedia("http://127.0.0.1:8080/a.m3u8"));assertTrue(Catalog.validMedia("http://localhost:8080/a.mp4"));assertFalse(Catalog.validMedia("http://example.org/a.m3u8"));assertFalse(Catalog.valid("http://localhost:8080/a.mp4"));}
 @Test public void persistedLocal()throws Exception{assertEquals(1,Catalog.parseJson(Catalog.encode(BulkImport.direct("http://localhost:8080/a.mp4","tv"))).size());}
}
