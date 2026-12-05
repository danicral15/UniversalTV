package com.universaltv.app;
import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.*;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class BuiltinStoreTest {
 @Test public void snapshotPagingAndAlternatives()throws Exception{
 Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();BuiltinStore db=new BuiltinStore(c);
 String provider="fixture-test-a",other="fixture-test-b";Set<String> off=new HashSet<>();
 try{
 List<Catalog.Entry> records=new ArrayList<>();
 for(int i=0;i<2000;i++)records.add(new Catalog.Entry("FixtureUT "+i,"tv","","metadata",Collections.emptyList(),"fixtureUT:"+i,"","","country:CO",""));
 db.replace(provider,records);
 db.replace(other,Collections.singletonList(new Catalog.Entry("FixtureUT 0","tv","","media",Collections.singletonList("https://example.org/a.m3u8"),"fixtureUT:0","","","","")));
 assertEquals(2000,db.count("tv","FixtureUT",false,off));
 assertEquals(1,db.count("tv","FixtureUT",true,off));
 assertEquals(40,db.page("tv","FixtureUT",0,40,false,off).size());
 assertEquals(40,db.page("tv","FixtureUT",40,40,false,off).size());
 assertEquals(1,db.byId("fixtureUT:0",off).get(0).urls.size());
 db.error(provider,"fixture failure");assertEquals(2000,db.count("tv","FixtureUT",false,off));
 off.add(other);assertTrue(db.byId("fixtureUT:0",off).get(0).urls.isEmpty());
 }finally{db.replace(provider,Collections.emptyList());db.replace(other,Collections.emptyList());db.close();}
 }
}
