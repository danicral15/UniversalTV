package com.universaltv.app;
import org.junit.Test;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.Assert.*;
public class StreamResolverConcurrencyTest {
    @Test public void returnsCompletedSourcesAndKeepsCorrectIdentity()throws Exception{
        Catalog.Entry e=new Catalog.Entry("Example","movies","","metadata",Collections.emptyList(),"imdb:tt1234567","","2020","","");
        ExecutorService pool=Executors.newFixedThreadPool(2);
        try{
            List<StreamResolver.Candidate> out=StreamResolver.resolve(e,Collections.emptyList(),Arrays.asList("https://a.example/manifest.json","https://b.example/manifest.json"),"",u->{
                if(u.endsWith("manifest.json"))return "{\"name\":\"Provider\",\"id\":\"example\",\"version\":\"1.0.0\",\"resources\":[\"stream\"],\"types\":[\"movie\"]}";
                assertTrue(u.endsWith("/stream/movie/tt1234567.json"));
                return "{\"streams\":[{\"url\":\"https://video.example/film.mp4\"}]}";
            },pool,new ConcurrentHashMap<>());
            assertEquals(2,out.size());assertEquals(1,StreamResolver.rank(out,Collections.emptyMap(),0,false).size());
        }finally{pool.shutdownNow();}
    }
}
