package com.app.giftwish.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.app.giftwish.data.model.GiftItem
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GiftItemCard(
    gift: GiftItem,
    onStatusClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardAlpha = if (gift.isBought) 0.6f else 1f
    val textDecoration = if (gift.isBought) TextDecoration.LineThrough else TextDecoration.None
    val statusColor = if (gift.isBought) Color(0xFF4CAF50) else Color(0xFF64B5F6)

    ElevatedCard(
        modifier = modifier.fillMaxWidth().padding(8.dp).alpha(cardAlpha),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFF252538),
            contentColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column {
            Box(
                modifier = Modifier.fillMaxWidth().height(140.dp).background(Color(0xFF1F1F2E))
            ) {
                if (gift.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = gift.imageUrl, contentDescription = gift.name,
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.ShoppingCart, null, tint = Color.Gray)
                    }
                }

                // Badge Kategori (Pojok Kiri Atas)
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(bottomEnd = 12.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = gift.category,
                        color = Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Badge Status (Pojok Kanan Atas)
                Surface(
                    color = statusColor,
                    shape = RoundedCornerShape(bottomStart = 12.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = if (gift.isBought) "LUNAS" else "WISHLIST",
                        color = if (gift.isBought) Color.White else Color.Black,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = gift.name, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    textDecoration = textDecoration, color = Color.White
                )
                Text(
                    text = "Untuk: ${gift.recipient}", style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatRupiahCard(gift.price), style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF82B1FF), fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFF353545))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onStatusClick) {
                        Icon(Icons.Default.CheckCircle, "Status", tint = if (gift.isBought) Color(0xFF4CAF50) else Color.Gray)
                    }
                    Row {
                        IconButton(onClick = onEditClick) { Icon(Icons.Default.Edit, "Edit", tint = Color(0xFFFFD54F)) }
                        IconButton(onClick = onDeleteClick) { Icon(Icons.Default.Delete, "Hapus", tint = Color(0xFFFF5252)) }
                    }
                }
            }
        }
    }
}

fun formatRupiahCard(amount: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    return format.format(amount)
}