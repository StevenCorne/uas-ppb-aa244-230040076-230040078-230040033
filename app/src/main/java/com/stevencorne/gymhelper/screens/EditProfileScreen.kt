package com.stevencorne.gymhelper.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stevencorne.gymhelper.R
import com.stevencorne.gymhelper.ui.theme.BackgroundWhite
import com.stevencorne.gymhelper.ui.theme.PrimaryRed
import com.stevencorne.gymhelper.ui.theme.TextWhite
import com.stevencorne.gymhelper.utilities.AuthManager
import com.stevencorne.gymhelper.utilities.AuthResponse
import com.stevencorne.gymhelper.utilities.Profile
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@Composable
fun EditProfileScreen(
    initialProfile: Profile?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }

    var namaLengkap by remember { mutableStateOf(initialProfile?.nama_lengkap ?: "") }
    var namaPanggilan by remember { mutableStateOf(initialProfile?.nama_panggilan ?: "") }
    var nomorTelepon by remember { mutableStateOf(initialProfile?.nomor_telepon ?: "") }
    var tanggalLahir by remember { mutableStateOf(initialProfile?.tanggal_lahir ?: "") }
    var jenisKelamin by remember { mutableStateOf(initialProfile?.jenis_kelamin ?: "") }
    var tinggiBadan by remember { mutableStateOf(initialProfile?.tinggi_badan?.toString() ?: "") }
    var beratBadan by remember { mutableStateOf(initialProfile?.berat_badan?.toString() ?: "") }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (initialProfile == null) {
            val loadedProfile = authManager.getUserProfile()
            loadedProfile?.let {
                namaLengkap = it.nama_lengkap
                namaPanggilan = it.nama_panggilan
                nomorTelepon = it.nomor_telepon
                tanggalLahir = it.tanggal_lahir
                jenisKelamin = it.jenis_kelamin
                tinggiBadan = it.tinggi_badan.toString()
                beratBadan = it.berat_badan.toString()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_gym_helper_nobg),
            contentDescription = "Background Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .scale(1.2f)
                .align(Alignment.Center)
                .padding(top = 25.dp),
            alpha = 0.15f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            NamaLogo(
                text = "Edit Profil",
                fontSize = 45.sp,
                fillColor = PrimaryRed,
                outlineColor = Color.Black,
                strokeWidth = 20f
            )

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(BackgroundWhite.copy(alpha = 0.4f), shape = RoundedCornerShape(24.dp))
                    .border(2.5.dp, Color.Black, shape = RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    GymTextField(label = "Nama Lengkap", placeholder = "Contoh: John Doe", value = namaLengkap, onValueChange = { namaLengkap = it }, keyboardType = KeyboardType.Text)
                    GymTextField(label = "Nama Panggilan", placeholder = "Contoh: J-Dogg", value = namaPanggilan, onValueChange = { namaPanggilan = it }, keyboardType = KeyboardType.Text)
                    GymTextField(label = "Nomor Telepon", placeholder = "Contoh: 0812345678", value = nomorTelepon, onValueChange = { nomorTelepon = it }, keyboardType = KeyboardType.Phone)
                    GymDateField(label = "Tanggal Lahir", value = tanggalLahir, onDateSelected = { tanggalLahir = it })
                    GymDropdownField(label = "Jenis Kelamin", placeholder = "Pilih Jenis Kelamin", value = jenisKelamin, options = listOf("Laki-laki", "Perempuan"), onOptionSelected = { jenisKelamin = it })

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f)) {
                            GymTextField(label = "Tinggi (cm)", placeholder = "TB", value = tinggiBadan, onValueChange = { tinggiBadan = it }, keyboardType = KeyboardType.Number)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            GymTextField(label = "Berat (kg)", placeholder = "BB", value = beratBadan, onValueChange = { beratBadan = it }, keyboardType = KeyboardType.Number)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (
                                namaLengkap.isEmpty() ||
                                namaPanggilan.isEmpty() ||
                                nomorTelepon.isEmpty() ||
                                tanggalLahir.isEmpty() ||
                                jenisKelamin.isEmpty() ||
                                tinggiBadan.isEmpty() ||
                                beratBadan.isEmpty()
                            ) {
                                Toast.makeText(context, "Semua data wajib diisi", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val tinggi = tinggiBadan.toIntOrNull()
                            val berat = beratBadan.toIntOrNull()

                            if (tinggi == null || berat == null) {
                                Toast.makeText(context, "Tinggi dan berat harus angka", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val currentUserId = authManager.getCurrentUserId()

                            if (currentUserId == null) {
                                Toast.makeText(context, "Sesi login tidak valid", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val updatedProfile = Profile(
                                id = initialProfile?.id ?: currentUserId,
                                nama_lengkap = namaLengkap,
                                nama_panggilan = namaPanggilan,
                                nomor_telepon = nomorTelepon,
                                tanggal_lahir = tanggalLahir,
                                jenis_kelamin = jenisKelamin,
                                tinggi_badan = tinggi,
                                berat_badan = berat
                            )

                            authManager.updateProfile(updatedProfile)
                                .onEach { result ->
                                    if (result is AuthResponse.Success) {
                                        Toast.makeText(context, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                                        onNavigateBack()
                                    } else if (result is AuthResponse.Error) {
                                        Toast.makeText(context, result.Message ?: "Gagal memperbarui profil", Toast.LENGTH_LONG).show()
                                        Log.e("EditProfileError", result.Message ?: "")
                                    }
                                }
                                .launchIn(coroutineScope)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(text = "Simpan Perubahan", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, PrimaryRed)
                    ) {
                        Text(text = "Batal", color = PrimaryRed, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1080px,height=2280px,dpi=400", backgroundColor = 0xFFFFFFFF)
@Composable
fun EditProfileScreenPreview() {
    MaterialTheme {
        EditProfileScreen(
            initialProfile = null,
            onNavigateBack = {}
        )
    }
}