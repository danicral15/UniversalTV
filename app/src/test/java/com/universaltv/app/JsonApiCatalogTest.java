package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.json.*;

public class JsonApiCatalogTest {
    private String manifest(String target)throws Exception{
        JSONObject fields=new JSONObject().put("id","id").put("title","name").put("media","video.urls").put("poster","poster");
        JSONObject catalog=new JSONObject().put("url",target).put("category","documentaries").put("array","data.items").put("fields",fields);
        return new JSONObject().put("format","UniversalTV").put("schema",3).put("version",1).put("name","Fixture").put("rights","Own test media").put("catalogs",new JSONArray().put(catalog)).toString();
    }
    @Test public void nestedCatalogAndMedia()throws Exception{
        String data="{\"data\":{\"items\":[{\"id\":1,\"name\":\"Demo\",\"video\":{\"urls\":[\"https://example.org/demo.m3u8\",\"https://example.org/demo.mp4\",\"https://example.org/demo.mp4\",\"magnet:?xt=fake\"]}},{\"id\":2,\"name\":\"Metadata\"}]}}";
        List<Catalog.Entry> result=ProviderEngine.manifest(manifest("https://example.org/catalog"),"https://example.org/manifest.json",u->data);
        assertEquals(2,result.size());assertEquals("media",result.get(0).type);assertEquals(2,result.get(0).urls.size());assertEquals("metadata",result.get(1).type);assertTrue(result.get(1).urls.isEmpty());
    }
    @Test public void rejectsCrossOriginBeforeFetch()throws Exception{
        try{ProviderEngine.manifest(manifest("https://other.example.org/catalog"),"https://example.org/manifest.json",u->{throw new AssertionError("unexpected network request");});fail();}catch(java.io.IOException expected){}
    }
    @Test public void rejectsInvalidFieldBeforeFetch()throws Exception{
        JSONObject o=new JSONObject(manifest("https://example.org/catalog"));o.getJSONArray("catalogs").getJSONObject(0).getJSONObject("fields").put("id","a[0]");
        try{ProviderEngine.manifest(o.toString(),"https://example.org/manifest.json",u->{throw new AssertionError("unexpected network request");});fail();}catch(java.io.IOException expected){}
    }
}
