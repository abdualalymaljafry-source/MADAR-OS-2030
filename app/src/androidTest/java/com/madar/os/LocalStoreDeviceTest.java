package com.madar.os;

import android.content.Context;
import android.database.Cursor;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.madar.core.Domain;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Isolated device DB + keys; never reads or removes the production store. */
@RunWith(AndroidJUnit4.class)
public class LocalStoreDeviceTest {
    @Test public void encryptedPersistenceAndNonDestructiveRestore() throws Exception {
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String token=UUID.randomUUID().toString();
        String db1="madar-test-"+token+"-1.db", db2="madar-test-"+token+"-2.db";
        String key1="madar-test-"+token+"-1", key2="madar-test-"+token+"-2";
        LocalStore first=new LocalStore(context,db1,key1), second=new LocalStore(context,db2,key2);
        char[] password="isolated-test-password".toCharArray();
        try {
            Domain.Entry original=Domain.Entry.create(Domain.Section.AQL,"اختبار التخزين","private-test-note","","",Domain.State.OPEN);
            first.save(original);
            try(Cursor cursor=first.getReadableDatabase().rawQuery("SELECT payload FROM entries",null)){
                assertTrue(cursor.moveToFirst());
                assertFalse(new String(cursor.getBlob(0),StandardCharsets.UTF_8).contains("private-test-note"));
            }
            first.close();
            first=new LocalStore(context,db1,key1);
            assertEquals("private-test-note",first.all().get(0).detail);
            byte[] encrypted=first.backup(password);
            Domain.Entry changed=new Domain.Entry(original.id,original.section,"local newer","keep me","","",Domain.State.DONE,System.currentTimeMillis());
            second.save(changed);
            assertEquals(0,second.restore(encrypted,password));
            assertEquals("keep me",second.all().get(0).detail);
            assertEquals(0,second.insertMissing(java.util.Collections.singletonList(original)));
            assertEquals("keep me",second.all().get(0).detail);
            second.delete(original.id);
            assertEquals(1,second.restore(encrypted,password));
            assertEquals("private-test-note",second.all().get(0).detail);
            encrypted[encrypted.length-1]^=1;
            try { second.restore(encrypted,password); fail("tampered backup accepted"); } catch (Exception expected) {}
            assertEquals("private-test-note",second.all().get(0).detail);
        } finally {
            java.util.Arrays.fill(password,'\0');first.close();second.close();
            context.deleteDatabase(db1);context.deleteDatabase(db2);
            KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
            ks.deleteEntry(key1);ks.deleteEntry(key2);
        }
    }
}
