package com.example.myapplication

data class Transaction(
    var id: String = "",
    var amount: Double = 0.0,
    var description: String = "",
    var category: String = "",
    var type: String = "expense",
    var date: String = "",
    var monthYear: String = "",
    var timestamp: Long = 0L
)
