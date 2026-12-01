package com.aurora.tv

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aurora.tv.data.AppInfo
import com.aurora.tv.data.HomeViewModel
import com.aurora.tv.ui.HomeScreen

class MainActivity : ComponentActivity() {

    /** Збільшується, коли користувач натискає кнопку Home вже всередині лаунчера. */
    private val homeSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: HomeViewModel = viewModel()
            HomeScreen(
                vm = vm,
                homeSignal = homeSignal.intValue,
                onLaunch = ::launchApp,
                onSystem = ::openSystemScreen,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeSignal.intValue++
    }

    private fun launchApp(app: AppInfo) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = app.component
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            toast("Не вдалося відкрити ${app.label}")
        } catch (e: SecurityException) {
            toast("Не вдалося відкрити ${app.label}")
        }
    }

    private fun openSystemScreen(action: String) {
        fun start(a: String) = startActivity(Intent(a).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        try {
            start(action)
        } catch (e: Exception) {
            try {
                start(Settings.ACTION_SETTINGS)
            } catch (e2: Exception) {
                toast("Системні налаштування недоступні")
            }
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
}
