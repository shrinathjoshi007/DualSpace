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

class SetPinActivity : ComponentActivity() {

    private val viewModel: SetPinViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DualSpaceTheme {
                val err by viewModel.errorMessage.collectAsStateWithLifecycle()
                SetPinScreen(
                    errorMessage = err,
                    onSave = { pin, confirm ->
                        if (viewModel.savePin(pin, confirm)) {
                            setResult(Activity.RESULT_OK)
                            finish()
                        }
                    },
                    onBack = { finish() }
                )
            }
        }
    }
}

@Composable
fun SetPinScreen(
    errorMessage: String?,
    onSave: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.set_pin),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            if (errorMessage != null) {
                Text(text = errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                label = { Text(stringResource(R.string.enter_pin)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = confirm,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) confirm = it },
                label = { Text("Confirm PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSave(pin, confirm) },
                modifier = Modifier.fillMaxWidth(),
                enabled = pin.length >= 4 && confirm.length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent)
            ) {
                Text(stringResource(R.string.continue_button))
            }
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.cancel), color = TextSecondary)
            }
        }
    }
}
