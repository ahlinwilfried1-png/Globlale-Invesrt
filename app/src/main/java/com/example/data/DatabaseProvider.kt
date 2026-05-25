package com.example.data

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.repository.GoldVestRepository

object DatabaseProvider {
    @Volatile
    private var dbInstance: AppDatabase? = null
    private var repoInstance: GoldVestRepository? = null

    fun getRepository(context: Context): GoldVestRepository {
        return repoInstance ?: synchronized(this) {
            val db = dbInstance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "gold_vest_db"
            )
            .fallbackToDestructiveMigration()
            .build()
            dbInstance = db

            val repo = GoldVestRepository(db.dao())
            repoInstance = repo
            repo
        }
    }
}
