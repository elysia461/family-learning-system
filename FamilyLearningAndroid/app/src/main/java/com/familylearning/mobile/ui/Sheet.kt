package com.familylearning.mobile.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familylearning.mobile.ui.theme.Alarm
import com.familylearning.mobile.ui.theme.GoldMark
import com.familylearning.mobile.ui.theme.Grid
import com.familylearning.mobile.ui.theme.Ground
import com.familylearning.mobile.ui.theme.Hairline
import com.familylearning.mobile.ui.theme.HairlineSoft
import com.familylearning.mobile.ui.theme.Ink
import com.familylearning.mobile.ui.theme.InkFaint
import com.familylearning.mobile.ui.theme.InkSoft
import com.familylearning.mobile.ui.theme.Paper
import com.familylearning.mobile.ui.theme.PaperAlt
import com.familylearning.mobile.ui.theme.Signal
import com.familylearning.mobile.ui.theme.SignalDeep
import com.familylearning.mobile.ui.theme.SignalMid
import com.familylearning.mobile.ui.theme.SignalWash
import com.familylearning.mobile.ui.theme.Wash

/**
 * 皮肤：纸面档案 + 票券。所有页面共用这一套零件，配色只从 theme/Color.kt 取。
 * 结构语言：细线框、四角定位括号、虚线撕口、等宽字距、唯一一支暖金做印章。
 */

private val Hair: Dp = 1.dp
private val Frame: Dp = 1.2.dp

/* ---------------- 文字 ---------------- */

/** 加宽字距的标题字，档案标签都用它 */
@Composable
fun tracked(base: TextStyle = MaterialTheme.typography.titleLarge): TextStyle =
    base.copy(letterSpacing = 1.2.sp)

/** 数字：等宽数字，避免跳动 */
@Composable
fun numerals(base: TextStyle = MaterialTheme.typography.titleLarge): TextStyle =
    base.copy(
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum"
    )

/* ---------------- 绘制小工具 ---------------- */

private fun DrawScope.diamond(center: Offset, radius: Float, color: Color, stroke: Float = 0f) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    if (stroke <= 0f) drawPath(path, color) else drawPath(path, color, style = Stroke(stroke))
}

private fun DrawScope.dotted(fromX: Float, toX: Float, y: Float, color: Color) {
    val step = 5f
    var x = fromX
    while (x < toX) {
        drawLine(color, Offset(x, y), Offset(x + 1.6f, y), 1.6f)
        x += step
    }
}

/* ---------------- 底 ---------------- */

/** 页面底：纸面 + 淡网格 + 左侧刻度 + 右上定位弧 */
@Composable
fun SheetBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Ground)
                val step = 12.dp.toPx()
                var x = step
                while (x < size.width) {
                    drawLine(Grid, Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(Grid, Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
                // 左侧刻度尺：每 24dp 一根短蓝线，每 5 根加长
                var ty = 0f
                var i = 0
                val tick = 24.dp.toPx()
                while (ty < size.height) {
                    val long = i % 5 == 0
                    drawLine(
                        Signal.copy(alpha = if (long) 0.55f else 0.28f),
                        Offset(0f, ty),
                        Offset(if (long) 10.dp.toPx() else 5.dp.toPx(), ty),
                        1.4f
                    )
                    ty += tick
                    i++
                }
                // 右上角：定位弧 + 一小段信号蓝
                val r = 78.dp.toPx()
                drawCircle(
                    Signal.copy(alpha = 0.18f),
                    radius = r,
                    center = Offset(size.width - r * 0.32f, -r * 0.42f),
                    style = Stroke(1f)
                )
                drawCircle(
                    Signal.copy(alpha = 0.12f),
                    radius = r * 0.62f,
                    center = Offset(size.width - r * 0.32f, -r * 0.42f),
                    style = Stroke(1f)
                )
                drawRect(
                    Signal.copy(alpha = 0.09f),
                    topLeft = Offset(size.width - 46.dp.toPx(), 0f),
                    size = Size(46.dp.toPx(), 5.dp.toPx())
                )
                // 四角定位括号（只画左上、右下，够用且不吵）
                val arm = 18.dp.toPx()
                val c = Ink.copy(alpha = 0.75f)
                drawLine(c, Offset(0f, 0f), Offset(arm, 0f), 2f)
                drawLine(c, Offset(0f, 0f), Offset(0f, arm), 2f)
                drawLine(c, Offset(size.width, size.height), Offset(size.width - arm, size.height), 2f)
                drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - arm), 2f)
            },
        content = content
    )
}

/* ---------------- 面板 ---------------- */

/**
 * 纸面板：白底 + 细描边 + 四角括号 + 标题行（菱形标记 + 虚线引导 + 编号）。
 * index 是可选的右侧编号（如 "02"），用来体现档案感；不传就不画。
 */
@Composable
fun SheetPanel(
    modifier: Modifier = Modifier,
    title: String? = null,
    index: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val b = 1.2.dp.toPx()
                drawLine(Ink, Offset(0f, 0f), Offset(size.width, 0f), b)
                drawLine(Ink, Offset(0f, size.height), Offset(size.width, size.height), b)
                drawLine(Ink, Offset(0f, 0f), Offset(0f, size.height), b)
                drawLine(Ink, Offset(size.width, 0f), Offset(size.width, size.height), b)
                // 四角内括号
                val arm = 9.dp.toPx()
                val t = 1.6.dp.toPx()
                val c = Signal
                drawLine(c, Offset(0f, 0f), Offset(arm, 0f), t)
                drawLine(c, Offset(0f, 0f), Offset(0f, arm), t)
                drawLine(c, Offset(size.width, 0f), Offset(size.width - arm, 0f), t)
                drawLine(c, Offset(size.width, 0f), Offset(size.width, 0f + arm), t)
                drawLine(c, Offset(0f, size.height), Offset(arm, size.height), t)
                drawLine(c, Offset(0f, size.height), Offset(0f, size.height - arm), t)
                drawLine(c, Offset(size.width, size.height), Offset(size.width - arm, size.height), t)
                drawLine(c, Offset(size.width, size.height), Offset(size.width, size.height - arm), t)
            }
            .background(Paper)
    ) {
        if (title != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 11.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(7.dp)) {
                    diamond(Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f, GoldMark)
                }
                Text(
                    text = title,
                    modifier = Modifier.padding(start = 8.dp),
                    style = tracked(MaterialTheme.typography.titleMedium),
                    color = Ink
                )
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .height(10.dp)
                ) {
                    dotted(0f, size.width, size.height / 2f, Hairline)
                }
                if (index != null) {
                    Text(
                        text = index,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                        color = InkFaint
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(
                start = 12.dp,
                end = 12.dp,
                top = if (title == null) 12.dp else 1.dp,
                bottom = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

/* ---------------- 按钮 ---------------- */

enum class ActionTone { Primary, Plain, Ghost, Danger }

@Composable
fun Action(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: ActionTone = ActionTone.Primary,
    compact: Boolean = false
) {
    val bg: Color = when {
        !enabled -> PaperAlt
        tone == ActionTone.Primary -> Signal
        tone == ActionTone.Ghost -> SignalWash
        tone == ActionTone.Danger -> Alarm
        else -> Paper
    }
    val line: Color = when {
        !enabled -> HairlineSoft
        tone == ActionTone.Primary -> SignalDeep
        tone == ActionTone.Ghost -> Signal
        tone == ActionTone.Danger -> Alarm
        else -> Hairline
    }
    val fg: Color = when {
        !enabled -> InkFaint
        tone == ActionTone.Primary || tone == ActionTone.Danger -> Paper
        tone == ActionTone.Ghost -> SignalDeep
        else -> Ink
    }
    Box(
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick)
            .background(bg)
            .drawBehind {
                val b = 1.2.dp.toPx()
                drawRect(line, style = Stroke(b))
            }
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = if (compact) 7.dp else 11.dp,
                    bottom = if (compact) 7.dp else 11.dp
                ),
            textAlign = TextAlign.Center,
            style = tracked(
                if (compact) MaterialTheme.typography.labelMedium
                else MaterialTheme.typography.labelLarge
            ),
            color = fg
        )
    }
}

/* ---------------- 选项 / 输入 ---------------- */

/** 筛选项：像标签页，不选是细框白底，选中是蓝底线 + 菱形点 */
@Composable
fun Filter(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .background(if (selected) Paper else PaperAlt)
            .border(Hair, if (selected) Hairline else HairlineSoft)
            .drawBehind {
                if (selected) {
                    val y = size.height - 1.dp.toPx()
                    drawLine(Signal, Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
                }
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Canvas(modifier = Modifier.size(5.dp).padding(end = 0.dp)) {
                    diamond(Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f, GoldMark)
                }
                Box(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
                color = if (selected) SignalDeep else InkSoft
            )
        }
    }
}

/** 输入框：白底细线，聚焦转蓝 */
@Composable
fun SheetField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    password: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            focusedContainerColor = Paper,
            unfocusedContainerColor = Paper,
            focusedBorderColor = Signal,
            unfocusedBorderColor = Hairline,
            focusedLabelColor = SignalDeep,
            unfocusedLabelColor = InkFaint,
            cursorColor = Signal
        )
    )
}

/* ---------------- 结构件 ---------------- */

/** 1px 细线 */
@Composable
fun HairRule(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Hairline)
    )
}

/** 票券撕口：虚线 + 两端半圆缺口 */
@Composable
fun Perforation(modifier: Modifier = Modifier, color: Color = Hairline) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val y = size.height / 2f
        dotted(10.dp.toPx(), size.width - 10.dp.toPx(), y, color)
        drawCircle(Ground, radius = 5.dp.toPx(), center = Offset(0f, y))
        drawCircle(Ground, radius = 5.dp.toPx(), center = Offset(size.width, y))
        drawCircle(color, radius = 5.dp.toPx(), center = Offset(0f, y), style = Stroke(1f))
        drawCircle(color, radius = 5.dp.toPx(), center = Offset(size.width, y), style = Stroke(1f))
    }
}

/** 页标题：深蓝大字 + 一段蓝色引导线 */
@Composable
fun PageTitle(text: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = text,
            style = tracked(MaterialTheme.typography.headlineSmall),
            color = SignalDeep
        )
        Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(2.dp)
                    .background(Signal)
            )
            Canvas(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .width(40.dp)
                    .height(6.dp)
            ) {
                dotted(0f, size.width, size.height / 2f, Hairline)
            }
        }
    }
}

/** 指标：标签在上，数值在下，数字用等宽特征 */
@Composable
fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = numerals(MaterialTheme.typography.titleLarge),
            color = if (label == "已完成") Signal else Ink
        )
        Text(
            text = label,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
            color = InkFaint
        )
    }
}

/** 进度：细轨 + 蓝填充 + 末端刻度 */
@Composable
fun Meter(percent: Float, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
    ) {
        val p = percent.coerceIn(0f, 1f)
        drawRect(Wash, size = Size(size.width, size.height))
        drawRect(Hairline, size = Size(size.width, size.height), style = Stroke(1f))
        val w = size.width * p
        drawRect(Signal, size = Size(w, size.height))
        drawLine(
            SignalDeep,
            Offset(w.coerceIn(1f, size.width), 0f),
            Offset(w.coerceIn(1f, size.width), size.height),
            2.dp.toPx()
        )
    }
}

/* ---------------- 图标 ---------------- */

/** 线性图标：统一 1.6px 线宽，直角为主 */
@Composable
fun SheetIcon(kind: Int, color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.minDimension
        val t = w * 0.075f
        fun l(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color, Offset(x1 * w, y1 * w), Offset(x2 * w, y2 * w), t, cap = StrokeCap.Square)
        }
        when (kind) {
            0 -> { // 首页：档案柜
                l(0.14f, 0.30f, 0.86f, 0.30f)
                l(0.14f, 0.30f, 0.14f, 0.84f)
                l(0.86f, 0.30f, 0.86f, 0.84f)
                l(0.14f, 0.84f, 0.86f, 0.84f)
                l(0.44f, 0.46f, 0.56f, 0.46f)
                l(0.44f, 0.64f, 0.56f, 0.64f)
            }
            1 -> { // 任务：清单 + 勾
                l(0.22f, 0.16f, 0.78f, 0.16f)
                l(0.22f, 0.16f, 0.22f, 0.86f)
                l(0.78f, 0.16f, 0.78f, 0.86f)
                l(0.22f, 0.86f, 0.78f, 0.86f)
                l(0.34f, 0.42f, 0.42f, 0.50f)
                l(0.42f, 0.50f, 0.56f, 0.34f)
                l(0.34f, 0.66f, 0.66f, 0.66f)
            }
            2 -> { // 成绩：柱 + 基线
                l(0.12f, 0.86f, 0.88f, 0.86f)
                l(0.28f, 0.86f, 0.28f, 0.58f)
                l(0.50f, 0.86f, 0.50f, 0.30f)
                l(0.72f, 0.86f, 0.72f, 0.66f)
            }
            else -> { // 我的：档案人像
                drawCircle(
                    color,
                    radius = w * 0.13f,
                    center = Offset(w * 0.5f, w * 0.32f),
                    style = Stroke(t)
                )
                l(0.22f, 0.86f, 0.34f, 0.60f)
                l(0.78f, 0.86f, 0.66f, 0.60f)
                l(0.34f, 0.60f, 0.66f, 0.60f)
            }
        }
    }
}

/* ---------------- 导航 ---------------- */

/** 底部导航：白底 + 上细线；选中项顶部 2px 蓝条 + 蓝字 + 小菱形 */
@Composable
fun NavDock(
    labels: List<String>,
    icons: List<Int>,
    current: Int,
    onSelect: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(Paper)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val y = size.height / 2f
            dotted(0f, size.width, y, HairlineSoft)
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEachIndexed { index, label ->
                NavCell(
                    label = label,
                    icon = icons[index],
                    selected = index == current,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RowScope.NavCell(
    label: String,
    icon: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .background(if (selected) SignalWash.copy(alpha = 0.5f) else Paper),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) Signal else Color.Transparent)
        )
        Column(
            modifier = Modifier.padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SheetIcon(kind = icon, color = if (selected) Signal else InkFaint, size = 20.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = if (selected) SignalDeep else InkFaint
            )
        }
    }
}

/* ---------------- 辅助文字 / 条 ---------------- */

/** 说明字：浅灰小字 */
@Composable
fun MicroText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
        color = InkFaint
    )
}

/** 顶部票根条：深色底 + 编号 + 状态 */
@Composable
fun TicketBar(code: String, status: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SignalDeep)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = Paper
        )
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = SignalMid
        )
    }
}

/* ---------------- 图像装饰 ---------------- */

/** 画带：把素材当票面插图用，底部压一条细线 */
@Composable
fun ArtBand(@DrawableRes res: Int, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Paper)
    ) {
        Image(
            painter = painterResource(id = res),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(Ink, Offset(0f, size.height), Offset(size.width, size.height), 1.2.dp.toPx())
        }
    }
}

/** 印章行：素材小图做成圆形印章 */
@Composable
fun SealRow(seals: List<Int>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        seals.forEach { res ->
            Image(
                painter = painterResource(id = res),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(38.dp)
            )
        }
    }
}
