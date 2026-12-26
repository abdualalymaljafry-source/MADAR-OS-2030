package com.madar.os.products

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Open Food Facts client (ODbL 1.0 license).
 * Attribution must be displayed in the UI when product data is shown.
 */
class OpenFoodFactsClient(
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    data class Result(
        val barcode: String,
        val name: String,
        val brand: String,
        val quantity: String,
        val imageUrl: String,
        val sourceUrl: String,
        val lastUpdated: String,
        val attribution: String = "Open Food Facts — ODbL 1.0"
    )

    suspend fun fetch(barcode: String): Result? = withContext(Dispatchers.IO) {
        val url = "https://world.openfoodfacts.org/api/v2/product/$barcode.json"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "MADAR-OS/0.5 (com.madar.os)")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val body = resp.body?.string() ?: return@withContext null
            val json = JSONObject(body)
            if (json.optInt("status", 0) != 1) return@withContext null
            val p = json.optJSONObject("product") ?: return@withContext null
            Result(
                barcode = barcode,
                name = p.optString("product_name", ""),
                brand = p.optString("brands", ""),
                quantity = p.optString("quantity", ""),
                imageUrl = p.optString("image_front_url", ""),
                sourceUrl = "https://world.openfoodfacts.org/product/$barcode",
                lastUpdated = json.optString("last_modified_t", "")
            )
        }
    }
}
