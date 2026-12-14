package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MakeAgendaApp
import com.example.ui.MakeAgendaViewModel
import com.example.ui.theme.MakeAgendaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MakeAgendaTheme {
                val vm: MakeAgendaViewModel = viewModel()
                MakeAgendaApp(viewModel = vm)
            }
        }
    }
}
