package com.app.giftwish.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.app.giftwish.data.model.GiftItem

@Composable
fun AddGiftDialog(
    giftToEdit: GiftItem? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, String, String) -> Unit
) {
    // --- STATE FORM ---
    var name by remember { mutableStateOf(giftToEdit?.name ?: "") }
    var recipient by remember { mutableStateOf(giftToEdit?.recipient ?: "") }
    var priceStr by remember { mutableStateOf(giftToEdit?.price?.toString() ?: "") }
    var imageUrl by remember { mutableStateOf(giftToEdit?.imageUrl ?: "") }

    // Kategori
    val categories = remember { listOf("Lainnya", "Elektronik", "Fashion", "Hobi", "Rumah", "Makanan", "Gadget", "Otomotif") }
    var selectedCategory by remember { mutableStateOf(giftToEdit?.category ?: "Lainnya") }

    // Scroll States
    val categoryScrollState = rememberScrollState()
    val mainScrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 700.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF252538)),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // --- 1. HEADER (FIXED) ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (giftToEdit == null) "Tambah Ide Baru" else "Edit Detail Kado",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFF353545), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }

                HorizontalDivider(color = Color(0xFF353545), thickness = 1.dp)

                // --- 2. KONTEN (SCROLLABLE) ---
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(mainScrollState)
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {

                    // KATEGORI
                    Text("Kategori", color = Color(0xFFB0B0B0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(categoryScrollState),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { category ->
                            val isSelected = category == selectedCategory
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isSelected) Color(0xFF6C63FF) else Color(0xFF1A1A2E))
                                    .border(1.dp, if(isSelected) Color(0xFF6C63FF) else Color(0xFF353545), RoundedCornerShape(50))
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = category,
                                    color = if (isSelected) Color.White else Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // INPUT FIELDS (TANPA ANIMASI JUDUL)
                    CustomInput(name, { name = it }, "Nama Barang", Icons.Outlined.ShoppingBag)
                    CustomInput(recipient, { recipient = it }, "Untuk Siapa?", Icons.Outlined.Person)
                    CustomInput(priceStr, { if (it.all { char -> char.isDigit() }) priceStr = it }, "Harga (Rp)", Icons.Outlined.AttachMoney, KeyboardType.Number)
                    CustomInput(imageUrl, { imageUrl = it }, "Link Gambar (Opsional)", Icons.Outlined.Image)

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // --- 3. FOOTER BUTTONS (FIXED) ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF353545))
                    ) {
                        Text("Batal")
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (name.isNotEmpty() && priceStr.isNotEmpty()) {
                                onConfirm(name, recipient, priceStr.toLongOrNull() ?: 0L, imageUrl, selectedCategory)
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6C63FF),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(8.dp)
                    ) {
                        Text(if (giftToEdit == null) "Simpan" else "Update", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- KOMPONEN INPUT BARU (LABEL DI LUAR, NOL ANIMASI) ---
@Composable
fun CustomInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        // 1. Label Teks Diam (Statis) di atas kotak
        Text(
            text = label,
            color = Color(0xFFB0B0B0), // Abu terang
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        // 2. Kotak Input
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            // label = { Text(label) } <-- INI DIHAPUS AGAR TIDAK ADA ANIMASI
            leadingIcon = { Icon(icon, null, tint = Color(0xFF6C63FF)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF1A1A2E),
                unfocusedContainerColor = Color(0xFF1A1A2E),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                // Border
                focusedBorderColor = Color(0xFF6C63FF),
                unfocusedBorderColor = Color.Transparent
            ),
            placeholder = {
                Text("Ketike di sini...", color = Color.Gray.copy(alpha = 0.5f), fontSize = 14.sp)
            }
        )
    }
}