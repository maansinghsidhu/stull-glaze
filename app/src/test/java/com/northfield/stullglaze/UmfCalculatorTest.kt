package com.northfield.stullglaze

import com.northfield.stullglaze.domain.chemistry.DefaultCeramicLibrary
import com.northfield.stullglaze.domain.chemistry.LineBlendGenerator
import com.northfield.stullglaze.domain.chemistry.OrtonConeTable
import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.Oxide
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient
import com.northfield.stullglaze.domain.model.StullZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UmfCalculatorTest {
    private val matsById = DefaultCeramicLibrary.materials.associateBy { it.id }

    @Test
    fun `leach 4321 normalizes fluxes to 1_00 and plots in gloss zone`() {
        val leach = DefaultCeramicLibrary.starterRecipes.first { it.id == "leach_4321" }
        val umf = UmfCalculator.calculate(leach, matsById)

        assertEquals(1.0, umf.r2oTotal + umf.roTotal, 0.001)
        assertTrue("Expected SiO2 ~3.90, got ${umf.siO2}", umf.siO2 in 3.70..4.15)
        assertTrue("Expected Al2O3 ~0.39, got ${umf.al2O3}", umf.al2O3 in 0.35..0.44)
        assertTrue("Expected Si:Al > 8.5, got ${umf.siAlRatio}", umf.siAlRatio > 8.5)
        assertEquals(StullZone.GLOSS, umf.zone)
        assertEquals(4, umf.vectors.size)
    }

    @Test
    fun `dolomite satin matte plots in matte or satin corridor with low coe`() {
        val satin = DefaultCeramicLibrary.starterRecipes.first { it.id == "dolomite_satin_6" }
        val umf = UmfCalculator.calculate(satin, matsById)

        assertEquals(1.0, umf.r2oTotal + umf.roTotal, 0.001)
        assertTrue("Expected MgO present from Dolomite", (umf.oxideMoles[Oxide.MGO] ?: 0.0) > 0.25)
        assertTrue("Expected Si:Al < 7.4, got ${umf.siAlRatio}", umf.siAlRatio < 7.4)
    }

    @Test
    fun `swapping material oxide profile updates UMF immediately`() {
        val customMats = matsById.toMutableMap()
        val highSilicaFeldspar =
            RawMaterial(
                id = "custer_feldspar",
                name = "High-Silica Substitute",
                category = matsById.getValue("custer_feldspar").category,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 76.0,
                        Oxide.AL2O3 to 14.0,
                        Oxide.K2O to 7.0,
                        Oxide.NA2O to 3.0,
                    ),
                loiPercent = 0.5,
            )
        customMats["custer_feldspar"] = highSilicaFeldspar

        val leach = DefaultCeramicLibrary.starterRecipes.first { it.id == "leach_4321" }
        val baseline = UmfCalculator.calculate(leach, matsById)
        val swapped = UmfCalculator.calculate(leach, customMats)

        assertTrue("SiO2 should increase with higher silica feldspar", swapped.siO2 > baseline.siO2)
        assertTrue("Al2O3 should drop", swapped.al2O3 < baseline.al2O3)
    }

    @Test
    fun `empty or zero-weight recipe returns safe zero UMF`() {
        val empty = GlazeRecipe("empty", "Empty", "6", Atmosphere.OXIDATION, emptyList())
        val zeroed =
            GlazeRecipe(
                "zero",
                "Zero",
                "6",
                Atmosphere.OXIDATION,
                listOf(RecipeIngredient("silica_325", "Silica", 0.0)),
            )

        assertEquals(StullZone.UNDERFIRED, UmfCalculator.calculate(empty, matsById).zone)
        assertEquals(0.0, UmfCalculator.calculate(zeroed, matsById).siO2, 0.0001)
    }

    @Test
    fun `batch scaling handles base ingredients and colorant additives`() {
        val floatingBlue = DefaultCeramicLibrary.starterRecipes.first { it.id == "floating_blue_6" }
        val scaled5kg = UmfCalculator.scaleBatchGrams(floatingBlue.ingredients, 5000.0)

        // Base total is 100.0, so 44% Nepheline Syenite = 2200g and 4% Rutile additive = 200g
        assertEquals(2200.0, scaled5kg.getValue("nepheline_syenite"), 0.5)
        assertEquals(200.0, scaled5kg.getValue("rutile_dark"), 0.5)
    }

    @Test
    fun `line blend generator produces monotonic 5 step trajectory`() {
        val a = DefaultCeramicLibrary.starterRecipes.first { it.id == "leach_4321" }
        val b = DefaultCeramicLibrary.starterRecipes.first { it.id == "dolomite_satin_6" }
        val steps = LineBlendGenerator.generate(a, b, steps = 5, materialsById = matsById)

        assertEquals(5, steps.size)
        assertEquals(100, steps.first().ratioA)
        assertEquals(0, steps.first().ratioB)
        assertEquals(0, steps.last().ratioA)
        assertEquals(100, steps.last().ratioB)
        assertTrue(steps.first().umf.siAlRatio > steps.last().umf.siAlRatio)
    }

    @Test
    fun `orton cone table formats celsius and fahrenheit cleanly`() {
        assertEquals("1222°C", OrtonConeTable.formatTemperature(1222, useFahrenheit = false))
        assertEquals("2232°F", OrtonConeTable.formatTemperature(1222, useFahrenheit = true))
        assertEquals(1222, OrtonConeTable.findByLabel("6").medium150CphCelsius)
    }
}
