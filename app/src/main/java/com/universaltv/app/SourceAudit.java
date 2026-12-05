package com.universaltv.app;
import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

/** Probe results and actual playback are independent evidence; keys never store raw URLs. */
final class SourceAudit extends SQLiteOpenHelper {
 SourceAudit(Context c){super(c,"source-audit.db",null,1);}
 @Override public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE health (id TEXT PRIMARY KEY, probe_at INTEGER NOT NULL DEFAULT 0, http INTEGER NOT NULL DEFAULT 0, latency INTEGER NOT NULL DEFAULT 0, format TEXT NOT NULL DEFAULT '', good INTEGER NOT NULL DEFAULT 0, bad INTEGER NOT NULL DEFAULT 0, played_at INTEGER NOT NULL DEFAULT 0, height INTEGER NOT NULL DEFAULT 0, lang TEXT NOT NULL DEFAULT '', last_error TEXT NOT NULL DEFAULT '')");}
 @Override public void onUpgrade(SQLiteDatabase d,int a,int b){}
 private String key(String u)throws Exception{return ProviderEngine.hash(u);}
 private void ensure(SQLiteDatabase d,String k){ContentValues v=new ContentValues();v.put("id",k);d.insertWithOnConflict("health",null,v,SQLiteDatabase.CONFLICT_IGNORE);}
 void probe(String u,MediaProbe.Result p){try{String k=key(u);SQLiteDatabase d=getWritableDatabase();ensure(d,k);ContentValues v=new ContentValues();v.put("probe_at",System.currentTimeMillis());v.put("http",p.code);v.put("latency",p.ms);v.put("format",p.kind.name());d.update("health",v,"id=?",new String[]{k});}catch(Exception ignored){}}
 void played(String u,int height,String lang){try{String k=key(u);SQLiteDatabase d=getWritableDatabase();ensure(d,k);d.execSQL("UPDATE health SET good=good+1,played_at=?,height=?,lang=?,last_error='' WHERE id=?",new Object[]{System.currentTimeMillis(),height,lang==null?"":lang,k});}catch(Exception ignored){}}
 void failed(String u,String reason){try{String k=key(u);SQLiteDatabase d=getWritableDatabase();ensure(d,k);d.execSQL("UPDATE health SET bad=bad+1,last_error=? WHERE id=?",new Object[]{reason,k});}catch(Exception ignored){}}
 long latency(String u){try(Cursor c=getReadableDatabase().rawQuery("SELECT latency FROM health WHERE id=? AND http BETWEEN 200 AND 299 AND probe_at>?",new String[]{key(u),Long.toString(System.currentTimeMillis()-86400000L)})){return c.moveToFirst()?c.getLong(0):Long.MAX_VALUE;}catch(Exception e){return Long.MAX_VALUE;}}
 String summary(){try(Cursor c=getReadableDatabase().rawQuery("SELECT count(*),sum(CASE WHEN http BETWEEN 200 AND 299 THEN 1 ELSE 0 END),sum(CASE WHEN probe_at>0 AND (http<200 OR http>=300) THEN 1 ELSE 0 END),sum(CASE WHEN good>0 THEN 1 ELSE 0 END),sum(CASE WHEN bad>0 THEN 1 ELSE 0 END) FROM health",null)){return c.moveToFirst()?c.getLong(0)+" fuentes registradas · "+c.getLong(1)+" último GET correcto · "+c.getLong(2)+" último GET fallido · "+c.getLong(3)+" reproducidas anteriormente · "+c.getLong(4)+" con errores históricos":"Sin datos";}catch(Exception e){return "Sin datos";}}
}
