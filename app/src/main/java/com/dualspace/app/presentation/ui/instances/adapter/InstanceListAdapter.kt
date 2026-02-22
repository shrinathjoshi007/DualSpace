package com.dualspace.app.presentation.ui.instances.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dualspace.app.R
import com.dualspace.app.data.model.Instance
import com.dualspace.app.data.model.RuntimeState
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Locale

class InstanceListAdapter(
    private val onOpenClick: (Instance) -> Unit,
    private val onStopClick: (Instance) -> Unit,
    private val onDeleteClick: (Instance) -> Unit
) : ListAdapter<Instance, InstanceListAdapter.InstanceViewHolder>(InstanceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InstanceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_instance_card, parent, false)
        return InstanceViewHolder(view, onOpenClick, onStopClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: InstanceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class InstanceViewHolder(
        itemView: View,
        private val onOpenClick: (Instance) -> Unit,
        private val onStopClick: (Instance) -> Unit,
        private val onDeleteClick: (Instance) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val textInstanceName: TextView = itemView.findViewById(R.id.textInstanceName)
        private val textStatus: TextView = itemView.findViewById(R.id.textStatus)
        private val textLastOpened: TextView = itemView.findViewById(R.id.textLastOpened)
        private val buttonOpen: MaterialButton = itemView.findViewById(R.id.buttonOpen)
        private val buttonStop: MaterialButton = itemView.findViewById(R.id.buttonStop)
        private val buttonDelete: TextView = itemView.findViewById(R.id.buttonDelete)

        fun bind(instance: Instance) {
            textInstanceName.text = instance.instanceName
            textStatus.text = instance.runtimeState.name
            textStatus.setBackgroundResource(
                when (instance.runtimeState) {
                    RuntimeState.RUNNING -> R.drawable.bg_status_badge_active
                    RuntimeState.STOPPED -> R.drawable.bg_status_badge_stopped
                    RuntimeState.CORRUPTED -> R.drawable.bg_status_badge_attention
                }
            )
            instance.lastOpenedAt?.let {
                val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                textLastOpened.text = itemView.context.getString(R.string.last_opened, dateFormat.format(it))
            } ?: run {
                textLastOpened.text = "Never opened"
            }
            buttonOpen.setOnClickListener { onOpenClick(instance) }
            buttonStop.setOnClickListener { onStopClick(instance) }
            buttonDelete.setOnClickListener { onDeleteClick(instance) }
        }
    }

    class InstanceDiffCallback : DiffUtil.ItemCallback<Instance>() {
        override fun areItemsTheSame(oldItem: Instance, newItem: Instance): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Instance, newItem: Instance): Boolean {
            return oldItem == newItem
        }
    }
}
