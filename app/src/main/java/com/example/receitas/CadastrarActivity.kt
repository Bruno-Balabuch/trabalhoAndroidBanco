package com.example.receitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CadastrarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            CadastroScreen(navController)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CadastroScreen(navController: NavController) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val receitaDao = db.receitaDAO()

    var selectedItem by remember { mutableStateOf(2) }

    // Campos do formulário
    var titulo by remember { mutableStateOf("") }
    var tempo by remember { mutableStateOf("") }
    var dificuldade by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var ingredientes by remember { mutableStateOf("") }
    var preparo by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                val items = listOf("Início", "Favoritos", "Cadastrar")
                val icons = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Add)

                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            when (index) {
                                0 -> navController.navigate("main_screen")
                                1 -> navController.navigate("favoritos")
                                2 -> navController.navigate("cadastrar")
                            }
                        },
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE0F7FA))
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Foto de perfil
            Image(
                painter = painterResource(id = R.drawable.perfil),
                contentDescription = "Foto de Perfil",
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(Color.Gray),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "João Silva",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Cadastrar Receita",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF00796B)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Campos do formulário
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título da Receita") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = tempo,
                onValueChange = { tempo = it },
                label = { Text("Tempo de preparo") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dificuldade,
                onValueChange = { dificuldade = it },
                label = { Text("Dificuldade") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = categoria,
                onValueChange = { categoria = it },
                label = { Text("Categoria") },
                placeholder = { Text("Ex.: Do Dia, Recomendado") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ingredientes,
                onValueChange = { ingredientes = it },
                label = { Text("Ingredientes (separados por vírgula)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = preparo,
                onValueChange = { preparo = it },
                label = { Text("Preparo (separados por vírgula)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (titulo.isNotBlank() && tempo.isNotBlank()) {
                        // Garantir listas válidas
                        val listaIngredientes = if (ingredientes.isNotBlank())
                            ingredientes.split(",").map { it.trim() }
                        else listOf("Ingrediente não informado")

                        val listaPreparo = if (preparo.isNotBlank())
                            preparo.split(",").map { it.trim() }
                        else listOf("Preparo não informado")

                        val novaReceita = Receita(
                            title = titulo,
                            time = tempo,
                            difficulty = dificuldade.ifBlank { "Fácil" },
                            rating = "0.0",
                            imageRes = R.drawable.frango_desfiado, // imagem padrão
                            category = categoria.ifBlank { "Do Dia" },
                            ingredientes = listaIngredientes,
                            preparo = listaPreparo
                        )

                        CoroutineScope(Dispatchers.IO).launch {
                            receitaDao.inserir(novaReceita)
                        }

                        // Limpar campos
                        titulo = ""
                        tempo = ""
                        dificuldade = ""
                        categoria = ""
                        ingredientes = ""
                        preparo = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Salvar Receita")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salvar Receita")
            }
        }
    }
}
