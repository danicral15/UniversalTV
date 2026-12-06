package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.json.*;
public class ExtensionPackageTest {
    static String fixture(String id,int version,JSONObject deps)throws Exception{
        JSONObject row=new JSONObject().put("id","demo").put("title","Demo").put("category","documentaries").put("urls",new JSONArray().put("https://example.org/demo.mp4"));
        return new JSONObject().put("format","UniversalTV-Extension").put("schema",1).put("id",id).put("name","Test").put("rights","Test data").put("producer","go").put("version",version).put("dependencies",deps).put("entries",new JSONArray().put(row)).toString();
    }
    @Test public void roundTrip()throws Exception{
        ExtensionPackage p=ExtensionPackage.parse(fixture("demo.test",1,new JSONObject()));assertEquals("extension:demo.test:demo",p.entries.get(0).id());assertEquals(p.entries.get(0).id(),ExtensionPackage.parse(p.encode()).entries.get(0).id());
    }
    @Test public void missingDependency()throws Exception{
        ExtensionPackage p=ExtensionPackage.parse(fixture("demo.test",1,new JSONObject().put("base.test",2)));
        try{ExtensionManager.validateDeps(p,Collections.emptyMap(),new HashSet<>());fail();}catch(java.io.IOException expected){}
    }
    @Test public void executablePayloadRejected()throws Exception{
        JSONObject o=new JSONObject(fixture("demo.test",1,new JSONObject())).put("script","evil");
        try{ExtensionPackage.parse(o.toString());fail();}catch(java.io.IOException expected){}
    }
}
