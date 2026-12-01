package com.example.zonaabsensi.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AbsensiApi {
    @POST("post")
    suspend fun kirimAbsensi(@Body body: AbsensiRequest): Response<ResponseBody>
}
