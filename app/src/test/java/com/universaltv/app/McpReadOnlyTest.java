package com.universaltv.app;
import org.junit.Test;
import org.json.*;
import static org.junit.Assert.*;
public class McpReadOnlyTest {
    @Test public void requestIsOnlyHandshake()throws Exception{
        assertEquals("initialize",McpReadOnly.initialize().getString("method"));
        assertEquals("notifications/initialized",McpReadOnly.initialized().getString("method"));
        assertFalse(McpReadOnly.initialized().has("id"));
    }
    @Test public void validatesResult()throws Exception{
        String raw="{\"jsonrpc\":\"2.0\",\"id\":1,\"result\":{\"protocolVersion\":\"2025-06-18\",\"serverInfo\":{\"name\":\"test\",\"version\":\"1\"},\"capabilities\":{}}}";
        assertEquals("test",McpReadOnly.validate(raw).getJSONObject("serverInfo").getString("name"));
    }
    @Test public void rejectsError()throws Exception{
        try{McpReadOnly.validate("{\"jsonrpc\":\"2.0\",\"id\":1,\"error\":{\"code\":-32601}}");fail();}catch(java.io.IOException expected){}
    }
    @Test public void rejectsMismatchedId()throws Exception{
        try{McpReadOnly.validate("{\"jsonrpc\":\"2.0\",\"id\":2,\"result\":{}}");fail();}catch(java.io.IOException expected){}
    }
}
