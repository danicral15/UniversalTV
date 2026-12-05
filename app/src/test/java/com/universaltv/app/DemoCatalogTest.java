package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class DemoCatalogTest {
 @Test public void federation(){assertEquals(2400,DemoCatalog.offers().size());assertEquals(1200,DemoCatalog.entries().size());for(String cat:Arrays.asList("movies","series","anime"))assertEquals(400,DemoCatalog.entries().stream().filter(e->e.category.equals(cat)).count());}
 @Test public void distinctIdsAndLabels(){Set<String> ids=new HashSet<>();for(Catalog.Entry e:DemoCatalog.entries()){assertTrue(ids.add(e.id()));assertTrue(e.title.startsWith("DEMO"));assertTrue(e.description.contains("Ficha ficticia"));assertTrue(e.credit.contains("CC BY"));assertTrue(e.urls.stream().allMatch(Catalog::valid));}}
 @Test public void alternatives(){Catalog.Entry e=DemoCatalog.entries().get(6);List<StreamResolver.Candidate> ranked=StreamResolver.rank(DemoCatalog.sources(e),Collections.emptyMap(),0,false);assertEquals(2,ranked.size());assertNotEquals(ranked.get(0).provider,ranked.get(1).provider);Map<String,Integer> failures=Collections.singletonMap(ranked.get(0).url,1);assertEquals(ranked.get(1).url,StreamResolver.rank(ranked,failures,0,false).get(0).url);}
 @Test public void noFakeAlternatives(){assertEquals(1,StreamResolver.rank(DemoCatalog.sources(DemoCatalog.entries().get(0)),Collections.emptyMap(),0,false).size());}
}
