package com.familylearning.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.familylearning.mobile.R
import com.familylearning.mobile.data.ApiClient
import com.familylearning.mobile.ui.theme.Alarm
import com.familylearning.mobile.ui.theme.Ink
import com.familylearning.mobile.ui.theme.InkSoft
import com.familylearning.mobile.ui.theme.SignalDeep

/** 登录 / 注册页：同一个页面用 isRegister 切换，写起来最简单 */
@Composable
fun LoginScreen(vm: AppViewModel) {
    val ui = vm.ui
    var username by remember { mutableStateOf("demo") }
    var password by remember { mutableStateOf("demo123") }
    var nickname by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }

    var showServer by remember { mutableStateOf(false) }
    var serverUrl by remember { mutableStateOf(ApiClient.baseUrl) }

    Column(modifier = Modifier.fillMaxSize()) {
        // 票面插画：登录页唯一的图像，直接给整套设计定调
        ArtBand(res = R.drawable.art_header, height = 112.dp)
        TicketBar(
            code = "FAMILY · LEARNING · SYSTEM",
            status = if (isRegister) "SIGN UP" else "SIGN IN"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "学习管理系统",
                        style = tracked(MaterialTheme.typography.headlineSmall),
                        color = SignalDeep
                    )
                    Text(
                        text = "家长端 · 与 Web 端共用一套账号",
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                }
                SealRow(seals = listOf(R.drawable.seal_mail, R.drawable.seal_fish))
            }

            SheetPanel(
                title = if (isRegister) "注册新账号" else "家长登录",
                index = "01"
            ) {
                SheetField(
                    value = username,
                    onValueChange = { username = it },
                    label = "用户名"
                )
                SheetField(
                    value = password,
                    onValueChange = { password = it },
                    label = "密码",
                    password = true
                )
                if (isRegister) {
                    SheetField(
                        value = nickname,
                        onValueChange = { nickname = it },
                        label = "昵称（比如：张女士）"
                    )
                }

                Action(
                    text = if (isRegister) "注册并登录" else "登 录",
                    onClick = {
                        if (isRegister) vm.register(username, password, nickname)
                        else vm.login(username, password)
                    },
                    enabled = !ui.loading,
                    tone = ActionTone.Primary
                )

                Action(
                    text = if (isRegister) "已有账号？去登录" else "没有账号？去注册",
                    onClick = { isRegister = !isRegister },
                    tone = ActionTone.Plain,
                    compact = true
                )

                if (!isRegister) {
                    Action(
                        text = "填入演示账号（demo / demo123）",
                        onClick = {
                            username = "demo"
                            password = "demo123"
                        },
                        tone = ActionTone.Plain,
                        compact = true
                    )
                }

                if (ui.message.isNotEmpty()) {
                    Text(
                        text = ui.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = Alarm
                    )
                }
            }

            SheetPanel(title = "服务器地址", index = "02") {
                Text(
                    text = "默认连 " + ApiClient.baseUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink
                )
                MicroText("电脑上先跑后端，再执行 adb reverse tcp:8080 tcp:8080；换真机也可以填电脑的局域网 IP。")
                Action(
                    text = if (showServer) "收起地址设置" else "修改服务器地址",
                    onClick = { showServer = !showServer },
                    tone = ActionTone.Plain,
                    compact = true
                )
                if (showServer) {
                    SheetField(
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        label = "例如 http://127.0.0.1:8080/"
                    )
                    Action(
                        text = "保存地址",
                        onClick = { vm.updateBaseUrl(serverUrl) },
                        tone = ActionTone.Ghost
                    )
                }
            }

            Perforation()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SealRow(
                    seals = listOf(
                        R.drawable.seal_jeep,
                        R.drawable.seal_fish,
                        R.drawable.seal_bunnies
                    ),
                    modifier = Modifier.weight(1f)
                )
                MicroText("DATA · /api")
            }
            MicroText("界面风格：蓝白图纸 + 票券。数据全部来自 Node.js 后端，本机不保存业务数据。")
            Spacer(Modifier.height(8.dp))
        }
    }
}
