package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfile)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY isPrimary DESC, createdAt DESC")
    fun observeAll(): Flow<List<Goal>>

    @Query("SELECT * FROM goals ORDER BY isPrimary DESC, createdAt DESC")
    suspend fun getAllOnce(): List<Goal>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: Goal): Long

    @Update
    suspend fun update(goal: Goal)

    @Query("UPDATE goals SET isPrimary = 0")
    suspend fun clearPrimary()

    @Query("UPDATE goals SET isPrimary = 1 WHERE id = :id")
    suspend fun setPrimary(id: Long)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM goals")
    suspend fun deleteAll()
}

@Dao
interface DepositDao {
    @Query("SELECT * FROM deposits ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<SavingsDeposit>>

    @Query("SELECT * FROM deposits ORDER BY dateEpochDay DESC, createdAt DESC")
    suspend fun getAllOnce(): List<SavingsDeposit>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deposit: SavingsDeposit): Long

    @Update
    suspend fun update(deposit: SavingsDeposit)

    @Query("DELETE FROM deposits WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE deposits SET goalId = NULL WHERE goalId = :goalId")
    suspend fun detachFromGoal(goalId: Long)

    @Query("DELETE FROM deposits")
    suspend fun deleteAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TaskItem>>

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<TaskItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskItem): Long

    @Update
    suspend fun update(task: TaskItem)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE tasks SET goalId = NULL WHERE goalId = :goalId")
    suspend fun detachFromGoal(goalId: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}

@Dao
interface IncomeSourceDao {
    @Query("SELECT * FROM income_sources ORDER BY estimatedMonthlyAmount DESC, createdAt DESC")
    fun observeAll(): Flow<List<IncomeSource>>

    @Query("SELECT * FROM income_sources ORDER BY estimatedMonthlyAmount DESC, createdAt DESC")
    suspend fun getAllOnce(): List<IncomeSource>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(source: IncomeSource): Long

    @Update
    suspend fun update(source: IncomeSource)

    @Query("DELETE FROM income_sources WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM income_sources")
    suspend fun deleteAll()
}

@Database(
    entities = [UserProfile::class, Goal::class, SavingsDeposit::class, TaskItem::class, IncomeSource::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun goalDao(): GoalDao
    abstract fun depositDao(): DepositDao
    abstract fun taskDao(): TaskDao
    abstract fun incomeSourceDao(): IncomeSourceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cap_objectifs.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
