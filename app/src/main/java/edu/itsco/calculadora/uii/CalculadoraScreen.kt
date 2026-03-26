package edu.itsco.calculadora.uii

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign

@Composable
fun CalculadoraScreen(viewModel: CalculadoraViewModel) {
    val estado = viewModel.estado
    val parAbierto = viewModel.pAbierto
    val botones = listOf(
        listOf("C",   "()", "%",  "/"),
        listOf("7",   "8",  "9",  "*"),
        listOf("4",   "5",  "6",  "-"),
        listOf("1",   "2",  "3",  "+"),
        listOf("+/-", "0",  ".",  "=")
    )

    Column(modifier = Modifier.fillMaxSize().background(Color.Black).padding(20.dp), verticalArrangement = Arrangement.Bottom) {
        Text(text = estado.ecuacion, fontSize = 24.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, maxLines = 2)

        Text(text = estado.inicio, fontSize = 80.sp, color = Color.White, modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), textAlign = TextAlign.End, maxLines = 1)

        botones.forEach {
                row -> Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { simbolo ->
                Button(onClick = { viewModel.onAction(simbolo) }, modifier = Modifier.weight(1f).padding(vertical = 6.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = when
                {
                    simbolo in listOf("/", "*", "-", "+") -> Color.Red
                    simbolo == "="                        -> Color.Red
                    simbolo == "C"                        -> Color.LightGray
                    simbolo in listOf("()", "%")          -> Color(0xFF555555)
                    simbolo == "+/-"                      -> Color.LightGray
                    else                                 -> Color(0xFF333333)
                }))
                {
                    Text(text = if (simbolo == "()") (if (parAbierto) ")" else "(") else simbolo, fontSize = if (simbolo == "+/-") 22.sp else 32.sp, fontWeight = FontWeight.Medium, color = if (simbolo in listOf("C", "+/-")) Color.Black else Color.White, maxLines = 1, softWrap = false)
                }
            }
        }
        }
    }
}