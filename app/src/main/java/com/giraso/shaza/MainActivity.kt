package com.giraso.shaza

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.giraso.shaza.ui.MainScreen
import com.giraso.shaza.ui.theme.ShazaTheme
import com.giraso.shaza.utils.PermissionDeniedScreen
import com.giraso.shaza.utils.PermissionManager
import com.giraso.shaza.utils.PermissionViewModel
import kotlinx.coroutines.launch
import kotlin.getValue

class MainActivity : ComponentActivity() {
    /**
     * Permissions that are required to be accepted before app start working
     * */
    private val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else {
        arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }

    private val permissionViewModel by viewModels<PermissionViewModel>()
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            permissionViewModel.onPermissionsResult(result)
            renderScreen()
        }
        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        if (!PermissionManager.hasPermissions(this, permissions)) {
            PermissionManager.requestPermissions(permissionLauncher, permissions)
        } else {
            permissionViewModel.onPermissionsResult(permissions.associateWith { true })
            renderScreen()
        }
    }

    private fun renderScreen() {
        setContent {
            val scope = rememberCoroutineScope()
            ShazaTheme {
                if (!permissionViewModel.allGranted(*permissions)) {
                    PermissionDeniedScreen(onRequestPermission = { checkAndRequestPermissions() })
                } else {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}