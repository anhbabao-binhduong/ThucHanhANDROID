package com.example.myapplication

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.myapplication.R

object ImageHelper {

    // Load ảnh bình thường
    fun load(view: ImageView, url: String?) {
        Glide.with(view.context)
            .load(url)
            .apply(
                RequestOptions()
                    .placeholder(R.drawable.ic_placeholder) // ảnh chờ
                    .error(R.drawable.ic_placeholder)       // ảnh lỗi
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
            )
            .into(view)
    }

    // Load ảnh avatar dạng tròn
    fun loadCircle(view: ImageView, url: String?) {
        Glide.with(view.context)
            .load(url)
            .apply(
                RequestOptions()
                    .circleCrop()
                    .placeholder(R.drawable.ic_person_48)
                    .error(R.drawable.ic_person_48)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
            )
            .into(view)
    }

    // Load ảnh có bo góc
    fun loadRounded(view: ImageView, url: String?, radiusDp: Int = 16) {
        val px = (radiusDp * view.resources.displayMetrics.density).toInt()

        Glide.with(view.context)
            .load(url)
            .apply(
                RequestOptions()
                    .transform(
                        com.bumptech.glide.load.resource.bitmap.RoundedCorners(px)
                    )
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
            )
            .into(view)
    }
}
