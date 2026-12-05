package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class ProviderEngineTest {
 @Test public void stableIdMergesMetadataAndPlayback(){var m=ProviderEngine.meta("Película","movies","Sinopsis","tmdb:movie:1","https://example.org/p.jpg","2020","Other title","TMDB");var p=new Catalog.Entry("Película","movies","","media",Arrays.asList("https://example.org/film.mp4"),"tmdb:movie:1","","","","");var r=Catalog.combine(Arrays.asList(m,p));assertEquals(1,r.size());assertEquals("media",r.get(0).type);assertEquals("Sinopsis",r.get(0).description);assertEquals(1,r.get(0).urls.size());}
 @Test public void groupsChannelAlternatives(){String raw="#EXTM3U\n#EXTINF:-1 tvg-id=\"one\",Canal\nhttps://example.org/a\n#EXTINF:-1 tvg-id=\"one\",Canal\nhttps://example.org/b\n";var r=Catalog.combine(Catalog.parseM3u(raw,"tv","https://example.org/list"));assertEquals(1,r.size());assertEquals(2,r.get(0).urls.size());}
 @Test public void metadataCannotSmuggleUrls()throws Exception{var r=Catalog.parseJson("[{\"title\":\"Anime\",\"category\":\"anime\",\"type\":\"metadata\",\"urls\":[\"https://example.org/a\"]}]");assertTrue(r.get(0).urls.isEmpty());assertEquals("metadata",r.get(0).type);}
 @Test public void manifestRejectsCrossDomain()throws Exception{try{ProviderEngine.manifest("{\"schema\":1,\"version\":1,\"format\":\"UniversalTV\",\"name\":\"Test\",\"rights\":\"Test only\",\"catalog\":\"https://other.example.org/a\"}","https://example.org/manifest.json",u->{throw new AssertionError();});fail();}catch(java.io.IOException expected){}}
 @Test public void jikanHasNoPlayback()throws Exception{var a=ProviderEngine.jikan("{\"data\":[{\"mal_id\":7,\"title\":\"Example\",\"title_japanese\":\"日本語\"}]}");assertEquals("mal:7",a.get(0).id());assertTrue(a.get(0).searchText().contains("日本語"));assertTrue(a.get(0).urls.isEmpty());}
 @Test public void sourceRankMovesFailedToEnd()throws Exception{var dir=java.nio.file.Files.createTempDirectory("utv").toFile();try(ProviderEngine e=new ProviderEngine(dir)){e.record("a",false);assertEquals(Arrays.asList("b","a"),e.rank(Arrays.asList("a","b")));e.record("a",true);assertEquals(Arrays.asList("a","b"),e.rank(Arrays.asList("a","b")));}}

 @Test public void manifestTwoUnifiesOffers()throws Exception{
    String manifest="{\"schema\":2,\"version\":1,\"format\":\"UniversalTV\",\"name\":\"Fixture\",\"rights\":\"Test only\",\"catalogs\":[{\"url\":\"https://example.org/a.json\"},{\"url\":\"https://example.org/b.json\"}]}";
    List<Catalog.Entry> results=ProviderEngine.manifest(manifest,"https://example.org/manifest.json",u->"[{\"title\":\"Fixture\",\"category\":\"movies\",\"id\":\"fixture:1\",\"urls\":[\""+(u.endsWith("a.json")?"https://example.org/a.mp4":"https://example.org/b.mp4")+"\"]}]");
    assertEquals(1,results.size());assertEquals(2,results.get(0).urls.size());
 }
 @Test public void manifestTwoValidatesAllBeforeNetwork()throws Exception{
    String manifest="{\"schema\":2,\"version\":1,\"format\":\"UniversalTV\",\"name\":\"Fixture\",\"rights\":\"Test only\",\"catalogs\":[{\"url\":\"https://example.org/a.json\"},{\"url\":\"https://example.org:8443/b.json\"}]}";
    try{ProviderEngine.manifest(manifest,"https://example.org/manifest.json",u->{throw new AssertionError("unexpected fetch");});fail();}catch(java.io.IOException expected){}
 }
 @Test public void manifestTwoRejectsMissingRights()throws Exception{
    try{ProviderEngine.manifest("{\"schema\":2,\"version\":1,\"format\":\"UniversalTV\",\"name\":\"Fixture\",\"catalogs\":[]}","https://example.org/manifest.json",u->{throw new AssertionError();});fail();}catch(java.io.IOException expected){}
 }
 @Test public void manifestTwoDeduplicatesRequests()throws Exception{
    String manifest="{\"schema\":2,\"version\":1,\"format\":\"UniversalTV\",\"name\":\"Fixture\",\"rights\":\"Test only\",\"catalogs\":[{\"url\":\"https://example.org/a.json\"},{\"url\":\"https://example.org/a.json\"}]}";
    java.util.concurrent.atomic.AtomicInteger calls=new java.util.concurrent.atomic.AtomicInteger();
    ProviderEngine.manifest(manifest,"https://example.org/manifest.json",u->{calls.incrementAndGet();return "[]";});
    assertEquals(1,calls.get());
 }

 @Test public void tmdbTelevisionMetadata()throws Exception{
    List<Catalog.Entry> rows=ProviderEngine.tmdbTv("{\"results\":[{\"id\":123,\"name\":\"Serie de prueba\",\"original_name\":\"Example show\",\"first_air_date\":\"2020-01-01\",\"poster_path\":\"/p.jpg\",\"overview\":\"Sinopsis\",\"url\":\"https://example.org/stream.mp4\"}]}");
    assertEquals(1,rows.size());Catalog.Entry e=rows.get(0);assertEquals("tmdb:tv:123",e.id());assertEquals("series",e.category);assertEquals("2020",e.year);assertEquals("metadata",e.type);assertTrue(e.urls.isEmpty());assertTrue(e.searchText().contains("example show"));
 }
 @Test public void tmdbTelevisionRejectsAdultAndInvalidIds()throws Exception{
    assertTrue(ProviderEngine.tmdbTv("{\"results\":[{\"id\":123,\"name\":\"Adult\",\"adult\":true},{\"id\":\"bad\",\"name\":\"Bad\"}]}").isEmpty());
 }
}
