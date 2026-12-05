package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class PeerTubeProviderTest {
 @Test public void catalogThenResolve() throws Exception {
 String b=PeerTubeProvider.base("https://example.org/"),id="12345678-1234-1234-1234-123456789012";
 String video="{\"uuid\":\""+id+"\",\"name\":\"Fixture\",\"privacy\":{\"id\":1}}";
 List<Catalog.Entry> e=PeerTubeProvider.search(b,"","documentaries",0,u->"{\"data\":["+video+"]}");
 assertEquals(1,e.size());assertTrue(e.get(0).urls.isEmpty());
 assertEquals(1,PeerTubeProvider.streams(e.get(0),b,u->video.substring(0,video.length()-1)+",\"streamingPlaylists\":[{\"playlistUrl\":\"https://example.org/a.m3u8\"}]}").size());
 assertTrue(PeerTubeProvider.streams(e.get(0),"https://other.example.org",u->"{}").isEmpty());
 }
}
