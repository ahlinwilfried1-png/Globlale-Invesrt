package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlowCard
import com.example.ui.theme.*

@Composable
fun AboutScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Title
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = PremiumGold,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "À PROPOS DE GOLDVEST",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Vision FinTech & Engagement de Transparence",
                    color = LowContrastWhite,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Corporate Presentation
        item {
            GlowCard {
                Text(
                    text = "Notre Vision & Mission",
                    color = PremiumGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Créé en 2024, GoldVest est le pionnier de l'investissement vertical d'épargne d'Afrique de l'Ouest. Notre mission est de démocratiser l'accès au capital-risque financier en liant directement les petits investisseurs à des infrastructures de télécommunication à forte valeur ajoutée.\n\n" +
                    "Grâce à notre infrastructure technologique novatrice et nos multiples intégrations de gateways de paiement locaux Orange, Moov, MTN, nous permettons à chacun d'activer des contrats d'investissements stables et d'en collecter les distributions de manière transparente en temps réel.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Key Corporate Figures
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceMidnight)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "RADE", color = HighContrastAlt, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Text(text = "2024", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "Fondation", color = LowContrastWhite, fontSize = 10.sp)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceMidnight)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "AGRÉÉ", color = ProfitGreen, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Text(text = "Agréments", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "Fintech UEMOA", color = LowContrastWhite, fontSize = 10.sp)
                }
            }
        }

        // Business values
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "💎 Nos Valeurs Fondamentales",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                val valuesList = listOf(
                    Triple(Icons.Default.Lock, "Sécurité Absolue", "Aucun compromis sur la sécurité de vos fonds. Les liquidités de réserve sont verrouillées."),
                    Triple(Icons.Default.Public, "Inclusivité Régionale", "Accessible à tous dès 5 000 FCFA avec les méthodes de paiement les plus populaires d'Afrique."),
                    Triple(Icons.Default.Security, "Technologie de Pointe", "Une interface ultra-fluide facilitant le suivi quotidien et le versement sans friction des commissions.")
                )

                valuesList.forEach { (icon, title, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceMidnight.copy(alpha = 0.5f))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PremiumGold.copy(alpha = 0.15f))
                                .padding(8.dp)
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = desc, color = LowContrastWhite, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                }
            }
        }

        // TIMELINE OF GROWTH
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = HighContrastAlt, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "📅 Chronologie de Croissance",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                val timeline = listOf(
                    "Q1 2024" to "Lancement officiel de la plateforme, intégrations Orange Money et MTN Côte d'Ivoire.",
                    "Q3 2024" to "Dépassement du cap des 5,000 investisseurs actifs et introduction du système MLM sur 3 niveaux.",
                    "Q1 2025" to "Inclusion de Moov Money et Wave, offrant une couverture complète de la sous-région.",
                    "Q3 2025" to "Refonte complète vers une interface Premium Glassmorphic haute performance mobile."
                )

                timeline.forEach { (date, milestone) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(80.dp)) {
                            Text(text = date, color = PremiumGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(40.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(PremiumGold, Color.Transparent)
                                        )
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = milestone, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}
