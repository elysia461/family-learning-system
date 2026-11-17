package com.familylearning.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.familylearning.mobile.data.Grade
import com.familylearning.mobile.ui.theme.SignalDeep
import com.familylearning.mobile.ui.theme.Signal
import com.familylearning.mobile.ui.theme.Ink
import com.familylearning.mobile.ui.theme.InkSoft
import com.familylearning.mobile.ui.theme.Paper
import com.familylearning.mobile.ui.theme.Wash
import java.util.Calendar
import java.util.Locale
import androidx.compose.foundation.border
import com.familylearning.mobile.ui.theme.Hairline
import com.familylearning.mobile.R

/** 今天的日期，默认填在「考试日期」里 */
private fun todayText(): String {
    val c = Calendar.getInstance()
    return String.format(
        Locale.US, "%04d-%02d-%02d",
        c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
    )
}

/** 成绩页：平均分 + 各科平均柱状图 + 成绩列表 + 录入表单 */
@Composable
fun GradeTab(vm: AppViewModel) {
    val ui = vm.ui
    var showForm by remember { mutableStateOf(false) }

    var subject by remember { mutableStateOf("语文") }
    var name by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    var examDate by remember { mutableStateOf(todayText()) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        DateTimeWheelDialog(
            showTime = false,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                examDate = it
                showDatePicker = false
            }
        )
    }

    val subjects = listOf("语文", "数学", "英语")

    // 按科目算平均分（后端也有 /api/analysis，这里就地算更方便展示）
    val subjectAvg = subjects.map { s ->
        val items = ui.grades.filter { it.subject == s }
        s to if (items.isEmpty()) 0.0 else items.sumOf { it.score } / items.size
    }
    val average = if (ui.grades.isEmpty()) 0.0 else ui.grades.sumOf { it.score } / ui.grades.size
    val highest = ui.grades.maxOfOrNull { it.score } ?: 0.0

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "成绩分析",
                    style = tracked(MaterialTheme.typography.titleLarge),
                    color = SignalDeep
                )
                Text(
                    text = "平均分 ${String.format("%.1f", average)} · 最高分 ${String.format("%.1f", highest)} · 共 ${ui.grades.size} 条记录",
                    style = tracked(MaterialTheme.typography.bodySmall),
                    color = InkSoft
                )
            }
            SealRow(seals = listOf(R.drawable.seal_mail))
        }

        SheetPanel(title = "各科平均分", index = "01") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                subjectAvg.forEach { (s, avg) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (avg == 0.0) "—" else String.format("%.1f", avg),
                            style = MaterialTheme.typography.labelMedium,
                            color = Ink
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height((84 * (avg / 100.0)).dp.coerceAtLeast(6.dp))
                                .background(Signal)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(text = s, style = MaterialTheme.typography.labelSmall, color = Ink)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "满分 100 分", style = MaterialTheme.typography.labelSmall, color = InkSoft)
                Text(
                    text = "柱高 = 平均分",
                    style = MaterialTheme.typography.labelSmall,
                    color = Wash
                )
            }
        }

        Action(
            text = if (showForm) "收起录入面板" else "＋ 录入成绩",
            onClick = { showForm = !showForm },
            tone = ActionTone.Primary
        )

        if (showForm) {
            SheetPanel(title = "录入成绩", index = "02") {
                Text(text = "科目", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    subjects.forEach { s ->
                        Filter(text = s, selected = subject == s, onClick = { subject = s })
                    }
                }
                SheetField(
                    value = name,
                    onValueChange = { name = it },
                    label = "考试名称，例如：期中测试"
                )
                SheetField(
                    value = score,
                    onValueChange = { score = it },
                    label = "分数（满分 100）",
                    keyboardType = KeyboardType.Number
                )
                Action(
                    text = "考试日期：$examDate（点一下改）",
                    onClick = { showDatePicker = true },
                    tone = ActionTone.Plain
                )
                Action(
                    text = "保存成绩",
                    onClick = {
                        vm.addGrade(subject, name, score, "100", examDate)
                        name = ""
                        score = ""
                        showForm = false
                    },
                    tone = ActionTone.Primary
                )
            }
        }

        if (ui.grades.isEmpty()) {
            Text(
                text = "还没有成绩记录。",
                style = tracked(MaterialTheme.typography.bodySmall),
                color = InkSoft
            )
        }

        ui.grades.sortedByDescending { it.examDate }.forEach { g ->
            GradeRow(grade = g, onDelete = { vm.deleteGrade(g.id) })
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "成绩会同步到 Web 端，学习分析页面的结论也来自这些数据。",
            style = tracked(MaterialTheme.typography.labelSmall),
            color = InkSoft
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun GradeRow(grade: Grade, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Paper)
            .border(1.dp, Hairline)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${grade.subject} · ${grade.name}",
                style = MaterialTheme.typography.bodyLarge,
                color = Ink
            )
            Text(
                text = "${grade.examDate} · 满分 ${grade.fullScore.toInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft
            )
        }
        Text(
            text = String.format("%.0f", grade.score),
            style = MaterialTheme.typography.titleLarge,
            color = Ink
        )
        Spacer(Modifier.width(8.dp))
        Action(
            modifier = Modifier.width(76.dp),
            text = "删除",
            onClick = onDelete,
            tone = ActionTone.Danger,
            compact = true
        )
    }
}
