package com.filmrader.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.filmrader.app.R
import com.filmrader.app.data.SampleData
import com.filmrader.app.model.Alert
import com.filmrader.app.model.Movie
import com.filmrader.app.model.MovieStatus
import com.filmrader.app.model.StreamingPlatform
import com.filmrader.app.model.UserMovie
import com.filmrader.app.model.UserPreferences
import com.filmrader.app.ui.theme.FilmRadarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FilmRadarTheme(useDarkTheme = SampleData.samplePreferences.darkTheme) {
                FilmRadarApp()
            }
        }
    }
}

sealed class MainDestination(val route: String, val label: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Home : MainDestination("home", R.string.tab_home, Icons.Filled.Home)
    data object Search : MainDestination("search", R.string.tab_search, Icons.Filled.Search)
    data object List : MainDestination("list", R.string.tab_list, Icons.Filled.Favorite)
    data object Alerts : MainDestination("alerts", R.string.tab_alerts, Icons.Filled.Alarm)
    data object Settings : MainDestination("settings", R.string.tab_settings, Icons.Filled.Settings)
}

@Composable
fun FilmRadarApp() {
    val navController = rememberNavController()
    val destinations = listOf(
        MainDestination.Home,
        MainDestination.Search,
        MainDestination.List,
        MainDestination.Alerts,
        MainDestination.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                destinations.forEach { destination ->
                    NavigationBarItem(
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(text = stringResource(id = destination.label)) },
                        selected = currentDestination.isTopLevelDestination(destination),
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MainDestination.Home.route) {
                HomeScreen(
                    featured = SampleData.movies,
                    recommendations = SampleData.movies.take(2),
                    preferences = SampleData.samplePreferences
                )
            }
            composable(MainDestination.Search.route) {
                SearchScreen(results = SampleData.movies)
            }
            composable(MainDestination.List.route) {
                MyListScreen(userMovies = SampleData.userMovies)
            }
            composable(MainDestination.Alerts.route) {
                AlertsScreen(alerts = SampleData.alerts)
            }
            composable(MainDestination.Settings.route) {
                SettingsScreen(preferences = SampleData.samplePreferences)
            }
        }
    }
}

private fun NavDestination?.isTopLevelDestination(destination: MainDestination): Boolean =
    this?.hierarchy?.any { it.route == destination.route } == true

@Composable
fun HomeScreen(featured: List<Movie>, recommendations: List<Movie>, preferences: UserPreferences) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Destacadas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        items(featured) { movie ->
            MovieCard(movie = movie, actionLabel = "Añadir a mi lista", onAction = {})
        }
        item {
            Text(
                text = "Recomendadas para ti (${preferences.platforms.joinToString { it.label }})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        items(recommendations) { movie ->
            MovieCompactRow(movie = movie)
        }
    }
}

@Composable
fun SearchScreen(results: List<Movie>) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = results.filter { it.title.contains(searchQuery, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        androidx.compose.material3.OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Buscar película o serie") },
            modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filtered) { movie ->
                MovieCard(
                    movie = movie,
                    actionLabel = stringResource(id = R.string.cta_add),
                    onAction = {}
                )
            }
        }
    }
}

@Composable
fun MyListScreen(userMovies: List<UserMovie>) {
    var selectedStatus by remember { mutableStateOf<MovieStatus?>(null) }
    val grouped = userMovies.groupBy { it.status }
    val filtered = selectedStatus?.let { status ->
        grouped[status].orEmpty()
    } ?: userMovies

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(label = "Por ver", selected = selectedStatus == MovieStatus.POR_VER) {
                selectedStatus = MovieStatus.POR_VER
            }
            FilterChip(label = "Vistas", selected = selectedStatus == MovieStatus.VISTA) {
                selectedStatus = MovieStatus.VISTA
            }
            FilterChip(label = "Favoritas", selected = selectedStatus == MovieStatus.FAVORITA) {
                selectedStatus = MovieStatus.FAVORITA
            }
            FilterChip(label = "Todas", selected = selectedStatus == null) {
                selectedStatus = null
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filtered) { userMovie ->
                MovieCard(
                    movie = userMovie.movie,
                    actionLabel = "Mover", onAction = {}
                )
            }
        }
    }
}

@Composable
fun AlertsScreen(alerts: List<Alert>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(alerts) { alert ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "\uD83D\uDCE2 ${alert.movieTitle}", fontWeight = FontWeight.Bold)
                    Text(text = alert.message, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Plataforma: ${alert.platform.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(preferences: UserPreferences) {
    val platforms = StreamingPlatform.values()
    var selectedPlatforms by remember { mutableStateOf(preferences.platforms) }
    var notificationsEnabled by remember { mutableStateOf(preferences.notificationsEnabled) }
    var darkTheme by remember { mutableStateOf(preferences.darkTheme) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Plataformas", style = MaterialTheme.typography.titleMedium)
        platforms.forEach { platform ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedPlatforms = selectedPlatforms.toggle(platform)
                    }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = platform.label, modifier = Modifier.weight(1f))
                androidx.compose.material3.Switch(
                    checked = selectedPlatforms.contains(platform),
                    onCheckedChange = { selectedPlatforms = selectedPlatforms.toggle(platform) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Notificaciones push", modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Tema oscuro", modifier = Modifier.weight(1f))
            androidx.compose.material3.Switch(
                checked = darkTheme,
                onCheckedChange = { darkTheme = it }
            )
        }

        Text(
            text = "Idioma: ${preferences.language.uppercase()}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Cuenta: ${preferences.name} (${preferences.email})",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val background = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = Modifier
            .clickable { onClick() },
        tonalElevation = if (selected) 4.dp else 0.dp,
        color = background
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            color = contentColor
        )
    }
}

@Composable
private fun MovieCard(movie: Movie, actionLabel: String, onAction: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.surface),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = movie.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(text = "${movie.year} • ${movie.genre}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = movie.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "⭐ ${movie.rating}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = movie.platformAvailability.joinToString { it.label },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onAction) {
                Icon(imageVector = Icons.Filled.Favorite, contentDescription = actionLabel)
            }
        }
    }
}

@Composable
private fun MovieCompactRow(movie: Movie) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.size(60.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = movie.title, fontWeight = FontWeight.SemiBold)
            Text(text = movie.genre, style = MaterialTheme.typography.bodySmall)
        }
        Text(text = "⭐ ${movie.rating}")
    }
}

private fun Set<StreamingPlatform>.toggle(platform: StreamingPlatform): Set<StreamingPlatform> =
    if (contains(platform)) this - platform else this + platform
