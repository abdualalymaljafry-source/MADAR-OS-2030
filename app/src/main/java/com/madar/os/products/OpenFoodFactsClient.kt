package com.madar.os.products

import com.madar.os.ProductLookup
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Uses the existing hardened lookup (GTIN validation, response limit, TLS, no redirects).
 * The caller must obtain consent before invoking this method.
 */
class OpenFoodFactsClient {
    data class Result(
        val barcode: String,
        val name: String,
        val brand: String,
        val quantity: String,
        val imageUrl: String,
        val sourceUrl: String,
        val lastUpdated: String,
        val attribution: String = "Open Food Facts — ODbL / DbCL"
    )

    suspend fun fetch(barcode: String): Result? = withContext(Dispatchers.IO) {
        when(val result = ProductLookup.find(barcode)) {
            is ProductLookup.Result.Found -> result.product.let {
                Result(it.code,it.name,it.brands,it.quantity,"",
                    "https://world.openfoodfacts.org/product/"+it.code,it.modified?.toString().orEmpty())
            }
            ProductLookup.Result.NotFound -> null
            ProductLookup.Result.RateLimited -> throw IOException("Rate limited")
            ProductLookup.Result.Unavailable -> throw IOException("Source unavailable")
        }
    }
}
