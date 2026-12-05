package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class ScriptLabTest {
 @Test public void localExtensionProducesThreeSamples()throws Exception{
   List<Catalog.Entry> rows=ScriptLab.entries();assertEquals(3,rows.size());
   assertTrue(rows.stream().allMatch(e->e.id().startsWith("scriptlab:")&&e.urls.size()==1&&Catalog.valid(e.urls.get(0))));
 }
 @Test public void networkAndJavaAreNotExposed(){
   assertEquals("undefined,undefined,undefined,undefined",ScriptLab.evaluateFixture("[typeof fetch,typeof XMLHttpRequest,typeof Packages,typeof java].join(',')"));
 }
 @Test(expected=IllegalArgumentException.class) public void noUnregisteredMedia()throws Exception{ScriptLab.decode("[\"https://example.org/a.mp4\"]");}
 @Test public void repeatedSampleDeduplicated()throws Exception{assertEquals(1,ScriptLab.decode("[\"hls\",\"hls\"]").size());}
 @Test(expected=IllegalStateException.class,timeout=6000) public void infiniteLoopLimited(){ScriptLab.evaluateFixture("while(true){}");}
}
