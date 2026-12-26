package com.madar.core;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;

/** Pure Java domain rules, shared across all offline section screens. */
public final class Domain {
    private Domain() {}
    public enum Section {
        AMANAH, NAHDA, LISAN, IKTIFA, MADRASA, AQL, WAQF, SADAQA, BASIRA
    }
    public enum State { OPEN, DONE, INCOME, EXPENSE }
    public static final int MAX_TITLE = 120, MAX_DETAIL = 8000, MAX_VALUE = 64, MAX_TAG = 80;

    public static final class Entry {
        public final String id, title, detail, value, tag;
        public final Section section;
        public final State state;
        public final long updated;
        public Entry(String id, Section section, String title, String detail, String value, String tag, State state, long updated) {
            this.id = UUID.fromString(id).toString();
            this.section = Objects.requireNonNull(section);
            this.title = clean(title, MAX_TITLE, true);
            this.detail = clean(detail, MAX_DETAIL, false);
            this.state = Objects.requireNonNull(state);
            this.updated = updated;
            if (updated < 0) throw new IllegalArgumentException("timestamp");
            String v = clean(value, MAX_VALUE, false);
            String t = clean(tag, MAX_TAG, false);
            if (section == Section.AMANAH) {
                if (state != State.INCOME && state != State.EXPENSE) throw new IllegalArgumentException("finance direction");
                if (!Arrays.asList("YER", "USD", "SAR").contains(t)) throw new IllegalArgumentException("currency");
                v = amount(v, true).toPlainString();
            } else {
                if (state != State.OPEN && state != State.DONE) throw new IllegalArgumentException("state");
                if (section == Section.IKTIFA && !v.isEmpty()) v = amount(v, false).toPlainString();
                if (section == Section.BASIRA && !v.isEmpty()) {
                    v = digits(v);
                    if (!validGtin(v)) throw new IllegalArgumentException("GTIN checksum");
                }
            }
            this.value = v;
            this.tag = t;
        }
        public static Entry create(Section section, String title, String detail, String value, String tag, State state) {
            return new Entry(UUID.randomUUID().toString(), section, title, detail, value, tag, state, System.currentTimeMillis());
        }
    }

    private static String clean(String text, int max, boolean required) {
        String s = Objects.requireNonNull(text).trim();
        if (s.length() > max || (required && s.isEmpty())) throw new IllegalArgumentException("field length");
        return s;
    }
    public static String digits(String value) {
        StringBuilder out = new StringBuilder();
        for (int i=0; i<value.length(); i++) {
            char c=value.charAt(i);
            int n=Character.digit(c,10);
            out.append(n>=0 ? (char)('0'+n) : c=='٫' ? '.' : c);
        }
        return out.toString();
    }
    public static BigDecimal amount(String value, boolean positive) {
        String normalized=digits(value);
        if (!Pattern.matches("[0-9]{1,12}(\\.[0-9]{1,2})?",normalized)) throw new IllegalArgumentException("decimal");
        BigDecimal result = new BigDecimal(normalized);
        if (positive && result.signum()<=0) throw new IllegalArgumentException("amount must be positive");
        return result;
    }
    /** GTIN-8, UPC-A, EAN-13 and GTIN-14 only; not a country/ownership lookup. */
    public static boolean validGtin(String raw) {
        String s=digits(raw);
        int length=s.length();
        if (!(length==8||length==12||length==13||length==14) || !s.matches("[0-9]+")) return false;
        int sum=0;
        for (int i=length-2, weight=3; i>=0; i--, weight=4-weight)
            sum+=(s.charAt(i)-'0')*weight;
        return (10-sum%10)%10 == s.charAt(length-1)-'0';
    }
    public static Map<String,BigDecimal> balances(Collection<Entry> rows) {
        Map<String,BigDecimal> result=new TreeMap<>();
        for (Entry row:rows) if (row.section==Section.AMANAH) {
            BigDecimal amount=new BigDecimal(row.value);
            if (row.state==State.EXPENSE) amount=amount.negate();
            result.merge(row.tag,amount,BigDecimal::add);
        }
        return Collections.unmodifiableMap(result);
    }
    public static List<Entry> search(Collection<Entry> rows, String text, Section scope) {
        String q=digits(text.trim()).toLowerCase(Locale.ROOT);
        List<Entry> result = new ArrayList<>();
        for (Entry row:rows) {
            if (scope!=null && row.section!=scope) continue;
            String hay = digits(String.join("\n",row.title,row.detail,row.value,row.tag)).toLowerCase(Locale.ROOT);
            if (hay.contains(q)) result.add(row);
        }
        result.sort(Comparator.comparingLong((Entry e)->e.updated).reversed().thenComparing(e->e.id));
        return result;
    }
}
