package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class IntroAdapter(private val introItems: List<IntroItem>) :
    RecyclerView.Adapter<IntroAdapter.IntroViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IntroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_intro_slide, parent, false)
        return IntroViewHolder(view)
    }

    override fun onBindViewHolder(holder: IntroViewHolder, position: Int) {
        holder.bind(introItems[position])
    }

    override fun getItemCount(): Int = introItems.size

    inner class IntroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivBackground: ImageView? = itemView.findViewById(R.id.ivBackground)
        private val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)

        fun bind(item: IntroItem) {
            // Set background image nếu có
            ivBackground?.let { bg ->
                item.background?.let { bgRes ->
                    bg.setImageResource(bgRes)
                    bg.visibility = View.VISIBLE
                }
            }

            // Set icon, title, description
            ivIcon.setImageResource(item.icon)
            tvTitle.text = item.title
            tvDescription.text = item.description
        }
    }
}