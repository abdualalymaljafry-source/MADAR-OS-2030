package com.madar.os

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.madar.core.Domain
import com.madar.core.StarterCatalog
import com.madar.os.catalog.CardCatalogLoader
import com.madar.os.data.AppDatabase
import com.madar.os.scanner.BarcodeScanner
import com.madar.os.security.SecureDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductionIntegrationDeviceTest {
    @Test fun actualCatalogLoaderReadsAllCards() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val cards=CardCatalogLoader.load(context)
        assertEquals(940,cards.size)
        assertEquals(150,StarterCatalog.search(cards,"",Domain.Section.MADRASA).size)
        assertEquals(500,StarterCatalog.search(cards,"",Domain.Section.LISAN).size)
    }
    @Test fun legacyVaultCannotBeOpenedByRoom() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        try{
            SecureDatabase.build(context,AppDatabase::class.java,"madar.db")
            fail("Legacy database opening must be rejected")
        } catch(expected:IllegalArgumentException){}
    }
    @Test fun qrDecodingNeedsNoDownloadedModels() = runBlocking {
        val payload="MADAR_LOCAL_TEST"
        val matrix=MultiFormatWriter().encode(payload,BarcodeFormat.QR_CODE,240,240)
        val pixels=IntArray(240*240){i->if(matrix[i%240,i/240])android.graphics.Color.BLACK else android.graphics.Color.WHITE}
        val bitmap=Bitmap.createBitmap(pixels,240,240,Bitmap.Config.ARGB_8888)
        try{assertEquals(payload,BarcodeScanner().scan(bitmap))}finally{bitmap.recycle()}
    }
}
