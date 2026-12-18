package com.paperscreen.android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.paperscreen.android.ui.PaperScreenApp
import com.paperscreen.android.ui.state.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    private val requestCalendarPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onPermissionChanged(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.onPermissionChanged(hasReadCalendarPermission())

        setContent {
            PaperScreenApp(
                viewModel = viewModel,
                onRequestPermission = {
                    requestCalendarPermission.launch(Manifest.permission.READ_CALENDAR)
                },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onPermissionChanged(hasReadCalendarPermission())
    }

    private fun hasReadCalendarPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_CALENDAR,
        ) == PackageManager.PERMISSION_GRANTED
}
