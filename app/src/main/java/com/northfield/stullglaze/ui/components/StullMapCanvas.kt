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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.stullglaze.R
import com.northfield.stullglaze.domain.model.LineBlendStep
import com.northfield.stullglaze.domain.model.StullZone
import com.northfield.stullglaze.domain.model.UmfResult
import com.northfield.stullglaze.ui.theme.StullCrazeDark
import com.northfield.stullglaze.ui.theme.StullCrazeLight
import com.northfield.stullglaze.ui.theme.StullGlossDark
import com.northfield.stullglaze.ui.theme.StullGlossLight
import com.northfield.stullglaze.ui.theme.StullMatteDark
import com.northfield.stullglaze.ui.theme.StullMatteLight
import com.northfield.stullglaze.ui.theme.StullSatinDark
import com.northfield.stullglaze.ui.theme.StullSatinLight
import com.northfield.stullglaze.ui.theme.StullUnderfiredDark
import com.northfield.stullglaze.ui.theme.StullUnderfiredLight
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private data class StullPalette(
    val gridColor: Color,
    val labelColor: Color,
    val primaryColor: Color,
    val secondaryColor: Color,
    val matteColor: Color,
    val satinColor: Color,
    val glossColor: Color,
    val underfiredColor: Color,
    val crazeColor: Color,
)

private data class StullZoneLabels(
    val matte: String,
    val satin: String,
    val gloss: String,
    val underfired: String,
)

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

    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var panX by rememberSaveable { mutableFloatStateOf(0f) }
    var panY by rememberSaveable { mutableFloatStateOf(0f) }
    var hasInspected by rememberSaveable { mutableStateOf(false) }
    var inspectedAl by rememberSaveable { mutableDoubleStateOf(0.0) }
    var inspectedSi by rememberSaveable { mutableDoubleStateOf(0.0) }
    val inspectedPoint = if (hasInspected) inspectedAl to inspectedSi else null

    val palette =
        StullPalette(
            gridColor = MaterialTheme.colorScheme.outlineVariant,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            primaryColor = MaterialTheme.colorScheme.primary,
            secondaryColor = MaterialTheme.colorScheme.secondary,
            matteColor = if (isDark) StullMatteDark else StullMatteLight,
            satinColor = if (isDark) StullSatinDark else StullSatinLight,
            glossColor = if (isDark) StullGlossDark else StullGlossLight,
            underfiredColor = if (isDark) StullUnderfiredDark else StullUnderfiredLight,
            crazeColor = if (isDark) StullCrazeDark else StullCrazeLight,
        )
    val zoneLabels =
        StullZoneLabels(
            matte = stringResource(R.string.stull_zone_matte),
            satin = stringResource(R.string.stull_zone_satin),
            gloss = stringResource(R.string.stull_zone_gloss),
            underfired = stringResource(R.string.stull_zone_underfired),
        )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            StullMapHeader(
                zone = umf.zone,
                inspectedPoint = inspectedPoint,
                showVectors = showVectors,
                showReset = zoom > 1.02f || hasInspected,
                onToggleVectors = onToggleVectors,
                onReset = {
                    zoom = 1f
                    panX = 0f
                    panY = 0f
                    hasInspected = false
                },
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, palette.gridColor, RoundedCornerShape(12.dp))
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
                                val bounds = computeChartBounds(size.width.toFloat(), size.height.toFloat())
                                inspectedAl = screenToAl(offset.x, bounds, zoom, panX)
                                inspectedSi = screenToSi(offset.y, bounds, zoom, panY)
                                hasInspected = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bounds = computeChartBounds(size.width, size.height)
                    val mapper: (Double, Double) -> Offset = { al, si ->
                        mapChartPoint(al, si, bounds, zoom, panX, panY)
                    }
                    drawStullZones(mapper, textMeasurer, zoneLabels, palette)
                    drawStullGrid(bounds, mapper, textMeasurer, palette)
                    if (showLineBlend && lineBlendSteps.size >= 2) {
                        drawLineBlendOverlay(lineBlendSteps, mapper, textMeasurer, palette.secondaryColor)
                    }
                    drawVectorsAndMarker(
                        umf = umf,
                        showVectors = showVectors,
                        inspectedPoint = inspectedPoint,
                        bounds = bounds,
                        mapper = mapper,
                        textMeasurer = textMeasurer,
                        palette = palette,
                    )
                }
            }
        }
    }
}

@Composable
private fun StullMapHeader(
    zone: StullZone,
    inspectedPoint: Pair<Double, Double>?,
    showVectors: Boolean,
    showReset: Boolean,
    onToggleVectors: () -> Unit,
    onReset: () -> Unit,
) {
    val zoneLabelRes =
        when (zone) {
            StullZone.MATTE -> R.string.stull_zone_matte
            StullZone.SATIN -> R.string.stull_zone_satin
            StullZone.GLOSS -> R.string.stull_zone_gloss
            StullZone.UNDERFIRED -> R.string.stull_zone_underfired
            StullZone.CRAZE_RISK -> R.string.stull_zone_craze
        }
    val zoneBg =
        if (zone == StullZone.CRAZE_RISK) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.tertiaryContainer
        }
    val zoneFg =
        if (zone == StullZone.CRAZE_RISK) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onTertiaryContainer
        }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
            Text(
                text = stringResource(R.string.stull_canvas_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (inspectedPoint != null) {
                Text(
                    text =
                        stringResource(
                            R.string.stull_tap_readout,
                            inspectedPoint.second,
                            inspectedPoint.first,
                        ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text =
                        "${stringResource(R.string.stull_axis_al2o3)} vs " +
                            stringResource(R.string.stull_axis_sio2),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(zoneLabelRes),
                style = MaterialTheme.typography.labelLarge,
                color = zoneFg,
                maxLines = 1,
                modifier =
                    Modifier
                        .background(zoneBg, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("pill_stull_zone"),
            )
            FilterChip(
                selected = showVectors,
                onClick = onToggleVectors,
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_toggle_vectors"),
                label = {
                    Text(
                        text = stringResource(R.string.btn_toggle_vectors),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
            if (showReset) {
                TextButton(
                    onClick = onReset,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_reset_stull"),
                ) {
                    Text(text = stringResource(R.string.btn_reset_view), maxLines = 1)
                }
            }
        }
    }
}

private fun mapChartPoint(
    al: Double,
    si: Double,
    bounds: ChartBounds,
    zoom: Float,
    panX: Float,
    panY: Float,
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

private fun DrawScope.drawStullZones(
    mapPoint: (Double, Double) -> Offset,
    textMeasurer: TextMeasurer,
    labels: StullZoneLabels,
    palette: StullPalette,
) {
    drawZonePolygon(
        points =
            listOf(
                mapPoint(0.28, 1.60),
                mapPoint(0.75, 3.80),
                mapPoint(0.75, 1.80),
                mapPoint(0.32, 1.40),
            ),
        fill = palette.matteColor.copy(alpha = 0.14f),
        stroke = palette.matteColor.copy(alpha = 0.45f),
    )
    drawZonePolygon(
        points =
            listOf(
                mapPoint(0.22, 1.60),
                mapPoint(0.72, 5.20),
                mapPoint(0.75, 3.80),
                mapPoint(0.28, 1.60),
            ),
        fill = palette.satinColor.copy(alpha = 0.13f),
        stroke = palette.satinColor.copy(alpha = 0.42f),
    )
    drawZonePolygon(
        points =
            listOf(
                mapPoint(0.18, 2.20),
                mapPoint(0.55, 5.80),
                mapPoint(0.72, 5.20),
                mapPoint(0.22, 1.60),
            ),
        fill = palette.glossColor.copy(alpha = 0.13f),
        stroke = palette.glossColor.copy(alpha = 0.42f),
    )
    drawSmallLabel(textMeasurer, labels.matte, mapPoint(0.52, 2.35), palette.matteColor)
    drawSmallLabel(textMeasurer, labels.satin, mapPoint(0.46, 3.15), palette.satinColor)
    drawSmallLabel(textMeasurer, labels.gloss, mapPoint(0.32, 4.15), palette.glossColor)
    drawSmallLabel(textMeasurer, labels.underfired, mapPoint(0.74, 1.55), palette.underfiredColor)
}

private fun DrawScope.drawStullGrid(
    bounds: ChartBounds,
    mapPoint: (Double, Double) -> Offset,
    textMeasurer: TextMeasurer,
    palette: StullPalette,
) {
    listOf(0.2, 0.4, 0.6, 0.8).forEach { al ->
        val topPt = mapPoint(al, SI_MAX)
        val botPt = mapPoint(al, SI_MIN)
        drawLine(palette.gridColor, topPt, botPt, strokeWidth = 1f)
        drawSmallLabel(
            textMeasurer,
            String.format(Locale.US, "%.1f", al),
            Offset(botPt.x - 10f, bounds.bottom + 4f),
            palette.labelColor,
        )
    }
    listOf(2.0, 3.0, 4.0, 5.0).forEach { si ->
        val leftPt = mapPoint(AL_MIN, si)
        val rightPt = mapPoint(AL_MAX, si)
        drawLine(palette.gridColor, leftPt, rightPt, strokeWidth = 1f)
        drawSmallLabel(
            textMeasurer,
            String.format(Locale.US, "%.0f", si),
            Offset(4f, leftPt.y - 8f),
            palette.labelColor,
        )
    }
}

private fun DrawScope.drawLineBlendOverlay(
    steps: List<LineBlendStep>,
    mapPoint: (Double, Double) -> Offset,
    textMeasurer: TextMeasurer,
    accent: Color,
) {
    val pts =
        steps.map { step ->
            mapPoint(
                step.umf.al2O3.coerceIn(AL_MIN, AL_MAX),
                step.umf.siO2.coerceIn(SI_MIN, SI_MAX),
            )
        }
    for (i in 0 until pts.lastIndex) {
        drawLine(
            color = accent,
            start = pts[i],
            end = pts[i + 1],
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
        )
    }
    pts.forEachIndexed { idx, pt ->
        drawCircle(color = accent, radius = 6f, center = pt)
        drawSmallLabel(textMeasurer, "${idx + 1}", Offset(pt.x + 6f, pt.y - 12f), accent)
    }
}

private fun DrawScope.drawVectorsAndMarker(
    umf: UmfResult,
    showVectors: Boolean,
    inspectedPoint: Pair<Double, Double>?,
    bounds: ChartBounds,
    mapper: (Double, Double) -> Offset,
    textMeasurer: TextMeasurer,
    palette: StullPalette,
) {
    val activePt =
        mapper(
            umf.al2O3.coerceIn(AL_MIN, AL_MAX),
            umf.siO2.coerceIn(SI_MIN, SI_MAX),
        )
    if (showVectors) {
        umf.vectors.forEach { vec ->
            val endPt =
                mapper(
                    vec.targetAl2O3.coerceIn(AL_MIN, AL_MAX),
                    vec.targetSiO2.coerceIn(SI_MIN, SI_MAX),
                )
            val dx = endPt.x - activePt.x
            val dy = endPt.y - activePt.y
            if (dx * dx + dy * dy > 36f) {
                drawVectorArrow(activePt, endPt, palette.primaryColor.copy(alpha = 0.78f))
                drawSmallLabel(
                    textMeasurer,
                    vec.label.removePrefix("+5% "),
                    Offset(endPt.x + 4f, endPt.y - 8f),
                    palette.primaryColor,
                )
            }
        }
    }
    inspectedPoint?.let { (tapAl, tapSi) ->
        drawCircle(
            color = palette.crazeColor,
            radius = 7f,
            center = mapper(tapAl, tapSi),
            style = Stroke(width = 2.5f),
        )
    }
    val markerColor =
        when (umf.zone) {
            StullZone.MATTE -> palette.matteColor
            StullZone.SATIN -> palette.satinColor
            StullZone.GLOSS -> palette.glossColor
            StullZone.CRAZE_RISK -> palette.crazeColor
            StullZone.UNDERFIRED -> palette.underfiredColor
        }
    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
    val crossColor = markerColor.copy(alpha = 0.45f)
    drawLine(
        color = crossColor,
        start = Offset(bounds.left, activePt.y),
        end = Offset(bounds.right, activePt.y),
        strokeWidth = 1.5f,
        pathEffect = dash,
    )
    drawLine(
        color = crossColor,
        start = Offset(activePt.x, bounds.top),
        end = Offset(activePt.x, bounds.bottom),
        strokeWidth = 1.5f,
        pathEffect = dash,
    )
    drawCircle(markerColor.copy(alpha = 0.25f), radius = 16f, center = activePt)
    drawCircle(markerColor, radius = 8f, center = activePt)
    drawCircle(Color.White, radius = 3.5f, center = activePt)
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
        left = 36f,
        top = 12f,
        right = (width - 14f).coerceAtLeast(70f),
        bottom = (height - 28f).coerceAtLeast(70f),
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
    val style =
        TextStyle(
            color = color,
            fontSize = 10.sp,
            fontFeatureSettings = "tnum",
        )
    val measured = textMeasurer.measure(text = text, style = style)
    val clampedX = topLeft.x.coerceIn(2f, (size.width - measured.size.width - 4f).coerceAtLeast(2f))
    val clampedY = topLeft.y.coerceIn(2f, (size.height - measured.size.height - 2f).coerceAtLeast(2f))
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(clampedX, clampedY),
    )
}

private const val AL_MIN = 0.10
private const val AL_MAX = 1.00
private const val SI_MIN = 1.00
private const val SI_MAX = 6.00
