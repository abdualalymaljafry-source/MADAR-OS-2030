import com.google.zxing.*;
import com.google.zxing.common.*;
public class BarcodeSmoke {
 public static void main(String[] args) throws Exception {
  String[] texts={"5901234123457","MADAR offline test"};
  BarcodeFormat[] formats={BarcodeFormat.EAN_13, BarcodeFormat.QR_CODE};
  for(int k=0;k<texts.length;k++){
   BitMatrix m=new MultiFormatWriter().encode(texts[k],formats[k],320,180);
   int[] pixels=new int[m.getWidth()*m.getHeight()];
   for(int y=0;y<m.getHeight();y++)for(int x=0;x<m.getWidth();x++)pixels[y*m.getWidth()+x]=m.get(x,y)?0xff000000:0xffffffff;
   Result r=new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new RGBLuminanceSource(m.getWidth(),m.getHeight(),pixels))));
   if(!texts[k].equals(r.getText()) || r.getBarcodeFormat()!=formats[k]) throw new AssertionError(r);
   System.out.println(formats[k]+" encode/decode PASS");
  }
 }
}
