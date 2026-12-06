package com.universaltv.app;

import org.json.*;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class OpenCinemaFeedTest {
    private JSONObject page(String license,String media,String artist)throws Exception{
        JSONObject metadata=new JSONObject()
          .put("LicenseShortName",new JSONObject().put("value",license))
          .put("LicenseUrl",new JSONObject().put("value","https://creativecommons.org/licenses/by/4.0/"))
          .put("Artist",new JSONObject().put("value",artist));
        JSONObject info=new JSONObject()
          .put("url",media).put("mime","video/webm")
          .put("descriptionurl","https://commons.wikimedia.org/wiki/File:Example.webm")
          .put("extmetadata",metadata);
        return new JSONObject().put("title","File:Example.webm").put("pageid",123).put("imageinfo",new JSONArray().put(info));
    }
    private List<Catalog.Entry> parse(JSONObject page)throws Exception{
        return BuiltinFeeds.parse(new JSONObject().put("type","commons-open-cinema"),
          new JSONObject().put("query",new JSONObject().put("pages",new JSONArray().put(page))).toString());
    }
    @Test public void importsLicensedVideoAsMovie()throws Exception{
        List<Catalog.Entry> r=parse(page("CC BY 4.0","https://upload.wikimedia.org/example.webm","Author"));
        assertEquals(1,r.size());assertEquals("movies",r.get(0).category);assertEquals("media",r.get(0).type);
        assertEquals("https://upload.wikimedia.org/example.webm",r.get(0).urls.get(0));assertTrue(r.get(0).credit.contains("Author"));
    }
    @Test public void rejectsUnknownLicense()throws Exception{
        assertTrue(parse(page("Unknown","https://upload.wikimedia.org/example.webm","Author")).isEmpty());
    }
    @Test public void rejectsOtherHost()throws Exception{
        assertTrue(parse(page("CC BY 4.0","https://example.org/example.webm","Author")).isEmpty());
    }
    @Test public void requiresAttributionForCC()throws Exception{
        assertTrue(parse(page("CC BY 4.0","https://upload.wikimedia.org/example.webm","")).isEmpty());
    }
}
