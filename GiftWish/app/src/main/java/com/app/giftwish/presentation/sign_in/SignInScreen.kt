package com.app.giftwish.presentation.sign_in

import android.widget.Toast
import androidx.compose.foundation.Image // Import Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource // Penting untuk load gambar
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.giftwish.R // Pastikan import R dari package aplikasi Anda

@Composable
fun SignInScreen(
    state: SignInState,
    onSignInClick: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(key1 = state.signInError) {
        state.signInError?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }

    // Background Gradient (Senada dengan Home "Elegant Dark")
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E), // Biru Malam Gelap
                        Color(0xFF16213E), // Navy
                        Color(0xFF000000)  // Hitam
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Kartu Login (Glassy Dark Look)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF252538) // Abu Gelap Kebiruan
            ),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 1. LOGO APLIKASI (Dari Drawable)
                Box(
                    modifier = Modifier
                        .size(100.dp) // Ukuran wadah logo sedikit diperbesar
                        .clip(CircleShape)
                        .background(Color(0xFF1F1F2E)), // Background lingkaran di belakang logo
                    contentAlignment = Alignment.Center
                ) {
                    // --- PERUBAHAN DI SINI ---
                    Image(
                        painter = painterResource(id = R.drawable.giftwish), // Load giftwish.png
                        contentDescription = "Logo GiftWish",
                        modifier = Modifier.size(60.dp) // Sesuaikan ukuran gambar logo di sini
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 2. Judul & Slogan
                Text(
                    text = "Gift Wish",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White // Judul Putih
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Catat keinginanmu,\nwujudkan impianmu.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray // Teks Abu-abu
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 3. Tombol Login Google
                Button(
                    onClick = onSignInClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    elevation = ButtonDefaults.buttonElevation(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Simulasi Icon Google
                        Text("G", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.Blue)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Masuk dengan Google",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        // Copyright
        Text(
            text = "v1.0.0 by Tajri Rizki Ansori",
            color = Color.White.copy(alpha = 0.3f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }
}