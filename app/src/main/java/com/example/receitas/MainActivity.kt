package com.example.receitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.receitas.ui.theme.ReceitasTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)

        // Popular banco se estiver vazio
        lifecycleScope.launch(Dispatchers.IO) {
            inicializarReceitas(db)
        }

        setContent {
            ReceitasTheme {
                MainNavHost(db = db)
            }
        }
    }
}

@Composable
fun MainNavHost(db: AppDatabase) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main_screen") {
        composable("main_screen") {
            MainScreen(navController, db)
        }
        composable(
            "receita_detalhes/{title}/{time}/{difficulty}/{rating}/{imageRes}/{ingredientes}/{preparo}",
            arguments = listOf(
                navArgument("title") { type = NavType.StringType },
                navArgument("time") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType },
                navArgument("rating") { type = NavType.StringType },
                navArgument("imageRes") { type = NavType.IntType },
                navArgument("ingredientes") { type = NavType.StringType },
                navArgument("preparo") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title") ?: ""
            val time = backStackEntry.arguments?.getString("time") ?: ""
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: ""
            val rating = backStackEntry.arguments?.getString("rating") ?: ""
            val imageRes = backStackEntry.arguments?.getInt("imageRes") ?: R.drawable.frango_desfiado
            val ingredientes = backStackEntry.arguments?.getString("ingredientes")?.split(",") ?: listOf()
            val preparo = backStackEntry.arguments?.getString("preparo")?.split(",") ?: listOf()

            TelaReceitaDetalhes(
                title = title,
                time = time,
                difficulty = difficulty,
                rating = rating,
                imageRes = imageRes,
                ingredientes = ingredientes,
                preparo = preparo
            )
        }

        composable("cadastrar") {
            CadastroScreen(navController)
        }

        composable("favoritos") {
            FavoritosScreen(navController)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavController, db: AppDatabase) {
    var selectedItem by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val items = listOf("Início", "Favoritos", "Cadastrar")
                val icons = listOf(Icons.Default.Home, Icons.Default.Favorite, Icons.Default.Add)

                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = { selectedItem = index
                            when (index) {
                                0 -> navController.navigate("main_screen")
                                1 -> navController.navigate("favoritos")
                                2 -> navController.navigate("cadastrar")
                            }
                                  },
                        icon = {
                            Icon(
                                icons[index],
                                contentDescription = item
                            )
                        },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { innerPadding ->
        RecipeScreen(Modifier.padding(innerPadding), navController, db)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeScreen(modifier: Modifier = Modifier, navController: NavController, db: AppDatabase) {
    var pesquisa by remember { mutableStateOf("") }
    var receitas by remember { mutableStateOf(listOf<Receita>()) }

    // Buscar receitas do banco
    LaunchedEffect(Unit) {
        receitas = db.receitaDAO().buscarTodos()
    }

    //val receitasFiltradas = receitas.filter { it.title.contains(pesquisa, ignoreCase = true) }
    val receitasDoDia = receitas.filter { it.category == "Do Dia" }
    val receitasRecomendadas = receitas.filter { it.category == "Recomendado" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "O que você gostaria de cozinhar??",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = pesquisa,
            onValueChange = {novoTexto -> pesquisa = novoTexto},
            placeholder = { Text("Digite sua pesquisa") },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Receitas do dia",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(receitasDoDia) { receita ->
                CardReceita(
                    title = receita.title,
                    time = receita.time,
                    difficulty = receita.difficulty,
                    rating = receita.rating,
                    imageRes = receita.imageRes,
                    navController = navController,
                    receita = receita
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Recomendado",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Ver todos",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(receitasRecomendadas) { receita ->
                CardRecomendado(
                    title = receita.title,
                    time = receita.time,
                    difficulty = receita.difficulty,
                    rating = receita.rating,
                    imageRes = receita.imageRes,
                    navController = navController,
                    receita = receita
                )
            }
        }

    }
}

@Composable
fun CardReceita(title: String, time: String, difficulty: String, rating: String, imageRes: Int, navController: NavController, receita: Receita) {

    Card(
        modifier = Modifier
            .width(170.dp)
            .height(220.dp)
            .clickable {
                navController.navigate(
                    "receita_detalhes/${receita.title}/${receita.time}/${receita.difficulty}/${receita.rating}/${receita.imageRes}/" +
                            "${receita.ingredientes.joinToString(",")}/" +
                            "${receita.preparo.joinToString(",")}"
                )
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp),

        ) {
        Box {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(140.dp)
                    .fillMaxWidth()
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                        )
                    )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Avaliação",
                    tint = Color.Yellow,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(rating, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(time, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(difficulty, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun CardRecomendado(title: String, time: String, difficulty: String, rating: String, imageRes: Int, navController: NavController, receita: Receita) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable {
                navController.navigate("receita_detalhes/${receita.title}/${receita.time}/${receita.difficulty}/${receita.rating}/${receita.imageRes}/${receita.ingredientes.joinToString(",")}/${receita.preparo.joinToString(",")}")
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
            )
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .weight(1f)
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(time, fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(difficulty, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Avaliação",
                        tint = Color.Yellow,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(rating, fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}

fun getReceitas(): List<Receita> {
    return listOf(
        Receita(
            title = "Penne ao tomate",
            time = "30 MIN.",
            difficulty = "FÁCIL",
            rating = "4.8",
            imageRes = R.drawable.penne_tomate,
            category = "Do Dia",
            ingredientes = listOf(
                "• 500g de Penne",
                "• 3 tomates picados",
                "• 1 dente de alho picado",
                "• Azeite a gosto",
                "• Sal e pimenta a gosto",
                "• Queijo parmesão ralado a gosto"
            ),
            preparo = listOf(
                "1. Cozinhe o Penne conforme as instruções da embalagem.",
                "2. Em uma panela, aqueça o azeite e refogue o alho até dourar.",
                "3. Adicione os tomates picados e cozinhe até formarem um molho.",
                "4. Misture o Penne cozido no molho, ajuste o sal e a pimenta.",
                "5. Sirva com queijo parmesão ralado por cima."
            )
        ),
        Receita(
            title = "Frango desfiado",
            time = "40 MIN.",
            difficulty = "MÉDIO",
            rating = "5.0",
            imageRes = R.drawable.frango_desfiado,
            category = "Do Dia",
            ingredientes = listOf(
                "• 4 peitos de frango",
                "• 1 cebola picada",
                "• 2 dentes de alho picados",
                "• 1 xícara de molho de tomate",
                "• Sal e pimenta a gosto",
                "• Salsinha a gosto"
            ),
            preparo = listOf(
                "1. Cozinhe os peitos de frango até ficarem macios.",
                "2. Desfie o frango e reserve.",
                "3. Em uma panela, refogue a cebola e o alho.",
                "4. Adicione o frango desfiado e o molho de tomate.",
                "5. Tempere com sal e pimenta, e deixe cozinhar por mais 10 minutos.",
                "6. Finalize com salsinha e sirva."
            )
        ),
        Receita(
            title = "Rocambole doce",
            time = "20 MIN.",
            difficulty = "DIFICIL",
            rating = "5.0",
            imageRes = R.drawable.rocambole,
            category = "Do Dia",
            ingredientes = listOf(
                "• 4 ovos",
                "• 1 xícara de açúcar",
                "• 1 xícara de farinha de trigo",
                "• 1 colher de chá de fermento em pó",
                "• 1 colher de sopa de manteiga",
                "• Geleia ou doce de leite para recheio"
            ),
            preparo = listOf(
                "1. Bata os ovos e o açúcar até formar um creme claro.",
                "2. Adicione a farinha de trigo e o fermento peneirados.",
                "3. Despeje a massa em uma assadeira untada e asse por 10 minutos a 180°C.",
                "4. Retire o bolo da assadeira ainda quente e espalhe o recheio.",
                "5. Enrole o rocambole com cuidado e sirva."
            )
        ),
        Receita(
            title = "Camarão cremoso",
            time = "20 MIN",
            difficulty = "FÁCIL",
            rating = "5.0",
            imageRes = R.drawable.camarao,
            category = "Recomendado",
            ingredientes = listOf(
                "• 500g de camarões limpos",
                "• 1 colher de sopa de manteiga",
                "• 2 dentes de alho picados",
                "• 1 xícara de creme de leite",
                "• 1 colher de sopa de mostarda",
                "• Sal e pimenta a gosto"
            ),
            preparo = listOf(
                "1. Refogue o alho na manteiga até dourar.",
                "2. Adicione os camarões e cozinhe por 5 minutos.",
                "3. Junte o creme de leite e a mostarda, misturando bem.",
                "4. Cozinhe por mais 5 minutos, ajustando o sal e a pimenta.",
                "5. Sirva quente, acompanhado de arroz ou legumes."
            )
        ),
        Receita(
            title = "Carne desfiada",
            time = "40 MIN",
            difficulty = "MÉDIO",
            rating = "5.0",
            imageRes = R.drawable.carne_desfiada,
            category = "Recomendado",
            ingredientes = listOf(
                "• 1 kg de peito de boi",
                "• 1 cebola picada",
                "• 2 dentes de alho picados",
                "• 1 xícara de caldo de carne",
                "• 1 folha de louro",
                "• Sal e pimenta a gosto"
            ),
            preparo = listOf(
                "1. Cozinhe o peito de boi em água com sal e louro até ficar macio.",
                "2. Retire a carne e desfie.",
                "3. Refogue a cebola e o alho em uma panela com azeite.",
                "4. Adicione a carne desfiada e o caldo de carne.",
                "5. Deixe cozinhar por 10 minutos, ajustando o sal e a pimenta.",
                "6. Sirva com arroz ou em sanduíches."
            )
        )
    )
}

suspend fun inicializarReceitas(db: AppDatabase) {
    val receitas = getReceitas()
    val dao = db.receitaDAO()

    val todas = dao.buscarTodos()
    if (todas.isEmpty()) {
        receitas.forEach { dao.inserir(it) }
    }
}


