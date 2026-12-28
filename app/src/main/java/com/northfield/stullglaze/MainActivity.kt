package com.northfield.stullglaze

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.stullglaze.data.export.RecipeExchangeSerializer
import com.northfield.stullglaze.ui.screens.StudioShellActions
import com.northfield.stullglaze.ui.screens.StudioShellScreen
import com.northfield.stullglaze.ui.theme.StullGlazeTheme
import com.northfield.stullglaze.ui.viewmodel.StudioPane
import com.northfield.stullglaze.ui.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: StudioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            StullGlazeTheme(dynamicColor = uiState.prefs.dynamicColorEnabled) {
                StudioShellScreen(
                    state = uiState,
                    actions =
                        StudioShellActions(
                            onSelectPane = viewModel::selectPane,
                            onSelectRecipe = viewModel::selectRecipe,
                            onCreateRecipe = viewModel::createNewRecipe,
                            onPinWidget = viewModel::pinRecipeToWidget,
                            onToggleVectors = viewModel::toggleVectorsOnCanvas,
                            onSetBatchGrams = viewModel::setBatchGrams,
                            onUpdateIngredientPercent = viewModel::updateIngredientPercent,
                            onAddOrSwapIngredient = viewModel::addOrSwapIngredient,
                            onRemoveIngredient = viewModel::removeIngredient,
                            onSaveMaterial = viewModel::saveMaterial,
                            onSaveKilnSchedule = viewModel::saveKilnSchedule,
                            onAddTestTile = viewModel::addTestTilePhoto,
                            onDeleteTestTile = viewModel::deleteTestTile,
                            onRunAiDiagnosis = viewModel::runDefectDiagnosis,
                            onSelectBlendPartner = viewModel::selectBlendPartner,
                            onImportRecipeText = viewModel::importSharedRecipeText,
                            onExportPdf = viewModel::exportStudioDossierPdf,
                            onSetFahrenheit = viewModel::setUseFahrenheit,
                            onSetDynamicColor = viewModel::setDynamicColor,
                            onSetDebugPro = viewModel::setDebugProPreview,
                            onPurchaseProduct = { productId ->
                                viewModel.billingManager.launchPurchase(this@MainActivity, productId)
                            },
                            onRestorePurchases = { viewModel.billingManager.restorePurchases() },
                            onGoogleSignIn = viewModel::signInWithGoogle,
                            onGoogleSignOut = viewModel::signOutGoogle,
                            onSyncNow = viewModel::syncCloudBinder,
                            onClearFeedback = viewModel::clearFeedback,
                        ),
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.billingManager.onResumeRefresh()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return
        when (incoming.action) {
            ACTION_OPEN_KILN_LOG -> viewModel.selectPane(StudioPane.KILN_TILES)
            ACTION_OPEN_FORMULA -> viewModel.selectPane(StudioPane.FORMULA)
            Intent.ACTION_SEND -> {
                val sharedText = incoming.getStringExtra(Intent.EXTRA_TEXT)
                if (!sharedText.isNullOrBlank()) {
                    viewModel.importSharedRecipeText(sharedText)
                    return
                }
                val streamUri = incoming.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
                if (streamUri != null) {
                    readBoundedUriText(streamUri)?.let { viewModel.importSharedRecipeText(it) }
                }
            }
            Intent.ACTION_VIEW -> {
                val dataUri = incoming.data ?: return
                readBoundedUriText(dataUri)?.let { viewModel.importSharedRecipeText(it) }
            }
        }
    }

    private fun readBoundedUriText(uri: android.net.Uri): String? =
        runCatching {
            val maxBytes = RecipeExchangeSerializer.MAX_IMPORT_BYTES
            contentResolver.openInputStream(uri)?.use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(4096)
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > maxBytes) return null
                    out.write(buf, 0, read)
                }
                out.toString(Charsets.UTF_8.name())
            }
        }.getOrNull()

    companion object {
        const val ACTION_OPEN_KILN_LOG = "com.northfield.stullglaze.ACTION_KILN_LOG"
        const val ACTION_OPEN_FORMULA = "com.northfield.stullglaze.ACTION_FORMULA"
    }
}
