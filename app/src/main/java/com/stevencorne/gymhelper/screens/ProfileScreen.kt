package com.stevencorne.gymhelper.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stevencorne.gymhelper.ui.theme.*
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.stevencorne.gymhelper.utilities.AuthManager
import com.stevencorne.gymhelper.utilities.AuthResponse
import com.stevencorne.gymhelper.utilities.Profile
import kotlinx.coroutines.launch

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
    fun ProfileScreen(
        onNavigateToSignIn: () -> Unit,
        onNavigateToEditProfile: () -> Unit
    ) {
        val context = LocalContext.current
        var userProfile by remember { mutableStateOf<Profile?>(null) }
        val authManager = remember { AuthManager(context) }
        var userEmail by remember { mutableStateOf("...") }

        var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
        val coroutineScope = rememberCoroutineScope()

        val photoPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
            onResult = { uri ->
                if (uri != null) {

                    selectedImageUri = uri

                    coroutineScope.launch {
                        Toast.makeText(context, "Mengunggah foto...", Toast.LENGTH_SHORT).show()

                        val publicUrl = authManager.uploadProfileImage(uri)

                        if (publicUrl != null) {

                            userProfile?.let { currentProfile ->
                                val updatedProfile = currentProfile.copy(foto_profil_url = publicUrl)

                                authManager.updateProfile(updatedProfile).collect { result ->
                                    if (result is AuthResponse.Success) {
                                        Toast.makeText(context, "Foto berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                                        userProfile = updatedProfile
                                    } else if (result is AuthResponse.Error) {
                                        Toast.makeText(context, "Gagal menyimpan link foto", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        } else {
                            Toast.makeText(context, "Gagal mengunggah foto ke Storage", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )

        LaunchedEffect(Unit) {
            userProfile = authManager.getUserProfile()
            userEmail = authManager.getCurrentUserEmail() ?: "..."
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

                ProfileInfoSection(
                    namaLengkap = userProfile?.nama_lengkap ?: "Guest",
                    fotoUrl = userProfile?.foto_profil_url,
                    localUri = selectedImageUri,
                    onClickFoto = {

                        photoPickerLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    })
                Spacer(modifier = Modifier.height(32.dp))

                BiodataSection(namaLengkap = userProfile?.nama_lengkap ?: "...",
                    namaPanggilan = userProfile?.nama_panggilan ?: "...",
                    email = userEmail ?: "...",
                    tanggalLahir = userProfile?.tanggal_lahir ?: "...",
                    nomorTelepon = userProfile?.nomor_telepon ?: "...",
                    jenisKelamin = userProfile?.jenis_kelamin ?: "...",
                    tinggiBadan = userProfile?.tinggi_badan?.toString() ?: "...",
                    beratBadan = userProfile?.berat_badan?.toString() ?: "...")
                Spacer(modifier = Modifier.height(24.dp))

                MenuSection(
                    onLogout = onNavigateToSignIn,
                    onEditProfile = onNavigateToEditProfile
                )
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
    fun ProfileInfoSection(
        namaLengkap: String,
        fotoUrl: String?,
        localUri: Uri?,
        onClickFoto: () -> Unit) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val imageModel = localUri ?: fotoUrl

            if (imageModel != null) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .clickable { onClickFoto() },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = "Foto Profil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(180.dp)
                            .clip(CircleShape)
                            .clickable { onClickFoto() }
                            .background(Color.LightGray)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Ganti Foto Profil",
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            } else {

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                        .clickable { onClickFoto() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Tambah Foto",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = namaLengkap,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
        }
    }

    @Composable
    fun BiodataSection(
        namaLengkap: String,
        namaPanggilan: String,
        email: String,
        tanggalLahir: String,
        nomorTelepon: String,
        jenisKelamin: String,
        tinggiBadan: String,
        beratBadan: String) 
    {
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
                namaLengkap = namaLengkap,
                namaPanggilan = namaPanggilan,
                email = email,
                tanggalLahir = tanggalLahir,
                nomorTelepon = nomorTelepon,
                jenisKelamin = jenisKelamin,
                tinggiBadan = tinggiBadan,
                beratBadan = beratBadan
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
            modifier = Modifier.weight(1.3f),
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
    fun MenuSection(onLogout: () -> Unit, onEditProfile: () -> Unit) {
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
                    icon = Icons.Outlined.Edit,
                    title = "Edit Profile",
                    onClick = onEditProfile
                )
                MenuItem(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "Keluar",
                    isLogout = true,
                    onClick = onLogout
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
                tint = PrimaryRed,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryRed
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
            ProfileScreen(
                onNavigateToSignIn = {},
                onNavigateToEditProfile = {}
            )
        }
    }