package com.madar.os.catalog

import android.content.Context
import com.madar.core.StarterCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Uses the existing strict TSV reader instead of guessing JSON filenames. */
object CardCatalogLoader {
    suspend fun load(context: Context): List<StarterCatalog.Card> = withContext(Dispatchers.IO) {
        StarterCatalog.read(context.assets.open(StarterCatalog.ASSET))
    }
}
