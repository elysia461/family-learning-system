package com.familylearning.mobile.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.familylearning.mobile.ui.theme.SignalDeep

/**
 * App 入口：未登录显示登录页，登录后是「首页 / 任务 / 成绩 / 我的」四个 tab。
 * 整个界面铺一层木质背景，内容都是羊皮纸面板 + 木头牌子按钮（像素牧场风）。
 */
@Composable
fun AppRoot() {
    val vm: AppViewModel = viewModel()
    val ui = vm.ui

    SheetBackground {
        if (!ui.loggedIn) {
            LoginScreen(vm)
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    Box(modifier = Modifier.navigationBarsPadding()) {
                        NavDock(
                            labels = listOf("首页", "任务", "成绩", "我的"),
                            icons = listOf(0, 1, 2, 3),
                            current = vm.tab,
                            onSelect = { vm.tab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (vm.tab) {
                        0 -> HomeTab(vm)
                        1 -> TaskTab(vm)
                        2 -> GradeTab(vm)
                        else -> MineTab(vm)
                    }

                    if (ui.loading) {
                        CircularProgressIndicator(
                            color = SignalDeep,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                        )
                    }

                    MessageBanner(
                        message = ui.message,
                        onDismiss = { vm.clearMessage() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(10.dp)
                    )
                }
            }
        }
    }
}

/** 简单的空数据占位，几个页面共用 */
@Composable
fun EmptyHint(text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}
