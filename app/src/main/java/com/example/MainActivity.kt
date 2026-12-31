package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.data.CampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.theme.CampusFitTheme
import com.example.ui.theme.OffWhiteBackground
import com.example.viewmodel.CampusFitViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CampusFitViewModel by viewModels {
        CampusFitViewModel.factory(CampusFitRepository(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                OffWhiteBackground.toArgb(),
                OffWhiteBackground.toArgb(),
            ),
            navigationBarStyle = SystemBarStyle.light(
                OffWhiteBackground.toArgb(),
                OffWhiteBackground.toArgb(),
            ),
        )

        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshDate()
                }
            },
        )

        setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = viewModel)
            }
        }
    }
}
