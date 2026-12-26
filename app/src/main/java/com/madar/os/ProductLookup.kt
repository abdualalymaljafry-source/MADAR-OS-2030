package com.madar.os

import com.madar.core.Domain
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

/** User-initiated read-only lookup. No pictures, account, personal records or background requests. */
internal object ProductLookup {
    private const val MAX_RESPONSE=256_000
    private const val HOST="world.openfoodfacts.org"
    data class Product(val code:String,val name:String,val brands:String,val quantity:String,val modified:Long?)
    sealed interface Result {
        data class Found(val product:Product):Result
        data object NotFound:Result
        data object Unavailable:Result
        data object RateLimited:Result
    }
    fun normalize(raw:String):String=Domain.digits(raw.trim()).also{
        require(Domain.validGtin(it)){"Invalid GTIN"}
    }
    fun parse(code:String,body:String):Result {
        val root=JSONObject(body)
        val product=root.optJSONObject("product")?:throw IOException("Missing product response")
        val returned=root.optString("code",product.optString("code",""))
        if(!Domain.validGtin(returned)||returned.trimStart('0')!=code.trimStart('0'))
            throw IOException("Product identifier mismatch")
        fun field(key:String,max:Int):String {
            val value=product.opt(key)
            return if(value is String)value.trim().take(max) else ""
        }
        val arabic=field("product_name_ar",240)
        val name=arabic.ifBlank{field("product_name",240).ifBlank{field("product_name_en",240)}}
        val modified=product.optLong("last_modified_t",-1).takeIf{it in 1L..4_102_444_800L}
        return Result.Found(Product(code,name,field("brands",240),field("quantity",120),modified))
    }
    fun find(raw:String):Result {
        val code=normalize(raw)
        val url=URL("https://"+HOST+"/api/v3/product/"+code+"?product_type=food&fields=code,product_name,product_name_ar,product_name_en,brands,quantity,last_modified_t")
        val connection=url.openConnection() as HttpsURLConnection
        try {
            connection.requestMethod="GET"
            connection.instanceFollowRedirects=false
            connection.connectTimeout=8000
            connection.readTimeout=12000
            connection.useCaches=false
            connection.setRequestProperty("User-Agent","MADAR-OS/0.4 (https://github.com/abdualalymaljafry-source/MADAR-OS-2030)")
            connection.setRequestProperty("Accept","application/json")
            return when(connection.responseCode) {
                404->Result.NotFound
                429->Result.RateLimited
                200->{
                    if(connection.contentLengthLong>MAX_RESPONSE)throw IOException("Response too large")
                    val bytes=connection.inputStream.use{input->
                        val out=ByteArrayOutputStream()
                        val buf=ByteArray(8192)
                        var n=input.read(buf)
                        while(n!=-1){
                            if(out.size()+n>MAX_RESPONSE)throw IOException("Response too large")
                            out.write(buf,0,n)
                            n=input.read(buf)
                        }
                        out.toByteArray()
                    }
                    parse(code,String(bytes,Charsets.UTF_8))
                }
                else->Result.Unavailable
            }
        } finally {connection.disconnect()}
    }
}
