package com.madar.core;
import java.util.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
public final class CoreSmoke {
    private static int count=0;
    static void check(boolean ok) { if(!ok) throw new AssertionError("check "+count); count++; }
    interface Attempt { void run() throws Exception; }
    static void rejects(Attempt a) { try { a.run(); } catch(Exception expected){count++;return;} throw new AssertionError("expected rejection"); }
    public static void main(String[] args) throws Exception {
        check(Domain.validGtin("5901234123457"));
        check(Domain.validGtin("٥٩٠١٢٣٤١٢٣٤٥٧"));
        check(!Domain.validGtin("5901234123458"));
        check(!Domain.validGtin("123"));
        check(Domain.amount("١٢٫٥",true).equals(new BigDecimal("12.5")));
        rejects(()->Domain.amount("0",true));
        rejects(()->Domain.amount("5.555",false));
        rejects(()->Domain.amount("1e3",true));
        var income=Domain.Entry.create(Domain.Section.AMANAH,"دخل","", "100","YER",Domain.State.INCOME);
        var expense=Domain.Entry.create(Domain.Section.AMANAH,"خرج","", "33.5","YER",Domain.State.EXPENSE);
        var usd=Domain.Entry.create(Domain.Section.AMANAH,"دخل","", "10","USD",Domain.State.INCOME);
        var rows=List.of(income,expense,usd);
        check(Domain.balances(rows).get("YER").compareTo(new BigDecimal("66.5"))==0);
        check(Domain.balances(rows).get("USD").compareTo(BigDecimal.TEN)==0);
        check(Domain.search(rows,"خرج",null).size()==1);
        check(Domain.search(rows,"",Domain.Section.AQL).isEmpty());
        rejects(()->Domain.Entry.create(Domain.Section.AMANAH,"abc","","5","ZZZ",Domain.State.EXPENSE));
        rejects(()->Domain.Entry.create(Domain.Section.BASIRA,"abc","","123","",Domain.State.OPEN));
        rejects(()->Domain.Entry.create(Domain.Section.MADRASA," ","","","",Domain.State.OPEN));
        for(var s:Domain.Section.values()) if(s!=Domain.Section.AMANAH) check(Domain.Entry.create(s,"test","","","",Domain.State.OPEN).section==s);
        byte[] plain="مدار اختبار".getBytes(StandardCharsets.UTF_8); char[] key="strong backup password".toCharArray();
        byte[] encrypted=BackupCrypto.encrypt(plain,key);
        check(Arrays.equals(plain,BackupCrypto.decrypt(encrypted,key)));
        check(!Arrays.equals(encrypted,BackupCrypto.encrypt(plain,key)));
        rejects(()->BackupCrypto.decrypt(encrypted,"wrong password abc".toCharArray()));
        encrypted[encrypted.length-1]^=1;
        rejects(()->BackupCrypto.decrypt(encrypted,key));
        rejects(()->BackupCrypto.encrypt(plain,"too short".toCharArray()));
        System.out.println("PASS "+count+" Java host domain and backup checks");
    }
}
