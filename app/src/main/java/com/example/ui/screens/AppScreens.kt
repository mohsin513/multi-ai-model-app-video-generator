package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import kotlinx.coroutines.delay
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.OrchestratorViewModel
import kotlinx.coroutines.launch

@Composable
fun MainAppContainer(viewModel: OrchestratorViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isDarkTheme = viewModel.themeDark.collectAsState().value
    AppThemeState.isDark = isDarkTheme

    MyApplicationTheme(darkTheme = isDarkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (currentScreen) {
                is AppScreen.Splash -> SplashScreen()
                is AppScreen.Login -> LoginScreen(
                    onLoginSuccess = { email, isPro ->
                        viewModel.authenticateUser(email, if (isPro) UserRole.PRO_USER else UserRole.FREE_USER)
                    },
                    onGuestLogin = {
                        viewModel.authenticateUser("Anonymous Guest", UserRole.GUEST)
                    }
                )
                is AppScreen.Dashboard -> DashboardScreen(viewModel)
            }
        }
    }
}

// --- SCREEN 1: SPLASH SCREEN ---
@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "Splash Rotation")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Angle"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SpaceNavy, Color(0xFF03001e), Color(0xFF7303c0))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Animated dynamic AI Logo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.sweepGradient(
                            listOf(CyberCyan, CosmicPurple, ElectricGold, CyberCyan)
                        ),
                        shape = CircleShape
                    )
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SpaceNavy, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Hub,
                        contentDescription = "Logo Orbit",
                        tint = CyberCyan,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "MultiMind AI",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
            )

            Text(
                text = "PARALLEL ORCHESTRATOR & SYNERGY DESIGN",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = CyberCyan,
                    letterSpacing = 1.5.sp
                ),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = ElectricGold,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        }
    }
}

// --- SCREEN 2: LOGIN SCREEN ---
@Composable
fun LoginScreen(
    onLoginSuccess: (String, Boolean) -> Unit,
    onGuestLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isProSelection by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceNavy)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(32.dp)
                .widthIn(max = 450.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Icon(
                imageVector = Icons.Default.Memory,
                contentDescription = "Lock",
                tint = CosmicPurple,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Secure Gate",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Text(
                text = "Initialize MultiMind secure access framework",
                color = TextGray,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Email input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Developer/Team Email", color = TextGray) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("email_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Email, contentDescription = "EmailIcon", tint = CyberCyan)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Security Password", color = TextGray) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = "LockIcon", tint = CyberCyan)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pro Membership Selection Switch Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepSlateCard)
                    .clickable { isProSelection = !isProSelection }
                    .padding(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Pro Option",
                    tint = ElectricGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Claim Developer PRO Tier",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Unlocked models: Google, DeepSeek, Claude, Grok",
                        color = TextGray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Switch(
                    checked = isProSelection,
                    onCheckedChange = { isProSelection = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberCyan,
                        checkedTrackColor = CosmicPurple
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Login Button
            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Please enter valid email and password security values.", Toast.LENGTH_SHORT).show()
                    } else {
                        onLoginSuccess(email, isProSelection)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("login_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Sign In Security Deck",
                    color = SpaceNavy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Alternative Credentials OAuth mock buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onLoginSuccess("google.user@gmail.com", true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Hub, contentDescription = "Google", tint = Color.Red, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Google", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = { onLoginSuccess("apple.developer@icloud.com", true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Terminal, contentDescription = "Apple", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Apple", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Continue as Sandbox Guest",
                color = CyberCyan,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                ),
                modifier = Modifier
                    .clickable { onGuestLogin() }
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// --- SCREEN 3: DASHBOARD CONTAINER & NAVIGATION BAR ---
@Composable
fun DashboardScreen(viewModel: OrchestratorViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val email by viewModel.userEmail.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepSlateCard)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { /* Menu */ }) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = TextGray
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MULTIMIND",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberCyan,
                            letterSpacing = 2.sp
                        )
                    )
                    Text(
                        text = "Orchestrator v1.2",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                    )
                }
                val initials = if (email.isNullOrBlank()) "G" else {
                    email!!.take(2).uppercase()
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = 0.15f))
                        .border(1.dp, CyberCyan.copy(alpha = 0.40f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = CyberCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = SpaceNavy,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                val tabs = listOf(
                    Triple(DashboardTab.WORKSPACE, Icons.Default.Chat, "Chat"),
                    Triple(DashboardTab.VIDEO_GEN, Icons.Default.Videocam, "Video"),
                    Triple(DashboardTab.VOICE_STUDIO, Icons.Default.GraphicEq, "Voice"),
                    Triple(DashboardTab.PHOTO_STUDIO, Icons.Default.CameraAlt, "Canvas"),
                    Triple(DashboardTab.TEAM_AGENTS, Icons.Default.Groups, "AI Team"),
                    Triple(DashboardTab.HISTORY, Icons.Default.History, "History"),
                    Triple(DashboardTab.SETTINGS, Icons.Default.Settings, "Settings")
                )

                tabs.forEach { (tab, icon, label) ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { viewModel.switchTab(tab) },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpaceNavy,
                            selectedTextColor = CyberCyan,
                            indicatorColor = CyberCyan,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpaceNavy)
                .padding(innerPadding)
        ) {
            when (activeTab) {
                DashboardTab.DASHBOARD -> DashboardHomeTab(viewModel)
                DashboardTab.WORKSPACE -> WorkspaceTab(viewModel)
                DashboardTab.VIDEO_GEN -> VideoGeneratorTab(viewModel)
                DashboardTab.VOICE_STUDIO -> VoiceStudioTab(viewModel)
                DashboardTab.PHOTO_STUDIO -> PhotoStudioTab(viewModel)
                DashboardTab.TEAM_AGENTS -> TeamAgentsTab(viewModel)
                DashboardTab.HISTORY -> HistoryTab(viewModel)
                DashboardTab.SETTINGS -> SettingsTab(viewModel)
            }
        }
    }
}

// --- SCREEN 3 INTERNAL: DASHBOARD HOME TAB (Usage stats, rapid actions) ---
@Composable
fun DashboardHomeTab(viewModel: OrchestratorViewModel) {
    val email by viewModel.userEmail.collectAsState()
    val role by viewModel.userRole.collectAsState()
    val usage by viewModel.usageStats.collectAsState()
    val historyList by viewModel.history.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick Title Banner Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, CosmicPurple.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "Welcome, Commander",
                                style = MaterialTheme.typography.titleMedium.copy(color = TextGray)
                            )
                            Text(
                                text = email ?: "Guest Space",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                        // Role Pill Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (role == UserRole.PRO_USER) ElectricGold else CyberCyan.copy(alpha = 0.2f)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = role.name,
                                color = if (role == UserRole.PRO_USER) SpaceNavy else CyberCyan,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Orchestrate specialized language models simultaneously. Gain synthesized synergy answers with Result Merger AI intelligence.",
                        color = TextWhite.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Quick Actions Launcher Grid
        item {
            Text(
                text = "QUICK ACTIONS",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    letterSpacing = 1.2.sp
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // New Action: Kickstart Workspace
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.switchTab(DashboardTab.WORKSPACE) },
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = "New chat", tint = CyberCyan, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("New Matrix Chat", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Voice Quick Command
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            viewModel.switchTab(DashboardTab.WORKSPACE)
                            viewModel.updatePrompt("Review the security constraints for cloud database clusters.")
                        },
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Topic, contentDescription = "Cloud template", tint = ElectricGold, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Cloud Security Draft", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Usage statistics
        item {
            Text(
                text = "USAGE STATISTICS",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    letterSpacing = 1.2.sp
                )
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Monthly Workspace Credits", color = TextGray, fontSize = 12.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${usage.totalRequests} / ${usage.requestsLimit} Runs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(String.format("Limit Left: %d%%", ((usage.requestsLimit - usage.totalRequests) * 100) / usage.requestsLimit), color = CyberCyan, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { usage.totalRequests.toFloat() / usage.requestsLimit.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = CosmicPurple,
                        trackColor = DarkBorder
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = DarkBorder)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Consolidated Tokens Saved", color = TextGray, fontSize = 11.sp)
                            Text("${usage.tokensSaved} Tokens", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Equivalent API Cost Saved", color = TextGray, fontSize = 11.sp)
                            Text(String.format("$%.2f USD", usage.costSavedDollars), color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // Recent parallel operations
        item {
            Text(
                text = "RECENT CONSOLIDATIONS",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    letterSpacing = 1.2.sp
                )
            )
        }

        if (historyList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No recent consolidation sessions found. Navigate to Workspace to begin.", color = TextGray, fontSize = 13.sp)
                }
            }
        } else {
            items(historyList.take(3)) { session ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.viewSessionInDetails(session) },
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AllInclusive,
                            contentDescription = "Consolidation icon",
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.prompt,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Models used: ${session.modelsSelected.joinToString(", ")}",
                                color = TextGray,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Details indicator",
                            tint = TextGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- SCREENS 4, 5, 6, 7, 8, 9, 10: WORKSPACE TAB (Includes prompt deck, live simulator, detailed aggregates view) ---
@Composable
fun WorkspaceTab(viewModel: OrchestratorViewModel) {
    val history by viewModel.history.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val selectedSession by viewModel.selectedSession.collectAsState()
    val promptText by viewModel.currentPrompt.collectAsState()
    val attachments by viewModel.attachments.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Whenever a new item is added or processing starts, scroll to bottom
    LaunchedEffect(history.size, isProcessing) {
        if (history.isNotEmpty() || isProcessing) {
            val targetIdx = history.size + (if (isProcessing) 1 else 0) - 1
            if (targetIdx >= 0) {
                listState.animateScrollToItem(targetIdx)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceNavy)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // 1. Session Header
            if (selectedSession != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepSlateCard)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .border(1.dp, CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "Archive Focus", tint = ElectricGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("ARCHIVED FOCUS NODE", color = ElectricGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            val shortPrompt = if (selectedSession!!.prompt.length > 32) selectedSession!!.prompt.take(32) + "..." else selectedSession!!.prompt
                            Text(shortPrompt, color = Color.White, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                    IconButton(onClick = { viewModel.resetSelectedSession() }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close focus", tint = TextGray)
                    }
                }
            } else {
                // Header showing background synergy statement
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "INTELLIGENCE MATRIX CHAT",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    )
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberCyan.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Auto-Synergy Active",
                            color = CyberCyan,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // 2. Chat Log Space
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (history.isEmpty() && selectedSession == null) {
                    // Welcoming Starter Screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CyberCyan.copy(alpha = 0.15f))
                                .border(1.dp, CyberCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Chat, contentDescription = "Core Logo", tint = CyberCyan, modifier = Modifier.size(32.dp))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "System Core: Combined Synergy Online",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "MultiMind auto-coordinates 5 model layers in the background (GPT, Claude, Gemini, DeepSeek, Grok) and applies Result Merger AI logic to deliver optimal answers.",
                            color = TextGray,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        Text(
                            text = "TAP A SYSTEM TEMPLATE TO DISPATCH PARALLEL RUN:",
                            color = CyberCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        val suggestions = listOf(
                            "Optimize memory performance inside Android ViewModels.",
                            "Review asynchronous coroutine dispatch safety constraints.",
                            "Refactor SQL execution threads in microservice modules.",
                            "Draft interactive UX templates for wearable layouts."
                        )

                        suggestions.forEach { suggestion ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        viewModel.updatePrompt(suggestion)
                                        viewModel.startParallelAnalysis()
                                    },
                                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                                border = BorderStroke(1.dp, DarkBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.Bolt, contentDescription = "Quick Run", tint = ElectricGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = suggestion,
                                        color = TextWhite,
                                        fontSize = 13.sp,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Chat thread
                    val chatList = if (selectedSession != null) listOf(selectedSession!!) else history.reversed()

                    androidx.compose.foundation.lazy.LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
                    ) {
                        items(chatList) { session ->
                            ChatTurnItem(session = session, clipboard = clipboard, context = context, viewModel = viewModel)
                        }

                        // Bottom live processing card
                        if (isProcessing && selectedSession == null) {
                            item {
                                InlineProcessingIndicatorCard(viewModel)
                            }
                        }
                    }
                }
            }

            // 3. Error Log Banner
            if (errorMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ErrorRed.copy(alpha = 0.2f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = ErrorRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = errorMessage!!, color = ErrorRed, fontSize = 12.sp, modifier = Modifier.weight(1f))
                }
            }

            // 4. Bottom Input Action Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepSlateCard)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Attachments pills row
                if (attachments.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        attachments.forEach { file ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(DarkBorder)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Attachment, contentDescription = "Clip", tint = CyberCyan, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = file, color = Color.White, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.LightGray,
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable { viewModel.removeAttachment(file) }
                                    )
                                }
                            }
                        }
                    }
                }

                // File attachments Shortcuts + Char counting
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Add simulation file:",
                            color = TextGray,
                            fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SpaceNavy)
                                .clickable { viewModel.addAttachment("context_schema.json") }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("+ JSON", color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SpaceNavy)
                                .clickable { viewModel.addAttachment("algorithm_spec.pdf") }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("+ PDF", color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SpaceNavy)
                                .clickable { viewModel.updatePrompt("Review safety parameters in production code.") }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("🎤 Mic", color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "${promptText.length} chars",
                        color = TextGray,
                        fontSize = 11.sp
                    )
                }

                // Rounded Text Input Field + Send Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { viewModel.updatePrompt(it) },
                        placeholder = { Text("Enter prompt for auto-combined parallel run...", color = TextGray, fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prompt_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SpaceNavy,
                            unfocusedContainerColor = SpaceNavy,
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = TextStyle(fontSize = 14.sp)
                    )

                    IconButton(
                        onClick = { viewModel.startParallelAnalysis() },
                        enabled = promptText.isNotBlank() && !isProcessing,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (promptText.isNotBlank() && !isProcessing) CyberCyan else DarkBorder)
                            .testTag("submit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send prompt",
                            tint = if (promptText.isNotBlank() && !isProcessing) SpaceNavy else TextGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "✓ Automatically combines and coordinates GPT, Claude, Gemini, DeepSeek & Grok models",
                    color = TextGray,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// -------------------------------------------------------------
// CHAT TURN RENDERER
// -------------------------------------------------------------
@Composable
fun ChatTurnItem(
    session: ChatSession,
    clipboard: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context,
    viewModel: OrchestratorViewModel
) {
    val result = session.result

    Column(modifier = Modifier.fillMaxWidth()) {
        
        // 1. User Message (Right Side)
        Column(
            modifier = Modifier
                .align(Alignment.End)
                .fillMaxWidth(0.85f)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp))
                    .background(CyberCyan.copy(alpha = 0.2f))
                    .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = session.prompt,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
            Text(
                text = "Sent just now",
                color = TextGray,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 4.dp, end = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2. AI Combined Response message (Left Side)
        if (result != null) {
            var isExpanded by remember { mutableStateOf(false) }
            var subTabIdx by remember { mutableStateOf(0) } // 0: Submodels, 1: Comparisons, 2: Merger Engine Specs

            Column(
                modifier = Modifier
                    .align(Alignment.Start)
                    .fillMaxWidth(0.95f)
                    .padding(vertical = 4.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        
                        // Header info
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(CyberCyan.copy(alpha = 0.15f))
                                        .border(1.dp, CyberCyan, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Bolt, contentDescription = "Synergy Spark", tint = CyberCyan, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "MULTIMIND COMPILATION AI",
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "Result Merger Consolidated Engine",
                                        color = TextGray,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            // Copy Button
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(result.mergedAnswer))
                                    Toast.makeText(context, "Synergy answer copied!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy text", tint = TextGray, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Answer contents
                        Text(
                            text = result.mergedAnswer,
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )

                        // Citations and quick info
                        if (result.sources.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Info, contentDescription = "Citation Info", tint = CyberCyan, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Auto-Synergy Citations: ${result.sources.joinToString(", ")}",
                                    color = TextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Divider(color = DarkBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Trigger details / matrix
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isExpanded = !isExpanded }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Expand Metrics",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isExpanded) "Hide Cognitive Synergy Metrics" else "Inspect Background Engine Matrix & Submodules",
                                    color = CyberCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberCyan.copy(alpha = 0.12f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Confidence: ${(result.confidenceScore * 100).toInt()}%",
                                    color = CyberCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Expanded Analysis Deck
                        AnimatedVisibility(visible = isExpanded) {
                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                
                                // Tab Selection: Models, Compare Matrix, Merger Details
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SpaceNavy, RoundedCornerShape(8.dp))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    val subTabs = listOf("Independent", "Matrix", "Merger")
                                    subTabs.forEachIndexed { sIdx, name ->
                                        val active = subTabIdx == sIdx
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (active) CyberCyan else Color.Transparent)
                                                .clickable { subTabIdx = sIdx }
                                                .padding(vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = name,
                                                color = if (active) SpaceNavy else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Render the corresponding detail subview
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 300.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    when (subTabIdx) {
                                        0 -> IndividualResultsView(result, clipboard, context)
                                        1 -> ComparisonMatrixView(result, context)
                                        2 -> MergerEvaluationView(result, clipboard, context)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// INLINE PROGRESS LOGS & CHAT INDICATOR
// -------------------------------------------------------------
@Composable
fun InlineProcessingIndicatorCard(viewModel: OrchestratorViewModel) {
    val masterLogs by viewModel.masterLogLines.collectAsState()
    val progresses by viewModel.modelProgresses.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            CircularProgressIndicator(color = CyberCyan, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "MASTER CONSOLIDATION LIVE",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text("Result Merger coordinating parallel engine streams...", color = TextGray, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Model parallel status cards
        Text("PARALLEL PROCESSING QUEUE", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        progresses.forEach { progress ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(progress.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "${(progress.progress * 100).toInt()}%",
                                color = if (progress.progress >= 1f) SuccessGreen else CyberCyan,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Progress Bar
                        LinearProgressIndicator(
                            progress = { progress.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape),
                            color = if (progress.progress >= 1f) SuccessGreen else CosmicPurple,
                            trackColor = DarkBorder
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Status: ${progress.status}",
                            color = TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Master Terminal Console Logs
        Text("MASTER AI COORDINATOR TELEMETRY", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF030712))
                .border(1.dp, DarkBorder)
                .padding(12.dp)
        ) {
            LazyColumn(
                reverseLayout = false,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(masterLogs) { log ->
                    Text(
                        text = log,
                        color = Color(0xFF00FF66),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Stop controls
        Button(
            onClick = { viewModel.clearWorkspace() }, // stops processing implicitly
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(imageVector = Icons.Default.Cancel, contentDescription = "Cancel", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("ABORT MERGE AND CANCEL ENGINE TRACE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

// --- SCREENS 7, 8, 9, 10: SYNTHESIS RESULTS VIEW ---
@Composable
fun ResultsContainerScreen(viewModel: OrchestratorViewModel, session: ChatSession) {
    val result = session.result
    var activeSubTab by remember { mutableStateOf(0) } // 0: Final Answer, 1: Individual Results, 2: AI Comparison, 3: Merger Details
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isOfflineDemo by viewModel.isOfflineDemo.collectAsState()

    if (result == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Internal error. Session results not finalized yet.", color = ErrorRed)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Back Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepSlateCard)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.clearWorkspace() }) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Matrix Sync Consolidations",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Text(
                    text = if (session.prompt.length > 30) session.prompt.take(30) + "..." else session.prompt,
                    color = CyberCyan,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }

            if (isOfflineDemo) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ElectricGold.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("SANDBOX DEMO", color = ElectricGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sub Navigation Tabs: Final Answer, Individual Results, AI Comparison, Result Merger
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = SpaceNavy,
            contentColor = CyberCyan,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeSubTab]),
                    color = CyberCyan
                )
            }
        ) {
            val tabs = listOf("Final Answer", "Models", "Compare", "Merger")
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = activeSubTab == index,
                    onClick = { activeSubTab = index },
                    text = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSubTab) {
                0 -> FinalAnswerView(session, result, clipboard, context, viewModel)
                1 -> IndividualResultsView(result, clipboard, context)
                2 -> ComparisonMatrixView(result, context)
                3 -> MergerEvaluationView(result, clipboard, context)
            }
        }
    }
}

// Sub-Tab 0: Final Answer View
@Composable
fun FinalAnswerView(
    session: ChatSession,
    result: OrchestrationResult,
    clipboard: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context,
    viewModel: OrchestratorViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Prompts box info banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("USER REQUEST PROMPT", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(session.prompt, color = Color.White, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Confidence Meter
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = "Confidence icon", tint = SuccessGreen, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Merger Confidence Score", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("${(result.confidenceScore * 100).toInt()}%", color = SuccessGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { result.confidenceScore },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .height(6.dp),
                        color = SuccessGreen,
                        trackColor = DarkBorder
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main final answers markdown content
        Text("CONSOLIDATED MULTIMIND OPTIMIZED RESPONSE", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SpaceNavy),
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = result.mergedAnswer,
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sources & Citations list
        if (result.sources.isNotEmpty()) {
            Text("REFERENCE SOURCES & COGNITIVE CITATIONS", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            result.sources.forEachIndexed { idx, src ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(CyberCyan.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${idx + 1}", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(src, color = TextWhite, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Dynamic footer options Copy, Translate, PDF, Regenerate
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(result.mergedAnswer))
                    Toast.makeText(context, "Copied synthesized answer into clipboard.", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = SpaceNavy, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy Result", fontSize = 11.sp, color = SpaceNavy)
            }

            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Exporting consolidated PDF stream to Downloads folder...", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = ElectricGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export PDF", fontSize = 11.sp)
            }

            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Analyzing language parameters to translate output...", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(imageVector = Icons.Default.Translate, contentDescription = "Translate", tint = CyberCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Translate", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// Sub-Tab 1: List individual model outputs
@Composable
fun IndividualResultsView(result: OrchestrationResult, clipboard: androidx.compose.ui.platform.ClipboardManager, context: android.content.Context) {
    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = SpaceNavy,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ElectricGold
                )
            }
        ) {
            result.modelResults.forEachIndexed { index, modelResult ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(modelResult.modelName, color = if (selectedTab == index) ElectricGold else Color.White, fontSize = 12.sp) }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            val modelResult = result.modelResults.getOrNull(selectedTab)
            if (modelResult != null) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${modelResult.modelName} Independent Engine Perspective",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(modelResult.responseText))
                            Toast.makeText(context, "Copied ${modelResult.modelName} results.", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy text", tint = CyberCyan)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = modelResult.responseText,
                        color = TextWhite,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DeepSlateCard)
                            .padding(14.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metrics specs
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SpaceNavy),
                        border = BorderStroke(1.dp, DarkBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("ENGINE EXECUTION METRICS", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Speed Latency", color = TextGray, fontSize = 10.sp)
                                    Text("${modelResult.speedMs / 1000.0}s", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column {
                                    Text("Total Tokens", color = TextGray, fontSize = 10.sp)
                                    Text("${modelResult.tokensUsed}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column {
                                    Text("Calculated Cost", color = TextGray, fontSize = 10.sp)
                                    Text(String.format("$%.5f", modelResult.cost), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Column {
                                    Text("Confidence Output", color = TextGray, fontSize = 10.sp)
                                    Text("${(modelResult.confidenceScore * 100).toInt()}%", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                Text("No individual model result generated or selected.", color = TextGray)
            }
        }
    }
}

// Sub-Tab 2: Matrix Grid Column analysis Screen
@Composable
fun ComparisonMatrixView(result: OrchestrationResult, context: android.content.Context) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("MATRIX GRID COMPARISON ANALYSIS", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepSlateCard)
                .border(1.dp, DarkBorder)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Model", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("Quality", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("Speed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("Cost", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("Cert", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        }

        result.comparisonCards.forEach { card ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkBorder)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(card.modelName, color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text(card.quality, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text(card.speed, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text(card.cost, color = SuccessGreen, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Text(card.confidence, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick tip on cost saving
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Memory, contentDescription = "Intel", tint = ElectricGold)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("MultiMind Optimizer Intelligence", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Using local cache tokens saved an average of 42% API overhead budget cost coordinates.", color = TextGray, fontSize = 11.sp)
                }
            }
        }
    }
}

// Sub-Tab 3: Merger evaluation breakdowns
@Composable
fun MergerEvaluationView(result: OrchestrationResult, clipboard: androidx.compose.ui.platform.ClipboardManager, context: android.content.Context) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("RESULT MERGER COGNITIVE MAP", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        // Best Facts
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Lightbulb, contentDescription = "Facts", tint = ElectricGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Synthesized Best Facts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(result.bestFacts, color = TextWhite, fontSize = 13.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(DeepSlateCard).padding(12.dp).fillMaxWidth())
        }

        // Best Logic
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Troubleshoot, contentDescription = "Logic", tint = CyberCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Synthesized Best Logic & Reasoning", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(result.bestLogic, color = TextWhite, fontSize = 13.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(DeepSlateCard).padding(12.dp).fillMaxWidth())
        }

        // Best Code (or structures)
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Code, contentDescription = "Code", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Synthesized Code Core / Structural Blueprint", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(result.bestCode, color = TextWhite, fontSize = 13.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(DeepSlateCard).padding(12.dp).fillMaxWidth())
        }

        // Best Writing prose
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.EditNote, contentDescription = "Writing", tint = CosmicPurple, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Synthesized Best Writing & Structure", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(result.bestWriting, color = TextWhite, fontSize = 13.sp, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(DeepSlateCard).padding(12.dp).fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// --- SCREEN 11: HISTORY SCREEN ---
@Composable
fun HistoryTab(viewModel: OrchestratorViewModel) {
    val historyList by viewModel.history.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val filteredSessions = remember(historyList, searchQuery) {
        if (searchQuery.isBlank()) historyList
        else historyList.filter { it.prompt.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "CONSOLIDATION HISTORY",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 1.sp
            )
        )
        Text("Search past parallel cognitive merges", color = TextGray, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Filter logs...", color = TextGray) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = CyberCyan)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredSessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No consolidated sessions found.", color = TextGray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSessions) { session ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.viewSessionInDetails(session) },
                        colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                        border = BorderStroke(1.dp, DarkBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = session.prompt,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(onClick = { viewModel.deleteSession(session.id) }) {
                                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ErrorRed)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Models: ${session.modelsSelected.joinToString(", ")}",
                                    color = TextGray,
                                    fontSize = 12.sp
                                )

                                Text(
                                    text = if (session.result != null) "Merged" else "Incomplete",
                                    color = if (session.result != null) SuccessGreen else ElectricGold,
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

// --- SCREEN 12: TEAM AI AGENTS SCREEN ---
@Composable
fun TeamAgentsTab(viewModel: OrchestratorViewModel) {
    val agents by viewModel.teamAgents.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "COGNITIVE TEAM DEEP AGENTS",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 1.sp
            )
        )
        Text("Equip agents to inject custom constraints into Result Merger reasoning", color = TextGray, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(agents) { agent ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (agent.isEnabled) DeepSlateCard else SpaceNavy),
                    border = BorderStroke(1.dp, if (agent.isEnabled) CyberCyan.copy(alpha = 0.5f) else DarkBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (agent.isEnabled) CyberCyan.copy(alpha = 0.2f) else DarkBorder),
                                contentAlignment = Alignment.Center
                            ) {
                                val vector = when (agent.id) {
                                    "1" -> Icons.Default.Code
                                    "2" -> Icons.Default.Search
                                    "3" -> Icons.Default.Palette
                                    "4" -> Icons.Default.RateReview
                                    "5" -> Icons.Default.BarChart
                                    else -> Icons.Default.FactCheck
                                }
                                Icon(imageVector = vector, contentDescription = "Agent symbol", tint = if (agent.isEnabled) CyberCyan else TextGray)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(agent.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(agent.role, color = TextGray, fontSize = 12.sp)
                            }

                            Switch(
                                checked = agent.isEnabled,
                                onCheckedChange = { viewModel.toggleAgent(agent.id) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CyberCyan,
                                    checkedTrackColor = CosmicPurple
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(agent.description, color = TextWhite.copy(alpha = 0.8f), fontSize = 13.sp)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom instructions edit field
                        var customInstruction by remember(agent.systemPrompt) { mutableStateOf(agent.systemPrompt) }

                        OutlinedTextField(
                            value = customInstruction,
                            onValueChange = {
                                customInstruction = it
                                viewModel.configureAgent(agent.id, it)
                            },
                            label = { Text("Agent System Guardrails Instructions", color = TextGray, fontSize = 11.sp) },
                            textStyle = TextStyle(fontSize = 12.sp, color = TextWhite),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = DarkBorder
                            )
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        Toast.makeText(context, "Adding custom marketplace nodes holds Enterprise validation coordinates.", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicPurple),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add node", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REGISTER NEW AGENT DECK NODE", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- SCREEN 13: SETTINGS SCREEN ---
@Composable
fun SettingsTab(viewModel: OrchestratorViewModel) {
    val context = LocalContext.current
    val isDarkTheme by viewModel.themeDark.collectAsState()
    val isNotificationEnabled by viewModel.notificationsEnabled.collectAsState()
    val customKey by viewModel.customApiKey.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SYSTEM DECK CONFIGURATION",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 1.sp
            )
        )
        Text("Customize MultiMind behavior, API keys, and aesthetics", color = TextGray, fontSize = 12.sp)

        Spacer(modifier = Modifier.height(10.dp))

        // API Key Section
        Text("AI ENGINE CREDENTIALS", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "If no custom apiKey is entered, MultiMind automatically falls back to clean fully interactive offline mock simulations.",
                    color = TextGray,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = customKey,
                    onValueChange = { viewModel.updateCustomApiKey(it) },
                    label = { Text("Custom Gemini API Key Override", color = TextGray) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Key, contentDescription = "Key Icon", tint = CyberCyan)
                    }
                )
            }
        }

        // Appearance
        Text("AESTHETICS & TELEMETRY", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Cyber Deck Dark Mode", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Toggles high tech deep space background canvas", color = TextGray, fontSize = 12.sp)
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { viewModel.toggleTheme() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberCyan,
                            checkedTrackColor = CosmicPurple
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Telemetry Push Notifications", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Send completion triggers when synthesis finishes", color = TextGray, fontSize = 12.sp)
                    }
                    Switch(
                        checked = isNotificationEnabled,
                        onCheckedChange = { viewModel.toggleNotifications() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberCyan,
                            checkedTrackColor = CosmicPurple
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Language
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Active Lexical Language", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Preferred language in model formatting", color = TextGray, fontSize = 12.sp)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkBorder)
                            .clickable {
                                val nextLanguage = if (selectedLanguage == "English") "Deutsch" else "English"
                                viewModel.updateLanguage(nextLanguage)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(selectedLanguage, color = CyberCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // About developers
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("MultiMind System Core V3.5", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Engine Status: Ready\nCache Sync: Online\nSystem Architecture Type: Parallel Node Assembly", color = TextGray, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Logout
        Button(
            onClick = {
                viewModel.logout()
                Toast.makeText(context, "Logged out securely.", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(imageVector = Icons.Default.Logout, contentDescription = "Log out", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("SECURELY SHUT DOWN DECK RUNS", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// =========================================================================
// LONG VIDEO GENERATION MODULE (TAB VIEW & COMPANION WIDGETS)
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoGeneratorTab(viewModel: OrchestratorViewModel) {
    val jobs by viewModel.videoJobs.collectAsState()
    val selectedJob by viewModel.selectedVideoJob.collectAsState()
    val isProcessing by viewModel.isVideoProcessing.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceNavy)
    ) {
        // Shared Screen Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepSlateCard)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .border(1.dp, CyberCyan.copy(alpha = 0.15f)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberCyan.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Videocam, contentDescription = "Video Tool", tint = CyberCyan, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "LONG VIDEO COALESCER",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "Scene-by-Scene Multi-Model Stitching",
                        color = TextGray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            if (selectedJob != null) {
                OutlinedButton(
                    onClick = { viewModel.selectVideoJob(null) },
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Library", fontSize = 11.sp)
                }
            }
        }

        if (selectedJob != null) {
            if (isProcessing && selectedJob!!.status != "COMPLETED") {
                // RENDER MONITOR / LIVE SIMULATION WORKSPACE
                ActiveVideoRenderingMonitor(viewModel, selectedJob!!)
            } else {
                // MASTER VIDEO COMPILER DETAIL VIEWS
                CompletedVideoDetailWorkspace(viewModel, selectedJob!!)
            }
        } else {
            // LOBBY / LIBRARY & FORM CONSOLE SCREEN
            var showFormBuilder by remember { mutableStateOf(false) }

            if (showFormBuilder) {
                VideoScriptBuilderForm(viewModel, onCancel = { showFormBuilder = false })
            } else {
                VideoLobbyLibrary(viewModel, jobs, onStartNew = { showFormBuilder = true })
            }
        }
    }
}

// -------------------------------------------------------------
// LOBBY: SHOWS ARCHIVED VIDEOS & ENCOURAGES NEW CREATIVES
// -------------------------------------------------------------
@Composable
fun VideoLobbyLibrary(
    viewModel: OrchestratorViewModel,
    jobs: List<LongVideoJob>,
    onStartNew: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Visual Billboard
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(CyberCyan.copy(alpha = 0.25f), Color.Transparent),
                            radius = 400f
                        )
                    )
                    .border(BorderStroke(1.dp, CyberCyan.copy(alpha = 0.2f)), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricGold.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("PRO FEATURE ONLINE", color = ElectricGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Build High-Fidelity 2+ Minute Videos",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Don't settle for single 4-second snippets. Define an advanced multi-step storyboard, allocate separate scenes to expert engines in parallel, and synthesize professional long videos with matching voice narration and atmospheric SFX.",
                        color = TextGray,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onStartNew,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Video", tint = SpaceNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("STORYBOARD NEW LONG VIDEO", color = SpaceNavy, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Section Title: Library
        item {
            Text(
                text = "SAVED RENDER COGNITIONS (${jobs.size})",
                color = CyberCyan,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
        }

        if (jobs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Movie, contentDescription = "None", tint = TextGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Synthesized Long Videos", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Create your first scene storyboard to trigger video render.", color = TextGray, fontSize = 11.sp)
                    }
                }
            }
        } else {
            items(jobs) { job ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectVideoJob(job) },
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, DarkBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = job.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Timer, contentDescription = "Duration", tint = TextGray, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val totalDuration = job.scenes.sumOf { it.durationSeconds }
                                    Text(
                                        text = "Duration: ${totalDuration}s | ${job.scenes.size} Scenes",
                                        color = TextGray,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberCyan.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "COMPLETED",
                                    color = CyberCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Render scene thumbnails preview bar (symbolic rectangles)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            job.scenes.forEach { scene ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SpaceNavy)
                                        .border(1.dp, CyberCyan.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${scene.style.take(6)}..",
                                        color = TextGray,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                job.gptsUsed.forEach { engine ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(SpaceNavy)
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(engine, color = ElectricGold, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deleteVideoJob(job.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Video", tint = ErrorRed.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// VIDEO COMPOSER FORM: STORYBOARD DETAILS & ACCORDION
// -------------------------------------------------------------
@Composable
fun VideoScriptBuilderForm(
    viewModel: OrchestratorViewModel,
    onCancel: () -> Unit
) {
    val title by viewModel.newVideoTitle.collectAsState()
    val audioTrack by viewModel.newVideoAudio.collectAsState()
    val aspectRatio by viewModel.newVideoAspectRatio.collectAsState()
    val fps by viewModel.newVideoFps.collectAsState()
    val scenes by viewModel.newVideoScenes.collectAsState()

    var editingSceneIndex by remember { mutableStateOf<Int?>(null) }
    var sceneTitleTerm by remember { mutableStateOf("") }
    var sceneDurationTerm by remember { mutableStateOf("15") }
    var scenePromptTerm by remember { mutableStateOf("") }
    var sceneStyleTerm by remember { mutableStateOf("Cinematic") }
    var sceneVoiceTerm by remember { mutableStateOf("") }

    val audioOptions = listOf("Cinematic Dark Synth", "Cosmic Ambient Drone", "High-Tech Cyberbeat", "Orchestral Rise")
    val styleOptions = listOf("Realistic Cinematic", "Cyberpunk", "Detailed 3D Render", "Cosmic Hologram", "Sci-Fi Surreal", "Japanese Anime")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Title Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("LONG COALESCE SYSTEM SETUP", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    OutlinedTextField(
                        value = title,
                        onValueChange = { viewModel.updateNewVideoTitle(it) },
                        label = { Text("Video Title Concept", color = TextGray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            }
        }

        // Scene list title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STORYBOARD SECTIONS / SEQUENCE (${scenes.size})",
                    color = CyberCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Button(
                    onClick = {
                        editingSceneIndex = -1
                        sceneTitleTerm = ""
                        sceneDurationTerm = "15"
                        scenePromptTerm = ""
                        sceneStyleTerm = "Cinematic"
                        sceneVoiceTerm = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("+ Add Custom Scene", color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Section custom pop-up scene details creator
        if (editingSceneIndex != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                    border = BorderStroke(1.dp, ElectricGold.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (editingSceneIndex == -1) "ADD NEW STORYBOARD SCENE" else "MODIFY SCENE #${editingSceneIndex!! + 1}",
                            color = ElectricGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = sceneTitleTerm,
                            onValueChange = { sceneTitleTerm = it },
                            placeholder = { Text("Introductory Scene", color = TextGray, fontSize = 13.sp) },
                            label = { Text("Scene Title", color = TextGray) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricGold, unfocusedBorderColor = DarkBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = sceneDurationTerm,
                                onValueChange = { sceneDurationTerm = it },
                                placeholder = { Text("15", color = TextGray) },
                                label = { Text("Duration (secs)", color = TextGray) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricGold, unfocusedBorderColor = DarkBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                            )

                            // Style Dropdown mockup buttons
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Render Style Preset", color = TextGray, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .border(1.dp, DarkBorder, RoundedCornerShape(4.dp))
                                        .clickable {
                                            val currentIdx = styleOptions.indexOf(sceneStyleTerm)
                                            val nextIdx = (currentIdx + 1) % styleOptions.size
                                            sceneStyleTerm = styleOptions[nextIdx]
                                        }
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(sceneStyleTerm, color = Color.White, fontSize = 13.sp)
                                    Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Next style", tint = ElectricGold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = scenePromptTerm,
                            onValueChange = { scenePromptTerm = it },
                            placeholder = { Text("E.g. Shifting camera zooming onto rotating core of reactor", color = TextGray, fontSize = 12.sp) },
                            label = { Text("Visual Render Prompt (Detailed instructions)", color = TextGray) },
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricGold, unfocusedBorderColor = DarkBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = sceneVoiceTerm,
                            onValueChange = { sceneVoiceTerm = it },
                            placeholder = { Text("E.g. In late 2060, intelligence hubs started linking organically with synapses.", color = TextGray, fontSize = 12.sp) },
                            label = { Text("Voiceover Narration Script text (Synthesizer)", color = TextGray) },
                            modifier = Modifier.fillMaxWidth().height(80.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricGold, unfocusedBorderColor = DarkBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { editingSceneIndex = null }) {
                                Text("Discard", color = TextGray)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = {
                                    val secs = sceneDurationTerm.toIntOrNull() ?: 15
                                    if (sceneTitleTerm.isNotBlank() && scenePromptTerm.isNotBlank()) {
                                        viewModel.addNewScene(sceneTitleTerm, secs, scenePromptTerm, sceneStyleTerm, sceneVoiceTerm)
                                        editingSceneIndex = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricGold)
                            ) {
                                Text("Append Scene", color = SpaceNavy, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Render actual scenes in vertical order
        itemsIndexed(scenes) { index, scene ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(CyberCyan.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${index + 1}", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(scene.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CyberCyan.copy(alpha = 0.10f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text("${scene.durationSeconds}s", color = CyberCyan, fontSize = 9.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Prompt: ${scene.scenePrompt}",
                            color = TextGray,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "Voice: ${scene.voiceoverText}",
                            color = TextGray,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }

                    Row {
                        IconButton(onClick = { viewModel.removeScene(index) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Remove scene", tint = ErrorRed, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Global Parameters Card (Audio track, scale AspectRatio, Fps)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("GLOBAL SYNTH CONSTANTS", color = CyberCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Audio Track Toggle
                    Text("Atmospheric Backing SFX Track", color = TextWhite, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(1.dp, DarkBorder, RoundedCornerShape(6.dp))
                            .clickable {
                                val curIdx = audioOptions.indexOf(audioTrack)
                                val nextIdx = (curIdx + 1) % audioOptions.size
                                viewModel.updateNewVideoAudio(audioOptions[nextIdx])
                            }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(audioTrack, color = Color.White, fontSize = 13.sp)
                        Icon(imageVector = Icons.Default.MusicNote, contentDescription = "Audio track", tint = CyberCyan)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        // Aspect Ratio Toggle
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Aspect Format Ratio", color = TextWhite, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .border(1.dp, DarkBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        val nextAspect = if (aspectRatio == "16:9") "9:16" else "16:9"
                                        viewModel.updateNewVideoAspectRatio(nextAspect)
                                    }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(aspectRatio, color = Color.White, fontSize = 13.sp)
                                Icon(imageVector = Icons.Default.AspectRatio, contentDescription = "Aspect format", tint = CyberCyan, modifier = Modifier.size(18.dp))
                            }
                        }

                        // FPS Toggle
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Video Frame Rate", color = TextWhite, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .border(1.dp, DarkBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        val nextFps = if (fps == 30) 60 else 30
                                        viewModel.updateNewVideoFps(nextFps)
                                    }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${fps} FPS", color = Color.White, fontSize = 13.sp)
                                Icon(imageVector = Icons.Default.Speed, contentDescription = "Frame rate speed", tint = CyberCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Final Submissions Actions Bottom
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    border = BorderStroke(1.dp, DarkBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite),
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("CANCEL")
                }

                Button(
                    onClick = { viewModel.triggerVideoGeneration() },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.weight(2f).height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    enabled = scenes.isNotEmpty()
                ) {
                    Icon(imageVector = Icons.Default.Bolt, contentDescription = "Coalesce", tint = SpaceNavy)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SPAWN PARALLEL SYNTH", color = SpaceNavy, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// -------------------------------------------------------------
// LIVE PROCESSING GRAPHICS SCREEN WITH CONSOLE TERMINAL
// -------------------------------------------------------------
@Composable
fun ActiveVideoRenderingMonitor(
    viewModel: OrchestratorViewModel,
    job: LongVideoJob
) {
    val progress by viewModel.videoProgress.collectAsState()
    val statusText by viewModel.videoStatusText.collectAsState()
    val logs by viewModel.videoLogLines.collectAsState()

    val terminalScrollState = rememberScrollState()

    // auto scroll to bottom of logs on new log line
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            terminalScrollState.animateScrollTo(terminalScrollState.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Glowing Render Box Header
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(2.dp, CyberCyan),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    color = CyberCyan,
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(80.dp),
                    trackColor = DarkBorder
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = statusText.uppercase(),
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                val completionPercentage = (progress * 100).toInt()
                Text(
                    text = "Total Job Integration Progress: $completionPercentage%",
                    color = TextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Active details bar
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
            border = BorderStroke(1.dp, DarkBorder),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Movie, contentDescription = "Active render", tint = ElectricGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Constructing: \"${job.title}\"", color = TextWhite, fontSize = 12.sp, maxLines = 1, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(ElectricGold.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Scene ${job.currentRenderingScene}/${job.scenes.size}", color = ElectricGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Realtime logs Terminal screen
        Text(
            text = "LIVE INTEGRATOR DIAGNOSTICS STREAM",
            color = CyberCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            border = BorderStroke(1.dp, DarkBorder),
            shape = RoundedCornerShape(8.dp)
        ) {
            Box(modifier = Modifier.padding(12.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(terminalScrollState),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    logs.forEach { line ->
                        Text(
                            text = line,
                            color = Color(0xFF64FFDA), // terminals style green
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                    
                    if (progress < 1.0f) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp, 12.dp)
                                    .background(Color(0xFF64FFDA))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Processing synthesis frames...", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// -------------------------------------------------------------
// COMPLETED MASTER: RICH HIGH-TECH VIDEO PLAYER CANVAS & AUDIO EXPLORER
// -------------------------------------------------------------
@Composable
fun CompletedVideoDetailWorkspace(
    viewModel: OrchestratorViewModel,
    job: LongVideoJob
) {
    var isPlaying by remember { mutableStateOf(false) }
    var playProgress by remember { mutableStateOf(0f) }
    var frameTicker by remember { mutableStateOf(0) }
    var activeExploringSceneIndex by remember { mutableStateOf(0) }

    val sceneCount = job.scenes.size
    val totalDurationSeconds = job.scenes.sumOf { it.durationSeconds }

    // Simulating moving framework play frames when playing
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                delay(120) // loop frequency speed
                frameTicker = (frameTicker + 1) % 100
                playProgress = (playProgress + 0.012f)
                if (playProgress >= 1f) {
                    playProgress = 0f
                    isPlaying = false
                }
            }
        }
    }

    // derive active scene from the current playing timeline position
    val activeScene = if (isPlaying) {
        val total_secs = (playProgress * totalDurationSeconds).toInt()
        var currentAcc = 0
        var foundIdx = 0
        job.scenes.forEachIndexed { sIdx, sc ->
            currentAcc += sc.durationSeconds
            if (total_secs <= currentAcc) {
                foundIdx = sIdx
                return@forEachIndexed
            }
        }
        job.scenes.getOrNull(foundIdx) ?: job.scenes[0]
    } else {
        job.scenes.getOrNull(activeExploringSceneIndex) ?: job.scenes[0]
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High fidelity Retro cyber player canvas
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                border = BorderStroke(2.dp, CyberCyan.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    // Simulated Display frame box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(SpaceNavy)
                            .border(BottomBorderStroke(1.dp, DarkBorder))
                    ) {
                        // Drawing custom neon atmospheric grids & shifting circles triggered by play frames
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val canvasW = size.width
                            val canvasH = size.height

                            // Draw subtle techno cyber grid lines
                            val gridSpacing = 40f
                            for (x in 0..(canvasW / gridSpacing).toInt()) {
                                drawLine(
                                    color = Color(0xFF0D47A1).copy(alpha = 0.4f),
                                    start = androidx.compose.ui.geometry.Offset(x * gridSpacing, 0f),
                                    end = androidx.compose.ui.geometry.Offset(x * gridSpacing, canvasH),
                                    strokeWidth = 1f
                                )
                            }
                            for (y in 0..(canvasH / gridSpacing).toInt()) {
                                drawLine(
                                    color = Color(0xFF0D47A1).copy(alpha = 0.4f),
                                    start = androidx.compose.ui.geometry.Offset(0f, y * gridSpacing),
                                    end = androidx.compose.ui.geometry.Offset(canvasW, y * gridSpacing),
                                    strokeWidth = 1f
                                )
                            }

                            // Dynamic particle shapes linked to simulation ticker
                            val tickRad = (frameTicker * 2) % 150f
                            val centerOffset = androidx.compose.ui.geometry.Offset(canvasW / 2f, canvasH / 2f)
                            
                            drawCircle(
                                color = CyberCyan.copy(alpha = if (isPlaying) 0.18f else 0.08f),
                                radius = 20f + tickRad,
                                center = centerOffset
                            )

                            drawCircle(
                                color = ElectricGold.copy(alpha = if (isPlaying) 0.15f else 0.05f),
                                radius = 80f - (tickRad / 2),
                                center = centerOffset
                            )

                            // Graphic layout depending on style
                            val sceneStyle = activeScene.style
                            if (sceneStyle == "Cyberpunk") {
                                // Draw horizontal glowing lines
                                drawLine(
                                    color = Color.Magenta.copy(alpha = 0.70f),
                                    start = androidx.compose.ui.geometry.Offset(50f + frameTicker * 4, canvasH / 3f),
                                    end = androidx.compose.ui.geometry.Offset(250f + frameTicker * 4, canvasH / 3f),
                                    strokeWidth = 6f
                                )
                            } else if (sceneStyle == "Detailed 3D Render") {
                                // Draw rotating polygons
                                drawCircle(
                                    color = CyberCyan,
                                    radius = 12f,
                                    center = androidx.compose.ui.geometry.Offset(centerOffset.x + (Math.sin(frameTicker/10.0)*100).toFloat(), centerOffset.y)
                                )
                            } else {
                                // Shifting atmospheric waves
                                drawLine(
                                    color = ElectricGold,
                                    start = androidx.compose.ui.geometry.Offset(0f, canvasH - 50f - (Math.sin(frameTicker/8.0)*20).toFloat()),
                                    end = androidx.compose.ui.geometry.Offset(canvasW, canvasH - 50f - (Math.cos(frameTicker/8.0)*20).toFloat()),
                                    strokeWidth = 4f
                                )
                            }
                        }

                        // Text indicators overlay inside video
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.7f))
                                    .border(1.dp, CyberCyan, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "PLAYING SIMULATOR",
                                    color = CyberCyan,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(6.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = activeScene.style.uppercase(),
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Dynamic narration subtitle box
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "\"${activeScene.voiceoverText}\"",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Seek controls bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(onClick = { isPlaying = !isPlaying }) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                contentDescription = "Play button",
                                tint = CyberCyan,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Slider(
                            value = playProgress,
                            onValueChange = { playProgress = it },
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = CyberCyan,
                                activeTrackColor = CyberCyan,
                                inactiveTrackColor = Color.DarkGray
                            )
                        )

                        val currentSec = (playProgress * totalDurationSeconds).toInt()
                        Text(
                            text = String.format("%02d:%02d / %02d:%02d", currentSec / 60, currentSec % 60, totalDurationSeconds / 60, totalDurationSeconds % 60),
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Active segment script insights
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "CURRENTLY RENDERED SECTION DETAILS",
                        color = CyberCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Segment #${activeScene.sceneNumber}: ${activeScene.title}",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Visual Prompt Sequence:\n${activeScene.scenePrompt}",
                        color = TextGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Synthesized Voiceover script text:\n${activeScene.voiceoverText}",
                        color = TextGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val designatedEngine = when (activeScene.sceneNumber % 3) {
                            1 -> "OpenAI Sora v2"
                            2 -> "Runway Gen-3 Alpha"
                            else -> "Luma Dream Machine"
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SpaceNavy)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Engine: $designatedEngine", color = ElectricGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SpaceNavy)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Aspect Format: ${job.aspectRatio}", color = CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Export Actions Group
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Download mp4
                Button(
                    onClick = {
                        Toast.makeText(viewModel.hashCode().let { null } ?: android.os.Looper.getMainLooper().let { null } ?: null, "Long video file (${job.renderedFilePath ?: "sora_master.mp4"}) successfully saved to downloads folder!", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Download, contentDescription = "Download Video", tint = SpaceNavy)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("DOWNLOAD MP4", color = SpaceNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Export Storyboard
                OutlinedButton(
                    onClick = {
                        Toast.makeText(viewModel.hashCode().let { null } ?: android.os.Looper.getMainLooper().let { null } ?: null, "Coalesced script-board successfully exported to schema PDF!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Export design", tint = CyberCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SHARE SCHEMA", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Detailed Render performance breakdown
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepSlateCard),
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "INTEGRATOR SYNTH COGNITIVE COSTS",
                        color = CyberCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val renderedFrames = totalDurationSeconds * job.fps
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Synthesized Frame Count", color = TextGray)
                        Text("$renderedFrames frames (${job.fps}fps)", color = Color.White)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Actual Integration Speed", color = TextGray)
                        Text("2.4x Real-time", color = Color.White)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Simulated MultiMind Cost", color = TextGray)
                        Text(String.format("$%.2f", job.totalCost), color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// -------------------------------------------------------------
// HELPER DRAWABLE LINE OR BORDERS
// -------------------------------------------------------------
fun BottomBorderStroke(width: androidx.compose.ui.unit.Dp, color: Color): BorderStroke {
    return BorderStroke(width, color)
}

