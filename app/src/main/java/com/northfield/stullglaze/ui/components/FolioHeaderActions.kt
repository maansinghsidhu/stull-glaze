package com.northfield.stullglaze.ui.components

import com.northfield.stullglaze.ui.viewmodel.StudioPane

data class FolioHeaderActions(
    val onSelectRecipe: (String) -> Unit,
    val onNewRecipeClick: () -> Unit,
    val onPinWidgetClick: () -> Unit,
    val onSelectPane: (StudioPane) -> Unit,
    val onOpenPaywall: () -> Unit,
    val onOpenGlossary: () -> Unit,
    val onOpenSettings: () -> Unit,
)
