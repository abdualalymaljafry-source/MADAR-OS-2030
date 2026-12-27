package com.madar.os;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import com.madar.core.Domain;
import com.madar.core.BackupCrypto;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONArray;
import org.json.JSONObject;

/** Local source of truth. Keystore-protected record payloads; no network access. */
public final class LocalStore extends SQLiteOpenHelper {
    private final String alias;
    private static final int MAX_ROWS=10000;
    public LocalStore(Context c) { this(c,"madar.db","madar-records-v1"); }
    // Package-private parameters allow isolated instrumented tests without touching production records.
    LocalStore(Context c,String database,String alias) { super(c.getApplicationContext(),database,null,1); this.alias=alias; }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE entries (id TEXT PRIMARY KEY NOT NULL, section TEXT NOT NULL, updated INTEGER NOT NULL, payload BLOB NOT NULL)");
        db.execSQL("CREATE INDEX entry_section ON entries(section,updated)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) {
        throw new IllegalStateException("Migration unavailable; refusing destructive upgrade");
    }
    private SecretKey key(SQLiteDatabase db) throws Exception {
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
        if (!ks.containsAlias(alias)) {
            try(Cursor c=db.rawQuery("SELECT COUNT(*) FROM entries",null)) {
                if(c.moveToFirst()&&c.getLong(0)>0) throw new IllegalStateException("Existing vault key unavailable; restore separately");
            }
            KeyGenerator gen=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
            gen.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true).build());
            return gen.generateKey();
        }
        return (SecretKey)ks.getKey(alias,null);
    }
    private static byte[] aad(String id,String section,long updated) {
        return ("MDR1|"+id+"|"+section+"|"+updated).getBytes(StandardCharsets.UTF_8);
    }
    private static JSONObject entryObject(Domain.Entry e) throws Exception {
        return new JSONObject().put("id",e.id).put("section",e.section.name()).put("title",e.title)
            .put("detail",e.detail).put("value",e.value).put("tag",e.tag).put("state",e.state.name()).put("updated",e.updated);
    }
    private static Domain.Entry parse(JSONObject o) throws Exception {
        return new Domain.Entry(o.getString("id"),Domain.Section.valueOf(o.getString("section")),
            o.getString("title"),o.getString("detail"),o.getString("value"),o.getString("tag"),
            Domain.State.valueOf(o.getString("state")),o.getLong("updated"));
    }
    private static byte[] protect(SecretKey key,Domain.Entry entry) throws Exception {
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE,key);
        byte[] iv=c.getIV(); if(iv.length!=12) throw new IllegalStateException("Unexpected IV");
        c.updateAAD(aad(entry.id,entry.section.name(),entry.updated));
        byte[] enc=c.doFinal(entryObject(entry).toString().getBytes(StandardCharsets.UTF_8));
        byte[] blob=Arrays.copyOf(iv,12+enc.length); System.arraycopy(enc,0,blob,12,enc.length);
        return blob;
    }
    private static Domain.Entry unprotect(SecretKey key,Cursor cursor) throws Exception {
        String id=cursor.getString(0),section=cursor.getString(1); long updated=cursor.getLong(2); byte[] blob=cursor.getBlob(3);
        if(blob.length<28) throw new IllegalStateException("Corrupt record");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,blob,0,12));
        c.updateAAD(aad(id,section,updated));
        Domain.Entry e=parse(new JSONObject(new String(c.doFinal(blob,12,blob.length-12),StandardCharsets.UTF_8)));
        if(!id.equals(e.id)||!section.equals(e.section.name())||updated!=e.updated) throw new IllegalStateException("Record metadata mismatch");
        return e;
    }
    private static ContentValues values(SecretKey key,Domain.Entry e) throws Exception {
        ContentValues v=new ContentValues();
        v.put("id",e.id);v.put("section",e.section.name());v.put("updated",e.updated);v.put("payload",protect(key,e));
        return v;
    }
    public synchronized List<Domain.Entry> all() throws Exception {
        SQLiteDatabase db=getReadableDatabase(); SecretKey k=key(db);
        List<Domain.Entry> result=new ArrayList<>();
        try(Cursor c=db.query("entries",new String[]{"id","section","updated","payload"},null,null,null,null,"updated DESC",String.valueOf(MAX_ROWS+1))) {
            while(c.moveToNext()) {
                if(result.size()>=MAX_ROWS) throw new IllegalStateException("Record limit");
                result.add(unprotect(k,c));
            }
        }
        return result;
    }
    public synchronized void save(Domain.Entry entry) throws Exception {
        SQLiteDatabase db=getWritableDatabase(); SecretKey k=key(db);
        db.beginTransaction();
        try {
            ContentValues v=values(k,entry);
            int changed=db.update("entries",v,"id=? AND section=?",new String[]{entry.id,entry.section.name()});
            if(changed==0) {
                try(Cursor c=db.rawQuery("SELECT COUNT(*) FROM entries",null)) {
                    if(c.moveToFirst()&&c.getLong(0)>=MAX_ROWS) throw new IllegalStateException("Record limit");
                }
                db.insertOrThrow("entries",null,v);
            }
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }
    public synchronized void delete(String id) {
        getWritableDatabase().delete("entries","id=?",new String[]{id});
    }
    public synchronized byte[] backup(char[] password) throws Exception {
        JSONArray entries=new JSONArray();
        for(Domain.Entry e:all()) entries.put(entryObject(e));
        byte[] bytes=new JSONObject().put("schema",1).put("entries",entries).toString().getBytes(StandardCharsets.UTF_8);
        try { return BackupCrypto.encrypt(bytes,password); }
        finally { Arrays.fill(bytes,(byte)0); }
    }
    /** Transactionally import only missing IDs. Existing data is never overwritten. */
    public synchronized int restore(byte[] encrypted,char[] password) throws Exception {
        byte[] plain=BackupCrypto.decrypt(encrypted,password);
        List<Domain.Entry> rows=new ArrayList<>();
        try {
            JSONObject root=new JSONObject(new String(plain,StandardCharsets.UTF_8));
            if(root.getInt("schema")!=1) throw new IllegalArgumentException("Backup schema");
            JSONArray items=root.getJSONArray("entries");
            if(items.length()>MAX_ROWS) throw new IllegalArgumentException("Backup record count");
            Set<String> ids=new HashSet<>();
            for(int i=0;i<items.length();i++) {
                Domain.Entry e=parse(items.getJSONObject(i));
                if(!ids.add(e.id)) throw new IllegalArgumentException("Duplicate record");
                rows.add(e);
            }
        } finally { Arrays.fill(plain,(byte)0); }
        return insertMissing(rows);
    }
    /** Shared atomic insert-only operation for import and recurring task generation. */
    public synchronized int insertMissing(List<Domain.Entry> rows) throws Exception {
        if(rows.size()>MAX_ROWS) throw new IllegalArgumentException("Record count");
        Set<String> ids=new HashSet<>();
        for(Domain.Entry entry:rows) if(!ids.add(entry.id)) throw new IllegalArgumentException("Duplicate record");
        SQLiteDatabase db=getWritableDatabase(); SecretKey k=key(db); int added=0;
        db.beginTransaction();
        try {
            long total;
            try(Cursor c=db.rawQuery("SELECT COUNT(*) FROM entries",null)) { if(!c.moveToFirst()) throw new IllegalStateException("count"); total=c.getLong(0); }
            for(Domain.Entry e:rows) {
                try(Cursor c=db.query("entries",new String[]{"id"},"id=?",new String[]{e.id},null,null,null)) { if(c.moveToFirst()) continue; }
                if(total+added>=MAX_ROWS) throw new IllegalArgumentException("Record limit");
                db.insertOrThrow("entries",null,values(k,e)); added++;
            }
            db.setTransactionSuccessful(); return added;
        } finally { db.endTransaction(); }
    }
}
