package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class GuideTest {
    @Test public void timeAndChannel()throws Exception{String xml="<tv><programme channel='c1' start='20261205120000 +0000' stop='20261205130000 +0000'><title>Programa</title></programme></tv>";var list=Guide.parse(xml);assertEquals(1,list.size());assertEquals(1,Guide.forChannel(list,"c1",Guide.date("20261205123000 +0000")).size());assertTrue(Guide.format(list.get(0)).contains("07:00"));assertTrue(Guide.forChannel(list,"c2",0).isEmpty());}
    @Test(expected=java.io.IOException.class) public void rejectEntity()throws Exception{Guide.parse("<!DOCTYPE tv [<!ENTITY test SYSTEM 'file:///etc/passwd'>]><tv/>");}
    @Test public void badDates()throws Exception{assertEquals(-1,Guide.date("20260231000000 +0000"));assertEquals(-1,Guide.date("20261205120000"));}
}
