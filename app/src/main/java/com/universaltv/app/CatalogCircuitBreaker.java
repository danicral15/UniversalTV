package com.universaltv.app;

import java.util.HashMap;
import java.util.Map;

/** Per-catalog bounded retry policy; no automatic request retries. */
final class CatalogCircuitBreaker {
    static final int THRESHOLD=2;
    static final long INITIAL_MS=30_000L, MAX_MS=300_000L;
    private static final class State { int failures; long until; boolean inFlight; }
    private final Map<String,State> states=new HashMap<>();
    synchronized boolean acquire(String name,long now){
        State s=states.computeIfAbsent(name,k->new State());
        if(s.inFlight||now<s.until)return false;
        s.inFlight=true;return true;
    }
    synchronized void complete(String name,boolean success,long now){
        State s=states.get(name);if(s==null||!s.inFlight)return;
        s.inFlight=false;
        if(success){states.remove(name);return;}
        s.failures=Math.min(THRESHOLD+10,s.failures+1);
        if(s.failures>=THRESHOLD){
            long delay=Math.min(MAX_MS,INITIAL_MS*(1L<<Math.min(10,s.failures-THRESHOLD)));
            s.until=now+delay;
        }
    }
    synchronized long remainingSeconds(String name,long now){
        State s=states.get(name);return s==null?0:(Math.max(0,s.until-now)+999)/1000;
    }
}
