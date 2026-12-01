package com.familylearning.mobile.data

import android.content.Context

/**
 * 本地保存登录态与服务器地址（SharedPreferences，最简单的方式）
 */
class Session(context: Context) {

    private val sp = context.getSharedPreferences("family_session", Context.MODE_PRIVATE)

    var token: String
        get() = sp.getString("token", "") ?: ""
        set(value) = sp.edit().putString("token", value).apply()

    var baseUrl: String
        get() = sp.getString("base_url", ApiClient.DEFAULT_BASE_URL) ?: ApiClient.DEFAULT_BASE_URL
        set(value) = sp.edit().putString("base_url", value).apply()

    var nickname: String
        get() = sp.getString("nickname", "") ?: ""
        set(value) = sp.edit().putString("nickname", value).apply()

    fun clear() = sp.edit().clear().apply()
}
