package com.example.devpulse.data.remote

import com.example.devpulse.data.model.ApiResponse
import com.example.devpulse.data.model.Article
import com.example.devpulse.data.model.PageData
import retrofit2.http.GET
import retrofit2.http.Path

interface WanAndroidApi {
    // page从0开始:article/list/0/json
    @GET("article/list/{page}/json")
    suspend fun getHomeArticles(
        @Path("page") page: Int
    ): ApiResponse<PageData<Article>>
}