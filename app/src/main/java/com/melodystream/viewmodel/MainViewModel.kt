package com.melodystream.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.melodystream.data.Repository
import com.melodystream.data.Song
import com.melodystream.data.UserLibrary
import com.melodystream.data.UserLibraryManager
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = Repository(application.applicationContext)
    private val libraryManager = UserLibraryManager(application.applicationContext)
    
    private val _onlineSongs = MutableLiveData<List<Song>>()
    val onlineSongs: LiveData<List<Song>> = _onlineSongs
    
    private val _localSongs = MutableLiveData<List<Song>>()
    val localSongs: LiveData<List<Song>> = _localSongs
    
    private val _searchResults = MutableLiveData<List<Song>>()
    val searchResults: LiveData<List<Song>> = _searchResults
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _libraries = MutableLiveData<List<UserLibrary>>()
    val libraries: LiveData<List<UserLibrary>> = _libraries
    
    init {
        loadOnlineSongs()
        loadLocalSongs()
        loadLibraries()
    }
    
    fun loadOnlineSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            _onlineSongs.value = repository.getOnlineSongs()
            _isLoading.value = false
        }
    }
    
    fun loadLocalSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            _localSongs.value = repository.getLocalSongs()
            _isLoading.value = false
        }
    }
    
    fun searchSongs(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            // Search both online and local
            val onlineResults = repository.searchOnlineSongs(query)
            // For local search, we'll filter the already loaded local songs
            val localResults = _localSongs.value?.filter { 
                it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true)
            } ?: emptyList()
            
            _searchResults.value = onlineResults + localResults
            _isLoading.value = false
        }
    }

    fun loadLibraries() {
        _libraries.value = libraryManager.getLibraries()
    }

    fun createLibrary(name: String) {
        _libraries.value = libraryManager.createLibrary(name)
    }

    fun addSongToLibrary(name: String, songId: String) {
        _libraries.value = libraryManager.addSongToLibrary(name, songId)
    }

    fun getLibrarySongs(name: String): List<Song> {
        val ids = _libraries.value?.find { it.name.equals(name, ignoreCase = true) }?.songIds ?: emptyList()
        val all = (_onlineSongs.value ?: emptyList()) + (_localSongs.value ?: emptyList())
        val byId = all.associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }
}