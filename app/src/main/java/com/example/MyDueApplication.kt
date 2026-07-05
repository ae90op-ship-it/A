package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.SubscriptionRepository

class MyDueApplication : Application() {
    val database by lazy { 
        Room.databaseBuilder(this, AppDatabase::class.java, "mydue_database")
            .fallbackToDestructiveMigration()
            .build() 
    }
    val repository by lazy { SubscriptionRepository(database.subscriptionDao()) }
}
