package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
public class MediaProbeTest {
    private MediaProbe.Kind d(String mime,String s){return MediaProbe.detect(mime,s.getBytes(StandardCharsets.UTF_8));}
    @Test public void hls(){assertEquals(MediaProbe.Kind.HLS,d("", "#EXTM3U\n#EXT-X-TARGETDURATION:5\n"));}
    @Test public void m3u(){assertEquals(MediaProbe.Kind.M3U,d("application/vnd.apple.mpegurl","#EXTM3U\n#EXTINF:-1,News\nhttps://example.org/live"));}
    @Test public void dash(){assertEquals(MediaProbe.Kind.DASH,d("","<?xml version=\"1.0\"?><MPD type=\"static\">"));}
    @Test public void html(){assertEquals(MediaProbe.Kind.HTML,d("video/mp4","<!DOCTYPE HTML><html>Login"));}
    @Test public void mp4(){assertEquals(MediaProbe.Kind.MP4,d("application/octet-stream","0000ftypisom"));}
    @Test public void json(){assertEquals(MediaProbe.Kind.JSON,d("","[{\"title\":\"A\"}]"));}
    @Test public void access(){assertTrue(MediaProbe.httpReason(401).contains("Autenticación"));assertTrue(MediaProbe.httpReason(403).contains("no confirmada"));}
}
