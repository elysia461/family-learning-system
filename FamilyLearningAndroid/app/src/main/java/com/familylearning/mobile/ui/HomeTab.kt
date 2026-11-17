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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.familylearning.mobile.R
import com.familylearning.mobile.ui.theme.SignalDeep
import com.familylearning.mobile.ui.theme.Signal
import com.familylearning.mobile.ui.theme.Ink
import com.familylearning.mobile.ui.theme.InkSoft
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

/** 首页：孩子切换 + 任务概况 + 本周学习时长 + 学习分析 */
@Composable
fun HomeTab(vm: AppViewModel) {
    val ui = vm.ui
    val child = ui.selectedChild

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "你好，${ui.user.nickname.ifEmpty { ui.user.username }}",
                modifier = Modifier.weight(1f),
                style = tracked(MaterialTheme.typography.titleLarge),
                color = SignalDeep
            )
            SealRow(
                seals = listOf(R.drawable.seal_mail, R.drawable.seal_fish),
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
        Text(
            text = if (child == null) {
                "还没有添加孩子档案，去「我的」页面添加一个吧"
            } else {
                "${child.name} · ${child.grade} · ${child.school}${child.className}"
            },
            style = tracked(MaterialTheme.typography.bodySmall),
            color = InkSoft
        )

        if (ui.children.size > 1) {
            ChildChipRow(ui.children, ui.selectedChildId) { vm.selectChild(it) }
        }

        // ---------- 任务概况 ----------
        SheetPanel(title = "任务概况", index = "01") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Metric("全部", ui.stats.total.toString(), Modifier.weight(1f))
                Metric("待完成", ui.stats.pending.toString(), Modifier.weight(1f))
                Metric("进行中", ui.stats.doing.toString(), Modifier.weight(1f))
                Metric("已完成", ui.stats.done.toString(), Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "完成率", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                Text(
                    text = "${ui.stats.rate}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
            }
            Meter(percent = ui.stats.rate / 100f)
        }

        // ---------- 本周学习时长 ----------
        SheetPanel(title = "本周学习时长", index = "02") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "共 ${ui.study.total} 分钟", style = MaterialTheme.typography.bodyMedium, color = Ink)
                Text(
                    text = "每 10 分钟一格",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSoft
                )
            }
            val maxMinutes = (ui.study.minutes.maxOrNull() ?: 0).coerceAtLeast(1)
            if (ui.study.total > 0) Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                ui.study.days.forEachIndexed { index, label ->
                    val minutes = ui.study.minutes.getOrElse(index) { 0 }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (minutes == 0) "0" else "$minutes",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height((66 * minutes / maxMinutes).dp.coerceAtLeast(6.dp))
                                .background(if (minutes == 0) MaterialTheme.colorScheme.surfaceVariant else Signal)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Ink)
                    }
                }
            }
            HintText("学习时长由任务从「进行中」结束时自动结算，每周一清零。")
            if (ui.study.total == 0) {
                Text(
                    text = "本周还没有学习记录：在「任务」页点一下「开始做」，做完再点「标记完成」，时长就会统计到这里。",
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink
                )
            }
        }

        // ---------- 学习分析（后端按成绩自动生成） ----------
        SheetPanel(title = "学习分析", index = "03") {
            Text(
                text = ui.summary.ifEmpty { "暂无成绩数据，录入成绩后会自动生成分析。" },
                style = MaterialTheme.typography.bodyMedium,
                color = Ink
            )
            if (ui.suggestions.isNotEmpty()) {
                HairRule()
                ui.suggestions.forEach { tip ->
                    Text(text = "· $tip", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                }
            }
        }

        Action(
            text = "刷新数据",
            onClick = { vm.loadAll() },
            tone = ActionTone.Ghost
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                MicroText(text = "CHILD · 01")
                Spacer(Modifier.height(4.dp))
                HintText("数据来源：Node.js + Express + SQLite 后端（/api 接口）")
            }
            SealRow(seals = listOf(R.drawable.seal_jeep))
        }
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Image(
                painter = painterResource(R.drawable.seal_mail),
                contentDescription = null,
                modifier = Modifier.size(88.dp).alpha(0.16f),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(Modifier.height(28.dp))
    }
}
