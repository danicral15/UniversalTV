package com.universaltv.app;
import org.json.*;
import java.util.*;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;
import android.content.ContentValues;

/** Separate disk-backed snapshots, replaced transactionally; no video downloaded. */
final class BuiltinStore extends SQLiteOpenHelper {
    BuiltinStore(Context c){super(c,"builtin-catalog.db",null,2);}
    @Override public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE entries(provider TEXT NOT NULL, id TEXT NOT NULL, cat TEXT NOT NULL, search TEXT NOT NULL, rank INTEGER NOT NULL, media INTEGER NOT NULL, body TEXT NOT NULL, PRIMARY KEY(provider,id))");
        db.execSQL("CREATE INDEX category_rank ON entries(cat,rank,id)");
        db.execSQL("CREATE INDEX entry_id ON entries(id)");
        db.execSQL("CREATE TABLE status(provider TEXT PRIMARY KEY, updated INTEGER NOT NULL, count INTEGER NOT NULL, duplicates INTEGER NOT NULL, error TEXT NOT NULL)");
        createSearch(db);
    }
    private void createSearch(SQLiteDatabase db){
        db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS entry_search USING fts4(search, tokenize=unicode61)");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS entries_ai AFTER INSERT ON entries BEGIN INSERT INTO entry_search(docid,search) VALUES(new.rowid,new.search); END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS entries_ad AFTER DELETE ON entries BEGIN DELETE FROM entry_search WHERE docid=old.rowid; END");
        db.execSQL("CREATE TRIGGER IF NOT EXISTS entries_au AFTER UPDATE ON entries BEGIN DELETE FROM entry_search WHERE docid=old.rowid; INSERT INTO entry_search(docid,search) VALUES(new.rowid,new.search); END");
        db.execSQL("INSERT INTO entry_search(docid,search) SELECT rowid,search FROM entries");
        db.execSQL("CREATE INDEX IF NOT EXISTS provider_cat ON entries(provider,cat)");
    }
    @Override public void onUpgrade(SQLiteDatabase d,int old,int now){if(old<2)createSearch(d);}
    static String searchExpression(String q){StringJoiner join=new StringJoiner(" ");for(String word:Catalog.normalize(q).split("[^\\p{L}\\p{N}]+"))if(!word.isEmpty())join.add("\""+word+"\"*");return join.toString();}

    void replace(String provider,List<Catalog.Entry> raw)throws Exception{
        List<Catalog.Entry> list=Catalog.combine(raw);SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
        try{db.delete("entries","provider=?",new String[]{provider});
            for(Catalog.Entry e:list){ContentValues v=new ContentValues();v.put("provider",provider);v.put("id",e.id());v.put("cat",e.category);v.put("search",e.searchText());v.put("media",e.type.equals("media")?1:0);v.put("rank",e.aliases.contains("country:CO")?0:e.aliases.contains("lang:spa")||e.aliases.contains("lang:es")?1:2);v.put("body",e.json().toString());db.insertOrThrow("entries",null,v);}
            ContentValues v=new ContentValues();v.put("provider",provider);v.put("updated",System.currentTimeMillis());v.put("count",list.size());v.put("duplicates",raw.size()-list.size());v.put("error","");db.insertWithOnConflict("status",null,v,SQLiteDatabase.CONFLICT_REPLACE);db.setTransactionSuccessful();
        }finally{db.endTransaction();}
    }
    void error(String p,String msg){SQLiteDatabase d=getWritableDatabase();ContentValues v=new ContentValues();v.put("error",msg);if(d.update("status",v,"provider=?",new String[]{p})==0){v.put("provider",p);v.put("updated",0);v.put("count",0);v.put("duplicates",0);d.insert("status",null,v);}}
    long updated(String p){try(Cursor c=getReadableDatabase().rawQuery("SELECT updated FROM status WHERE provider=?",new String[]{p})){return c.moveToFirst()?c.getLong(0):0;}}
    String status(String p){try(Cursor c=getReadableDatabase().rawQuery("SELECT count,duplicates,error,updated FROM status WHERE provider=?",new String[]{p})){return c.moveToFirst()?c.getInt(0)+" fichas · "+c.getInt(1)+" duplicados en proveedor · "+(c.getString(2).isEmpty()?"última importación correcta":c.getString(2)):"Pendiente";}}
    private static String exclusion(Set<String> off,List<String> args){StringBuilder b=new StringBuilder();for(String p:off){b.append(" AND provider<>?");args.add(p);}return b.toString();}
    private String where(String cat,String q,boolean media,Set<String> off,List<String> args){StringBuilder b=new StringBuilder("1=1");if(!cat.equals("all")){b.append(" AND cat=?");args.add(cat);}String expression=searchExpression(q);if(!expression.isEmpty()){b.append(" AND rowid IN (SELECT docid FROM entry_search WHERE entry_search MATCH ?)");args.add(expression);}if(media)b.append(" AND media=1");return b+exclusion(off,args);}
    int count(String cat,String q,boolean media,Set<String> off){List<String> args=new ArrayList<>();String w=where(cat,q,media,off,args);try(Cursor c=getReadableDatabase().rawQuery("SELECT count(DISTINCT id) FROM entries WHERE "+w,args.toArray(new String[0]))){return c.moveToFirst()?c.getInt(0):0;}}
    List<Catalog.Entry> page(String cat,String q,int offset,int limit,boolean media,Set<String> off){
        List<String> args=new ArrayList<>();String w=where(cat,q,media,off,args);args.add(Integer.toString(limit));args.add(Integer.toString(offset));
        List<String> ids=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id FROM entries WHERE "+w+" GROUP BY id ORDER BY max(media) DESC,min(rank),id LIMIT ? OFFSET ?",args.toArray(new String[0]))){while(c.moveToNext())ids.add(c.getString(0));}
        List<Catalog.Entry> out=new ArrayList<>();for(String id:ids)out.addAll(byId(id,off));return Catalog.combine(out);
    }
    Set<String> orphanSubscriptions(Collection<String> urls){Set<String> keep=new HashSet<>(),out=new HashSet<>();for(String u:urls)try{keep.add("subscription:"+ProviderEngine.hash(u));}catch(Exception ignored){}try(Cursor c=getReadableDatabase().rawQuery("SELECT provider FROM status WHERE provider LIKE 'subscription:%'",null)){while(c.moveToNext())if(!keep.contains(c.getString(0)))out.add(c.getString(0));}return out;}
    List<Catalog.Entry> auditPage(int offset,int limit,Set<String> off){return page("all","",offset,limit,true,off);}
    List<Catalog.Entry> byId(String id,Set<String> off){List<String> a=new ArrayList<>();a.add(id);String w=exclusion(off,a);List<Catalog.Entry> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT body FROM entries WHERE id=?"+w,a.toArray(new String[0]))){while(c.moveToNext())try{out.addAll(Catalog.parseJson("["+c.getString(0)+"]"));}catch(Exception ignored){}}return Catalog.combine(out);}
}
