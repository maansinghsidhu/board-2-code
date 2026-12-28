package com.northfield.board2code.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin 3x3 projective homography solver & glare-removal image rectifier.
 * Computes the inverse planar homography from destination rectangle -> source quad
 * for crisp bilinear resampling without holes.
 */
object PerspectiveHomographyEngine {
    /**
     * Computes a 3x3 row-major homography matrix mapping (x_dst, y_dst) -> (x_src, y_src)
     * in pixel coordinates. Returns identity-scaled fallback if points are degenerate.
     */
    fun computeDestinationToSourceHomography(
        quad: CornerQuad,
        srcWidth: Int,
        srcHeight: Int,
        dstWidth: Int,
        dstHeight: Int,
    ): DoubleArray {
        val wSrc = max(1, srcWidth).toDouble()
        val hSrc = max(1, srcHeight).toDouble()
        val wDst = max(1, dstWidth).toDouble()
        val hDst = max(1, dstHeight).toDouble()

        val dstPts =
            listOf(
                0.0 to 0.0,
                wDst to 0.0,
                wDst to hDst,
                0.0 to hDst,
            )
        val srcPts =
            quad.asList().map { pt ->
                (pt.x.toDouble() * wSrc) to (pt.y.toDouble() * hSrc)
            }

        val matrixA = Array(8) { DoubleArray(9) }
        for (i in 0 until 4) {
            val (x, y) = dstPts[i]
            val (u, v) = srcPts[i]

            val r0 = i * 2
            matrixA[r0][0] = x
            matrixA[r0][1] = y
            matrixA[r0][2] = 1.0
            matrixA[r0][6] = -u * x
            matrixA[r0][7] = -u * y
            matrixA[r0][8] = u

            val r1 = r0 + 1
            matrixA[r1][3] = x
            matrixA[r1][4] = y
            matrixA[r1][5] = 1.0
            matrixA[r1][6] = -v * x
            matrixA[r1][7] = -v * y
            matrixA[r1][8] = v
        }

        val solved = solveLinearSystem8x8(matrixA)
        return if (solved == null) {
            doubleArrayOf(
                wSrc / wDst,
                0.0,
                0.0,
                0.0,
                hSrc / hDst,
                0.0,
                0.0,
                0.0,
                1.0,
            )
        } else {
            doubleArrayOf(
                solved[0],
                solved[1],
                solved[2],
                solved[3],
                solved[4],
                solved[5],
                solved[6],
                solved[7],
                1.0,
            )
        }
    }

    fun projectPoint(
        homography: DoubleArray,
        x: Double,
        y: Double,
    ): Pair<Double, Double> {
        val denom = homography[6] * x + homography[7] * y + homography[8]
        val safeDenom = if (abs(denom) < 1e-9) 1e-9 else denom
        val px = (homography[0] * x + homography[1] * y + homography[2]) / safeDenom
        val py = (homography[3] * x + homography[4] * y + homography[5]) / safeDenom
        return px to py
    }

    /**
     * Warps source ARGB pixels through the 4-point quad into a rectified ARGB array,
     * optionally applying adaptive whiteboard glare removal and stroke contrast boosting.
     */
    fun dewarpAndCleanArgb(
        srcPixels: IntArray,
        srcWidth: Int,
        srcHeight: Int,
        quad: CornerQuad,
        dstWidth: Int,
        dstHeight: Int,
        glareRemoval: Boolean,
    ): IntArray {
        if (srcWidth <= 1 || srcHeight <= 1 || dstWidth <= 1 || dstHeight <= 1) {
            return IntArray(max(1, dstWidth * dstHeight)) { -1 }
        }
        val expectedSize = srcWidth * srcHeight
        if (srcPixels.size < expectedSize) {
            return IntArray(dstWidth * dstHeight) { -1 }
        }

        val h = computeDestinationToSourceHomography(quad, srcWidth, srcHeight, dstWidth, dstHeight)
        val out = IntArray(dstWidth * dstHeight)

        for (dy in 0 until dstHeight) {
            for (dx in 0 until dstWidth) {
                val (sx, sy) = projectPoint(h, dx.toDouble(), dy.toDouble())
                val argb = sampleBilinear(srcPixels, srcWidth, srcHeight, sx, sy)
                out[dy * dstWidth + dx] =
                    if (glareRemoval) normalizeWhiteboardPixel(argb) else argb
            }
        }
        return out
    }

    private fun sampleBilinear(
        pixels: IntArray,
        width: Int,
        height: Int,
        sx: Double,
        sy: Double,
    ): Int {
        val cx = sx.coerceIn(0.0, (width - 1).toDouble())
        val cy = sy.coerceIn(0.0, (height - 1).toDouble())
        val x0 = cx.toInt()
        val y0 = cy.toInt()
        val x1 = min(width - 1, x0 + 1)
        val y1 = min(height - 1, y0 + 1)
        val fx = cx - x0
        val fy = cy - y0

        val c00 = pixels[y0 * width + x0]
        val c10 = pixels[y0 * width + x1]
        val c01 = pixels[y1 * width + x0]
        val c11 = pixels[y1 * width + x1]

        val r =
            interpolateChannel(
                (c00 shr 16) and 0xFF,
                (c10 shr 16) and 0xFF,
                (c01 shr 16) and 0xFF,
                (c11 shr 16) and 0xFF,
                fx,
                fy,
            )
        val g =
            interpolateChannel(
                (c00 shr 8) and 0xFF,
                (c10 shr 8) and 0xFF,
                (c01 shr 8) and 0xFF,
                (c11 shr 8) and 0xFF,
                fx,
                fy,
            )
        val b = interpolateChannel(c00 and 0xFF, c10 and 0xFF, c01 and 0xFF, c11 and 0xFF, fx, fy)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun interpolateChannel(
        v00: Int,
        v10: Int,
        v01: Int,
        v11: Int,
        fx: Double,
        fy: Double,
    ): Int {
        val top = v00 * (1.0 - fx) + v10 * fx
        val bot = v01 * (1.0 - fx) + v11 * fx
        return (top * (1.0 - fy) + bot * fy).roundToInt().coerceIn(0, 255)
    }

    /**
     * Adaptive whiteboard glare suppressor:
     * lifts uneven high-luminance glare/shadows to crisp drafting white (#F8FAFC)
     * while sharpening colored marker strokes.
     */
    internal fun normalizeWhiteboardPixel(argb: Int): Int {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        val luma = (0.299 * r + 0.587 * g + 0.114 * b)
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val saturation = if (maxC == 0) 0.0 else (maxC - minC).toDouble() / maxC.toDouble()

        if (luma > 188.0 && saturation < 0.22) {
            return 0xFFF8FAFC.toInt()
        }
        val gain = if (luma < 150.0) 0.85 else 1.05
        val nr = ((r - 128) * gain + 128).roundToInt().coerceIn(0, 255)
        val ng = ((g - 128) * gain + 128).roundToInt().coerceIn(0, 255)
        val nb = ((b - 128) * gain + 128).roundToInt().coerceIn(0, 255)
        return (0xFF shl 24) or (nr shl 16) or (ng shl 8) or nb
    }

    private fun solveLinearSystem8x8(aug: Array<DoubleArray>): DoubleArray? {
        val n = 8
        for (col in 0 until n) {
            var pivotRow = col
            var maxVal = abs(aug[col][col])
            for (row in col + 1 until n) {
                val candidate = abs(aug[row][col])
                if (candidate > maxVal) {
                    maxVal = candidate
                    pivotRow = row
                }
            }
            if (maxVal < 1e-10) return null
            if (pivotRow != col) {
                val tmp = aug[col]
                aug[col] = aug[pivotRow]
                aug[pivotRow] = tmp
            }
            val pivot = aug[col][col]
            for (j in col..n) {
                aug[col][j] /= pivot
            }
            for (row in 0 until n) {
                if (row != col) {
                    val factor = aug[row][col]
                    for (j in col..n) {
                        aug[row][j] -= factor * aug[col][j]
                    }
                }
            }
        }
        return DoubleArray(n) { row -> aug[row][n] }
    }
}
