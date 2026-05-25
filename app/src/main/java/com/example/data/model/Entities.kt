package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int = 1, // Represents 'Me', the active logged-in premium user
    val username: String = "Investisseur VIP",
    val balance: Double = 0.0, // In FCFA
    val totalDeposited: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val activeVipLevel: Int = 0, // 0 means none, 1-5 for VIP levels
    val referralCode: String = "GOLD888",
    val invitedBy: String = "PRO_FINANCE",
    val registrationDate: Long = System.currentTimeMillis() - 15 * 24 * 60 * 60 * 1000L // 15 days ago
)

@Entity(tableName = "vip_plans")
data class VIPPlanEntity(
    @PrimaryKey(autoGenerate = true) val planId: Int = 0,
    val userId: Int = 1,
    val levelNum: Int, // 1 to 5
    val investmentAmount: Double, // in FCFA
    val dailyGain: Double, // in FCFA
    val durationDays: Int, // e.g., 30 or 45 days
    val daysRemaining: Int,
    val purchaseTimestamp: Long = System.currentTimeMillis(),
    val totalEarned: Double = 0.0,
    val isActive: Boolean = true
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val txId: Int = 0,
    val userId: Int = 1,
    val type: String, // "DÉPÔT", "RETRAIT", "GAIN VIP", "COMMISSION", "RÉINVESTISSEMENT"
    val amount: Double,
    val gatewayName: String, // "Orange Money", "MTN Money", "Moov Money", "Solde Balance"
    val referenceCode: String, // e.g. "TXN-734892"
    val status: String, // "SUCCÈS", "EN ATTENTE", "ÉCHOUÉ"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "referrals")
data class ReferralEntity(
    @PrimaryKey(autoGenerate = true) val referralId: Int = 0,
    val userId: Int = 1,
    val username: String,
    val levelNum: Int, // 1, 2, or 3
    val totalInvested: Double, // In FCFA
    val commissionsGenerated: Double, // commissions paid to the main user
    val joinedTimestamp: Long = System.currentTimeMillis()
)
