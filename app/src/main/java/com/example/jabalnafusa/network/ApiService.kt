package com.example.jabalnafusa.network

import com.example.jabalnafusa.data.Product
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): ProductResponse
}
