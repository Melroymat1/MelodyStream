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
import com.melodystream.viewmodel.MainViewModel

@Composable
fun LibraryDetailScreen(name: String, onPlayWithQueue: (com.melodystream.data.Song, List<com.melodystream.data.Song>, Int) -> Unit, viewModel: MainViewModel = viewModel()) {
    val songs = remember(name, viewModel.onlineSongs.observeAsState().value, viewModel.localSongs.observeAsState().value, viewModel.libraries.observeAsState().value) {
        viewModel.getLibrarySongs(name)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(items = songs) { song ->
                val index = songs.indexOfFirst { it.id == song.id }
                SongItem(song = song, onPlay = { onPlayWithQueue(song, songs, index) })
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}