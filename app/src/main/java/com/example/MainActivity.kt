package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import com.example.ui.SomatrixApp
import com.example.ui.SomatrixViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: SomatrixViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SomatrixApp(vm = viewModel)
        }
    }
}
