package com.xek.carbox

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xek.carbox.bean.Card
import com.xek.carbox.ui.theme.CarBoxTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                HomeScreen()
            }
        }
    }
}

@Composable
fun HomeScreen() {
    val cards = remember {
        listOf(
            Card("媒体", "音乐 · 电台"),
            Card("导航", "地图 · 路线"),
            Card("车辆", "空调 · 车窗")
        )
    }

    var selected by remember { mutableStateOf("还没选") }
    val firstFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) { firstFocus.requestFocus() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text("CarBox", fontSize = 32.sp, color = Color.White)

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            cards.forEachIndexed { index, card ->
                CarCard(
                 card = card,
                    modifier = if (index == 0) Modifier.focusRequester(firstFocus) else Modifier,
                    onClick = {selected = card.actionType}
                )
            }
        }

        Text("当前选择：$selected", fontSize = 22.sp, color = Color(0xFF9E9E9E))
    }
}

@Composable
private fun CarCard(
    card: Card,
    modifier: Modifier = Modifier,
    onClick:()-> Unit
){
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(300.dp)
            .height(200.dp)
            .background(
                color = if (focused) Color(0xFF1E3A4C) else Color(0xFF1E1E1E),
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = if (focused) 4.dp else 1.dp,
                color = if (focused) Color(0xFF4FC3F7) else Color(0xFF333333),
                shape = RoundedCornerShape(20.dp)
            )
            .onFocusChanged{ focused = it.isFocused;
                Log.d("Zhangweikai", "${card.actionType} isFocused=${it.isFocused} hasFocus=${it.hasFocus}")
            }
            .onKeyEvent{ e->
                if (e.type == KeyEventType.KeyDown &&
                    (e.key == Key.Enter ||
                            e.key == Key.DirectionCenter ||
                            e.key == Key.NumPadEnter)){
                    onClick()
                    true
                } else false
            }
            .focusable()
            .padding(24.dp)
    ) {
        Column {
            Text(card.actionType, fontSize = 28.sp, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text(card.action, fontSize = 18.sp, color = Color(0XFF9E9E9E))
        }
    }
}