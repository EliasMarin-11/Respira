package com.example.soberflow.ui.components

import androidx.annotation.DrawableRes
import com.example.soberflow.R

/**
 * Data class representing a leaf image and its specific display scale factor (HU-23).
 */
data class LeafImageInfo(
    @DrawableRes val drawableRes: Int,
    val sizeMultiplier: Float = 1.0f
)

/**
 * Helper object to provide random leaf images with custom scaling for large layout emphasis (HU-23).
 */
object RelapseImages {
    fun getRandomLeaf(): LeafImageInfo {
        val leaves = listOf(
            LeafImageInfo(R.drawable.hoja_2, sizeMultiplier = 1.0f),
            LeafImageInfo(R.drawable.hoja_3, sizeMultiplier = 1.0f),
            LeafImageInfo(R.drawable.hoja_arbol, sizeMultiplier = 1.0f),
            LeafImageInfo(R.drawable.hoja_cayendo, sizeMultiplier = 1.45f), // Ocupa más espacio
            LeafImageInfo(R.drawable.muchas_hojas, sizeMultiplier = 1.45f)  // Ocupa más espacio
        )
        return leaves.random()
    }
}
