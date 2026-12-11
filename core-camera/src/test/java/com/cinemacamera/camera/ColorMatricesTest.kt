package com.cinemacamera.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMatricesTest {

    // Representative D65 smartphone XYZ -> Camera RGB matrix (normalized around D65)
    private val sampleXyzToCamD65 = floatArrayOf(
        1.10f, -0.35f, -0.10f,
        -0.30f, 1.35f, 0.05f,
        0.02f, -0.18f, 1.12f,
    )

    @Test
    fun buildSrgbIdtMatrix_preservesNeutralWhitePoint() {
        val m = ColorMatrices.buildSrgbIdtMatrix(sampleXyzToCamD65, null)
        assertEquals(9, m.size)
        // Row sums equal 1.0 -> camera neutral (1,1,1) maps cleanly to D65 linear sRGB (1,1,1)
        val out = ColorMatrices.multiply3x3Vec(m, floatArrayOf(1f, 1f, 1f))
        assertEquals(1f, out[0], 1e-4f)
        assertEquals(1f, out[1], 1e-4f)
        assertEquals(1f, out[2], 1e-4f)
    }

    @Test
    fun buildIdtMatrix_acesAp1_preservesNeutralWhitePoint() {
        val m = ColorMatrices.buildIdtMatrix(sampleXyzToCamD65, 21) // D65 illuminant code
        val out = ColorMatrices.multiply3x3Vec(m, floatArrayOf(1f, 1f, 1f))
        assertEquals(1f, out[0], 1e-4f)
        assertEquals(1f, out[1], 1e-4f)
        assertEquals(1f, out[2], 1e-4f)
    }

    @Test
    fun buildSrgbIdtMatrix_producesFinitePositiveDiagonal() {
        val m = ColorMatrices.buildSrgbIdtMatrix(sampleXyzToCamD65, 17) // Standard illuminant A
        assertTrue(m.all { it.isFinite() })
        // Diagonal entries should remain strongly positive
        assertTrue(m[0] > 0.5f)
        assertTrue(m[4] > 0.5f)
        assertTrue(m[8] > 0.5f)
    }

    @Test
    fun warmthGainBias_neutralAndClamped() {
        val neutral = ColorMatrices.warmthGainBias(0f)
        assertEquals(1f, neutral[0], 1e-5f)
        assertEquals(1f, neutral[1], 1e-5f)
        assertEquals(1f, neutral[2], 1e-5f)

        val warm = ColorMatrices.warmthGainBias(0.5f)
        assertTrue(warm[0] > 1f)
        assertEquals(1f, warm[1], 1e-5f)
        assertTrue(warm[2] < 1f)

        val cool = ColorMatrices.warmthGainBias(-0.5f)
        assertTrue(cool[0] < 1f)
        assertEquals(1f, cool[1], 1e-5f)
        assertTrue(cool[2] > 1f)
    }
}
