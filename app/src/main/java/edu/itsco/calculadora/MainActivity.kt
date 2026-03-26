package edu.itsco.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import edu.itsco.calculadora.uii.CalculadoraScreen
import edu.itsco.calculadora.uii.CalculadoraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewModel: CalculadoraViewModel by viewModels()

        setContent {
            CalculadoraScreen(viewModel)
        }
    }
}