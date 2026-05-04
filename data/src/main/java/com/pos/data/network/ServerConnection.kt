package com.pos.data.network


import android.content.Context
import com.pos.data.BuildConfig
import com.pos.data.network.EndPoint.BASE_URL
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ServerConnection @Inject constructor(context: Context) {
    val connectionPool = ConnectionPool(5, 5, TimeUnit.MINUTES)
    val cache = Cache(context.cacheDir, 10 * 1024 * 1024) //10mb

    fun <Api> buildConnection(api: Class<Api>): Api = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(::okhttpClient.invoke())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(api)

    private fun okhttpClient(): OkHttpClient = OkHttpClient.Builder()
        .readTimeout(5, TimeUnit.MINUTES)
        .writeTimeout(5, TimeUnit.MINUTES)
        .connectTimeout(5, TimeUnit.MINUTES)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Content-Type", "gzip")
                .addHeader("Accept", "application/json").build()
            chain.proceed(request)

        }.also { client ->

            if (BuildConfig.DEBUG) {
                val logging = HttpLoggingInterceptor()
                logging.setLevel(HttpLoggingInterceptor.Level.BODY)
                client.addInterceptor(logging)
            }

        }.connectionPool(connectionPool).cache(cache).build()

}