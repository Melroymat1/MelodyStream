package com.melodystream.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.melodystream.data.Song
import com.melodystream.ui.utils.placeholder
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import com.melodystream.viewmodel.MainViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.foundation.clickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke

@Composable
fun HomeScreen(onPlayWithQueue: (com.melodystream.data.Song, List<com.melodystream.data.Song>, Int) -> Unit, viewModel: MainViewModel = viewModel()) {
    val onlineSongs by viewModel.onlineSongs.observeAsState(emptyList())
    val localSongs by viewModel.localSongs.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LibraryMusic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "All Music",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val allSongs = remember(onlineSongs, localSongs) { onlineSongs + localSongs }
            LazyColumn {
                items(items = allSongs) { song ->
                    val index = allSongs.indexOf(song)
                    SongItem(song = song, onPlay = { onPlayWithQueue(song, allSongs, index) })
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun SongItem(song: Song, onPlay: (Song) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        val viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
        var showMenu by remember { mutableStateOf(false) }
        var showCreateDialog by remember { mutableStateOf(false) }
        var newLibraryName by remember { mutableStateOf("") }
        val libraries by viewModel.libraries.observeAsState(emptyList())

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { onPlay(song) }
        ) {
            if (song.imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = song.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LibraryMusic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
                Text(
                    text = "${song.artist} • ${song.album}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            IconButton(onClick = { showMenu = true }) {
                Icon(imageVector = Icons.Default.PlaylistAdd, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            }

            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                libraries.forEach { lib ->
                    DropdownMenuItem(
                        text = { Text(lib.name) },
                        onClick = {
                            viewModel.addSongToLibrary(lib.name, song.id)
                            showMenu = false
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Create new library") },
                    onClick = {
                        showMenu = false
                        showCreateDialog = true
                    }
                )
            }

            if (showCreateDialog) {
                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    confirmButton = {
                        TextButton(onClick = {
                            val name = newLibraryName.trim()
                            if (name.isNotEmpty()) {
                                viewModel.createLibrary(name)
                                viewModel.addSongToLibrary(name, song.id)
                                newLibraryName = ""
                                showCreateDialog = false
                            }
                        }) { Text("Add") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                    },
                    text = {
                        OutlinedTextField(
                            value = newLibraryName,
                            onValueChange = { newLibraryName = it },
                            label = { Text("Library name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                )
            }
        }
    }
}
