package com.universaltv.app;
import android.app.Service;
import android.content.Intent;
import android.os.*;

/** Isolated UID: no application permissions, private files or network access. */
public final class ExtensionValidationService extends Service {
    private final Messenger endpoint=new Messenger(new Handler(Looper.getMainLooper(),msg->{
        if(msg.what!=1||msg.replyTo==null)return true;
        Bundle result=new Bundle();
        try{result.putString("package",ExtensionPackage.parse(msg.getData().getString("package","")).encode());}
        catch(Exception e){result.putString("error","Paquete rechazado");}
        Message answer=Message.obtain(null,2);answer.setData(result);
        try{msg.replyTo.send(answer);}catch(RemoteException ignored){}
        return true;
    }));
    @Override public IBinder onBind(Intent intent){return endpoint.getBinder();}
}
