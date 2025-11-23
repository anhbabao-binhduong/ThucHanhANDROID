package com.example.myapplication

/**
 * Data class cho intro item
 * Đại diện cho mỗi slide trong màn hình giới thiệu
 */
data class IntroItem(
    val icon: Int,              // Resource ID của icon (R.drawable.xxx)
    val title: String,          // Tiêu đề
    val description: String,    // Mô tả
    val background: Int? = null // Background image (optional, nullable)
)