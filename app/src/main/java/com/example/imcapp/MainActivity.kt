package com.example.imcapp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ImcNavigation()
                }
            }
        }
    }
}

@Composable
fun ImcNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "ingreso_datos") {

        // --- PANTALLA 1 ---
        composable("ingreso_datos") {
            PantallaIngreso(navController = navController)
        }

        // --- PANTALLA 2 (Recibiendo parámetros) ---
        composable(
            route = "resultado/{nombre}/{imc}",
            arguments = listOf(
                navArgument("nombre") { type = NavType.StringType },
                navArgument("imc") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            val nombre = backStackEntry.arguments?.getString("nombre") ?: "Usuario"
            val imc = backStackEntry.arguments?.getFloat("imc") ?: 0f

            PantallaResultado(navController = navController, nombre = nombre, imc = imc)
        }
    }
}

@Composable
fun PantallaIngreso(navController: NavController) {
    var nombre by remember { mutableStateOf("") }
    var pesoStr by remember { mutableStateOf("") }
    var alturaStr by remember { mutableStateOf("") }
    var mostrarError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Calculadora de IMC", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = pesoStr,
            onValueChange = { pesoStr = it },
            label = { Text("Peso (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = alturaStr,
            onValueChange = { alturaStr = it },
            label = { Text("Altura (metros, ej: 1.75)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (mostrarError) {
            Text(
                text = "Por favor, ingresa valores válidos (mayores a cero).",
                color = Color.Red
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                // Validación estricta para evitar crasheos (RETO 1)
                val peso = pesoStr.toFloatOrNull()
                val altura = alturaStr.toFloatOrNull()

                if (peso != null && altura != null && peso > 0f && altura > 0f && nombre.isNotBlank()) {
                    mostrarError = false
                    val imc = peso / (altura * altura)
                    navController.navigate("resultado/$nombre/$imc")

                    // Limpiar campos al avanzar
                    nombre = ""
                    pesoStr = ""
                    alturaStr = ""
                } else {
                    mostrarError = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular")
        }
    }
}

@Composable
fun PantallaResultado(navController: NavController, nombre: String, imc: Float) {

    // Clasificación y colores (RETO 3)
    val (categoria, colorCategoria) = when {
        imc < 18.5f -> Pair("Bajo peso", Color.Red)
        imc in 18.5f..24.9f -> Pair("Peso normal", Color(0xFF4CAF50)) // Verde
        imc in 25.0f..29.9f -> Pair("Sobrepeso", Color(0xFFFF9800))   // Naranja
        else -> Pair("Obesidad", Color.Red)
    }

    val imcFormateado = String.format("%.1f", imc)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Hola $nombre, tu resultado es:",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = imcFormateado,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = categoria,
            style = MaterialTheme.typography.headlineMedium,
            color = colorCategoria,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}