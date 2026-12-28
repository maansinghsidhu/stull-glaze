package com.northfield.stullglaze

import com.northfield.stullglaze.data.export.CsvSanitizer
import com.northfield.stullglaze.data.export.RecipeExchangeSerializer
import com.northfield.stullglaze.domain.chemistry.DefaultCeramicLibrary
import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.RecipeIngredient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvAndExchangeTest {
    private val mats = DefaultCeramicLibrary.materials
    private val matsById = mats.associateBy { it.id }

    @Test
    fun `csv sanitizer escapes formula injection triggers`() {
        assertEquals("'=CMD()", CsvSanitizer.escapeCell("=CMD()"))
        assertEquals("' =CMD()", CsvSanitizer.escapeCell(" =CMD()"))
        assertEquals("'+SUM(A1)", CsvSanitizer.escapeCell("+SUM(A1)"))
        assertEquals("'-1+1", CsvSanitizer.escapeCell("-1+1"))
        assertEquals("'@evil", CsvSanitizer.escapeCell("@evil"))
        assertEquals("\"'=1,2\"", CsvSanitizer.escapeCell("=1,2"))
        assertEquals("\"'\t=1\"", CsvSanitizer.escapeCell("\t=1"))
    }

    @Test
    fun `json export and import roundtrips cleanly`() {
        val leach = DefaultCeramicLibrary.starterRecipes.first { it.id == "leach_4321" }
        val json = RecipeExchangeSerializer.exportJson(leach)
        val imported = RecipeExchangeSerializer.importFromText(json, mats).getOrThrow()

        assertEquals(leach.name, imported.name)
        assertEquals(leach.ingredients.size, imported.ingredients.size)
        assertEquals(leach.targetCone, imported.targetCone)
    }

    @Test
    fun `csv export escapes malicious recipe names and roundtrips`() {
        val malicious =
            GlazeRecipe(
                id = "mal",
                name = "=HYPERLINK(\"http://bad\")",
                targetCone = "6",
                atmosphere = Atmosphere.OXIDATION,
                ingredients = listOf(RecipeIngredient("silica_325", "Silica (325 Mesh Flint)", 50.0)),
            )
        val umf = UmfCalculator.calculate(malicious, matsById)
        val csv = RecipeExchangeSerializer.exportCsv(malicious, umf, 100.0)

        assertTrue(csv.contains("'=HYPERLINK"))
        val imported = RecipeExchangeSerializer.importFromText(csv, mats).getOrThrow()
        assertEquals(1, imported.ingredients.size)
        assertEquals("silica_325", imported.ingredients.first().materialId)
    }

    @Test
    fun `oversized import is rejected safely`() {
        val huge = "x".repeat(RecipeExchangeSerializer.MAX_IMPORT_BYTES + 100)
        val result = RecipeExchangeSerializer.importFromText(huge, mats)
        assertTrue(result.isFailure)
    }
}
