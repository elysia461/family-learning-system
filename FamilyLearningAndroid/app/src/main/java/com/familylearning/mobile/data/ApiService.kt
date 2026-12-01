package com.familylearning.mobile.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 后端接口定义（和 Web 前端用的是同一套 /api 接口）
 * 备注：除登录/注册外，其余接口都需要在请求头带 Bearer token，
 * token 由 ApiClient 里的拦截器自动加上。
 */
interface ApiService {

    // ---------- 登录 / 用户 ----------
    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): ApiResponse<LoginResult>

    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, String>): ApiResponse<LoginResult>

    @GET("api/auth/userinfo")
    suspend fun userInfo(): ApiResponse<UserInfo>

    // ---------- 孩子档案 ----------
    @GET("api/family/children")
    suspend fun children(): ApiResponse<List<Child>>

    @POST("api/family/children")
    suspend fun addChild(@Body body: Map<String, String>): ApiResponse<Child>

    // ---------- 学习任务 ----------
    @GET("api/tasks")
    suspend fun tasks(
        @Query("childId") childId: String? = null,
        @Query("status") status: String? = null
    ): ApiResponse<List<TaskItem>>

    @GET("api/tasks/stats")
    suspend fun taskStats(@Query("childId") childId: String? = null): ApiResponse<TaskStats>

    @POST("api/tasks")
    suspend fun addTask(@Body body: Map<String, String>): ApiResponse<TaskItem>

    @PATCH("api/tasks/{id}/status")
    suspend fun updateTaskStatus(
        @Path("id") id: String,
        @Body body: Map<String, String>
    ): ApiResponse<TaskItem>

    // ---------- 成绩 ----------
    @GET("api/grades")
    suspend fun grades(@Query("childId") childId: String? = null): ApiResponse<List<Grade>>

    @GET("api/grades/study-time")
    suspend fun studyTime(@Query("childId") childId: String? = null): ApiResponse<StudyTime>

    @POST("api/grades")
    suspend fun addGrade(@Body body: Map<String, Any>): ApiResponse<Grade>

    @DELETE("api/grades/{id}")
    suspend fun deleteGrade(@Path("id") id: String): ApiResponse<Any>

    // ---------- 学习分析 ----------
    @GET("api/analysis/summary")
    suspend fun summary(@Query("childId") childId: String? = null): ApiResponse<String>

    @GET("api/analysis/suggestions")
    suspend fun suggestions(@Query("childId") childId: String? = null): ApiResponse<List<String>>
}
