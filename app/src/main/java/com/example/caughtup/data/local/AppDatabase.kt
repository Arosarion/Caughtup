package com.example.caughtup.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.caughtup.data.local.Dao.EpisodeProgressDao
import com.example.caughtup.data.local.Dao.FavoriteDao
import com.example.caughtup.data.local.Dao.FollowDao
import com.example.caughtup.data.local.Dao.TrackedTitleDao
import com.example.caughtup.data.local.Dao.UserDao
import com.example.caughtup.data.local.entity.Follow
import com.example.caughtup.data.local.entity.TrackedTitle
import com.example.caughtup.data.local.entity.User
import com.example.caughtup.data.local.entity.EpisodeProgress
import com.example.caughtup.data.local.entity.Favorite

@Database(
    entities = [User::class, TrackedTitle::class, Follow::class, EpisodeProgress::class, Favorite::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun trackedTitleDao(): TrackedTitleDao
    abstract fun followDao(): FollowDao
    abstract fun episodeProgressDao(): EpisodeProgressDao
    abstract fun favoriteDao(): FavoriteDao
    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "caughtup.db"
                )
                    .addCallback(object : Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            db.execSQL(
                                "INSERT OR IGNORE INTO users (userId, handle, displayName) " +
                                        "VALUES (1, 'vance_marcus', 'Marcus Vance')"
                            )
                        }
                    })
                    .fallbackToDestructiveMigration(true)   // dev only
                    .build().also { instance = it }
            }
    }
}