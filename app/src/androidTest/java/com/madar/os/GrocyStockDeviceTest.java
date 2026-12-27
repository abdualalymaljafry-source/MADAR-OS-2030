package com.madar.os;
import com.madar.os.advanced.GrocyStock;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class GrocyStockDeviceTest {
    private static List<GrocyStock.Row> parse(String value) throws Exception {
        return GrocyStock.read(new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8)));
    }
    private static final String ROW="{\"product_id\":1,\"amount\":\"1.25\",\"best_before_date\":\"2027-04-01\",\"product\":{\"name\":\"مخزون\",\"min_stock_amount\":2}}";
    @Test public void parsesStockAndMinimum() throws Exception {
        GrocyStock.Row row=parse("["+ROW+"]").get(0);
        assertEquals("مخزون",row.name);
        assertEquals("1.25",row.amount);
        assertEquals("2",row.minimum);
        assertTrue(row.low);
        assertEquals("2027-04-01",row.due);
        assertFalse(parse("["+ROW.replace("1.25","2.50")+"]").get(0).low);
    }
    @Test(expected=IllegalArgumentException.class) public void rejectsDuplicateIds() throws Exception {parse("["+ROW+","+ROW+"]");}
    @Test(expected=IllegalArgumentException.class) public void rejectsTrailingData() throws Exception {parse("["+ROW+"] trailing");}
    @Test(expected=IllegalArgumentException.class) public void rejectsNegativeAmounts() throws Exception {parse("["+ROW.replace("1.25","-1")+"]");}
}
