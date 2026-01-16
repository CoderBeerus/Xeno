package com.zeni.app.data.remote

import com.zeni.app.data.remote.model.AniListResponse
import com.zeni.app.data.remote.model.GraphQLRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AniListApi {
    @POST("/")
    suspend fun getAnime(@Body request: GraphQLRequest): AniListResponse
}
