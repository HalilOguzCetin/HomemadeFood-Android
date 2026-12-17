package com.homemadefood.app

import androidx.compose.ui.graphics.Color
import com.homemadefood.app.ui.theme.BrandColors
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandPaletteContrastTest {
    private fun luminance(c: Color): Double {
        fun channel(v: Float): Double = if (v <= .04045f) v / 12.92 else ((v + .055) / 1.055).pow(2.4)
        return .2126 * channel(c.red) + .7152 * channel(c.green) + .0722 * channel(c.blue)
    }
    private fun readable(text: Color, background: Color) {
        val a = luminance(text); val b = luminance(background)
        assertTrue("Normal text must reach 4.5:1 contrast", (maxOf(a,b)+.05)/(minOf(a,b)+.05) >= 4.5)
    }
    @Test fun buttonLabelsStayReadable() {
        readable(BrandColors.Surface, BrandColors.Primary)
        readable(BrandColors.Surface, BrandColors.MintDeep)
    }
    @Test fun paletteAccentsUseDarkReadableContent() {
        listOf(BrandColors.Coral, BrandColors.Mint, BrandColors.WarmYellow, BrandColors.PaleYellow).forEach { readable(BrandColors.Ink,it) }
    }
    @Test fun bodyAndSecondaryCopyRemainReadable() {
        readable(BrandColors.Ink,BrandColors.Background)
        readable(BrandColors.Muted,BrandColors.Background)
        readable(BrandColors.Error,BrandColors.Surface)
    }
}
