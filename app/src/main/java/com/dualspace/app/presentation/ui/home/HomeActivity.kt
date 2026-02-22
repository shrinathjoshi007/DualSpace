package com.dualspace.app.presentation.ui.home

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.addclone.AddCloneActivity
import com.dualspace.app.presentation.ui.settings.SettingsActivity
import com.dualspace.app.presentation.ui.home.adapter.CloneListAdapter
import com.google.android.material.card.MaterialCardView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.Manifest
import android.content.pm.PackageManager

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var textDeviceInfo: TextView
    private lateinit var recyclerViewClones: RecyclerView
    private lateinit var cardAddDualApp: MaterialCardView
    private var cardActiveApps: View? = null
    private var cardTotalInstances: View? = null

    private val addCloneLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.handleEvent(HomeUiEvent.LoadDashboard)
            Snackbar.make(findViewById(android.R.id.content), getString(R.string.clone_created_tap_to_open), Snackbar.LENGTH_SHORT).show()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Snackbar.make(
                findViewById(android.R.id.content),
                getString(R.string.notification_permission_rationale),
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_home)
        window.decorView.post { requestNotificationPermissionIfNeeded() }
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        if (toolbar != null) {
            setSupportActionBar(toolbar)
            supportActionBar?.setDisplayShowTitleEnabled(false)
        }
        textDeviceInfo = findViewById(R.id.textDeviceInfo)
        recyclerViewClones = findViewById(R.id.recyclerViewApps)
        cardAddDualApp = findViewById(R.id.cardAddDualApp)
        cardActiveApps = findViewById(R.id.cardActiveApps)
        cardTotalInstances = findViewById(R.id.cardTotalInstances)
        recyclerViewClones.layoutManager = LinearLayoutManager(this)
        val cloneListAdapter = CloneListAdapter(
            onCloneClick = { instanceId -> viewModel.startClone(instanceId) },
            onCloneLongClick = { instanceId, isInSecretZone -> showCloneOptions(instanceId, isInSecretZone) }
        )
        recyclerViewClones.adapter = cloneListAdapter
        cardAddDualApp.setOnClickListener {
            viewModel.handleEvent(HomeUiEvent.AddDualApp)
        }
        textDeviceInfo.text = viewModel.getDeviceInfo()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.handleEvent(HomeUiEvent.LoadDashboard)
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is HomeUiState.Loading -> {
                            cardActiveApps?.findViewById<TextView>(R.id.textTitle)?.text = getString(R.string.active_apps)
                            cardActiveApps?.findViewById<TextView>(R.id.textPercentage)?.text = "…"
                            cardTotalInstances?.findViewById<TextView>(R.id.textTitle)?.text = getString(R.string.total_clones)
                            cardTotalInstances?.findViewById<TextView>(R.id.textPercentage)?.text = "…"
                            cardActiveApps?.findViewById<View>(R.id.progressBar)?.visibility = View.VISIBLE
                            cardTotalInstances?.findViewById<View>(R.id.progressBar)?.visibility = View.VISIBLE
                            cloneListAdapter.submitList(emptyList())
                        }
                        is HomeUiState.Success -> {
                            cardActiveApps?.findViewById<TextView>(R.id.textTitle)?.text = getString(R.string.active_apps)
                            cardActiveApps?.findViewById<TextView>(R.id.textPercentage)?.text = "${state.activeApps}"
                            cardTotalInstances?.findViewById<TextView>(R.id.textTitle)?.text = getString(R.string.total_clones)
                            cardTotalInstances?.findViewById<TextView>(R.id.textPercentage)?.text = "${state.totalInstances}"
                            cardActiveApps?.findViewById<View>(R.id.progressBar)?.visibility = View.GONE
                            cardTotalInstances?.findViewById<View>(R.id.progressBar)?.visibility = View.GONE
                            cloneListAdapter.submitList(state.cloneList)
                        }
                        is HomeUiState.Error -> {
                            cardActiveApps?.findViewById<View>(R.id.progressBar)?.visibility = View.GONE
                            cardTotalInstances?.findViewById<View>(R.id.progressBar)?.visibility = View.GONE
                            cloneListAdapter.submitList(emptyList())
                            Snackbar.make(
                                findViewById(android.R.id.content),
                                state.message,
                                Snackbar.LENGTH_LONG
                            ).setAction(getString(R.string.retry)) { viewModel.handleEvent(HomeUiEvent.LoadDashboard) }.show()
                        }
                    }
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiEffect.collectLatest { effect ->
                    when (effect) {
                        is HomeUiEffect.NavigateToAddClone -> {
                            addCloneLauncher.launch(Intent(this@HomeActivity, AddCloneActivity::class.java))
                        }
                        is HomeUiEffect.ShowMessage -> {
                            Snackbar.make(findViewById(android.R.id.content), effect.message, Snackbar.LENGTH_SHORT).show()
                        }
                        is HomeUiEffect.ShowLaunchFailed -> {
                            val snackbar = Snackbar.make(findViewById(android.R.id.content), effect.message, Snackbar.LENGTH_LONG)
                            effect.openOriginalPackageName?.let { pkg ->
                                snackbar.setAction(getString(R.string.open_original_app)) {
                                    try {
                                        packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
                                    } catch (_: Exception) { }
                                }
                            }
                            snackbar.show()
                        }
                        is HomeUiEffect.ShowBatteryOemWarning -> {
                            Snackbar.make(findViewById(android.R.id.content), getString(R.string.battery_oem_warning), Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    private val secretZoneLockLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            viewModel.unlockSecretZone()
            viewModel.handleEvent(HomeUiEvent.LoadDashboard)
        }
    }

    private fun showCloneOptions(instanceId: String, isInSecretZone: Boolean) {
        val secretZoneOption = if (isInSecretZone) getString(R.string.remove_from_secret_zone) else getString(R.string.add_to_secret_zone)
        val options = arrayOf(
            getString(R.string.label_work),
            getString(R.string.label_personal),
            getString(R.string.clear_label),
            secretZoneOption,
            getString(R.string.delete)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.clone_options)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> viewModel.setInstanceLabel(instanceId, getString(R.string.label_work))
                    1 -> viewModel.setInstanceLabel(instanceId, getString(R.string.label_personal))
                    2 -> viewModel.setInstanceLabel(instanceId, null)
                    3 -> viewModel.setInstanceSecretZone(instanceId, !isInSecretZone)
                    4 -> showDeleteConfirm(instanceId)
                }
            }
            .show()
    }

    private fun showDeleteConfirm(instanceId: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_clone_confirm_title)
            .setMessage(R.string.delete_clone_confirm_message)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteClone(instanceId) }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_secret_zone -> {
                secretZoneLockLauncher.launch(Intent(this, com.dualspace.app.presentation.ui.lock.LockActivity::class.java))
                true
            }
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
