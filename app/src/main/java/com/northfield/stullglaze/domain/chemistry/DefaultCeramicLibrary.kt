package com.northfield.stullglaze.domain.chemistry

import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.KilnSchedule
import com.northfield.stullglaze.domain.model.KilnSegment
import com.northfield.stullglaze.domain.model.MaterialCategory
import com.northfield.stullglaze.domain.model.Oxide
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient

object DefaultCeramicLibrary {
    val materials: List<RawMaterial> =
        listOf(
            RawMaterial(
                id = "custer_feldspar",
                name = "Custer Feldspar",
                category = MaterialCategory.FELDSPAR,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 68.5,
                        Oxide.AL2O3 to 17.0,
                        Oxide.K2O to 10.0,
                        Oxide.NA2O to 3.0,
                        Oxide.CAO to 0.3,
                        Oxide.FE2O3 to 0.1,
                    ),
                loiPercent = 1.1,
                costPerKgUsd = 3.20,
                notes = "Classic high-potash feldspar. Edit oxide % if using local substitute.",
            ),
            RawMaterial(
                id = "nepheline_syenite",
                name = "Nepheline Syenite (270)",
                category = MaterialCategory.FELDSPAR,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 60.7,
                        Oxide.AL2O3 to 23.3,
                        Oxide.NA2O to 9.8,
                        Oxide.K2O to 4.6,
                        Oxide.CAO to 0.7,
                        Oxide.FE2O3 to 0.1,
                    ),
                loiPercent = 0.8,
                costPerKgUsd = 3.40,
                notes = "High-sodium feldspathoid; great for Shino & satin surfaces.",
            ),
            RawMaterial(
                id = "minspar_200",
                name = "Minspar 200 (Soda Feldspar)",
                category = MaterialCategory.FELDSPAR,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 67.8,
                        Oxide.AL2O3 to 18.8,
                        Oxide.NA2O to 6.9,
                        Oxide.K2O to 4.1,
                        Oxide.CAO to 1.6,
                        Oxide.FE2O3 to 0.1,
                    ),
                loiPercent = 0.7,
                costPerKgUsd = 3.10,
                notes = "Reliable Cone 6–10 soda feldspar.",
            ),
            RawMaterial(
                id = "spodumene",
                name = "Spodumene (Lithium Feldspar)",
                category = MaterialCategory.FELDSPAR,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 64.5,
                        Oxide.AL2O3 to 26.8,
                        Oxide.LI2O to 7.4,
                        Oxide.FE2O3 to 0.6,
                    ),
                loiPercent = 0.7,
                costPerKgUsd = 14.50,
                notes = "Low-expansion lithium source that reduces crazing.",
            ),
            RawMaterial(
                id = "ferro_frit_3124",
                name = "Ferro Frit 3124",
                category = MaterialCategory.FRIT,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 55.3,
                        Oxide.AL2O3 to 9.9,
                        Oxide.B2O3 to 13.8,
                        Oxide.CAO to 14.1,
                        Oxide.NA2O to 6.3,
                        Oxide.K2O to 0.6,
                    ),
                loiPercent = 0.0,
                costPerKgUsd = 7.90,
                notes = "Low-expansion calcium-borate frit for clear Cone 6 glazes.",
            ),
            RawMaterial(
                id = "ferro_frit_3134",
                name = "Ferro Frit 3134",
                category = MaterialCategory.FRIT,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 46.5,
                        Oxide.B2O3 to 23.1,
                        Oxide.CAO to 20.1,
                        Oxide.NA2O to 10.3,
                    ),
                loiPercent = 0.0,
                costPerKgUsd = 7.60,
                notes = "Alumina-free high-boron flux frit; replaces Gerstley Borate cleanly.",
            ),
            RawMaterial(
                id = "gerstley_borate",
                name = "Gerstley Borate / Gillespie",
                category = MaterialCategory.FRIT,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 9.4,
                        Oxide.AL2O3 to 1.0,
                        Oxide.B2O3 to 24.5,
                        Oxide.CAO to 22.7,
                        Oxide.MGO to 3.4,
                        Oxide.NA2O to 4.1,
                    ),
                loiPercent = 34.9,
                costPerKgUsd = 6.20,
                notes = "Natural calcium-borate flux encouraging floating blue phase separation.",
            ),
            RawMaterial(
                id = "silica_325",
                name = "Silica (325 Mesh Flint)",
                category = MaterialCategory.SILICA_CLAY,
                oxidePercents = mapOf(Oxide.SIO2 to 100.0),
                loiPercent = 0.0,
                costPerKgUsd = 2.10,
                notes = "Pure glass former; raises SiO₂ and lowers thermal expansion.",
            ),
            RawMaterial(
                id = "epk_kaolin",
                name = "EPK Kaolin",
                category = MaterialCategory.SILICA_CLAY,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 45.7,
                        Oxide.AL2O3 to 37.4,
                        Oxide.K2O to 0.2,
                        Oxide.NA2O to 0.1,
                        Oxide.CAO to 0.2,
                        Oxide.FE2O3 to 0.8,
                        Oxide.TIO2 to 0.3,
                    ),
                loiPercent = 14.0,
                costPerKgUsd = 2.75,
                notes = "Suspends slurry and supplies Al₂O₃ + SiO₂ stiffener.",
            ),
            RawMaterial(
                id = "ball_clay_om4",
                name = "OM4 Ball Clay",
                category = MaterialCategory.SILICA_CLAY,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 53.5,
                        Oxide.AL2O3 to 28.8,
                        Oxide.K2O to 0.9,
                        Oxide.NA2O to 0.2,
                        Oxide.CAO to 0.4,
                        Oxide.MGO to 0.4,
                        Oxide.FE2O3 to 1.0,
                        Oxide.TIO2 to 1.5,
                    ),
                loiPercent = 13.3,
                costPerKgUsd = 2.40,
                notes = "Plastic clay high in silica; warm buff tone.",
            ),
            RawMaterial(
                id = "whiting",
                name = "Whiting (Calcium Carbonate)",
                category = MaterialCategory.ALKALINE_EARTH,
                oxidePercents = mapOf(Oxide.CAO to 56.0),
                loiPercent = 44.0,
                costPerKgUsd = 1.95,
                notes = "Primary high-temperature CaO flux; builds durable gloss.",
            ),
            RawMaterial(
                id = "dolomite",
                name = "Dolomite",
                category = MaterialCategory.ALKALINE_EARTH,
                oxidePercents =
                    mapOf(
                        Oxide.CAO to 30.4,
                        Oxide.MGO to 21.9,
                    ),
                loiPercent = 47.7,
                costPerKgUsd = 2.30,
                notes = "Supplies MgO + CaO for silky satin-matte surfaces & low COE.",
            ),
            RawMaterial(
                id = "talc",
                name = "Talc (Magnesium Silicate)",
                category = MaterialCategory.ALKALINE_EARTH,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 63.4,
                        Oxide.MGO to 31.9,
                    ),
                loiPercent = 4.7,
                costPerKgUsd = 2.90,
                notes = "Clean MgO + SiO₂ source for crazing resistance.",
            ),
            RawMaterial(
                id = "wollastonite",
                name = "Wollastonite",
                category = MaterialCategory.ALKALINE_EARTH,
                oxidePercents =
                    mapOf(
                        Oxide.SIO2 to 51.7,
                        Oxide.CAO to 48.3,
                    ),
                loiPercent = 0.0,
                costPerKgUsd = 3.00,
                notes = "Zero-LOI calcium silicate; reduces pinholing vs whiting.",
            ),
            RawMaterial(
                id = "zinc_oxide",
                name = "Zinc Oxide",
                category = MaterialCategory.ALKALINE_EARTH,
                oxidePercents = mapOf(Oxide.ZNO to 100.0),
                loiPercent = 0.0,
                costPerKgUsd = 9.50,
                notes = "Active mid-fire flux; promotes macro-crystalline & satin glazes.",
            ),
            RawMaterial(
                id = "strontium_carb",
                name = "Strontium Carbonate",
                category = MaterialCategory.ALKALINE_EARTH,
                oxidePercents = mapOf(Oxide.SRO to 70.2),
                loiPercent = 29.8,
                costPerKgUsd = 11.20,
                notes = "Non-toxic barium substitute for soft dry mattes.",
            ),
            RawMaterial(
                id = "red_iron_oxide",
                name = "Red Iron Oxide (Fe₂O₃)",
                category = MaterialCategory.COLORANT_OPACIFIER,
                oxidePercents = mapOf(Oxide.FE2O3 to 96.0),
                loiPercent = 4.0,
                costPerKgUsd = 8.40,
                notes = "Celadon at 1–2%, amber at 4%, tenmoku/oilspot at 8–10%.",
            ),
            RawMaterial(
                id = "cobalt_carb",
                name = "Cobalt Carbonate",
                category = MaterialCategory.COLORANT_OPACIFIER,
                oxidePercents = mapOf(Oxide.COO to 63.0),
                loiPercent = 37.0,
                costPerKgUsd = 85.00,
                notes = "Intense blue; 0.25% soft sky blue, 1.0% deep cobalt.",
            ),
            RawMaterial(
                id = "copper_carb",
                name = "Copper Carbonate",
                category = MaterialCategory.COLORANT_OPACIFIER,
                oxidePercents = mapOf(Oxide.CUO to 72.0),
                loiPercent = 28.0,
                costPerKgUsd = 24.00,
                notes = "Turquoise/green in oxidation; copper red in reduction.",
            ),
            RawMaterial(
                id = "rutile_dark",
                name = "Dark Rutile",
                category = MaterialCategory.COLORANT_OPACIFIER,
                oxidePercents =
                    mapOf(
                        Oxide.TIO2 to 89.0,
                        Oxide.FE2O3 to 9.0,
                        Oxide.SIO2 to 2.0,
                    ),
                loiPercent = 0.0,
                costPerKgUsd = 12.80,
                notes = "Variegates phase-separated blues & toasted amber breaks.",
            ),
            RawMaterial(
                id = "zircopax",
                name = "Zircopax (Zirconium Silicate)",
                category = MaterialCategory.COLORANT_OPACIFIER,
                oxidePercents =
                    mapOf(
                        Oxide.ZRO2 to 65.5,
                        Oxide.SIO2 to 34.5,
                    ),
                loiPercent = 0.0,
                costPerKgUsd = 11.50,
                notes = "Refractory white opacifier (6–10% addition).",
            ),
        )

    val starterRecipes: List<GlazeRecipe> =
        listOf(
            GlazeRecipe(
                id = "leach_4321",
                name = "Leach 4321 Stoneware",
                targetCone = "10",
                atmosphere = Atmosphere.REDUCTION,
                ingredients =
                    listOf(
                        RecipeIngredient("custer_feldspar", "Custer Feldspar", 40.0),
                        RecipeIngredient("silica_325", "Silica (325 Mesh Flint)", 30.0),
                        RecipeIngredient("whiting", "Whiting (Calcium Carbonate)", 20.0),
                        RecipeIngredient("epk_kaolin", "EPK Kaolin", 10.0),
                    ),
                notes = "Foundational 4-3-2-1 glossy stoneware clear. Add 1.5% Red Iron Oxide for celadon.",
                updatedAtEpochMs = 1735344000000L,
                isPinned = true,
            ),
            GlazeRecipe(
                id = "pinnell_clear_6",
                name = "Studio Clear Cone 6",
                targetCone = "6",
                atmosphere = Atmosphere.OXIDATION,
                ingredients =
                    listOf(
                        RecipeIngredient("ferro_frit_3124", "Ferro Frit 3124", 26.0),
                        RecipeIngredient("minspar_200", "Minspar 200 (Soda Feldspar)", 24.0),
                        RecipeIngredient("silica_325", "Silica (325 Mesh Flint)", 24.0),
                        RecipeIngredient("epk_kaolin", "EPK Kaolin", 14.0),
                        RecipeIngredient("wollastonite", "Wollastonite", 12.0),
                    ),
                notes = "Low-expansion, bubble-free liner clear formulated with Wollastonite to minimize pinholes.",
                updatedAtEpochMs = 1735344001000L,
            ),
            GlazeRecipe(
                id = "dolomite_satin_6",
                name = "Magnesia Satin Matte",
                targetCone = "6",
                atmosphere = Atmosphere.OXIDATION,
                ingredients =
                    listOf(
                        RecipeIngredient("nepheline_syenite", "Nepheline Syenite (270)", 38.0),
                        RecipeIngredient("dolomite", "Dolomite", 22.0),
                        RecipeIngredient("ferro_frit_3134", "Ferro Frit 3134", 12.0),
                        RecipeIngredient("epk_kaolin", "EPK Kaolin", 16.0),
                        RecipeIngredient("silica_325", "Silica (325 Mesh Flint)", 12.0),
                    ),
                notes = "Cutlery-resistant silky MgO satin matte right in the middle of the Stull satin corridor.",
                updatedAtEpochMs = 1735344002000L,
            ),
            GlazeRecipe(
                id = "floating_blue_6",
                name = "Rutile Floating Blue",
                targetCone = "6",
                atmosphere = Atmosphere.OXIDATION,
                ingredients =
                    listOf(
                        RecipeIngredient("nepheline_syenite", "Nepheline Syenite (270)", 44.0),
                        RecipeIngredient("gerstley_borate", "Gerstley Borate / Gillespie", 22.0),
                        RecipeIngredient("silica_325", "Silica (325 Mesh Flint)", 20.0),
                        RecipeIngredient("epk_kaolin", "EPK Kaolin", 14.0),
                        RecipeIngredient("rutile_dark", "Dark Rutile", 4.0, isColorantAdditive = true),
                        RecipeIngredient("cobalt_carb", "Cobalt Carbonate", 0.8, isColorantAdditive = true),
                        RecipeIngredient("red_iron_oxide", "Red Iron Oxide (Fe₂O₃)", 1.5, isColorantAdditive = true),
                    ),
                notes = "Phase-separated boron-rutile blue; slow cool from 1090°C to 815°C enhances crystal halo.",
                updatedAtEpochMs = 1735344003000L,
            ),
            GlazeRecipe(
                id = "carbon_shino_10",
                name = "Warm Iron Shino",
                targetCone = "10",
                atmosphere = Atmosphere.REDUCTION,
                ingredients =
                    listOf(
                        RecipeIngredient("nepheline_syenite", "Nepheline Syenite (270)", 72.0),
                        RecipeIngredient("epk_kaolin", "EPK Kaolin", 18.0),
                        RecipeIngredient("ball_clay_om4", "OM4 Ball Clay", 10.0),
                        RecipeIngredient("red_iron_oxide", "Red Iron Oxide (Fe₂O₃)", 2.0, isColorantAdditive = true),
                    ),
                notes = "High-alumina, high-sodium Shino; expect crawling texture on thick application & warm orange flashing.",
                updatedAtEpochMs = 1735344004000L,
            ),
        )

    val starterKilnSchedules: List<KilnSchedule> =
        listOf(
            KilnSchedule(
                id = "cone6_slow_cool",
                name = "Cone 6 Studio Slow-Cool",
                coneLabel = "6",
                atmosphere = Atmosphere.OXIDATION,
                segments =
                    listOf(
                        KilnSegment(1, 100, 120, 15),
                        KilnSegment(2, 150, 1080, 0),
                        KilnSegment(3, 60, 1222, 15),
                        KilnSegment(4, 80, 1040, 20),
                    ),
                notes = "Controlled 80°C/hr drop past 1040°C develops rich satin & floating crystals without pinholing.",
                firedAtEpochMs = 1735344005000L,
            ),
            KilnSchedule(
                id = "cone06_bisque",
                name = "Cone 06 Clean Bisque",
                coneLabel = "06",
                atmosphere = Atmosphere.OXIDATION,
                segments =
                    listOf(
                        KilnSegment(1, 80, 95, 30),
                        KilnSegment(2, 110, 600, 10),
                        KilnSegment(3, 150, 900, 15),
                        KilnSegment(4, 60, 1000, 10),
                    ),
                notes = "Slow quartz inversion & burnout hold at 900°C clears organics before glazing.",
                firedAtEpochMs = 1735344006000L,
            ),
            KilnSchedule(
                id = "cone10_reduction",
                name = "Cone 10 Gas Reduction",
                coneLabel = "10",
                atmosphere = Atmosphere.REDUCTION,
                segments =
                    listOf(
                        KilnSegment(1, 120, 960, 0),
                        KilnSegment(2, 75, 1150, 0),
                        KilnSegment(3, 55, 1295, 20),
                    ),
                notes = "Body reduction begins at Cone 010 (900°C); clean oxidation soak at peak to heal pinholes.",
                firedAtEpochMs = 1735344007000L,
            ),
        )
}
