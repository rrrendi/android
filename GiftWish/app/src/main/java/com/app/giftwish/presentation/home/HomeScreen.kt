package com.app.giftwish.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.app.giftwish.data.model.GiftItem
import com.app.giftwish.data.model.UserData
import com.app.giftwish.presentation.components.AddGiftDialog
import com.app.giftwish.presentation.components.GiftItemCard
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userData: UserData?,
    onSignOut: () -> Unit,
    viewModel: HomeViewModel
) {
    val state by viewModel.state.collectAsState()

    // State Dialog
    var showAddEditDialog by remember { mutableStateOf(false) }
    var giftToEdit by remember { mutableStateOf<GiftItem?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var giftToDelete by remember { mutableStateOf<GiftItem?>(null) }

    // State Logout & Profile
    var showLogoutConfirmation by remember { mutableStateOf(false) } // Dialog konfirmasi akhir
    var showProfileDialog by remember { mutableStateOf(false) }      // Popup Profil Keren

    // State Search & Tabs
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Wishlist, 1 = Lunas

    // --- LOGIKA FILTER ---
    val searchResults = state.gifts.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.recipient.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
    }

    val displayedGifts = if (selectedTab == 0) {
        searchResults.filter { !it.isBought }
    } else {
        searchResults.filter { it.isBought }
    }

    val totalBudgetNeeded = state.gifts.filter { !it.isBought }.sumOf { it.price }
    val totalBought = state.gifts.count { it.isBought }
    val totalWishlist = state.gifts.size - totalBought

    LaunchedEffect(key1 = userData?.userId) {
        userData?.userId?.let { viewModel.loadGifts(it) }
    }

    // BACKGROUND UTAMA (Gradasi Gelap)
    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(Color(0xFF1A1A2E), Color(0xFF16213E), Color(0xFF000000)))
    )) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("GiftWish", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Halo, ${userData?.username?.split(" ")?.firstOrNull() ?: "User"}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    actions = {
                        // HANYA ADA FOTO PROFIL (Klik untuk buka menu profil & logout)
                        if (userData?.profilePictureUrl != null) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .size(40.dp) // Sedikit diperbesar
                                    .clip(CircleShape)
                                    .background(Color.Gray)
                                    .clickable { showProfileDialog = true } // KLIK DI SINI
                            ) {
                                AsyncImage(
                                    model = userData.profilePictureUrl, contentDescription = "Profile",
                                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                                )
                            }
                        } else {
                            IconButton(onClick = { showProfileDialog = true }) {
                                Icon(Icons.Default.Person, null, tint = Color.White)
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { giftToEdit = null; showAddEditDialog = true },
                    containerColor = Color(0xFF6C63FF), contentColor = Color.White, shape = RoundedCornerShape(16.dp)
                ) { Icon(Icons.Default.Add, "Tambah") }
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize()) {

                // TAB ROW
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF6C63FF)
                        )
                    }
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Wishlist ($totalWishlist)", fontWeight = if(selectedTab==0) FontWeight.Bold else FontWeight.Normal) })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Lunas ($totalBought)", fontWeight = if(selectedTab==1) FontWeight.Bold else FontWeight.Normal) })
                }

                Spacer(modifier = Modifier.height(16.dp))

                // DASHBOARD (Hanya di Tab Wishlist)
                if (selectedTab == 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF252538)),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("Total Budget Dibutuhkan", color = Color.Gray, fontSize = 13.sp)
                            Text(formatRupiahHome(totalBudgetNeeded), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // SEARCH BAR
                TextField(
                    value = searchQuery, onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(12.dp)),
                    placeholder = { Text("Cari kado...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF252538), unfocusedContainerColor = Color(0xFF252538),
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // LIST CONTENT
                Box(modifier = Modifier.fillMaxSize()) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF6C63FF))
                    } else if (displayedGifts.isEmpty()) {
                        Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Inventory2, null, modifier = Modifier.size(70.dp), tint = Color.DarkGray)
                            Text(if (searchQuery.isNotEmpty()) "Tidak ditemukan." else "Daftar kosong.", color = Color.Gray)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(displayedGifts) { gift ->
                                GiftItemCard(
                                    gift = gift,
                                    onStatusClick = { viewModel.toggleGiftStatus(gift) },
                                    onEditClick = { giftToEdit = gift; showAddEditDialog = true },
                                    onDeleteClick = { giftToDelete = gift; showDeleteDialog = true }
                                )
                            }
                        }
                    }
                }
            }

            // --- DIALOGS ---

            // 1. TAMBAH / EDIT
            if (showAddEditDialog) {
                AddGiftDialog(
                    giftToEdit = giftToEdit,
                    onDismiss = { showAddEditDialog = false },
                    onConfirm = { name, rec, price, url, cat ->
                        val uid = userData?.userId ?: return@AddGiftDialog
                        if (giftToEdit == null) viewModel.addGift(uid, name, rec, price, url, cat)
                        else viewModel.updateGiftDetails(giftToEdit!!.id, name, rec, price, url, cat)
                        showAddEditDialog = false
                    }
                )
            }

            // 2. DELETE CONFIRMATION
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Hapus Item?") }, text = { Text("Yakin ingin menghapus '${giftToDelete?.name}'?") },
                    confirmButton = {
                        Button(onClick = { giftToDelete?.let { viewModel.deleteGift(it.id) }; showDeleteDialog = false; giftToDelete = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) { Text("Hapus") }
                    },
                    dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") } }
                )
            }

            // 3. LOGOUT CONFIRMATION (Muncul setelah klik tombol di Profil)
            if (showLogoutConfirmation) {
                AlertDialog(
                    onDismissRequest = { showLogoutConfirmation = false },
                    title = { Text("Konfirmasi Keluar") },
                    text = { Text("Anda yakin ingin keluar dari akun?") },
                    confirmButton = {
                        Button(onClick = { showLogoutConfirmation = false; onSignOut() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) { Text("Ya, Keluar") }
                    },
                    dismissButton = { TextButton(onClick = { showLogoutConfirmation = false }) { Text("Batal") } }
                )
            }

            // --- 4. NEW MODERN PROFILE POPUP ---
            if (showProfileDialog) {
                Dialog(onDismissRequest = { showProfileDialog = false }) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF252538)), // Card Gelap
                        elevation = CardDefaults.cardElevation(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Header dengan Gradient Halus
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF311B92), Color(0xFF252538))
                                        )
                                    ),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                // Foto Profil overlap (setengah di header, setengah di body)
                                if (userData?.profilePictureUrl != null) {
                                    AsyncImage(
                                        model = userData.profilePictureUrl, contentDescription = "Profile",
                                        modifier = Modifier
                                            .offset(y = 40.dp) // Turunkan sedikit
                                            .size(80.dp)
                                            .clip(CircleShape)
                                            .background(Color.White) // Border Putih
                                            .padding(2.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Person, null,
                                        modifier = Modifier
                                            .offset(y = 40.dp)
                                            .size(80.dp)
                                            .background(Color.Gray, CircleShape)
                                            .padding(16.dp),
                                        tint = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(50.dp)) // Ruang untuk foto profil

                            // Nama & Info
                            Text(
                                text = userData?.username ?: "Pengguna",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "ID: ${userData?.userId?.take(6)}...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            HorizontalDivider(color = Color(0xFF353545), thickness = 1.dp)

                            // Tombol Actions
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                // Tombol Tutup
                                OutlinedButton(
                                    onClick = { showProfileDialog = false },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, Color.Gray)
                                ) {
                                    Text("Tutup")
                                }

                                // Tombol Keluar (Merah)
                                Button(
                                    onClick = {
                                        showProfileDialog = false // Tutup profil dulu
                                        showLogoutConfirmation = true // Munculkan konfirmasi logout
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCF6679))
                                ) {
                                    Icon(Icons.Default.ExitToApp, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Keluar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ... Helper functions ...
fun formatRupiahHome(amount: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    return format.format(amount)
}