package com.universaltv.app;
import org.junit.Test;
import org.json.*;
import java.util.*;
import static org.junit.Assert.*;
public class ArchiveCinemaSearchTest{
    @Test public void onlyValidIds()throws Exception{
        assertEquals(Arrays.asList("abc","def"),ArchiveCinemaSearch.ids("{\"response\":{\"docs\":[{\"identifier\":\"abc\"},{\"identifier\":\"../x\"},{\"identifier\":\"abc\"},{\"identifier\":\"def\"}]}}"));
    }
    @Test public void checksMetadataBeforeReturningVideo()throws Exception{
        String raw="{\"metadata\":{\"identifier\":\"abc\",\"title\":\"Example\",\"mediatype\":\"movies\",\"creator\":\"Author\",\"licenseurl\":\"https://creativecommons.org/licenses/by/4.0/\"},\"files\":[{\"name\":\"movie.mp4\",\"size\":\"1000000\"}]}";
        List<Catalog.Entry> out=ArchiveCinemaSearch.query("",1,u->u.contains("advancedsearch.php")?"{\"response\":{\"docs\":[{\"identifier\":\"abc\"},{\"identifier\":\"def\"}]}}":u.endsWith("/abc")?raw:"{}");
        assertEquals(1,out.size());assertEquals("https://archive.org/download/abc/movie.mp4",out.get(0).urls.get(0));
    }
    @Test public void missingLicenseDoesNotProduceStream()throws Exception{
        String raw="{\"metadata\":{\"identifier\":\"abc\",\"title\":\"Example\",\"mediatype\":\"movies\"},\"files\":[{\"name\":\"movie.mp4\",\"size\":\"1000000\"}]}";
        assertTrue(ArchiveFilmProvider.discover("abc",raw).isEmpty());
    }
}
