package com.madar.os.advanced;

import com.madar.core.Domain;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

public class AdvancedIntegrationTest {
    @Test public void monthlyEndOfMonthFollowsRfc5545() throws Exception {
        Domain.Entry rule=RecurringTasks.series("Rent","2024-01-31","MONTHLY",1);
        List<Domain.Entry> result=RecurringTasks.upcoming(rule,LocalDate.parse("2024-01-01"),3);
        assertEquals("2024-01-31",result.get(0).value);
        assertEquals("2024-03-31",result.get(1).value);
        assertEquals("2024-05-31",result.get(2).value);
    }
    @Test public void recurrenceFastForwardAndStableIds() throws Exception {
        Domain.Entry rule=RecurringTasks.series("Task","2020-01-01","DAILY",2);
        LocalDate from=LocalDate.parse("2024-02-28");
        List<Domain.Entry> a=RecurringTasks.upcoming(rule,from,5), b=RecurringTasks.upcoming(rule,from,5);
        assertEquals("2024-02-29",a.get(0).value);
        assertEquals("2024-03-02",a.get(1).value);
        for(int i=0;i<a.size();i++) assertEquals(a.get(i).id,b.get(i).id);
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsInvalidInterval() throws Exception {
        RecurringTasks.series("Task","2024-01-01","DAILY",0);
    }
    @Test public void csvArabicQuotesAndDecimalRoundTrip() throws Exception {
        Domain.Entry row=Domain.Entry.create(Domain.Section.AMANAH,"=حساب, خاص","'ملاحظة\n\"نص\"","123456789012.12","YER",Domain.State.EXPENSE);
        Domain.Entry second=Domain.Entry.create(Domain.Section.AMANAH,"دخل","@check","0.10","USD",Domain.State.INCOME);
        byte[] data=FinanceCsv.exportRows(Arrays.asList(row,second));
        assertTrue(new String(data,StandardCharsets.UTF_8).contains("'=حساب"));
        List<Domain.Entry> result=FinanceCsv.importRows(new ByteArrayInputStream(data));
        assertEquals(row.id,result.get(0).id);
        assertEquals(row.title,result.get(0).title);
        assertEquals(row.detail,result.get(0).detail);
        assertEquals(row.value,result.get(0).value);
        assertEquals(row.state,result.get(0).state);
        assertEquals(row.updated,result.get(0).updated);
        assertEquals(second.detail,result.get(1).detail);
        assertEquals(second.value,result.get(1).value);
        assertEquals(Domain.balances(Arrays.asList(row,second)),Domain.balances(result));
    }
    @Test(expected=IllegalArgumentException.class) public void csvRejectsDuplicateIds() throws Exception {
        Domain.Entry row=Domain.Entry.create(Domain.Section.AMANAH,"Test","","1","SAR",Domain.State.INCOME);
        FinanceCsv.importRows(new ByteArrayInputStream(FinanceCsv.exportRows(Arrays.asList(row,row))));
    }
    @Test(expected=IllegalArgumentException.class) public void csvRejectsWrongHeader() throws Exception {
        FinanceCsv.importRows(new ByteArrayInputStream("id,amount\n1,2\n".getBytes(StandardCharsets.UTF_8)));
    }
    @Test(expected=IllegalArgumentException.class) public void csvRejectsOversize() throws Exception {
        FinanceCsv.importRows(new ByteArrayInputStream(new byte[FinanceCsv.MAX_BYTES+1]));
    }
    @Test(expected=IllegalArgumentException.class) public void csvRejectsUnescapedFormula() throws Exception {
        String header="madar_v1_id,title,detail,amount,currency,direction,updated\n";
        FinanceCsv.importRows(new ByteArrayInputStream((header+UUID.randomUUID()+",=1+1,,1,YER,INCOME,1\n").getBytes(StandardCharsets.UTF_8)));
    }
    @Test(expected=IllegalArgumentException.class) public void csvRejectsInvalidCurrency() throws Exception {
        String header="madar_v1_id,title,detail,amount,currency,direction,updated\n";
        FinanceCsv.importRows(new ByteArrayInputStream((header+UUID.randomUUID()+",Test,,1,XXX,INCOME,1\n").getBytes(StandardCharsets.UTF_8)));
    }
}
