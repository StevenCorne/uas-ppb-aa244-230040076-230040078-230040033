package com.stevencorne.gymhelper.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.platform.LocalContext
import com.stevencorne.gymhelper.utilities.AuthManager
import com.stevencorne.gymhelper.utilities.Profile

val miringShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height - 500f)
    lineTo(0f, size.height)
    close()
}
val miringShapeBawah = GenericShape { size, _ ->
    moveTo(0f, 500f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}
    @Composable
    fun ProfileScreen() {
        val context = LocalContext.current
        var namaLengkap by remember { mutableStateOf("...") }
        val authManager = remember { AuthManager(context) }

        LaunchedEffect(Unit) {
            val profile = authManager.getUserProfile()
            if (profile != null) {
                namaLengkap = profile.nama_lengkap
            } else {
                namaLengkap = "Guest"
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundWhite)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(miringShape)
                    .background(PrimaryRed)
                    .shadow(elevation = 4.dp, shape = miringShape)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .align(Alignment.BottomCenter)
                    .clip(miringShapeBawah)
                    .background(PrimaryRed)
                    .shadow(elevation = 2.dp, shape = miringShapeBawah)

            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TopAppBarSection()
                Spacer(modifier = Modifier.height(70.dp))

                ProfileInfoSection(namaLengkap = namaLengkap)
                Spacer(modifier = Modifier.height(32.dp))

                BiodataSection()
                Spacer(modifier = Modifier.height(24.dp))

                MenuSection()
                Spacer(modifier = Modifier.height(40.dp))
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

        }
    }


    @Composable
    fun ProfileInfoSection(namaLengkap: String) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = ColorPainter(Color.LightGray),
                contentDescription = "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = namaLengkap,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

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
    fun BiodataSection() {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            data(
                modifier = Modifier.fillMaxWidth(),
                namaLengkap = "-",
                namaPanggilan = "-",
                email = "-",
                tanggalLahir = "-",
                nomorTelepon = "-",
                jenisKelamin = "-",
                tinggiBadan = "-",
                beratBadan = "-"
            )
            }
    }

@Composable
fun BiodataItemRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            color = TextSecondary
        )

        Text(
            text = ":",
            modifier = Modifier.padding(horizontal = 8.dp),
            fontSize = 14.sp,
            color = TextSecondary
        )

        Text(
            text = value,
            modifier = Modifier.weight(1.5f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}
    @Composable
    fun data(
        modifier: Modifier = Modifier,
        namaLengkap: String,
        namaPanggilan : String,
        email : String,
        tanggalLahir : String,
        nomorTelepon : String,
        jenisKelamin : String,
        tinggiBadan : String,
        beratBadan : String,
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
                BiodataItemRow(label = "Nama Lengkap", value = namaLengkap)
                BiodataItemRow(label = "Nama Panggilan", value = namaPanggilan)
                BiodataItemRow(label = "Email", value = email)
                BiodataItemRow(label = "Tanggal Lahir", value = tanggalLahir)
                BiodataItemRow(label = "No. Telepon", value = nomorTelepon)
                BiodataItemRow(label = "Jenis Kelamin", value = jenisKelamin)
                BiodataItemRow(label = "Tinggi Badan", value = tinggiBadan)
                BiodataItemRow(label = "Berat Badan", value = beratBadan)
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

    @Preview(
        showBackground = true,
        device = "spec:width=1080px,height=2280px,dpi=400",
        backgroundColor = 0xFFFFFFFF
    )
    @Composable
    fun ProfileScreenPreview() {
        MaterialTheme {
            ProfileScreen()
        }
    }