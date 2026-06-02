package com.stevencorne.gymhelper.screens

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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stevencorne.gymhelper.ui.theme.PrimaryRed
import com.stevencorne.gymhelper.utilities.AuthManager
import com.stevencorne.gymhelper.utilities.ExerciseModel
import com.stevencorne.gymhelper.utilities.MLHelper
import java.util.*
import kotlin.collections.find
import kotlin.collections.isNotEmpty

fun hitungUmur(tanggalLahirString: String): Int {
    return try {
        val cleanStr = tanggalLahirString.trim().replace("-", "/")
        val parts = cleanStr.split("/")

        if (parts.size == 3) {
            val day = parts[0].toInt()
            val month = parts[1].toInt() - 1
            val year = parts[2].toInt()

            val birthCalendar = Calendar.getInstance()
            birthCalendar.set(year, month, day)

            val today = Calendar.getInstance()
            var age = today.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)

            if (today.get(Calendar.DAY_OF_YEAR) < birthCalendar.get(Calendar.DAY_OF_YEAR)) {
                age--
            }
            return age
        }
        0
    } catch (e: Exception) {
        0
    }
}

fun getRandom5Exercises(rawText: String, trigger: Int): String {
    if (rawText.isBlank()) return "Memuat latihan..."
    val lines = rawText.lines().filter { it.isNotBlank() }

    if (lines.isEmpty()) return "Tidak ada data."
    val randomGenerator = java.util.Random(System.currentTimeMillis() + trigger)
    val shuffledAndSelected = lines.shuffled(randomGenerator).take(5)

    return shuffledAndSelected.mapIndexed { index, text ->
        val cleanText = text.substringAfter(". ").trim()
        "${index + 1}. $cleanText"
    }.joinToString("\n\n")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationScreen() {
    val context = LocalContext.current
    val authManager = remember { AuthManager(context) }
    var expanded by remember { mutableStateOf(false) }
    var selectedBodyPart by remember { mutableStateOf("Pilih Bagian Tubuh") }
    var aiRecommendedLevel by remember { mutableStateOf("Menghitung...") }
    var isLoading by remember { mutableStateOf(true) }
    val bodyParts = listOf("Dada (Chest)", "Punggung (Back)", "Kaki (Legs)", "Lengan (Arms)", "Bahu (Shoulders)", "Perut (Core)")
    var umurUser by remember { mutableStateOf(0) }
    var rawExerciseList by remember { mutableStateOf<List<ExerciseModel>>(emptyList()) }
    var randomizeTrigger by remember { mutableStateOf(0) }

    var rawTanggalLahir by remember { mutableStateOf("Kosong") }

    LaunchedEffect(Unit) {
        val fetchedProfile = authManager.getUserProfile()
        if (fetchedProfile != null) {
            rawTanggalLahir = fetchedProfile.tanggal_lahir
            umurUser = hitungUmur(fetchedProfile.tanggal_lahir)
            val mlHelper = MLHelper(context)
            aiRecommendedLevel = mlHelper.getRecommendation(
                umur = umurUser,
                tinggi = fetchedProfile.tinggi_badan,
                berat = fetchedProfile.berat_badan
            )
            mlHelper.close()
        } else {
            aiRecommendedLevel = "Gagal mengambil data profil"
        }
        isLoading = false
    }
    LaunchedEffect(selectedBodyPart, umurUser) {
        if (selectedBodyPart != "Pilih Bagian Tubuh" && umurUser > 0) {
            var fetchedExercises = authManager.getExercisesByAgeAndPart(selectedBodyPart, umurUser)

            if (fetchedExercises.isEmpty()) {
                val indonesianName = selectedBodyPart.substringBefore(" (").trim()
                fetchedExercises = authManager.getExercisesByAgeAndPart(indonesianName, umurUser)
            }

            if (fetchedExercises.isEmpty()) {
                val englishName = selectedBodyPart.substringAfter("(", "").substringBefore(")", "").trim()
                if (englishName.isNotEmpty()) {
                    fetchedExercises = authManager.getExercisesByAgeAndPart(englishName, umurUser)
                }
            }
            
            rawExerciseList = fetchedExercises
            randomizeTrigger++
        } else {
            rawExerciseList = emptyList()
        }
    }
    fun getDynamicExercise(levelTarget: String): String {
        if (selectedBodyPart == "Pilih Bagian Tubuh") return "Silakan pilih bagian tubuh di atas terlebih dahulu."

        val exerciseData = rawExerciseList.find { it.level.equals(levelTarget, ignoreCase = true) }
        val rawData = exerciseData?.exercise_text ?: ""
        
        return if (rawData.isNotBlank()) {
            getRandom5Exercises(rawData, randomizeTrigger)
        } else {
            if (rawExerciseList.isEmpty()) {
                "Tidak ada data di Supabase untuk bagian tubuh ini pada rentang umur Anda ($umurUser)."
            } else {
                "Data ditemukan (${rawExerciseList.size} baris), tapi tidak ada yang levelnya '$levelTarget'."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 25.dp)
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFD32F2F), RoundedCornerShape(8.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Workout Recommendation",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Pilih bagian tubuh untuk mendapatkan rekomendasi latihan dari AI",
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 15.dp)
        ) {
            OutlinedTextField(
                value = selectedBodyPart,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                bodyParts.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            selectedBodyPart = selectionOption
                            expanded = false
                        }
                    )
                }
            }
        }

        if (selectedBodyPart != "Pilih Bagian Tubuh" && rawExerciseList.isNotEmpty()) {
            OutlinedButton(
                onClick = { randomizeTrigger++ },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryRed),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 25.dp)
            ) {
                Text("Acak Ulang Latihan 🎲", fontWeight = FontWeight.Bold)
            }
        } else if (selectedBodyPart != "Pilih Bagian Tubuh") {
            Spacer(modifier = Modifier.height(30.dp))
        } else {
            Spacer(modifier = Modifier.height(15.dp))
        }

        if (isLoading) {
            CircularProgressIndicator(color = PrimaryRed)
        } else {

            if (aiRecommendedLevel in listOf("Beginner", "Intermediate", "Pro")) {
                Text(
                    text = "Rekomendasi AI untuk Anda:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                )

                LevelBox(
                    level = aiRecommendedLevel,
                    exerciseText = getDynamicExercise(aiRecommendedLevel)
                )

                Spacer(modifier = Modifier.height(30.dp))
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                Text(
                    text = "Pilihan Level Lainnya:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    if (aiRecommendedLevel != "Beginner") {
                        LevelBox(level = "Beginner", exerciseText = getDynamicExercise("Beginner"))
                    }
                    if (aiRecommendedLevel != "Intermediate") {
                        LevelBox(level = "Intermediate", exerciseText = getDynamicExercise("Intermediate"))
                    }
                    if (aiRecommendedLevel != "Pro") {
                        LevelBox(level = "Pro", exerciseText = getDynamicExercise("Pro"))
                    }
                }
            } else {
                Text(
                    text = "Maaf, kami tidak bisa menampilkan rekomendasi saat ini.\n(Lihat kotak merah di atas untuk detail error)",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(25.dp))
    }
}

@Composable
fun LevelBox(level: String, exerciseText: String = "Hasil ML di sini...") {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = PrimaryRed,
                shape = RoundedCornerShape(10.dp)
            )
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(8.dp))
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
            Text(
                text = level,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .heightIn(min = 100.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.TopStart
            ) {
                Text(
                    text = exerciseText,
                    color = if (exerciseText == "Hasil ML di sini...") Color(0xFF94A3B8) else Color.Black,
                    fontStyle = if (exerciseText == "Hasil ML di sini...") FontStyle.Italic else FontStyle.Normal,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(16.dp) .fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=1080px,height=2280px,dpi=400", backgroundColor = 0xFFFFFFFF)
@Composable
fun RecommendationScreenPreview() {
    MaterialTheme {
        RecommendationScreen()
    }
}
