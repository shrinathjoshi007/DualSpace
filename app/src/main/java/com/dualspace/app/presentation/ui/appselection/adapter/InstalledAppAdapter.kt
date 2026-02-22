package com.dualspace.app.presentation.ui.appselection.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dualspace.app.R
import com.dualspace.app.data.model.AppInfo
import com.dualspace.app.data.model.SupportLevel

class InstalledAppAdapter(
    private val onAppClick: (AppInfo) -> Unit
) : ListAdapter<AppInfo, InstalledAppAdapter.AppViewHolder>(AppDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_installed_app, parent, false)
        return AppViewHolder(view, onAppClick)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AppViewHolder(
        itemView: View,
        private val onAppClick: (AppInfo) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val imageAppIcon: ImageView = itemView.findViewById(R.id.imageAppIcon)
        private val textAppName: TextView = itemView.findViewById(R.id.textAppName)
        private val textSupportBadge: TextView = itemView.findViewById(R.id.textSupportBadge)

        fun bind(app: AppInfo) {
            textAppName.text = app.appName
            textSupportBadge.text = when (app.supportLevel) {
                SupportLevel.SUPPORTED -> itemView.context.getString(R.string.supported)
                SupportLevel.LIMITED -> itemView.context.getString(R.string.limited)
                SupportLevel.NOT_SUPPORTED -> itemView.context.getString(R.string.not_supported)
            }
            textSupportBadge.setBackgroundResource(
                when (app.supportLevel) {
                    SupportLevel.SUPPORTED -> R.drawable.bg_status_badge_active
                    SupportLevel.LIMITED -> R.drawable.bg_status_badge_attention
                    SupportLevel.NOT_SUPPORTED -> R.drawable.bg_status_badge_stopped
                }
            )
            
            // Load app icon
            try {
                val packageManager = itemView.context.packageManager
                val appInfo = packageManager.getApplicationInfo(app.packageName, 0)
                imageAppIcon.setImageDrawable(packageManager.getApplicationIcon(appInfo))
            } catch (e: Exception) {
                imageAppIcon.setImageResource(android.R.drawable.sym_def_app_icon)
            }
            
            itemView.setOnClickListener { onAppClick(app) }
        }
    }

    class AppDiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem == newItem
        }
    }
}
