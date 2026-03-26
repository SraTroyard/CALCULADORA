package edu.itsco.calculadora.uii

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import edu.itsco.calculadora.model.CalculatorState

data class ParenLevel(
    val firstValue: Double?,
    val operador: String?
)

class CalculadoraViewModel : ViewModel() {
    var estado by mutableStateOf(CalculatorState())
        private set

    private val parentesis = ArrayDeque<ParenLevel>()
    val pAbierto: Boolean get() = parentesis.isNotEmpty()
    private var EcuCompleta = ""

    fun onAction(simbolos: String) {
        when
        {
            simbolos.all { it.isDigit() } ->
            {
                if (estado.nuevoC)
                {
                    EcuCompleta += simbolos
                    estado = estado.copy(inicio = simbolos, nuevoC = false, ecuacion = EcuCompleta, presionar = 0)
                }
                else
                {
                    EcuCompleta += simbolos
                    estado = estado.copy(inicio = estado.inicio + simbolos, ecuacion = EcuCompleta, presionar = 0)
                }
            }

            simbolos == "." -> {
                if (!estado.inicio.contains(".")) {
                    EcuCompleta += "."
                    estado = estado.copy(
                        inicio = estado.inicio + ".",
                        ecuacion = EcuCompleta,
                        nuevoC = false,
                        presionar = 0
                    )
                }
            }

            simbolos == "C" -> {
                val nuevo = estado.presionar + 1
                if (nuevo >= 2) {
                    parentesis.clear()
                    EcuCompleta = ""
                    estado = CalculatorState()
                } else {
                    estado = estado.copy(inicio = "0", nuevoC = true, presionar = nuevo)
                }
            }

            simbolos == "+/-" ->
            {
                val actual = estado.inicio.toDoubleOrNull() ?: return
                if (actual == 0.0) return
                val meno = if (estado.inicio.startsWith("-"))
                    estado.inicio.removePrefix("-")
                else "-${estado.inicio}"
                EcuCompleta = if (EcuCompleta.endsWith(estado.inicio))
                    EcuCompleta.dropLast(estado.inicio.length) + meno
                else EcuCompleta
                estado = estado.copy(inicio = meno, ecuacion = EcuCompleta, nuevoC = false, presionar = 0)
            }

            simbolos == "%" ->
            {
                val actual = estado.inicio.toDoubleOrNull() ?: return
                val result = numeros(actual / 100.0)
                EcuCompleta = if (EcuCompleta.endsWith(estado.inicio))
                    EcuCompleta.dropLast(estado.inicio.length) + result
                else EcuCompleta
                estado = estado.copy(inicio = result, ecuacion = EcuCompleta, nuevoC = false, presionar = 0)
            }

            simbolos == "()" -> {
                if (parentesis.isEmpty())
                {
                    parentesis.addLast(ParenLevel(estado.firstValue, estado.operador))
                    EcuCompleta += "("
                    estado = estado.copy(inicio = "0", firstValue = null, operador = null, ecuacion = EcuCompleta, nuevoC = true, presionar = 0)
                }
                else
                {
                    val intResultado = interno()
                    val externo = parentesis.removeLast()
                    val fExterno = externo.firstValue
                    val oExterno = externo.operador

                    val finalResult = if (fExterno != null && oExterno != null)
                    {
                        aplicar(fExterno, intResultado, oExterno)
                    }
                    else
                    {
                        intResultado
                    }
                    EcuCompleta += ")"
                    estado = estado.copy(inicio = numeros(finalResult), firstValue = null, operador = null, ecuacion = EcuCompleta, nuevoC = true, presionar = 0)
                }
            }

            simbolos == "=" -> calcula()

            else ->
            {
                val acVal = estado.inicio.toDoubleOrNull() ?: 0.0
                val f= estado.firstValue
                val o = estado.operador

                val result = if (f != null && o != null && !estado.nuevoC)
                {
                    aplicar(f, acVal, o)
                }
                else
                {
                    acVal
                }

                EcuCompleta += " $simbolos "
                estado = estado.copy(inicio = numeros(result), firstValue = result, operador = simbolos, ecuacion = EcuCompleta, nuevoC = true, presionar = 0)
            }
        }
    }

    private fun interno(): Double
    {
        val segundo = estado.inicio.toDoubleOrNull() ?: 0.0
        val f = estado.firstValue
        val o = estado.operador
        return if (f != null && o != null) aplicar(f, segundo, o) else segundo
    }

    private fun calcula()
    {
        val f = estado.firstValue
        val segundo = estado.inicio.toDoubleOrNull()
        val o = estado.operador
        if (f != null && segundo != null && o != null) {
            val result = aplicar(f, segundo, o)
            EcuCompleta = "${numeros(f)} $o ${numeros(segundo)} ="
            parentesis.clear()
            estado = estado.copy(inicio = numeros(result), ecuacion = EcuCompleta, firstValue = null, operador = null, nuevoC = true, presionar = 0)
        }
    }

    private fun aplicar(a: Double, b: Double, op: String): Double = when (op)
    {
        "+" -> a + b
        "-" -> a - b
        "*" -> a * b
        "/" -> if (b != 0.0) a / b else 0.0
        else -> b
    }

    private fun numeros(value: Double): String
    {
        return if (value == Math.floor(value) && !value.isInfinite())
        {
            value.toLong().toString()
        }
        else
        {
            value.toBigDecimal().stripTrailingZeros().toPlainString()
        }
    }
}