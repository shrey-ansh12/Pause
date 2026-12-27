package com.example.pause

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { PauseScreen() } } }
    }

    private fun check(uri: Uri): List<String>? {
        val file = File(cacheDir, "check.apk")
        contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { input.copyTo(it) }
        } ?: return null
        val info = packageManager.getPackageArchiveInfo(
            file.path, PackageManager.GET_PERMISSIONS) ?: return null
        return info.requestedPermissions?.toList() ?: emptyList()
    }

    @Composable
    fun PauseScreen() {
        var result by remember { mutableStateOf<List<String>?>(null) }
        var message by remember { mutableStateOf("Check an app before you install it") }

        val picker = rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                result = runCatching { check(uri) }.getOrNull()
                message = if (result == null) "Could not read this APK" else "Check complete"
            }
        }

        Column(Modifier.fillMaxSize().safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Pause", fontSize = 36.sp, color = Color(0xFF1F497D))
            Text(message)
            Button(onClick = { picker.launch("*/*") }) { Text("Choose APK") }

            result?.let { list ->
                val sms = list.any { it.endsWith("_SMS") }
                Text(if (sms) "HIGH RISK" else "Unverified",
                    fontSize = 28.sp,
                    color = if (sms) Color.Red else Color.DarkGray)
                Text(if (sms) "This app asks for SMS access. It could read OTPs. Do not install."
                else "No SMS permission found. This does not mean it is safe.")
                list.forEach { Text("• " + it.substringAfterLast('.')) }
            }
        }
    }
}