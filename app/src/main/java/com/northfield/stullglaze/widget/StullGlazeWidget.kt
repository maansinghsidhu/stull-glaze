package com.northfield.stullglaze.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.stullglaze.MainActivity
import com.northfield.stullglaze.R
import com.northfield.stullglaze.data.local.StullDatabase
import com.northfield.stullglaze.domain.chemistry.DefaultCeramicLibrary
import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StullGlazeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val summary = loadWidgetSummary(context)
        provideContent {
            GlanceTheme {
                WidgetCard(
                    context = context,
                    recipeName = summary.name,
                    cone = summary.cone,
                    ratioText = summary.ratioText,
                    zoneLabel = summary.zoneLabel,
                )
            }
        }
    }

    private suspend fun loadWidgetSummary(context: Context): WidgetSummary =
        withContext(Dispatchers.IO) {
            val db = StullDatabase.getInstance(context)
            val dao = db.stullDao()
            val materials =
                dao.getAllMaterialsOnce().map { it.toDomain() }
                    .ifEmpty { DefaultCeramicLibrary.materials }
            val recipes =
                dao.getAllRecipesOnce().map { it.toDomain() }
                    .ifEmpty { DefaultCeramicLibrary.starterRecipes }
            val pinned = recipes.firstOrNull { it.isPinned } ?: recipes.first()
            val umf = UmfCalculator.calculate(pinned, materials.associateBy { it.id }, includeVectors = false)
            WidgetSummary(
                name = pinned.name,
                cone = context.getString(R.string.widget_cone_label, pinned.targetCone),
                ratioText =
                    String.format(
                        Locale.US,
                        "SiO₂ %.2f · Al₂O₃ %.2f · Si:Al %.1f",
                        umf.siO2,
                        umf.al2O3,
                        umf.siAlRatio,
                    ),
                zoneLabel = umf.zone.name,
            )
        }

    private data class WidgetSummary(
        val name: String,
        val cone: String,
        val ratioText: String,
        val zoneLabel: String,
    )
}

@Composable
private fun WidgetCard(
    context: Context,
    recipeName: String,
    cone: String,
    ratioText: String,
    zoneLabel: String,
) {
    val launchIntent =
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0xFFF7F3EE)))
                .clickable(actionStartActivity(launchIntent))
                .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style =
                    TextStyle(
                        color = ColorProvider(Color(0xFF3A6EA5)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "$cone · $zoneLabel",
                style =
                    TextStyle(
                        color = ColorProvider(Color(0xFFA84326)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = recipeName,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFF1C1917)),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = ratioText,
            style =
                TextStyle(
                    color = ColorProvider(Color(0xFF504943)),
                    fontSize = 12.sp,
                ),
            maxLines = 1,
        )
    }
}

class StullGlazeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StullGlazeWidget()
}
