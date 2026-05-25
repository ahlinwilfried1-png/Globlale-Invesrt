package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserEntity
import com.example.data.model.VIPPlanEntity
import com.example.ui.components.FintechButton
import com.example.ui.components.GlowCard
import com.example.ui.components.GoldVipCard
import com.example.ui.components.VipCalculator
import com.example.ui.theme.*
import com.example.viewmodel.GoldVestViewModel

data class VipTierSpec(
    val levelNum: Int,
    val name: String,
    val cost: Double,
    val dailyGain: Double,
    val duration: Int,
    val badge: String,
    val accentColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VipScreen(
    viewModel: GoldVestViewModel,
    user: UserEntity?,
    activePlans: List<VIPPlanEntity>
) {
    val vipSpecs = remember {
        listOf(
            VipTierSpec(1, "VIP Bronze", 5000.0, 1000.0, 30, "🥉", Color(0xFFCD7F32)),
            VipTierSpec(2, "VIP Argent", 15000.0, 3500.0, 30, "🥈", Color(0xFFC0C0C0)),
            VipTierSpec(3, "VIP Or Premium", 50000.0, 12000.0, 45, "👑", PremiumGold),
            VipTierSpec(4, "VIP Platine", 100000.0, 25000.0, 45, "💎", HighContrastAlt),
            VipTierSpec(5, "VIP Diamant Elite", 300000.0, 8000.0 * 10, 45, "🌟", ProfitGreen) // 80,000 FCFA daily gain!
        )
    }

    var selectedSpecForCalculator by remember { mutableStateOf<VipTierSpec>(vipSpecs[2]) }
    var planToPurchase by remember { mutableStateOf<VipTierSpec?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // App User Pocket status info
        item {
            TotalSoldeIndicator(user = user)
        }

        // Title
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "👑 PLANS D'INVESTISSEMENT VIP",
                    color = PremiumGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choisissez votre niveau de rentabilité et commencez à encaisser",
                    color = LowContrastWhite,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Interactive interactive calculator section
        item {
            VipCalculator(
                planName = selectedSpecForCalculator.name,
                cost = selectedSpecForCalculator.cost,
                dailyGain = selectedSpecForCalculator.dailyGain,
                duration = selectedSpecForCalculator.duration
            )
        }

        // List of Cards
        item {
            Text(
                text = "⚡ Contrats VIP Disponibles",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(vipSpecs) { spec ->
            val userActivePlanForLevel = activePlans.find { it.levelNum == spec.levelNum }

            VipCardItem(
                spec = spec,
                userHasIt = userActivePlanForLevel != null,
                activePlan = userActivePlanForLevel,
                onSelectToEstimate = { selectedSpecForCalculator = spec },
                onInvestClick = { planToPurchase = spec }
            )
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }

    // Purchase Dialog Confirmation Form
    if (planToPurchase != null) {
        val targetSpec = planToPurchase!!
        AlertDialog(
            onDismissRequest = { planToPurchase = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "👑 Confirmer l'activation VIP${targetSpec.levelNum}", color = PremiumGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Voulez-vous activer le plan ${targetSpec.name} pour un coût de ${String.format("%,.0f", targetSpec.cost)} FCFA ?",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Détails du rendement : \n" +
                                "• Gain Quotidien : +${String.format("%,.0f", targetSpec.dailyGain)} FCFA / jour\n" +
                                "• Durée du Contrat : ${targetSpec.duration} jours\n" +
                                "• Revenu net cumulé : ${String.format("%,.0f", targetSpec.dailyGain * targetSpec.duration)} FCFA",
                        color = LowContrastWhite,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (user != null && user.balance < targetSpec.cost) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(LossRed.copy(alpha = 0.15f))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Solde insuffisant! Votre solde est de ${String.format("%,.0f", user.balance)} FCFA. Veuillez effectuer un dépôt au préalable dans le Tableau de Bord.",
                                color = LossRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (user != null) {
                        Text(
                            text = "Solde Restant Estimé : ${String.format("%,.0f", user.balance - targetSpec.cost)} FCFA",
                            color = ProfitGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                FintechButton(
                    text = "Confirmer",
                    onClick = {
                        viewModel.handlePurchaseVip(
                            levelNum = targetSpec.levelNum,
                            cost = targetSpec.cost,
                            dailyRate = targetSpec.dailyGain,
                            duration = targetSpec.duration
                        )
                        planToPurchase = null
                    },
                    enabled = user != null && user.balance >= targetSpec.cost,
                    modifier = Modifier.width(110.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { planToPurchase = null }) {
                    Text(text = "Annuler", color = Color.White)
                }
            },
            containerColor = SurfaceMidnight,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun TotalSoldeIndicator(user: UserEntity?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceMidnight)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PremiumGold.copy(alpha = 0.12f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Stars,
                    contentDescription = null,
                    tint = PremiumGold,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = "Votre Solde Disponible", color = LowContrastWhite, fontSize = 11.sp)
                Text(
                    text = "${String.format("%,.0f", user?.balance ?: 0.0)} FCFA",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(HighContrastAlt.copy(alpha = 0.1f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Niveau ${user?.activeVipLevel ?: 0}",
                color = HighContrastAlt,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VipCardItem(
    spec: VipTierSpec,
    userHasIt: Boolean,
    activePlan: VIPPlanEntity?,
    onSelectToEstimate: () -> Unit,
    onInvestClick: () -> Unit
) {
    val isGoldTier = spec.levelNum >= 3
    val containerModifier = Modifier.fillMaxWidth()

    val cardContent: @Composable ColumnScope.() -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(spec.accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = spec.badge, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = spec.name,
                        color = if (isGoldTier) PremiumGold else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Contrat : ${spec.duration} Jours",
                        color = LowContrastWhite,
                        fontSize = 11.sp
                    )
                }
            }

            // High emphasis tag
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(spec.accentColor.copy(alpha = 0.15f))
                    .border(0.5.dp, spec.accentColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "ROI ${((spec.dailyGain * spec.duration / spec.cost) * 100).toInt()}%",
                    color = spec.accentColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Numbers grid
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Investissement", color = LowContrastWhite, fontSize = 11.sp)
                Text(
                    text = "${String.format("%,.0f", spec.cost)} FCFA",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Gain par Jour", color = LowContrastWhite, fontSize = 11.sp)
                Text(
                    text = "+${String.format("%,.0f", spec.dailyGain)} FCFA",
                    color = ProfitGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(text = "Revenu Cumulé", color = LowContrastWhite, fontSize = 11.sp)
                Text(
                    text = "${String.format("%,.0f", spec.dailyGain * spec.duration)} FCFA",
                    color = PremiumGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Live Active ownership details
        if (userHasIt && activePlan != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(10.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⏳ Votre contrat : ${activePlan.daysRemaining}/${activePlan.durationDays} L restant",
                        color = HighContrastAlt,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Récolté: ${String.format("%,.0f", activePlan.totalEarned)} FCFA",
                        color = ProfitGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))

                val progress = activePlan.daysRemaining.toFloat() / activePlan.durationDays.toFloat()
                LinearProgressIndicator(
                    progress = progress,
                    trackColor = Color.White.copy(alpha = 0.1f),
                    color = HighContrastAlt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FintechButton(
                text = "Simuler Gains",
                onClick = onSelectToEstimate,
                isSecondary = true,
                modifier = Modifier.weight(0.9f)
            )

            FintechButton(
                text = if (userHasIt) "Souscrire à Nouveau" else "Activer VIP",
                onClick = onInvestClick,
                isGold = true,
                modifier = Modifier.weight(1.1f)
            )
        }
    }

    if (isGoldTier) {
        GoldVipCard(modifier = containerModifier, content = cardContent)
    } else {
        GlowCard(
            modifier = containerModifier,
            borderBrush = Brush.linearGradient(listOf(BorderCyber.copy(alpha = 0.3f), Color.Transparent)),
            content = cardContent
        )
    }
}
