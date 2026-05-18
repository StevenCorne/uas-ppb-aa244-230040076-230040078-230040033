package com.stevencorne.gymhelper.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stevencorne.gymhelper.ui.theme.*

// --- DATA MODEL ---
data class DateItem(val day: String, val date: String, val month: String, val isSelected: Boolean)
data class WorkoutItem(
    val time: String,
    val title: String,
    val description: String?,
    val icon: ImageVector,
    val isCompleted: Boolean = false
)

@Composable
fun ScheduleScreen() {
    // Data Dummy untuk Kalender
    val dates = listOf(
        DateItem("Sen", "10", "", false),
        DateItem("Sel", "11", "Okt", true), // Item yang dipilih
        DateItem("Rab", "12", "", false),
        DateItem("Kam", "13", "", false),
        DateItem("Jum", "14", "", false),
        DateItem("Sab", "15", "", false),
        DateItem("Min", "16", "", false)
    )

    // Data Dummy untuk Timeline Jadwal
    val workouts = listOf(
        WorkoutItem(
            time = "07:00 AM",
            title = "Pemanasan &\nPeregangan Dinamis",
            description = null,
            icon = Icons.Default.AccessibilityNew
        ),
        WorkoutItem(
            time = "07:15 AM",
            title = "Latihan Utama\n(Compound Lifts)",
            description = null,
            icon = Icons.Default.FitnessCenter,
            isCompleted = true // Akan menampilkan ikon checkmark
        ),
        WorkoutItem(
            time = "08:35 AM",
            title = "Pendinginan &\nPeregangan",
            description = "Peregangan Statis",
            icon = Icons.Default.AccessibilityNew
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Top Bar (Sama seperti screen lain)
            TopAppBarSchedule()

            // 2. Header Title
            Text(
                text = "JADWAL LATIHAN",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryRed,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Kalender Horizontal
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(dates) { date ->
                    CalendarDayItem(date)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Area Timeline (Background Abu-abu Muda dengan ujung atas melengkung)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(TimelineBackground)
                    .padding(top = 32.dp, bottom = 120.dp, start = 16.dp, end = 24.dp) // Bottom padding besar untuk area BottomNav & FAB
            ) {
                Column {
                    workouts.forEachIndexed { index, workout ->
                        TimelineRowItem(
                            workout = workout,
                            isLastItem = index == workouts.lastIndex
                        )
                    }
                }
            }
        }

        // 5. Floating Action Button (FAB) Merah
        FloatingActionButton(
            onClick = { /* TODO: Tambah Jadwal Baru */ },
            containerColor = PrimaryRed,
            contentColor = Color.White,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 90.dp) // Disesuaikan agar berada di atas Bottom Navigation
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Tambah Jadwal",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun TopAppBarSchedule() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Menu",
            tint = TextPrimaryDark,
            modifier = Modifier.size(28.dp)
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(elevation = 8.dp, shape = CircleShape, spotColor = Color.LightGray)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = "Notifications",
                tint = TextPrimaryDark,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CalendarDayItem(item: DateItem) {
    val backgroundColor = if (item.isSelected) PrimaryRed else Color.Transparent
    val textColor = if (item.isSelected) Color.White else TextSecondaryGray
    val dayTextColor = if (item.isSelected) Color.White else TextSecondaryGray

    Column(
        modifier = Modifier
            .width(46.dp)
            .background(backgroundColor, RoundedCornerShape(24.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = item.day,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = dayTextColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.date,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        // Menampilkan bulan kecil di bawah khusus untuk item yang dipilih
        if (item.isSelected && item.month.isNotEmpty()) {
            Text(
                text = item.month,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

@Composable
fun TimelineRowItem(workout: WorkoutItem, isLastItem: Boolean) {
    // IntrinsicSize.Min sangat penting agar garis vertikal membentang penuh sesuai tinggi kartu
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Bagian Kiri: Teks Waktu
        Column(
            modifier = Modifier.width(55.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp)) // Menyelaraskan dengan titik merah
            Text(
                text = workout.time.split(" ")[0], // "07:00"
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
            Text(
                text = workout.time.split(" ")[1], // "AM"
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondaryGray
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Bagian Tengah: Garis dan Titik Merah
        Box(
            modifier = Modifier.width(20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Garis vertikal
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .fillMaxHeight()
                    .background(PrimaryRed)
            )
            // Titik merah (Diberi padding agar turun sejajar dengan teks waktu)
            Box(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .size(10.dp)
                    .background(PrimaryRed, CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Bagian Kanan: Kartu Latihan
        WorkoutCard(
            workout = workout,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLastItem) 0.dp else 24.dp) // Jarak antar kartu
        )
    }
}

@Composable
fun WorkoutCard(workout: WorkoutItem, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Kartu: Waktu & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = workout.time,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (workout.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Schedule,
                        contentDescription = "Status",
                        tint = PrimaryRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Terjadwal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body Kartu: Ikon & Judul
            Row(
                verticalAlignment = Alignment.Top
            ) {
                // Ikon Latihan dengan Latar Merah Muda
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(IconBackgroundRed, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = workout.icon,
                        contentDescription = workout.title,
                        tint = PrimaryRed,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Judul & Deskripsi
                Column {
                    Text(
                        text = workout.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark,
                        lineHeight = 20.sp
                    )
                    if (!workout.description.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = workout.description,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextSecondaryGray
                        )
                    }
                }
            }
        }
    }
}

// --- PREVIEW ---
@Preview(showBackground = true, device = "id:pixel_7_pro", backgroundColor = 0xFFFFFFFF)
@Composable
fun ScheduleScreenPreview() {
    MaterialTheme {
        ScheduleScreen()
    }
}