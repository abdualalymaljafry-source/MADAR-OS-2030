package com.madar.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Read-only, offline editorial content. Never inserted into personal records. */
public final class StarterCatalog {
    public static final String ASSET = "content/starter-v1.tsv";
    public static final int MIN_PER_SECTION = 5;
    private StarterCatalog() {}
    public static final class Card {
        public final Domain.Section section;
        public final String id, kind, titleAr, bodyAr, titleEn, bodyEn;
        private Card(String[] f) {
            section=Domain.Section.valueOf(f[0]); id=f[1]; kind=f[2];
            titleAr=f[3]; bodyAr=f[4]; titleEn=f[5]; bodyEn=f[6];
        }
        public String title(boolean ar){return ar?titleAr:titleEn;}
        public String body(boolean ar){return ar?bodyAr:bodyEn;}
    }
    public static List<Card> read(InputStream input) throws IOException {
        try(BufferedReader reader=new BufferedReader(new InputStreamReader(input,StandardCharsets.UTF_8))){
            if(!"MADAR_STARTER_V1".equals(reader.readLine()))throw new IOException("Invalid starter header");
            List<Card> items=new ArrayList<>();
            Set<String> ids=new HashSet<>();
            EnumMap<Domain.Section,Integer> counts=new EnumMap<>(Domain.Section.class);
            String line;
            while((line=reader.readLine())!=null){
                if(items.size()>=1000 || line.length()>4000)throw new IOException("Starter content limit");
                String[] f=line.split("\\t",-1);
                if(f.length!=7 || !f[1].matches("[a-z0-9][a-z0-9-]{0,63}") ||
                    !Arrays.asList("GUIDE","CHECKLIST","FLASHCARD").contains(f[2]))throw new IOException("Invalid starter row");
                for(String s:f)if(s.trim().isEmpty()||s.indexOf('\ufffd')>=0)throw new IOException("Empty or corrupt starter field");
                Card c;
                try{c=new Card(f);}catch(IllegalArgumentException e){throw new IOException("Unknown section",e);}
                if(!ids.add(c.section.name()+":"+c.id))throw new IOException("Duplicate starter ID");
                counts.merge(c.section,1,Integer::sum);
                items.add(c);
            }
            for(Domain.Section s:Domain.Section.values())
                if(counts.getOrDefault(s,0)<MIN_PER_SECTION)throw new IOException("Missing starter section "+s);
            return Collections.unmodifiableList(items);
        }
    }
    public static List<Card> search(List<Card> items,String query,Domain.Section section){
        String q=Domain.digits(query.trim()).toLowerCase(Locale.ROOT);
        ArrayList<Card> result=new ArrayList<>();
        for(Card c:items){
            if(section!=null&&section!=c.section)continue;
            String text=Domain.digits(String.join("\n",c.titleAr,c.bodyAr,c.titleEn,c.bodyEn)).toLowerCase(Locale.ROOT);
            if(text.contains(q))result.add(c);
        }
        return Collections.unmodifiableList(result);
    }
}
