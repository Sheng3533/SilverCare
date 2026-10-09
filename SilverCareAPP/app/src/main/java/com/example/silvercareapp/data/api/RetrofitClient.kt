package com.example.silvercareapp.data.api

import android.util.Log
import com.example.silvercareapp.data.network.NetworkConfigManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val TAG = "API"

    var currentUserId: Long? = null

    private var _api: SilverCareApi? = null

    val api: SilverCareApi
        get() {
            if (_api == null) {
                _api = createApi()
            }
            return _api!!
        }

    private fun createApi(): SilverCareApi {
        val logging = HttpLoggingInterceptor { message ->
            Log.i(TAG, message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
            currentUserId?.let { userId ->
                request.addHeader("X-User-Id", userId.toString())
            }
            chain.proceed(request.build())
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(authInterceptor)
            // 本地 ollama 大模型推理较慢（实测单次 20s+），必须放宽读超时，
            // 否则 /api/ai/interpret 会抛 SocketTimeoutException（OkHttp 默认仅 10s）
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(NetworkConfigManager.getBaseUrl())
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SilverCareApi::class.java)
    }

    fun resetApi() {
        _api = null
    }
}
