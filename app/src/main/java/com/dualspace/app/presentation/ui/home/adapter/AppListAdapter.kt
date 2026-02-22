package com.dualspace.app.presentation.ui.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.home.AppWithInstances

class AppListAdapter(
    private val onAppClick: (String) -> Unit
) : ListAdapter<AppWithInstances, AppListAdapter.AppViewHolder>(AppDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app_card, parent, false)
        return AppViewHolder(view, onAppClick)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AppViewHolder(
        itemView: View,
        private val onAppClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val imageAppIcon: ImageView = itemView.findViewById(R.id.imageAppIcon)
        private val textAppName: TextView = itemView.findViewById(R.id.textAppName)
        private val textInstanceCount: TextView = itemView.findViewById(R.id.textInstanceCount)
        private val textStatus: TextView = itemView.findViewById(R.id.textStatus)

        fun bind(app: AppWithInstances) {
            textAppName.text = app.appName
            textInstanceCount.text = "${app.instanceCount}"
            val activeCount = app.instances.count { it.runtimeState == com.dualspace.app.data.model.RuntimeState.RUNNING }
            textStatus.text = if (activeCount > 0) "$activeCount active" else "No active instances"
            
            // Load app icon
            try {
                val packageManager = itemView.context.packageManager
                val appInfo = packageManager.getApplicationInfo(app.packageName, 0)
                imageAppIcon.setImageDrawable(packageManager.getApplicationIcon(appInfo))
            } catch (e: Exception) {
                imageAppIcon.setImageResource(android.R.drawable.sym_def_app_icon)
            }
            
            itemView.setOnClickListener { onAppClick(app.packageName) }
        }
    }

    class AppDiffCallback : DiffUtil.ItemCallback<AppWithInstances>() {
        override fun areItemsTheSame(oldItem: AppWithInstances, newItem: AppWithInstances): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppWithInstances, newItem: AppWithInstances): Boolean {
            return oldItem == newItem
        }
    }
}
