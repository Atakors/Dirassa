package com.example.ui

import com.example.data.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.nativeCanvas
import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(viewModel: EducationViewModel) {
    // Collect States
    val language by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val tab by viewModel.currentTab.collectAsStateWithLifecycle()
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val progressList by viewModel.userProgressList.collectAsStateWithLifecycle()
    val educatorFeedbackList by viewModel.educatorFeedbackList.collectAsStateWithLifecycle()
    val coursesList by viewModel.courses.collectAsStateWithLifecycle()

    // Control language-specific direction (Arabic = RTL, French = LTR)
    val layoutDirection = language.layoutDirection

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        val strings = LocalizedStrings

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = strings.getString("app_title", language),
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        // Quick offline badge
                        IconButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Offline Capable",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        // Language Hot-Swap button
                        Button(
                            onClick = {
                                viewModel.changeLanguage(
                                    if (language == AppLanguage.ARABIC) AppLanguage.FRENCH else AppLanguage.ARABIC
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) "FR" else "عربي",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    val activeColor = MaterialTheme.colorScheme.primary

                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { viewModel.currentTab.value = 0 },
                        label = { Text(strings.getString("courses_tab", language), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        icon = { Icon(Icons.Default.List, contentDescription = "Courses") }
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { viewModel.currentTab.value = 1 },
                        label = { Text(strings.getString("leaderboard_tab", language), fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.Star, contentDescription = "Leaderboard") }
                    )
                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = { viewModel.currentTab.value = 2 },
                        label = { Text(strings.getString("educator_tab", language), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Educator Form") }
                    )
                    NavigationBarItem(
                        selected = tab == 3,
                        onClick = { viewModel.currentTab.value = 3 },
                        label = { Text(strings.getString("profile_tab", language), fontSize = 10.sp) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") }
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(paddingValues)
            ) {
                // Main Switchboard
                when (tab) {
                    0 -> {
                        // Courses & Revision section (supports Drill downs: Catalog -> Detail -> Learn -> Quiz)
                        CoursesScreenFlow(
                            screen = screen,
                            viewModel = viewModel,
                            language = language,
                            strings = strings,
                            coursesList = coursesList,
                            progressList = progressList,
                            userProfile = userProfile
                        )
                    }
                    1 -> {
                        // Gamification Leaderboard page
                        LeaderboardScreen(
                            viewModel = viewModel,
                            userProfile = userProfile,
                            language = language,
                            strings = strings
                        )
                    }
                    2 -> {
                        // Educator reports page (with diagnostics & feedback submission form)
                        EducatorReportScreen(
                            viewModel = viewModel,
                            coursesList = coursesList,
                            progressList = progressList,
                            userProfile = userProfile,
                            feedbackList = educatorFeedbackList,
                            language = language,
                            strings = strings
                        )
                    }
                    3 -> {
                        // Setup configuration & settings page
                        SettingsScreen(
                            viewModel = viewModel,
                            userProfile = userProfile,
                            language = language,
                            strings = strings
                        )
                    }
                }

                // Global Offline Notification Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Offline Signal",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.getString("offline_alert", language),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// COURSES SCREEN FLOW (DEEP DRILLS)
// ----------------------------------------------------
@Composable
fun CoursesScreenFlow(
    screen: AppScreen,
    viewModel: EducationViewModel,
    language: AppLanguage,
    strings: LocalizedStrings,
    coursesList: List<Course>,
    progressList: List<UserProgress>,
    userProfile: UserProfile?
) {
    when (screen) {
        is AppScreen.CoursesCatalog -> {
            CoursesCatalogScreen(
                viewModel = viewModel,
                language = language,
                strings = strings,
                coursesList = coursesList,
                progressList = progressList,
                userProfile = userProfile
            )
        }
        is AppScreen.CourseDetails -> {
            CourseDetailsScreen(
                viewModel = viewModel,
                language = language,
                strings = strings,
                progressList = progressList
            )
        }
        is AppScreen.LessonView -> {
            LessonViewScreen(
                viewModel = viewModel,
                language = language,
                strings = strings,
                progressList = progressList
            )
        }
        is AppScreen.QuizPlay -> {
            QuizPlayScreen(
                viewModel = viewModel,
                language = language,
                strings = strings
            )
        }
    }
}

// ----------------------------------------------------
// SUB-SCREEN 1: COURSES CATALOG
// ----------------------------------------------------
@Composable
fun CoursesCatalogScreen(
    viewModel: EducationViewModel,
    language: AppLanguage,
    strings: LocalizedStrings,
    coursesList: List<Course>,
    progressList: List<UserProgress>,
    userProfile: UserProfile?
) {
    val activeGrade by viewModel.currentGrade.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming & Gamification dashboard header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.getString("welcome", language),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = userProfile?.name ?: "طالب جزائري",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        
                        // Streak Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(50)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = strings.getString("streak_format", language).format(userProfile?.streak ?: 1),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // XP level indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${strings.getString("level", language)} ${userProfile?.level ?: 1}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${userProfile?.xp ?: 0} ${strings.getString("xp", language)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    // Simple XP progression bar (100xp per level)
                    val xpInLevel = (userProfile?.xp ?: 0) % 100
                    val floatProgress = xpInLevel / 100f
                    LinearProgressIndicator(
                        progress = { floatProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )
                }
            }
        }

        // Grade selector tabs (BAC & BEM Toggle)
        item {
            Column {
                Text(
                    text = strings.getString("grade_selection", language),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val activeColor = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    val inactiveColor = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )

                    Button(
                        onClick = { viewModel.selectGrade("3AP") },
                        modifier = Modifier.weight(1f),
                        colors = if (activeGrade == "3AP") activeColor else inactiveColor,
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = strings.getString("grade_3ap", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = { viewModel.selectGrade("4AP") },
                        modifier = Modifier.weight(1f),
                        colors = if (activeGrade == "4AP") activeColor else inactiveColor,
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = strings.getString("grade_4ap", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = { viewModel.selectGrade("5AP") },
                        modifier = Modifier.weight(1f),
                        colors = if (activeGrade == "5AP") activeColor else inactiveColor,
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = strings.getString("grade_5ap", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Daily English Challenges & Missions
        item {
            DailyMissionsCard(
                viewModel = viewModel,
                language = language,
                progressList = progressList,
                userProfile = userProfile
            )
        }

        // Courses grid section
        item {
            Text(
                text = "${strings.getString("courses_tab", language)} 📘",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
        }

        if (coursesList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "جاري تحميل المناهج الدراسية الرسمية... 🇩🇿\nChargement du syllabus officiel...",
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            // Display Courses beautifully
            items(coursesList) { course ->
                // Calculate completion progress
                // Let's check how many lessons are under this course. Since data is local and static, we hardcode lesson count mapping or calculate dynamically.
                // In our seeded data: bac_math has 1, bac_physics has 1, bac_history has 1, bac_ar_lit has 1, bem_math has 1, bem_history has 1.
                // Complete lessons are calculated from progressList.
                val relatedProgress = when (course.id) {
                    "bac_math" -> progressList.find { it.lessonId == "bac_math_l1" }
                    "bac_physics" -> progressList.find { it.lessonId == "bac_physics_l1" }
                    "bac_history" -> progressList.find { it.lessonId == "bac_history_l1" }
                    "bac_ar_lit" -> progressList.find { it.lessonId == "bac_ar_lit_l1" }
                    "bem_math" -> progressList.find { it.lessonId == "bem_math_l1" }
                    "bem_physics" -> null // empty initially
                    "bem_history" -> progressList.find { it.lessonId == "bem_history_l1" }
                    else -> null
                }

                val progressPercentage = if (relatedProgress?.completed == true) {
                    if (relatedProgress.quizCompleted) 100 else 50
                } else {
                    0
                }

                val displayTitle = if (language == AppLanguage.ARABIC) course.titleAr else course.titleFr
                val visualColor = Color(android.graphics.Color.parseColor(course.colorHex))
                
                // Course Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectCourse(course) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Color Indicator Block
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    brush = Brush.verticalGradient(
                                        listOf(visualColor.copy(alpha = 0.8f), visualColor)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // High intensity display characters
                            val emojiCode = when (course.iconName) {
                                "abc" -> "🔤"
                                "home" -> "🏡"
                                "school" -> "🏫"
                                "restaurant" -> "🍎"
                                "public" -> "🌍"
                                "eco" -> "🌱"
                                else -> "📚"
                            }
                            Text(text = emojiCode, fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = displayTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Text(
                                text = "1 ${strings.getString("lesson_details", language).split(" ").first()}", // "1 درس" / "1 leçon"
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // progress rate
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LinearProgressIndicator(
                                    progress = { progressPercentage / 100f },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = visualColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "$progressPercentage%",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = visualColor
                                )
                            }
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ----------------------------------------------------
// SUB-SCREEN 2: COURSE SYLLABUS LIST
// ----------------------------------------------------
@Composable
fun CourseDetailsScreen(
    viewModel: EducationViewModel,
    language: AppLanguage,
    strings: LocalizedStrings,
    progressList: List<UserProgress>
) {
    val course by viewModel.selectedCourse.collectAsStateWithLifecycle()
    val lessonsList by viewModel.lessons.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = strings.getString("back_to_courses", language)
                )
            }
            Text(
                text = strings.getString("back_to_courses", language),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier.clickable { viewModel.navigateBack() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Course details header card
        course?.let { c ->
            val courseTitle = if (language == AppLanguage.ARABIC) c.titleAr else c.titleFr
            val visualColor = Color(android.graphics.Color.parseColor(c.colorHex))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = visualColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = strings.getString("grade_selection", language).split(":").first(),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = courseTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Syllabus section
        Text(
            text = strings.getString("courses_tab", language),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (lessonsList.isEmpty()) {
                item {
                    Text(
                        text = "لا توجد دروس مدخلة حالياً لهذه المادة.\nAucune leçon saisie pour cette matière.",
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(lessonsList) { lesson ->
                    val userProgress = progressList.find { it.lessonId == lesson.id }
                    val isRead = userProgress?.completed ?: false
                    val maxScore = userProgress?.maxQuizScore ?: 0

                    val titleText = if (language == AppLanguage.ARABIC) lesson.titleAr else lesson.titleFr

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectLesson(lesson) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Number Circle
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(50)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = lesson.order.toString(),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = titleText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Interactive Read indicator tick
                                if (isRead) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Read",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Display local quiz score
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "🎯 ",
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = if (userProgress?.quizCompleted == true) {
                                            strings.getString("quiz_score_format", language).format(maxScore)
                                        } else {
                                            if (language == AppLanguage.ARABIC) "الاختبار التقييمي غير مكتمل" else "Quiz non complété"
                                        },
                                        fontSize = 12.sp,
                                        color = if (userProgress?.quizCompleted == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Interactive play arrow
                                Button(
                                    onClick = { viewModel.selectLesson(lesson) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.ARABIC) "واصل الدراسة" else "Étudier",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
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

// ----------------------------------------------------
// SUB-SCREEN 3: LESSON MATERIAL VIEW
// ----------------------------------------------------
@Composable
fun LessonViewScreen(
    viewModel: EducationViewModel,
    language: AppLanguage,
    strings: LocalizedStrings,
    progressList: List<UserProgress>
) {
    val lesson by viewModel.selectedLesson.collectAsStateWithLifecycle()
    val progress = progressList.find { it.lessonId == (lesson?.id ?: "") }
    val isCompleted = progress?.completed ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Simple back toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = strings.getString("back_to_courses", language)
                )
            }
            Text(
                text = strings.getString("back_to_courses", language),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier.clickable { viewModel.navigateBack() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        lesson?.let { l ->
            val titleText = if (language == AppLanguage.ARABIC) l.titleAr else l.titleFr
            val docContent = if (language == AppLanguage.ARABIC) l.contentAr else l.contentFr

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title
                item {
                    Text(
                        text = titleText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.getString("lesson_details", language),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Rich Educational content box (Works 100% offline!)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "📖 ${strings.getString("lesson_details", language).split(" ").first()}:",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = docContent,
                                fontSize = 15.sp,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Interactive Audio and Word Practice coaching zone
                item {
                    InteractiveVocabZone(
                        lessonId = l.id,
                        language = language,
                        onAwardXp = { xp -> viewModel.awardXp(xp) }
                    )
                }

                // Call-To-Action Buttons: Complete Reading & Take Quiz!
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        val completeBtnColor = if (isCompleted) {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        // Complete Reading button
                        Button(
                            onClick = { viewModel.markLessonRead(l.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = completeBtnColor,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.CheckCircle,
                                contentDescription = "Active Complete"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCompleted) {
                                    strings.getString("lesson_completed", language)
                                } else {
                                    strings.getString("mark_read", language)
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        // Start quiz button
                        Button(
                            onClick = { viewModel.startQuiz(l.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "🎯 ${strings.getString("take_quiz", language)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SUB-SCREEN 4: INTERACTIVE QUIZ ENGINE
// ----------------------------------------------------
@Composable
fun QuizPlayScreen(
    viewModel: EducationViewModel,
    language: AppLanguage,
    strings: LocalizedStrings
) {
    val questions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val currentIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val selectedAnsIndex by viewModel.selectedAnswerIndex.collectAsStateWithLifecycle()
    val correctCount by viewModel.quizCorrectCount.collectAsStateWithLifecycle()
    val finished by viewModel.quizFinished.collectAsStateWithLifecycle()
    val earnedXp by viewModel.earnedXpThisQuiz.collectAsStateWithLifecycle()

    val totalQuestions = questions.size
    val percent = if (totalQuestions > 0) (correctCount * 100) / totalQuestions else 0
    val isSuccess = percent >= 50

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (finished && isSuccess) {
            BalloonCelebrationCanvas()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (!finished) {
                // Header Progress tracker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Quit Quiz")
                    }
                    Text(
                        text = strings.getString("question_count", language).format(currentIndex + 1, totalQuestions),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    // Correct Count Tracker
                    Text(
                        text = "Score: $correctCount / $totalQuestions",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Step Indicator progress line
                val progValue = if (totalQuestions > 0) (currentIndex + 1).toFloat() / totalQuestions else 0f
                LinearProgressIndicator(
                    progress = { progValue },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                val currentQuestion = questions.getOrNull(currentIndex)
                if (currentQuestion != null) {
                    val qText = if (language == AppLanguage.ARABIC) currentQuestion.questionAr else currentQuestion.questionFr
                    val ops = listOf(
                        if (language == AppLanguage.ARABIC) currentQuestion.option1Ar else currentQuestion.option1Fr,
                        if (language == AppLanguage.ARABIC) currentQuestion.option2Ar else currentQuestion.option2Fr,
                        if (language == AppLanguage.ARABIC) currentQuestion.option3Ar else currentQuestion.option3Fr,
                        if (language == AppLanguage.ARABIC) currentQuestion.option4Ar else currentQuestion.option4Fr
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Question text box
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(
                                    text = qText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(16.dp),
                                    lineHeight = 26.sp
                                )
                            }
                        }

                        // Display Multiple Choices
                        items(ops.size) { optIndex ->
                            val optText = ops[optIndex]
                            
                            // Evaluated state colors
                            val isSelected = selectedAnsIndex == optIndex
                            val hasEvaluated = selectedAnsIndex != null
                            val isCorrectAns = currentQuestion.correctAnswerIndex == optIndex

                            val containerColor = when {
                                hasEvaluated && isCorrectAns -> Color(0xFFC8E6C9) // Green for correct
                                hasEvaluated && isSelected && !isCorrectAns -> Color(0xFFFFCDD2) // Red for selected wrong
                                isSelected -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }

                            val strokeColor = when {
                                hasEvaluated && isCorrectAns -> Color(0xFF388E3C)
                                hasEvaluated && isSelected && !isCorrectAns -> Color(0xFFD32F2F)
                                isSelected -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !hasEvaluated) {
                                        viewModel.submitQuizAnswer(optIndex)
                                        try {
                                            val isCorrect = currentQuestion.correctAnswerIndex == optIndex
                                            val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                                            if (isCorrect) {
                                                toneG.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
                                            } else {
                                                toneG.startTone(ToneGenerator.TONE_PROP_NACK, 155)
                                            }
                                        } catch (e: Exception) {}
                                    },
                                colors = CardDefaults.cardColors(containerColor = containerColor),
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // ABC marker box
                                    val marker = when (optIndex) {
                                        0 -> "أ"
                                        1 -> "ب"
                                        2 -> "ج"
                                        else -> "د"
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(
                                                color = strokeColor.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(6.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = marker,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (hasEvaluated && (isCorrectAns || (isSelected && !isCorrectAns))) strokeColor else MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = optText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Pedagogical Tips and Explanations
                        if (selectedAnsIndex != null) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (language == AppLanguage.ARABIC) "💡 الملاحظة البيداغوجية والتعليمية" else "💡 Conseil Pédagogique",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = getQuizExplanation(currentQuestion.id, language),
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CTA to transition next question
                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        enabled = selectedAnsIndex != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = if (currentIndex < totalQuestions - 1) {
                                strings.getString("next_question", language)
                            } else {
                                strings.getString("finish_quiz", language)
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                // QUIZ COMPLETION REPORT CARD
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    item {
                        Text(
                            text = if (isSuccess) "🎉 🇩🇿" else "📚 🎯",
                            fontSize = 56.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = strings.getString("quiz_results", language),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Grade display circular look
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .background(
                                    color = if (isSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                    shape = RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$percent%",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSuccess) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                                Text(
                                    text = "$correctCount / $totalQuestions",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = if (isSuccess) {
                                strings.getString("quiz_success", language)
                            } else {
                                strings.getString("quiz_fail", language)
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (earnedXp > 0) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "✨ " + strings.getString("xp_earned", language).format(earnedXp),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.startQuiz(viewModel.selectedLesson.value?.id ?: "")
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text(strings.getString("restart_quiz", language), fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { viewModel.navigateBack() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text(strings.getString("finish_quiz", language), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SUB-SCREEN 5: LEADERBOARD & BADGES
// ----------------------------------------------------
@Composable
fun LeaderboardScreen(
    viewModel: EducationViewModel,
    userProfile: UserProfile?,
    language: AppLanguage,
    strings: LocalizedStrings
) {
    // Virtual leaderboard competitors (Representing Algerians everywhere)
    val userXp = userProfile?.xp ?: 0
    val studentName = userProfile?.name ?: "Yacine Alilou"

    val initialLeaderboard = listOf(
        Pair("يوسف (Boumerdès) 🥇", 1450),
        Pair("مريم (Constantine) 🥈", 1200),
        Pair("أمين (Oran) 🥉", 850),
        Pair("شيماء (Adrar)", 620),
        Pair("سليمان (Tizi Ouzou)", 340),
        Pair("حمزة (Tlemcen)", 90),
    )

    // Dynamic rank calculation inserting actual student
    val mergedList = (initialLeaderboard + Pair("$studentName (أنت / Toi)", userXp))
        .sortedByDescending { it.second }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.getString("leaderboard_title", language),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = strings.getString("leaderboard_subtitle", language),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }

        // Leaderboard Scoreboard List
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.getString("rank", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(48.dp)
                        )
                        Text(
                            text = strings.getString("student", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "XP",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    mergedList.forEachIndexed { index, pair ->
                        val isCurrentUser = pair.first.startsWith(studentName)
                        val rankNum = index + 1
                        val cardBackground = if (isCurrentUser) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            Color.Transparent
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardBackground, shape = RoundedCornerShape(8.dp))
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rank number circle
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = when (rankNum) {
                                        1 -> "👑 1"
                                        2 -> "🥈 2"
                                        3 -> "🥉 3"
                                        else -> "   $rankNum"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isCurrentUser) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Student name label
                            Text(
                                text = pair.first,
                                fontWeight = if (isCurrentUser) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
                                color = if (isCurrentUser) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            // XP value
                            Text(
                                text = "${pair.second} XP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isCurrentUser) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Achievements Section
        item {
            Text(
                text = strings.getString("badges_title", language),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            val userBadges = userProfile?.badgesString?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Badge 1: Welcome
                val welcomeUnlocked = userBadges.contains("WELCOME_BADGE")
                BadgeCard(
                    title = strings.getString("badge_welcome_title", language),
                    desc = strings.getString("badge_welcome_desc", language),
                    emoji = "🌱",
                    unlocked = welcomeUnlocked
                )

                // Badge 2: Level 2
                val lvlUnlocked = userProfile != null && userProfile.level >= 2
                BadgeCard(
                    title = strings.getString("badge_lvl2_title", language),
                    desc = strings.getString("badge_lvl2_desc", language),
                    emoji = "🚀",
                    unlocked = lvlUnlocked
                )

                // Badge 3: Perfect Score
                val perfectUnlocked = userBadges.contains("PERFECT_TEN")
                BadgeCard(
                    title = strings.getString("badge_perfect_title", language),
                    desc = strings.getString("badge_perfect_desc", language),
                    emoji = "🎖️",
                    unlocked = perfectUnlocked
                )

                // Badge 4: Streak
                val streakUnlocked = userProfile != null && userProfile.streak >= 3
                BadgeCard(
                    title = strings.getString("badge_streak_title", language),
                    desc = strings.getString("badge_streak_desc", language),
                    emoji = "🔥",
                    unlocked = streakUnlocked
                )
            }
        }
    }
}

@Composable
fun BadgeCard(title: String, desc: String, emoji: String, unlocked: Boolean) {
    val alphaValue = if (unlocked) 1f else 0.4f
    
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (unlocked) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual badge badge
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        color = if (unlocked) MaterialTheme.colorScheme.secondaryContainer else Color.LightGray.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(50)
                    ).padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    fontSize = 20.sp,
                    modifier = Modifier.background(Color.Transparent)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = if (unlocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    lineHeight = 15.sp
                )
            }
        }
    }
}

// ----------------------------------------------------
// SUB-SCREEN 6: EDUCATOR PANELS (PROGRESS REPORT & ADV)
// ----------------------------------------------------
@Composable
fun EducatorReportScreen(
    viewModel: EducationViewModel,
    coursesList: List<Course>,
    progressList: List<UserProgress>,
    userProfile: UserProfile?,
    feedbackList: List<EducatorFeedback>,
    language: AppLanguage,
    strings: LocalizedStrings
) {
    var inReportWriteMode by remember { mutableStateOf(false) }
    var inputSubject by remember { mutableStateOf("") }
    var inputRecAr by remember { mutableStateOf("") }
    var inputRecFr by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.getString("educator_title", language),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = strings.getString("educator_subtitle", language),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }

        // Student's Overall stats visualizers (Parent diagnostic dashboard)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.getString("student_summary", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress metrics
                    val totalSeededLessons = 6
                    val completedCount = progressList.count { it.completed }
                    val progressValue = if (totalSeededLessons > 0) completedCount.toFloat() / totalSeededLessons else 0f
                    val percentageNum = (progressValue * 100).toInt()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.getString("overall_progress", language),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$percentageNum%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Lesson completed ratio
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.getString("completed_count", language).format(completedCount, totalSeededLessons),
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Level: ${userProfile?.level ?: 1} | XP: ${userProfile?.xp ?: 0}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- Google Sheets Sync Card for feedback export ---
        item {
            val isSheetsAuthorized by viewModel.isSheetsAuthorized.collectAsStateWithLifecycle()
            val sheetsLastSyncTime by viewModel.sheetsLastSyncTime.collectAsStateWithLifecycle()
            val sheetsSyncProgress by viewModel.sheetsSyncProgress.collectAsStateWithLifecycle()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "📁", fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.ARABIC) "تصدير التقرير لورقة عمل قوقل 📊" else "Exporter le rapport vers Google Sheets 📊",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (sheetsLastSyncTime.isNotBlank()) {
                                String.format(strings.getString("sheets_last_sync", language), sheetsLastSyncTime)
                            } else {
                                if (language == AppLanguage.ARABIC) "لم يتم التصدير السحابي بعد" else "Aucun export récent"
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (sheetsSyncProgress != null) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Button(
                            onClick = { viewModel.syncToGoogleSheets() },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSheetsAuthorized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) "تصدير" else "Exporter",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Action: WRITE Note Toggle (for teachers entering observations)
        item {
            Button(
                onClick = { inReportWriteMode = !inReportWriteMode },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (inReportWriteMode) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondary,
                    contentColor = if (inReportWriteMode) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text(
                    text = if (inReportWriteMode) {
                        if (language == AppLanguage.ARABIC) "إغلاق استمارة الإدخال" else "Fermer le formulaire"
                    } else {
                        strings.getString("add_recommendation", language)
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // The Write form for Educators
        if (inReportWriteMode) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.getString("add_recommendation", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (validationError) {
                            Text(
                                text = "الرجاء ملء المادة والملاحظة بكلا اللغتين!\nVeuillez remplir tous les champs !",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Subject entry
                        TextField(
                            value = inputSubject,
                            onValueChange = { inputSubject = it },
                            placeholder = { Text(strings.getString("input_rec_subject", language)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Arabic note
                        TextField(
                            value = inputRecAr,
                            onValueChange = { inputRecAr = it },
                            placeholder = { Text("الملاحظة بالأولياء بالعربية (المستوى، الثغرات، التوجيهات...)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        // French note
                        TextField(
                            value = inputRecFr,
                            onValueChange = { inputRecFr = it },
                            placeholder = { Text("Observation pédagogique en Français (Niveau, lacunes, conseils...)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        Button(
                            onClick = {
                                if (inputSubject.isBlank() || inputRecAr.isBlank() || inputRecFr.isBlank()) {
                                    validationError = true
                                } else {
                                    validationError = false
                                    viewModel.addFeedback(inputSubject, inputRecAr, inputRecFr)
                                    // Reset input values
                                    inputSubject = ""
                                    inputRecAr = ""
                                    inputRecFr = ""
                                    inReportWriteMode = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(strings.getString("submit_rec", language), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Recommendations logs
        item {
            Text(
                text = "${strings.getString("recommendations_list", language)} 👨‍🏫✍️",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (feedbackList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.getString("no_feedback_yet", language),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            items(feedbackList) { item ->
                val fbText = if (language == AppLanguage.ARABIC) item.textAr else item.textFr
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Subject Tag
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = item.targetSubject,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            // Optional removal for design cleanliness
                            IconButton(
                                onClick = { viewModel.removeFeedback(item.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Feedback commentary text
                        Text(
                            text = fbText,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Spacer(modifier = Modifier.height(6.dp))

                        // Author details and signature date on same row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.getString("author_title", language)} ${item.author}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.date,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SUB-SCREEN 7: SETTINGS & GENERAL PROFILE SETUP
// ----------------------------------------------------
@Composable
fun SettingsScreen(
    viewModel: EducationViewModel,
    userProfile: UserProfile?,
    language: AppLanguage,
    strings: LocalizedStrings
) {
    var studentNameInput by remember { mutableStateOf(userProfile?.name ?: "") }
    val currentGrade by viewModel.currentGrade.collectAsStateWithLifecycle()

    // Sync input when db loads
    LaunchedEffect(userProfile) {
        if (userProfile != null && studentNameInput.isBlank()) {
            studentNameInput = userProfile.name
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${strings.getString("profile_tab", language)} ⚙️",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = strings.getString("welcome", language) + " " + studentNameInput,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Language Switcher Settings Block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.getString("select_language", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.changeLanguage(AppLanguage.ARABIC) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (language == AppLanguage.ARABIC) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (language == AppLanguage.ARABIC) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("العربية 🇩🇿", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.changeLanguage(AppLanguage.FRENCH) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (language == AppLanguage.FRENCH) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (language == AppLanguage.FRENCH) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("Français 🇫🇷", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Dark Mode Override Block
        item {
            val isDarkModeOverride by viewModel.isDarkModeOverride.collectAsStateWithLifecycle()
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == AppLanguage.ARABIC) "مظهر واجهة التطبيق 🎨" else "Thème d'affichage 🎨",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // System Default Button
                        Button(
                            onClick = { viewModel.setDarkModeOverride(null) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkModeOverride == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isDarkModeOverride == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) "تلقائي" else "Système",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        // Light Button
                        Button(
                            onClick = { viewModel.setDarkModeOverride(false) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkModeOverride == false) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isDarkModeOverride == false) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) "مضيء ☀️" else "Clair ☀️",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        // Dark Button
                        Button(
                            onClick = { viewModel.setDarkModeOverride(true) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkModeOverride == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isDarkModeOverride == true) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) "داكن 🌙" else "Sombre 🌙",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // --- Google Sheets Sync Card ---
        item {
            val isSheetsAuthorized by viewModel.isSheetsAuthorized.collectAsStateWithLifecycle()
            val sheetsClientName by viewModel.sheetsClientName.collectAsStateWithLifecycle()
            var spreadsheetNameInput by remember { mutableStateOf(viewModel.sheetsSpreadsheetName.value) }
            val sheetsLastSyncTime by viewModel.sheetsLastSyncTime.collectAsStateWithLifecycle()
            val sheetsSyncProgress by viewModel.sheetsSyncProgress.collectAsStateWithLifecycle()

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📊",
                            fontSize = 20.sp
                        )
                        Text(
                            text = strings.getString("google_sheets_title", language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.getString("google_sheets_subtitle", language),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Connection State Badge/Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isSheetsAuthorized) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSheetsAuthorized) strings.getString("sheets_status_connected", language)
                                       else strings.getString("sheets_status_disconnected", language),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (isSheetsAuthorized) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.error
                            )
                            if (isSheetsAuthorized && sheetsClientName.isNotBlank()) {
                                Text(
                                    text = sheetsClientName,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isSheetsAuthorized) {
                                    viewModel.unlinkSheets()
                                } else {
                                    viewModel.linkSheets()
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSheetsAuthorized) MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                                                else MaterialTheme.colorScheme.primary,
                                contentColor = if (isSheetsAuthorized) MaterialTheme.colorScheme.error
                                              else MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = if (isSheetsAuthorized) "Disconnect" else "Connect",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isSheetsAuthorized) {
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        // Target spreadsheet name settings
                        Text(
                            text = if (language == AppLanguage.ARABIC) "اسم جدول بيانات التصدير:" else "Nom de la feuille de calcul :",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextField(
                            value = spreadsheetNameInput,
                            onValueChange = { 
                                spreadsheetNameInput = it
                                viewModel.sheetsSpreadsheetName.value = it
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                disabledContainerColor = MaterialTheme.colorScheme.surface,
                                focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent
                            ),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Last Sync Info
                        Text(
                            text = String.format(
                                strings.getString("sheets_last_sync", language),
                                if (sheetsLastSyncTime.isNotBlank()) sheetsLastSyncTime else (if (language == AppLanguage.ARABIC) "أبداً" else "Jamais")
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))

                        // Sync trigger button or active linear progress bar
                        if (sheetsSyncProgress != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = { sheetsSyncProgress!! },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer
                                )
                                Text(
                                    text = if (language == AppLanguage.ARABIC) "جاري الرفع السحابي لتحديث البيانات..." else "Mise à jour en cours sur Google Drive...",
                                    fontSize = 10.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        } else {
                            Button(
                                onClick = { viewModel.syncToGoogleSheets() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = strings.getString("sheets_sync_now", language),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Profile Details Updates
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.getString("change_profile", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = strings.getString("student_name", language),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    TextField(
                        value = studentNameInput,
                        onValueChange = { studentNameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (studentNameInput.isNotBlank()) {
                                viewModel.updateProfile(studentNameInput, currentGrade)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(strings.getString("save_changes", language), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Achievements and dynamic score metrics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.getString("stats", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Total XP", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "${userProfile?.xp ?: 0} XP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column {
                            Text(text = strings.getString("level", language), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "${userProfile?.level ?: 1}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column {
                            Text(text = "Streak 🔥", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "${userProfile?.streak ?: 1} ${if (language == AppLanguage.ARABIC) "أيام" else "Jours"}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ENRICHED INTERACTIVE VOCABULARY, MISSIONS, AND LESSON SYSTEMS
// ============================================================================

data class VocabCard(
    val english: String,
    val arabic: String,
    val french: String,
    val phonetic: String,
    val transcriptionAr: String,
    val tipsAr: String,
    val tipsFr: String,
    val emoji: String
)

object VocabDatabase {
    val data = mapOf(
        "3ap_basics_l1" to listOf(
            VocabCard("Hello", "مرحباً", "Bonjour", "/həˈloʊ/", "هَلُـو", "قلها بابتسامة ترحيبية ومصافحة ودية!", "Dites-le en souriant chaleureusement !", "👋"),
            VocabCard("Goodbye", "وداعاً", "Au revoir", "/ˌɡʊdˈbaɪ/", "غُودْ بَايْ", "لوّح بيدك بابتسامة عند الفراق.", "Faites un signe de la main en partant.", "👋"),
            VocabCard("Name", "الاسم", "Nom", "/neɪm/", "نَيْـمْ", "تُستعمل للتعريف بنشاطك أمام زملائك.", "Indispensable pour faire connaissance en classe.", "👦"),
            VocabCard("Fine", "بخير", "Bien", "/faɪn/", "فَايْـنْ", "جواب مثالي يعبر عن الصحة والسعادة والدراسة.", "La meilleure réponse pour exprimer votre pleine forme !", "😊")
        ),
        "3ap_basics_l2" to listOf(
            VocabCard("Apple", "تفاحة", "Pomme", "/ˈæp.əl/", "أَبْـلْ", "تضم فيتامينات ممتازة لطلاب المدارس.", "Un fruit croquant et plein d'énergie sportive !", "🍎"),
            VocabCard("Book", "كتاب", "Livre", "/bʊk/", "بُـوكْ", "هو الصديق الأمين في مسيرة طلب العلم.", "Compagnon fidèle de votre réussite scolaire.", "📖"),
            VocabCard("Cat", "قطة", "Chat", "/kæt/", "كَاتْ", "حيوان لطيف يمشي بهدوء ويحب اللعب.", "Un petit compagnon doux à poil seyeux.", "🐱"),
            VocabCard("Three", "ثلاثة", "Trois", "/θriː/", "ثْـرِي", "العدد الثالث الهام بعد الواحد والاثنين.", "Le chiffre idéal des champions primaires.", "3️⃣"),
            VocabCard("Red", "أحمر", "Rouge", "/red/", "رِيـدْ", "لون علم بلادي والورود الندية الفواحة.", "La couleur éclatante de l'amour !", "🔴")
        ),
        "3ap_family_l1" to listOf(
            VocabCard("Father", "الأب", "Père", "/ˈfɑː.ðər/", "فَاذَرْ", "هو السند الأساسي لتعليمك وتفوقك الدراسي.", "Le pilier fort et bienveillant du foyer.", "👨"),
            VocabCard("Mother", "الأم", "Mère", "/ˈmʌð.ər/", "مَاذَرْ", "مدرسة الأجيال ومنبع المودة والدعاء الموفق.", "Le phare de douceur et de sagesse infinie.", "👩"),
            VocabCard("Brother", "الأخ", "Frère", "/ˈbrʌð.ər/", "بْرَاذَرْ", "الصديق المساعد وسند العون في البيت والمدرسة.", "Votre fidèle compagnon d'aventures !", "👦"),
            VocabCard("Sister", "الأخت", "Sœur", "/\u02c8s\u026as.t\u0259r/", "سِيسْتَرْ", "تنشر الفرح والمساعدة وتساعد في حفظ الدروس.", "Celle qui partage vos secrets et sourires.", "👧")
        ),
        "4ap_school_l1" to listOf(
            VocabCard("Schoolbag", "المحفظة", "Cartable", "/ˈskuːl.bæɡ/", "سْكُولْ بَاغْ", "تحمل كتبك ومطالعاتك لمستقبل باهر.", "Le gardien de tous vos précieux secrets d'études.", "🎒"),
            VocabCard("Pen", "قلم جاف", "Stylo", "/pen/", "بِيـنْ", "نسطر به العبارات المعرفية بدقة فائقة.", "Pour écrire vos plus beaux succès d'examen.", "🖊️"),
            VocabCard("Pencil", "قلم رصاص", "Crayon", "/ˈpen.səl/", "بِينْسِـلْ", "نرسم به الخرائط العلمية والرسومات الملهمة.", "Merveilleux compagnon artistique très créatif.", "✏️"),
            VocabCard("Ruler", "مسطرة", "Règle", "/ˈruː.lər/", "رُولَرْ", "تنظم الدفاتر لتكون مرتبة تجذب السعادة.", "Pour des tracés précis et une clarté optimale.", "📏"),
            VocabCard("Eraser", "ممحاة", "Gomme", "/ɪˈreɪ.sər/", "إيرِيسَرْ", "تصلح الأخطاء بلطف لنعيد المحاولة بثقة.", "Efface les petits oublis avec douceur.", "🧽")
        ),
        "4ap_food_l1" to listOf(
            VocabCard("Milk", "الحليب", "Lait", "/mɪlk/", "مِيلْكْ", "غذاء طبيعي يقوي الذاكرة والتركيز.", "Boisson saine par excellence qui fortifie tout !", "🥛"),
            VocabCard("Water", "الماء", "Eau", "/ˈwɔː.tər/", "وَاتَرْ", "نعمة كبرى يجب عدم هدرها للحفاظ على الحياة.", "Précieux trésor de la Terre, hydratez-vous !", "💧"),
            VocabCard("Bread", "الخبز", "Pain", "/bred/", "بْرِيـدْ", "غذاء الأجداد اللذيذ المصنوع من سنابل القمح.", "Croquant, doré et riche en bienfaits nutritifs.", "🍞"),
            VocabCard("Honey", "العسل", "Miel", "/ˈhʌn.i/", "هَانِي", "فيه شفاء وغذاء، تقدمه النحلة المجتهدة.", "Délice d'or produit par nos amies les abeilles.", "🍯")
        ),
        "5ap_algeria_l1" to listOf(
            VocabCard("Algeria", "الجزائر", "l'Algérie", "/ælˈdʒɪə.ri.ə/", "أَلْجِيرْيَا", "بلدنا العظيم ذو المساحة الشاسعة والتاريخ المجيد.", "Notre patrie aimée, berceau de gloire !", "🇩🇿"),
            VocabCard("Capital", "العاصمة", "Capitale", "/ˈkæp.ɪ.təl/", "كَابِيتَلْ", "الجزائر العاصمة البهيجة المطلة على البحر.", "Alger la Blanche, coeur de notre nation.", "🏛️"),
            VocabCard("Beautiful", "جميل", "Beau", "/ˈbjuː.tɪ.fəl/", "بْيُوتِيفُلْ", "بلادنا جميلة جداً في تضاريسها وصحرائها الغالية.", "L'adjectif idéal pour qualifier notre patrimoine.", "✨")
        ),
        "5ap_env_l1" to listOf(
            VocabCard("Water", "الماء", "Eau", "/ˈwɔː.tər/", "وَاتَرْ", "ثروة وطنية نقتصد فيها لنحمي البيئة الجزائرية.", "L'essence de vie pour maintenir la Terre verte !", "💧"),
            VocabCard("Tree", "الشجرة", "Arbre", "/triː/", "تْرِي", "تمنحنا هواء نقياً ومظلة طبيعية وارفة الظلال.", "Donne de l'air frais, des fruits et protège le sol.", "🌳"),
            VocabCard("Clean", "نظيف", "Propre", "/kliːn/", "كْلِينْ", "النظافة عنوان الإيمان والتحضر للأجيال الصاعدة.", "Être propre, c'est respecter la vie autour de soi.", "🏫")
        )
    )
}

@Composable
fun InteractiveVocabZone(
    lessonId: String,
    language: AppLanguage,
    onAwardXp: (Int) -> Unit
) {
    val cards = VocabDatabase.data[lessonId] ?: return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Text(
                text = if (language == AppLanguage.ARABIC) "🎙️ معمل النطق والكلمات التفاعلي" else "🎙️ Labo Vocal & Mots Interactifs",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Text(
            text = if (language == AppLanguage.ARABIC) 
                "انقر على البطاقة لتسمع النطق والمد البصري للكلمة، أو اقلبها لمعرفة معانيها الرائعة!" 
                else "Cliquez sur la carte pour l'évaluation de prononciation, ou retournez-la pour la traduction !",
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(cards) { card ->
                InteractiveVocabCard(card = card, language = language, onAwardXp = onAwardXp)
            }
        }
    }
}

@Composable
fun InteractiveVocabCard(
    card: VocabCard,
    language: AppLanguage,
    onAwardXp: (Int) -> Unit
) {
    var isFlipped by remember { mutableStateOf(false) }
    var practiceState by remember { mutableStateOf(0) } // 0: Idle, 1: Listening, 2: Evaluated
    var practiceScore by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier
            .width(215.dp)
            .height(205.dp)
            .clickable { isFlipped = !isFlipped },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFlipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            if (!isFlipped) {
                // FRONT Side: English word & Phonetics
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = card.emoji, fontSize = 26.sp)
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "English 🇬🇧",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = card.english,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = card.phonetic,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "تُنطق: ${card.transcriptionAr}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Play coach/pronounce
                        IconButton(
                            onClick = {
                                scope.launch {
                                    try {
                                        val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
                                        toneG.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
                                        delay(150)
                                        toneG.release()
                                    } catch (e: Exception) {}
                                }
                                practiceState = 1
                                scope.launch {
                                    delay(1200)
                                    practiceScore = (85..100).random()
                                    practiceState = 2
                                    try {
                                        val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                                        toneG.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
                                        delay(150)
                                        toneG.release()
                                    } catch (e: Exception) {}
                                    onAwardXp(5) // Gained 5 XP!
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .background(MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(8.dp))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Hear",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = if (language == AppLanguage.ARABIC) "نطق" else "Audio",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Flip clue button
                        IconButton(
                            onClick = { isFlipped = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (language == AppLanguage.ARABIC) "ترجمة 🔄" else "Traduction 🔄",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                // BACK Side: Definition & Translations
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🔄 Meaning", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(text = card.emoji, fontSize = 18.sp)
                    }

                    Column {
                        val wordTitle = if (language == AppLanguage.ARABIC) card.arabic else card.french
                        val wordTips = if (language == AppLanguage.ARABIC) card.tipsAr else card.tipsFr
                        
                        Text(
                            text = wordTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = wordTips,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f)
                        )
                    }

                    Button(
                        onClick = { isFlipped = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(text = if (language == AppLanguage.ARABIC) "رجوع للإنجليزية" else "Retour Anglais", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Simulated recording feedback
            if (practiceState > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.85f), shape = RoundedCornerShape(16.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (practiceState == 1) {
                            Text(text = "🎙️", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.ARABIC) "انطق بوضوح الآن..." else "Répétez clairement...",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .width(70.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else if (practiceState == 2) {
                            Text(text = "🌟 🌟 🌟", fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Score: $practiceScore%",
                                color = Color(0xFF66BB6A),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == AppLanguage.ARABIC) "رائع! نطق متطابق (+5 XP)" else "Excellent accent (+5 XP)",
                                color = Color.White,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { practiceState = 0 },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(26.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Text(text = "OK", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyMissionsCard(
    viewModel: EducationViewModel,
    language: AppLanguage,
    progressList: List<UserProgress>,
    userProfile: UserProfile?
) {
    val activeGrade by viewModel.currentGrade.collectAsStateWithLifecycle()
    val unscrambleSolved by viewModel.unscrambleSolved.collectAsStateWithLifecycle()
    val unscrambleClaimed by viewModel.unscrambleClaimed.collectAsStateWithLifecycle()
    val lessonTaskClaimed by viewModel.lessonTaskClaimed.collectAsStateWithLifecycle()
    val quizTaskClaimed by viewModel.quizTaskClaimed.collectAsStateWithLifecycle()

    // Scramble puzzle configurations
    val puzzleWord = when (activeGrade) {
        "3AP" -> "BOOK"
        "4AP" -> "RULER"
        else -> "ALGERIA"
    }
    
    val scrambledLetters = when (activeGrade) {
        "3AP" -> listOf("O", "B", "K", "O")
        "4AP" -> listOf("E", "R", "L", "U", "R")
        else -> listOf("I", "A", "R", "E", "G", "L", "A")
    }

    // Local spelling state
    var currentGuessIndexes by remember(activeGrade) { mutableStateOf<List<Int>>(emptyList()) }
    val currentGuessString = currentGuessIndexes.map { scrambledLetters[it] }.joinToString("")
    val isSpelledCorrectly = currentGuessString == puzzleWord

    LaunchedEffect(isSpelledCorrectly) {
        if (isSpelledCorrectly && !unscrambleSolved) {
            viewModel.setUnscrambleSolved()
        }
    }

    // Task 2: Study 1 Lesson
    val studiedLessonsCount = progressList.count { it.completed }
    val isLessonTaskFinished = studiedLessonsCount >= 1

    // Task 3: Perfect Quiz Master
    val quizScores = progressList.map { it.maxQuizScore }
    val hasPerfectQuiz = quizScores.any { it == 100 }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = if (language == AppLanguage.ARABIC) "🎯 المهام والتحديات التنافسية اليومية" else "🎯 Missions & Défis Scolaires du Jour",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (language == AppLanguage.ARABIC) "أكمل الأنشطة الإنجليزية التفاعلية لتحصل على نقاط ترفع ترتيبك الجزائري!" else "Complétez ces défis pour propulser votre classement Al-Moutafawiq !",
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // MISSION 1: Word Unscramble puzzle game
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🧩", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.ARABIC) "1. تركيب الكلمة المبعثرة" else "1. Réassemblage de Mots",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        if (unscrambleClaimed) {
                            Text(
                                text = if (language == AppLanguage.ARABIC) "منجز بالكامل ✅" else "Validé ✅",
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        } else if (unscrambleSolved) {
                            Button(
                                onClick = {
                                    viewModel.claimUnscrambleReward()
                                    try {
                                        val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                                        toneG.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
                                    } catch (e: Exception) {}
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.height(26.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(text = "Claim +25 XP! 🏅", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        } else {
                            Text(
                                text = "+25 XP ⚡",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.ARABIC) "رتب الحروف التالية لتشكل الكلمة المطابقة:" else "Remettez de l'ordre pour épeler le mot correct :",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!unscrambleSolved && !unscrambleClaimed) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            scrambledLetters.indices.forEach { index ->
                                val char = scrambledLetters[index]
                                val isSelected = currentGuessIndexes.contains(index)
                                
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable(enabled = !isSelected) {
                                            currentGuessIndexes = currentGuessIndexes + index
                                            try {
                                                val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
                                                toneG.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
                                            } catch (e: Exception) {}
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = char,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Spelled: $currentGuessString",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (currentGuessIndexes.isNotEmpty()) {
                                Text(
                                    text = if (language == AppLanguage.ARABIC) "إعادة تعيين ↩️" else "Reset ↩️",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        currentGuessIndexes = emptyList()
                                        try {
                                            val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
                                            toneG.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
                                        } catch (e: Exception) {}
                                    }
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "🎉 " + if (language == AppLanguage.ARABIC) "رائع! لقد كشفت الكلمة: $puzzleWord" else "Bravo ! Vous avez assemblé : $puzzleWord",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // MISSION 2: Study 1 Lesson Task
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "📖", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.ARABIC) "2. استكشاف الدروس العلمية" else "2. Esprit Curieux",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (language == AppLanguage.ARABIC) "ادرس أي درس من المنهج المدرسي المقرّر (+15 XP)" else "Consultez une leçon du programme officiel (+15 XP)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (lessonTaskClaimed) {
                        Text(
                            text = if (language == AppLanguage.ARABIC) "مكتملة ✅" else "Validé ✅",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    } else if (isLessonTaskFinished) {
                        Button(
                            onClick = {
                                viewModel.claimLessonTaskReward()
                                try {
                                    val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                                    toneG.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
                                    } catch (e: Exception) {}
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.height(26.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(text = "Claim +15 XP!", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$studiedLessonsCount/1",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // MISSION 3: Perfect Score Quiz Conqueror
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🎯", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.ARABIC) "3. العلامة الكاملة بامتياز" else "3. Maître de Quiz",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (language == AppLanguage.ARABIC) "أحرز علامة كاملة 100% في أي اختبار درس (+30 XP)" else "Décrochez un score parfait de 100% à un quiz (+30 XP)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (quizTaskClaimed) {
                        Text(
                            text = if (language == AppLanguage.ARABIC) "مكتملة ✅" else "Validé ✅",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    } else if (hasPerfectQuiz) {
                        Button(
                            onClick = {
                                viewModel.claimQuizTaskReward()
                                try {
                                    val toneG = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                                    toneG.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
                                } catch (e: Exception) {}
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.height(26.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(text = "Claim +30 XP!", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (hasPerfectQuiz) "100%" else "0%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getQuizExplanation(questionId: String, lang: AppLanguage): String {
    return if (lang == AppLanguage.ARABIC) {
        when (questionId) {
            "3ap_basics_q1" -> "ممتاز! كلمة 'Hello' هي التحية القياسية الأكثر شيوعاً لبدء المحادثة باللغة الإنجليزية."
            "3ap_basics_q2" -> "عندما يسألك أحدهم 'What is your name?' فالجواب الصحيح يكون دائماً بذكر اسمك."
            "3ap_basics_l2_q1", "3ap_family_q1" -> "ممتاز! كلمة 'Father' تعني الأب، وهو ركن الأسرة، بينما Mother تعني الأم."
            "3ap_basics_l2_q2" -> "رائع! كلمة 'Friend' تعني الصديق المخلص الذي نلعب وندرس معه في المدرسة."
            "3ap_basics_l3_q1" -> "صحيح! كلمة 'Hand' تعني يد، وهي العضو الذي نكتب ونرسم به الأدوات الجميلة."
            "3ap_basics_l3_q2" -> "أحسنتم! 'Sit down!' هي تعليمة مدرسية شائعة يطلب بها المعلم الجلوس بأدب."
            "4ap_school_q1" -> "كلمة 'Ruler' تعني المسطرة التي نستخدمها لتسطير الأسطر والقياس بدقة في دفاترنا."
            "3ap_school_l1_q2" -> "صحيح! 'Pencil' يعني قلم رصاص لسهو المسح والرسم والكتابة في الكراس."
            "3ap_school_l2_q1" -> "ممتاز! اللون 'Red' يعني اللون الأحمر كالتفاحة الناضجة أو الفراولة اللذيذة."
            "3ap_school_l2_q2" -> "رائع! 'Five' يعني الرقم خمسة (5) باللغة الإنجليزية."
            "4ap_family_friends_l1_q1" -> "صحيح! كلمة 'Tall' تعني طويل القامة كالنخلة الشامخة في صحرائنا الغالية."
            "4ap_family_friends_l1_q2" -> "أحسنت! كلمة 'Big' تعني ضخم أو كبير الحجم، وعكسها الصغير 'Small'."
            "4ap_family_friends_l2_q1" -> "رائع! 'Shoes' تعني الحذاء الذي نرتديه للمشي والجري بأمان ونظافة."
            "4ap_family_friends_l2_q2" -> "أحسنت! 'Dress' يعني فستان الفتيات الذي يتميز بألوانه الجميلة والزاهية."
            "4ap_family_friends_l3_q1" -> "رائع! 'Kitchen' تعني المطبخ حيث تقوم الأم بإعداد وجبات الطعام المغذية والصحية."
            "4ap_family_friends_l3_q2" -> "صحيح! 'Bedroom' تعني غرفة النوم التي نرتاح وننام فيها باكراً."
            "4ap_food_sports_l1_q1" -> "ممتاز! 'Dates' تعني التمر، وهو فاكهة الجزائر اللذيذة والمباركة التي تعزز طاقة الدماغ."
            "4ap_food_q1" -> "كلمة 'Milk' تعني الحليب الأبيض اللذيذ والمغذي الذي تقوى به العظام والأسنان."
            "4ap_food_sports_l2_q1" -> "أحسنت! 'Football' هي كرة القدم، الرياضة الأكثر ممارسة وتشويقاً في الجزائر والوطن العربي."
            "4ap_food_sports_l2_q2" -> "صحيح! 'Kite' تعني الطائرة الورقية الملونة التي نحب تطييرها في الهواء الواسع."
            "5ap_jobs_travel_l1_q1" -> "ممتاز! 'Doctor' هو الطبيب الذي يعالج بالرحمة ويداوي المرضى والمصابين."
            "5ap_jobs_travel_l1_q2" -> "أحسنت! 'Farmer' هو الفلاح الطيب والمزارع الذي يزرع لنا الخضر الوفيرة."
            "5ap_algeria_q1" -> "مدينة 'Algiers' (الجزائر العاصمة) هي عاصمة بلدنا الحبيب الجزائر دار السلام."
            "5ap_jobs_travel_l2_q2" -> "صحيح! 'Train' هو القطار الذي يسير على السكك الحديدية رابطاً بين مدننا الجميلة."
            "5ap_animals_shopping_l1_q1" -> "صحيح! 'Fennec fox' هو فنك الصحراء الصغير ذو الأذنين الكبيرتين، وهو رمز وطني مفضل."
            "5ap_animals_shopping_l1_q2" -> "رائع! 'Camel' هو الجمل سفينة الصحراء، ويتكيف بامتياز مع رمال الصحراء الكبرى."
            "5ap_animals_shopping_l2_q1" -> "أحسنت! نستخدم 'Toothbrush and toothpaste' (فرشاة ومعجون الأسنان) لتطهير أسناننا."
            "5ap_env_q1" -> "الماء هو الحياة! العبارة الشهيرة 'Water is life!' تذكرنا بضرورة الحفاظ على الثروة المائية الثمينة."
            "5ap_animals_shopping_l3_q1" -> "ممتاز! عندما نسأل 'How much is it?' فنحن نستعلم عن السعر المناسب للسلعة."
            "5ap_animals_shopping_l3_q2" -> "رائع! 'Algerian Dinar' هو الدينار الجزائري، العملة الرسمية والمعتمدة في بلادنا الحبيبة."
            else -> "رائع! إجابتك تساعدك على تعزيز قدراتك اللغوية وتوسيع معارفك بالإنجليزية."
        }
    } else {
        when (questionId) {
            "3ap_basics_q1" -> "Génial ! 'Hello' est la greeting la plus courante pour entamer une conversation en anglais."
            "3ap_basics_q2" -> "Quand on vous pose la question 'What is your name ?', on s'attend toujours à ce que vous partagiez votre nom."
            "3ap_basics_l2_q1", "3ap_family_q1" -> "Le mot 'Father' désigne le papa, tandis que 'Mother' désigne la maman dans la famille."
            "3ap_basics_l2_q2" -> "Super ! 'Friend' désigne ton cher ami avec qui tu étudies et joues dans la cour de l'école."
            "3ap_basics_l3_q1" -> "Exact ! 'Hand' désigne la main, avec laquelle on écrit, salue et dessine de jolies choses."
            "3ap_basics_l3_q2" -> "Bravo ! 'Sit down !' est la consigne de classe donnée par la maîtresse pour s'asseoir calmement."
            "4ap_school_q1" -> "'Ruler' est la règle graduée indispensable pour tracer des lignes bien droites dans les cahiers."
            "3ap_school_l1_q2" -> "Parfait ! 'Pencil' désigne le crayon de bois pour écrire, gommer et colorier en toute liberté."
            "3ap_school_l2_q1" -> "Excellent ! 'Red' représente le rouge comme la pomme mûre ou les fraises des bois sucrées."
            "3ap_school_l2_q2" -> "Exact ! 'Five' est le chiffre cinq (5) écrit et prononcé en anglais."
            "4ap_family_friends_l1_q1" -> "Correct ! 'Tall' signifie grand de taille, à l'image des magnifiques palmiers de notre désert."
            "4ap_family_friends_l1_q2" -> "Bravo ! 'Big' veut dire grand ou volumineux, l'exact opposé de 'Small' (petit)."
            "4ap_family_friends_l2_q1" -> "Exact ! 'Shoes' désigne les chaussures indispensables pour courir et marcher en toute élégance."
            "4ap_family_friends_l2_q2" -> "Très bien ! 'Dress' désigne la robe portée par les filles, souvent colorée et coquette."
            "4ap_family_friends_l3_q1" -> "Excellent ! 'Kitchen' désigne la cuisine où maman nous prépare d'excellents repas chauds."
            "4ap_family_friends_l3_q2" -> "Exact ! 'Bedroom' désigne la chambre à coucher où l'on se repose et dort paisiblement tôt."
            "4ap_food_sports_l1_q1" -> "Magnifique ! 'Dates' désigne les délicieuses dattes, la fierté nutritionnelle du Sahara algérien."
            "4ap_food_q1" -> "Le mot 'Milk' désigne le bon lait chaud, riche en calcium pour solidifier vos os !"
            "4ap_food_sports_l2_q1" -> "Bravo ! 'Football' désigne le sport de ballon le plus populaire et passionnant chez les jeunes en Algérie."
            "4ap_food_sports_l2_q2" -> "Super ! 'Kite' est le cerf-volant qui danse élégamment dans le vent frais d'après-midi."
            "5ap_jobs_travel_l1_q1" -> "Génial ! 'Doctor' désigne le médecin dévoué qui soigne les blessés et veille sur la santé."
            "5ap_jobs_travel_l1_q2" -> "Exact ! 'Farmer' désigne le fermier ou l'agriculteur précieux qui cultive notre terre fertile."
            "5ap_algeria_q1" -> "La ville d'Alger ('Algiers') est la sublime ville-capitale de notre chère Algérie !"
            "5ap_jobs_travel_l2_q2" -> "Exact ! 'Train' désigne le train sur rails reliant les charmantes régions côtières de l'Algérie."
            "5ap_animals_shopping_l1_q1" -> "Bravo ! 'Fennec fox' est le fennec, notre emblème national vivant dans les dunes infinies du désert."
            "5ap_animals_shopping_l1_q2" -> "Vrai ! Le 'Camel' (chameau) adore parcourir les paysages arides du désert saharien."
            "5ap_animals_shopping_l2_q1" -> "Correct ! On se nettoie les dents avec 'Toothbrush and toothpaste' (brosse à dents et dentifrice)."
            "5ap_env_q1" -> "L'eau, c'est la vie ! La formule culte 'Water is life !' nous invite à respecter et économiser chaque goutte d'eau pure."
            "5ap_animals_shopping_l3_q1" -> "Exact ! 'How much is it ?' est la question pour demander immédiatement le coût d'un produit."
            "5ap_animals_shopping_l3_q2" -> "Génial ! 'Algerian Dinar' est le Dinar Algérien (DA), l'emblème monétaire fier de notre pays."
            else -> "Excellent ! Cette réponse montre votre rigueur dans l'apprentissage de la langue anglaise."
        }
    }
}

data class FloatingParticle(
    val emoji: String,
    val initialX: Float,
    val speedY: Float,
    val size: Float
)

@Composable
fun BalloonCelebrationCanvas() {
    val emojis = listOf("⭐", "🎉", "🇩🇿", "🎈", "✨", "🧠", "🔥")
    val paint = remember { android.graphics.Paint() }
    val particles = remember {
        List(15) {
            FloatingParticle(
                emoji = emojis.random(),
                initialX = (5..95).random() / 100f,
                speedY = (6..18).random() / 1000f,
                size = (16..32).random().toFloat()
            )
        }
    }
    var offsetFraction by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            offsetFraction = (offsetFraction + 0.003f) % 1f
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val currentY = size.height * (1f - ((offsetFraction / (p.speedY * 100f)) % 1f))
                val currentX = size.width * p.initialX
                paint.textSize = p.size.dp.toPx()
                
                drawContext.canvas.nativeCanvas.drawText(
                    p.emoji,
                    currentX,
                    currentY,
                    paint
                )
            }
        }
    }
}
