package com.dualspace.app.presentation.ui.createinstance

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.instancecreated.InstanceCreatedActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.switchmaterial.SwitchMaterial
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CreateInstanceActivity : ComponentActivity() {

    private val viewModel: CreateInstanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_create_instance)
        val packageName = intent.getStringExtra("packageName") ?: ""
        val editName = findViewById<TextInputEditText>(R.id.editTextInstanceName)
        val switchNotifications = findViewById<SwitchMaterial>(R.id.switchNotifications)
        val switchBackground = findViewById<SwitchMaterial>(R.id.switchBackground)
        val buttonCreate = findViewById<MaterialButton>(R.id.buttonCreateInstance)
        buttonCreate.setOnClickListener {
            val name = editName.text?.toString()?.trim() ?: ""
            if (name.isNotEmpty() && packageName.isNotEmpty()) {
                viewModel.createInstance(
                    packageName = packageName,
                    instanceName = name,
                    allowNotifications = switchNotifications.isChecked,
                    keepInBackground = switchBackground.isChecked
                )
            } else {
                Toast.makeText(this, "Enter instance name", Toast.LENGTH_SHORT).show()
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collectLatest { state ->
                    when (state) {
                        is CreateInstanceUiState.Loading -> buttonCreate.isEnabled = false
                        is CreateInstanceUiState.Success -> {
                            buttonCreate.isEnabled = true
                            val i = Intent(this@CreateInstanceActivity, InstanceCreatedActivity::class.java)
                            i.putExtra("instance_id", state.instanceId)
                            startActivity(i)
                            finish()
                        }
                        is CreateInstanceUiState.Error -> {
                            buttonCreate.isEnabled = true
                            Toast.makeText(this@CreateInstanceActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                        else -> buttonCreate.isEnabled = true
                    }
                }
            }
        }
    }
}
