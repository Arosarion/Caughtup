package com.example.caughtup.data.local.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.caughtup.data.local.entity.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE userId = :id")
    fun observeUser(id: Int): Flow<User?>

    @Query("SELECT * FROM users")
    fun observeAll(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE handle LIKE '%' || :q || '%' OR displayName LIKE '%' || :q || '%'")
    fun search(q: String): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(user: User)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun saveAll(users: List<User>)

    @Query("SELECT * FROM users WHERE userId = :id")
    suspend fun get(id: Int): User?

    @Query("SELECT * FROM users WHERE handle = :handle COLLATE NOCASE LIMIT 1")
    suspend fun findByHandle(handle: String): User?

    @Query("UPDATE users SET displayName = :name, handle = :handle, avatarUri = :avatar, bannerUri = :banner WHERE userId = :id")
    suspend fun updateProfile(id: Int, name: String, handle: String, avatar: String?, banner: String?)
}