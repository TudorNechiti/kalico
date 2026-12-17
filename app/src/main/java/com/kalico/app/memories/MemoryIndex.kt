package com.kalico.app.memories

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import com.kalico.app.cats.CatId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/** One photo from `assets/memories/memories.json`. */
data class Memory(
    /** Path inside assets/memories, e.g. "2016/kali_garden.jpg". */
    val file: String,
    val year: Int,
    /** Which cats are in the photo; empty means "both / not specified". */
    val cats: Set<CatId>,
    val captionRo: String,
    val captionEn: String,
) {
    val uri: String get() = "file:///android_asset/memories/$file"

    fun caption(language: String): String =
        if (language == "ro") captionRo.ifBlank { captionEn } else captionEn.ifBlank { captionRo }

    fun shows(cat: CatId?): Boolean = cat == null || cats.isEmpty() || cat in cats
}

object MemoryIndex {
    @Volatile
    private var cache: List<Memory>? = null

    fun load(context: Context): List<Memory> = cache ?: synchronized(this) {
        cache ?: parse(context).also { cache = it }
    }

    private fun parse(context: Context): List<Memory> {
        val text = runCatching {
            context.assets.open("memories/memories.json").bufferedReader().use { it.readText() }
        }.getOrElse { return emptyList() }
        val array = runCatching { JSONArray(text) }.getOrElse { return emptyList() }
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val file = o.optString("file").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val catsJson = o.optJSONArray("cats")
            val cats = (0 until (catsJson?.length() ?: 0)).mapNotNull { j ->
                val key = catsJson!!.optString(j).lowercase()
                CatId.entries.firstOrNull { it.key == key }
            }.toSet()
            Memory(
                file = file,
                year = o.optInt("year", 0),
                cats = cats,
                captionRo = o.optString("caption_ro"),
                captionEn = o.optString("caption_en"),
            )
        }.sortedWith(compareBy({ it.year }, { it.file }))
    }
}

@Composable
fun rememberMemories(): State<List<Memory>> {
    val context = LocalContext.current.applicationContext
    return produceState(initialValue = emptyList()) {
        value = withContext(Dispatchers.IO) { MemoryIndex.load(context) }
    }
}
