package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class WebCatalogTest {
    @Test public void structuredMetadataOnly()throws Exception{
        List<Catalog.Entry> a=WebCatalog.parse("<html><script type='application/ld+json'>{\"@type\":\"Movie\",\"name\":\"Obra de prueba\",\"image\":\"/poster.jpg\",\"contentUrl\":\"https://example.org/video.mp4\",\"datePublished\":\"2024-01-01\"}</script></html>","https://example.org/catalog","movies");
        assertEquals(1,a.size());assertEquals("Obra de prueba",a.get(0).title);assertEquals("https://example.org/poster.jpg",a.get(0).poster);assertEquals("metadata",a.get(0).type);assertTrue(a.get(0).urls.isEmpty());
    }
    @Test public void feed()throws Exception{
        List<Catalog.Entry> a=WebCatalog.parse("<rss version='2.0'><channel><item><title>Serie</title><guid>1</guid><enclosure url='https://example.org/video.mp4'/></item></channel></rss>","https://example.org/rss","series");assertEquals(1,a.size());assertEquals("series",a.get(0).category);assertTrue(a.get(0).urls.isEmpty());
    }
    @Test public void noGenericScraping()throws Exception{assertTrue(WebCatalog.parse("<html><video src='https://example.org/movie.mp4'></video></html>","https://example.org","movies").isEmpty());}
    @Test(expected=IllegalArgumentException.class) public void noEntities()throws Exception{WebCatalog.parse("<rss><!DOCTYPE foo [<!ENTITY x SYSTEM 'file:///etc/passwd'>]></rss>","https://example.org","movies");}
}
