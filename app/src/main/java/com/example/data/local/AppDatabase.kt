package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.UserEntity
import com.example.data.model.VIPPlanEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.ReferralEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoldVestDao {

    // --- User Profile ---
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserFlow(userId: Int = 1): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserSync(userId: Int = 1): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    // --- VIP Plans ---
    @Query("SELECT * FROM vip_plans WHERE userId = :userId AND isActive = 1 ORDER BY purchaseTimestamp DESC")
    fun getActiveVipPlansFlow(userId: Int = 1): Flow<List<VIPPlanEntity>>

    @Query("SELECT * FROM vip_plans WHERE userId = :userId ORDER BY purchaseTimestamp DESC")
    fun getAllVipPlansFlow(userId: Int = 1): Flow<List<VIPPlanEntity>>

    @Query("SELECT * FROM vip_plans WHERE isActive = 1")
    suspend fun getActiveVipPlansSync(): List<VIPPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVipPlan(plan: VIPPlanEntity)

    @Update
    suspend fun updateVipPlan(plan: VIPPlanEntity)

    // --- Transactions ---
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(userId: Int = 1): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE userId = :userId")
    suspend fun clearTransactions(userId: Int = 1)

    // --- MLM Referrals ---
    @Query("SELECT * FROM referrals WHERE userId = :userId ORDER BY joinedTimestamp DESC")
    fun getAllReferralsFlow(userId: Int = 1): Flow<List<ReferralEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferral(referral: ReferralEntity)

    @Query("DELETE FROM referrals WHERE userId = :userId")
    suspend fun clearReferrals(userId: Int = 1)
}

@Database(
    entities = [
        UserEntity::class,
        VIPPlanEntity::class,
        TransactionEntity::class,
        ReferralEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): GoldVestDao
}
