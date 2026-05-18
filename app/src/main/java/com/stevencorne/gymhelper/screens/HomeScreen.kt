package com.stevencorne.gymhelper.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.stevencorne.gymhelper.R
import com.stevencorne.gymhelper.ui.theme.*
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch



@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        HeaderSection()
        Spacer(modifier = Modifier.height(8.dp))

        HomeScreenContent()
    }
}


@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryRed)
            .zIndex(1f)
            .shadow(
            elevation = 5.dp,
        ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically


    ) {
        Text(
            text = "Selamat Berolahraga,\nSteven!",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            lineHeight = 36.sp,
            modifier = Modifier.padding(top = 10.dp,start = 12.dp,bottom = 10.dp)
        )

        Box(
            modifier = Modifier
                .padding(top = 8.dp,end = 16.dp,bottom = 8.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    clip = true
                )
                .size(80.dp)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo_gym_helper_nobg),
                contentDescription = "Logo Aplikasi",
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.6f),
                contentScale = ContentScale.Crop
            )

        }
    }
}



@Composable
fun HomeScreenContent() {
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxSize().padding(8.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(

                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .shadow(
                            elevation = 25.dp,
                            shape = RoundedCornerShape(50.dp),
                            spotColor = PrimaryRed,
                            ambientColor = PrimaryRed
                        )
                        .background(Color.White, RoundedCornerShape(50.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Video Tutorial Gerakan Gym",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        item {
            VideoCard(
                title = "Program Latihan Bagi Pemula (INDONESIA)",
                duration = "21:22 Min",
                level = "Pemula",
                isLarge = true,
                youtubeUrl = "https://youtu.be/rN92rbUoQDE?si=3iNeBaK237g366Rw"
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    VideoCard(
                        title = "Tutorial Bench Press (ENGLISH)",
                        duration = "8:04 Min",
                        level = "Pemula",
                        isLarge = false,
                        youtubeUrl = "https://youtu.be/4Y2ZdHCOXok?si=GxMpSTSvTAmJH6fS"
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    VideoCard(
                        title = "Tutorial Bicep Curl (ENGLISH)",
                        duration = "2:38 Min",
                        level = "Pemula",
                        isLarge = false,
                        youtubeUrl = "https://youtu.be/XE_pHwbst04?si=CIn_pT-usGepzDnn"
                    )
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        item {
            SearchBarSection(
                onSearchTriggered = { query ->
                    // Logika mencocokkan teks pencarian dengan INDEX item di dalam LazyColumn
                    val targetIndex = when {
                        query.contains(
                            "bench",
                            ignoreCase = true
                        ) -> 5  // Index Bench Press Carousel
                        query.contains("dead", ignoreCase = true) -> 6   // Index Dead Lift Carousel
                        query.contains("leg", ignoreCase = true) -> 7    // Index Leg Press Carousel
                        query.contains(
                            "military",
                            ignoreCase = true
                        ) -> 8 // Index Military Press Carousel
                        query.contains("squat", ignoreCase = true) -> 9  // Index Squat Carousel
                        query.contains("tips", ignoreCase = true) || query.contains(
                            "trick",
                            ignoreCase = true
                        ) -> 4 // Index Title Tips & Tricks
                        else -> -1
                    }

                    // Jika keyword cocok, lakukan animasi scroll otomatis ke item tersebut
                    if (targetIndex != -1) {
                        coroutineScope.launch {
                            lazyListState.animateScrollToItem(targetIndex)
                        }
                    }
                }
            )
        }
        item { Spacer(modifier = Modifier.height(32.dp)) }
        CategoryVerticalSection()

    }
}


@Composable
fun VideoCard(
    title: String,
    duration: String,
    level: String,
    youtubeUrl: String,
    isLarge: Boolean

) {
    val context = LocalContext.current
    val cardHeight = if (isLarge) 200.dp else 120.dp
    val titleFontSize = if (isLarge) 20.sp else 17.sp
    val videoId = extractYoutubeId(youtubeUrl)
    val thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { 
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl))
                context.startActivity(intent) 
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .clip(RoundedCornerShape(16.dp))
        ) {

            AsyncImage(
                model = thumbnailUrl,
                contentDescription = "Thumbnail $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                placeholder = ColorPainter(Color(0xFF2D3748)),
                error = ColorPainter(Color(0xFF2D3748))
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = duration,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(if (isLarge) 48.dp else 36.dp)
                    .background(PrimaryRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(if (isLarge) 28.dp else 20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            fontSize = titleFontSize,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = duration,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
            Text(
                text = level,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }
    }
}




fun extractYoutubeId(url: String): String? {
    val regex = "^.*(youtu.be\\/|v\\/|u\\/\\w\\/|embed\\/|watch\\?v=|\\&v=)([^#\\&\\?]*).*"
    val pattern = java.util.regex.Pattern.compile(regex)
    val matcher = pattern.matcher(url)
    if (matcher.find()) {
        val id = matcher.group(2)
        if (id != null && id.length == 11) {
            return id
        }
    }
    return null
}


    @Composable
    fun SearchBarSection(onSearchTriggered: (String) -> Unit) {
        // State untuk menampung teks yang sedang diketik user
        var searchQuery by remember { mutableStateOf("") }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .border(width = 1.5.dp, color = PrimaryRed, shape = RoundedCornerShape(25.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kolom input teks kustom (mempertahankan bentuk asli buatanmu)
            BasicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                textStyle = TextStyle(color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
                singleLine = true,
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Efek placeholder teks bayangan jika belum mengetik apa pun
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Ketik Disini...",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField() // Memunculkan teks asli yang sedang diketik
                    }
                }
            )

            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = PrimaryRed,
                modifier = Modifier
                    .size(24.dp)
                    .clickable {
                        // Memicu pencarian ketika tombol kaca pembesar diklik
                        if (searchQuery.isNotEmpty()) {
                            onSearchTriggered(searchQuery)
                        }
                    }
            )
        }
    }


fun LazyListScope.CategoryVerticalSection() {
    item {
        Text(
            text = "Tips & Tricks ",
            fontSize = 35.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
                    style = TextStyle(
                    shadow = Shadow(
                        color = PrimaryRed.copy(alpha = 0.8f),
                        offset = Offset(0f, 4f),
                        blurRadius = 50f
                    )
                    )
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
    item {
        CategoryCarousel(
            title = "Bench Press",
            fotoList = listOf(
                R.drawable.bp1,
                R.drawable.bp2,
                R.drawable.bp3,
                R.drawable.bp4,
                R.drawable.bp5,
                R.drawable.bp6,
                R.drawable.bp7,
                R.drawable.bp8,
                R.drawable.bp9
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    item {
        CategoryCarousel(
            title = "Dead Lift",
            fotoList = listOf(
                R.drawable.dl1,
                R.drawable.dl2,
                R.drawable.dl3,
                R.drawable.dl4,
                R.drawable.dl5,
                R.drawable.dl6,
                R.drawable.dl7,
                R.drawable.dl8,
                R.drawable.dl9
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    item {
        CategoryCarousel(
            title = "Leg Press",
            fotoList = listOf(
                R.drawable.lp1,
                R.drawable.lp2,
                R.drawable.lp3,
                R.drawable.lp4,
                R.drawable.lp5,
                R.drawable.lp6,
                R.drawable.lp7,
                R.drawable.lp8
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    item {
        CategoryCarousel(
            title = "Military Press",
            fotoList = listOf(
                R.drawable.mp1,
                R.drawable.mp2,
                R.drawable.mp3,
                R.drawable.mp4,
                R.drawable.mp5,
                R.drawable.mp6,
                R.drawable.mp7,
                R.drawable.mp8
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    item {
        CategoryCarousel(
            title = "Squat",
            fotoList = listOf(
                R.drawable.squat1,
                R.drawable.squat2,
                R.drawable.squat3,
                R.drawable.squat4,
                R.drawable.squat5,
                R.drawable.squat6,
                R.drawable.squat7
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}


@Composable
fun CategoryCarousel(title: String, fotoList: List<Int>) {
    if (fotoList.isEmpty()) return
    val posisiAwal = 1000 * fotoList.size
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = posisiAwal)

    LaunchedEffect(Unit) {
        if (fotoList.isNotEmpty()) {
            while (true) {
                delay(5000L)


                if (!listState.isScrollInProgress) {
                    val nextIndex = listState.firstVisibleItemIndex + 1
                    listState.animateScrollToItem(nextIndex)

                }
            }
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(

                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Lihat Semua",
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
        }

        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            items(Int.MAX_VALUE) { index ->
                // Menggunakan rumus % (modulus) agar index raksasa tadi
                // selalu menghasilkan urutan foto yang benar (0, 1, 2, kembali ke 0, dst)
                val fotoResId = fotoList[index % fotoList.size]

                Image(
                    painter = painterResource(id = fotoResId),
                    contentDescription = "Foto $title",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(250.dp)
                        .wrapContentWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                )
            }
        }
    }
}



// --- PREVIEW ---
@Preview(showBackground = true, device = "spec:width=1080px,height=2280px,dpi=400", backgroundColor = 0xFFFFFFFF)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen()
    }
}