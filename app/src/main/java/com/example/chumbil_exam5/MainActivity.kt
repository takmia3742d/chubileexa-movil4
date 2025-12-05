package com.example.chumbil_exam5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.chumbil_exam5.ui.AppNavigation
import com.example.chumbil_exam5.ui.theme.Chumbilexam5Theme
import com.example.chumbil_exam5.viewmodel.EventViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: EventViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Chumbilexam5Theme {
                AppNavigation(viewModel)
            }
        }
    }
}