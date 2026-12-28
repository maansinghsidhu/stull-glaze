package com.northfield.stullglaze.domain.model

import kotlinx.serialization.Serializable

enum class OxideGroup {
    FLUX_R2O,
    FLUX_RO,
    GLASS_FORMER,
    INTERMEDIATE,
    COLORANT,
}

@Serializable
enum class Oxide(
    val displayFormula: String,
    val asciiSymbol: String,
    val molecularWeight: Double,
    val appenCoeFactor: Double,
    val group: OxideGroup,
) {
    SIO2("SiO₂", "SiO2", 60.084, 38.0, OxideGroup.GLASS_FORMER),
    B2O3("B₂O₃", "B2O3", 69.620, -50.0, OxideGroup.GLASS_FORMER),
    AL2O3("Al₂O₃", "Al2O3", 101.961, -30.0, OxideGroup.INTERMEDIATE),
    LI2O("Li₂O", "Li2O", 29.881, 270.0, OxideGroup.FLUX_R2O),
    NA2O("Na₂O", "Na2O", 61.979, 395.0, OxideGroup.FLUX_R2O),
    K2O("K₂O", "K2O", 94.196, 465.0, OxideGroup.FLUX_R2O),
    MGO("MgO", "MgO", 40.304, 60.0, OxideGroup.FLUX_RO),
    CAO("CaO", "CaO", 56.077, 130.0, OxideGroup.FLUX_RO),
    SRO("SrO", "SrO", 103.619, 160.0, OxideGroup.FLUX_RO),
    BAO("BaO", "BaO", 153.326, 200.0, OxideGroup.FLUX_RO),
    ZNO("ZnO", "ZnO", 81.380, 50.0, OxideGroup.FLUX_RO),
    FE2O3("Fe₂O₃", "Fe2O3", 159.688, 55.0, OxideGroup.COLORANT),
    TIO2("TiO₂", "TiO2", 79.866, 41.0, OxideGroup.COLORANT),
    P2O5("P₂O₅", "P2O5", 141.945, 70.0, OxideGroup.COLORANT),
    ZRO2("ZrO₂", "ZrO2", 123.222, 21.0, OxideGroup.COLORANT),
    COO("CoO", "CoO", 74.933, 50.0, OxideGroup.COLORANT),
    CUO("CuO", "CuO", 79.545, 50.0, OxideGroup.COLORANT),
}
