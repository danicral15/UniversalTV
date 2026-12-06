package com.universaltv.app;

import org.junit.Test;
import java.io.IOException;
import java.net.SocketTimeoutException;
import static org.junit.Assert.*;

public class ImportDiagnosticTest {
    @Test public void labelsRepository(){assertEquals("owner/repo",ImportDiagnostic.label("https://github.com/owner/repo"));}
    @Test public void doesNotExposeQuery(){assertEquals("example.org",ImportDiagnostic.label("https://example.org/path?token=secret"));}
    @Test public void distinguishesTimeout(){assertEquals("Tiempo de conexión agotado",ImportDiagnostic.reason(new IOException("wrapper",new SocketTimeoutException())));}
    @Test public void distinguishesAccessDenied(){assertEquals("Acceso no autorizado o restringido",ImportDiagnostic.reason(new IOException("HTTP 403")));}
    @Test public void missingManifest()throws Exception{
        try{GithubProvider.discover("https://github.com/owner/repo",url->{throw new IOException("HTTP 404");});fail();}
        catch(IOException e){assertEquals("Sin manifiesto compatible en las rutas requeridas (HTTP 404)",ImportDiagnostic.reason(e));}
    }
    @Test public void networkFailureNotConfusedWithMissingManifest()throws Exception{
        try{GithubProvider.discover("https://github.com/owner/repo",url->{throw new SocketTimeoutException();});fail();}
        catch(IOException e){assertEquals("Tiempo de conexión agotado",ImportDiagnostic.reason(e));}
    }
}
