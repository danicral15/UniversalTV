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
    @Test public void masterManifest(){String s="#EXTM3U\n#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID=\"a\"\n#EXT-X-MEDIA:TYPE=SUBTITLES,GROUP-ID=\"s\"\n#EXT-X-STREAM-INF:BANDWIDTH=1000\nlow.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=2000\nhigh.m3u8\n";String info=MediaProbe.manifestInfo(MediaProbe.Kind.HLS,s.getBytes(StandardCharsets.UTF_8));assertTrue(info.contains("2 variantes"));assertTrue(info.contains("1 pistas de audio"));assertTrue(info.contains("1 de subtítulos"));}
    @Test public void mediaManifest(){String s="#EXTM3U\n#EXT-X-KEY:METHOD=AES-128,URI=\"key\"\n#EXTINF:5,\nsegment.ts\n#EXT-X-ENDLIST\n";String info=MediaProbe.manifestInfo(MediaProbe.Kind.HLS,s.getBytes(StandardCharsets.UTF_8));assertTrue(info.contains("finalizada"));assertTrue(info.contains("cifrado declarado"));}
    @Test public void clearManifest(){String s="#EXTM3U\n#EXT-X-KEY:METHOD=NONE\n#EXTINF:5,\nsegment.ts\n";String info=MediaProbe.manifestInfo(MediaProbe.Kind.HLS,s.getBytes(StandardCharsets.UTF_8));assertTrue(info.contains("lista abierta"));assertFalse(info.contains("cifrado declarado"));}
    @Test public void dashManifest(){String s="<MPD type=\"dynamic\"><Period><ContentProtection schemeIdUri=\"urn:example\"/></Period></MPD>";String info=MediaProbe.manifestInfo(MediaProbe.Kind.DASH,s.getBytes(StandardCharsets.UTF_8));assertTrue(info.contains("dinámico"));assertTrue(info.contains("protección declarada"));}
    @Test public void incompleteManifest(){assertTrue(MediaProbe.manifestInfo(MediaProbe.Kind.HLS,"#EXTM3U\n#EXT-X-VERSION:3\n".getBytes(StandardCharsets.UTF_8)).contains("parcial"));}
}
