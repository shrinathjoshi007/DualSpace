package com.dualspace.app.presentation.ui.lock

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.theme.*

/**
 * Security Lock: enter PIN to proceed. On success finishes with RESULT_OK.
 * Caller (Splash) then starts Home.
 */
class LockActivity : ComponentActivity() {

    private val viewModel: LockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DualSpaceTheme {
                val errorMsg by viewModel.errorMessage.collectAsStateWithLifecycle()
                LockScreen(
                    errorMessage = errorMsg,
                    onPinSubmit = { pin ->
                        if (viewModel.verifyPin(pin)) {
                            setResult(Activity.RESULT_OK)
                            finish()
                        }
                    },
                    onCancel = {
                        finishAffinity()
                    }
                )
            }
        }
    }
}

@Composable
fun LockScreen(
    errorMessage: String?,
    onPinSubmit: (String) -> Unit,
    onCancel: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                text = stringResource(R.string.security_lock_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                label = { Text(stringResource(R.string.enter_pin)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onPinSubmit(pin) },
                modifier = Modifier.fillMaxWidth(),
                enabled = pin.length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent)
            ) {
                Text(stringResource(R.string.unlock))
            }
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel), color = TextSecondary)
            }
        }
    }
}
