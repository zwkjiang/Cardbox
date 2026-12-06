package com.xek.carbox.feature.assistant

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.LaunchedEffect
import com.xek.carbox.BuildConfig
import com.xek.carbox.core.ai.SseClient
import kotlinx.coroutines.launch

class AssistantActivity: ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AssistantScreen()
        }
    }

    @Composable
    private fun AssistantScreen(){
        val sse = remember { SseClient(BuildConfig.DEEPSEEK_API_KEY) }
        val scope = rememberCoroutineScope()
        val scroll = rememberScrollState()

        var answer by remember { mutableStateOf("") }
        var loading by remember { mutableStateOf(false) }

        LaunchedEffect(answer) {
            scroll.animateScrollTo(scroll.maxValue)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Text("AI 助手", fontSize = 32.sp, color = Color.White)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF1B1E22))
                    .padding(20.dp)
            ){
                Text(
                    text = answer.ifEmpty { "点下面的按钮，问 AI 一个问题" },
                    fontSize = 22.sp,
                    color = if (answer.isEmpty()) Color(0xFF9E9E9E) else Color(0xFFE6E8EB),
                    modifier = Modifier.verticalScroll(scroll)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = {
                        if (loading) return@Button
                        answer = ""
                        loading = true
                        scope.launch {
                            try {
                                sse.chat("用两句话介绍 Android Automotive 是什么")
                                    .collect { chunk -> answer += chunk}
                            } catch (e: Exception) {
                                answer += "\n[出错:${e.message}]"
                            } finally {
                                loading = false
                            }

                        }
                    },
                    enabled = !loading
                ) {
                    Text(if (loading) "生成中..." else "问 AI", fontSize = 20.sp)
                }

                Button(
                    onClick = {
                        answer = ""
                    },
                    enabled = !loading
                ) {
                    Text("清空", fontSize = 20.sp)
                }
            }

        }
    }
}