package com.familylearning.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.familylearning.mobile.ui.AppRoot
import com.familylearning.mobile.ui.theme.FamilyLearningAndroidTheme

/**
 * 应用入口。
 * 「家庭学习管理系统」家长端是纯 Kotlin + Compose 的客户端，数据全部来自原来的 Node 后端。
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FamilyLearningAndroidTheme {
                AppRoot()
            }
        }
    }
}
