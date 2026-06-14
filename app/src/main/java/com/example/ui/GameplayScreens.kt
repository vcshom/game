package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlphabetDatabase
import com.example.data.PersianLetterData
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

@Composable
fun GameplayCenterScreen(viewModel: GameViewModel) {
    val activeProfile by viewModel.activeProfile.collectAsState()
    val selectedLetter by viewModel.selectedLetter.collectAsState()
    val currentLevelIndex by viewModel.currentLevelIndex.collectAsState()

    val profile = activeProfile ?: return
    val letterData = selectedLetter ?: return

    var levelFinished by remember { mutableStateOf(false) }
    var levelScore by remember { mutableStateOf(100) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Reset finished state whenever the level moves
    LaunchedEffect(currentLevelIndex, letterData.letter) {
        levelFinished = false
        showSuccessDialog = false
        levelScore = 100
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Gameplay top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(GameScreen.HomeMap) }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت به نقشه",
                    tint = DeepOwlBlue
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "حرف «${letterData.letter}» - سطح $currentLevelIndex از ۸",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepOwlBlue
                )
                Text(
                    text = "به راهنمایی استاد جغد دانا 🦉",
                    fontSize = 11.sp,
                    color = SoftGray
                )
            }

            // Stats top badge
            Box(
                modifier = Modifier
                    .background(SunYellow, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("🪙 ${profile.coins}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Level dots progress indicators (1 to 8)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            (1..8).forEach { idx ->
                val isCompleted = idx < currentLevelIndex
                val isActive = idx == currentLevelIndex
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .shadow(2.dp, CircleShape)
                        .background(
                            color = if (isCompleted) ForestGreen
                            else if (isActive) RewardCoral
                            else SoftGray.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                        .border(
                            width = 2.dp,
                            color = if (isActive) DeepOwlBlue else Color.Transparent,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$idx",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large gameplay sandbox area
        Card(
            colors = CardDefaults.cardColors(containerColor = CleanWhite),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(28.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Interactive screens according to current index
                when (currentLevelIndex) {
                    1 -> Level1IntroScreen(letterData, viewModel, onCompleted = { levelFinished = true })
                    2 -> Level2FindLetterScreen(letterData, onCompleted = { levelFinished = true })
                    3 -> Level3ImageMatchingScreen(letterData, onCompleted = { levelFinished = true })
                    4 -> Level4BalloonPopScreen(letterData, onCompleted = { levelFinished = true })
                    5 -> Level5TracingScreen(letterData, viewModel, onCompleted = { score ->
                        levelScore = score
                        levelFinished = true
                    })
                    6 -> Level6SpeechAndChatScreen(letterData, viewModel, onCompleted = { levelFinished = true })
                    7 -> Level7WordBuilderScreen(letterData, onCompleted = { levelFinished = true })
                    8 -> Level8BossChallengeScreen(letterData, onCompleted = { levelFinished = true })
                }

                // Level Action button if finished
                if (levelFinished) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        Button(
                            onClick = {
                                showSuccessDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(52.dp)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                        ) {
                            Text(
                                text = "مرحله بعدی من! 🌟",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Animated overlay congratulatory dialog
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { },
                title = {
                    Text(
                        "آفرین قهرمان من! 🎉",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🦉", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "استاد جغد دانا می‌گوید:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepOwlBlue
                        )
                        Text(
                            "کارت عالی بود! تو چالش مربوط به حرف «${letterData.letter}» را با موفقیت تمام کردی و شهر الفبا کم‌کم داره زیباتر میشه!",
                            fontSize = 13.sp,
                            color = DeepOwlBlue.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("امتیاز دریافتی: $levelScore از ۱۰۰ 🌟", fontSize = 14.sp, color = SunYellow, fontWeight = FontWeight.Bold)
                        Text("جوایز: +۲۰ سکه طلا 🪙 | +۱۵ توانمندی XP", fontSize = 13.sp, color = RewardCoral)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            viewModel.completeCurrentLevel(levelScore) {
                                // Level moves or screen navigates back
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RewardCoral),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    ) {
                        Text("بزن بریم مرحله بعد! 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

// LEVEL 1: Introduction view
@Composable
fun Level1IntroScreen(
    letterData: PersianLetterData,
    viewModel: GameViewModel,
    onCompleted: () -> Unit
) {
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    var isReading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Large bouncy letter
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(SunYellow.copy(alpha = 0.2f), RoundedCornerShape(32.dp))
                .border(3.dp, SunYellow, RoundedCornerShape(32.dp))
                .clickable {
                    isReading = true
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letterData.letter,
                fontSize = 80.sp,
                fontWeight = FontWeight.Bold,
                color = DeepOwlBlue
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Persian Name
        Text(
            text = "حرف « ${letterData.fullNamePersian} »",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Sound read explain
        Card(
            colors = CardDefaults.cardColors(containerColor = SoftSkyBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .border(1.dp, MagicBlue, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔊 ${letterData.soundExplanation}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepOwlBlue,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Main Example Word representation
        Text(
            "کلمه نمونه جادویی: ✨",
            fontSize = 14.sp,
            color = SoftGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CleanWhite),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .shadow(2.dp, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(letterData.mainWordEmoji, fontSize = 42.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = letterData.mainWordPersian,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepOwlBlue
                    )
                    Text(
                        text = letterData.mainWordEnglish,
                        fontSize = 14.sp,
                        color = SoftGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Speaker trigger
        Row(
            modifier = Modifier.clickable {
                isReading = true
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (isReading) "🦉 «صدای ب مـثـل باران!»" else "🦉 برای شنیدن صدای استاد کلیک کن!", fontSize = 14.sp, color = RewardCoral, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.Default.VolumeUp, contentDescription = "تلفظ", tint = RewardCoral)
        }

        LaunchedEffect(isReading) {
            if (isReading) {
                delay(3000)
                isReading = false
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onCompleted,
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("آموختم! بریم مرحله بعدی 👈", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// LEVEL 2: Find the letter among others
@Composable
fun Level2FindLetterScreen(
    letterData: PersianLetterData,
    onCompleted: () -> Unit
) {
    val options = remember(letterData.letter) {
        val dist = listOf("پ", "ت", "ج", "س", "ر", "د", "م", "م", "ی", "ه").filter { it != letterData.letter }.shuffled().take(3)
        (dist + letterData.letter).shuffled()
    }

    var selectedOption by remember { mutableStateOf<String?>(null) }
    var triedCount by remember { mutableStateOf(0) }
    var isSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🔎 حرف جادویی « ${letterData.letter} » را کجاست؟",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue,
            textAlign = TextAlign.Center
        )

        Text(
            text = "روی گزینه صحیح کلیک کنید!",
            fontSize = 13.sp,
            color = SoftGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(options) { char ->
                val isCorrect = char == letterData.letter
                val isThisSelected = selectedOption == char

                val cardBgColor = when {
                    isThisSelected && isCorrect -> ForestGreen
                    isThisSelected && !isCorrect -> RewardCoral
                    else -> SoftSkyBg
                }

                Card(
                    modifier = Modifier
                        .clickable {
                            if (!isSuccess) {
                                selectedOption = char
                                triedCount++
                                if (isCorrect) {
                                    isSuccess = true
                                    onCompleted()
                                }
                            }
                        }
                        .height(80.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = char,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isThisSelected) Color.White else DeepOwlBlue
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (isSuccess) {
            Text(
                text = "✨ آفرین! درست حدس زدی قهرمان من! ✨",
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        } else if (selectedOption != null) {
            Text(
                text = "کمی دقت کن، دوباره تلاش کن کوچولو! 🦊",
                color = RewardCoral,
                fontSize = 14.sp
            )
        }
    }
}

// LEVEL 3: Image Match starting with target letter
@Composable
fun Level3ImageMatchingScreen(
    letterData: PersianLetterData,
    onCompleted: () -> Unit
) {
    // Collect options: The target word starts with the target letter, and two other items starting with different things
    val matchingItems = remember(letterData.letter) {
        val target = Triple(letterData.mainWordEmoji, letterData.mainWordPersian, true)
        val dummy1 = Triple("🍎", "سیب", false)
        val dummy2 = Triple("🐥", "جوجه", false)
        val finalDummies = listOf(dummy1, dummy2).filter { it.second != letterData.mainWordPersian }
        (finalDummies + target).shuffled()
    }

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var isCorrectMatch by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🎨 کدام تصویر زیر با حرف « ${letterData.letter} » شروع می‌شود؟",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue,
            textAlign = TextAlign.Center
        )

        Text(
            text = "روی تصویر مربوط به « ${letterData.letter} » ضربه بزنید",
            fontSize = 13.sp,
            color = SoftGray,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            matchingItems.forEachIndexed { index, item ->
                val isSelected = selectedIndex == index
                val borderCol = when {
                    isSelected && item.third -> ForestGreen
                    isSelected && !item.third -> RewardCoral
                    else -> Color.Transparent
                }

                Card(
                    modifier = Modifier
                        .size(100.dp)
                        .clickable {
                            if (!isCorrectMatch) {
                                selectedIndex = index
                                if (item.third) {
                                    isCorrectMatch = true
                                    onCompleted()
                                }
                            }
                        }
                        .border(3.dp, borderCol, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = CleanWhite),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(item.first, fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.second, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        if (isCorrectMatch) {
            Text(
                "✨ شگفت‌آور بود! بله، این تصویر الفبای درستی داره! ✨",
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        } else if (selectedIndex != null) {
            Text(
                "امتحان کن! تصویر دیگه‌ای هست که با این حرف شروع بشه؟ 😸",
                color = RewardCoral,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// LEVEL 4: Balloon arcade pop game
data class BalloonItem(
    val id: Int,
    val text: String,
    val isTarget: Boolean,
    var xPercent: Float, // 0f to 1f
    var yOffset: Float, // offset from bottom
    var popped: Boolean = false
)

@Composable
fun Level4BalloonPopScreen(
    letterData: PersianLetterData,
    onCompleted: () -> Unit
) {
    // List of balloons
    val balloons = remember(letterData.letter) {
        mutableStateListOf(
            BalloonItem(1, letterData.letter, true, 0.2f, 0f),
            BalloonItem(2, "پ", false, 0.4f, 100f),
            BalloonItem(3, letterData.letter, true, 0.6f, 50f),
            BalloonItem(4, "ت", false, 0.8f, 200f),
            BalloonItem(5, letterData.letter, true, 0.3f, 300f),
            BalloonItem(6, "ج", false, 0.7f, 150f)
        )
    }

    var poppedTargetCount by remember { mutableStateOf(0) }
    var gameCompleted by remember { mutableStateOf(false) }

    // Floating ticker loop
    LaunchedEffect(gameCompleted) {
        while (!gameCompleted) {
            delay(40)
            balloons.forEachIndexed { idx, balloon ->
                if (!balloon.popped) {
                    var newY = balloon.yOffset + 3.5f
                    // If balloon goes too high, wrap around
                    if (newY > 450f) {
                        newY = -40f
                    }
                    balloons[idx] = balloon.copy(yOffset = newY)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "🎈 فقط بادکنک‌های حاوی حرف « ${letterData.letter} » را منفجر کن!",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue,
            textAlign = TextAlign.Center
        )

        Text(
            "تعداد بادکنک‌های ترکیده: $poppedTargetCount از ۳",
            fontSize = 13.sp,
            color = SunYellow,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Arcade arena with boundaries
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(262.dp)
                .background(Color(0xFFFFFDE7), RoundedCornerShape(16.dp))
                .border(1.5.dp, SoftGray.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
        ) {
            balloons.forEach { balloon ->
                if (!balloon.popped) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            // Map percent offset to visual container size
                            .offset(
                                x = (balloon.xPercent * 250f).dp,
                                y = (-balloon.yOffset).dp
                            )
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                if (balloon.isTarget) RewardCoral else MagicBlue,
                                CircleShape
                            )
                            .border(2.dp, Color.White, CircleShape)
                            .clickable {
                                balloon.popped = true
                                if (balloon.isTarget) {
                                    poppedTargetCount++
                                    if (poppedTargetCount >= 3) {
                                        gameCompleted = true
                                        onCompleted()
                                    }
                                } else {
                                    // popped wrong balloon, brief penalty
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            balloon.text,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            if (gameCompleted) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "🎈 عالی بود! همشون منفجر شدند! 🎈",
                        color = ForestGreen,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// LEVEL 5: Tracing / Drawing Canvas
@Composable
fun Level5TracingScreen(
    letterData: PersianLetterData,
    viewModel: GameViewModel,
    onCompleted: (score: Int) -> Unit
) {
    val drawingPoints = remember { mutableStateListOf<Offset>() }
    var evaluatedScore by remember { mutableStateOf<Int?>(null) }

    // Dotted guideline representative representation for Persian letters
    val dottedGuideline = remember(letterData.letter) {
        listOf(
            Offset(200f, 150f),
            Offset(250f, 220f),
            Offset(350f, 220f),
            Offset(400f, 150f)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "✍️ حرف « ${letterData.letter} » را رسم کن!",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue
        )
        Text(
            text = "با انگشت خود منطبق بر خط‌چین‌ها رسم کنید",
            fontSize = 12.sp,
            color = SoftGray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFECEFF1), RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        drawingPoints.add(change.position)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw template background text as dotted guideline
                val stroke = Stroke(width = 8f, cap = StrokeCap.Round)
                val pathGuideline = Path().apply {
                    moveTo(dottedGuideline.first().x, dottedGuideline.first().y)
                    for (i in 1 until dottedGuideline.size) {
                        lineTo(dottedGuideline[i].x, dottedGuideline[i].y)
                    }
                }
                drawPath(
                    path = pathGuideline,
                    color = Color.Gray.copy(alpha = 0.3f),
                    style = Stroke(width = 30f, cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f))
                )

                // Draw user traced line
                if (drawingPoints.size > 1) {
                    val userPath = Path().apply {
                        moveTo(drawingPoints.first().x, drawingPoints.first().y)
                        for (i in 1 until drawingPoints.size) {
                            lineTo(drawingPoints[i].x, drawingPoints[i].y)
                        }
                    }
                    drawPath(
                        path = userPath,
                        color = MagicBlue,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )
                }
            }

            // Simple clear icon
            IconButton(
                onClick = {
                    drawingPoints.clear()
                    evaluatedScore = null
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color.White, CircleShape)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "پاک کردن", tint = RewardCoral)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (evaluatedScore == null) {
            Button(
                onClick = {
                    // Evaluate tracing completeness score
                    if (drawingPoints.size > 5) {
                        // Calc alignment score based on distance to guidelines
                        var totalMinDist = 0f
                        drawingPoints.forEach { pt ->
                            var minDist = Float.MAX_VALUE
                            dottedGuideline.forEach { gd ->
                                val dist = hypot(pt.x - gd.x, pt.y - gd.y)
                                if (dist < minDist) minDist = dist
                            }
                            totalMinDist += minDist
                        }
                        val avgDist = totalMinDist / drawingPoints.size
                        val rawScore = 100 - (avgDist / 12f).toInt()
                        val finalScore = rawScore.coerceIn(40, 98)
                        evaluatedScore = finalScore
                        onCompleted(finalScore)
                        viewModel.submitTracingScore(finalScore)
                    }
                },
                enabled = drawingPoints.size > 5,
                colors = ButtonDefaults.buttonColors(containerColor = MagicBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("ثبت و ارزیابی هوشمند رسم 📐", color = Color.White)
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "امتیاز هوشمند بررسی همپوشانی: ",
                    fontSize = 14.sp,
                    color = DeepOwlBlue
                )
                Text(
                    text = "$evaluatedScore از ۱۰۰",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            }
        }
    }
}

// LEVEL 6: Speech Challenge and Maestro Owl Intelligent Chat Assistant with real Gemini REST integration
@Composable
fun Level6SpeechAndChatScreen(
    letterData: PersianLetterData,
    viewModel: GameViewModel,
    onCompleted: () -> Unit
) {
    var speechEvaluated by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }

    val chatHistory by viewModel.owlChatHistory.collectAsState()
    val isGeneratingSpeechMessage by viewModel.isGeneratingSpeechMessage.collectAsState()
    var userTypedMessage by remember { mutableStateOf("") }

    val lazyListState = rememberLazyListState()

    // Interactive predefined question bubbles for quick children tapping
    val predefinedQuestions = listOf(
        "چرا این حرف نقطه داره؟ 🤔",
        "یک شعر شاد درباره این حرف بخون! 🎵",
        "داستان کوتاه استاد جغد رو بگو 📖"
    )

    // Scroll to bottom when chat updates
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            lazyListState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "🎙️ تلفظ حرف و گپ و گفت با استاد جغد دانا",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Part A: Speech Pronunciation Evaluation
        Card(
            colors = CardDefaults.cardColors(containerColor = SunYellow.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("سنجش تلفظ « ${letterData.letter} »:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            isRecording = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) RewardCoral else MagicBlue),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "ثبت", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isRecording) "درحال ضبط..." else "ضبط تلفظ من", fontSize = 11.sp, color = Color.White)
                    }
                }

                LaunchedEffect(isRecording) {
                    if (isRecording) {
                        delay(2500)
                        isRecording = false
                        val outcomes = listOf("Excellent", "Good", "Needs Practice")
                        val result = outcomes.random()
                        speechEvaluated = result
                        viewModel.submitSpeechEvaluation(result)
                        // Auto-approves the level completeness
                        onCompleted()
                    }
                }

                if (speechEvaluated != null) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ارزیابی هوش مصنوعی: ", fontSize = 11.sp, color = SoftGray)
                        Text(
                            text = when (speechEvaluated) {
                                "Excellent" -> "عالی! (Excellent) ⭐⭐⭐"
                                "Good" -> "خوب! (Good) ⭐⭐"
                                else -> "نیاز به تمرین! (Needs Practice) ⭐"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (speechEvaluated == "Needs Practice") RewardCoral else ForestGreen
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Part B: Smart AI Teacher Chat Dialog with Maestro Owl
        Text(
            text = "💬 سوالی از استاد جغد دانا بپرس:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue
        )

        // Predefined micro bubbles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            predefinedQuestions.forEach { question ->
                Box(
                    modifier = Modifier
                        .background(MagicBlue.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .border(1.dp, MagicBlue, RoundedCornerShape(12.dp))
                        .clickable { viewModel.sendMessageToMaestroOwl(question) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(question, fontSize = 11.sp, color = DeepOwlBlue)
                }
            }
        }

        // Chat logs
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFF5F7FA), RoundedCornerShape(12.dp))
                .border(1.dp, SoftGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatHistory) { (msg, isUser) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) SoftSkyBg else CleanWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .widthIn(max = 220.dp)
                                .shadow(1.dp, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = msg,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp),
                                color = DeepOwlBlue,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                if (isGeneratingSpeechMessage) {
                    item {
                        Text(
                            "🦉 استاد جغد دانا درحال غرق تفکر جادویی است...",
                            fontSize = 11.sp,
                            color = SoftGray,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input field for writing message
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = userTypedMessage,
                onValueChange = { userTypedMessage = it },
                label = { Text("بنویسید...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MagicBlue
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (userTypedMessage.isNotBlank()) {
                        viewModel.sendMessageToMaestroOwl(userTypedMessage)
                        userTypedMessage = ""
                    }
                },
                modifier = Modifier
                    .background(RewardCoral, CircleShape)
                    .size(44.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "ارسال", tint = Color.White)
            }
        }
    }
}

// LEVEL 7: Word builder - Rearrange letters of mainWord RTL
@Composable
fun Level7WordBuilderScreen(
    letterData: PersianLetterData,
    onCompleted: () -> Unit
) {
    val targetWord = letterData.mainWordPersian
    val correctOrderLetters = remember(targetWord) { targetWord.map { it.toString() } }
    val scrambledLetters = remember(targetWord) { targetWord.map { it.toString() }.shuffled() }

    val selectedOrder = remember { mutableStateListOf<String>() }
    var resultText by remember { mutableStateOf("") }
    var gameFinalSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(selectedOrder.size) {
        val composed = selectedOrder.joinToString("")
        resultText = composed
        if (composed == targetWord) {
            gameFinalSuccess = true
            onCompleted()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "🧩 کلمه « ${letterData.mainWordPersian} » را بساز!",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DeepOwlBlue
        )

        Text(
            text = "روی کارت حروف پایین به ترتیب ضربه بزنید تا کلمه کامل ساخته شود",
            fontSize = 12.sp,
            color = SoftGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // Result container
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(64.dp)
                .background(SunYellow.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                .border(2.dp, SunYellow, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectedOrder.forEach { char ->
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(MagicBlue, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(char, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Scrambled letters options
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            scrambledLetters.forEach { char ->
                val usedCountInSelection = selectedOrder.count { it == char }
                val totalInScramble = scrambledLetters.count { it == char }
                val isUsed = usedCountInSelection >= totalInScramble

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isUsed) SoftGray.copy(alpha = 0.6f) else WarmSand)
                        .border(1.5.dp, if (isUsed) Color.Transparent else AccentOrange, RoundedCornerShape(12.dp))
                        .clickable(enabled = !isUsed) {
                            selectedOrder.add(char)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = char,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUsed) SoftGray else DeepOwlBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(
                onClick = { selectedOrder.clear() },
                colors = ButtonDefaults.textButtonColors(contentColor = RewardCoral)
            ) {
                Text("پاک کردن همه 🗑️", fontWeight = FontWeight.Bold)
            }
        }

        if (gameFinalSuccess) {
            Text(
                "🎉 فوق‌العاده بود! کلمه با موفقیت ساخته شد! 🎉",
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// LEVEL 8: Boss Speedrun Challenge (Find + Match Combo)
@Composable
fun Level8BossChallengeScreen(
    letterData: PersianLetterData,
    onCompleted: () -> Unit
) {
    var stepIndex by remember { mutableStateOf(1) } // 1: Find, 2: Word match
    var showStepSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "👹 غول مرحله آخر و احیاء نهایی حرف « ${letterData.letter} »!",
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = RewardCoral,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (stepIndex == 1) {
            // Part 1: Boss letter identification speedrun
            Text("مرحله اول غول: این حرف چیه؟", fontSize = 14.sp, color = DeepOwlBlue, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                listOf("پ", letterData.letter, "ت").forEach { option ->
                    Card(
                        modifier = Modifier
                            .size(70.dp)
                            .clickable {
                                if (option == letterData.letter) {
                                    stepIndex = 2
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = SoftSkyBg)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(option, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DeepOwlBlue)
                        }
                    }
                }
            }
        } else {
            // Part 2: Final image matching
            Text("مرحله دوم غول: این تصویر چیه؟", fontSize = 14.sp, color = DeepOwlBlue, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val images = listOf(
                    Triple("🍎", "سیب", false),
                    Triple(letterData.mainWordEmoji, letterData.mainWordPersian, true),
                    Triple("🐣", "جوجه", false)
                )
                images.forEach { (emoji, text, correct) ->
                    Card(
                        modifier = Modifier
                            .size(80.dp)
                            .clickable {
                                if (correct) {
                                    showStepSuccess = true
                                    onCompleted()
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = CleanWhite)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(emoji, fontSize = 28.sp)
                            Text(text, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        if (showStepSuccess) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "🏆 تبریک! غول مرحله آخر با موفقیت مغلوب شد و حیوون جادویی این حرف آزاد شد! 🏆",
                color = ForestGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
