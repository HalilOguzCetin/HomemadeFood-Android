package com.homemadefood.app.ui.producer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.homemadefood.app.ui.components.AppCard
import com.homemadefood.app.ui.components.AppOutlinedButton
import com.homemadefood.app.ui.theme.BrandColors

@Composable
fun ProducerHomeScreen(
    onApplicationStatusClick: () -> Unit,
    onCustomerModeClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAvailabilityClick: () -> Unit,
    onFoodsClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onReviewsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onSupportClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize()
            .background(BrandColors.Background)
            .testTag("producer_home"),
        contentPadding = PaddingValues(
            start = 18.dp, end = 18.dp, top = 24.dp, bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    "ÜRETİCİ ALANI",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandColors.Primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Mutfağım",
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrandColors.Ink,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Siparişlerinizi ve menünüzü tek yerden yönetin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandColors.Muted
                )
            }
        }

        item {
            AppCard(
                onClick = onOrdersClick,
                modifier = Modifier.fillMaxWidth().testTag("producer_home_orders"),
                colors = CardDefaults.cardColors(containerColor = BrandColors.MintDeep),
                border = null
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "GÜNLÜK İŞ AKIŞI",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandColors.Mint
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Gelen siparişler",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Yeni siparişleri ve hazırlık aşamalarını takip edin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(18.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            "Siparişleri aç  →",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }

        item { ProducerSectionTitle("Hızlı erişim") }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProducerQuickCard(
                    "01", "Yemeklerim", "Menüyü düzenle", onFoodsClick,
                    Modifier.weight(1f).testTag("producer_home_foods")
                )
                ProducerQuickCard(
                    "02", "Çalışma saatleri", "Takvimi yönet", onAvailabilityClick,
                    Modifier.weight(1f).testTag("producer_home_availability")
                )
            }
        }

        item { ProducerSectionTitle("İşletme") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProducerMenuRow(
                    "03", "İşletme profilim", "Bilgiler ve işletme görseli",
                    onProfileClick, Modifier.testTag("producer_home_profile")
                )
                ProducerMenuRow(
                    "04", "Değerlendirmelerim", "Müşteri puanları ve yorumları",
                    onReviewsClick, Modifier.testTag("producer_home_reviews")
                )
                ProducerMenuRow(
                    "05", "Başvuru durumum", "Onay ve uygunluk bilgileri",
                    onApplicationStatusClick, Modifier.testTag("producer_home_application")
                )
            }
        }

        item {
            ProducerMenuRow("06", "Destek Merkezi", "Sipariş ve hesap konularında yardım",
                onSupportClick, Modifier.testTag("producer_home_support"))
        }

        item {
            Column {
                AppOutlinedButton(
                    onClick = onCustomerModeClick,
                    modifier = Modifier.fillMaxWidth().testTag("producer_home_customer_mode")
                ) { Text("Müşteri moduna dön") }
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = onLogoutClick,
                    modifier = Modifier.fillMaxWidth().testTag("producer_home_logout")
                ) { Text("Çıkış yap") }
            }
        }
    }
}

@Composable
private fun ProducerSectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        color = BrandColors.Ink,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun ProducerQuickCard(
    number: String,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onClick,
        modifier = modifier.height(148.dp),
        colors = CardDefaults.cardColors(containerColor = BrandColors.Surface)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                number,
                style = MaterialTheme.typography.labelLarge,
                color = BrandColors.Primary,
                fontWeight = FontWeight.Bold
            )
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandColors.Ink,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.Muted
                )
            }
        }
    }
}

@Composable
private fun ProducerMenuRow(
    number: String,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BrandColors.Surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandColors.MintSoft
            ) {
                Text(
                    number,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandColors.MintDeep,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = BrandColors.Ink,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.Muted
                )
            }
            Text(
                "→",
                style = MaterialTheme.typography.titleLarge,
                color = BrandColors.Primary
            )
        }
    }
}
