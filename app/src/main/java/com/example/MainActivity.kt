package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.P21NavHost
import com.example.ui.theme.P21LabelerTheme
import com.example.viewmodel.LabelPrinterViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            P21LabelerTheme {
                val viewModel: LabelPrinterViewModel = viewModel(
                    factory = LabelPrinterViewModel.Factory(application)
                )
                P21NavHost(viewModel = viewModel)
            }
        }
    }
}
