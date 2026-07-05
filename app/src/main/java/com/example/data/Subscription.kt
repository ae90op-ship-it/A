package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subscriptions")
data class Subscription(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val currency: String,
    val dueDate: String, // YYYY-MM-DD
    val recurrence: String, // "أسبوعي", "شهري", "سنوي", "لمرة واحدة"
    val status: String // "مستحق", "تم الدفع", "ملغي"
)
