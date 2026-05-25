package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FintechButton
import com.example.ui.components.GlowCard
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToVipPlans: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. HERO BANNER
        item {
            HeroSection(
                onStartClick = onNavigateToDashboard,
                onCreateClick = onNavigateToVipPlans
            )
        }

        // 2. LIVE STATISTICS
        item {
            LiveStatsSection()
        }

        // 3. WHY CHOOSE US
        item {
            AdvantagesSection()
        }

        // 4. HOW IT WORKS
        item {
            WorkflowSection()
        }

        // 5. SECURITY OF FUNDS
        item {
            SecurityFondsSection()
        }

        // 6. INTERACTIVE FAQ Accordion
        item {
            FaqSection()
        }

        // 7. PARTNERS
        item {
            PartnersSection()
        }
        
        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun HeroSection(onStartClick: () -> Unit, onCreateClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceMidnight,
                        CosmicDark
                    )
                )
            )
            .border(1.dp, BorderCyber.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(PremiumGold.copy(alpha = 0.15f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = PremiumGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sécurisé par Smart-Contracts & SSL",
                        color = PremiumGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "INVESTISSEMENT VERTICAL",
                color = HighContrastAlt,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Générez des Revenus Passifs Ultra Sécurisés",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 32.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Accédez aux plans VIP à haut rendement basés sur de l'infrastructure fintech d'Afrique de l'Ouest. Dépôts et retraits instantanés par Orange, MTN, Moov & Wave.",
                color = LowContrastWhite,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FintechButton(
                    text = "Tableau de Bord",
                    onClick = onStartClick,
                    modifier = Modifier.weight(1f)
                )
                FintechButton(
                    text = "Plans VIP 👑",
                    onClick = onCreateClick,
                    isSecondary = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun LiveStatsSection() {
    Column {
        Text(
            text = "📊 Indicateurs de la Plateforme en Direct",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCardMini(
                title = "Membres Actifs",
                value = "14,892+",
                icon = Icons.Default.People,
                color = HighContrastAlt,
                modifier = Modifier.weight(1f)
            )
            StatCardMini(
                title = "Total Déposé",
                value = "182M FCFA",
                icon = Icons.Default.ArrowCircleUp,
                color = ProfitGreen,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCardMini(
                title = "Retraits Effectués",
                value = "121M FCFA",
                icon = Icons.Default.ArrowCircleDown,
                color = LossRed,
                modifier = Modifier.weight(1f)
            )
            StatCardMini(
                title = "Intérêts Redistribués",
                value = "+61M FCFA",
                icon = Icons.Default.TrendingUp,
                color = PremiumGold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StatCardMini(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceMidnight.copy(alpha = 0.6f)),
        modifier = modifier.border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, color = LowContrastWhite, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AdvantagesSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "🏆 Pourquoi Choisir GoldVest ?",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        val advantages = listOf(
            Triple("Rendement Garanti", "Bénéficiez de gains journaliers fixes et stables calculés et payés automatiquement selon votre plan VIP.", PremiumGold),
            Triple("Double Protection", "Les fonds sont sécurisés par des réserves physiques et de l'arbitrage fintech à faible volatilité.", HighContrastAlt),
            Triple("MLM Multi-Niveaux", "Générez des commissions instantanées sur 3 niveaux (15%, 5%, 2%) sans obligation d'investissement.", ProfitGreen)
        )

        advantages.forEach { (title, desc, color) ->
            GlowCard(
                borderBrush = Brush.linearGradient(listOf(color.copy(alpha = 0.4f), Color.Transparent))
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(color.copy(alpha = 0.15f))
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = desc, color = LowContrastWhite, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun WorkflowSection() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "⚙️ Comment ça fonctionne ?",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        val steps = listOf(
            "1. Créez votre Compte" to "Activez instantanément votre espace sécurisé en vous connectant à notre tableau de bord de simulation ou réel.",
            "2. Rechargez & Activez VIP" to "Déposez des fonds par Orange/MTN/Moov Money et activez le plan VIP correspondant à vos objectifs de revenus.",
            "3. Récoltez & Parrainez" to "Retirez vos gains quotidiennement vers votre portefeuille Mobile Money ou réinvestissez pour faire progresser vos intérêts."
        )

        steps.forEach { (title, body) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceMidnight.copy(alpha = 0.4f))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(HighContrastAlt.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title.take(2),
                        color = HighContrastAlt,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title.substring(3),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = body, color = LowContrastWhite, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
fun SecurityFondsSection() {
    GlowCard(
        borderBrush = Brush.linearGradient(listOf(ProfitGreen, Color.Transparent))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = null,
                tint = ProfitGreen,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Garantie de Sécurité Financière",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tous les dépôts sont garantis par un fonds fiduciaire séquestre. Les capitaux sont injectés dans des micro-financements de télécommunication assurés.",
                    color = LowContrastWhite,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun FaqSection() {
    var expandedFaqIndex by remember { mutableStateOf(-1) }

    val faqs = listOf(
        "Quel est le dépôt minimum ?" to "Le dépôt minimum est de seulement 5 000 FCFA correspondant à l'activation du Plan VIP1.",
        "Comment fonctionnent les retraits ?" to "Les retraits peuvent être demandés à tout moment via Orange, MTN, Moov Money ou Wave. Ils sont traités sous un délai maximum de 2 à 24 heures.",
        "Comment les parrainages sont-ils reversés ?" to "Les bonus de parrainage de 15% (Niveau 1), 5% (Niveau 2) et 2% (Niveau 3) sont immédiatement versés sur votre solde disponible dès que votre filleul active un contrat VIP.",
        "Le rendement est-il fixe ?" to "Oui, nos plans VIP garantissent un montant quotidien fixe et stable pendant toute la durée du contrat (30 ou 45 jours)."
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "💬 Questions Fréquentes (FAQ)",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        faqs.forEachIndexed { index, (question, answer) ->
            val isExpanded = expandedFaqIndex == index
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceMidnight.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedFaqIndex = if (isExpanded) -1 else index }
                    .border(0.5.dp, if (isExpanded) PremiumGold else Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = question,
                            color = if (isExpanded) PremiumGold else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(0.9f)
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = if (isExpanded) PremiumGold else Color.White.copy(alpha = 0.6f)
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = Color.White.copy(alpha = 0.1f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = answer,
                                color = LowContrastWhite,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartnersSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "🤝 OPÉRATEURS DE SERVICES PARTENAIRES",
            color = LowContrastWhite,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PartnerLogoText("Orange Money", Color(0xFFFF6600))
            PartnerLogoText("MTN MOMO", Color(0xFFFFCC00))
            PartnerLogoText("Moov Money", Color(0xFF0066CC))
            PartnerLogoText("Wave", Color(0xFF3399FF))
        }
    }
}

@Composable
fun PartnerLogoText(name: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .border(0.5.dp, color.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = name,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
    }
}
