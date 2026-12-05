package com.universaltv.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
public class GithubProviderTest{
 private final String base="https://raw.githubusercontent.com/example/provider/HEAD/";
 private final String manifest="{\"format\":\"UniversalTV\",\"schema\":1,\"version\":1,\"name\":\"Test\",\"rights\":\"Test only\",\"catalog\":\""+base+"catalog.json\"}";
 @Test public void normalizesRoot()throws Exception{assertEquals(base,GithubProvider.prefix("https://github.com/example/provider.git"));}
 @Test public void discoversDeclarative()throws Exception{
   GithubProvider.Found f=GithubProvider.discover("https://github.com/example/provider",url->{if(url.equals(base+"universaltv.json"))return manifest;if(url.equals(base+"catalog.json"))return "[{\"title\":\"Fixture\",\"category\":\"movies\",\"type\":\"metadata\",\"id\":\"fixture:1\"}]";throw new AssertionError(url);});
   assertEquals(1,f.entries.size());assertEquals(base+"universaltv.json",f.url);
 }
 @Test(expected=java.io.IOException.class) public void rejectsOtherHost()throws Exception{GithubProvider.prefix("https://github.com.example.org/example/provider");}
 @Test(expected=java.io.IOException.class) public void rejectsNonDeclarative()throws Exception{GithubProvider.discover("https://github.com/example/provider",u->"{\"name\":\"Other format\"}");}
 @Test(expected=java.io.IOException.class) public void rejectsOtherRepo()throws Exception{GithubProvider.discover("https://github.com/example/provider",u->{if(!u.equals(base+"universaltv.json"))throw new AssertionError(u);return manifest.replace("/example/provider/","/example/other/");});}
}
