package com.madar.os.advanced;

import com.madar.core.Domain;
import org.apache.commons.csv.*;
import java.io.*;
import java.nio.*;
import java.nio.charset.*;
import java.util.*;

/** Versioned, UTF-8 MADAR exchange format. Never overwrites existing vault records. */
public final class FinanceCsv {
    public static final int MAX_BYTES=2_000_000, MAX_ROWS=1000;
    private static final String[] HEADER={"madar_v1_id","title","detail","amount","currency","direction","updated"};
    private FinanceCsv() {}
    // Escape leading apostrophe as well as spreadsheet formula characters, reversibly.
    private static boolean dangerous(String s) {
        if(s.isEmpty()) return false;
        for(int i=0;i<s.length();i++) {
            char c=s.charAt(i);
            if(c=='\t'||c=='\r'||c=='\n') return true;
            if(Character.isWhitespace(c)||Character.isSpaceChar(c)) continue;
            return c=='='||c=='+'||c=='-'||c=='@'||c=='\uFF1D'||c=='\uFF0B'||c=='\uFF0D'||c=='\uFF20';
        }
        return false;
    }
    private static String escape(String s) { return s.startsWith("'")||dangerous(s)?"'"+s:s; }
    private static String unescape(String s) {
        if(s.startsWith("'")&&(s.substring(1).startsWith("'")||dangerous(s.substring(1)))) return s.substring(1);
        if(dangerous(s)) throw new IllegalArgumentException("Unescaped spreadsheet formula");
        return s;
    }
    public static byte[] exportRows(Collection<Domain.Entry> rows) throws IOException {
        StringWriter out=new StringWriter();
        try(CSVPrinter printer=new CSVPrinter(out,CSVFormat.RFC4180)) {
            printer.printRecord((Object[])HEADER);
            int count=0;
            for(Domain.Entry e:rows) if(e.section==Domain.Section.AMANAH) {
                if(++count>MAX_ROWS) throw new IllegalArgumentException("CSV row limit");
                printer.printRecord(e.id,escape(e.title),escape(e.detail),e.value,e.tag,e.state.name(),e.updated);
                if(out.getBuffer().length()>MAX_BYTES) throw new IllegalArgumentException("CSV size");
            }
        }
        byte[] bytes=out.toString().getBytes(StandardCharsets.UTF_8);
        if(bytes.length>MAX_BYTES) throw new IllegalArgumentException("CSV size");
        return bytes;
    }
    public static List<Domain.Entry> importRows(InputStream input) throws IOException {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] buffer=new byte[8192]; int n;
        while((n=input.read(buffer))!=-1) {
            if(out.size()+n>MAX_BYTES) throw new IllegalArgumentException("CSV size");
            out.write(buffer,0,n);
        }
        String text=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(out.toByteArray())).toString();
        if(text.startsWith("\uFEFF")) text=text.substring(1);
        List<Domain.Entry> rows=new ArrayList<>(); Set<String> ids=new HashSet<>();
        try(CSVParser parser=CSVParser.parse(text,CSVFormat.RFC4180)) {
            Iterator<CSVRecord> iter=parser.iterator();
            if(!iter.hasNext() || !Arrays.equals(iter.next().values(),HEADER)) throw new IllegalArgumentException("CSV header");
            while(iter.hasNext()) {
                CSVRecord r=iter.next();
                if(r.size()!=HEADER.length || rows.size()>=MAX_ROWS) throw new IllegalArgumentException("CSV row");
                Domain.Entry e=new Domain.Entry(r.get(0),Domain.Section.AMANAH,unescape(r.get(1)),unescape(r.get(2)),
                    r.get(3),r.get(4),Domain.State.valueOf(r.get(5)),Long.parseLong(r.get(6)));
                if(!ids.add(e.id)) throw new IllegalArgumentException("Duplicate ID");
                rows.add(e);
            }
        }
        return rows;
    }
}
