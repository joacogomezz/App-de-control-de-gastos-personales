package com.joaqo.myapplication.data.remote

import com.joaqo.myapplication.data.model.Country
import retrofit2.http.GET
import retrofit2.http.Path

interface CountryApi {
    @GET("name/{name}")
    suspend fun getCountryByName(@Path("name") name: String): List<Country>
}
