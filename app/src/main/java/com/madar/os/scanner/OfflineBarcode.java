package com.madar.os.scanner;

import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.madar.core.Domain;
import java.util.EnumMap;
import java.util.Arrays;
import java.util.Map;

/** Adapter to pinned Apache-2.0 ZXing core. Only verified product codes reach external lookup. */
public final class OfflineBarcode {
    private OfflineBarcode() {}
    public static final class Scan {
        public final String text;
        public final boolean product;
        Scan(String text, boolean product) { this.text = text; this.product = product; }
    }
    public static Scan decode(int width, int height, int[] pixels) throws ReaderException {
        if (width <= 0 || height <= 0 || (long) width * height > 16_000_000L || pixels.length != (long) width * height)
            throw new IllegalArgumentException("Invalid image dimensions");
        Map<DecodeHintType,Object> hints = new EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        hints.put(DecodeHintType.POSSIBLE_FORMATS, Arrays.asList(BarcodeFormat.EAN_13, BarcodeFormat.EAN_8, BarcodeFormat.UPC_A, BarcodeFormat.QR_CODE));
        Result result = new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(width,height,pixels))), hints);
        String text = result.getText();
        if (text == null || text.isEmpty() || text.length() > 4096) throw new IllegalArgumentException("Invalid scan payload");
        boolean product = result.getBarcodeFormat() != BarcodeFormat.QR_CODE;
        if (product && !Domain.validGtin(text)) throw new IllegalArgumentException("Invalid GTIN");
        return new Scan(text, product);
    }
}
