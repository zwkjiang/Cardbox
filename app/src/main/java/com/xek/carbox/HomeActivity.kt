package com.xek.carbox

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xek.carbox.bean.Card
import com.xek.carbox.car.CarVehicleDataSource
import com.xek.carbox.car.DisplayLauncher
import com.xek.carbox.car.MockVehicleDataSource
import com.xek.carbox.feature.assistant.AssistantActivity

class HomeActivity : ComponentActivity() {

    private val tag = "Zhangweikai"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "HomeActivity onCreate  savedInstanceState=${savedInstanceState != null}")
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                HomeScreen()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "HomeActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "HomeActivity onResume  已可见且可交互")
    }

    override fun onPause() {
        Log.d(tag, "HomeActivity onPause   已失去焦点")
        super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "HomeActivity onStop    已不可见")
        super.onStop()
    }

    override fun onRestart() {
        Log.d(tag, "HomeActivity onRestart 从后台回到前台")
        super.onRestart()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(tag, "HomeActivity onSaveInstanceState")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(tag, "HomeActivity onRestoreInstanceState")
    }

    override fun onDestroy() {
        Log.d(tag, "HomeActivity onDestroy isFinishing=$isFinishing")
        super.onDestroy()
    }
}

@Composable
fun HomeScreen() {
    val cards = remember {
        listOf(
            Card("媒体", "音乐 · 电台"),
            Card("导航", "地图 · 路线"),
            Card("车辆", "空调 · 车窗"),
            Card("电话", "通讯录 · 通话"),
            Card("设置", "系统 · 显示"),
            Card("应用", "全部应用"),
        )
    }
    val current = LocalContext.current
    var selected by remember { mutableStateOf("还没选") }
    val firstFocus = remember { FocusRequester() }
    val vehicle = remember { CarVehicleDataSource(current) }

    LaunchedEffect(Unit) {
        firstFocus.requestFocus()
    }

    DisposableEffect(Unit) {
        vehicle.start()
        onDispose { vehicle.stop()}
    }

    val speed by vehicle.speedKmh.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Text("CarBox", fontSize = 32.sp, color = Color.White)
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            TextButton(onClick = { DisplayLauncher.launchSecondary(context = current)}) {
                Text("投到副屏", fontSize = 16.sp)
            }

            TextButton(
                onClick = {current.startActivity(Intent(current, AssistantActivity::class.java))}
            ) {
                Text("AI 助手", fontSize = 16.sp)
            }

            Text("${speed.toInt()} km/h", fontSize = 28.sp, color = Color(0xFF4FC3F7))
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(180.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(
                items = cards,
                key = {_, card -> card.actionType}
            ) {index,card->
                CarCard(
                    card = card,
                    index = index,
                    modifier = if (index==0) Modifier.focusRequester(firstFocus) else Modifier,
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
    index:Int,
    modifier: Modifier = Modifier,
    onClick:()-> Unit
){
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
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
            .onFocusChanged{
                focused = it.isFocused
                if (it.isFocused) {
                    Log.d("Zhangweikai", "焦点进入 [$index] ${card.actionType}")
                }
            }
            .clickable{
                onClick()
            }
            .padding(20.dp)
    ) {
        Column {
            Text(card.actionType, fontSize = 28.sp, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text(card.action, fontSize = 18.sp, color = Color(0XFF9E9E9E))
        }
    }
}