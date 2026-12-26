package com.madar.os

import com.madar.core.Domain
import org.junit.Assert.*
import org.junit.Test

class IntegrationRecordsTest {
    @Test fun translatedTextIsPreservedInLegacyVault() {
        val row=IntegrationRecords.translation("مرحبا بالعالم","Hello, world!","ar","en")
        assertEquals(Domain.Section.LISAN,row.section)
        assertEquals("مرحبا بالعالم\n\nHello, world!",row.detail)
        assertEquals("ar → en • ML Kit",row.tag)
    }
    @Test fun longTranslationDoesNotGetTruncatedInDetail() {
        val input="A".repeat(1000);val output="ب".repeat(1500)
        val row=IntegrationRecords.translation(input,output,"en","ar")
        assertEquals(120,row.title.length)
        assertEquals(input+"\n\n"+output,row.detail)
    }
    @Test(expected=IllegalArgumentException::class) fun rejectsEmptyTranslation() {
        IntegrationRecords.translation("Hello","","en","ar")
    }
    @Test(expected=IllegalArgumentException::class) fun rejectsSameLanguage() {
        IntegrationRecords.translation("Hello","Hello","en","en")
    }
    @Test fun productRetainsSourceAndUnknownDate() {
        val row=IntegrationRecords.product(ProductLookup.Product("4006381333931","Fixture","Brand","250g",null))
        assertEquals(Domain.Section.BASIRA,row.section)
        assertEquals("4006381333931",row.value)
        assertTrue(row.detail.contains("Open Food Facts • ODbL / DbCL"))
        assertTrue(row.detail.contains("source_updated=unknown"))
        assertTrue(row.detail.contains("https://world.openfoodfacts.org/product/4006381333931"))
    }
    @Test(expected=IllegalArgumentException::class) fun rejectsInvalidGtin() {
        IntegrationRecords.product(ProductLookup.Product("1234","Fixture","","",null))
    }
    @Test fun duplicateGtinWithLeadingZeroIsRecognized() {
        val row=IntegrationRecords.product(ProductLookup.Product("4006381333931","Fixture","","",null))
        assertTrue(IntegrationRecords.hasProduct(listOf(row),"04006381333931"))
        assertFalse(IntegrationRecords.hasProduct(emptyList(),"4006381333931"))
    }
    @Test fun financeFilterPreservesExactCurrencyTotalsAndOtherSections() {
        val income=Domain.Entry.create(Domain.Section.AMANAH,"Income","","10.20","YER",Domain.State.INCOME)
        val expense=Domain.Entry.create(Domain.Section.AMANAH,"Expense","","0.30","YER",Domain.State.EXPENSE)
        val article=Domain.Entry.create(Domain.Section.AQL,"Note","","","",Domain.State.OPEN)
        val rows=listOf(income,expense,article)
        assertEquals(listOf(income),IntegrationRecords.finance(rows,"income"))
        assertEquals(listOf(expense),IntegrationRecords.finance(rows,"expense"))
        assertEquals(listOf(income,expense),IntegrationRecords.finance(rows,"all"))
        assertEquals("9.90",Domain.balances(rows).getValue("YER").toPlainString())
        assertEquals(3,rows.size)
    }
}
