package com.universaltv.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.net.Uri;
import java.io.ByteArrayInputStream;

/** Only for explicitly authorized HTML5 pages. No script bridge, no JS, no local file access. */
public class EmbedActivity extends Activity {
    private WebView web;
    private static boolean sameOrigin(Uri a,Uri b){
        return "https".equalsIgnoreCase(b.getScheme())&&a.getHost()!=null&&a.getHost().equalsIgnoreCase(b.getHost())&&(a.getPort()==-1?443:a.getPort())==(b.getPort()==-1?443:b.getPort())&&b.getUserInfo()==null;
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        String url=getIntent().getStringExtra("url");
        if(url==null||!Catalog.valid(url)){finish();return;}
        Uri origin=Uri.parse(url);
        web=new WebView(this);
        WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);
        s.setDomStorageEnabled(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false);s.setMediaPlaybackRequiresUserGesture(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !sameOrigin(origin,r.getUrl());}
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                if(!sameOrigin(origin,r.getUrl()))return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
                return null;
            }
        });
        setContentView(web);web.loadUrl(url);
    }
    @Override public void onPause(){super.onPause();if(web!=null)web.onPause();}
    @Override public void onResume(){super.onResume();if(web!=null)web.onResume();}
    @Override public void onDestroy(){if(web!=null){web.stopLoading();web.destroy();web=null;}super.onDestroy();}
}
