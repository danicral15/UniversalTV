package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class BuiltinFeedsTest {
 @Test public void excludesCommunity(){String raw="#EXTM3U\n#EXTINF:-1 x-tier=\"community\",A\nhttps://example.org/a.m3u8\n#EXTINF:-1 x-tier=\"official\",B\nhttps://example.org/b.m3u8\n";List<Catalog.Entry> e=Catalog.parseM3u(BuiltinFeeds.approvedPlaylist(raw,false),"tv","");assertEquals(1,e.size());assertEquals("B",e.get(0).title);}
 @Test public void rejectsUnknownVodLicense(){String raw="#EXTM3U\n#EXTINF:-1 x-licence=\"CC BY 4.0\",A\nhttps://archive.org/download/example/a.mp4\n#EXTINF:-1 x-licence=\"Public domain\",B\nhttps://archive.org/download/example/b.mp4\n";assertEquals(1,Catalog.parseM3u(BuiltinFeeds.approvedPlaylist(raw,true),"movies","").size());}
 @Test public void preservesRightsAndId()throws Exception{String raw="{\"items\":[{\"id\":\"x\",\"kind\":\"movie\",\"source\":\"blender\",\"license\":\"CC BY 4.0\",\"url\":\"https://archive.org/download/x/a.mp4\",\"page\":\"https://archive.org/details/x\",\"title\":\"Fixture\",\"imdb\":\"tt1234567\",\"legal\":{\"basis\":\"source:blender\"}}]}";List<Catalog.Entry> e=BuiltinFeeds.legal(raw);assertEquals(1,e.size());assertEquals("imdb:tt1234567",e.get(0).id());assertTrue(e.get(0).credit.contains("CC BY"));}
 @Test public void mixedIptvFeedOnlyPublishesConfiguredLiveCategory()throws Exception{
  org.json.JSONObject provider=new org.json.JSONObject().put("type","legal-json").put("categories",new org.json.JSONArray().put("tv"));
  org.json.JSONArray items=new org.json.JSONArray()
    .put(new org.json.JSONObject().put("id","live").put("kind","live").put("title","Live").put("url","https://example.org/live.m3u8").put("page","https://example.org/").put("legal",new org.json.JSONObject().put("basis","permission")))
    .put(new org.json.JSONObject().put("id","vod").put("kind","movie").put("title","VOD").put("source","blender").put("license","CC BY 4.0").put("url","https://archive.org/download/example/v.mp4").put("page","https://archive.org/details/example").put("legal",new org.json.JSONObject().put("basis","source:blender")));
  String raw=new org.json.JSONObject().put("items",items).toString();
  assertEquals(2,BuiltinFeeds.legal(raw).size());
  List<Catalog.Entry> entries=BuiltinFeeds.parse(provider,raw);
  assertEquals(1,entries.size());assertEquals("tv",entries.get(0).category);
 }
}
