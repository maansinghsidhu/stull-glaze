package com.northfield.stullglaze.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.stullglaze.R
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.StullZone
import com.northfield.stullglaze.domain.model.UmfResult
import com.northfield.stullglaze.ui.viewmodel.StudioPane
import java.util.Locale

@Composable
fun FolioTimelineHeader(
    recipes: List<GlazeRecipe>,
    activeRecipe: GlazeRecipe,
    umf: UmfResult,
    isPro: Boolean,
    selectedPane: StudioPane,
    onSelectRecipe: (String) -> Unit,
    onNewRecipeClick: () -> Unit,
    onPinWidgetClick: () -> Unit,
    onSelectPane: (StudioPane) -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text =
                            String.format(
                                Locale.US,
                                "SiO₂ %.2f · Al₂O₃ %.2f · Si:Al %.1f",
                                umf.siO2,
                                umf.al2O3,
                                umf.siAlRatio,
                            ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onOpenPaywall,
                        shape = RoundedCornerShape(10.dp),
                        color =
                            if (isPro) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_tier_badge"),
                    ) {
                        Text(
                            text =
                                if (isPro) {
                                    stringResource(R.string.badge_pro)
                                } else {
                                    stringResource(R.string.btn_upgrade_pro)
                                },
                            style = MaterialTheme.typography.labelLarge,
                            color =
                                if (isPro) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        )
                    }

                    IconButton(
                        onClick = onPinWidgetClick,
                        modifier = Modifier.testTag("btn_pin_widget"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PushPin,
                            contentDescription = stringResource(R.string.btn_pin_widget),
                        )
                    }

                    IconButton(
                        onClick = onOpenGlossary,
                        modifier = Modifier.testTag("btn_glossary"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = stringResource(R.string.btn_glossary),
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("btn_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.btn_settings),
                        )
                    }
                }
            }

            // Glaze Folio Recipe Chips + Zone Indicator
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = false,
                    onClick = onNewRecipeClick,
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_new_recipe"),
                    label = {
                        Text(
                            text = stringResource(R.string.btn_new_recipe),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
                recipes.forEach { recipe ->
                    FilterChip(
                        selected = recipe.id == activeRecipe.id,
                        onClick = { onSelectRecipe(recipe.id) },
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_recipe_${recipe.id}"),
                        label = {
                            Text(
                                text = "${recipe.name} · C${recipe.targetCone}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }

            // Studio Section Navigation Strip
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val tabs =
                    listOf(
                        Triple(StudioPane.FORMULA, R.string.tab_formula, "tab_formula"),
                        Triple(StudioPane.MATERIALS, R.string.tab_materials, "tab_materials"),
                        Triple(StudioPane.KILN_TILES, R.string.tab_kiln_tiles, "tab_kiln"),
                        Triple(StudioPane.BLEND_EXPORT, R.string.tab_blend_export, "tab_blend"),
                    )
                tabs.forEach { (pane, labelRes, tag) ->
                    val selected = selectedPane == pane
                    Surface(
                        onClick = { onSelectPane(pane) },
                        shape = RoundedCornerShape(10.dp),
                        color =
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                        modifier =
                            Modifier
                                .heightIn(min = 48.dp)
                                .testTag(tag),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color =
                                if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        )
                    }
                }
                ZonePill(zone = umf.zone)
            }
        }
    }
}

@Composable
private fun ZonePill(zone: StullZone) {
    val labelRes =
        when (zone) {
            StullZone.MATTE -> R.string.stull_zone_matte
            StullZone.SATIN -> R.string.stull_zone_satin
            StullZone.GLOSS -> R.string.stull_zone_gloss
            StullZone.UNDERFIRED -> R.string.stull_zone_underfired
            StullZone.CRAZE_RISK -> R.string.stull_zone_craze
        }
    val bgColor =
        when (zone) {
            StullZone.CRAZE_RISK -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.tertiaryContainer
        }
    val fgColor =
        when (zone) {
            StullZone.CRAZE_RISK -> MaterialTheme.colorScheme.onErrorContainer
            else -> MaterialTheme.colorScheme.onTertiaryContainer
        }
    Text(
        text = stringResource(labelRes),
        style = MaterialTheme.typography.labelLarge,
        color = fgColor,
        modifier =
            Modifier
                .background(bgColor, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag("pill_stull_zone"),
    )
}
