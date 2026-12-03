package com.example.devpulse.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://www.wanandroid.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
        // 把日志拦截器挂到OKHttp上，所有经过他的请求都会被打印日志
            .addInterceptor (loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            // 注册 Gson 转换器：自动把服务器返回的 JSON 字符串
            // 转成我们的 ApiResponse / Article 对象
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    // WanAndroidApi::class.java 是把 Kotlin 的接口类型转成 Java 的 Class 对象
    val api: WanAndroidApi by lazy {
        retrofit.create(WanAndroidApi::class.java)
    }

}