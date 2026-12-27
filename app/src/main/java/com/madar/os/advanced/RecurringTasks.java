package com.madar.os.advanced;

import com.madar.core.Domain;
import org.dmfs.rfc5545.DateTime;
import org.dmfs.rfc5545.recur.RecurrenceRule;
import org.dmfs.rfc5545.recur.RecurrenceRuleIterator;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** All-day recurring tasks, calculated by the OpenTasks ecosystem's RFC 5545 engine. */
public final class RecurringTasks {
    public static final String TAG = "MDR_REPEAT_V1";
    private RecurringTasks() {}
    private static DateTime date(LocalDate value) {
        return DateTime.parse(value.toString().replace("-", ""));
    }
    private static LocalDate checkedDate(String value) {
        LocalDate d = LocalDate.parse(value);
        if(d.getYear()<1970 || d.getYear()>2100) throw new IllegalArgumentException("Date range");
        return d;
    }
    public static Domain.Entry series(String title, String start, String frequency, int interval) throws Exception {
        checkedDate(start);
        if(!Arrays.asList("DAILY","WEEKLY","MONTHLY","YEARLY").contains(frequency) || interval<1 || interval>30)
            throw new IllegalArgumentException("Recurrence");
        String rule = "FREQ="+frequency+";INTERVAL="+interval;
        new RecurrenceRule(rule);
        return Domain.Entry.create(Domain.Section.NAHDA,title,rule,start,TAG,Domain.State.OPEN);
    }
    public static List<Domain.Entry> upcoming(Domain.Entry series, LocalDate from, int count) throws Exception {
        if(series.section!=Domain.Section.NAHDA || !TAG.equals(series.tag) || series.state!=Domain.State.OPEN ||
            !series.detail.matches("FREQ=(DAILY|WEEKLY|MONTHLY|YEARLY);INTERVAL=([1-9]|[12][0-9]|30)") ||
            count<1 || count>20) throw new IllegalArgumentException("Invalid series");
        LocalDate start=checkedDate(series.value);
        RecurrenceRuleIterator it=new RecurrenceRule(series.detail).iterator(date(start));
        if(from.isAfter(start)) it.fastForward(date(checkedDate(from.toString())));
        List<Domain.Entry> rows=new ArrayList<>();
        while(it.hasNext() && rows.size()<count) {
            String raw=it.nextDateTime().toString();
            LocalDate day=LocalDate.parse(raw,java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
            if(day.getYear()>2100) break;
            String id=UUID.nameUUIDFromBytes(("madar-repeat:"+series.id+":"+day).getBytes(StandardCharsets.UTF_8)).toString();
            rows.add(new Domain.Entry(id,Domain.Section.NAHDA,series.title,"",day.toString(),"",Domain.State.OPEN,System.currentTimeMillis()));
        }
        return rows;
    }
}
