package com.xek.carbox.secondary

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class SecondaryActivity: ComponentActivity() {

    private val tag = "Zhangweikai"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "SecondaryActivity onCreate  savedInstanceState=${savedInstanceState != null}")
        setContent {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B1B2B))
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("副驾驶", fontSize = 34.sp, color = Color(0xFF4FC3F7))
                Text("Secondary Display", fontSize = 18.sp, color = Color(0xFF9E9E9E))
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "SecondaryActivity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "SecondaryActivity onResume  已可见且可交互")
    }

    override fun onPause() {
        Log.d(tag, "SecondaryActivity onPause   已失去焦点")
        super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "SecondaryActivity onStop    已不可见")
        super.onStop()
    }

    override fun onRestart() {
        Log.d(tag, "SecondaryActivity onRestart 从后台回到前台")
        super.onRestart()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(tag, "SecondaryActivity onSaveInstanceState")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(tag, "SecondaryActivity onRestoreInstanceState")
    }

    override fun onDestroy() {
        Log.d(tag, "SecondaryActivity onDestroy isFinishing=$isFinishing")
        super.onDestroy()
    }
}