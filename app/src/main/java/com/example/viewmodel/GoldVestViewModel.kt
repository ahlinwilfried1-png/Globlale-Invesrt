package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DatabaseProvider
import com.example.data.model.UserEntity
import com.example.data.model.VIPPlanEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.ReferralEntity
import com.example.data.repository.GoldVestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiMessageState {
    data class Success(val message: String) : UiMessageState
    data class Error(val message: String) : UiMessageState
    object Idle : UiMessageState
}

class GoldVestViewModel(private val repository: GoldVestRepository) : ViewModel() {

    // Main streams from Room
    val userFlow: StateFlow<UserEntity?> = repository.userFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val activePlans: StateFlow<List<VIPPlanEntity>> = repository.activePlansFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allPlans: StateFlow<List<VIPPlanEntity>> = repository.allPlansFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val referrals: StateFlow<List<ReferralEntity>> = repository.referralsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Interactive message and toast state
    private val _messageState = MutableStateFlow<UiMessageState>(UiMessageState.Idle)
    val messageState = _messageState.asStateFlow()

    // Active subscreen navigation inside the main dashboard scaffold
    // Screens: 0 = LANDING/HOME, 1 = TABLEAU DE BORD (DASHBOARD), 2 = PLANS VIP, 3 = MLM PARRAINAGE, 4 = À PROPOS
    private val _currentTab = MutableStateFlow(0)
    val currentTab = _currentTab.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed default mock profile and referrals on first cold launch so UX is beautiful instantly
            repository.checkAndSeedInitialData()
        }
    }

    fun setTab(index: Int) {
        _currentTab.value = index
        clearMessage()
    }

    fun clearMessage() {
        _messageState.value = UiMessageState.Idle
    }

    // Live deposition logic via Orange / MTN / Moov / Wave
    fun handleDeposit(amount: Double, gateway: String) {
        viewModelScope.launch {
            val ok = repository.processDeposit(amount, gateway)
            if (ok) {
                _messageState.value = UiMessageState.Success(
                    "Dépôt de ${String.format("%,.0f", amount)} FCFA par $gateway effectué avec succès!"
                )
            } else {
                _messageState.value = UiMessageState.Error("Montant invalide pour le dépôt.")
            }
        }
    }

    // Live withdrawal logic with balance limit validation
    fun handleWithdrawal(amount: Double, gateway: String) {
        viewModelScope.launch {
            val result = repository.processWithdrawal(amount, gateway)
            if (result == "SUCCÈS") {
                _messageState.value = UiMessageState.Success(
                    "Demande de retrait de ${String.format("%,.0f", amount)} FCFA envoyée avec succès! " +
                    "Statut: EN ATTENTE de validation de l'opérateur local."
                )
            } else {
                _messageState.value = UiMessageState.Error(result)
            }
        }
    }

    // Purchase active VIP contract tiers
    fun handlePurchaseVip(levelNum: Int, cost: Double, dailyRate: Double, duration: Int) {
        viewModelScope.launch {
            val result = repository.purchaseVipPlan(levelNum, cost, dailyRate, duration)
            if (result == "SUCCÈS") {
                _messageState.value = UiMessageState.Success(
                    "Félicitations! Le plan VIP$levelNum a été activé. " +
                    "Gains quotidiens de ${String.format("%,.0f", dailyRate)} FCFA pendant $duration jours programmés!"
                )
            } else {
                _messageState.value = UiMessageState.Error(result)
            }
        }
    }

    // Chronological progression triggers: simulated passage of 24h
    fun handleSimulateDay() {
        viewModelScope.launch {
            val result = repository.simulateOneDay()
            _messageState.value = UiMessageState.Success(result)
        }
    }

    // Reset simulator database state safely
    fun resetSimulator() {
        viewModelScope.launch {
            repository.clearAllDataSim()
            _messageState.value = UiMessageState.Success("Le simulateur de portefeuille a été réinitialisé à zéro.")
        }
    }
}

// Custom factory to provide GoldVestViewModel
class GoldVestViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GoldVestViewModel::class.java)) {
            val repo = DatabaseProvider.getRepository(context)
            @Suppress("UNCHECKED_CAST")
            return GoldVestViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
