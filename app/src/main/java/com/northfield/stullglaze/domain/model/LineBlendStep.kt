package com.northfield.stullglaze.domain.model

data class LineBlendStep(
    val stepIndex: Int,
    val ratioA: Int,
    val ratioB: Int,
    val recipeName: String,
    val umf: UmfResult,
)
