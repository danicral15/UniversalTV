package com.universaltv.app;

import org.junit.Test;
import static org.junit.Assert.*;

public class CatalogCircuitBreakerTest {
    @Test public void failuresDoNotBlockOtherProviders(){
        CatalogCircuitBreaker b=new CatalogCircuitBreaker();
        assertTrue(b.acquire("a",0));b.complete("a",false,0);
        assertTrue(b.acquire("a",1));b.complete("a",false,1);
        assertFalse(b.acquire("a",2));assertTrue(b.acquire("b",2));
        assertEquals(30,b.remainingSeconds("a",2));
    }
    @Test public void probeSuccessResetsFailures(){
        CatalogCircuitBreaker b=new CatalogCircuitBreaker();
        assertTrue(b.acquire("a",0));b.complete("a",false,0);
        assertTrue(b.acquire("a",1));b.complete("a",false,1);
        assertTrue(b.acquire("a",30001));assertFalse(b.acquire("a",30001));
        b.complete("a",true,30002);
        assertTrue(b.acquire("a",30003));b.complete("a",false,30003);
        assertTrue(b.acquire("a",30004));
    }
    @Test public void repeatedFailuresIncreasePause(){
        CatalogCircuitBreaker b=new CatalogCircuitBreaker();
        assertTrue(b.acquire("a",0));b.complete("a",false,0);
        assertTrue(b.acquire("a",1));b.complete("a",false,1);
        assertTrue(b.acquire("a",30001));b.complete("a",false,30001);
        assertEquals(60,b.remainingSeconds("a",30001));
    }
}
