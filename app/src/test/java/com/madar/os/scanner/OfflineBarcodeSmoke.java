package com.madar.os.scanner;

import com.google.zxing.*;
import com.google.zxing.common.BitMatrix;

/** Same production adapter tested against compiled upstream ZXing sources, no Android/network. */
public final class OfflineBarcodeSmoke {
    private static OfflineBarcode.Scan scan(String value, BarcodeFormat format) throws Exception {
        BitMatrix matrix = new MultiFormatWriter().encode(value,format,320,160);
        int w=matrix.getWidth(),h=matrix.getHeight();
        int[] pixels=new int[w*h];
        for(int y=0;y<h;y++) for(int x=0;x<w;x++) pixels[y*w+x]=matrix.get(x,y)?0xff000000:0xffffffff;
        return OfflineBarcode.decode(w,h,pixels);
    }
    private static void check(boolean ok) { if(!ok) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        OfflineBarcode.Scan qr=scan("https://example.org/private",BarcodeFormat.QR_CODE);
        check(!qr.product && qr.text.equals("https://example.org/private"));
        qr=scan("5901234123457",BarcodeFormat.QR_CODE);
        check(!qr.product && qr.text.equals("5901234123457"));
        OfflineBarcode.Scan ean=scan("5901234123457",BarcodeFormat.EAN_13);
        check(ean.product && ean.text.equals("5901234123457"));
        OfflineBarcode.Scan shortCode=scan("96385074",BarcodeFormat.EAN_8);
        check(shortCode.product && shortCode.text.equals("96385074"));
        try { OfflineBarcode.decode(0,1,new int[0]); throw new AssertionError(); } catch(IllegalArgumentException expected) {}
        try { OfflineBarcode.decode(320,160,new int[320*160]); throw new AssertionError(); } catch(ReaderException expected) {}
        System.out.println("PASS 6 OfflineBarcode checks against ZXing source");
    }
}
