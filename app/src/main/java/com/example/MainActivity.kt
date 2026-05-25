package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MlmScreen
import com.example.ui.screens.VipScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.CosmicDark
import com.example.ui.theme.HighContrastAlt
import com.example.ui.theme.SurfaceMidnight
import com.example.viewmodel.GoldVestViewModel
import com.example.viewmodel.GoldVestViewModelFactory
import com.example.viewmodel.UiMessageState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize premium view model using custom context factory
                val factory = remember { GoldVestViewModelFactory(applicationContext) }
                val vm: GoldVestViewModel = viewModel(factory = factory)

                // Reactive flows collected with lifecycle safety
                val userState by vm.userFlow.collectAsStateWithLifecycle()
                val activePlans by vm.activePlans.collectAsStateWithLifecycle()
                val transactions by vm.transactions.collectAsStateWithLifecycle()
                val referrals by vm.referrals.collectAsStateWithLifecycle()
                
                val currentTab by vm.currentTab.collectAsStateWithLifecycle()
                val msgState by vm.messageState.collectAsStateWithLifecycle()

                val snackbarHostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                // List for popup toast notifications
                LaunchedEffect(msgState) {
                    when (val state = msgState) {
                        is UiMessageState.Success -> {
                            snackbarHostState.showSnackbar(
                                message = state.message,
                                duration = SnackbarDuration.Short
                            )
                            vm.clearMessage()
                        }
                        is UiMessageState.Error -> {
                            snackbarHostState.showSnackbar(
                                message = "❌ HORS SERVICE : " + state.message,
                                duration = SnackbarDuration.Long
                            )
                            vm.clearMessage()
                        }
                        UiMessageState.Idle -> {}
                    }
                }

                var showResetConfirmation by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        LargeTopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { vm.setTab(0) }
                                ) {
                                    Text(
                                        text = "GOLD",
                                        color = PremiumGold,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        letterSpacing = 2.sp
                                    )
                                    Text(
                                        text = "VEST",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        letterSpacing = 2.sp
                                    )
                                }
                            },
                            actions = {
                                // Direct testing helper Timeline progression key!
                                Box(
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(PremiumGold, Color(0xFFFFA000))
                                            )
                                        )
                                        .clickable { vm.handleSimulateDay() }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Update,
                                            contentDescription = null,
                                            tint = CosmicDark,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "+1 Jour (Simuler)",
                                            color = CosmicDark,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                // Reset menu
                                IconButton(onClick = { showResetConfirmation = true }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = "Réinitialiser",
                                        tint = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.largeTopAppBarColors(
                                containerColor = CosmicDark,
                                titleContentColor = Color.White
                            )
                        )
                    },
                    bottomBar = {
                        Column {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 0.5.dp)
                            NavigationBar(
                                containerColor = CosmicDark.copy(alpha = 0.95f),
                                tonalElevation = 0.dp
                            ) {
                                // Tab 0: Home
                                NavigationBarItem(
                                    selected = currentTab == 0,
                                    onClick = { vm.setTab(0) },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentTab == 0) Icons.Default.Home else Icons.Default.Home,
                                            contentDescription = "Accueil"
                                        )
                                    },
                                    label = { Text("Accueil", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicDark,
                                        selectedTextColor = PremiumGold,
                                        indicatorColor = PremiumGold,
                                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                                    )
                                )

                                // Tab 1: Dashboard
                                NavigationBarItem(
                                    selected = currentTab == 1,
                                    onClick = { vm.setTab(1) },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalanceWallet,
                                            contentDescription = "Tableau"
                                        )
                                    },
                                    label = { Text("Tableau", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicDark,
                                        selectedTextColor = PremiumGold,
                                        indicatorColor = PremiumGold,
                                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                                    )
                                )

                                // Tab 2: VIP plans
                                NavigationBarItem(
                                    selected = currentTab == 2,
                                    onClick = { vm.setTab(2) },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Stars,
                                            contentDescription = "Plans VIP"
                                        )
                                    },
                                    label = { Text("Plans VIP", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicDark,
                                        selectedTextColor = PremiumGold,
                                        indicatorColor = PremiumGold,
                                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                                    )
                                )

                                // Tab 3: MLM Referrals
                                NavigationBarItem(
                                    selected = currentTab == 3,
                                    onClick = { vm.setTab(3) },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.People,
                                            contentDescription = "Parrainage"
                                        )
                                    },
                                    label = { Text("Parrainage", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicDark,
                                        selectedTextColor = PremiumGold,
                                        indicatorColor = PremiumGold,
                                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                                    )
                                )

                                // Tab 4: About
                                NavigationBarItem(
                                    selected = currentTab == 4,
                                    onClick = { vm.setTab(4) },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "À Propos"
                                        )
                                    },
                                    label = { Text("À Propos", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = CosmicDark,
                                        selectedTextColor = PremiumGold,
                                        indicatorColor = PremiumGold,
                                        unselectedIconColor = Color.White.copy(alpha = 0.4f),
                                        unselectedTextColor = Color.White.copy(alpha = 0.4f)
                                    )
                                )
                            }
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = CosmicDark
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(CosmicDark)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                slideInHorizontally { width -> width } + fadeIn() togetherWith
                                        slideOutHorizontally { width -> -width } + fadeOut()
                            },
                            label = "TabTransitions"
                        ) { pageIndex ->
                            when (pageIndex) {
                                0 -> HomeScreen(
                                    onNavigateToDashboard = { vm.setTab(1) },
                                    onNavigateToVipPlans = { vm.setTab(2) }
                                )
                                1 -> DashboardScreen(
                                    viewModel = vm,
                                    user = userState,
                                    activePlans = activePlans,
                                    transactions = transactions
                                )
                                2 -> VipScreen(
                                    viewModel = vm,
                                    user = userState,
                                    activePlans = activePlans
                                )
                                3 -> MlmScreen(
                                    user = userState,
                                    referrals = referrals
                                )
                                4 -> AboutScreen()
                            }
                        }
                    }
                }

                // Reset simulator confirmation dialog
                if (showResetConfirmation) {
                    AlertDialog(
                        onDismissRequest = { showResetConfirmation = false },
                        title = { Text(text = "⚠️ Réinitialiser le Simulateur", color = Color.White, fontWeight = FontWeight.Bold) },
                        text = {
                            Text(
                                text = "Êtes-vous sûr de vouloir vider l'historique de simulation, désactiver vos plans VIP et remettre votre solde portefeuille de départ à 5 000 FCFA ?",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    vm.resetSimulator()
                                    showResetConfirmation = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(text = "Réinitialiser", color = Color.White)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showResetConfirmation = false }) {
                                Text(text = "Annuler", color = Color.White)
                            }
                        },
                        containerColor = SurfaceMidnight,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    }
}
