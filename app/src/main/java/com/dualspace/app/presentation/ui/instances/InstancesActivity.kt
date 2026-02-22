package com.dualspace.app.presentation.ui.instances

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.dualspace.app.core.util.Logger
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dualspace.app.R
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.repository.IAppRepository
import com.dualspace.app.presentation.ui.components.InstanceCard
import com.dualspace.app.presentation.ui.instances.OperationResult
import com.dualspace.app.presentation.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class InstancesActivity : ComponentActivity() {

    private val viewModel: InstancesViewModel by viewModels()

    @Inject
    lateinit var appRepository: IAppRepository

    private var resolvedPackageName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Handle deep link or intent extra (Home uses "package_name", AppSelection uses "packageName")
        resolvedPackageName = resolvePackageName(intent, savedInstanceState)
        val packageName = resolvedPackageName
        setContent {
            DualSpaceTheme {
                InstancesScreen(
                    viewModel = viewModel,
                    appRepository = appRepository,
                    packageName = packageName,
                    onBackClick = { finish() }
                )
            }
        }
        
        packageName?.let { viewModel.loadInstances(it) } ?: run {
            finish()
        }
    }
    
    private fun resolvePackageName(intent: Intent, savedInstanceState: Bundle?): String? {
        handleDeepLink(intent)?.let { return it }
        intent.getStringExtra("package_name")?.let { return it }
        intent.getStringExtra("packageName")?.let { return it }
        return savedInstanceState?.getString("package_name")
    }

    private fun handleDeepLink(intent: Intent): String? {
        if (intent.action == Intent.ACTION_VIEW) {
            val data = intent.data
            if (data != null && data.scheme == "dualspace" && data.host == "instances") {
                val pkg = data.getQueryParameter("package")
                Logger.d("InstancesActivity: Deep link received with package: $pkg")
                return pkg
            }
        }
        return null
    }

    override fun onResume() {
        super.onResume()
        resolvedPackageName?.let { viewModel.loadInstances(it) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        resolvedPackageName?.let {
            outState.putString("package_name", it)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstancesScreen(
    viewModel: InstancesViewModel,
    appRepository: IAppRepository,
    packageName: String?,
    onBackClick: () -> Unit
) {
    val instances by viewModel.instances.collectAsStateWithLifecycle()
    val operationResult by viewModel.operationResult.collectAsStateWithLifecycle()
    
    var appName by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Instance?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    LaunchedEffect(packageName) {
        packageName?.let { pkg ->
            try {
                val appInfo = appRepository.getAppInfo(pkg)
                appName = appInfo?.appName ?: pkg
            } catch (e: Exception) {
                appName = pkg
            }
        } ?: run {
            appName = context.getString(R.string.instances_title)
        }
    }
    
    LaunchedEffect(operationResult) {
        operationResult?.let { result ->
            when (result) {
                is OperationResult.Success -> {
                    snackbarHostState.showSnackbar(
                        message = result.message,
                        duration = SnackbarDuration.Short
                    )
                }
                is OperationResult.Error -> {
                    val pkg = result.openOriginalPackageName
                    val snackbarResult = snackbarHostState.showSnackbar(
                        message = result.message,
                        actionLabel = if (pkg != null) context.getString(R.string.open_original_app) else null,
                        duration = SnackbarDuration.Long
                    )
                    if (pkg != null && snackbarResult == SnackbarResult.ActionPerformed) {
                        try {
                            val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
                            if (launchIntent != null) {
                                context.startActivity(launchIntent)
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar(
                                message = "Could not open app",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                }
            }
            viewModel.clearOperationResult()
        }
    }
    
    LaunchedEffect(packageName) {
        if (packageName == null) {
            snackbarHostState.showSnackbar(
                message = "Package name not found",
                duration = SnackbarDuration.Short
            )
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            InstancesTopBar(
                appName = appName ?: stringResource(R.string.instances_title),
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .padding(paddingValues)
        ) {
            if (instances.isEmpty() && packageName != null) {
                val pkg = packageName
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No instances found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .semantics { contentDescription = "No instances found message" }
                    )
                    Button(
                        onClick = { viewModel.loadInstances(pkg) },
                        modifier = Modifier.semantics { contentDescription = "Refresh instances" }
                    ) {
                        Text("Refresh")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = instances,
                        key = { it.id }
                    ) { instance ->
                        InstanceCard(
                            instance = instance,
                            onOpenClick = { viewModel.startInstance(instance.id) },
                            onStopClick = { viewModel.stopInstance(instance.id) },
                            onDeleteClick = {
                                if (instance.runtimeState == RuntimeState.RUNNING) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = context.getString(R.string.close_app_first_to_delete),
                                            duration = SnackbarDuration.Long
                                        )
                                    }
                                } else {
                                    showDeleteDialog = instance
                                }
                            }
                        )
                    }
                }
            }
        }
    }
    
    // Delete Confirmation Dialog (only shown when instance is not running)
    showDeleteDialog?.let { instance ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = {
                Text(
                    text = stringResource(R.string.delete_clone),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.delete_instance_confirmation),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteInstance(instance.id)
                        showDeleteDialog = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.yes),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = null }
                ) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }
}

@Composable
fun InstancesTopBar(
    appName: String,
    onBackClick: () -> Unit
) {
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
                text = appName,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
