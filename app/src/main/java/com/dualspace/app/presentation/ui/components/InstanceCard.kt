package com.dualspace.app.presentation.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dualspace.app.R
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.presentation.ui.theme.PrimaryAccent
import com.dualspace.app.presentation.ui.theme.TextPrimary
import com.dualspace.app.presentation.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.*

/**
 * Instance Card composable for displaying instance information
 * Shows instance name, status badge, last opened timestamp, and action buttons
 */
@Composable
fun InstanceCard(
    instance: Instance,
    onOpenClick: () -> Unit,
    onStopClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = instance.instanceName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                
                StatusBadge(
                    status = instance.runtimeState,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            instance.lastOpenedAt?.let { timestamp ->
                Text(
                    text = "Last opened: ${formatTimestamp(timestamp)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            } ?: run {
                Text(
                    text = "Never opened",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .semantics { contentDescription = "Open ${instance.instanceName} instance" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryAccent
                    )
                ) {
                    Text(
                        text = stringResource(R.string.open),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                
                OutlinedButton(
                    onClick = onStopClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .semantics { contentDescription = "Stop ${instance.instanceName} instance" },
                    enabled = instance.runtimeState == RuntimeState.RUNNING
                ) {
                    Text(
                        text = stringResource(R.string.stop),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                val isDeleteEnabled = instance.runtimeState != RuntimeState.RUNNING
                val closeFirstHint = stringResource(R.string.close_app_first_to_delete)
                TextButton(
                    onClick = { if (isDeleteEnabled) onDeleteClick() },
                    enabled = isDeleteEnabled,
                    modifier = Modifier
                        .height(36.dp)
                        .semantics {
                            contentDescription = if (isDeleteEnabled) "Delete ${instance.instanceName} clone" else closeFirstHint
                        }
                ) {
                    Text(
                        text = stringResource(R.string.delete_clone),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (instance.runtimeState == RuntimeState.RUNNING) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.close_app_first_to_delete),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return dateFormat.format(Date(timestamp))
}
