package com.madar.os.advanced;

import org.json.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.time.LocalDate;
import java.util.*;

/** Read-only adapter for Grocy's GET /api/stock response. No credentials or network requests. */
public final class GrocyStock {
    private GrocyStock() {}
    public static final class Row {
        public final String id,name,amount,minimum,due;
        public final boolean low;
        Row(String id,String name,BigDecimal amount,BigDecimal min,String due) {
            this.id=id;this.name=name;this.amount=amount.toPlainString();this.minimum=min.toPlainString();
            this.due=due;this.low=amount.compareTo(min)<0;
        }
    }
    private static BigDecimal quantity(String raw) {
        if(!raw.matches("[0-9]{1,12}(\\.[0-9]{1,8})?")) throw new IllegalArgumentException("Stock quantity");
        return new BigDecimal(raw);
    }
    private static String scalar(JSONObject obj,String key) throws JSONException {
        Object value=obj.get(key);
        if(!(value instanceof String)&&!(value instanceof Number)) throw new IllegalArgumentException("Expected scalar");
        return value.toString();
    }
    public static List<Row> read(InputStream input) throws Exception {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] buffer=new byte[8192];int n;
        while((n=input.read(buffer))!=-1) {
            if(out.size()+n>2_000_000) throw new IllegalArgumentException("Snapshot limit");
            out.write(buffer,0,n);
        }
        String json=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(out.toByteArray())).toString();
        JSONTokener tokener=new JSONTokener(json);
        Object root=tokener.nextValue();
        if(!(root instanceof JSONArray)||tokener.nextClean()!=0) throw new IllegalArgumentException("Stock JSON");
        JSONArray array=(JSONArray)root;
        if(array.length()>1000) throw new IllegalArgumentException("Stock record count");
        List<Row> rows=new ArrayList<>(); Set<String> ids=new HashSet<>();
        for(int i=0;i<array.length();i++) {
            JSONObject item=array.getJSONObject(i), product=item.getJSONObject("product");
            String id=scalar(item,"product_id"),name=product.getString("name").trim();
            if(!id.matches("[1-9][0-9]{0,11}")||!ids.add(id)||name.isEmpty()||name.length()>240)
                throw new IllegalArgumentException("Product ID/name");
            BigDecimal amount=quantity(scalar(item,"amount")),min=quantity(scalar(product,"min_stock_amount"));
            String due=item.isNull("best_before_date")?"":item.optString("best_before_date","");
            if(!due.isEmpty()) LocalDate.parse(due);
            rows.add(new Row(id,name,amount,min,due));
        }
        return rows;
    }
}
