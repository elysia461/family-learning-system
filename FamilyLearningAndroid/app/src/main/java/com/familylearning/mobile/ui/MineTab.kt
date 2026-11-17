package com.familylearning.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.familylearning.mobile.data.ApiClient
import com.familylearning.mobile.ui.theme.Paper
import com.familylearning.mobile.ui.theme.SignalDeep
import com.familylearning.mobile.ui.theme.Signal
import com.familylearning.mobile.ui.theme.Ink
import com.familylearning.mobile.ui.theme.InkSoft
import com.familylearning.mobile.ui.theme.PaperAlt
import com.familylearning.mobile.ui.theme.Wash
import com.familylearning.mobile.ui.theme.Hairline
import androidx.compose.foundation.clickable
import com.familylearning.mobile.ui.theme.Alarm

/** 我的：账号信息、孩子档案、服务器地址、退出登录 */
@Composable
fun MineTab(vm: AppViewModel) {
    val ui = vm.ui

    var showChildForm by remember { mutableStateOf(false) }
    var childName by remember { mutableStateOf("") }
    var childGrade by remember { mutableStateOf("三年级") }

    var url by remember { mutableStateOf(ApiClient.baseUrl) }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "我的",
            style = tracked(MaterialTheme.typography.titleLarge),
            color = SignalDeep
        )

        // ---------- 账号 ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper)
                .border(1.dp, Hairline)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = ui.user.nickname.ifEmpty { ui.user.username },
                    style = tracked(MaterialTheme.typography.titleLarge),
                    color = Ink
                )
                Text(
                    text = "账号 ${ui.user.username}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft
                )
            }
            Box(
                modifier = Modifier
                    .background(if (ui.loggedIn) Signal else Wash)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (ui.loggedIn) "已登录" else "未登录",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (ui.loggedIn) Paper else InkSoft
                )
            }
        }

        // ---------- 孩子档案 ----------
        SheetPanel(title = "孩子档案", index = "01") {
            ui.children.forEach { child ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PaperAlt)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${child.name} · ${child.grade}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Ink
                        )
                        Text(
                            text = "${child.school}${child.className}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft
                        )
                    }
                    Text(
                        text = if (child.id == ui.selectedChildId) "◆ 当前查看" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSoft
                    )
                }
            }
            if (ui.children.isEmpty()) {
                Text(text = "暂无孩子档案", style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }

            Action(
                text = if (showChildForm) "收起" else "＋ 添加孩子",
                onClick = { showChildForm = !showChildForm },
                tone = ActionTone.Plain,
                compact = true
            )

            if (showChildForm) {
                SheetField(
                    value = childName,
                    onValueChange = { childName = it },
                    label = "孩子姓名"
                )
                SheetField(
                    value = childGrade,
                    onValueChange = { childGrade = it },
                    label = "年级，例如 三年级"
                )
                Action(
                    text = "保存",
                    onClick = {
                        vm.addChild(childName, childGrade)
                        childName = ""
                        showChildForm = false
                    },
                    tone = ActionTone.Primary
                )
            }
        }

        // ---------- 服务器地址 ----------
        SheetPanel(title = "服务器地址", index = "02") {
            HintText("默认用 http://127.0.0.1:8080/（电脑上先执行 adb reverse tcp:8080 tcp:8080）；")
            HintText("也可以直接填电脑的局域网 IP，例如 http://192.168.1.5:8080/。")
            SheetField(
                value = url,
                onValueChange = { url = it },
                label = "例如 http://127.0.0.1:8080/"
            )
            Action(
                text = "保存并重新连接",
                onClick = { vm.saveBaseUrl(url) },
                tone = ActionTone.Ghost
            )
        }

        // ---------- 关于 ----------
        SheetPanel(title = "关于", index = "03") {
            Text(
                text = "学习管理系统（家长端）。数据来自原有 Node 后端的登录、孩子、任务、成绩接口，与 Web 端共用同一套账号。",
                style = MaterialTheme.typography.bodySmall,
                color = Ink
            )
            HairRule()
            HintText("界面皮肤：蓝白图纸风（细线框 + 等宽字距 + 线性图标）")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { vm.logout() }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "退出登录",
                style = tracked(MaterialTheme.typography.bodyMedium),
                color = Alarm
            )
        }

        Spacer(Modifier.height(28.dp))
        Text(
            text = "学习管理系统 · Android 客户端",
            style = tracked(MaterialTheme.typography.labelSmall),
            color = InkSoft
        )
        Text(
            text = "数据与 Web 端共用同一套 /api 接口（Node.js + Express + SQLite）",
            style = tracked(MaterialTheme.typography.labelSmall),
            color = InkSoft
        )
        Spacer(Modifier.height(28.dp))
    }
}
