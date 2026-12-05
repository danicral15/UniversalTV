package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class CatalogTest {
 @Test public void validatesUrls(){assertTrue(Catalog.valid("https://example.org/live.m3u8"));assertFalse(Catalog.valid("http://example.org/live"));assertFalse(Catalog.valid("file:///tmp/x"));assertFalse(Catalog.valid("https://user@example.org/x"));}
 @Test public void parsesPlaylist(){String raw="#EXTM3U\n#EXTINF:-1 group-title=\"A,B\",Canal uno\n/live.m3u8\n#EXTINF:-1,Inseguro\nhttp://example.org/x\n";var a=Catalog.parseM3u(raw,"tv","https://example.org/list.m3u");assertEquals(1,a.size());assertEquals("Canal uno",a.get(0).title);assertEquals("https://example.org/live.m3u8",a.get(0).urls.get(0));}
 @Test public void hlsIsOneSource(){var a=Catalog.parseM3u("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1000\nlow.m3u8","tv","https://example.org/master.m3u8");assertEquals(1,a.size());assertEquals("https://example.org/master.m3u8",a.get(0).urls.get(0));}
 @Test public void jsonRoundTrip() throws Exception {String raw="[{\"title\":\"Radio\",\"category\":\"radio\",\"urls\":[\"https://example.org/a\",\"https://example.org/b\"]}]";var a=Catalog.parseJson(raw);assertEquals(2,a.get(0).urls.size());assertEquals(a.get(0).id(),Catalog.parseJson(Catalog.encode(a)).get(0).id());}
}
