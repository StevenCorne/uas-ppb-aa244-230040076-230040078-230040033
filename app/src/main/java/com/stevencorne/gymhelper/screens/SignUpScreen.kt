package com.stevencorne.gymhelper.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stevencorne.gymhelper.R
import com.stevencorne.gymhelper.ui.theme.BackgroundGray
import com.stevencorne.gymhelper.ui.theme.BackgroundWhite
import com.stevencorne.gymhelper.ui.theme.PrimaryRed
import com.stevencorne.gymhelper.ui.theme.TextWhite
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import android.app.DatePickerDialog
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.stevencorne.gymhelper.utilities.AuthManager
import com.stevencorne.gymhelper.utilities.AuthResponse
import com.stevencorne.gymhelper.utilities.Profile
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.*

val CustomFontFamily = FontFamily(
    Font(R.font.supermindset, FontWeight.Normal),
)

@Composable
fun SignUpScreen(onNavigateToSignIn: () -> Unit, onNavigateToHome: () -> Unit) {
    var namaLengkap by remember { mutableStateOf("") }
    var namaPanggilan by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var nomorTelepon by remember { mutableStateOf("") }
    var jenisKelamin by remember { mutableStateOf("") }
    var tinggiBadan by remember { mutableStateOf("") }
    var beratBadan by remember { mutableStateOf("") }
    var kataSandi by remember { mutableStateOf("") }
    var konfirmasiSandi by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val authManager = remember {
        AuthManager(context)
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
                text = "GymHelper",
                fontSize = 65.sp,
                fillColor = PrimaryRed,
                outlineColor = Color.Black,
                strokeWidth = 24f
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
                    GymTextField(label = "Email", placeholder = "contoh@email.com", value = email, onValueChange = { email = it }, keyboardType = KeyboardType.Email)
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

                    GymTextField(label = "Kata Sandi", placeholder = "Minimal 8 karakter", value = kataSandi, onValueChange = { kataSandi = it }, isPassword = true, keyboardType = KeyboardType.Password)
                    GymTextField(label = "Konfirmasi Kata Sandi", placeholder = "Masukkan Kata Sandi", value = konfirmasiSandi, onValueChange = { konfirmasiSandi = it }, isPassword = true, keyboardType = KeyboardType.Password)

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (
                                namaLengkap.isEmpty() ||
                                namaPanggilan.isEmpty() ||
                                email.isEmpty() ||
                                nomorTelepon.isEmpty() ||
                                tanggalLahir.isEmpty() ||
                                jenisKelamin.isEmpty() ||
                                tinggiBadan.isEmpty() ||
                                beratBadan.isEmpty() ||
                                kataSandi.isEmpty() ||
                                konfirmasiSandi.isEmpty()
                            ) {
                                Toast.makeText(context, "Semua data wajib diisi", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (kataSandi != konfirmasiSandi) {
                                Toast.makeText(context, "Konfirmasi password tidak sama", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val tinggi = tinggiBadan.toIntOrNull()
                            val berat = beratBadan.toIntOrNull()

                            if (tinggi == null || berat == null) {
                                Toast.makeText(context, "Tinggi dan berat harus angka", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val profile = Profile(
                                id = "",
                                nama_lengkap = namaLengkap,
                                nama_panggilan = namaPanggilan,
                                nomor_telepon = nomorTelepon,
                                tanggal_lahir = tanggalLahir,
                                jenis_kelamin = jenisKelamin,
                                tinggi_badan = tinggi,
                                berat_badan = berat
                            )

                            authManager.signUpUserWithEmail(email, kataSandi, profile)
                                .onEach { result ->
                                    if (result is AuthResponse.Success) {
                                        Toast.makeText(context, "Pendaftaran berhasil! Silakan cek email atau masuk.", Toast.LENGTH_LONG).show()
                                        onNavigateToSignIn()
                                    } else if (result is AuthResponse.Error) {
                                        Toast.makeText(context, result.Message ?: "Gagal mendaftar", Toast.LENGTH_LONG).show()
                                        Log.e("SignUpError", result.Message ?: "")
                                    }
                                }
                                .launchIn(coroutineScope)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(text = "Daftar Sekarang", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = Color.Black, fontSize = 15.sp)) { append("Sudah punya akun? ") }
                    withStyle(style = SpanStyle(color = PrimaryRed, fontSize = 15.sp, fontWeight = FontWeight.Bold)) { append("Masuk") }
                },
                modifier = Modifier.clickable {
                    onNavigateToSignIn()
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}




@Composable
fun NamaLogo(
    text: String,
    fontSize: TextUnit,
    fillColor: Color,
    outlineColor: Color,
    strokeWidth: Float = 4f,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = CustomFontFamily,
            color = outlineColor,
            style = TextStyle.Default.copy(drawStyle = Stroke(width = strokeWidth))
        )
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = CustomFontFamily,
            color = fillColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymTextField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = placeholder, color = Color.DarkGray, fontSize = 15.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Color.Black, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = BackgroundGray,
                unfocusedContainerColor = BackgroundGray,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                if (isPassword) {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = "Toggle password", tint = Color.Black)
                    }
                }
            }
        )
    }
}



@Composable
fun GymDateField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            onDateSelected("$selectedDay/${selectedMonth + 1}/$selectedYear")
        }, year, month, day
    )

    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Color.Black, RoundedCornerShape(12.dp))
                .background(BackgroundGray, RoundedCornerShape(12.dp))
                .clickable { datePickerDialog.show() }
                .padding(16.dp)
        ) {
            Text(
                text = if (value.isEmpty()) "Pilih Tanggal" else value,
                color = if (value.isEmpty()) Color.DarkGray else Color.Black,
                fontSize = 15.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymDropdownField(
    label: String,
    placeholder: String,
    value: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
        )
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                readOnly = true,
                value = value,
                onValueChange = { },
                placeholder = { Text(text = placeholder, color = Color.DarkGray, fontSize = 15.sp) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = BackgroundGray,
                    unfocusedContainerColor = BackgroundGray,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
                    .border(1.5.dp, Color.Black, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(text = selectionOption, color = Color.Black) },
                        onClick = {
                            onOptionSelected(selectionOption)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1080px,height=2280px,dpi=400", backgroundColor = 0xFFFFFFFF)
@Composable
fun SignUpScreenPreview() {
    MaterialTheme {
       SignUpScreen(onNavigateToSignIn = {}, onNavigateToHome = {})
    }
}