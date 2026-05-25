package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserEntity
import com.example.data.model.ReferralEntity
import com.example.ui.components.FintechButton
import com.example.ui.components.GlowCard
import com.example.ui.theme.*

@Composable
fun MlmScreen(
    user: UserEntity?,
    referrals: List<ReferralEntity>
) {
    val context = LocalContext.current
    val referralLink = remember(user) { "https://goldvest.vip/register?ref=${user?.referralCode ?: "GOLD888"}" }

    var selectedLevelFilter by remember { mutableStateOf(0) } // 0 = Tout, 1 = Niv 1, 2 = Niv 2, 3 = Niv 3

    val filteredReferrals = remember(referrals, selectedLevelFilter) {
        if (selectedLevelFilter == 0) referrals
        else referrals.filter { it.levelNum == selectedLevelFilter }
    }

    // Calculations
    val totalCommissions = remember(referrals) { referrals.sumOf { it.commissionsGenerated } }
    val level1Count = remember(referrals) { referrals.count { it.levelNum == 1 } }
    val level2Count = remember(referrals) { referrals.count { it.levelNum == 2 } }
    val level3Count = remember(referrals) { referrals.count { it.levelNum == 3 } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // MLM Header Hero Banner
        item {
            MlmHeaderHero(totalCommissions = totalCommissions)
        }

        // Referral metrics
        item {
            MlmMetricsRow(l1 = level1Count, l2 = level2Count, l3 = level3Count)
        }

        // Copy / Share Invitation Box
        item {
            InvitationBox(
                context = context,
                referralLink = referralLink,
                code = user?.referralCode ?: "GOLD888"
            )
        }

        // Commissions multi level rates
        item {
            MlmCommissionsRatesSection()
        }

        // Leaderboard - Leaderboard top parrains
        item {
            LeaderboardSection()
        }

        // Downline Team Tree visual
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "👥 Votre Réseau MLM (${filteredReferrals.size} Filleuls)",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                // Sim filtering tabs
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Tous" to 0, "L1" to 1, "L2" to 2, "L3" to 3).forEach { (label, valIndex) ->
                        val isSel = selectedLevelFilter == valIndex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) PremiumGold else SurfaceMidnight)
                                .clickable { selectedLevelFilter = valIndex }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isSel) CosmicDark else Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        if (filteredReferrals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceMidnight)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucun filleul actif dans cette catégorie",
                        color = LowContrastWhite,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(filteredReferrals) { ref ->
                ReferralTreeItemRow(ref = ref)
            }
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun MlmHeaderHero(totalCommissions: Double) {
    GlowCard(
        borderBrush = Brush.linearGradient(listOf(BorderGold, Color.Transparent))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PremiumGold.copy(alpha = 0.12f))
                    .padding(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = PremiumGold,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "COMMISSIONS MLM EN DIRECT",
                color = HighContrastAlt,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${String.format("%,.0f", totalCommissions)} FCFA",
                color = PremiumGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "Gains accumulés sur les activations de votre réseau",
                color = LowContrastWhite,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun MlmMetricsRow(l1: Int, l2: Int, l3: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Level 1
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceMidnight)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Niveau 1 (15%)", color = PremiumGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "$l1 direct(s)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }

        // Level 2
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceMidnight)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Niveau 2 (5%)", color = HighContrastAlt, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "$l2 filleul(s)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }

        // Level 3
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceMidnight)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Niveau 3 (2%)", color = ProfitGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "$l3 filleul(s)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun InvitationBox(
    context: Context,
    referralLink: String,
    code: String
) {
    GlowCard {
        Text(
            text = "🔗 Partager l'Opportunité",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Partagez votre lien d'invitation avec vos contacts sur les réseaux sociaux. Ils s'inscrivent, investissent, et vous touchez des commissions en cascade!",
            color = LowContrastWhite,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Link box display
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CosmicDark)
                .border(0.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = referralLink,
                color = HighContrastAlt,
                fontSize = 11.sp,
                maxLines = 1,
                modifier = Modifier.weight(0.8f)
            )

            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = null,
                tint = PremiumGold,
                modifier = Modifier
                    .size(18.dp)
                    .clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Lien Parrainage", referralLink)
                        clipboard.setPrimaryClip(clip)
                        Toast
                            .makeText(context, "Lien d'invitation copié dans le presse-papiers!", Toast.LENGTH_SHORT)
                            .show()
                    }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Social sharing shortcuts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Whatsapp
            Button(
                onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "Rejoins GoldVest et commence à gagner jusqu'à 80,000 FCFA par jour de revenus passifs! Mon lien d'invitation: $referralLink")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Partager via")
                    context.startActivity(shareIntent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "WhatsApp ✅", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            // Facebook / Generic share
            Button(
                onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "GoldVest - Investissement vertical premium en Afrique de l'Ouest. Rejoins-moi: $referralLink")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Partager")
                    context.startActivity(shareIntent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Partager 📤", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MlmCommissionsRatesSection() {
    Column {
        Text(
            text = "⚡ Règle des Taux de Commissions",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        val levels = listOf(
            Triple("NIVEAU 1 DIRECT", "15% Commission", "Reçu à l'activation de tout plan VIP souscrit par un filleul direct invité par votre lien."),
            Triple("NIVEAU 2 INCLUSION", "5% Commission", "Reçu lorsque vos filleuls de niveau 1 invitent de nouveaux investisseurs."),
            Triple("NIVEAU 3 CASCADE", "2% Commission", "Reçu sur l'activité d'activation du troisième niveau de votre arbre généalogique.")
        )

        levels.forEachIndexed { idx, (title, rate, desc) ->
            val color = if (idx == 0) PremiumGold else if (idx == 1) HighContrastAlt else ProfitGreen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceMidnight.copy(alpha = 0.5f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f))
                        .border(1.dp, color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rate.split(" ")[0],
                        color = color,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(text = rate, color = color, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = desc, color = LowContrastWhite, fontSize = 11.sp, lineHeight = 14.sp)
                }
            }
        }
    }
}

@Composable
fun LeaderboardSection() {
    GlowCard(
        borderBrush = Brush.linearGradient(listOf(BorderCyber, Color.Transparent))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.MilitaryTech,
                contentDescription = null,
                tint = PremiumGold,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "🏆 Top Parrains de la Semaine (UEMOA)",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        val topList = listOf(
            Triple("1. Seydou K.", "Cotonou", "1,895,000 F"),
            Triple("2. Ibrahim T.", "Abidjan", "1,220,000 F"),
            Triple("3. Christelle A.", "Lomé", "985,000 F")
        )

        topList.forEach { (rank, location, amount) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row {
                    Text(text = rank, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = " ($location)", color = LowContrastWhite, fontSize = 11.sp)
                }
                Text(text = amount, color = PremiumGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ReferralTreeItemRow(ref: ReferralEntity) {
    val badgeColor = if (ref.levelNum == 1) PremiumGold else if (ref.levelNum == 2) HighContrastAlt else ProfitGreen

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceMidnight.copy(alpha = 0.3f))
            .border(0.5.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.12f))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = ref.username, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Réseau Niveau ${ref.levelNum}", color = badgeColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Investi: ${String.format("%,.0f", ref.totalInvested)} F", color = LowContrastWhite, fontSize = 11.sp)
                }
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "+${String.format("%,.0f", ref.commissionsGenerated)} F",
                color = ProfitGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = "com versée", color = LowContrastWhite, fontSize = 10.sp)
        }
    }
}
