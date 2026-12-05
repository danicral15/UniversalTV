package com.universaltv.app;
import org.json.*;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class AddonCatalogTest {
    String u="https://example.org/manifest.json",v="https://other.example.org/manifest.json";
    String manifest="{\"id\":\"test\",\"name\":\"Test\",\"version\":\"1.0.0\",\"resources\":[\"catalog\",\"meta\",\"stream\"],\"types\":[\"movie\",\"series\"],\"catalogs\":[{\"type\":\"movie\",\"id\":\"popular\",\"extra\":[{\"name\":\"search\"},{\"name\":\"skip\"}]}]}";
    @Test public void searchAndPagination()throws Exception{StreamResolver.Addon a=new StreamResolver.Addon(u,manifest);assertEquals("https://example.org/catalog/movie/popular/search=two%20words&skip=25.json",AddonCatalog.catalogUrl(a,a.manifest.getJSONArray("catalogs").getJSONObject(0),"two words",25));}
    @Test public void animeCatalog()throws Exception{List<Catalog.Entry> r=AddonCatalog.parse("{\"metas\":[{\"id\":\"kitsu:42\",\"type\":\"anime\",\"name\":\"Anime de prueba\"}]}","anime",u,"Kitsu");assertEquals(1,r.size());assertEquals("anime",r.get(0).category);assertTrue(r.get(0).urls.isEmpty());}
    @Test public void namespace()throws Exception{assertNotEquals(AddonCatalog.id(u,"movie","private:1"),AddonCatalog.id(v,"movie","private:1"));assertEquals("imdb:tt1234567",AddonCatalog.id(u,"movie","tt1234567"));}
    @Test public void catalogNotStream()throws Exception{List<Catalog.Entry> r=AddonCatalog.parse("{\"metas\":[{\"id\":\"private:1\",\"type\":\"movie\",\"name\":\"Fixture\"}]}","movie",u,"Test");assertEquals(1,r.size());assertTrue(r.get(0).urls.isEmpty());assertEquals("private:1",AddonCatalog.rawId(r.get(0),u));}
    @Test public void metaEpisodes()throws Exception{Catalog.Entry e=AddonCatalog.preview(new JSONObject("{\"id\":\"private:2\",\"name\":\"Series\"}"),"series",u,"Test",false);List<Catalog.Entry> r=AddonCatalog.episodes(e,Arrays.asList(u,v),url->url.equals(u)?manifest:"{\"meta\":{\"id\":\"private:2\",\"videos\":[{\"id\":\"private:2:1:2\",\"title\":\"Episode 2\"}]}}");assertEquals(1,r.size());assertEquals("private:2:1:2",AddonCatalog.rawId(r.get(0),u));assertFalse(AddonCatalog.canEpisodes(r.get(0)));}
}
