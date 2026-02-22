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
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.presentation.ui.home.CloneListItem

class CloneListAdapter(
    private val onCloneClick: (String) -> Unit,
    private val onCloneLongClick: (String, Boolean) -> Unit
) : ListAdapter<CloneListItem, CloneListAdapter.CloneViewHolder>(CloneDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CloneViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_clone_card, parent, false)
        return CloneViewHolder(view, onCloneClick, onCloneLongClick)
    }

    override fun onBindViewHolder(holder: CloneViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CloneViewHolder(
        itemView: View,
        private val onCloneClick: (String) -> Unit,
        private val onCloneLongClick: (String, Boolean) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val imageAppIcon: ImageView = itemView.findViewById(R.id.imageAppIcon)
        private val textAppName: TextView = itemView.findViewById(R.id.textAppName)
        private val textInstanceName: TextView = itemView.findViewById(R.id.textInstanceName)
        private val textLabel: TextView = itemView.findViewById(R.id.textLabel)
        private val textStatus: TextView = itemView.findViewById(R.id.textStatus)

        fun bind(item: CloneListItem) {
            val instance = item.instance
            textAppName.text = item.appName
            textInstanceName.text = instance.instanceName
            val label = instance.label?.takeIf { it.isNotBlank() }
            if (label != null) {
                textLabel.visibility = android.view.View.VISIBLE
                textLabel.text = label
            } else {
                textLabel.visibility = android.view.View.GONE
            }
            textStatus.text = when (instance.runtimeState) {
                RuntimeState.RUNNING -> "Running"
                RuntimeState.STOPPED -> "Stopped"
                RuntimeState.CORRUPTED -> "Unavailable"
            }
            try {
                val pm = itemView.context.packageManager
                val appInfo = pm.getApplicationInfo(instance.packageName, 0)
                imageAppIcon.setImageDrawable(pm.getApplicationIcon(appInfo))
            } catch (e: Exception) {
                imageAppIcon.setImageResource(android.R.drawable.sym_def_app_icon)
            }
            itemView.setOnClickListener { onCloneClick(instance.id) }
            itemView.setOnLongClickListener {
                onCloneLongClick(instance.id, instance.isInSecretZone)
                true
            }
        }
    }

    class CloneDiffCallback : DiffUtil.ItemCallback<CloneListItem>() {
        override fun areItemsTheSame(old: CloneListItem, new: CloneListItem): Boolean {
            return old.instance.id == new.instance.id
        }

        override fun areContentsTheSame(old: CloneListItem, new: CloneListItem): Boolean {
            return old == new
        }
    }
}
