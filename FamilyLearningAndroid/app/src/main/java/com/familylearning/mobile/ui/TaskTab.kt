package com.familylearning.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.familylearning.mobile.data.TaskItem
import com.familylearning.mobile.ui.theme.Alarm
import com.familylearning.mobile.ui.theme.SignalDeep
import com.familylearning.mobile.ui.theme.Signal
import com.familylearning.mobile.ui.theme.Ink
import com.familylearning.mobile.ui.theme.InkSoft
import com.familylearning.mobile.ui.theme.Paper
import com.familylearning.mobile.ui.theme.SignalMid
import androidx.compose.foundation.border
import com.familylearning.mobile.ui.theme.Hairline
import com.familylearning.mobile.R

/** 任务页：按状态筛选 + 列表 + 新建任务 */
@Composable
fun TaskTab(vm: AppViewModel) {
    val ui = vm.ui
    var filter by remember { mutableStateOf("all") }
    var showForm by remember { mutableStateOf(false) }

    val subjects = listOf("语文", "数学", "英语")
    val categories = listOf("作业", "背诵", "练习", "阅读", "打卡")

    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("语文") }
    var category by remember { mutableStateOf("作业") }
    var dueAt by remember { mutableStateOf("") }
    var showDuePicker by remember { mutableStateOf(false) }

    if (showDuePicker) {
        DateTimeWheelDialog(
            showTime = true,
            onDismiss = { showDuePicker = false },
            onConfirm = {
                dueAt = it
                showDuePicker = false
            }
        )
    }

    val list = ui.tasks.filter { filter == "all" || it.status == filter }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "学习任务",
                    style = tracked(MaterialTheme.typography.titleLarge),
                    color = SignalDeep
                )
                Text(
                    text = "共 ${ui.stats.total} 项 · 待完成 ${ui.stats.pending} · 进行中 ${ui.stats.doing} · 已完成 ${ui.stats.done}",
                    style = tracked(MaterialTheme.typography.bodySmall),
                    color = InkSoft
                )
            }
            SealRow(seals = listOf(R.drawable.seal_fish))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("all" to "全部", "pending" to "待完成", "doing" to "进行中", "done" to "已完成")
                .forEach { (value, label) ->
                    Filter(
                        text = label,
                        selected = filter == value,
                        onClick = { filter = value }
                    )
                }
        }

        Action(
            text = if (showForm) "收起录入面板" else "＋ 新建任务",
            onClick = { showForm = !showForm },
            tone = ActionTone.Primary
        )

        if (showForm) {
            SheetPanel(title = "新建任务", index = "01") {
                SheetField(
                    value = title,
                    onValueChange = { title = it },
                    label = "任务内容，例如：背诵《望庐山瀑布》"
                )
                Text(text = "科目", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    subjects.forEach { s ->
                        Filter(text = s, selected = subject == s, onClick = { subject = s })
                    }
                }
                Text(text = "类型", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { c ->
                        Filter(text = c, selected = category == c, onClick = { category = c })
                    }
                }
                Action(
                    text = if (dueAt.isEmpty()) "选择截止时间（点一下）" else "截止时间：$dueAt",
                    onClick = { showDuePicker = true },
                    tone = ActionTone.Plain
                )
                Action(
                    text = "保存任务",
                    onClick = {
                        vm.addTask(title, subject, category, dueAt)
                        title = ""
                        dueAt = ""
                        showForm = false
                    },
                    enabled = title.isNotBlank() && dueAt.isNotBlank(),
                    tone = ActionTone.Primary
                )
            }
        }

        if (list.isEmpty()) {
            Text(
                text = "这个分类下暂时没有任务。",
                style = tracked(MaterialTheme.typography.bodySmall),
                color = InkSoft
            )
        }

        list.forEach { task ->
            TaskCard(task = task, onSwitch = { vm.switchTaskStatus(task) })
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "点任务右侧的按钮切换状态：待完成 → 进行中 → 已完成。",
            style = tracked(MaterialTheme.typography.labelSmall),
            color = InkSoft
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun TaskCard(task: TaskItem, onSwitch: () -> Unit) {
    val statusColor = when (task.status) {
        "doing" -> SignalMid
        "done" -> Signal
        else -> SignalDeep
    }
    val buttonText = when (task.status) {
        "pending" -> "开始做"
        "doing" -> "标记完成"
        else -> "重新打开"
    }
    val buttonTone = when (task.status) {
        "pending" -> ActionTone.Primary
        "doing" -> ActionTone.Ghost
        else -> ActionTone.Plain
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .border(1.dp, Hairline)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = task.title, style = MaterialTheme.typography.titleSmall, color = Ink)
        Text(
            text = "${task.subject} · ${task.category} · 截止 ${task.dueAt.ifEmpty { "未设置" }}",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "◆ ${task.statusText}",
                style = MaterialTheme.typography.labelMedium,
                color = statusColor
            )
            Action(
                modifier = Modifier.width(112.dp),
                text = buttonText,
                onClick = onSwitch,
                tone = buttonTone,
                compact = true
            )
        }
    }
}

private val UnusedBerry = Alarm
