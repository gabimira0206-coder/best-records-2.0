package com.brecords.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

private val Ink = Color(0xFF0B0E14)
private val Panel = Color(0xFF171D29)
private val Accent = Color(0xFF8B9DFF)
private val Muted = Color(0xFF9AA4B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BestRecordsApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BestRecordsApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tracks by remember { mutableStateOf<List<MusicTrack>>(emptyList()) }
    var scanning by remember { mutableStateOf(false) }
    var hasScanned by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    val permission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    suspend fun scanLibrary() {
        scanning = true
        tracks = withContext(Dispatchers.IO) { MusicScanner.scan(context) }
        hasScanned = true
        scanning = false
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            kotlinx.coroutines.MainScope().launch { scanLibrary() }
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            scanLibrary()
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Panel,
            primary = Accent,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Ink,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("BEST RECORDS", fontWeight = FontWeight.Black)
                            Text("YOUR PERSONAL MUSIC UNIVERSE", color = Muted, style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Ink)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Text("♫") },
                        label = { Text("Biblioteca") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Text("✦") },
                        label = { Text("AI DJ") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Text("≡") },
                        label = { Text("Playlists") }
                    )
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> LibraryScreen(
                    modifier = Modifier.padding(padding),
                    tracks = tracks,
                    query = query,
                    onQuery = { query = it },
                    scanning = scanning,
                    hasScanned = hasScanned,
                    onScan = {
                        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                            kotlinx.coroutines.MainScope().launch { scanLibrary() }
                        } else {
                            permissionLauncher.launch(permission)
                        }
                    },
                    onExport = { PlaylistExporter.shareM3u(context, tracks) }
                )
                1 -> PlaceholderScreen(
                    Modifier.padding(padding),
                    "AI DJ",
                    "Próximamente: recomendaciones conectadas a OpenAI. Tu biblioteca se analizará usando metadatos, nunca subiendo tus MP3."
                )
                else -> PlaceholderScreen(
                    Modifier.padding(padding),
                    "Tus playlists",
                    "Aquí aparecerán las listas que genere BEST RECORDS y podrás exportarlas para probarlas con Lark Player."
                )
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    modifier: Modifier,
    tracks: List<MusicTrack>,
    query: String,
    onQuery: (String) -> Unit,
    scanning: Boolean,
    hasScanned: Boolean,
    onScan: () -> Unit,
    onExport: () -> Unit
) {
    val filtered = remember(tracks, query) {
        if (query.isBlank()) tracks else tracks.filter {
            it.title.contains(query, true) ||
            it.artist.contains(query, true) ||
            it.album.contains(query, true)
        }
    }

    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("Tu música, en un solo lugar.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text("Escanea tu biblioteca local para empezar.", color = Muted)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("CANCIONES", tracks.size.toString(), Modifier.weight(1f))
            StatCard("ESTADO", if (hasScanned) "Escaneada" else "Pendiente", Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = onScan, enabled = !scanning, modifier = Modifier.fillMaxWidth()) {
            if (scanning) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else Text(if (hasScanned) "Volver a escanear" else "Escanear toda mi música")
        }
        if (tracks.isNotEmpty()) {
            OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
                Text("Compartir lista (prueba inicial)")
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Buscar canción, artista o álbum…") }
        )
        Spacer(Modifier.height(10.dp))
        Text("${filtered.size} canciones", color = Muted, style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(6.dp))
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (!hasScanned) "Concedé permiso y escaneá tu música." else "No encontramos canciones con ese criterio.",
                    color = Muted
                )
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(filtered, key = { it.id }) { track ->
                    TrackRow(track)
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(16.dp)).padding(14.dp)) {
        Text(label, color = Muted, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(5.dp))
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun TrackRow(track: MusicTrack) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(13.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).background(Color(0xFF28334B), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) { Text("♫", color = Accent, style = MaterialTheme.typography.titleLarge) }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
            Text("${track.artist} • ${track.album}", color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(8.dp))
        Text(track.durationLabel, color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PlaceholderScreen(modifier: Modifier, title: String, description: String) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("✦", color = Accent, style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}
