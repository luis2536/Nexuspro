package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalCarWash
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.ProductEntity
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.NexusBg
import com.example.ui.theme.NexusCardElevated

@Composable
fun ProductThumbnail(
    product: ProductEntity,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    showPromoBadge: Boolean = true
) {
    val shape = RoundedCornerShape(12.dp)
    val icon = when {
        product.category.contains("Burger", true) ||
            product.category.contains("Combo", true) ||
            product.name.contains("Burger", true) ||
            product.name.contains("Perro", true) ||
            product.name.contains("Pepito", true) ||
            product.name.contains("Teque", true) -> Icons.Default.Fastfood
        product.category.contains("Bebida", true) ||
            product.name.contains("Botell", true) ||
            product.name.contains("Refresco", true) -> Icons.Default.LocalDrink
        product.category.contains("Recarga", true) ||
            product.category.contains("Envase", true) ||
            product.name.contains("Agua", true) -> Icons.Default.WaterDrop
        product.category.contains("Lavado", true) ||
            product.name.contains("Lavado", true) ||
            product.name.contains("Auto", true) -> Icons.Default.LocalCarWash
        product.category.contains("Hogar", true) ||
            product.category.contains("Limpieza", true) -> Icons.Default.CleaningServices
        product.category.contains("Ferreter", true) ||
            product.category.contains("Herramienta", true) -> Icons.Default.Build
        product.category.contains("Servicio", true) -> Icons.Default.Storefront
        else -> Icons.Default.Inventory2
    }

    Box(modifier = modifier.size(size)) {
        if (product.thumbnailUri.isNotBlank()) {
            AsyncImage(
                model = product.thumbnailUri,
                contentDescription = "Foto de ${product.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .border(1.dp, accentColor.copy(alpha = 0.55f), shape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                accentColor.copy(alpha = 0.28f),
                                NexusCardElevated
                            )
                        )
                    )
                    .border(1.dp, accentColor.copy(alpha = 0.45f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = product.name,
                    tint = accentColor,
                    modifier = Modifier.size(size * 0.50f)
                )
            }
        }

        if (showPromoBadge && product.promoBadge.isNotBlank()) {
            Surface(
                color = AccentAmber,
                shape = RoundedCornerShape(5.dp),
                border = BorderStroke(0.5.dp, NexusBg),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            ) {
                Text(
                    text = product.promoBadge.take(10),
                    fontFamily = JetBrainsMono,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusBg,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
