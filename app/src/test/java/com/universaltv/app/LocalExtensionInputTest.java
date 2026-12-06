package com.universaltv.app;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class LocalExtensionInputTest{
    @Test public void sampleIsValid()throws Exception{
        ExtensionPackage p=LocalExtensionInput.parse(LocalExtensionInput.sample());
        assertEquals("demo.local.sample",p.id);assertEquals(1,p.entries.size());
        assertEquals(p.id,ExtensionPackage.parse(p.encode()).id);
    }
    @Test public void handlesBom()throws Exception{
        assertEquals("demo.local.sample",LocalExtensionInput.parse("\uFEFF"+LocalExtensionInput.sample()).id);
    }
    @Test public void rejectsInventoryWithSpecificReason()throws Exception{
        try{LocalExtensionInput.parse("{\"format\":\"UniversalTV-ProviderRegistry\",\"providers\":[]}");fail();}
        catch(IOException e){assertTrue(LocalExtensionInput.error(e).contains("inventario"));}
    }
    @Test public void rejectsInvalidJson()throws Exception{
        try{LocalExtensionInput.parse("not json");fail();}
        catch(IOException e){assertTrue(LocalExtensionInput.error(e).contains("JSON válido"));}
    }
    @Test public void rejectsMissingField()throws Exception{
        try{LocalExtensionInput.parse("{\"format\":\"UniversalTV-Extension\",\"schema\":1}");fail();}
        catch(IOException e){assertEquals("Falta el campo obligatorio: id",LocalExtensionInput.error(e));}
    }
}
