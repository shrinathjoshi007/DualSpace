package com.dualspace.app.presentation.ui.addclone

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dualspace.app.R
import com.dualspace.app.core.util.AppIcon
import com.dualspace.app.presentation.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint

const val ADD_CLONE_REQUEST = 1001

@AndroidEntryPoint
class AddCloneActivity : ComponentActivity() {

    private val viewModel: AddCloneViewModel by viewModels()

    private val paywallLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.loadApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DualSpaceTheme {
                AddCloneScreen(
                    viewModel = viewModel,
                    onBackClick = { finish() },
                    onCreateSuccess = {
                        setResult(Activity.RESULT_OK)
                        finish()
                    },
                    onUpgradeClick = {
                        paywallLauncher.launch(Intent(this, com.dualspace.app.presentation.ui.paywall.PaywallActivity::class.java))
                    }
                )
            }
        }
        viewModel.loadApps()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCloneScreen(
    viewModel: AddCloneViewModel,
    onBackClick: () -> Unit,
    onCreateSuccess: () -> Unit,
    onUpgradeClick: () -> Unit = {}
) {
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val selectedPackage by viewModel.selectedPackage.collectAsStateWithLifecycle()
    val instanceName by viewModel.instanceName.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        when (uiState) {
            is AddCloneUiState.CreateSuccess -> onCreateSuccess()
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            Surface(color = PrimaryDark, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = onBackClick) {
                        @Suppress("DEPRECATION")
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back), tint = Color.White)
                    }
                    Text(
                        text = stringResource(R.string.add_clone),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    Modifier.align(Alignment.Center),
                    color = PrimaryAccent
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(apps, key = { it.appInfo.packageName }) { item ->
                        val selected = selectedPackage == item.appInfo.packageName
                        Card(
                            onClick = {
                                if (item.canClone && item.remainingSlots > 0) {
                                    viewModel.selectApp(item.appInfo.packageName)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) CardBackground.copy(alpha = 0.7f) else CardBackground
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIcon(
                                    packageName = item.appInfo.packageName,
                                    contentDescription = item.appInfo.appName,
                                    modifier = Modifier.size(48.dp),
                                    size = 48.dp
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = item.appInfo.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (item.canClone) TextPrimary else TextSecondary
                                    )
                                    Text(
                                        text = if (item.canClone) stringResource(R.string.clones_left, item.remainingSlots) else stringResource(R.string.cannot_clone),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedPackage != null) {
                Card(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = instanceName,
                            onValueChange = { viewModel.setInstanceName(it) },
                            label = { Text(stringResource(R.string.clone_name)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.createClone() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = (uiState !is AddCloneUiState.Loading) && instanceName.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent)
                        ) {
                            if (uiState is AddCloneUiState.Loading) {
                                CircularProgressIndicator(Modifier.size(24.dp), color = Color.White)
                            } else {
                                Text(stringResource(R.string.create_clone))
                            }
                        }
                        if (uiState is AddCloneUiState.Error) {
                            val err = (uiState as AddCloneUiState.Error).error
                            val errorMessage = when (err) {
                                is AddCloneError.EmptyName -> stringResource(R.string.enter_clone_name)
                                is AddCloneError.LimitReached -> stringResource(R.string.limit_reached)
                                is AddCloneError.CreateFailed -> err.message
                            }
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text(
                                    text = errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (err is AddCloneError.LimitReached) {
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = onUpgradeClick,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent)
                                    ) {
                                        Text(stringResource(R.string.upgrade))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
