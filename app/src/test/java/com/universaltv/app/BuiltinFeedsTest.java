package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class BuiltinFeedsTest {
 @Test public void excludesCommunity(){String raw="#EXTM3U\n#EXTINF:-1 x-tier=\"community\",A\nhttps://example.org/a.m3u8\n#EXTINF:-1 x-tier=\"official\",B\nhttps://example.org/b.m3u8\n";List<Catalog.Entry> e=Catalog.parseM3u(BuiltinFeeds.approvedPlaylist(raw,false),"tv","");assertEquals(1,e.size());assertEquals("B",e.get(0).title);}
 @Test public void rejectsUnknownVodLicense(){String raw="#EXTM3U\n#EXTINF:-1 x-licence=\"CC BY 4.0\",A\nhttps://archive.org/download/example/a.mp4\n#EXTINF:-1 x-licence=\"Public domain\",B\nhttps://archive.org/download/example/b.mp4\n";assertEquals(1,Catalog.parseM3u(BuiltinFeeds.approvedPlaylist(raw,true),"movies","").size());}
 @Test public void preservesRightsAndId()throws Exception{String raw="{\"items\":[{\"id\":\"x\",\"kind\":\"movie\",\"source\":\"blender\",\"license\":\"CC BY 4.0\",\"url\":\"https://archive.org/download/x/a.mp4\",\"page\":\"https://archive.org/details/x\",\"title\":\"Fixture\",\"imdb\":\"tt1234567\",\"legal\":{\"basis\":\"source:blender\"}}]}";List<Catalog.Entry> e=BuiltinFeeds.legal(raw);assertEquals(1,e.size());assertEquals("imdb:tt1234567",e.get(0).id());assertTrue(e.get(0).credit.contains("CC BY"));}

 @Test public void trustedOfficialLegacyFormat()throws Exception{
 String raw="#EXTM3U x-nexonic-playlist=\"Colombia\"\n#EXTINF:-1 tvg-id=\"Example.co@SD\",Official sample\nhttps://example.org/official.m3u8\n#EXTINF:-1 x-tier=\"community\",Community sample\nhttps://example.org/community.m3u8";
 org.json.JSONObject p=new org.json.JSONObject("{\"type\":\"nexonic-official\",\"url\":\"https://nexonic-technologies.github.io/nexonic-iptv/playlists/countries/co.m3u\",\"name\":\"Fixture\",\"terms\":\"Fixture\",\"categories\":[\"tv\"]}");
 List<Catalog.Entry> items=BuiltinFeeds.parse(p,raw);assertEquals(1,items.size());assertEquals("Official sample",items.get(0).title);assertTrue(BuiltinFeeds.approvedPlaylist(raw,false).equals("#EXTM3U\n"));
 }
}
