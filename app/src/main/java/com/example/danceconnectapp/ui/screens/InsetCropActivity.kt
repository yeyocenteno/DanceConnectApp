package com.example.danceconnectapp.ui.screens

import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.yalantis.ucrop.UCropActivity

class InsetCropActivity : UCropActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val photoBox = findViewById<View>(com.yalantis.ucrop.R.id.ucrop_photobox) ?: return
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val baseLeft = photoBox.paddingLeft
        val baseTop = photoBox.paddingTop
        val baseRight = photoBox.paddingRight
        val baseBottom = photoBox.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(photoBox) { view, insets ->
            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(
                left = baseLeft + safeArea.left,
                top = baseTop + safeArea.top,
                right = baseRight + safeArea.right,
                bottom = baseBottom + safeArea.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(photoBox)
    }
}
