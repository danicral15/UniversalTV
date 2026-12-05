package com.universaltv.app;
import java.util.*;
import java.util.concurrent.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class OpenFilmAddonTest {
    @Test public void exactFilmResolution()throws Exception {
        Map<String,Integer> offsets=new HashMap<>();
        List<Catalog.Entry> movies=AddonCatalog.queryOne(OpenFilmAddon.MANIFEST,"movies","",false,offsets,OpenFilmAddon::response);
        assertEquals(3,movies.size());
        Catalog.Entry sintel=movies.stream().filter(x->x.id().equals("imdb:tt1727587")).findFirst().get();
        assertTrue(sintel.urls.isEmpty());
        ExecutorService pool=Executors.newFixedThreadPool(2);
        try{
            List<StreamResolver.Candidate> streams=StreamResolver.resolve(sintel,Collections.emptyList(),Collections.singletonList(OpenFilmAddon.MANIFEST),"",OpenFilmAddon::response,pool,new ConcurrentHashMap<>());
            assertEquals(2,streams.size());
            assertTrue(streams.get(0).url.contains("/sintel"));
            Catalog.Entry unrelated=new Catalog.Entry("Unrelated","movies","","metadata",Collections.emptyList(),"imdb:tt9999999","","","","");
            assertTrue(StreamResolver.resolve(unrelated,Collections.emptyList(),Collections.singletonList(OpenFilmAddon.MANIFEST),"",OpenFilmAddon::response,pool,new ConcurrentHashMap<>()).isEmpty());
        }finally{pool.shutdownNow();}
    }
}
