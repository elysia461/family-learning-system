package com.familylearning.mobile.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// 图纸风：全部直角，圆角会让「档案/票券」的感觉散掉
private val SheetShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

private val SheetColors = lightColorScheme(
    primary = Signal,
    onPrimary = Paper,
    primaryContainer = SignalWash,
    onPrimaryContainer = SignalDeep,
    secondary = SignalMid,
    onSecondary = Paper,
    secondaryContainer = Wash,
    onSecondaryContainer = Ink,
    tertiary = GoldMark,
    onTertiary = Ink,
    background = Ground,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaperAlt,
    onSurfaceVariant = InkSoft,
    outline = Hairline,
    error = Alarm,
    onError = Paper
)

/**
 * 全 App 只有这一套「纸面档案 + 票券」配色，固定浅色：
 * 演示时手机上若开着深色模式，整套视觉不至于翻掉。
 */
@Composable
fun FamilyLearningAndroidTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SheetColors,
        typography = Typography,
        shapes = SheetShapes,
        content = content
    )
}
