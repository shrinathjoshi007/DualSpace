package com.dualspace.app.presentation.ui.appselection

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dualspace.app.R
import com.dualspace.app.core.util.AppIcon
import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.data.model.SupportLevel
import com.dualspace.app.presentation.ui.createinstance.CreateInstanceActivity
import com.dualspace.app.presentation.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AppSelectionActivity : ComponentActivity() {

    private val viewModel: AppSelectionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DualSpaceTheme {
                AppSelectionScreen(
                    viewModel = viewModel,
                    onBackClick = { finish() },
                    onCreateDualApp = { packageName ->
                        val intent = Intent(this, CreateInstanceActivity::class.java)
                        intent.putExtra("packageName", packageName)
                        startActivity(intent)
                    }
                )
            }
        }
        viewModel.loadApps()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectionScreen(
    viewModel: AppSelectionViewModel,
    onBackClick: () -> Unit,
    onCreateDualApp: (String) -> Unit
) {
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    
    var selectedApp by remember { mutableStateOf<AppInfo?>(null) }
    var showLimitedSupportDialog by remember { mutableStateOf<AppInfo?>(null) }
    val isCreateButtonEnabled = selectedApp?.supportLevel != SupportLevel.NOT_SUPPORTED
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(error) {
        error?.let {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = it,
                    duration = SnackbarDuration.Long
                )
            }
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppSelectionTopBar(onBackClick = onBackClick)
        },
        bottomBar = {
            AppSelectionBottomBar(
                enabled = isCreateButtonEnabled,
                onClick = {
                    selectedApp?.let { app ->
                        if (app.supportLevel == SupportLevel.LIMITED) {
                            showLimitedSupportDialog = app
                        } else {
                            onCreateDualApp(app.packageName)
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .semantics { contentDescription = "Loading apps" },
                    color = PrimaryAccent
                )
            } else if (error != null && apps.isEmpty()) {
                com.dualspace.app.presentation.ui.components.ErrorDisplay(
                    message = error ?: "",
                    onRetry = { viewModel.loadApps() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = apps,
                        key = { it.packageName }
                    ) { app ->
                        AppSelectionItem(
                            app = app,
                            isSelected = selectedApp?.packageName == app.packageName,
                            onClick = { selectedApp = app }
                        )
                    }
                }
            }
        }
    }
    
    showLimitedSupportDialog?.let { app ->
        AlertDialog(
            onDismissRequest = { showLimitedSupportDialog = null },
            title = { Text(stringResource(R.string.limited_support_confirmation_title)) },
            text = { Text(stringResource(R.string.limited_support_confirmation_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateDualApp(app.packageName)
                        showLimitedSupportDialog = null
                    }
                ) {
                    Text(stringResource(R.string.continue_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLimitedSupportDialog = null }) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }
}

@Composable
fun AppSelectionTopBar(onBackClick: () -> Unit) {
    Surface(
        color = PrimaryDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBackClick) {
                @Suppress("DEPRECATION")
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = Color.White
                )
            }
            Text(
                text = stringResource(R.string.app_selection_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun AppSelectionBottomBar(
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(44.dp)
                .semantics { contentDescription = "Create Dual App button" },
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryAccent,
                disabledContainerColor = Divider,
                contentColor = Color.White,
                disabledContentColor = TextSecondary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = stringResource(R.string.create_dual_app),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun AppSelectionItem(
    app: AppInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val supportLevelText = when (app.supportLevel) {
        SupportLevel.SUPPORTED -> stringResource(R.string.supported)
        SupportLevel.LIMITED -> stringResource(R.string.limited)
        SupportLevel.NOT_SUPPORTED -> stringResource(R.string.not_supported)
    }
    
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "${app.appName} app, $supportLevelText support level" },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CardBackground.copy(alpha = 0.7f) else CardBackground
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(
                packageName = app.packageName,
                contentDescription = app.appName,
                modifier = Modifier.size(48.dp),
                size = 48.dp
            )
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            SupportLevelBadge(supportLevel = app.supportLevel)
        }
    }
}

@Composable
fun SupportLevelBadge(supportLevel: SupportLevel) {
    val (backgroundColor, textRes) = when (supportLevel) {
        SupportLevel.SUPPORTED -> StatusActive to R.string.supported
        SupportLevel.LIMITED -> StatusAttention to R.string.limited
        SupportLevel.NOT_SUPPORTED -> StatusStopped to R.string.not_supported
    }
    
    Box(
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = stringResource(textRes).uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}
