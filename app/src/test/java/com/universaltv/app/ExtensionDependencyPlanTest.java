package com.universaltv.app;
import org.junit.Test;
import java.io.IOException;
import java.util.*;
import static org.junit.Assert.*;

public class ExtensionDependencyPlanTest {
    private static ExtensionManager.Installed p(String id,int v,boolean active,String dep,int min){
        Map<String,Integer> deps=new LinkedHashMap<>();
        if(dep!=null)deps.put(dep,min);
        return new ExtensionManager.Installed(new ExtensionPackage(id,id,"Contenido propio","json",v,deps,Collections.emptyList()),"https://example.org/"+id+".json",active);
    }
    @Test public void dependenciesBeforeRoot()throws Exception{
        Map<String,ExtensionManager.Installed> map=new LinkedHashMap<>();
        map.put("aa",p("aa",1,false,"bb",1));map.put("bb",p("bb",1,false,"cc",2));map.put("cc",p("cc",2,false,null,0));
        assertEquals(Arrays.asList("cc","bb","aa"),ExtensionManager.activationPlan("aa",map));
    }
    @Test public void skipsActivePackage()throws Exception{
        Map<String,ExtensionManager.Installed> map=new LinkedHashMap<>();
        map.put("aa",p("aa",1,false,"bb",1));map.put("bb",p("bb",1,true,null,0));
        assertEquals(Collections.singletonList("aa"),ExtensionManager.activationPlan("aa",map));
    }
    @Test public void blocksMissingDependency()throws Exception{
        Map<String,ExtensionManager.Installed> map=new LinkedHashMap<>();map.put("aa",p("aa",1,false,"bb",1));
        try{ExtensionManager.activationPlan("aa",map);fail();}catch(IOException e){assertTrue(e.getMessage().contains("Falta instalar"));}
    }
    @Test public void blocksOldVersion()throws Exception{
        Map<String,ExtensionManager.Installed> map=new LinkedHashMap<>();map.put("aa",p("aa",1,false,"bb",2));map.put("bb",p("bb",1,false,null,0));
        try{ExtensionManager.activationPlan("aa",map);fail();}catch(IOException e){assertTrue(e.getMessage().contains("Actualiza"));}
    }
    @Test public void blocksCycle()throws Exception{
        Map<String,ExtensionManager.Installed> map=new LinkedHashMap<>();map.put("aa",p("aa",1,false,"bb",1));map.put("bb",p("bb",1,false,"aa",1));
        try{ExtensionManager.activationPlan("aa",map);fail();}catch(IOException e){assertTrue(e.getMessage().contains("circular"));}
    }
}
