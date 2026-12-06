package com.example.finalproject

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.finalproject.notifications.LinkNotifications
import com.example.finalproject.ui.MainScreen
import com.example.finalproject.ui.theme.FinalProjectTheme


class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        LinkNotifications.finishPermissionRequest(applicationContext, granted)
    }

    @OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (LinkNotifications.beginPermissionRequest(this)) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            ThemedMainScreen()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun ThemedMainScreen() {
    var themeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val darkTheme = themeOverride ?: isSystemInDarkTheme()

    FinalProjectTheme(darkTheme = darkTheme, dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            MainScreen(darkTheme = darkTheme, onToggleTheme = { themeOverride = !darkTheme })
        }
    }
}

// for crash log report -> adb logcat -b all -v threadtime -T 1 AndroidRuntime:E '*:S'
/*
* neccesary to run before opening the program
*
* adb shell pm grant com.example.finalproject android.permission.INTERNET
* adb shell pm grant com.example.finalproject android.permission.ACCESS_LOCAL_NETWORK
*
* npx json-server db.json --host 0.0.0.0 --port 3000
* */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    ThemedMainScreen()
}
