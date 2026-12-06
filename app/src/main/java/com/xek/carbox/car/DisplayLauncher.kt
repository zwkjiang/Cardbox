package com.xek.carbox.car

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.util.Log
import android.view.Display
import com.xek.carbox.secondary.SecondaryActivity

object DisplayLauncher {
    fun launchSecondary(context: Context): Boolean{
        val manager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val second: Display? = manager.displays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }

        if (second == null) {
            Log.i("Zhangweikai","没找到副屏幕")
            return false
        }

        val intent = Intent(context, SecondaryActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val options = ActivityOptions.makeBasic()
            .setLaunchDisplayId(second.displayId)

        context.startActivity(intent,options.toBundle())
        Log.i("Zhangweikai","已启动副屏幕")
        return true
    }
}