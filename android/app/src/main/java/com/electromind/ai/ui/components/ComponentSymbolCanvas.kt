package com.electromind.ai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.electromind.ai.ui.theme.ElectroColors

@Composable
fun ComponentSymbolCanvas(
    illustrationKey: String,
    modifier: Modifier = Modifier,
    strokeColor: Color = ElectroColors.ElectricBlue,
    accentColor: Color = ElectroColors.TechViolet
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(
            width = (size.minDimension * 0.055f).coerceIn(2.5f, 5.5f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        when (illustrationKey.lowercase()) {
            "resistor" -> drawResistor(strokeColor, accentColor, stroke)
            "capacitor" -> drawCapacitor(strokeColor, accentColor, stroke, polarized = false)
            "cap_polarized" -> drawCapacitor(strokeColor, accentColor, stroke, polarized = true)
            "inductor" -> drawInductor(strokeColor, accentColor, stroke)
            "diode" -> drawDiode(strokeColor, accentColor, stroke)
            "bjt" -> drawBjt(strokeColor, accentColor, stroke)
            "mosfet" -> drawMosfet(strokeColor, accentColor, stroke)
            "ic" -> drawIcChip(strokeColor, accentColor, stroke)
            "relay" -> drawRelay(strokeColor, accentColor, stroke)
            "crystal" -> drawCrystal(strokeColor, accentColor, stroke)
            "rectifier" -> drawBridgeRectifier(strokeColor, accentColor, stroke)
            "multimeter" -> drawMultimeter(strokeColor, accentColor, stroke)
            "fuse" -> drawFuse(strokeColor, accentColor, stroke)
            else -> drawIcChip(strokeColor, accentColor, stroke)
        }
    }
}

private fun DrawScope.drawResistor(primary: Color, accent: Color, stroke: Stroke) {
    val cy = size.height / 2f
    val w = size.width
    val h = size.height * 0.22f
    val path = Path().apply {
        moveTo(w * 0.08f, cy)
        lineTo(w * 0.24f, cy)
        lineTo(w * 0.29f, cy - h)
        lineTo(w * 0.37f, cy + h)
        lineTo(w * 0.45f, cy - h)
        lineTo(w * 0.53f, cy + h)
        lineTo(w * 0.61f, cy - h)
        lineTo(w * 0.69f, cy + h)
        lineTo(w * 0.74f, cy)
        lineTo(w * 0.92f, cy)
    }
    drawPath(path, color = primary, style = stroke)
    drawCircle(accent, radius = stroke.width * 1.1f, center = Offset(w * 0.08f, cy))
    drawCircle(accent, radius = stroke.width * 1.1f, center = Offset(w * 0.92f, cy))
}

private fun DrawScope.drawCapacitor(primary: Color, accent: Color, stroke: Stroke, polarized: Boolean) {
    val cy = size.height / 2f
    val w = size.width
    val h = size.height * 0.32f
    drawLine(primary, Offset(w * 0.08f, cy), Offset(w * 0.42f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(w * 0.58f, cy), Offset(w * 0.92f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(accent, Offset(w * 0.42f, cy - h), Offset(w * 0.42f, cy + h), strokeWidth = stroke.width * 1.2f, cap = StrokeCap.Round)

    if (polarized) {
        val arcPath = Path().apply {
            moveTo(w * 0.62f, cy - h)
            quadraticTo(w * 0.52f, cy, w * 0.62f, cy + h)
        }
        drawPath(arcPath, color = primary, style = stroke)
        // Plus sign on left plate
        val px = w * 0.28f
        val py = cy - h * 0.55f
        val ps = size.minDimension * 0.07f
        drawLine(accent, Offset(px - ps, py), Offset(px + ps, py), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
        drawLine(accent, Offset(px, py - ps), Offset(px, py + ps), strokeWidth = stroke.width * 0.85f, cap = StrokeCap.Round)
    } else {
        drawLine(accent, Offset(w * 0.58f, cy - h), Offset(w * 0.58f, cy + h), strokeWidth = stroke.width * 1.2f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawInductor(primary: Color, accent: Color, stroke: Stroke) {
    val cy = size.height * 0.56f
    val w = size.width
    drawLine(primary, Offset(w * 0.08f, cy), Offset(w * 0.22f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(w * 0.78f, cy), Offset(w * 0.92f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    val count = 4
    val coilW = (w * 0.56f) / count
    val coilH = size.height * 0.34f
    for (i in 0 until count) {
        val left = w * 0.22f + i * coilW
        drawArc(
            color = primary,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(left, cy - coilH / 2f),
            size = Size(coilW, coilH),
            style = stroke
        )
    }
    drawLine(accent, Offset(w * 0.24f, cy - coilH * 0.68f), Offset(w * 0.76f, cy - coilH * 0.68f), strokeWidth = stroke.width * 0.9f, cap = StrokeCap.Round)
}

private fun DrawScope.drawDiode(primary: Color, accent: Color, stroke: Stroke) {
    val cy = size.height / 2f
    val w = size.width
    val h = size.height * 0.26f
    drawLine(primary, Offset(w * 0.1f, cy), Offset(w * 0.38f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(w * 0.62f, cy), Offset(w * 0.9f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    val tri = Path().apply {
        moveTo(w * 0.38f, cy - h)
        lineTo(w * 0.38f, cy + h)
        lineTo(w * 0.62f, cy)
        close()
    }
    drawPath(tri, color = accent, style = stroke)
    drawLine(primary, Offset(w * 0.62f, cy - h), Offset(w * 0.62f, cy + h), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBjt(primary: Color, accent: Color, stroke: Stroke) {
    val cx = size.width * 0.52f
    val cy = size.height * 0.5f
    val r = size.minDimension * 0.35f
    drawCircle(primary.copy(alpha = 0.65f), radius = r, center = Offset(cx, cy), style = stroke)
    // Base
    drawLine(primary, Offset(size.width * 0.12f, cy), Offset(cx - r * 0.3f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(accent, Offset(cx - r * 0.3f, cy - r * 0.55f), Offset(cx - r * 0.3f, cy + r * 0.55f), strokeWidth = stroke.width * 1.2f, cap = StrokeCap.Round)
    // Collector
    drawLine(primary, Offset(cx - r * 0.3f, cy - r * 0.25f), Offset(cx + r * 0.45f, cy - r * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(cx + r * 0.45f, cy - r * 0.72f), Offset(cx + r * 0.45f, size.height * 0.1f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Emitter
    drawLine(primary, Offset(cx - r * 0.3f, cy + r * 0.25f), Offset(cx + r * 0.45f, cy + r * 0.72f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(cx + r * 0.45f, cy + r * 0.72f), Offset(cx + r * 0.45f, size.height * 0.9f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawMosfet(primary: Color, accent: Color, stroke: Stroke) {
    val cx = size.width * 0.54f
    val cy = size.height * 0.5f
    val r = size.minDimension * 0.36f
    drawCircle(accent.copy(alpha = 0.65f), radius = r, center = Offset(cx, cy), style = stroke)
    // Insulated Gate
    drawLine(primary, Offset(size.width * 0.12f, cy + r * 0.35f), Offset(cx - r * 0.45f, cy + r * 0.35f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(cx - r * 0.45f, cy - r * 0.45f), Offset(cx - r * 0.45f, cy + r * 0.45f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Channel bars
    drawLine(accent, Offset(cx - r * 0.2f, cy - r * 0.5f), Offset(cx - r * 0.2f, cy - r * 0.2f), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
    drawLine(accent, Offset(cx - r * 0.2f, cy - r * 0.1f), Offset(cx - r * 0.2f, cy + r * 0.1f), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
    drawLine(accent, Offset(cx - r * 0.2f, cy + r * 0.2f), Offset(cx - r * 0.2f, cy + r * 0.5f), strokeWidth = stroke.width * 1.1f, cap = StrokeCap.Round)
    // Drain & Source
    drawLine(primary, Offset(cx - r * 0.2f, cy - r * 0.35f), Offset(cx + r * 0.45f, cy - r * 0.35f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(cx + r * 0.45f, cy - r * 0.35f), Offset(cx + r * 0.45f, size.height * 0.1f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(cx - r * 0.2f, cy + r * 0.35f), Offset(cx + r * 0.45f, cy + r * 0.35f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(cx + r * 0.45f, cy + r * 0.35f), Offset(cx + r * 0.45f, size.height * 0.9f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

private fun DrawScope.drawIcChip(primary: Color, accent: Color, stroke: Stroke) {
    val left = size.width * 0.28f
    val top = size.height * 0.22f
    val boxW = size.width * 0.44f
    val boxH = size.height * 0.56f
    drawRect(primary, topLeft = Offset(left, top), size = Size(boxW, boxH), style = stroke)
    // Pin 1 notch dot
    drawCircle(accent, radius = stroke.width * 0.9f, center = Offset(left + boxW * 0.25f, top + boxH * 0.25f))
    for (i in 0 until 3) {
        val py = top + boxH * (0.22f + i * 0.28f)
        drawLine(accent, Offset(size.width * 0.12f, py), Offset(left, py), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(accent, Offset(left + boxW, py), Offset(size.width * 0.88f, py), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawRelay(primary: Color, accent: Color, stroke: Stroke) {
    // Coil box on left + switch contact on right
    val coilL = size.width * 0.14f
    val coilT = size.height * 0.26f
    drawRect(primary, topLeft = Offset(coilL, coilT), size = Size(size.width * 0.24f, size.height * 0.48f), style = stroke)
    drawLine(primary, Offset(coilL + size.width * 0.12f, size.height * 0.12f), Offset(coilL + size.width * 0.12f, coilT), strokeWidth = stroke.width)
    drawLine(primary, Offset(coilL + size.width * 0.12f, coilT + size.height * 0.48f), Offset(coilL + size.width * 0.12f, size.height * 0.88f), strokeWidth = stroke.width)
    // Switch arm
    val sx = size.width * 0.56f
    drawLine(accent, Offset(sx, size.height * 0.78f), Offset(sx, size.height * 0.56f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(accent, Offset(sx, size.height * 0.56f), Offset(size.width * 0.78f, size.height * 0.30f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawCircle(primary, radius = stroke.width * 0.9f, center = Offset(size.width * 0.78f, size.height * 0.28f))
}

private fun DrawScope.drawCrystal(primary: Color, accent: Color, stroke: Stroke) {
    val cy = size.height / 2f
    val w = size.width
    val h = size.height * 0.34f
    drawLine(primary, Offset(w * 0.1f, cy), Offset(w * 0.32f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(w * 0.68f, cy), Offset(w * 0.9f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(w * 0.32f, cy - h * 0.7f), Offset(w * 0.32f, cy + h * 0.7f), strokeWidth = stroke.width)
    drawLine(primary, Offset(w * 0.68f, cy - h * 0.7f), Offset(w * 0.68f, cy + h * 0.7f), strokeWidth = stroke.width)
    drawRect(accent, topLeft = Offset(w * 0.4f, cy - h * 0.85f), size = Size(w * 0.2f, h * 1.7f), style = stroke)
}

private fun DrawScope.drawBridgeRectifier(primary: Color, accent: Color, stroke: Stroke) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.32f
    val path = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r, cy)
        close()
    }
    drawPath(path, color = primary, style = stroke)
    drawCircle(accent, radius = stroke.width, center = Offset(cx, cy - r))
    drawCircle(accent, radius = stroke.width, center = Offset(cx + r, cy))
    drawCircle(accent, radius = stroke.width, center = Offset(cx, cy + r))
    drawCircle(accent, radius = stroke.width, center = Offset(cx - r, cy))
}

private fun DrawScope.drawMultimeter(primary: Color, accent: Color, stroke: Stroke) {
    val left = size.width * 0.26f
    val top = size.height * 0.12f
    val w = size.width * 0.48f
    val h = size.height * 0.76f
    drawRect(primary, topLeft = Offset(left, top), size = Size(w, h), style = stroke)
    drawRect(accent, topLeft = Offset(left + w * 0.15f, top + h * 0.12f), size = Size(w * 0.7f, h * 0.28f), style = stroke)
    drawCircle(accent, radius = w * 0.22f, center = Offset(left + w / 2f, top + h * 0.64f), style = stroke)
}

private fun DrawScope.drawFuse(primary: Color, accent: Color, stroke: Stroke) {
    val cy = size.height / 2f
    val w = size.width
    val h = size.height * 0.18f
    drawLine(primary, Offset(w * 0.08f, cy), Offset(w * 0.26f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(primary, Offset(w * 0.74f, cy), Offset(w * 0.92f, cy), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawRect(accent, topLeft = Offset(w * 0.26f, cy - h), size = Size(w * 0.48f, h * 2f), style = stroke)
    val sPath = Path().apply {
        moveTo(w * 0.26f, cy)
        quadraticTo(w * 0.38f, cy - h * 0.8f, w * 0.5f, cy)
        quadraticTo(w * 0.62f, cy + h * 0.8f, w * 0.74f, cy)
    }
    drawPath(sPath, color = primary, style = stroke)
}
