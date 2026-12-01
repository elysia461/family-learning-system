package com.familylearning.mobile.data

/**
 * 后端统一返回格式：{ "code": 0, "message": "ok", "data": ... }
 * code == 0 表示成功，其它值表示业务失败（后端也返回 HTTP 200）
 */
data class ApiResponse<T>(
    val code: Int = -1,
    val message: String = "",
    val data: T? = null
)

/** 登录后返回的用户信息 */
data class UserInfo(
    val id: Int = 0,
    val username: String = "",
    val nickname: String = "",
    val phone: String = ""
)

/** /api/auth/login 与 /api/auth/register 的 data */
data class LoginResult(
    val token: String = "",
    val userInfo: UserInfo? = null
)

/** 孩子档案 */
data class Child(
    val id: String = "",
    val name: String = "",
    val gender: String = "",
    val birthday: String = "",
    val grade: String = "",
    val school: String = "",
    val className: String = ""
)

/** 学习任务 */
data class TaskItem(
    val id: String = "",
    val childId: String = "",
    val title: String = "",
    val subject: String = "",
    val category: String = "",
    val dueAt: String = "",
    val status: String = "pending",
    val source: String = ""
) {
    val statusText: String
        get() = when (status) {
            "done" -> "已完成"
            "doing" -> "进行中"
            else -> "待完成"
        }
}

/** /api/tasks/stats 的 data */
data class TaskStats(
    val total: Int = 0,
    val done: Int = 0,
    val doing: Int = 0,
    val pending: Int = 0,
    val rate: Int = 0
)

/** 成绩 */
data class Grade(
    val id: String = "",
    val childId: String = "",
    val subject: String = "",
    val name: String = "",
    val score: Double = 0.0,
    val fullScore: Double = 100.0,
    val examDate: String = ""
)

/** /api/grades/trend 的 data */
data class GradeTrend(
    val subjects: List<String> = emptyList(),
    val dates: List<String> = emptyList(),
    val list: List<Grade> = emptyList()
)

/** /api/grades/study-time 的 data */
data class StudyTime(
    val childId: String = "",
    val days: List<String> = emptyList(),
    val minutes: List<Int> = emptyList(),
    val total: Int = 0
)
