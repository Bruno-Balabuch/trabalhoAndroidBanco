package com.example.receitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

class FavoritosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            FavoritosScreen(navController)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosScreen(navController: NavController? = null) {
    var selectedItem by remember { mutableStateOf(1) }

    Scaffold(
        bottomBar = {
            navController?.let {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                    val items = listOf("Início", "Favoritos", "Cadastrar")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Add)

                    items.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = selectedItem == index,
                            onClick = {
                                selectedItem = index
                                when (index) {
                                    0 -> it.navigate("main_screen")
                                    1 -> it.navigate("favoritos")
                                    2 -> it.navigate("cadastrar")
                                }
                            },
                            icon = { Icon(icons[index], contentDescription = item) },
                            label = { Text(item) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Meus Favoritos",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(favoritosMock) { receita ->
                    ReceitaCardFavorito(receita) {
                    }
                }
            }
        }
    }
}

@Composable
fun ReceitaCardFavorito(receita: ReceitaFavorita, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = receita.imageRes),
                contentDescription = receita.title,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(text = receita.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "${receita.time} • ${receita.difficulty}", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "⭐ ${receita.rating}", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

data class ReceitaFavorita(
    val title: String,
    val time: String,
    val difficulty: String,
    val rating: String,
    val imageRes: Int,
    val ingredientes: List<String>,
    val preparo: List<String>
)

val favoritosMock = listOf(
    ReceitaFavorita(
        "Camarão cremoso",
        "20 MIN",
        "FÁCIL",
        "5.0",
        R.drawable.camarao,
        listOf("Camarão", "Creme de leite", "Temperos"),
        listOf("Refogar camarão", "Adicionar creme de leite", "Temperar a gosto")
    ),
    ReceitaFavorita(
        "Carne desfiada",
        "50 MIN",
        "MÉDIO",
        "4.7",
        R.drawable.carne_desfiada,
        listOf("Carne", "Cebola", "Alho"),
        listOf("Cozinhar carne", "Desfiar", "Refogar com temperos")
    )
)