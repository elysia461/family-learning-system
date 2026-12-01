package com.familylearning.mobile.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit 客户端。
 *
 * 为什么用 10.0.2.2：Android 模拟器里的 10.0.2.2 就是宿主机的 127.0.0.1，
 * 所以手机上写 http://10.0.2.2:8080/ 才能访问到电脑上跑着的 Node 后端。
 * 如果是真机调试，可以在"我的"页面把地址改成电脑的局域网 IP。
 */
object ApiClient {

    /**
     * 默认用 127.0.0.1，配合电脑上执行一次 adb reverse tcp:8080 tcp:8080，
     * 模拟器里的 127.0.0.1:8080 就会转发到电脑上的后端，比 10.0.2.2 更稳定。
     * 没有做 adb reverse 时，也可以在「我的 / 登录页」把地址改成 http://10.0.2.2:8080/。
     */
    const val DEFAULT_BASE_URL = "http://127.0.0.1:8080/"

    /** 当前服务器地址，必须以 / 结尾 */
    @Volatile
    var baseUrl: String = DEFAULT_BASE_URL

    /** 登录后的 token，由拦截器加到请求头 */
    @Volatile
    var token: String = ""

    private var retrofit: Retrofit? = null
    private var builtWithBaseUrl: String = ""

    val service: ApiService
        get() {
            if (retrofit == null || builtWithBaseUrl != baseUrl) {
                val client = OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val builder = chain.request().newBuilder()
                        if (token.isNotEmpty()) {
                            builder.addHeader("Authorization", "Bearer $token")
                        }
                        chain.proceed(builder.build())
                    }
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(20, TimeUnit.SECONDS)
                    .build()

                retrofit = Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                builtWithBaseUrl = baseUrl
            }
            return retrofit!!.create(ApiService::class.java)
        }
}
