package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlphabetDatabase
import com.example.data.CollectablesData
import com.example.data.PersianLetterData
import com.example.ui.theme.*

@Composable
fun AppContent(viewModel: GameViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()

    // Enforce RTL layout direction because Persian is our first-class citizen!
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SoftSkyBg, Color(0xFFFFF3E0))
                    )
                )
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            slideInHorizontally { width -> width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> -width } + fadeOut()
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            GameScreen.Splash -> SplashScreen(
                                onStart = {
                                    viewModel.navigateTo(GameScreen.ProfileSelection)
                                }
                            )
                            GameScreen.ProfileSelection -> ProfileSelectionScreen(viewModel)
                            GameScreen.CreateProfile -> CreateProfileScreen(viewModel)
                            GameScreen.HomeMap -> {
                                if (activeProfile == null) {
                                    viewModel.navigateTo(GameScreen.ProfileSelection)
                                } else {
                                    HomeMapScreen(viewModel)
                                }
                            }
                            GameScreen.GameplayCenter -> GameplayCenterScreen(viewModel)
                            GameScreen.Store -> StoreScreen(viewModel)
                            GameScreen.ParentDashboard -> ParentDashboardScreen(viewModel)
                            GameScreen.Settings -> SettingsScreen(viewModel)
                        }
                    }
                }

                // Bento-styled bottom navigation bar for main screens
                val showBottomNav = currentScreen in listOf(
                    GameScreen.HomeMap,
                    GameScreen.Store,
                    GameScreen.ParentDashboard,
                    GameScreen.Settings
                )
                if (showBottomNav && activeProfile != null) {
                    ChildrenBentoNavBar(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun ChildrenBentoNavBar(viewModel: GameViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                clip = false
            ),
        color = CleanWhite,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BentoNavBarItem(
                label = "خانه",
                icon = "🏠",
                active = currentScreen == GameScreen.HomeMap,
                onClick = { viewModel.navigateTo(GameScreen.HomeMap) }
            )
            BentoNavBarItem(
                label = "جوایز",
                icon = "🎒",
                active = currentScreen == GameScreen.Store,
                onClick = { viewModel.navigateTo(GameScreen.Store) }
            )
            BentoNavBarItem(
                label = "والدین",
                icon = "👤",
                active = currentScreen == GameScreen.ParentDashboard,
                onClick = { viewModel.navigateTo(GameScreen.ParentDashboard) }
            )
            BentoNavBarItem(
                label = "تنظیمات",
                icon = "⚙️",
                active = currentScreen == GameScreen.Settings,
                onClick = { viewModel.navigateTo(GameScreen.Settings) }
            )
        }
    }
}

@Composable
fun RowScope.BentoNavBarItem(label: String, icon: String, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // High contrast active/inactive states
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (active) MagicBlue.copy(alpha = 0.15f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                fontSize = 24.sp,
                modifier = Modifier.alpha(if (active) 1.0f else 0.5f)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) MagicBlue else DeepOwlBlue.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun BentoProgressCircle(percentage: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(68.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 6.dp.toPx()
            // Gray background track
            drawCircle(
                color = Color(0xFFF3F4F6),
                radius = size.minDimension / 2 - strokeWidth,
                style = Stroke(width = strokeWidth)
            )
            // Yellow sweep matching Design HTML
            drawArc(
                color = SunYellow,
                startAngle = -90f,
                sweepAngle = (percentage.toFloat() / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$percentage٪",
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = DeepOwlBlue
        )
    }
}

@Composable
fun SplashScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Magical Owl Logo
        Box(
            modifier = Modifier
                .size(160.dp)
                .background(ForestGreen.copy(alpha = 0.2f), CircleShape)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🦉",
                fontSize = 90.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "شهر الفبا",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "ماجراجویی جادویی یادگیری حروف فارسی",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = RewardCoral,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onStart,
            colors = ButtonDefaults.buttonColors(containerColor = RewardCoral),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(60.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "شروع ماجراجویی جادویی! 🚀",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "با مربیگری استاد جغد دانا دم دست شما",
            fontSize = 13.sp,
            color = SoftGray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ProfileSelectionScreen(viewModel: GameViewModel) {
    val profiles by viewModel.profiles.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = "کی می‌خواد بازی کنه؟ 😄",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue,
            textAlign = TextAlign.Center
        )
        Text(
            text = "پروفایل کودک خود را انتخاب کنید یا یکی بسازید",
            fontSize = 16.sp,
            color = SoftGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
        )

        if (profiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🦉", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "هنوز هیچ قهرمانی وجود ندارد!",
                        fontSize = 18.sp,
                        color = DeepOwlBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(profiles) { profile ->
                    Card(
                        onClick = { viewModel.selectProfileFlow(profile.id) },
                        colors = CardDefaults.cardColors(containerColor = CleanWhite),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(24.dp))
                            .border(
                                width = 3.dp,
                                color = if (profile.isActive) MagicBlue else Color.Transparent,
                                shape = RoundedCornerShape(24.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(SoftSkyBg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(profile.avatar, fontSize = 48.sp)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = profile.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepOwlBlue
                            )
                            Text(
                                text = "سطح ${profile.level} • سن ${profile.age}",
                                fontSize = 14.sp,
                                color = SoftGray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🪙 ${profile.coins}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentOrange)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.navigateTo(GameScreen.CreateProfile) },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "افزودن")
            Spacer(modifier = Modifier.width(8.dp))
            Text("افزودن قهرمان جدید 🧒👧", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun CreateProfileScreen(viewModel: GameViewModel) {
    var name by remember { mutableStateOf("") }
    var ageString by remember { mutableStateOf("5") }
    val avatars = listOf("🦁", "🦉", "🦊", "🐨", "🐸", "🐹", "🦄", "🐯")
    var selectedAvatar by remember { mutableStateOf("🦉") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.ProfileSelection) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = DeepOwlBlue)
            }
            Text(
                "کوچولوی قهرمان کیست؟",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOwlBlue,
                modifier = Modifier.padding(start = 12.dp, top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Avatar selector preview
        Box(
            modifier = Modifier
                .size(110.dp)
                .background(SunYellow.copy(alpha = 0.3f), CircleShape)
                .border(2.dp, SunYellow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(selectedAvatar, fontSize = 64.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Name input
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("نام قهرمان") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MagicBlue,
                focusedLabelColor = MagicBlue
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Age input
        OutlinedTextField(
            value = ageString,
            onValueChange = { ageString = it },
            label = { Text("سن کودک (۳ تا ۸ سال)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MagicBlue,
                focusedLabelColor = MagicBlue
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "یک دوست جادویی انتخاب کن: ✨",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue,
            modifier = Modifier.align(Alignment.Start).padding(start = 24.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(avatars) { avatar ->
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            if (selectedAvatar == avatar) MagicBlue.copy(alpha = 0.4f)
                            else CleanWhite
                        )
                        .border(
                            width = 2.dp,
                            color = if (selectedAvatar == avatar) MagicBlue else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { selectedAvatar = avatar },
                    contentAlignment = Alignment.Center
                ) {
                    Text(avatar, fontSize = 36.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val age = ageString.toIntOrNull() ?: 5
                if (name.isNotEmpty()) {
                    viewModel.createProfile(name, age, selectedAvatar)
                }
            },
            enabled = name.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = RewardCoral),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(56.dp)
                .shadow(4.dp, RoundedCornerShape(20.dp))
        ) {
            Text("ایجاد پروفایل جادویی من 🎉", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun HomeMapScreen(viewModel: GameViewModel) {
    val activeProfile by viewModel.activeProfile.collectAsState()
    val progressList by viewModel.letterProgress.collectAsState()

    val profile = activeProfile ?: return

    // Find next gameplay letter dynamically
    val nextLetter = remember(progressList) {
        AlphabetDatabase.letters.firstOrNull { letterData ->
            val prog = progressList.firstOrNull { it.letter == letterData.letter }
            (prog?.levelsCompleted ?: 0) < 8
        } ?: AlphabetDatabase.letters.first()
    }

    // Calculate actual total mastery percentage over 256 levels
    val overallPercentage = remember(progressList) {
        if (progressList.isEmpty()) 0
        else {
            val totalLevelsCompleted = progressList.sumOf { it.levelsCompleted }
            ((totalLevelsCompleted * 100) / 256).coerceIn(0, 100)
        }
    }

    // Custom supportive statements from Coach Owl based on actual performance
    val coachTip = remember(overallPercentage) {
        when {
            overallPercentage == 0 -> "امروز خیلی عالی بودی، قهرمان! بیا با هم شروع کنیم!"
            overallPercentage < 25 -> "آفرین قهرمان! داری کم‌کم مپ جادویی حروف رو آزاد میکنی!"
            overallPercentage < 50 -> "تو فوق‌العاده‌ای! تقریباً نصف راه نجات حروف رو رفتی! 🦉"
            overallPercentage < 75 -> "بسیار درخشان! به زودی تمام حروف رو رام می‌کنی! 🌟"
            else -> "وای! تو مربی بزرگ الفبای شهر شدی! ❤️"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD)) // Themed ambient blue backing from Design HTML
    ) {
        // 1. Bento Header Block
        Card(
            colors = CardDefaults.cardColors(containerColor = CleanWhite.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 42.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Profile & Avatar Info (RTL: avatar on right, text on left)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.navigateTo(GameScreen.ProfileSelection) }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFFFFD54F), CircleShape)
                            .border(2.dp, CleanWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(profile.avatar, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "قهرمان شهر",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MagicBlue,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "${profile.name} عزیز",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = DeepOwlBlue
                        )
                    }
                }

                // Badges with custom outline / white cards matching HTML layout
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Star Badge
                    Box(
                        modifier = Modifier
                            .background(CleanWhite, RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "سطح ${profile.level}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepOwlBlue
                            )
                        }
                    }

                    // Coins Badge
                    Box(
                        modifier = Modifier
                            .background(CleanWhite, RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🪙", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "${profile.coins}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepOwlBlue
                            )
                        }
                    }
                }
            }
        }

        // Layout scroll wrapper for all Bento pieces & Map Lands
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 2. Active Mission Bento Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(colors = listOf(Color(0xFF4FC3F7), Color(0xFF29B6F6))),
                            RoundedCornerShape(32.dp)
                        )
                        .padding(20.dp)
                        .shadow(4.dp, RoundedCornerShape(32.dp), clip = false)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "ادامه ماجراجویی",
                                color = CleanWhite,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "دنیای حرف «${nextLetter.letter}» در انتظار توست!",
                                color = CleanWhite.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { viewModel.selectLetter(nextLetter) },
                                colors = ButtonDefaults.buttonColors(containerColor = RewardCoral),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                                modifier = Modifier.shadow(4.dp, RoundedCornerShape(16.dp))
                            ) {
                                Text(
                                    text = "بزن بریم! 🚀",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CleanWhite
                                )
                            }
                        }

                        // Large letter box overlapping
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .background(CleanWhite.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                                .border(1.dp, CleanWhite.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = nextLetter.letter,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                color = CleanWhite
                            )
                        }
                    }
                }
            }

            // 3. Bento Rows (Map block & Progress block side-by-side)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Bento Item: ForestGreen Map Exploration Info Block
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ForestGreen),
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp),
                        onClick = { /* Interactive action: open parental map or tips */ }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(CleanWhite.copy(alpha = 0.3f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🗺️", fontSize = 18.sp)
                            }
                            Column {
                                Text(
                                    text = "نقشه شهر",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanWhite
                                )
                                Text(
                                    text = "۳۲ دنیای جادویی",
                                    fontSize = 11.sp,
                                    color = CleanWhite.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    // Bento Item: White letter completion progress stats
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(130.dp)
                            .background(CleanWhite, RoundedCornerShape(28.dp))
                            .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(28.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BentoProgressCircle(percentage = overallPercentage)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "یادگیری حروف",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftGray
                            )
                        }
                    }
                }
            }

            // 4. Bento Advisor Block (col-span-2 horizontal advice row)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanWhite),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, Color(0xFFECEFF1)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, RoundedCornerShape(28.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(RewardCoral.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🏆", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "استاد جغد میگوید:",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepOwlBlue
                                )
                                Text(
                                    text = coachTip,
                                    fontSize = 12.sp,
                                    color = SoftGray
                                )
                            }
                        }
                        Text(
                            text = "←",
                            fontSize = 18.sp,
                            color = SoftGray,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            // Separator spacing
            item {
                Text(
                    text = "کشورهای شگفت‌انگیز شهر الفبا 🗺️",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = DeepOwlBlue,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                )
            }

            // 5. Lands Path representing islands
            val mapRegions = listOf(
                Triple("🌲 جنگل الفبا", "حروف ا تا ث • پادشاهی سرسبز", AlphabetDatabase.letters.take(5)),
                Triple("🌊 رودخانه کلمات", "حروف ج تا ر • سرزمین صدف‌ها", AlphabetDatabase.letters.drop(5).take(7)),
                Triple("🏯 قلعه خواندن", "حروف ز تا ط • دژ پادشاهی کوبنده", AlphabetDatabase.letters.drop(12).take(7)),
                Triple("⛰️ کوهستان طنین", "حروف ظ تا گ • قله‌ی بلبلان طوطی", AlphabetDatabase.letters.drop(19).take(7)),
                Triple("🌌 آسمان داستان‌ها", "حروف ل تا ی • قلمرو کهکشان ماه و یوز", AlphabetDatabase.letters.drop(26))
            )

            items(mapRegions) { (regionName, regionDesc, lettersList) ->
                // Styled each Land Region as a gorgeous Bento Box container!
                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanWhite),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFE0F7FA)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "✨ $regionName",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = DeepOwlBlue
                        )
                        Text(
                            text = regionDesc,
                            fontSize = 11.sp,
                            color = SoftGray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Letters Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            lettersList.forEachIndexed { index, letterData ->
                                val progress = progressList.firstOrNull { it.letter == letterData.letter }
                                val completedLevels = progress?.levelsCompleted ?: 0
                                val isUnlocked = completedLevels > 0 || index == 0 || index % 3 == 0

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(76.dp)
                                        .clickable {
                                            viewModel.selectLetter(letterData)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .shadow(2.dp, CircleShape)
                                            .background(
                                                if (completedLevels == 8) RewardCoral
                                                else if (isUnlocked) SunYellow
                                                else SoftGray.copy(alpha = 0.4f),
                                                CircleShape
                                            )
                                            .border(
                                                width = 2.dp,
                                                color = if (completedLevels == 8) DeepOwlBlue else MagicBlue,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letterData.letter,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isUnlocked) DeepOwlBlue else Color.DarkGray
                                        )

                                        // Badge detailing unlocked star / completion
                                        if (completedLevels == 8) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(20.dp)
                                                    .background(SunYellow, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("👑", fontSize = 10.sp)
                                            }
                                        } else if (completedLevels > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .background(ForestGreen, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "$completedLevels/8",
                                                    fontSize = 9.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = letterData.fullNamePersian,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepOwlBlue
                                    )
                                    Text(
                                        text = letterData.mainWordEmoji,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeStatsItem(icon: String, value: String, containerColor: Color) {
    Box(
        modifier = Modifier
            .background(containerColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .border(1.5.dp, containerColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
        }
    }
}

// Store Screen
@Composable
fun StoreScreen(viewModel: GameViewModel) {
    val activeProfile by viewModel.activeProfile.collectAsState()
    val unlockedItems by viewModel.unlockedCollectables.collectAsState()
    val profile = activeProfile ?: return

    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.HomeMap) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "به عقب", tint = DeepOwlBlue)
            }
            Text(
                "فروشگاه جوایز جادویی 🧙‍♂️",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOwlBlue
            )
            Box(
                modifier = Modifier
                    .background(SunYellow, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("🪙 ${profile.coins}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
            }
        }

        Text(
            "سکه‌هایی را که با بازی کردن به‌دست آورده‌ای خرج خرید حیوانات جادویی کن و شهر الفبا رو شلوغ‌تر کن!",
            fontSize = 14.sp,
            color = SoftGray,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Notification alert
        snackbarMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Text(
                    text = msg,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
            LaunchedEffect(msg) {
                kotlinx.coroutines.delay(2500)
                snackbarMessage = null
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(CollectablesData.items) { item ->
                val isUnlocked = unlockedItems.any { it.collectableId == item.id }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CleanWhite),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(item.emoji, fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.namePersian, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                        Text(item.nameEnglish, fontSize = 12.sp, color = SoftGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("حرف مرتبط: ${item.letter}", fontSize = 13.sp, color = MagicBlue)
                        Spacer(modifier = Modifier.height(12.dp))

                        if (isUnlocked) {
                            Button(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(containerColor = SoftGray),
                                shape = RoundedCornerShape(10.dp),
                                enabled = false,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("خریداری شده ✅", fontSize = 12.sp, color = Color.White)
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.performPurchase(
                                        item = item,
                                        onSuccess = {
                                            snackbarMessage = "تبریک! ${item.namePersian} با موفقیت آزاد شد! 🎉"
                                        },
                                        onError = {
                                            snackbarMessage = "سکه نداری مارمولک دانا! بیشتر بازی کن! 🪙"
                                        }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RewardCoral),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(" خرید با ${item.coinCost} 🪙", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Parental Dashboard Screen
@Composable
fun ParentDashboardScreen(viewModel: GameViewModel) {
    val activeProfile by viewModel.activeProfile.collectAsState()
    val progressList by viewModel.letterProgress.collectAsState()
    val logs by viewModel.activityLogs.collectAsState()

    var isLocked by remember { mutableStateOf(true) }
    var mathNum1 by remember { mutableStateOf((3..9).random()) }
    var mathNum2 by remember { mutableStateOf((2..8).random()) }
    var userAnswer by remember { mutableStateOf("") }
    var lockError by remember { mutableStateOf(false) }

    val profile = activeProfile ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.HomeMap) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "عقب", tint = DeepOwlBlue)
            }
            Text(
                "داشبورد نظارت والدین 👨‍👩‍👧‍👦",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOwlBlue
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        if (isLocked) {
            // Parental Lock screen math verification
            Card(
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🔒 بخش والـدیـن قـفل اسـت", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "برای اطمینان از دسترسی مطمئن و جلوگیری از بازیگوشی کودکان، لطفا حاصل جمع ریاضی زیر را وارد کنید:",
                        fontSize = 14.sp,
                        color = SoftGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "$mathNum1 + $mathNum2 = ؟",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = RewardCoral
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = userAnswer,
                        onValueChange = { userAnswer = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("پاسخ") },
                        modifier = Modifier.width(120.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (lockError) {
                        Text("❌ پاسخ اشتباه است. دوباره حساب کنید!", color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val correct = mathNum1 + mathNum2
                            if (userAnswer.trim().toIntOrNull() == correct) {
                                isLocked = false
                            } else {
                                lockError = true
                                mathNum1 = (3..9).random()
                                mathNum2 = (2..8).random()
                                userAnswer = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(0.6f)
                    ) {
                        Text("باز کردن قفل داشبورد", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Unlocked metrics
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ForestGreen.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📊", fontSize = 42.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("پراگرس یادگیری ${profile.name}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                                Text("سن کودک: ${profile.age} سال • سطح بازی: ${profile.level}", fontSize = 13.sp, color = DeepOwlBlue.copy(alpha = 0.8f))
                            }
                        }
                    }
                }

                // Overall progress statistics
                item {
                    val finishedCount = progressList.count { it.levelsCompleted == 8 }
                    val startedCount = progressList.count { it.levelsCompleted in 1..7 }
                    val totalMastery = if (progressList.isNotEmpty()) progressList.sumOf { it.masteryPercentage } / 32 else 0

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CleanWhite),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.shadow(2.dp, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("وضعیت کلی حروف فارسی", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("حروف کاملا احیا شده", fontSize = 13.sp, color = SoftGray)
                                    Text("$finishedCount از ۳۲ حرف", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                                }
                                Column {
                                    Text("حروف در حال تمرین", fontSize = 13.sp, color = SoftGray)
                                    Text("$startedCount حرف", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MagicBlue)
                                }
                                Column {
                                    Text("میانگین تسلط کل", fontSize = 13.sp, color = SoftGray)
                                    Text("$totalMastery٪", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SunYellow)
                                }
                            }
                        }
                    }
                }

                // Weak vs strong letters
                item {
                    val strong = progressList.filter { it.masteryPercentage >= 70 }.map { it.letter }
                    val weak = progressList.filter { it.masteryPercentage in 1..69 }.map { it.letter }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CleanWhite),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.shadow(2.dp, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("تحلیل نقاط قوت و ضعف الفبا", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                            Spacer(modifier = Modifier.height(12.dp))

                            Text("حروف قوی (تسلط بالای ۷۰٪):", fontSize = 13.sp, color = ForestGreen, fontWeight = FontWeight.Bold)
                            if (strong.isEmpty()) {
                                Text("هنوز ثبت نشده است", fontSize = 12.sp, color = SoftGray, modifier = Modifier.padding(vertical = 4.dp))
                            } else {
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    strong.take(8).forEach { letter ->
                                        Box(
                                            modifier = Modifier
                                                .background(ForestGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(letter, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("حروف نیازمند تمرین بیشتر:", fontSize = 13.sp, color = RewardCoral, fontWeight = FontWeight.Bold)
                            if (weak.isEmpty()) {
                                Text("عالی! هیچ حرف ضعیفی ثبت نشده است", fontSize = 12.sp, color = SoftGray, modifier = Modifier.padding(vertical = 4.dp))
                            } else {
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    weak.take(8).forEach { letter ->
                                        Box(
                                            modifier = Modifier
                                                .background(RewardCoral.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(letter, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RewardCoral)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Log details
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CleanWhite),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.shadow(2.dp, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("تاریخچه زمانی و روزانه فعالیت‌ها", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                            Spacer(modifier = Modifier.height(12.dp))

                            if (logs.isEmpty()) {
                                Text("ثبت استفاده روزانه هنوز بارگذاری نشده است", fontSize = 13.sp, color = SoftGray)
                            } else {
                                logs.forEach { log ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(log.dateString, fontSize = 13.sp, color = DeepOwlBlue)
                                        Text("زمان अभ्यास: ${log.durationSeconds} ثانیه", fontSize = 13.sp, color = ForestGreen)
                                        Text("تمرین: ${log.lettersPracticedCount} بار", fontSize = 13.sp, color = MagicBlue)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { viewModel.navigateTo(GameScreen.Settings) },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepOwlBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تنظیمات برنامه ⚙️", color = Color.White)
                    }
                }
            }
        }
    }
}

// Settings and About screen
@Composable
fun SettingsScreen(viewModel: GameViewModel) {
    val soundEnabled by viewModel.soundEnabled.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.ParentDashboard) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "عقب", tint = DeepOwlBlue)
            }
            Text(
                "تنظیمات و درباره بازی ⚙️",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOwlBlue
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CleanWhite),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("تنظیمات صوتی", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("موسیقی متن و راهنمای صوتی", fontSize = 14.sp, color = DeepOwlBlue)
                        Text(if (soundEnabled) "پخش صدا روشن است" else "صدا قطع گردیده است", fontSize = 12.sp, color = SoftGray)
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { viewModel.toggleSound() },
                        colors = SwitchDefaults.colors(checkedThumbColor = ForestGreen)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CleanWhite),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("رعایت حریم خصوصی کودک (Safe Child Mode)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "این بازی دارای نشان استاندارد حفاظت کودک (COPPA) است. هیچگونه تبلیغ تجاری، درگاه پرداخت خطرناک، مرورگر اینترنتی داخلی، یا ارسال داده به بیرون برنامه وجود ندارد. فضایی کاملا مطمئن برای بازی فرزندان دلبر شما.",
                    fontSize = 13.sp,
                    color = SoftGray,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CleanWhite),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("تـوسـعـه‌دهنـدگـان", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                Spacer(modifier = Modifier.height(8.dp))
                Text("نام بازی: شهر الفبا (Alphabet City)", fontSize = 14.sp, color = DeepOwlBlue)
                Text("توضیحات: یادگیری الفبای فارسی با مربی هوش مصنوعی استاد جغد دانا و ۲۵۶ چالش تعاملی جذاب.", fontSize = 12.sp, color = SoftGray)
                Text("تکنولوژی: Android Jetpack Compose Native", fontSize = 12.sp, color = SoftGray)
                Spacer(modifier = Modifier.height(12.dp))
                Text("ساخته شده با عشق برای فرزندان ایران‌زمین ❤️", fontSize = 13.sp, color = RewardCoral, fontWeight = FontWeight.Bold)
            }
        }
    }
}
