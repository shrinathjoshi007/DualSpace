package com.dualspace.app.presentation.ui.instancecreated

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.appselection.AppSelectionActivity
import com.dualspace.app.presentation.ui.home.HomeActivity
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class InstanceCreatedActivity : ComponentActivity() {

    private val viewModel: InstanceCreatedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_instance_created)
        val instanceId = intent.getStringExtra("instance_id") ?: ""
        findViewById<MaterialButton>(R.id.buttonOpenApp).setOnClickListener {
            viewModel.launchInstance(instanceId)
        }
        findViewById<MaterialButton>(R.id.buttonCreateAnother).setOnClickListener {
            startActivity(Intent(this, AppSelectionActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
            finish()
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collectLatest { state ->
                    when (state) {
                        is InstanceCreatedUiState.Success -> {
                            startActivity(Intent(this@InstanceCreatedActivity, HomeActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                            finish()
                        }
                        is InstanceCreatedUiState.Error -> {
                            Toast.makeText(this@InstanceCreatedActivity, state.message, Toast.LENGTH_LONG).show()
                            viewModel.resetState()
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}
