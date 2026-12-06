package com.universaltv.app;
import org.junit.Test;
import org.json.*;
import static org.junit.Assert.*;
public class ExtensionScriptTest {
    private String fixture(String code)throws Exception{
        JSONObject source=new JSONObject().put("id","lesson").put("name","Lección").put("video","https://example.org/lesson.mp4");
        return new JSONObject().put("format","UniversalTV-Extension").put("schema",2).put("id","education.js").put("name","Education").put("rights","Own media").put("producer","javascript").put("version",1).put("input",new JSONArray().put(source)).put("script",code).toString();
    }
    @Test public void transformsToExistingPackage()throws Exception{
        String raw=ExtensionScript.normalize(fixture("return input.map(function(x){return {id:x.id,title:x.name,category:'documentaries',urls:[x.video]};});"));
        ExtensionPackage p=ExtensionPackage.parse(raw);
        assertEquals("javascript",p.producer);assertEquals("education.js",p.id);assertEquals(1,p.entries.size());assertEquals("https://example.org/lesson.mp4",p.entries.get(0).urls.get(0));
    }
    @Test public void rejectsNewDestination()throws Exception{
        try{ExtensionScript.normalize(fixture("return [{id:'x',title:'x',category:'movies',urls:['https://other.example/a.mp4']}];"));fail();}catch(java.io.IOException expected){}
    }
    @Test public void blocksJavaInterop()throws Exception{
        try{ExtensionScript.normalize(fixture("return java.lang.System.getProperties();"));fail();}catch(java.io.IOException expected){}
    }
    @Test(timeout=5000) public void stopsInfiniteLoop()throws Exception{
        try{ExtensionScript.normalize(fixture("while(true){}"));fail();}catch(java.io.IOException expected){}
    }
}
