package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserEntity
import com.example.data.model.VIPPlanEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.FintechButton
import com.example.ui.components.FintechGraph
import com.example.ui.components.GlowCard
import com.example.ui.theme.*
import com.example.viewmodel.GoldVestViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: GoldVestViewModel,
    user: UserEntity?,
    activePlans: List<VIPPlanEntity>,
    transactions: List<TransactionEntity>
) {
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. PREMIUM BALANCE BOX
        item {
            PremiumBalanceBox(
                user = user,
                activePlans = activePlans,
                onDepositClick = { showDepositDialog = true },
                onWithdrawClick = { showWithdrawDialog = true }
            )
        }

        // 2. MAIN STATS METRICS ROW
        item {
            StatsMetricsRow(user = user, activePlans = activePlans)
        }

        // 3. FINANCIAL CHARTS TREND (LIVE AND SIMULATED)
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📈 Courbe de Rendement (Intérêts cumulés)",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ProfitGreen.copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "Temps Réel", color = ProfitGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Compile data points for graph
                val graphPoints = remember(transactions) {
                    val gainTxs = transactions.filter { it.type == "GAIN VIP" || it.type == "COMMISSION" }.reversed()
                    if (gainTxs.isEmpty()) {
                        // Demo growth curve if empty
                        listOf(5000.0, 9500.0, 15000.0, 19000.0, 31000.0, 48000.0, 62000.0)
                    } else {
                        var cumulative = 0.0
                        val points = mutableListOf<Double>()
                        gainTxs.forEach {
                            cumulative += it.amount
                            points.add(cumulative)
                        }
                        // Pad standard elements for visual layout
                        if (points.size == 1) points.add(0, 0.0)
                        points.toList()
                    }
                }

                FintechGraph(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    data = graphPoints
                )
            }
        }

        // 4. TRANSACTION LEDGER TITLE
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧾 Historique des Flux Financiers",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${transactions.size} opérations",
                    color = LowContrastWhite,
                    fontSize = 12.sp
                )
            }
        }

        // 5. TRANSACTIONS LIST
        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceMidnight.copy(alpha = 0.4f))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = null, tint = LowContrastWhite, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Aucune transaction enregistrée", color = LowContrastWhite, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(transactions) { tx ->
                TransactionRowItem(tx = tx)
            }
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }

    // --- DEPOSIT SHEET DIALOG ---
    if (showDepositDialog) {
        var depositAmount by remember { mutableStateOf("") }
        var selectedGateway by remember { mutableStateOf("Orange Money") }
        val gateways = listOf("Orange Money", "MTN Money", "Moov Money", "Wave")

        AlertDialog(
            onDismissRequest = { showDepositDialog = false },
            title = {
                Text(text = "📥 Approvisionner le Portefeuille", color = PremiumGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column {
                    Text(
                        text = "Veuillez saisir le montant et sélectionner votre passerelle Mobile Money locale. Le solde sera instantanément mis à niveau.",
                        color = LowContrastWhite,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = depositAmount,
                        onValueChange = { if (it.all { char -> char.isDigit() }) depositAmount = it },
                        label = { Text("Montant (FCFA)", color = Color.White.copy(alpha = 0.5f)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PremiumGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = PremiumGold,
                            unfocusedLabelColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Méthode de Paiement :", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    gateways.forEach { gateway ->
                        val isSelected = selectedGateway == gateway
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PremiumGold.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { selectedGateway = gateway }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedGateway = gateway },
                                colors = RadioButtonDefaults.colors(selectedColor = PremiumGold, unselectedColor = Color.White.copy(alpha = 0.4f))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = gateway, color = if (isSelected) PremiumGold else Color.White, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                FintechButton(
                    text = "Déposer maintenant",
                    onClick = {
                        val amount = depositAmount.toDoubleOrNull() ?: 0.0
                        if (amount >= 500.0) {
                            viewModel.handleDeposit(amount, selectedGateway)
                            showDepositDialog = false
                        }
                    },
                    enabled = (depositAmount.toDoubleOrNull() ?: 0.0) >= 500.0,
                    modifier = Modifier.width(160.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { showDepositDialog = false }) {
                    Text(text = "Annuler", color = Color.White)
                }
            },
            containerColor = SurfaceMidnight,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // --- WITHDRAW SHEET DIALOG ---
    if (showWithdrawDialog) {
        var withdrawAmount by remember { mutableStateOf("") }
        var withdrawPhone by remember { mutableStateOf("") }
        var selectedGateway by remember { mutableStateOf("Orange Money") }
        val gateways = listOf("Orange Money", "MTN Money", "Moov Money", "Wave")

        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = {
                Text(text = "📤 Demander un Retrait Cache", color = LossRed, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column {
                    Text(
                        text = "Veuillez saisir le montant à retirer de votre balance et le numéro Mobile Money bénéficiaire.",
                        color = LowContrastWhite,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = withdrawAmount,
                        onValueChange = { if (it.all { char -> char.isDigit() }) withdrawAmount = it },
                        label = { Text("Montant (FCFA)", color = Color.White.copy(alpha = 0.5f)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LossRed,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = LossRed,
                            unfocusedLabelColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = withdrawPhone,
                        onValueChange = { withdrawPhone = it },
                        label = { Text("Numéro Mobile Money (+225 ... / +229 ...)", color = Color.White.copy(alpha = 0.5f)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LossRed,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedLabelColor = LossRed,
                            unfocusedLabelColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Méthode de Retrait :", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    gateways.forEach { gateway ->
                        val isSelected = selectedGateway == gateway
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) LossRed.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { selectedGateway = gateway }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedGateway = gateway },
                                colors = RadioButtonDefaults.colors(selectedColor = LossRed, unselectedColor = Color.White.copy(alpha = 0.4f))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = gateway, color = if (isSelected) LossRed else Color.White, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                FintechButton(
                    text = "Demander Retrait",
                    onClick = {
                        val amount = withdrawAmount.toDoubleOrNull() ?: 0.0
                        if (amount > 0 && withdrawPhone.isNotBlank()) {
                            viewModel.handleWithdrawal(amount, "$selectedGateway ($withdrawPhone)")
                            showWithdrawDialog = false
                        }
                    },
                    enabled = (withdrawAmount.toDoubleOrNull() ?: 0.0) >= 100.0 && withdrawPhone.isNotBlank(),
                    isSecondary = true, // Retrait is styled with a subtle secondary frosted border style
                    modifier = Modifier.width(160.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) {
                    Text(text = "Annuler", color = Color.White)
                }
            },
            containerColor = SurfaceMidnight,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun PremiumBalanceBox(
    user: UserEntity?,
    activePlans: List<VIPPlanEntity>,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit
) {
    val totalDailyRate = activePlans.sumOf { it.dailyGain }

    GlowCard(
        borderBrush = Brush.horizontalGradient(listOf(BorderGold, BorderCyber))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "SOLDE DU PORTEFEUILLE", color = LowContrastWhite, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${String.format("%,.0f", user?.balance ?: 0.0)} FCFA",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PremiumGold.copy(alpha = 0.15f))
                        .border(1.dp, PremiumGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "VIP ${user?.activeVipLevel ?: 0} 👑",
                        color = PremiumGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Stats items inner row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CosmicDark.copy(alpha = 0.4f))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Gains Quotidiens Actifs", color = LowContrastWhite, fontSize = 11.sp)
                    Text(
                        text = "+${String.format("%,.0f", totalDailyRate)} FCFA / Jour",
                        color = ProfitGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Plans Actifs", color = LowContrastWhite, fontSize = 11.sp)
                    Text(
                        text = "${activePlans.size} Contrats",
                        color = HighContrastAlt,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action Buttons deposit / withdraw
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FintechButton(
                    text = "📥 RECHARGE",
                    onClick = onDepositClick,
                    modifier = Modifier.weight(1f)
                )
                FintechButton(
                    text = "📤 RETRAIT CACH",
                    onClick = onWithdrawClick,
                    isSecondary = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun StatsMetricsRow(
    user: UserEntity?,
    activePlans: List<VIPPlanEntity>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Deposited
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceMidnight.copy(alpha = 0.6f))
                .border(0.5.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(text = "Dépôts Totaux", color = LowContrastWhite, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${String.format("%,.0f", user?.totalDeposited ?: 0.0)} FCFA",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Withdrawn
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceMidnight.copy(alpha = 0.6f))
                .border(0.5.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(text = "Retraits Effectués", color = LowContrastWhite, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${String.format("%,.0f", user?.totalWithdrawn ?: 0.0)} FCFA",
                color = LowContrastWhite.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TransactionRowItem(tx: TransactionEntity) {
    val isPositive = tx.type == "DÉPÔT" || tx.type == "GAIN VIP" || tx.type == "COMMISSION"
    val amountPrefix = if (tx.type == "RÉINVESTISSEMENT" || tx.type == "RETRAIT") "-" else "+"
    val txColor = if (tx.type == "RETRAIT") {
        LossRed
    } else if (tx.type == "RÉINVESTISSEMENT") {
        Color.White
    } else if (tx.type == "COMMISSION") {
        HighContrastAlt
    } else if (tx.type == "GAIN VIP") {
        PremiumGold
    } else {
        ProfitGreen
    }

    val icon: ImageVector = when (tx.type) {
        "DÉPÔT" -> Icons.Default.ArrowUpward
        "RETRAIT" -> Icons.Default.ArrowDownward
        "GAIN VIP" -> Icons.Default.Star
        "COMMISSION" -> Icons.Default.People
        else -> Icons.Default.Cached // Réinvestissement
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceMidnight.copy(alpha = 0.4f))
            .border(0.5.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(0.7f)) {
            // Icon backdrop circle
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(txColor.copy(alpha = 0.12f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = txColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = when (tx.type) {
                        "DÉPÔT" -> "Dépôt ${tx.gatewayName}"
                        "RETRAIT" -> "Retrait ${tx.gatewayName}"
                        "GAIN VIP" -> "Gains journaliers VIP ${tx.gatewayName}"
                        "COMMISSION" -> "Com parrainage ${tx.gatewayName}"
                        else -> "Réinvestissement VIP ${tx.gatewayName}"
                    },
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = SimpleDateFormat("dd MMM, HH:mm", Locale.FRENCH).format(Date(tx.timestamp)),
                    color = LowContrastWhite,
                    fontSize = 11.sp
                )
            }
        }

        // Amount & Status Column
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(0.3f)) {
            Text(
                text = "$amountPrefix${String.format("%,.0f", tx.amount)} F",
                color = txColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (tx.status == "SUCCÈS") ProfitGreen.copy(alpha = 0.12f)
                        else AccentOrange.copy(alpha = 0.12f)
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = tx.status,
                    color = if (tx.status == "SUCCÈS") ProfitGreen else AccentOrange,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
