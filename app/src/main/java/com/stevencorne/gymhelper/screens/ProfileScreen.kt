package com.stevencorne.gymhelper.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stevencorne.gymhelper.ui.theme.*

// --- PALET WARNA (Sesuai Desain) ---


@Composable
fun ProfileScreen() {
    // Box utama untuk menumpuk background melengkung dan konten
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Latar belakang putih melengkung di bagian atas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(CardBackground)
        )

        // Konten Utama yang bisa di-scroll
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopAppBarSection()

            Spacer(modifier = Modifier.height(16.dp))
            ProfileInfoSection()

            Spacer(modifier = Modifier.height(32.dp))
            StatCardsSection()

            Spacer(modifier = Modifier.height(24.dp))
            MenuSection()

            Spacer(modifier = Modifier.height(40.dp)) // Padding bawah ekstra
        }
    }
}

@Composable
fun TopAppBarSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ikon Hamburger Menu
        IconButton(onClick = { /* TODO: Open Drawer */ }) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Menu",
                tint = TextPrimary,
                modifier = Modifier.size(28.dp)
            )
        }

        // Ikon Lonceng Notifikasi dengan Shadow
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(elevation = 8.dp, shape = CircleShape, spotColor = Color.LightGray)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { /* TODO: Open Notifications */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun ProfileInfoSection() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Foto Profil
        Image(
            // Jika error karena file belum ada, hapus baris painterResource dan gunakan ColorBox sementara
            painter = ColorPainter(Color.LightGray),
            contentDescription = "Foto Profil",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color.LightGray) // Warna fallback jika gambar gagal dimuat
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Nama
        Text(
            text = "Steven",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Bio
        Text(
            text = "Konsisten lebih baik daripada sempurna",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
fun StatCardsSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Kartu Kiri (Streak)
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Konsistensi Latihan\n(Gym Streak)",
            value = "14 Hari",
            subtitle = "Beruntun 🔥"
        )

        // Kartu Kanan (Total Sesi)
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Sesi Gym\n", // Tambah newline agar tingginya sejajar dengan kartu kiri
            value = "32",
            subtitle = "Sesi 🏆"
        )
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun MenuSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            MenuItem(
                icon = Icons.Default.FitnessCenter,
                title = "Target PR Saya (Kekuatan)",
                onClick = { /* TODO */ }
            )
            MenuItem(
                icon = Icons.Outlined.Notifications,
                title = "Pengingat Latihan Gym",
                onClick = { /* TODO */ }
            )
            MenuItem(
                icon = Icons.Outlined.Lock,
                title = "Log Latihan & Privasi",
                onClick = { /* TODO */ }
            )
            MenuItem(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                title = "Keluar",
                isLogout = true,
                onClick = { /* TODO */ }
            )
        }
    }
}

@Composable
fun MenuItem(
    icon: ImageVector,
    title: String,
    isLogout: Boolean = false,
    onClick: () -> Unit
) {
    val contentColor = if (isLogout) PrimaryRed else TextPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = PrimaryRed, // Semua ikon berwarna merah
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

// --- PREVIEW ---
// Preview ini menampilkan layar penuh untuk keperluan desain di Android Studio
@Preview(showBackground = true, device = "id:pixel_7_pro")
@Composable
fun ProfileScreenPreview() {
    MaterialTheme {
        ProfileScreen()
    }
}