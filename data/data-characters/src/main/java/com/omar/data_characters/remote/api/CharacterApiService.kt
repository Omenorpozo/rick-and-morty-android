package com.omar.data_characters.remote.api

import com.omar.data_characters.remote.dto.response.CharacterDto
import com.omar.data_characters.remote.dto.response.CharacterListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CharacterApiService {

    @GET("character")
    suspend fun getCharacters(
        @Query("name") name: String? = null,
        @Query("page") page: Int? = null
    ): CharacterListResponseDto

    @GET("character/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): CharacterDto
}