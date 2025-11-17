package com.melodystream

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.melodystream.ui.screens.*
import com.melodystream.ui.utils.placeholder
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.compose.ui.platform.LocalContext
import com.melodystream.data.Song
import com.melodystream.service.MusicPlayerService
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Pause
import kotlinx.coroutines.delay

@Composable
fun MelodyStreamApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    var musicService by remember { mutableStateOf<MusicPlayerService?>(null) }
    var pendingSong by remember { mutableStateOf<Song?>(null) }
    val serviceConnection = remember {
        object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                val b = binder as? MusicPlayerService.MusicPlayerBinder
                musicService = b?.getService()
                pendingSong?.let { s ->
                    musicService?.playSong(s)
                    pendingSong = null
                }
            }
            override fun onServiceDisconnected(name: ComponentName?) {
                musicService = null
            }
        }
    }
    LaunchedEffect(Unit) {
        val intent = Intent(context, MusicPlayerService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }
    DisposableEffect(Unit) {
        onDispose {
            try {
                context.unbindService(serviceConnection)
            } catch (_: Exception) {}
        }
    }
    val onPlay: (Song) -> Unit = { song ->
        val intent = Intent(context, MusicPlayerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        if (musicService != null) {
            musicService?.playSong(song)
        } else {
            pendingSong = song
            context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    val onPlayWithQueue: (Song, List<Song>, Int) -> Unit = { song, list, index ->
        val intent = Intent(context, MusicPlayerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
        if (musicService != null) {
            musicService?.setQueue(list, index)
        } else {
            pendingSong = song
            context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }
    
    Scaffold(
        bottomBar = {
            Column {
                MiniPlayer(musicService)
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen(onPlayWithQueue = onPlayWithQueue) }
            composable("search") { SearchScreen(onPlayWithQueue = onPlayWithQueue) }
            composable("library") { LibraryScreen(navController) }
            composable("library/{name}") { backStackEntry ->
                val name = backStackEntry.arguments?.getString("name") ?: ""
                LibraryDetailScreen(name = name, onPlayWithQueue = onPlayWithQueue)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Library
    )
    
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        
        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = stringResource(item.title)
                    )
                },
                label = { Text(stringResource(item.title)) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@Composable
fun MiniPlayer(musicService: MusicPlayerService?) {
    var title by remember { mutableStateOf("No song playing") }
    var artist by remember { mutableStateOf("") }
    var isPlaying by remember { mutableStateOf(false) }

    // Access the service instance from CompositionLocal via a simple poll
    LaunchedEffect(musicService) {
        while (true) {
            val current = musicService?.getCurrentSong()
            if (current != null) {
                title = current.title
                artist = current.artist
                isPlaying = musicService?.isPlaying() == true
            } else {
                title = "No song playing"
                artist = ""
                isPlaying = false
            }
            delay(500)
        }
    }

    Card(
        modifier = Modifier.padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(8.dp)
        ) {
            // Album art placeholder
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .placeholder()
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (artist.isNotEmpty()) {
                    Text(
                        text = artist,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            IconButton(onClick = { musicService?.playPrevious() }) {
                Icon(imageVector = Icons.Default.SkipPrevious, contentDescription = null)
            }
            IconButton(onClick = {
                if (isPlaying) musicService?.pause() else musicService?.resume()
            }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
            }
            IconButton(onClick = { musicService?.playNext() }) {
                Icon(imageVector = Icons.Default.SkipNext, contentDescription = null)
            }
        }
    }
}
