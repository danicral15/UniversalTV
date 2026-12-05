package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class StreamResolverTest {
    Catalog.Entry e(String id,String cat,String year,String url){return new Catalog.Entry("Same title",cat,"",url.isEmpty()?"metadata":"media",url.isEmpty()?Collections.emptyList():Collections.singletonList(url),id,"",year,"","");}
    @Test public void exactIdNotTitle(){Catalog.Entry a=e("imdb:tt1234567","movies","2020","");assertEquals(1,StreamResolver.local(a,Arrays.asList(e("imdb:tt1234567","movies","2020","https://example.org/a.mp4"),e("imdb:tt7654321","movies","2020","https://example.org/b.mp4"),e("imdb:tt1234567","movies","2021","https://example.org/c.mp4"))).size());}
    @Test public void episode(){assertEquals("tt1234567:2:5",StreamResolver.streamId(e("imdb:tt1234567:2:5","series","","")));assertEquals("",StreamResolver.type(e("imdb:tt1234567","series","",""),"tt1234567"));}
    @Test public void manifestFilters() throws Exception {StreamResolver.Addon a=new StreamResolver.Addon("https://example.org/manifest.json","{\"id\":\"test\",\"name\":\"Test\",\"version\":\"1.0.0\",\"resources\":[{\"name\":\"stream\",\"types\":[\"movie\"],\"idPrefixes\":[\"tt\"]}]}");assertTrue(a.supports("movie","tt1234567"));assertFalse(a.supports("series","tt1234567:1:1"));assertFalse(a.supports("movie","mal:1"));}
    @Test public void directOnly() throws Exception {assertEquals(1,StreamResolver.parseStreams("{\"streams\":[{\"url\":\"https://example.org/a.mp4\"},{\"url\":\"http://example.org/b.mp4\"},{\"infoHash\":\"fake\"},{\"url\":\"https://example.org/x\",\"behaviorHints\":{\"proxyHeaders\":{}}}]}","Test").size());}
    @Test public void preferStableThenLanguage(){List<StreamResolver.Candidate> c=Arrays.asList(new StreamResolver.Candidate("https://example.org/a","A","Latino 1080p"),new StreamResolver.Candidate("https://example.org/b","B","English 720p"),new StreamResolver.Candidate("https://example.org/c","C","Latino 720p"));Map<String,Integer> f=Collections.singletonMap(c.get(0).url,1);assertEquals(c.get(2).url,StreamResolver.rank(c,f,1080,true).get(0).url);}
}
