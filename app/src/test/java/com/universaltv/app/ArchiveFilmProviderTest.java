package com.universaltv.app;
import org.junit.Test;
import org.json.*;
import static org.junit.Assert.*;
public class ArchiveFilmProviderTest{
    JSONObject provider()throws Exception{return new JSONObject().put("identifier","example").put("file","film.mp4").put("title","Example");}
    JSONObject data(String license)throws Exception{return new JSONObject().put("metadata",new JSONObject().put("identifier","example").put("mediatype","movies").put("creator","Author").put("licenseurl",license)).put("files",new JSONArray().put(new JSONObject().put("name","film.mp4").put("size","12345")));}
    @Test public void licensedExactFile()throws Exception{assertEquals("https://archive.org/download/example/film.mp4",ArchiveFilmProvider.parse(provider(),data("http://creativecommons.org/licenses/by/4.0/").toString()).get(0).urls.get(0));}
    @Test public void unknownRightsRejected()throws Exception{assertTrue(ArchiveFilmProvider.parse(provider(),data("").toString()).isEmpty());}
    @Test public void restrictedRejected()throws Exception{JSONObject d=data("https://creativecommons.org/publicdomain/zero/1.0/");d.getJSONObject("metadata").put("access-restricted-item","true");assertTrue(ArchiveFilmProvider.parse(provider(),d.toString()).isEmpty());}
    @Test public void wrongFileRejected()throws Exception{assertTrue(ArchiveFilmProvider.parse(provider().put("file","other.mp4"),data("https://creativecommons.org/licenses/by/4.0/").toString()).isEmpty());}
    @Test public void fakeLicenseRejected(){assertEquals("",ArchiveFilmProvider.license("https://example.org/licenses/by/4.0/"));}
}
