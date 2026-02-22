package com.dualspace.app.presentation.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.lock.SetPinActivity
import com.dualspace.app.presentation.ui.theme.DualSpaceTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsActivity : ComponentActivity() {

    private val viewModel: SettingsViewModel by viewModels()

    private val setPinLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        viewModel.loadSettings()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DualSpaceTheme {
                SettingsScreen(
                    viewModel = viewModel,
                    onSetPinClick = { setPinLauncher.launch(Intent(this, SetPinActivity::class.java)) }
                )
            }
        }
    }
}

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onSetPinClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        uiState?.let { state ->
            // Security Lock Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.security_lock),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Switch(
                            checked = state.isLockEnabled,
                            onCheckedChange = { viewModel.setLockEnabled(it) }
                        )
                    }
                    if (state.isLockEnabled) {
                        TextButton(onClick = onSetPinClick) {
                            Text(
                                text = stringResource(R.string.change_pin),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        TextButton(onClick = onSetPinClick) {
                            Text(
                                text = stringResource(R.string.set_pin),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // System Compatibility Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "System Compatibility",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "OEM: ${state.oemName}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Battery Optimization: ${if (state.isBatteryOptimized) "Optimized" else "Standard"}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // About & Privacy Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "About & Privacy",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Version: ${state.versionName} (${state.versionCode})",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = context.getString(R.string.privacy_disclosure),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    TextButton(onClick = {
                        context.startActivity(android.content.Intent(context, com.dualspace.app.presentation.ui.privacy.PrivacyActivity::class.java))
                    }) {
                        Text(
                            text = context.getString(R.string.privacy_policy),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } ?: run {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .semantics { contentDescription = "Loading settings" }
            )
        }
    }
}
