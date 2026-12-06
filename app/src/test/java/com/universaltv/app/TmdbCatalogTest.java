package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class TmdbCatalogTest{
 @Test public void officialRoutes()throws Exception{
  assertTrue(TmdbCatalog.url("movie","",1,"demo").startsWith("https://api.themoviedb.org/3/movie/popular?"));
  assertTrue(TmdbCatalog.url("tv","",1,"demo").contains("/tv/popular?"));
  String u=TmdbCatalog.url("multi","cine & tv",2,"demo");
  assertTrue(u.contains("/search/multi?"));assertTrue(u.contains("language=es-ES"));assertTrue(u.contains("page=2"));assertTrue(u.contains("%26"));
 }
 @Test public void separatesMoviesAndSeriesAndSkipsPeople()throws Exception{
  List<Catalog.Entry> entries=TmdbCatalog.parse("{\"results\":[{\"id\":12,\"media_type\":\"movie\",\"title\":\"Film\",\"poster_path\":\"/abc.jpg\",\"overview\":\"Sinopsis\"},{\"id\":12,\"media_type\":\"tv\",\"name\":\"Series\"},{\"id\":13,\"media_type\":\"person\",\"name\":\"Person\"},{\"id\":14,\"media_type\":\"movie\",\"title\":\"Adult\",\"adult\":true}]}","multi");
  assertEquals(2,entries.size());assertEquals("tmdb:movie:12",entries.get(0).id());assertEquals("tmdb:tv:12",entries.get(1).id());assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg",entries.get(0).poster);
  assertEquals("Sinopsis",entries.get(0).description);assertTrue(entries.get(0).urls.isEmpty());
 }
 @Test public void invalidIdsAndPostersRejected()throws Exception{
  assertEquals("",TmdbCatalog.poster("//example.org/a.jpg"));
  assertTrue(TmdbCatalog.parse("{\"results\":[{\"id\":0,\"title\":\"Invalid\"},{\"id\":\"abc\",\"title\":\"Invalid\"}]}","movie").isEmpty());
 }
}
