package com.example.soberflow.ui.components

import androidx.annotation.DrawableRes
import com.example.soberflow.R

/**
 * Data class representing a leaf image and its specific display scale factor (HU-23).
 */
data class LeafImageInfo(
    @DrawableRes val drawableRes: Int,
    @DrawableRes val darkDrawableRes: Int,
    val sizeMultiplier: Float = 1.0f
)

/**
 * Helper object to provide random leaf images with custom scaling for large layout emphasis (HU-23).
 */
object RelapseImages {
    fun getRandomLeaf(): LeafImageInfo {
        val leaves = listOf(
            LeafImageInfo(
                R.drawable.hoja_2,
                R.drawable.hoja_2_modo_oscuro,
                sizeMultiplier = 1.0f
            ),
            LeafImageInfo(
                R.drawable.hoja_3,
                R.drawable.hoja_3_modo_oscuro,
                sizeMultiplier = 1.0f
            ),
            LeafImageInfo(
                R.drawable.hoja_arbol,
                R.drawable.hoja_arbol_modo_oscuro,
                sizeMultiplier = 1.0f
            ),
            LeafImageInfo(
                R.drawable.hoja_cayendo,
                R.drawable.hoja_cayendo_modo_oscuro,
                sizeMultiplier = 1.45f
            ),
            LeafImageInfo(
                R.drawable.muchas_hojas,
                R.drawable.muchas_hojas_modo_oscuro,
                sizeMultiplier = 1.45f
            )
        )
        return leaves.random()
    }
}
