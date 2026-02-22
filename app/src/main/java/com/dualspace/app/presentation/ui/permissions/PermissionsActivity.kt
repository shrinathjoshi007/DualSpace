package com.dualspace.app.presentation.ui.permissions

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dualspace.app.core.util.PermissionHelper
import com.dualspace.app.presentation.ui.home.HomeActivity
import com.dualspace.app.presentation.ui.theme.DualSpaceTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PermissionsActivity : ComponentActivity() {

    @Inject
    lateinit var permissionHelper: PermissionHelper

    private val viewModel: PermissionsViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.onPermissionGranted()
        navigateToHome()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Optional: only request notification. Never block; hasAllRequiredPermissions() is always true.
        if (permissionHelper.hasNotificationPermission()) {
            viewModel.onPermissionGranted()
            navigateToHome()
            return
        }

        setContent {
            DualSpaceTheme {
                PermissionsScreen(
                    viewModel = viewModel,
                    onGrantPermissions = { requestPermissions() }
                )
            }
        }
    }

    private fun requestPermissions() {
        requestNotificationPermission()
    }

    private fun requestNotificationPermission() {
        if (!permissionHelper.hasNotificationPermission()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onPermissionGranted()
                navigateToHome()
            }
        } else {
            viewModel.onPermissionGranted()
            navigateToHome()
        }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}

@Composable
fun PermissionsScreen(
    viewModel: PermissionsViewModel,
    onGrantPermissions: () -> Unit
) {
    val permissions by viewModel.permissions.collectAsState()
    val allGranted by viewModel.allPermissionsGranted.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Grant Permissions",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            permissions.forEach { permission ->
                PermissionCard(
                    permission = permission,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }

        Button(
            onClick = onGrantPermissions,
            enabled = !allGranted,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .semantics { contentDescription = "Grant required permissions" }
        ) {
            Text("Grant Permissions")
        }
    }
}

@Composable
fun PermissionCard(
    permission: PermissionItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = permission.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = permission.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                imageVector = if (permission.isGranted) {
                    Icons.Default.CheckCircle
                } else {
                    Icons.Default.Info
                },
                contentDescription = if (permission.isGranted) {
                    "${permission.title} permission granted"
                } else {
                    "${permission.title} permission not granted"
                },
                tint = if (permission.isGranted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                }
            )
        }
    }
}
