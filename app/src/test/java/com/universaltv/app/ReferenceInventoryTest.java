package com.universaltv.app;
import org.junit.Test;
import org.json.*;
import static org.junit.Assert.*;
public class ReferenceInventoryTest {
    @Test public void inventoryStaysInert()throws Exception{
        JSONArray out=ReferenceInventory.parse("{\"format\":\"UniversalTV-ReferenceInventory\",\"schema\":1,\"repositories\":[{\"name\":\"Example\",\"repository_url\":\"https://github.com/example/demo\",\"enabled\":true}]}");
        assertEquals(1,out.length());assertEquals("example/demo",out.getJSONObject(0).getString("repository"));assertFalse(out.getJSONObject(0).has("enabled"));
    }
    @Test public void registryDropsExecutableFields()throws Exception{
        JSONArray out=ReferenceInventory.parse("{\"format\":\"UniversalTV-ProviderRegistry\",\"schema\":3,\"providers\":[{\"repository\":\"example/demo\",\"entrypoint\":\"main\",\"runtime\":\"python\"}]}");
        assertFalse(out.getJSONObject(0).has("entrypoint"));assertFalse(out.getJSONObject(0).has("runtime"));
    }
    @Test public void rejectsNonRepo()throws Exception{
        try{ReferenceInventory.parse("{\"format\":\"UniversalTV-ProviderRegistry\",\"schema\":3,\"providers\":[{\"repository\":\"https://other.example/demo\"}]}");fail();}catch(java.io.IOException expected){}
    }
    @Test public void preservesDocumentaryMetadataOnly()throws Exception{
        JSONArray out=ReferenceInventory.parse("{\"format\":\"UniversalTV-ReferenceInventory\",\"schema\":1,\"repositories\":[{\"repository_url\":\"https://github.com/example/demo\",\"license_detected\":\"MIT\",\"language\":\"Java\",\"enabled\":true}]}");
        assertEquals("MIT",out.getJSONObject(0).getString("license_detected"));assertFalse(out.getJSONObject(0).has("enabled"));
    }
    @Test public void deduplicates()throws Exception{
        JSONArray out=ReferenceInventory.parse("{\"format\":\"UniversalTV-ProviderRegistry\",\"schema\":3,\"providers\":[{\"repository\":\"example/demo\"},{\"repository\":\"Example/Demo\"}]}");
        assertEquals(1,out.length());
    }
}
