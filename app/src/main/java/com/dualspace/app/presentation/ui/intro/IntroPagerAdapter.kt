package com.dualspace.app.presentation.ui.intro

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dualspace.app.R

class IntroPagerAdapter(
    private val pages: List<IntroPage>
) : RecyclerView.Adapter<IntroPagerAdapter.IntroPageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IntroPageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_intro_page, parent, false)
        return IntroPageViewHolder(view)
    }

    override fun onBindViewHolder(holder: IntroPageViewHolder, position: Int) {
        holder.bind(pages[position])
    }

    override fun getItemCount(): Int = pages.size

    class IntroPageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textTitle: TextView = itemView.findViewById(R.id.textTitle)
        private val textDescription: TextView = itemView.findViewById(R.id.textDescription)

        fun bind(page: IntroPage) {
            textTitle.text = page.title
            textDescription.text = page.description
        }
    }
}
