package com.madar.core;

import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** Password-protected portable backup format v1; does not contain Android Keystore keys. */
public final class BackupCrypto {
    private BackupCrypto() {}
    public static final int MAX_PLAINTEXT=8_000_000;
    private static final byte[] MAGIC = {'M','D','R','B',1};
    private static final int SALT=16, IV=12, TAG=16, HEADER=MAGIC.length+SALT+IV;
    public static final int MAX_BYTES=MAX_PLAINTEXT+HEADER+TAG;
    private static final int ITERATIONS=600_000;
    private static byte[] key(char[] pass,byte[] salt) throws Exception {
        if(pass.length<10||pass.length>256) throw new IllegalArgumentException("password length");
        PBEKeySpec spec=new PBEKeySpec(pass,salt,ITERATIONS,256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        finally { spec.clearPassword(); }
    }
    public static byte[] encrypt(byte[] plain,char[] pass) throws Exception {
        if(plain.length>MAX_PLAINTEXT) throw new IllegalArgumentException("backup too large");
        byte[] salt=new byte[SALT],iv=new byte[IV]; SecureRandom random=new SecureRandom();
        random.nextBytes(salt); random.nextBytes(iv);
        byte[] header=new byte[HEADER];
        System.arraycopy(MAGIC,0,header,0,MAGIC.length);
        System.arraycopy(salt,0,header,MAGIC.length,SALT);
        System.arraycopy(iv,0,header,MAGIC.length+SALT,IV);
        byte[] k=key(pass,salt);
        try {
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(k,"AES"),new GCMParameterSpec(128,iv));
            c.updateAAD(header);
            byte[] encrypted=c.doFinal(plain);
            byte[] output=Arrays.copyOf(header,header.length+encrypted.length);
            System.arraycopy(encrypted,0,output,header.length,encrypted.length);
            return output;
        } finally { Arrays.fill(k,(byte)0); }
    }
    public static byte[] decrypt(byte[] input,char[] pass) throws Exception {
        if(input.length<HEADER+TAG||input.length>MAX_BYTES||!Arrays.equals(MAGIC,Arrays.copyOfRange(input,0,MAGIC.length))) throw new IllegalArgumentException("backup format");
        byte[] salt=Arrays.copyOfRange(input,MAGIC.length,MAGIC.length+SALT);
        byte[] iv=Arrays.copyOfRange(input,MAGIC.length+SALT,HEADER);
        byte[] k=key(pass,salt);
        try {
            Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE,new SecretKeySpec(k,"AES"),new GCMParameterSpec(128,iv));
            c.updateAAD(input,0,HEADER);
            return c.doFinal(input,HEADER,input.length-HEADER);
        } finally { Arrays.fill(k,(byte)0); }
    }
}
