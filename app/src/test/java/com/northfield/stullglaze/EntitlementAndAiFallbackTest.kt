package com.northfield.stullglaze

import androidx.test.core.app.ApplicationProvider
import com.northfield.stullglaze.data.billing.PlayBillingManager
import com.northfield.stullglaze.data.cloud.TileDefectAiAdvisor
import com.northfield.stullglaze.data.export.GlazeDossierPdfExporter
import com.northfield.stullglaze.domain.chemistry.DefaultCeramicLibrary
import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import com.northfield.stullglaze.domain.model.AppTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EntitlementAndAiFallbackTest {
    @Test
    fun `debug pro preview toggles AppTier between FREE and PRO cleanly`() {
        val app = ApplicationProvider.getApplicationContext<StullGlazeApplication>()
        val billing = PlayBillingManager(app)

        assertEquals(AppTier.FREE, billing.state.value.tier)
        billing.setDebugProPreview(true)
        assertEquals(AppTier.PRO, billing.state.value.tier)
        assertTrue(billing.state.value.isDebugPreview)

        billing.setDebugProPreview(false)
        assertEquals(AppTier.FREE, billing.state.value.tier)
        assertFalse(billing.state.value.isDebugPreview)
    }

    @Test
    fun `offline tile defect advisor diagnoses crazing and pinholing deterministically`() {
        val app = ApplicationProvider.getApplicationContext<StullGlazeApplication>()
        val advisor = TileDefectAiAdvisor(app)
        val matsById = DefaultCeramicLibrary.materials.associateBy { it.id }
        val leach = DefaultCeramicLibrary.starterRecipes.first()
        val umf = UmfCalculator.calculate(leach, matsById)

        val crazeDiag = advisor.offlineDeterministicDiagnosis(umf, "Fine crazing lines after cooling")
        assertTrue(crazeDiag.defectType.contains("Crazing"))
        assertTrue(crazeDiag.targetSiO2Delta > 0.0)

        val pinholeDiag = advisor.offlineDeterministicDiagnosis(umf, "Small pinholes and blisters")
        assertTrue(pinholeDiag.defectType.contains("Pinholing"))
    }

    @Test
    fun `pdf dossier exporter writes non-empty pdf file to cache`() {
        val app = ApplicationProvider.getApplicationContext<StullGlazeApplication>()
        val matsById = DefaultCeramicLibrary.materials.associateBy { it.id }
        val leach = DefaultCeramicLibrary.starterRecipes.first()
        val umf = UmfCalculator.calculate(leach, matsById)
        val sched = DefaultCeramicLibrary.starterKilnSchedules.first()

        val pdfFile =
            GlazeDossierPdfExporter.exportToCachePdf(
                context = app,
                recipe = leach,
                umf = umf,
                batchGrams = 5000.0,
                schedule = sched,
                useFahrenheit = false,
            )

        assertTrue(pdfFile.exists())
        assertTrue(pdfFile.length() > 500)
        assertTrue(pdfFile.readBytes().take(4) == listOf<Byte>(0x25, 0x50, 0x44, 0x46))
    }
}
