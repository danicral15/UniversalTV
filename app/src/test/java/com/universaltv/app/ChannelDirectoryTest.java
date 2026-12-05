package com.universaltv.app;
import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class ChannelDirectoryTest {
 @Test public void importsMetadataNotStreams()throws Exception{
 JSONObject p=new JSONObject("{\"id\":\"fixture\",\"name\":\"Directory\",\"countries\":[\"CO\"]}");
 String m="#EXTM3U x-tvg-url=\"https://example.org/epg.xml\"\n#EXTINF:-1 tvg-id=\"Example.co@HD\" tvg-country=\"CO\" tvg-name=\"Example\" tvg-chno=\"7\" group-title=\"News\",ExampleⓈ\nhttps://example.org/live.m3u8\n#EXTINF:-1 tvg-id=\"Example.co@SD\",Example\nhttps://example.org/sd.m3u8";
 List<Catalog.Entry> out=ChannelDirectory.parse(p,m);assertEquals(2,out.size());assertEquals("Example",out.get(0).title);assertEquals("tv|tvg:Example.co@HD",out.get(0).id());assertTrue(out.get(0).urls.isEmpty());assertTrue(out.get(0).aliases.contains("country:CO"));assertTrue(out.get(0).aliases.contains("chno:7"));
 Catalog.Entry permitted=new Catalog.Entry("Example","tv","","media",Collections.singletonList("https://example.org/authorized.m3u8"),out.get(0).id(),"","","","");
 List<Catalog.Entry> merged=Catalog.combine(Arrays.asList(out.get(0),permitted));assertEquals(1,merged.size());assertEquals(permitted.urls,merged.get(0).urls);
 }
 @Test public void recognizesCloudStreamWithoutLoading()throws Exception{assertTrue(ChannelDirectory.repositoryKind("{\"name\":\"Test\",\"manifestVersion\":1,\"pluginLists\":[\"https://example.org/plugins.json\"]}").startsWith("CloudStream"));assertEquals("M3U",ChannelDirectory.repositoryKind("#EXTM3U\n"));}
}
