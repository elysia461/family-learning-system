package com.familylearning.mobile.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.familylearning.mobile.data.ApiClient
import com.familylearning.mobile.data.Child
import com.familylearning.mobile.data.Grade
import com.familylearning.mobile.data.Session
import com.familylearning.mobile.data.StudyTime
import com.familylearning.mobile.data.TaskItem
import com.familylearning.mobile.data.TaskStats
import com.familylearning.mobile.data.UserInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 整个 App 只有一个 ViewModel，状态都放在 UiState 里，界面直接读。
 * 这是初学者写法：不做分层架构，够用就行。
 */
data class UiState(
    val loggedIn: Boolean = false,
    val user: UserInfo = UserInfo(),
    val children: List<Child> = emptyList(),
    val selectedChildId: String = "",
    val tasks: List<TaskItem> = emptyList(),
    val stats: TaskStats = TaskStats(),
    val grades: List<Grade> = emptyList(),
    val study: StudyTime = StudyTime(),
    val summary: String = "",
    val suggestions: List<String> = emptyList(),
    val loading: Boolean = false,
    val message: String = ""
) {
    val selectedChild: Child?
        get() = children.firstOrNull { it.id == selectedChildId }
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val session = Session(app)

    var ui by mutableStateOf(UiState())
        private set

    /** 界面底部导航使用 0 首页 1 任务 2 成绩 3 我的 */
    var tab by mutableStateOf(0)

    init {
        ApiClient.baseUrl = session.baseUrl
        ApiClient.token = session.token
        if (session.token.isNotEmpty()) {
            ui = ui.copy(loggedIn = true)
            loadAll()
        }
    }

    private fun toast(text: String) {
        ui = ui.copy(message = text)
    }

    fun clearMessage() {
        ui = ui.copy(message = "")
    }

    // ---------------- 登录 / 注册 / 退出 ----------------

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            toast("请输入用户名和密码")
            return
        }
        viewModelScope.launch {
            ui = ui.copy(loading = true, message = "")
            try {
                val res = withContext(Dispatchers.IO) {
                    ApiClient.service.login(mapOf("username" to username, "password" to password))
                }
                if (res.code == 0 && res.data != null) {
                    ApiClient.token = res.data!!.token
                    session.token = res.data!!.token
                    val user = res.data!!.userInfo ?: UserInfo()
                    session.nickname = user.nickname
                    ui = ui.copy(loggedIn = true, user = user, loading = false)
                    loadAll()
                } else {
                    ui = ui.copy(loading = false, message = res.message.ifEmpty { "登录失败" })
                }
            } catch (e: Exception) {
                ui = ui.copy(loading = false, message = "网络异常：${e.message}")
            }
        }
    }

    fun register(username: String, password: String, nickname: String) {
        if (username.isBlank() || password.isBlank()) {
            toast("请输入用户名和密码")
            return
        }
        viewModelScope.launch {
            ui = ui.copy(loading = true, message = "")
            try {
                val res = withContext(Dispatchers.IO) {
                    ApiClient.service.register(
                        mapOf(
                            "username" to username,
                            "password" to password,
                            "nickname" to nickname
                        )
                    )
                }
                if (res.code == 0 && res.data != null) {
                    ApiClient.token = res.data!!.token
                    session.token = res.data!!.token
                    val user = res.data!!.userInfo ?: UserInfo()
                    ui = ui.copy(loggedIn = true, user = user, loading = false)
                    loadAll()
                } else {
                    ui = ui.copy(loading = false, message = res.message.ifEmpty { "注册失败" })
                }
            } catch (e: Exception) {
                ui = ui.copy(loading = false, message = "网络异常：${e.message}")
            }
        }
    }

    fun logout() {
        session.clear()
        ApiClient.token = ""
        ApiClient.baseUrl = ApiClient.DEFAULT_BASE_URL
        session.baseUrl = ApiClient.DEFAULT_BASE_URL
        ui = UiState()
        tab = 0
    }

    // ---------------- 数据加载 ----------------

    fun loadAll() {
        viewModelScope.launch {
            ui = ui.copy(loading = true)
            try {
                val children = withContext(Dispatchers.IO) { ApiClient.service.children() }
                val list = if (children.code == 0) children.data ?: emptyList() else emptyList()
                var childId = ui.selectedChildId
                if (list.isNotEmpty() && list.none { it.id == childId }) {
                    childId = list.first().id
                }
                val user = withContext(Dispatchers.IO) { ApiClient.service.userInfo() }
                ui = ui.copy(
                    children = list,
                    selectedChildId = childId,
                    user = if (user.code == 0 && user.data != null) user.data!! else ui.user,
                    loading = false,
                    message = if (children.code != 0) children.message else ""
                )
                loadChildData()
            } catch (e: Exception) {
                ui = ui.copy(loading = false, message = "网络异常：${e.message}（请检查后端是否启动）")
            }
        }
    }

    /** 只刷新当前孩子相关的数据 */
    fun loadChildData() {
        val childId = ui.selectedChildId
        viewModelScope.launch {
            try {
                val tasks = withContext(Dispatchers.IO) { ApiClient.service.tasks(childId) }
                val stats = withContext(Dispatchers.IO) { ApiClient.service.taskStats(childId) }
                val grades = withContext(Dispatchers.IO) { ApiClient.service.grades(childId) }
                val study = withContext(Dispatchers.IO) { ApiClient.service.studyTime(childId) }
                val summary = withContext(Dispatchers.IO) { ApiClient.service.summary(childId) }
                val tips = withContext(Dispatchers.IO) { ApiClient.service.suggestions(childId) }
                ui = ui.copy(
                    tasks = if (tasks.code == 0) tasks.data ?: emptyList() else ui.tasks,
                    stats = if (stats.code == 0) stats.data ?: TaskStats() else ui.stats,
                    grades = if (grades.code == 0) grades.data ?: emptyList() else ui.grades,
                    study = if (study.code == 0) study.data ?: StudyTime() else ui.study,
                    summary = if (summary.code == 0) summary.data ?: "" else ui.summary,
                    suggestions = if (tips.code == 0) tips.data ?: emptyList() else ui.suggestions,
                    loading = false
                )
            } catch (e: Exception) {
                ui = ui.copy(loading = false, message = "网络异常：${e.message}")
            }
        }
    }

    fun selectChild(childId: String) {
        if (childId == ui.selectedChildId) return
        ui = ui.copy(selectedChildId = childId)
        loadChildData()
    }

    // ---------------- 任务 ----------------

    fun addTask(title: String, subject: String, category: String, dueAt: String) {
        if (title.isBlank()) {
            toast("请填写任务内容")
            return
        }
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    ApiClient.service.addTask(
                        mapOf(
                            "title" to title,
                            "subject" to subject,
                            "category" to category,
                            "dueAt" to dueAt,
                            "childId" to ui.selectedChildId
                        )
                    )
                }
                if (res.code == 0) {
                    toast("任务已添加")
                    loadChildData()
                } else {
                    toast(res.message)
                }
            } catch (e: Exception) {
                toast("网络异常：${e.message}")
            }
        }
    }

    /** 待完成 -> 进行中 -> 已完成 -> 待完成，循环切换 */
    fun switchTaskStatus(task: TaskItem) {
        val next = when (task.status) {
            "pending" -> "doing"
            "doing" -> "done"
            else -> "pending"
        }
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    ApiClient.service.updateTaskStatus(task.id, mapOf("status" to next))
                }
                if (res.code == 0) {
                    loadChildData()
                } else {
                    toast(res.message)
                }
            } catch (e: Exception) {
                toast("网络异常：${e.message}")
            }
        }
    }

    // ---------------- 成绩 ----------------

    fun addGrade(subject: String, name: String, score: String, fullScore: String, examDate: String) {
        val scoreValue = score.toDoubleOrNull()
        if (subject.isBlank() || scoreValue == null) {
            toast("请填写科目和分数")
            return
        }
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    ApiClient.service.addGrade(
                        mapOf(
                            "childId" to ui.selectedChildId,
                            "subject" to subject,
                            "name" to name.ifBlank { "随堂测验" },
                            "score" to scoreValue,
                            "fullScore" to (fullScore.toDoubleOrNull() ?: 100.0),
                            "examDate" to examDate
                        )
                    )
                }
                if (res.code == 0) {
                    toast("成绩已录入")
                    loadChildData()
                } else {
                    toast(res.message)
                }
            } catch (e: Exception) {
                toast("网络异常：${e.message}")
            }
        }
    }

    fun deleteGrade(id: String) {
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) { ApiClient.service.deleteGrade(id) }
                if (res.code == 0) {
                    toast("已删除")
                    loadChildData()
                } else {
                    toast(res.message)
                }
            } catch (e: Exception) {
                toast("网络异常：${e.message}")
            }
        }
    }

    // ---------------- 孩子档案 ----------------

    fun addChild(name: String, grade: String) {
        if (name.isBlank()) {
            toast("请输入孩子姓名")
            return
        }
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    ApiClient.service.addChild(
                        mapOf("name" to name, "grade" to grade, "gender" to "男")
                    )
                }
                if (res.code == 0) {
                    toast("已添加孩子")
                    loadAll()
                } else {
                    toast(res.message)
                }
            } catch (e: Exception) {
                toast("网络异常：${e.message}")
            }
        }
    }

    // ---------------- 服务器地址 ----------------

    /** 登录页改地址用：只保存，不立即拉数据 */
    fun updateBaseUrl(url: String) {
        var value = url.trim()
        if (value.isEmpty()) {
            toast("地址不能为空")
            return
        }
        if (!value.startsWith("http")) value = "http://$value"
        if (!value.endsWith("/")) value += "/"
        ApiClient.baseUrl = value
        session.baseUrl = value
        ui = ui.copy(message = "服务器地址已保存：$value")
    }

    fun saveBaseUrl(url: String) {
        var value = url.trim()
        if (value.isEmpty()) {
            toast("地址不能为空")
            return
        }
        if (!value.startsWith("http")) value = "http://$value"
        if (!value.endsWith("/")) value += "/"
        ApiClient.baseUrl = value
        session.baseUrl = value
        toast("已切换到 $value")
        loadAll()
    }
}
