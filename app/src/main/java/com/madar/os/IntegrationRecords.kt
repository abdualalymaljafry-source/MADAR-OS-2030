package com.madar.os

import com.madar.core.Domain

/** Adapters for the actual legacy vault: no second store, fake rows, or silent overwrite. */
internal object IntegrationRecords {
    fun translation(source:String, translated:String, from:String, to:String): Domain.Entry {
        require(source.isNotBlank() && translated.isNotBlank())
        require(from.matches(Regex("[a-z]{2,3}")) && to.matches(Regex("[a-z]{2,3}")) && from!=to)
        val detail="$source\n\n$translated"
        require(detail.length<=Domain.MAX_DETAIL)
        return Domain.Entry.create(Domain.Section.LISAN,source.trim().take(Domain.MAX_TITLE),
            detail,"","$from → $to • ML Kit",Domain.State.OPEN)
    }
    fun product(p:ProductLookup.Product):Domain.Entry {
        val code=ProductLookup.normalize(p.code)
        return Domain.Entry.create(Domain.Section.BASIRA,p.name.ifBlank{code}.take(Domain.MAX_TITLE),
            listOf(p.brands,p.quantity,"Open Food Facts • ODbL / DbCL",
                "https://world.openfoodfacts.org/product/"+code,
                "source_updated="+(p.modified?.toString()?:"unknown")).filter{it.isNotBlank()}.joinToString("\n"),
            code,"Open Food Facts",Domain.State.OPEN)
    }
    fun hasProduct(entries:List<Domain.Entry>,code:String):Boolean {
        val normalized=ProductLookup.normalize(code).trimStart('0')
        return entries.any{it.section==Domain.Section.BASIRA && it.value.isNotEmpty() &&
            it.value.trimStart('0')==normalized}
    }
    fun finance(entries:List<Domain.Entry>,filter:String):List<Domain.Entry> {
        require(filter in setOf("all","income","expense"))
        return entries.filter { it.section==Domain.Section.AMANAH && (filter=="all" ||
            filter=="income" && it.state==Domain.State.INCOME ||
            filter=="expense" && it.state==Domain.State.EXPENSE) }
    }
}
