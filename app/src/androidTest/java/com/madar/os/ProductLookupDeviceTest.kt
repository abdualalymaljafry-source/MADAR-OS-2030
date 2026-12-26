package com.madar.os

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class ProductLookupDeviceTest {
    @Test fun responseParsingRetainsKnownFieldsAndLeavesUnknownBlank() {
        val result=ProductLookup.parse("4006381333931","""{"code":"4006381333931","product":{"product_name":"Test fixture","brands":"Fixture brand"}}""")
        assertTrue(result is ProductLookup.Result.Found)
        val p=(result as ProductLookup.Result.Found).product
        assertEquals("Test fixture",p.name)
        assertEquals("",p.quantity)
        assertNull(p.modified)
    }
    @Test fun mismatchedCodeIsRejected() {
        try {
            ProductLookup.parse("4006381333931","""{"code":"5901234123457","product":{"product_name":"Test fixture"}}""")
            fail("Mismatched GTIN accepted")
        } catch(expected:IOException){}
    }
    @Test fun invalidCodeIsRejectedBeforeNetwork() {
        try {
            ProductLookup.normalize("1234")
            fail("Invalid GTIN accepted")
        } catch(expected:IllegalArgumentException){}
    }
}
