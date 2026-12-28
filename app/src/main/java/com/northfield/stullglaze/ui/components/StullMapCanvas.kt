package com.northfield.stullglaze.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.stullglaze.R
import com.northfield.stullglaze.domain.model.LineBlendStep
import com.northfield.stullglaze.domain.model.StullZone
import com.northfield.stullglaze.domain.model.UmfResult
import com.northfield.stullglaze.ui.theme.StullCrazeDark
import com.northfield.stullglaze.ui.theme.StullCrazeLight
import com.northfield.stullglaze.ui.theme.StullGlossColor
import com.northfield.stullglaze.ui.theme.StullMatteColor
import com.northfield.stullglaze.ui.theme.StullSatinColor
import com.northfield.stullglaze.ui.theme.StullUnderfiredColor
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StullMapCanvas(
    umf: UmfResult,
    showVectors: Boolean,
    showLineBlend: Boolean,
    lineBlendSteps: List<LineBlendStep>,
    onToggleVectors: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var inspectedPoint by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val crazeColor = if (isDark) StullCrazeDark else StullCrazeLight

    val matteText = stringResource(R.string.stull_zone_matte)
    val satinText = stringResource(R.string.stull_zone_satin)
    val glossText = stringResource(R.string.stull_zone_gloss)
    val underfiredText = stringResource(R.string.stull_zone_underfired)
    val axisAlText = stringResource(R.string.stull_axis_al2o3)
    val axisSiText = stringResource(R.string.stull_axis_sio2)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.stull_canvas_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val inspect = inspectedPoint
                    if (inspect != null) {
                        Text(
                            text =
                                stringResource(
                                    R.string.stull_tap_readout,
                                    inspect.second,
                                    inspect.first,
                                ),
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor,
                        )
                    } else {
                        Text(
                            text = "$axisAlText vs $axisSiText",
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = showVectors,
                        onClick = onToggleVectors,
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_toggle_vectors"),
                        label = {
                            Text(
                                text = stringResource(R.string.btn_toggle_vectors),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                    )
                    if (zoom > 1.02f || inspectedPoint != null) {
                        TextButton(
                            onClick = {
                                zoom = 1f
                                panX = 0f
                                panY = 0f
                                inspectedPoint = null
                            },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_reset_stull"),
                        ) {
                            Text(text = stringResource(R.string.btn_reset_view))
                        }
                    }
                }
            }

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, gridColor, RoundedCornerShape(12.dp))
                        .testTag("stull_map_canvas")
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                val newZoom = (zoom * gestureZoom).coerceIn(1f, 3.2f)
                                zoom = newZoom
                                if (newZoom > 1f) {
                                    val maxOffset = 220f * (newZoom - 1f)
                                    panX = (panX + pan.x).coerceIn(-maxOffset, maxOffset)
                                    panY = (panY + pan.y).coerceIn(-maxOffset, maxOffset)
                                } else {
                                    panX = 0f
                                    panY = 0f
                                }
                            }
                        }
                        .pointerInput(zoom, panX, panY) {
                            detectTapGestures { offset ->
                                val chartRect = computeChartBounds(size.width.toFloat(), size.height.toFloat())
                                val al = screenToAl(offset.x, chartRect, zoom, panX)
                                val si = screenToSi(offset.y, chartRect, zoom, panY)
                                inspectedPoint = al to si
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bounds = computeChartBounds(size.width, size.height)

                    fun mapPoint(
                        al: Double,
                        si: Double,
                    ): Offset {
                        val normX = ((al - AL_MIN) / (AL_MAX - AL_MIN)).toFloat()
                        val normY = (1.0 - (si - SI_MIN) / (SI_MAX - SI_MIN)).toFloat()
                        val baseX = bounds.left + normX * bounds.width
                        val baseY = bounds.top + normY * bounds.height
                        val cx = bounds.left + bounds.width / 2f
                        val cy = bounds.top + bounds.height / 2f
                        return Offset(
                            x = cx + (baseX - cx) * zoom + panX,
                            y = cy + (baseY - cy) * zoom + panY,
                        )
                    }

                    // Zone envelopes (Matte, Satin, Gloss, Underfired)
                    drawZonePolygon(
                        points =
                            listOf(
                                mapPoint(0.28, 1.60),
                                mapPoint(0.75, 3.80),
                                mapPoint(0.75, 1.80),
                                mapPoint(0.32, 1.40),
                            ),
                        fill = StullMatteColor.copy(alpha = 0.14f),
                        stroke = StullMatteColor.copy(alpha = 0.45f),
                    )
                    drawZonePolygon(
                        points =
                            listOf(
                                mapPoint(0.22, 1.60),
                                mapPoint(0.72, 5.20),
                                mapPoint(0.75, 3.80),
                                mapPoint(0.28, 1.60),
                            ),
                        fill = StullSatinColor.copy(alpha = 0.13f),
                        stroke = StullSatinColor.copy(alpha = 0.42f),
                    )
                    drawZonePolygon(
                        points =
                            listOf(
                                mapPoint(0.18, 2.20),
                                mapPoint(0.55, 5.80),
                                mapPoint(0.72, 5.20),
                                mapPoint(0.22, 1.60),
                            ),
                        fill = StullGlossColor.copy(alpha = 0.13f),
                        stroke = StullGlossColor.copy(alpha = 0.42f),
                    )

                    // Grid lines
                    val alTicks = listOf(0.2, 0.4, 0.6, 0.8)
                    val siTicks = listOf(2.0, 3.0, 4.0, 5.0)
                    alTicks.forEach { al ->
                        val topPt = mapPoint(al, SI_MAX)
                        val botPt = mapPoint(al, SI_MIN)
                        drawLine(gridColor, topPt, botPt, strokeWidth = 1f)
                        drawSmallLabel(
                            textMeasurer,
                            String.format(java.util.Locale.US, "%.1f", al),
                            Offset(botPt.x - 10f, bounds.bottom + 4f),
                            labelColor,
                        )
                    }
                    siTicks.forEach { si ->
                        val leftPt = mapPoint(AL_MIN, si)
                        val rightPt = mapPoint(AL_MAX, si)
                        drawLine(gridColor, leftPt, rightPt, strokeWidth = 1f)
                        drawSmallLabel(
                            textMeasurer,
                            String.format(java.util.Locale.US, "%.0f", si),
                            Offset(4f, leftPt.y - 8f),
                            labelColor,
                        )
                    }

                    // Zone labels
                    drawSmallLabel(textMeasurer, matteText, mapPoint(0.52, 2.35), StullMatteColor)
                    drawSmallLabel(textMeasurer, satinText, mapPoint(0.46, 3.15), StullSatinColor)
                    drawSmallLabel(textMeasurer, glossText, mapPoint(0.32, 4.15), StullGlossColor)
                    drawSmallLabel(textMeasurer, underfiredText, mapPoint(0.78, 1.55), StullUnderfiredColor)

                    // Line blend path & dots
                    if (showLineBlend && lineBlendSteps.size >= 2) {
                        val pts =
                            lineBlendSteps.map { step ->
                                mapPoint(
                                    step.umf.al2O3.coerceIn(AL_MIN, AL_MAX),
                                    step.umf.siO2.coerceIn(SI_MIN, SI_MAX),
                                )
                            }
                        for (i in 0 until pts.lastIndex) {
                            drawLine(
                                color = secondaryColor,
                                start = pts[i],
                                end = pts[i + 1],
                                strokeWidth = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                            )
                        }
                        pts.forEachIndexed { idx, pt ->
                            drawCircle(color = secondaryColor, radius = 6f, center = pt)
                            drawSmallLabel(
                                textMeasurer,
                                "${idx + 1}",
                                Offset(pt.x + 6f, pt.y - 12f),
                                secondaryColor,
                            )
                        }
                    }

                    // Active Glaze Coordinate
                    val activeAl = umf.al2O3.coerceIn(AL_MIN, AL_MAX)
                    val activeSi = umf.siO2.coerceIn(SI_MIN, SI_MAX)
                    val activePt = mapPoint(activeAl, activeSi)

                    // Ingredient directional vector arrows
                    if (showVectors) {
                        umf.vectors.forEach { vec ->
                            val endPt =
                                mapPoint(
                                    vec.targetAl2O3.coerceIn(AL_MIN, AL_MAX),
                                    vec.targetSiO2.coerceIn(SI_MIN, SI_MAX),
                                )
                            val dx = endPt.x - activePt.x
                            val dy = endPt.y - activePt.y
                            if (dx * dx + dy * dy > 36f) {
                                drawVectorArrow(
                                    start = activePt,
                                    end = endPt,
                                    color = primaryColor.copy(alpha = 0.78f),
                                )
                                drawSmallLabel(
                                    textMeasurer = textMeasurer,
                                    text = vec.label.removePrefix("+5% "),
                                    topLeft = Offset(endPt.x + 4f, endPt.y - 8f),
                                    color = primaryColor,
                                )
                            }
                        }
                    }

                    // Inspected tap point
                    inspectedPoint?.let { (tapAl, tapSi) ->
                        val tapPt = mapPoint(tapAl, tapSi)
                        drawCircle(
                            color = crazeColor,
                            radius = 7f,
                            center = tapPt,
                            style = Stroke(width = 2.5f),
                        )
                    }

                    // Active Glaze Crosshair Marker
                    val markerColor =
                        when (umf.zone) {
                            StullZone.MATTE -> StullMatteColor
                            StullZone.SATIN -> StullSatinColor
                            StullZone.GLOSS -> StullGlossColor
                            StullZone.CRAZE_RISK -> crazeColor
                            StullZone.UNDERFIRED -> StullUnderfiredColor
                        }
                    drawLine(
                        color = markerColor.copy(alpha = 0.45f),
                        start = Offset(bounds.left, activePt.y),
                        end = Offset(bounds.right, activePt.y),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                    )
                    drawLine(
                        color = markerColor.copy(alpha = 0.45f),
                        start = Offset(activePt.x, bounds.top),
                        end = Offset(activePt.x, bounds.bottom),
                        strokeWidth = 1.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                    )
                    drawCircle(
                        color = markerColor.copy(alpha = 0.25f),
                        radius = 16f,
                        center = activePt,
                    )
                    drawCircle(
                        color = markerColor,
                        radius = 8f,
                        center = activePt,
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.5f,
                        center = activePt,
                    )
                }
            }
        }
    }
}

private data class ChartBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

private fun computeChartBounds(
    width: Float,
    height: Float,
): ChartBounds =
    ChartBounds(
        left = 30f,
        top = 12f,
        right = (width - 14f).coerceAtLeast(60f),
        bottom = (height - 22f).coerceAtLeast(60f),
    )

private fun screenToAl(
    x: Float,
    bounds: ChartBounds,
    zoom: Float,
    panX: Float,
): Double {
    val cx = bounds.left + bounds.width / 2f
    val unzoomedX = ((x - panX - cx) / zoom) + cx
    val norm = ((unzoomedX - bounds.left) / bounds.width).coerceIn(0f, 1f)
    return AL_MIN + norm * (AL_MAX - AL_MIN)
}

private fun screenToSi(
    y: Float,
    bounds: ChartBounds,
    zoom: Float,
    panY: Float,
): Double {
    val cy = bounds.top + bounds.height / 2f
    val unzoomedY = ((y - panY - cy) / zoom) + cy
    val norm = ((unzoomedY - bounds.top) / bounds.height).coerceIn(0f, 1f)
    return SI_MAX - norm * (SI_MAX - SI_MIN)
}

private fun DrawScope.drawZonePolygon(
    points: List<Offset>,
    fill: Color,
    stroke: Color,
) {
    if (points.size < 3) return
    val path =
        Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
    drawPath(path = path, color = fill)
    drawPath(
        path = path,
        color = stroke,
        style =
            Stroke(
                width = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
            ),
    )
}

private fun DrawScope.drawVectorArrow(
    start: Offset,
    end: Offset,
    color: Color,
) {
    drawLine(color = color, start = start, end = end, strokeWidth = 2.6f)
    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val headLen = 11.0
    val wing = 0.48
    val p1 =
        Offset(
            x = end.x - (headLen * cos(angle - wing)).toFloat(),
            y = end.y - (headLen * sin(angle - wing)).toFloat(),
        )
    val p2 =
        Offset(
            x = end.x - (headLen * cos(angle + wing)).toFloat(),
            y = end.y - (headLen * sin(angle + wing)).toFloat(),
        )
    drawLine(color = color, start = end, end = p1, strokeWidth = 2.4f)
    drawLine(color = color, start = end, end = p2, strokeWidth = 2.4f)
}

private fun DrawScope.drawSmallLabel(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    color: Color,
) {
    if (topLeft.x < 0f || topLeft.y < 0f || topLeft.x > size.width - 12f || topLeft.y > size.height - 10f) {
        return
    }
    drawText(
        textMeasurer = textMeasurer,
        text = text,
        topLeft = topLeft,
        style =
            TextStyle(
                color = color,
                fontSize = 10.sp,
                fontFeatureSettings = "tnum",
            ),
    )
}

private const val AL_MIN = 0.10
private const val AL_MAX = 1.00
private const val SI_MIN = 1.00
private const val SI_MAX = 6.00
