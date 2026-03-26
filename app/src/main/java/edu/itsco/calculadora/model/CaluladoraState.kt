package edu.itsco.calculadora.model

data class CalculatorState(
    val inicio: String = "0",
    val ecuacion: String = "",
    val firstValue: Double? = null,
    val operador: String? = null,
    val nuevoC: Boolean = true,
    val presionar: Int = 0
)