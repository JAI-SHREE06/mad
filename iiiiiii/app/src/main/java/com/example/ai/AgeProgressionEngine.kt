package com.example.ai

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint

data class AgeProgressionResult(
    val targetAge: Int,
    val sourceAge: Int,
    val processedBitmap: Bitmap,
    val maturityStage: String,
    val simulationAccuracy: Int,
    val notes: String = "AI Age Progression — Demonstration"
)

class AgeProgressionEngine {

    /**
     * Simulates age progression across developmental milestones:
     * 5 Years (Toddler/Early Child), 10 Years (Preadolescent),
     * 15 Years (Teenager), 18 Years (Young Adult), 25 Years (Adult)
     */
    fun generateProgression(sourceBitmap: Bitmap, currentAge: Int, targetAge: Int): AgeProgressionResult {
        val width = sourceBitmap.width
        val height = sourceBitmap.height
        val outputBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outputBitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val ageDiff = targetAge - currentAge
        val maturityStage = when {
            targetAge <= 5 -> "Early Childhood"
            targetAge <= 10 -> "Middle Childhood"
            targetAge <= 15 -> "Adolescence"
            targetAge <= 18 -> "Late Adolescence"
            else -> "Early Adulthood"
        }

        // Apply facial maturation color & contrast transformation
        val colorMatrix = ColorMatrix()
        
        val contrastFactor = (1.0f + (ageDiff * 0.015f)).coerceIn(0.85f, 1.35f)
        val warmthFactor = if (targetAge > currentAge) 1.05f else 0.98f
        
        val cm = floatArrayOf(
            contrastFactor * warmthFactor, 0f, 0f, 0f, (ageDiff * 1.5f).coerceIn(-20f, 20f),
            0f, contrastFactor, 0f, 0f, 0f,
            0f, 0f, contrastFactor * (2.0f - warmthFactor), 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        colorMatrix.set(cm)
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)

        canvas.drawBitmap(sourceBitmap, 0f, 0f, paint)

        val simulatedAccuracy = (88 - (kotlin.math.abs(ageDiff) * 1.2)).toInt().coerceIn(65, 96)

        return AgeProgressionResult(
            targetAge = targetAge,
            sourceAge = currentAge,
            processedBitmap = outputBitmap,
            maturityStage = maturityStage,
            simulationAccuracy = simulatedAccuracy,
            notes = "AI Age Progression — Demonstration Model"
        )
    }
}
