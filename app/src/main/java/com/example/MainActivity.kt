package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.StorePersistence
import com.example.ui.StoreScreen
import com.example.ui.theme.InconvenienceStoreTheme
import com.example.viewmodel.StoreViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val persistence = StorePersistence(applicationContext)
        setContent {
            InconvenienceStoreTheme {
                val storeViewModel: StoreViewModel = viewModel(
                    factory = StoreViewModel.Factory(persistence)
                )
                StoreScreen(viewModel = storeViewModel)
            }
        }
    }
}
