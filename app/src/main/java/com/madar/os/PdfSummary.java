package com.madar.os;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import com.madar.core.Domain;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

/** Explicitly requested, unencrypted summary export; no notes or product health claims included. */
public final class PdfSummary {
    private PdfSummary(){}
    public static void write(List<Domain.Entry> entries,boolean ar,OutputStream stream) throws Exception {
        PdfDocument document=new PdfDocument();
        try {
            PdfDocument.Page page=document.startPage(new PdfDocument.PageInfo.Builder(595,842,1).create());
            String[] arabic={"أمانة","نهضة","لسان الأمة","اكتفاء","مدرسة","عقل الأمة","وقف المستقبل","صدقة مهارة","بصيرة"};
            StringBuilder text=new StringBuilder(ar?"نهضة المسلم — ملخص السجلات\n\n":"Nahdat Al-Muslim — record summary\n\n");
            text.append(ar?"إجمالي السجلات: ":"Total records: ").append(entries.size()).append("\n\n");
            for(Domain.Section s:Domain.Section.values()) {
                long count=0;for(Domain.Entry row:entries)if(row.section==s)count++;
                text.append(ar?arabic[s.ordinal()]:s.name()).append(": ").append(count).append("\n");
            }
            text.append(ar?"\nالأرصدة حسب العملة:\n":"\nBalances by currency:\n");
            for(Map.Entry<String,BigDecimal> balance:Domain.balances(entries).entrySet())
                text.append(balance.getKey()).append(": ").append(balance.getValue().toPlainString()).append("\n");
            text.append(ar?"\nملخص محلي غير مشفر؛ لا يتضمن الملاحظات الخاصة.":"\nUnencrypted local summary; private notes excluded.");
            TextPaint paint=new TextPaint(TextPaint.ANTI_ALIAS_FLAG);paint.setColor(Color.BLACK);paint.setTextSize(16);paint.setTypeface(Typeface.DEFAULT);
            StaticLayout layout=StaticLayout.Builder.obtain(text.toString(),0,text.length(),paint,515)
                .setAlignment(ar?Layout.Alignment.ALIGN_OPPOSITE:Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(ar?TextDirectionHeuristics.RTL:TextDirectionHeuristics.LTR)
                .setLineSpacing(6,1f).build();
            page.getCanvas().drawColor(Color.WHITE);
            page.getCanvas().translate(40,40);layout.draw(page.getCanvas());
            document.finishPage(page);document.writeTo(stream);
        } finally {document.close();}
    }
}
