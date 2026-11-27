package com.example.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.frontend.ui.theme.SewaNadaTheme
import com.example.sewanada.data.remote.ServiceLocator
import com.example.sewanada.ui.navigation.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi ServiceLocator agar tidak terjadi UninitializedPropertyAccessException
        ServiceLocator.init(applicationContext)

        setContent {
            SewaNadaTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AppRoot()
                }
            }
        }
    }
}