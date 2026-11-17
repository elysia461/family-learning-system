package com.familylearning.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.familylearning.mobile.data.Child
import com.familylearning.mobile.ui.theme.Alarm
import com.familylearning.mobile.ui.theme.Ink
import com.familylearning.mobile.ui.theme.InkSoft
import com.familylearning.mobile.ui.theme.Paper

/** 顶部「选择孩子」的一排木头标签 */
@Composable
fun ChildChipRow(children: List<Child>, selectedId: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        children.forEach { child ->
            Filter(
                text = "${child.name}（${child.grade}）",
                selected = child.id == selectedId,
                onClick = { onSelect(child.id) }
            )
        }
    }
}

/** 底部弹出的提示条（代替 Toast，方便截图说明） */
@Composable
fun MessageBanner(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    if (message.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Ink)
            .padding(2.dp)
            .background(Paper)
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "提示",
                style = MaterialTheme.typography.labelSmall,
                color = Alarm
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = Ink
            )
        }
        Action(
            text = "知道了",
            onClick = onDismiss,
            tone = ActionTone.Plain,
            compact = true
        )
    }
}

/** 羊皮纸上的次要说明文字 */
@Composable
fun HintText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = InkSoft
    )
}
