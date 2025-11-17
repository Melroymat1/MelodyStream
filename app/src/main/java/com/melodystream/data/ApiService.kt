package com.melodystream.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("songs")
    suspend fun getSongs(): Response<List<Song>>

    @GET("songs/{id}")
    suspend fun getSongById(@Path("id") id: String): Response<Song>

    @GET("search")
    suspend fun searchSongs(@Query("q") query: String): Response<List<Song>>
}