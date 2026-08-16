package com.ilgnergames.minhasprimeiraspalavras.util

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams

object EdgeToEdgeUtils {

    /**
     * Habilita o modo edge-to-edge na Activity.
     */
    fun setupEdgeToEdge(activity: ComponentActivity) {
        activity.enableEdgeToEdge()
    }

    /**
     * Aplica insets de barras de sistema como padding em uma view.
     */
    fun applySystemBarsPadding(view: View) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            windowInsets
        }
    }

    /**
     * Aplica insets de barras de sistema como margin em uma view.
     */
    fun applySystemBarsMargin(view: View, left: Boolean = false, top: Boolean = false, right: Boolean = false, bottom: Boolean = false) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                if (left) leftMargin = insets.left
                if (top) topMargin = insets.top
                if (right) rightMargin = insets.right
                if (bottom) bottomMargin = insets.bottom
            }
            windowInsets
        }
    }
}