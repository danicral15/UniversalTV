package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class AddonRepositoryTest {
    @Test public void dataOnly()throws Exception{assertEquals(Collections.singletonList("https://example.org/manifest.json"),AddonRepository.parse("{\"format\":\"UniversalTV-Repository\",\"schema\":1,\"manifests\":[\"https://example.org/manifest.json\",\"https://example.org/manifest.json\",\"http://example.org/manifest.json\",\"https://example.org/script.js\",\"https://example.org/manifest.json?secret=1\"]}"));}
}
