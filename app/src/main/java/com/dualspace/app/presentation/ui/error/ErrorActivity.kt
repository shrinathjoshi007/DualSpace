package com.dualspace.app.presentation.ui.error

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.dualspace.app.core.util.Logger
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dualspace.app.presentation.ui.theme.DualSpaceTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ErrorActivity : ComponentActivity() {

    private val viewModel: ErrorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DualSpaceTheme {
                ErrorScreen(
                    viewModel = viewModel,
                    onFixNow = {
                        viewModel.openBatteryOptimizationSettings()
                    },
                    onIgnore = {
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun ErrorScreen(
    viewModel: ErrorViewModel,
    onFixNow: () -> Unit,
    onIgnore: () -> Unit
) {
    val errorInfo by viewModel.errorInfo.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        errorInfo?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning icon: App stopped by system",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = error.title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Text(
                        text = error.message,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 32.dp)
                    )

                    Button(
                        onClick = onFixNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .padding(bottom = 12.dp)
                            .semantics { contentDescription = "Fix battery optimization issue" }
                    ) {
                        Text("Fix Now")
                    }

                    OutlinedButton(
                        onClick = onIgnore,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .semantics { contentDescription = "Ignore and continue" }
                    ) {
                        Text("Ignore")
                    }
                }
            }
        } ?: run {
            // No error detected
            Text(
                text = "No issues detected",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}
