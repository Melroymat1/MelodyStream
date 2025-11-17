package com.melodystream.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class UserLibraryManager(context: Context) {
    private val prefs = context.getSharedPreferences("melodystream_prefs", Context.MODE_PRIVATE)

    fun getLibraries(): List<UserLibrary> {
        val json = prefs.getString(KEY_LIBRARIES, null) ?: return emptyList()
        val obj = JSONObject(json)
        val arr = obj.optJSONArray(KEY_LIBRARIES_ARRAY) ?: JSONArray()
        val result = mutableListOf<UserLibrary>()
        for (i in 0 until arr.length()) {
            val libObj = arr.getJSONObject(i)
            val name = libObj.getString(KEY_NAME)
            val songsJson = libObj.optJSONArray(KEY_SONG_IDS) ?: JSONArray()
            val songIds = mutableListOf<String>()
            for (j in 0 until songsJson.length()) {
                songIds.add(songsJson.getString(j))
            }
            result.add(UserLibrary(name, songIds))
        }
        return result
    }

    fun createLibrary(name: String): List<UserLibrary> {
        val libs = getLibraries().toMutableList()
        if (libs.none { it.name.equals(name, ignoreCase = true) }) {
            libs.add(UserLibrary(name, mutableListOf()))
            saveLibraries(libs)
        }
        return libs
    }

    fun addSongToLibrary(name: String, songId: String): List<UserLibrary> {
        val libs = getLibraries().toMutableList()
        val lib = libs.find { it.name.equals(name, ignoreCase = true) }
        if (lib != null && !lib.songIds.contains(songId)) {
            lib.songIds.add(songId)
            saveLibraries(libs)
        }
        return libs
    }

    private fun saveLibraries(libraries: List<UserLibrary>) {
        val arr = JSONArray()
        libraries.forEach { lib ->
            val libObj = JSONObject()
            libObj.put(KEY_NAME, lib.name)
            val songArr = JSONArray()
            lib.songIds.forEach { id -> songArr.put(id) }
            libObj.put(KEY_SONG_IDS, songArr)
            arr.put(libObj)
        }
        val root = JSONObject()
        root.put(KEY_LIBRARIES_ARRAY, arr)
        prefs.edit().putString(KEY_LIBRARIES, root.toString()).apply()
    }

    companion object {
        private const val KEY_LIBRARIES = "user_libraries_json"
        private const val KEY_LIBRARIES_ARRAY = "libraries"
        private const val KEY_NAME = "name"
        private const val KEY_SONG_IDS = "songIds"
    }
}