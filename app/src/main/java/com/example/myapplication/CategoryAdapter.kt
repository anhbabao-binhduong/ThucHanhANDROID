package com.example.myapplication

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.widget.ImageViewCompat

class CategoryAdapter(
    context: Context,
    private val items: List<CategoryItem>
) : ArrayAdapter<CategoryItem>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
        createView(position, convertView, parent, R.layout.activity_category_adapter)

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
        createView(position, convertView, parent, R.layout.item_category_spinner_dropdown)

    private fun createView(
        position: Int,
        convertView: View?,
        parent: ViewGroup,
        layoutId: Int
    ): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(layoutId, parent, false)
        val icon = view.findViewById<AppCompatImageView>(R.id.imgIcon)
        val text = view.findViewById<TextView>(R.id.tvCategory)

        val item = items[position]
        icon.setImageResource(item.icon)
        ImageViewCompat.setImageTintList(icon, null) // tránh tint làm mờ icon
        text.text = item.name
        return view
    }
}
