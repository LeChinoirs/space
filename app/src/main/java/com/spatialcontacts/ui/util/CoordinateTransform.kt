package com.spatialcontacts.ui.util

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Matrix
import kotlin.math.sqrt

/**
 * Utilities for transforming between screen coordinates and world coordinates
 * on the infinite canvas.
 */
object CoordinateTransform {

    /**
     * Convert screen coordinates to world coordinates using the inverse of the view matrix.
     */
    fun screenToWorld(screenPos: Offset, viewMatrix: Matrix): Offset {
        val inv = Matrix()
        viewMatrix.invert(inv)
        val result = FloatArray(2)
        inv.mapPoints(floatArrayOf(screenPos.x, screenPos.y), result)
        return Offset(result[0], result[1])
    }

    /**
     * Convert world coordinates to screen coordinates using the view matrix.
     */
    fun worldToScreen(worldPos: Offset, viewMatrix: Matrix): Offset {
        val result = FloatArray(2)
        viewMatrix.mapPoints(floatArrayOf(worldPos.x, worldPos.y), result)
        return Offset(result[0], result[1])
    }

    /**
     * Convert a screen-space rectangle to world space.
     */
    fun screenRectToWorld(rect: Rect, viewMatrix: Matrix): Rect {
        val topLeft = screenToWorld(rect.topLeft, viewMatrix)
        val bottomRight = screenToWorld(rect.bottomRight, viewMatrix)
        return Rect(topLeft, bottomRight)
    }

    /**
     * Convert a world-space rectangle to screen space.
     */
    fun worldRectToScreen(rect: Rect, viewMatrix: Matrix): Rect {
        val topLeft = worldToScreen(rect.topLeft, viewMatrix)
        val bottomRight = worldToScreen(rect.bottomRight, viewMatrix)
        return Rect(topLeft, bottomRight)
    }

    /**
     * Calculate the world-space bounds of the current viewport.
     */
    fun getViewportWorldBounds(viewportSize: Offset, viewMatrix: Matrix): Rect {
        val topLeft = screenToWorld(Offset.Zero, viewMatrix)
        val bottomRight = screenToWorld(viewportSize, viewMatrix)
        return Rect(topLeft, bottomRight)
    }

    /**
     * Create a view matrix from pan, zoom, and rotation values.
     */
    fun createViewMatrix(pan: Offset, scale: Float, rotation: Float): Matrix {
        val matrix = Matrix()
        matrix.postTranslate(-pan.x, -pan.y)
        matrix.postScale(scale, scale)
        matrix.postRotate(rotation)
        return matrix
    }

    /**
     * Decompose a view matrix into pan, scale, and rotation.
     * Note: This is an approximation and works best for matrices
     * created by createViewMatrix().
     */
    fun decomposeViewMatrix(matrix: Matrix): DecomposedMatrix {
        val values = FloatArray(9)
        matrix.getValues(values)

        // Matrix layout:
        // [MSCALE_X  MSKEW_X   MTRANS_X]
        // [MSKEW_Y   MSCALE_Y  MTRANS_Y]
        // [MPERSP_0  MPERSP_1  MPERSP_2]

        val scaleX = values[Matrix.MSCALE_X]
        val scaleY = values[Matrix.MSCALE_Y]
        val skewX = values[Matrix.MSKEW_X]
        val skewY = values[Matrix.MSKEW_Y]
        val transX = values[Matrix.MTRANS_X]
        val transY = values[Matrix.MTRANS_Y]

        val scale = sqrt(scaleX * scaleX + skewY * skewY)
        val rotation = kotlin.math.atan2(skewY, scaleX)
        val pan = Offset(-transX / scale, -transY / scale)

        return DecomposedMatrix(pan, scale, rotation)
    }

    data class DecomposedMatrix(
        val pan: Offset,
        val scale: Float,
        val rotation: Float
    )

    /**
     * Clamp pan offset so that world content stays within reasonable bounds.
     */
    fun clampPan(
        pan: Offset,
        viewportSize: Offset,
        scale: Float,
        worldBounds: Rect? = null
    ): Offset {
        val minScale = 0.1f
        val maxScale = 5f
        val clampedScale = scale.coerceIn(minScale, maxScale)

        if (worldBounds == null) {
            // No world bounds - allow free panning
            return pan
        }

        // Calculate how much of the world is visible
        val visibleWidth = viewportSize.x / clampedScale
        val visibleHeight = viewportSize.y / clampedScale

        val minPanX = worldBounds.right - visibleWidth
        val maxPanX = worldBounds.left
        val minPanY = worldBounds.bottom - visibleHeight
        val maxPanY = worldBounds.top

        return Offset(
            pan.x.coerceIn(minPanX, maxPanX),
            pan.y.coerceIn(minPanY, maxPanY)
        )
    }

    /**
     * Calculate the scale needed to fit a world rect into the viewport.
     */
    fun calculateFitScale(
        worldRect: Rect,
        viewportSize: Offset,
        padding: Float = 50f
    ): Float {
        val scaleX = (viewportSize.x - padding * 2) / worldRect.width
        val scaleY = (viewportSize.y - padding * 2) / worldRect.height
        return min(scaleX, scaleY).coerceIn(0.1f, 5f)
    }

    /**
     * Calculate the pan needed to center a world rect in the viewport at a given scale.
     */
    fun calculateCenterPan(
        worldRect: Rect,
        viewportSize: Offset,
        scale: Float
    ): Offset {
        val centerX = (worldRect.left + worldRect.right) / 2
        val centerY = (worldRect.top + worldRect.bottom) / 2
        return Offset(
            -centerX * scale + viewportSize.x / 2,
            -centerY * scale + viewportSize.y / 2
        )
    }
}

/**
 * Simple Rect class for world-space rectangles.
 */
data class Rect(
    val topLeft: Offset,
    val bottomRight: Offset
) {
    val left: Float = topLeft.x
    val top: Float = topLeft.y
    val right: Float = bottomRight.x
    val bottom: Float = bottomRight.y
    val width: Float = right - left
    val height: Float = bottom - top

    fun contains(point: Offset): Boolean {
        return point.x >= left && point.x <= right && point.y >= top && point.y <= bottom
    }

    fun intersect(other: Rect): Rect? {
        val left = max(this.left, other.left)
        val top = max(this.top, other.top)
        val right = min(this.right, other.right)
        val bottom = min(this.bottom, other.bottom)
        return if (left < right && top < bottom) {
            Rect(Offset(left, top), Offset(right, bottom))
        } else null
    }

    fun expand(amount: Float): Rect {
        return Rect(
            Offset(left - amount, top - amount),
            Offset(right + amount, bottom + amount)
        )
    }

    companion object {
        val Zero = Rect(Offset.Zero, Offset.Zero)
    }
}