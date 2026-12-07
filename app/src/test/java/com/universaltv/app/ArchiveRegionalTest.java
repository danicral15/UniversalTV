package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
public class ArchiveRegionalTest{
 @Test public void spanishOptInFilter()throws Exception{
  String q=java.net.URLDecoder.decode(ArchiveCinemaSearch.url("hotel",1,true),"UTF-8");
  assertTrue(q.contains("language:(spa"));assertTrue(q.contains("NOT (subject:adult"));
  assertFalse(java.net.URLDecoder.decode(ArchiveCinemaSearch.url("",1,false),"UTF-8").contains("language:"));
 }
 @Test public void acceptsLanguageArray()throws Exception{assertTrue(ArchiveFilmProvider.spanish("{\"metadata\":{\"language\":[\"eng\",\"spa\"]}}"));assertFalse(ArchiveFilmProvider.spanish("{\"metadata\":{\"language\":\"eng\"}}"));}
 @Test public void webmAndAdultFilter()throws Exception{
  String data="{\"metadata\":{\"identifier\":\"abc\",\"title\":\"Film\",\"mediatype\":\"movies\",\"creator\":\"Author\",\"licenseurl\":\"https://creativecommons.org/licenses/by/4.0/\"},\"files\":[{\"name\":\"film.webm\",\"size\":\"12345\"}]}";
  assertEquals("https://archive.org/download/abc/film.webm",ArchiveFilmProvider.discover("abc",data).get(0).urls.get(0));
  assertTrue(ArchiveFilmProvider.discover("abc",data.replace("\"title\":\"Film\"","\"title\":\"Film\",\"subject\":\"pornography\"")).isEmpty());
 }
}
