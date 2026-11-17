package com.familylearning.mobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import java.util.Calendar
import java.util.Locale

/**
 * 一个可以上下滑动的「滚轮」，用于选年、月、日、时、分。
 * 只用了 Compose 自带的 LazyColumn + 吸附滚动，没有引入第三方日期控件。
 */
private val ITEM_HEIGHT = 40.dp
private const val VISIBLE_COUNT = 5

@Composable
fun WheelPicker(
    items: List<String>,
    initialIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showHighlight: Boolean = true
) {
    val lastIndex = (items.size - 1).coerceAtLeast(0)
    val safeInitial = initialIndex.coerceIn(0, lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeInitial)
    val fling = rememberSnapFlingBehavior(listState)

    // 当前停在中间的项（按「离视口中心最近」判断，滚动时实时更新）
    val currentIndex by remember(items.size) {
        derivedStateOf {
            val info = listState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo
                .minByOrNull { abs(it.offset + it.size / 2 - center) }
                ?.index
                ?.coerceIn(0, lastIndex)
                ?: 0
        }
    }

    LaunchedEffect(currentIndex) { onSelectedChange(currentIndex) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ITEM_HEIGHT * VISIBLE_COUNT)
        ) {
            // 中间那条高亮框
            if (showHighlight) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .height(ITEM_HEIGHT)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                )
            }
            LazyColumn(
                state = listState,
                flingBehavior = fling,
                contentPadding = PaddingValues(vertical = ITEM_HEIGHT * (VISIBLE_COUNT / 2)),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items.size) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ITEM_HEIGHT),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = items[index],
                            textAlign = TextAlign.Center,
                            fontWeight = if (index == currentIndex) FontWeight.Bold else FontWeight.Normal,
                            color = if (index == currentIndex) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

/** 表头文字，宽度用 weight 和下面的滚轮对齐 */
@Composable
private fun androidx.compose.foundation.layout.RowScope.WheelHeader(text: String, weight: Float) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * 点击后弹出的「年 / 月 / 日 / 时 / 分」选择框。
 * 24 小时制，返回 "2026-11-20 20:00"（showTime = false 时只返回 "2026-11-20"）。
 */
@Composable
fun DateTimeWheelDialog(
    showTime: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val now = remember { Calendar.getInstance() }
    val yearBase = now.get(Calendar.YEAR) - 1

    var yearIndex by remember { mutableIntStateOf(1) }          // 默认今年
    var monthIndex by remember { mutableIntStateOf(now.get(Calendar.MONTH)) }
    var dayIndex by remember { mutableIntStateOf(now.get(Calendar.DAY_OF_MONTH) - 1) }
    var hourIndex by remember { mutableIntStateOf(20) }         // 默认晚上 8 点，家长常用
    var minuteIndex by remember { mutableIntStateOf(0) }

    val yearCount = 6
    val year = yearBase + yearIndex
    val month = monthIndex + 1

    val dayCount = remember(year, month) {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1)
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    // 换月以后天数可能变少，比如 1 月 31 日 → 2 月
    LaunchedEffect(dayCount) {
        if (dayIndex > dayCount - 1) dayIndex = dayCount - 1
    }

    val result = if (showTime) {
        String.format(Locale.US, "%04d-%02d-%02d %02d:%02d", year, month, dayIndex + 1, hourIndex, minuteIndex)
    } else {
        String.format(Locale.US, "%04d-%02d-%02d", year, month, dayIndex + 1)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(0.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Text(
                text = if (showTime) "选择截止时间" else "选择日期",
                style = tracked(MaterialTheme.typography.titleMedium)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 表头：年 月 日 时 分（宽度和下面的滚轮一一对应）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    WheelHeader("年", 1.6f)
                    WheelHeader("月", 1f)
                    WheelHeader("日", 1f)
                    if (showTime) {
                        WheelHeader("时", 1f)
                        WheelHeader("分", 1f)
                    }
                }
                // 整条高亮带，所有滚轮共用
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .height(ITEM_HEIGHT)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        WheelPicker(
                            items = (0 until yearCount).map { "${yearBase + it}" },
                            initialIndex = yearIndex,
                            onSelectedChange = { yearIndex = it },
                            showHighlight = false,
                            modifier = Modifier.weight(1.6f)
                        )
                        WheelPicker(
                            items = (1..12).map { "%02d".format(it) },
                            initialIndex = monthIndex,
                            onSelectedChange = { monthIndex = it },
                            showHighlight = false,
                            modifier = Modifier.weight(1f)
                        )
                        WheelPicker(
                            items = (1..dayCount).map { "%02d".format(it) },
                            initialIndex = dayIndex,
                            onSelectedChange = { dayIndex = it },
                            showHighlight = false,
                            modifier = Modifier.weight(1f)
                        )
                        if (showTime) {
                            WheelPicker(
                                items = (0..23).map { "%02d".format(it) },
                                initialIndex = hourIndex,
                                onSelectedChange = { hourIndex = it },
                                showHighlight = false,
                                modifier = Modifier.weight(1f)
                            )
                            WheelPicker(
                                items = (0..59).map { "%02d".format(it) },
                                initialIndex = minuteIndex,
                                onSelectedChange = { minuteIndex = it },
                                showHighlight = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(result) }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
