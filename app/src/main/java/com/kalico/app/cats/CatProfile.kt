package com.kalico.app.cats

import androidx.compose.ui.graphics.Color

enum class CatId(val key: String) { KALI("kali"), MITURA("mitura") }

/**
 * How a cat is drawn. Change these colors to match the real cats.
 * Hex colors are 0xAARRGGBB (keep the FF at the start).
 */
data class CatLook(
    val fur: Color,
    /** The patch on the chest and tummy. */
    val belly: Color,
    /** Around the nose and mouth. */
    val muzzle: Color,
    /** Front paws: the fur color for a plain cat, white for white socks. */
    val paws: Color,
    val eye: Color,
    val earInner: Color = Color(0xFFE9A9A0),
    val nose: Color = Color(0xFFDF7B68),
    /** Tabby stripes, or null for a coat without stripes. */
    val stripes: Color? = null,
    /** Calico patches, or null for a coat without patches. */
    val patches: Patches? = null,
)

data class Patches(val ginger: Color, val dark: Color)

data class CatProfile(val id: CatId, val name: String, val look: CatLook)

object Cats {
    /** Calico: white with ginger and black patches, and a white stripe down the face. */
    val kali = CatProfile(
        id = CatId.KALI,
        name = "Kali",
        look = CatLook(
            fur = Color(0xFFFBF3E4),
            belly = Color(0xFFFBF3E4),
            muzzle = Color(0xFFFBF3E4),
            paws = Color(0xFFFBF3E4),
            eye = Color(0xFF8FAE48),
            earInner = Color(0xFFF0A07C),
            patches = Patches(ginger = Color(0xFFDD8434), dark = Color(0xFF43323A)),
        ),
    )

    /** Brown tabby: dark stripes, a pale muzzle and a lighter chest. */
    val mitura = CatProfile(
        id = CatId.MITURA,
        name = "Mițura",
        look = CatLook(
            fur = Color(0xFFA37F60),
            belly = Color(0xFFCBA983),
            muzzle = Color(0xFFF4E7D5),
            paws = Color(0xFFB8956F),
            eye = Color(0xFF8FAE48),
            stripes = Color(0xFF4F3A31),
        ),
    )

    val all = listOf(kali, mitura)

    fun byId(id: CatId) = all.first { it.id == id }
}
