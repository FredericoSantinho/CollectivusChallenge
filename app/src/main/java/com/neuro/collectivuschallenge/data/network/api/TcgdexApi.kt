package com.neuro.collectivuschallenge.data.network.api

import com.neuro.collectivuschallenge.data.network.dto.TcgdexCardBriefDto
import com.neuro.collectivuschallenge.data.network.dto.TcgdexCardDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TcgdexApi {
    @GET("en/cards")
    suspend fun getCards(
        @Query("name") name: String? = null,
        @Query("pagination:page") page: Int? = null,
        @Query("pagination:itemsPerPage") itemsPerPage: Int? = null,
    ): List<TcgdexCardBriefDto>

    @GET("en/cards/{id}")
    suspend fun getCardById(
        @Path("id") id: String,
    ): TcgdexCardDto
}
