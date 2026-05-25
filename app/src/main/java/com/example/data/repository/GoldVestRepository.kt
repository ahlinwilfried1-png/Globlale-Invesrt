package com.example.data.repository

import com.example.data.local.GoldVestDao
import com.example.data.model.UserEntity
import com.example.data.model.VIPPlanEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.ReferralEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class GoldVestRepository(private val dao: GoldVestDao) {

    val userFlow: Flow<UserEntity?> = dao.getUserFlow(1)
    val activePlansFlow: Flow<List<VIPPlanEntity>> = dao.getActiveVipPlansFlow(1)
    val allPlansFlow: Flow<List<VIPPlanEntity>> = dao.getAllVipPlansFlow(1)
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.getAllTransactionsFlow(1)
    val referralsFlow: Flow<List<ReferralEntity>> = dao.getAllReferralsFlow(1)

    // Seed initial state if needed
    suspend fun checkAndSeedInitialData() {
        val user = dao.getUserSync(1)
        if (user == null) {
            // Seed a realistic profile
            val newUser = UserEntity(
                id = 1,
                username = "Investisseur VIP PRO",
                balance = 25000.0, // Start with some pocket FCFA
                totalDeposited = 15000.0,
                totalWithdrawn = 0.0,
                activeVipLevel = 0,
                referralCode = "GOLD888",
                invitedBy = "FINTECH_LEADER"
            )
            dao.insertOrUpdateUser(newUser)

            // Seed Referral downlines representing Levels 1, 2, 3
            val refs = listOf(
                ReferralEntity(username = "Amadou Kouba", levelNum = 1, totalInvested = 50000.0, commissionsGenerated = 7500.0), // 15%
                ReferralEntity(username = "Christelle Zadi", levelNum = 1, totalInvested = 15000.0, commissionsGenerated = 2250.0), // 15%
                ReferralEntity(username = "Fabrice Yao", levelNum = 2, totalInvested = 100000.0, commissionsGenerated = 5000.0), // 5%
                ReferralEntity(username = "Koffi Hermann", levelNum = 2, totalInvested = 50000.0, commissionsGenerated = 2500.0), // 5%
                ReferralEntity(username = "Mariam Soro", levelNum = 3, totalInvested = 300000.0, commissionsGenerated = 6000.0) // 2%
            )
            for (ref in refs) {
                dao.insertReferral(ref)
            }

            // Seed initial transactional history
            val txs = listOf(
                TransactionEntity(
                    type = "DÉPÔT",
                    amount = 15000.0,
                    gatewayName = "Orange Money",
                    referenceCode = "OM-DEP-9943",
                    status = "SUCCÈS",
                    timestamp = System.currentTimeMillis() - 48 * 60 * 60 * 1000L
                ),
                TransactionEntity(
                    type = "COMMISSION",
                    amount = 7500.0,
                    gatewayName = "Solde MLM",
                    referenceCode = "MLM-COM-1210",
                    status = "SUCCÈS",
                    timestamp = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
                ),
                TransactionEntity(
                    type = "COMMISSION",
                    amount = 2250.0,
                    gatewayName = "Solde MLM",
                    referenceCode = "MLM-COM-1211",
                    status = "SUCCÈS",
                    timestamp = System.currentTimeMillis() - 12 * 60 * 60 * 1000L
                )
            )
            for (tx in txs) {
                dao.insertTransaction(tx)
            }
        }
    }

    // Process Dépôt Mobile Money
    suspend fun processDeposit(amount: Double, gateway: String): Boolean {
        if (amount <= 0) return false
        val user = dao.getUserSync(1) ?: return false

        val txCode = "DEP-${gateway.take(2).uppercase()}-${(10000..99999).random()}"
        val transaction = TransactionEntity(
            type = "DÉPÔT",
            amount = amount,
            gatewayName = gateway,
            referenceCode = txCode,
            status = "SUCCÈS" // Immediately successful in this test/VIP demo environment
        )
        dao.insertTransaction(transaction)

        val updatedUser = user.copy(
            balance = user.balance + amount,
            totalDeposited = user.totalDeposited + amount
        )
        dao.insertOrUpdateUser(updatedUser)
        return true
    }

    // Process Retrait Mobile Money
    suspend fun processWithdrawal(amount: Double, gateway: String): String {
        if (amount <= 0) return "Montant invalide"
        val user = dao.getUserSync(1) ?: return "Utilisateur non trouvé"
        if (user.balance < amount) {
            return "Solde insuffisant (Solde actuel : ${user.balance} FCFA)"
        }

        val txCode = "RET-${gateway.take(2).uppercase()}-${(10000..99999).random()}"
        val transaction = TransactionEntity(
            type = "RETRAIT",
            amount = amount,
            gatewayName = gateway,
            referenceCode = txCode,
            status = "EN ATTENTE" // Retraits usually start in pending state for security review
        )
        dao.insertTransaction(transaction)

        val updatedUser = user.copy(
            balance = user.balance - amount,
            totalWithdrawn = user.totalWithdrawn + amount
        )
        dao.insertOrUpdateUser(updatedUser)
        return "SUCCÈS"
    }

    // Buy / Activate VIP Investment Plan
    suspend fun purchaseVipPlan(levelNum: Int, cost: Double, dailyRate: Double, duration: Int): String {
        val user = dao.getUserSync(1) ?: return "Erreur profil"
        if (user.balance < cost) {
            return "Solde insuffisant pour le plan VIP$levelNum (Requis: $cost FCFA, Solde: ${user.balance} FCFA)"
        }

        // Deduct balance and update user
        val updatedUser = user.copy(
            balance = user.balance - cost,
            activeVipLevel = maxOf(user.activeVipLevel, levelNum)
        )
        dao.insertOrUpdateUser(updatedUser)

        // Insert new VIP plan
        val plan = VIPPlanEntity(
            levelNum = levelNum,
            investmentAmount = cost,
            dailyGain = dailyRate,
            durationDays = duration,
            daysRemaining = duration
        )
        dao.insertVipPlan(plan)

        // Insert purchase transaction
        val tx = TransactionEntity(
            type = "RÉINVESTISSEMENT",
            amount = cost,
            gatewayName = "Solde Balance",
            referenceCode = "VIP-$levelNum-ACT-${(1000..9999).random()}",
            status = "SUCCÈS"
        )
        dao.insertTransaction(tx)

        return "SUCCÈS"
    }

    // Reinvest an amount (Transfer from earnings/credits)
    suspend fun processReinvestment(amount: Double): Boolean {
        if (amount <= 0) return false
        val user = dao.getUserSync(1) ?: return false
        if (user.balance < amount) return false

        // Transfer into system
        val tx = TransactionEntity(
            type = "RÉINVESTISSEMENT",
            amount = amount,
            gatewayName = "Réinvestissement Solde",
            referenceCode = "REINV-${(1000..9999).random()}",
            status = "SUCCÈS"
        )
        dao.insertTransaction(tx)
        return true
    }

    // Simulate Timeline Progression by +1 Day: Yield VIP daily earnings & random downline deposits commissions!
    suspend fun simulateOneDay(): String {
        val user = dao.getUserSync(1) ?: return "Erreur profil"
        val plans = dao.getActiveVipPlansSync()

        if (plans.isEmpty()) {
            // Still progress days anyway and trigger simulated MLM commissions to reward the user for build!
            val randomComAmount = listOf(500.0, 1000.0, 2000.0).random()
            val refererName = listOf("Amadou Kouba", "Christelle Zadi", "Fabrice Yao").random()
            val updatedUser = user.copy(balance = user.balance + randomComAmount)
            dao.insertOrUpdateUser(updatedUser)

            val tx = TransactionEntity(
                type = "COMMISSION",
                amount = randomComAmount,
                gatewayName = "Simulateur Parrainage",
                referenceCode = "MLM-SIM-${(1000..9999).random()}",
                status = "SUCCÈS"
            )
            dao.insertTransaction(tx)
            return "Pas de plan VIP actif, mais vos filleuls ont investi! Commission de $randomComAmount FCFA créditée."
        }

        var totalGainedToday = 0.0
        var plansExpired = 0

        for (plan in plans) {
            val dailyPayout = plan.dailyGain
            val newDaysRemaining = plan.daysRemaining - 1
            val newTotalEarned = plan.totalEarned + dailyPayout

            totalGainedToday += dailyPayout

            if (newDaysRemaining <= 0) {
                // Expired
                dao.updateVipPlan(plan.copy(
                    daysRemaining = 0,
                    totalEarned = newTotalEarned,
                    isActive = false
                ))
                plansExpired++
            } else {
                dao.updateVipPlan(plan.copy(
                    daysRemaining = newDaysRemaining,
                    totalEarned = newTotalEarned
                ))
            }

            // Record the daily gain transaction
            dao.insertTransaction(TransactionEntity(
                type = "GAIN VIP",
                amount = dailyPayout,
                gatewayName = "VIP ${plan.levelNum} Gains",
                referenceCode = "PAY-VIP${plan.levelNum}-${(10000..99999).random()}",
                status = "SUCCÈS"
            ))
        }

        // Also add direct downline commission (Level 1 generates random simulated 15% activity)
        val simulateMlmCommission = (0..1).random() == 1
        var commissionDetail = ""
        var mlmPayout = 0.0
        if (simulateMlmCommission) {
            val randomInvestedByFilleul = listOf(15000.0, 50000.0, 100000.0).random()
            mlmPayout = randomInvestedByFilleul * 0.15 // Level 1 is 15%
            val filerName = listOf("Amadou Kouba", "Christelle Zadi").random()

            dao.insertTransaction(TransactionEntity(
                type = "COMMISSION",
                amount = mlmPayout,
                gatewayName = "MLM Niv 1 - $filerName",
                referenceCode = "MLM-COM-${(10000..99999).random()}",
                status = "SUCCÈS"
            ))

            // Update downline table
            val refs = dao.getAllReferralsFlow(1).firstOrNull() ?: emptyList()
            val targetRef = refs.find { it.username == filerName }
            if (targetRef != null) {
                dao.insertReferral(targetRef.copy(
                    totalInvested = targetRef.totalInvested + randomInvestedByFilleul,
                    commissionsGenerated = targetRef.commissionsGenerated + mlmPayout
                ))
            }

            commissionDetail = " + Parrainage de $mlmPayout FCFA"
        }

        // Apply total gains to user
        val updatedUser = user.copy(
            balance = user.balance + totalGainedToday + mlmPayout
        )
        dao.insertOrUpdateUser(updatedUser)

        return "Simulation réussie: Gains VIP de +$totalGainedToday FCFA$commissionDetail crédités! (${plans.size} plans récoltés, $plansExpired expirés)."
    }

    suspend fun clearAllDataSim() {
        dao.clearTransactions(1)
        dao.clearReferrals(1)
        val resetUser = UserEntity(
            id = 1,
            username = "Investisseur VIP PRO",
            balance = 5000.0, // base starter
            totalDeposited = 0.0,
            totalWithdrawn = 0.0,
            activeVipLevel = 0
        )
        dao.insertOrUpdateUser(resetUser)
    }
}
