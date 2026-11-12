package com.example.caughtup.data.local.Dao
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.caughtup.data.local.entity.User
import com.example.caughtup.data.local.entity.Follow
import kotlinx.coroutines.flow.Flow

@Dao
interface FollowDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun follow(f: Follow)

    @Delete
    suspend fun unfollow(f: Follow)

    // people I follow
    @Query("SELECT u.* FROM users u JOIN follows f ON u.userId = f.followedId WHERE f.followerId = :userId")
    fun observeFollowing(userId: Int): Flow<List<User>>

    // people who follow me
    @Query("SELECT u.* FROM users u JOIN follows f ON u.userId = f.followerId WHERE f.followedId = :userId")
    fun observeFollowers(userId: Int): Flow<List<User>>

    @Query("SELECT COUNT(*) FROM follows WHERE followerId = :userId")
    fun observeFollowingCount(userId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM follows WHERE followedId = :userId")
    fun observeFollowerCount(userId: Int): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM follows WHERE followerId = :me AND followedId = :other)")
    fun observeIsFollowing(me: Int, other: Int): Flow<Boolean>
}