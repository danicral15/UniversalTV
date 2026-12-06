package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class TmdbExploreTest{
    @Test public void correctRoutes()throws Exception{
        assertTrue(TmdbExplore.url("movies","day",0,1,"demo").contains("/trending/movie/day?"));
        assertTrue(TmdbExplore.url("series","upcoming",0,2,"demo").contains("/tv/airing_today?"));
        assertTrue(TmdbExplore.url("movies","genre",28,1,"demo").contains("with_genres=28"));
        assertTrue(TmdbExplore.genreUrl("series","demo").contains("/genre/tv/list?"));
    }
    @Test public void neverInventsPlayback()throws Exception{
        TmdbExplore.Page p=TmdbExplore.parse("movies","{\"total_pages\":3,\"results\":[{\"id\":1,\"title\":\"Example\",\"vote_average\":8.1,\"vote_count\":5,\"release_date\":\"2024-01-01\"},{\"id\":2,\"title\":\"Adult\",\"adult\":true}]}");
        assertEquals(1,p.rows.size());assertEquals("metadata",p.rows.get(0).type);assertTrue(p.rows.get(0).urls.isEmpty());
        assertEquals("8.1/10",p.ratings.get(0));assertEquals(3,p.totalPages);
    }
    @Test public void genreNamesFromApi()throws Exception{
        assertEquals("Acción",TmdbExplore.genres("{\"genres\":[{\"id\":28,\"name\":\"Acción\"}]}").get(0).name);
    }
    @Test public void rejectsUnknownMode()throws Exception{
        try{TmdbExplore.url("movies","other",0,1,"demo");fail();}catch(IllegalArgumentException expected){}
    }
}
