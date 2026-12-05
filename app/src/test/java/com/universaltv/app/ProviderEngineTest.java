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
}
