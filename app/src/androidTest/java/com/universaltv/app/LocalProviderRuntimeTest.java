package com.universaltv.app;
import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.net.*;
import java.util.*;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class LocalProviderRuntimeTest {
 @Test public void loopbackAndThreeModules()throws Exception{
    Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
    try(LocalProviderRuntime runtime=new LocalProviderRuntime(c)){
        runtime.start();
        URI base=URI.create(runtime.base());assertEquals("127.0.0.1",base.getHost());assertTrue(base.getPort()>0);
        for(String id:Arrays.asList("java","javascript","python")){
            List<Catalog.Entry> rows=runtime.catalog(id);assertFalse("Empty "+id,rows.isEmpty());
            assertEquals("media",rows.get(0).type);assertTrue(Catalog.valid(rows.get(0).urls.get(0)));
        }
        HttpURLConnection unauthorized=(HttpURLConnection)new URL("http://127.0.0.1:"+base.getPort()+"/wrong/java").openConnection(Proxy.NO_PROXY);
        unauthorized.setConnectTimeout(3000);unauthorized.setReadTimeout(3000);
        try{assertEquals(404,unauthorized.getResponseCode());}finally{unauthorized.disconnect();}
    }
 }
}
