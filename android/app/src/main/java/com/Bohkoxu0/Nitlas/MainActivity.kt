package com.Bohkoxu0.Nitlas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.Bohkoxu0.Nitlas.core.di.ServiceLocator
import com.Bohkoxu0.Nitlas.core.theme.AppTheme
import com.Bohkoxu0.Nitlas.presentation.app.AppRoot

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ServiceLocator.viewModelFactory(applicationContext)
        setContent {
            AppTheme {
                AppRoot()
            }
        }
    }
}
