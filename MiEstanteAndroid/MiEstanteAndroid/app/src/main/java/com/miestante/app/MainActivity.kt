package com.miestante.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.miestante.app.ui.components.StoryAddBookModal
import com.miestante.app.ui.screens.BookDetailScreen
import com.miestante.app.ui.screens.BookshelfScreen
import com.miestante.app.ui.screens.StatsScreen
import com.miestante.app.ui.theme.*
import com.miestante.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiEstanteTheme {
                MiEstanteApp()
            }
        }
    }
}

@Composable
fun MiEstanteApp(vm: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val books by vm.books.collectAsState()
    val filter by vm.filter.collectAsState()
    val stats by vm.statsState.collectAsState()

    var showStoryAdd by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = vm.generateBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray())
                }
                Toast.makeText(context, "Respaldo exportado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
            if (json != null) {
                vm.restoreFromJson(json) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) "Respaldo restaurado" else "Archivo inválido",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    val showBottomBar = currentRoute == "shelf" || currentRoute == "stats"

    Scaffold(
        containerColor = DarkBackground,
        floatingActionButton = {
            if (showBottomBar) {
                FloatingActionButton(
                    onClick = { showStoryAdd = true },
                    containerColor = OrangeAccent,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(60.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir libro", modifier = Modifier.size(30.dp))
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = DarkSurface,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "shelf",
                        onClick = {
                            navController.navigate("shelf") {
                                popUpTo("shelf") { inclusive = true }
                            }
                        },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = "Estante") },
                        label = { Text("Estante") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeAccent,
                            selectedTextColor = OrangeAccent,
                            indicatorColor = OrangeAccent.copy(alpha = 0.15f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.width(64.dp))
                    NavigationBarItem(
                        selected = currentRoute == "stats",
                        onClick = {
                            navController.navigate("stats") {
                                popUpTo("shelf")
                            }
                        },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = "Estadísticas") },
                        label = { Text("Estadísticas") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeAccent,
                            selectedTextColor = OrangeAccent,
                            indicatorColor = OrangeAccent.copy(alpha = 0.15f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "shelf",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("shelf") {
                BookshelfScreen(
                    books = books,
                    currentFilter = filter,
                    onFilterSelected = vm::setFilter,
                    onBookClick = { bookId -> navController.navigate("detail/$bookId") }
                )
            }
            composable("stats") {
                StatsScreen(
                    stats = stats,
                    onChangeWeek = vm::changeWeekOffset,
                    onUpdateGoals = vm::updateGoals,
                    onExportBackup = { exportLauncher.launch("mi_estante_respaldo.json") },
                    onImportBackup = { importLauncher.launch(arrayOf("application/json")) }
                )
            }
            composable(
                route = "detail/{bookId}",
                arguments = listOf(navArgument("bookId") { type = NavType.LongType })
            ) { entry ->
                val bookId = entry.arguments?.getLong("bookId") ?: return@composable
                val book by vm.observeBook(bookId).collectAsState(initial = null)
                val sessions by vm.observeBookSessions(bookId).collectAsState(initial = emptyList())

                BookDetailScreen(
                    book = book,
                    sessions = sessions,
                    onBack = { navController.popBackStack() },
                    onCoverPicked = { uri -> vm.assignCoverFromUri(bookId, uri) },
                    onLogPages = { value, isAbs -> vm.logReading(bookId, value, isAbs) },
                    onSaveNotes = { notes ->
                        vm.updateNotes(bookId, notes)
                        Toast.makeText(context, "Nota guardada", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteSession = vm::deleteSession,
                    onDeleteBook = {
                        book?.let {
                            vm.deleteBook(it) {
                                navController.popBackStack()
                            }
                        }
                    }
                )
            }
        }
    }

    if (showStoryAdd) {
        StoryAddBookModal(
            onDismiss = { showStoryAdd = false },
            onBookCreated = { title, totalPages ->
                vm.addBook(title, totalPages)
                showStoryAdd = false
            }
        )
    }
}
