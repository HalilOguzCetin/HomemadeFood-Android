package com.homemadefood.app.ui.customer

import com.homemadefood.app.ui.theme.BrandColors
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.homemadefood.app.R

/*
 * Customer Home için görsel tokenlar.
 *
 * Login/Auth ekranında oturan sıcak zeytin + terracotta + krem
 * dilini Customer tarafına taşır. Home bölümleri ilerledikçe
 * aynı renkler tek noktadan kullanılacak.
 */
internal object CustomerHomeColors {
    val DeepOlive = BrandColors.MintDeep
    val Olive = BrandColors.MintDeep
    val OliveSoft = BrandColors.MintSoft

    val Terracotta = BrandColors.Primary
    val TerracottaSoft = BrandColors.PrimarySoft

    val Cream = BrandColors.Background
    val Surface = BrandColors.Surface
    val SurfaceSoft = BrandColors.SurfaceSoft

    val Text = BrandColors.Ink
    val TextMuted = BrandColors.Muted
    val Outline = BrandColors.Outline

    val Gold = BrandColors.GoldText
    val Error = BrandColors.Error
}

/*
 * Home'u cihazın dark-mode ayarından bağımsız olarak
 * onaylanan açık/sıcak tasarım dilinde gösterir.
 *
 * Bottom navigation H8'de ayrıca tasarlanacak.
 */
@Composable
internal fun CustomerHomeTheme(content: @Composable () -> Unit) {
    com.homemadefood.app.ui.theme.HomemadeFoodTheme(content = content)
}

@Composable
internal fun CustomerHomeCartButton(
    totalQuantity: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BadgedBox(
        modifier = modifier,
        badge = {
            if (totalQuantity > 0) {
                Badge(
                    containerColor =
                        CustomerHomeColors
                            .Terracotta,
                    contentColor =
                        Color.White
                ) {
                    Text(
                        text =
                            if (totalQuantity > 99) {
                                "99+"
                            } else {
                                totalQuantity
                                    .toString()
                            }
                    )
                }
            }
        }
    ) {
        Surface(
            modifier =
                Modifier
                    .size(48.dp)
                    .clickable(
                        onClick = onClick
                    ),
            shape = CircleShape,
            color =
                CustomerHomeColors
                    .DeepOlive,
            shadowElevation = 5.dp,
            border =
                BorderStroke(
                    width = 1.dp,
                    color =
                        CustomerHomeColors
                            .DeepOlive
                            .copy(alpha = 0.08f)
                )
        ) {
            Box(
                contentAlignment =
                    Alignment.Center
            ) {
                Icon(
                    painter =
                        painterResource(
                            id =
                                R.drawable
                                    .ic_customer_home_cart
                        ),
                    contentDescription =
                        "Sepet",
                    tint = Color.White,
                    modifier =
                        Modifier.size(24.dp)
                )
            }
        }
    }
}