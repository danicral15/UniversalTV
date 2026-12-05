package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class IndexedSearchTest {
 @Test public void normalizesAndEscapes(){assertEquals("\"pelicula\"* \"accion\"*",BuiltinStore.searchExpression("Película: acción"));assertEquals("",BuiltinStore.searchExpression("\"*")); }
}
