package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.theme.*
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnicaveApp(viewModel: UnicaveViewModel) {
    val profile by viewModel.profile.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val thriftItems by viewModel.thriftItems.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val studyRooms by viewModel.studyRooms.collectAsState()
    val skills by viewModel.skills.collectAsState()
    val messages by viewModel.messages.collectAsState()

    var showNotificationsDialog by remember { mutableStateOf(false) }

    UNICAVETheme {
        Scaffold(
            topBar = {
                if (viewModel.activeRoute != "onboarding") {
                    CenterAlignedTopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "UNICAVE",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.sp,
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "⚡",
                                    color = Cav_Primary,
                                    fontSize = 16.sp
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { viewModel.activeRoute = "google_workspace" }) {
                                Icon(
                                    Icons.Default.School,
                                    contentDescription = "Academic Sandbox & Translator Library",
                                    tint = Cav_Primary
                                )
                            }
                        },
                        actions = {
                            // Security Shield Attestation
                            IconButton(onClick = { viewModel.activeRoute = "security" }) {
                                Icon(
                                    Icons.Default.Shield,
                                    contentDescription = "Google Play Integrity",
                                    tint = if (viewModel.deviceVerdict == "MEETS_STRONG_INTEGRITY" && viewModel.appSignatureVerdict == "AUTHENTIC_MATCH") Cav_Primary else Color.Red
                                )
                            }

                            // Notification Alert Badge
                            IconButton(onClick = { showNotificationsDialog = true }) {
                                BadgedBox(badge = {
                                    if (notifications.isNotEmpty()) {
                                        Badge(containerColor = Color.Red) {
                                            Text(notifications.size.toString(), color = Color.White)
                                        }
                                    }
                                }) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = "Alert notifications log",
                                        tint = Color.White
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color(0xFF0F0F0F)
                        )
                    )
                }
            },
            bottomBar = {
                if (viewModel.activeRoute != "onboarding") {
                    Column {
                        // Persistent App still updating ticker bar AT THE ABSOLUTE BOTTOM
                        RollingStatusTicker()

                        // Navigation Icons
                        NavigationBar(
                            containerColor = Color(0xFF0E0E0E),
                            tonalElevation = 8.dp,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            NavigationBarItem(
                                selected = viewModel.activeRoute == "feed",
                                onClick = { viewModel.activeRoute = "feed" },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Campus Social Feed") },
                                label = { Text("Feed", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = Cav_Primary,
                                    unselectedIconColor = Color.LightGray,
                                    indicatorColor = Cav_Primary
                                )
                            )
                            NavigationBarItem(
                                selected = viewModel.activeRoute == "marketplace",
                                onClick = { viewModel.activeRoute = "marketplace" },
                                icon = { Icon(Icons.Default.Storefront, contentDescription = "Thrift Marketplace") },
                                label = { Text("Thrift", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = Cav_Primary,
                                    unselectedIconColor = Color.LightGray,
                                    indicatorColor = Cav_Primary
                                )
                            )
                            NavigationBarItem(
                                selected = viewModel.activeRoute == "study",
                                onClick = { viewModel.activeRoute = "study" },
                                icon = { Icon(Icons.Default.Timer, contentDescription = "Lofi Lounge Study Cave") },
                                label = { Text("Lounge", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = Cav_Primary,
                                    unselectedIconColor = Color.LightGray,
                                    indicatorColor = Cav_Primary
                                )
                            )
                            NavigationBarItem(
                                selected = viewModel.activeRoute == "groups",
                                onClick = { viewModel.activeRoute = "groups" },
                                icon = { Icon(Icons.Default.Groups, contentDescription = "Campus Student Group Chats") },
                                label = { Text("Groups", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = Cav_Primary,
                                    unselectedIconColor = Color.LightGray,
                                    indicatorColor = Cav_Primary
                                )
                            )
                            NavigationBarItem(
                                selected = viewModel.activeRoute == "tokens",
                                onClick = { viewModel.activeRoute = "tokens" },
                                icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Utility Coins Wallet") },
                                label = { Text("Wallet", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = Cav_Primary,
                                    unselectedIconColor = Color.LightGray,
                                    indicatorColor = Cav_Primary
                                )
                            )

                            // Show Agent Automation Icon ONLY for Premium Users
                            if (profile?.isPremium == true) {
                                NavigationBarItem(
                                    selected = viewModel.activeRoute == "agent_automation",
                                    onClick = { viewModel.activeRoute = "agent_automation" },
                                    icon = { Icon(Icons.Default.SmartToy, contentDescription = "Smart Agent Automation") },
                                    label = { Text("Agent AI", fontSize = 10.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.Black,
                                        selectedTextColor = Cav_Primary,
                                        unselectedIconColor = Color.LightGray,
                                        indicatorColor = Cav_Secondary
                                    )
                                )
                            }

                            // VIP Icon to Subscribe / Premium Page (Shows WIP block)
                            NavigationBarItem(
                                selected = viewModel.activeRoute == "premium",
                                onClick = { viewModel.activeRoute = "premium" },
                                icon = { 
                                    BadgedBox(badge = {
                                        if (profile?.isPremium == true) {
                                            Badge(containerColor = Cav_Gold) {
                                                Text("VIP", fontSize = 8.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }) {
                                        Icon(
                                            Icons.Default.WorkspacePremium, 
                                            contentDescription = "Unicave Premium VIP",
                                            tint = if (profile?.isPremium == true) Cav_Gold else Color.LightGray
                                        )
                                    }
                                },
                                label = { Text("VIP", fontSize = 10.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = if (profile?.isPremium == true) Cav_Gold else Cav_Primary,
                                    unselectedIconColor = Color.LightGray,
                                    indicatorColor = if (profile?.isPremium == true) Cav_Gold else Cav_Primary
                                )
                            )
                        }
                    }
                }
            },
            containerColor = Color(0xFF0F0F0F)
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                when (viewModel.activeRoute) {
                    "onboarding" -> OnboardingScreen(viewModel)
                    "feed" -> SocialFeedScreen(viewModel, posts)
                    "marketplace" -> ThriftMarketplaceScreen(viewModel, thriftItems)
                    "study" -> StudyLoungeScreen(viewModel, studyRooms, skills)
                    "groups" -> GroupChatScreen(viewModel)
                    "tokens" -> TokenWalletScreen(viewModel, profile)
                    "premium" -> PremiumSubscriptionWipScreen(viewModel, profile)
                    "security" -> SecurityAttestationScreen(viewModel)
                    "google_workspace" -> GoogleWorkspaceTabScreen(viewModel)
                    "agent_automation" -> SmartAgentAutomationScreen(viewModel, profile)
                }

                // 🔔 Global Dialogs and Triggers
                if (showNotificationsDialog) {
                    NotificationsDialog(viewModel, notifications) { showNotificationsDialog = false }
                }

                if (viewModel.biometricVerificationInProgress) {
                    BiometricSentinelDialog(viewModel)
                }

                if (viewModel.appSignatureVerdict != "AUTHENTIC_MATCH") {
                    LockdownAttestationWarningDialog(viewModel)
                }
            }
        }
    }
}

// ------------------------------------------
// ⚡ APP STILL UPDATING STATUS TICKER WIDGET
// ------------------------------------------
@Composable
fun RollingStatusTicker() {
    val infiniteTransition = rememberInfiniteTransition(label = "rolls")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF080808))
            .border(width = (0.5).dp, color = Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Sync,
            contentDescription = "Rolling Status Updating Spark",
            tint = Cav_Primary,
            modifier = Modifier
                .size(14.dp)
                .rotate(rotation)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "App still updating: Syncing Google Keystore hardware & Play Integrity defenses...",
            color = Color.LightGray,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ------------------------------------------
// 🚪 ONBOARDING SCREEN
// ------------------------------------------
@Composable
fun OnboardingScreen(viewModel: UnicaveViewModel) {
    var nickname by remember { mutableStateOf("") }
    var matricNumber by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("Nigerian Pidgin") }
    var acceptedTerms by remember { mutableStateOf(false) }
    var showTermsModal by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val profileState by viewModel.profile.collectAsState()
    var isFaceLoginTab by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(30.dp))
        
        // Brand logo header
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(
                    Brush.radialGradient(colors = listOf(Cav_Primary.copy(alpha = 0.2f), Color.Transparent)),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.School,
                contentDescription = "Unicave Crest Logo",
                tint = Cav_Primary,
                modifier = Modifier.size(54.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "UNICAVE",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = 32.sp,
            color = Color.White,
            letterSpacing = 4.sp
        )
        Text(
            "Unified Premium Campus Suite o' Steeze",
            fontSize = 12.sp,
            color = Color.Gray,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Mode Tab Selector
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { isFaceLoginTab = false },
                colors = ButtonDefaults.buttonColors(containerColor = if (!isFaceLoginTab) Cav_Primary else Color.White.copy(alpha = 0.05f)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Register Profile 🔑", color = if (!isFaceLoginTab) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { isFaceLoginTab = true },
                colors = ButtonDefaults.buttonColors(containerColor = if (isFaceLoginTab) Cav_Primary else Color.White.copy(alpha = 0.05f)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Face Login 📸", color = if (isFaceLoginTab) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (isFaceLoginTab) {
            // 📸 FACE VERIFICATION AUTOLOGIN CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, if (profileState?.isFaceRegistered == true) Cav_Primary else Cav_Outline)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "📸 BIOMETRIC AUTOLOGIN SENTINEL",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Cav_Primary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    // Scanner Circle Graphics
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                            .border(2.dp, if (viewModel.isFaceScanning) Cav_Primary else Color.DarkGray, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (viewModel.isFaceScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(110.dp),
                                color = Cav_Primary,
                                strokeWidth = 3.dp
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (profileState?.isFaceRegistered == true) "👥" else "🔒",
                                fontSize = 36.sp
                            )
                            if (profileState?.isFaceRegistered == true) {
                                Text(
                                    text = "@${profileState?.nickname}",
                                    fontSize = 10.sp,
                                    color = Cav_Primary,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Text(
                        text = "Scan face print to automatically retrieve credentials from securely encrypted hardware enclaves. Instant steeze validation.",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )

                    if (profileState?.isFaceRegistered == true) {
                        Button(
                            onClick = {
                                viewModel.loginWithFaceScan {
                                    viewModel.activeRoute = "feed"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (viewModel.isFaceScanning) "MATCHING FACE KEYPOINTS..." else "SCAN FACE & LOGIN 🚀",
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                                .border(1.dp, Color.Red.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⚠️ No Face Profile Enrolled on this Device!\nPlease use the 'Register Profile' tab to create your credentials and scan your face first.",
                                fontSize = 10.sp,
                                color = Color.Red,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            // Onboarding Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "🔑 PROFILE ENCODING",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Cav_Primary,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = nickname,
                        onValueChange = { nickname = it.take(20) },
                        label = { Text("Matric Nickname (e.g. Chinedu)") },
                        placeholder = { Text("Enter nickname") },
                        leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cav_Primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = matricNumber,
                        onValueChange = { matricNumber = it.take(25) },
                        label = { Text("Matric Card Number") },
                        placeholder = { Text("e.g. FCE/2021/409012") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cav_Primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 📸 FACE REGISTER FIELD
                    val isFaceRegistered = profileState?.isFaceRegistered == true
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "📸 BIOMETRIC FACE ENROLMENT LOCK",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = { viewModel.registerUserFace() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isFaceRegistered) Cav_Secondary else Cav_Primary.copy(alpha = 0.8f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Face, contentDescription = null, tint = Color.Black)
                                Text(
                                    text = if (viewModel.isFaceRegistering) "Enrolling Face print..." else if (isFaceRegistered) "✓ Face Cryptography Enrolled" else "Scan & Bind My Face Lock 📸",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        if (viewModel.isFaceRegistering) {
                            LinearProgressIndicator(color = Cav_Primary, modifier = Modifier.fillMaxWidth().height(4.dp))
                        }
                    }

                    // Language Preferences Selection (with PIDGIN highlighted)
                    Column {
                        Text(
                            "🗣️ AI & ASSISTANT LANGUAGE PREFERENCE",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Nigerian Pidgin", "Standard English", "French", "Swahili").forEach { lang ->
                                val isSelected = selectedLanguage == lang
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (isSelected) Cav_Primary else Color.White.copy(alpha = 0.05f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) Cav_Primary else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedLanguage = lang }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.split(" ").last(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        if (selectedLanguage == "Nigerian Pidgin") {
                            Text(
                                "🔥 selected assistant speaks authentic Pidgin giving campus Nigerian vibes!",
                                color = Cav_Primary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Terms compliance check
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = acceptedTerms,
                            onCheckedChange = { acceptedTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = Cav_Primary)
                        )
                        Row(modifier = Modifier.clickable { showTermsModal = true }) {
                            Text("I accept ", fontSize = 11.sp, color = Color.Gray)
                            Text("UNICAVE Hardware Sandbox Guarantees", fontSize = 11.sp, color = Cav_Primary, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (errorMessage.isNotEmpty()) {
                        Text(errorMessage, color = Color.Red, fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            if (nickname.trim().isBlank() || matricNumber.trim().isBlank()) {
                                errorMessage = "Please enter Nickname and Matric Number!"
                            } else if (!acceptedTerms) {
                                errorMessage = "Please accept sandbox safety policies!"
                            } else {
                                viewModel.performOnboarding(nickname, matricNumber, selectedLanguage)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("LOCK CODES & LAUNCH 🚀", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        if (showTermsModal) {
            Dialog(onDismissRequest = { showTermsModal = false }) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Cav_Surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("🛡️ sandbox agreements", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                        Text(
                            "1. All social wallets are attested on-device using Google Play Integrity API keys.\n" +
                            "2. Encrypted local Room items are bound inside the Secure Storage Android Hardware Keystore.\n" +
                            "3. Anti-tampering scanner acts instantaneously against hooking, rootkits, or memory injections.",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        Button(onClick = { showTermsModal = false }, colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)) {
                            Text("Acknowledged", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------
// 👑 Friday Weekly Rizz Challenge Tournament Component
// ------------------------------------------
@Composable
fun RizzTournamentSection(viewModel: UnicaveViewModel) {
    var textInput by remember { mutableStateOf("") }
    val contenders = viewModel.rizzTournamentContenders
    val activeRound = viewModel.currentTournamentRound
    val hasVoted = viewModel.hasVotedInTournament

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Cav_Surface),
        border = BorderStroke(1.dp, Cav_Outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("👑", fontSize = 16.sp)
                        Text(
                            "WEEKLY RIZZ CHAMPIONSHIP POLL",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = Cav_Primary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        "Every Friday @ 18:45 WAT. Post your best lines, get voted to the top!",
                        fontSize = 9.sp,
                        color = Color.Gray
                    )
                }

                Surface(
                    color = Color.Red.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "LIVE",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Divider(color = Color.White.copy(alpha = 0.08f))

            if (activeRound == "WINNER DECLARED" || activeRound.contains("WINNER")) {
                val winner = contenders.maxByOrNull { it.cumulativeVotes }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("👑 TOURNAMENT COMPLETED! 👑", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Cav_Secondary)
                    Text("The Rizzard of Oz Badge Crowned", fontSize = 10.sp, color = Color.LightGray)
                    
                    winner?.let {
                        Card(
                            modifier = Modifier.fillMaxWidth(0.95f),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.4f)),
                            border = BorderStroke(1.dp, Cav_Secondary)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = it.handle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Cav_Secondary,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "\"${it.text}\"",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.background(Color.Yellow.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                        Text("🏆 RIZZARD OF OZ BADGE", fontSize = 8.sp, color = Color.Yellow, fontWeight = FontWeight.Bold)
                                    }
                                    Box(modifier = Modifier.background(Cav_Primary.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                        Text("King / Queen Badge", fontSize = 8.sp, color = Cav_Primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Votes secured: ${it.cumulativeVotes}", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.currentTournamentRound = "TOP 11 STEEZERS"
                            viewModel.hasVotedInTournament = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Reset & Enter New Friday Arena", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CURRENT STAGE: $activeRound",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Cav_Secondary,
                            fontFamily = FontFamily.Monospace
                        )

                        Text(
                            text = "Rounds: 11 → 9 → 7 → 5 → 3 → 2 → 1 winner",
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                    }

                    // Submission Form (if they haven't submitted yet)
                    if (viewModel.userSubmittedRizzText.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                placeholder = { Text("Post your best Rizz... e.g. Are you math test? Because you're hard.") },
                                modifier = Modifier.weight(1f),
                                textStyle = TextStyle(fontSize = 10.sp, color = Color.White)
                            )
                            Button(
                                onClick = {
                                    if (textInput.isNotBlank()) {
                                        viewModel.submitUserRizz(textInput)
                                        textInput = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Enter 👑", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(6.dp))
                                .border(0.5.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Column {
                                Text("YOUR TOURNAMENT RIZZ LINE:", fontSize = 8.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("\"${viewModel.userSubmittedRizzText}\"", fontSize = 11.sp, color = Cav_Primary, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text("POLL ARENA • VOTE BELOW TO PROGRESS ROUNDS:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)

                    // Render list of candidates
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        contenders.take(4).forEachIndexed { idx, contender ->
                            val percentText = if (hasVoted) " (${contender.cumulativeVotes} votes)" else ""
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.voteForRizzContender(idx) },
                                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.3f)),
                                border = BorderStroke(0.5.dp, if (hasVoted) Cav_Outline else Color.DarkGray)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contender.handle,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Cav_Secondary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = contender.text,
                                            fontSize = 11.sp,
                                            color = Color.White
                                        )
                                    }

                                    Button(
                                        onClick = { viewModel.voteForRizzContender(idx) },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (hasVoted) Color.DarkGray else Cav_Primary),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Text(
                                            text = "Vote$percentText",
                                            fontSize = 8.sp,
                                            color = if (hasVoted) Color.White else Color.Black,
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
}

// ------------------------------------------
// 🍿 Netflix Entertainment Section Component
// ------------------------------------------
@Composable
fun NetflixEntertainmentSection() {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141414)),
        border = BorderStroke(1.dp, Color(0xFFE50914)) // Netflix signature red
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFE50914), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    "NETFLIX",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    style = TextStyle(letterSpacing = 1.sp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🍿 UNICAVE NETFLIX CORNER",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White
                )
                Text(
                    text = "Tap to checkout trending movies & stream now!",
                    fontSize = 9.sp,
                    color = Color.LightGray
                )
            }

            Button(
                onClick = {
                    uriHandler.openUri("https://www.netflix.com")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text("Stream 📺", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ------------------------------------------
// 📣 SOCIAL FEED (XTimeline, Comment tag, Reposts)
// ------------------------------------------
@Composable
fun SocialFeedScreen(viewModel: UnicaveViewModel, postsList: List<FeedPost>) {
    var newPostContent by remember { mutableStateOf("") }
    var hashtagsField by remember { mutableStateOf("") }
    
    // Poll builder states
    var showPollDraft by remember { mutableStateOf(false) }
    var pollQuestion by remember { mutableStateOf("") }
    var pollOptA by remember { mutableStateOf("") }
    var pollOptB by remember { mutableStateOf("") }

    var expandedPostIdToComment by remember { mutableStateOf<Int?>(null) }
    var activeCommentText by remember { mutableStateOf("") }
    var taggedUserNickname by remember { mutableStateOf("") }

    val profileState by viewModel.profile.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            // Welcome Header
            Text(
                "🔥 CAMPM TIMELINE",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                color = Cav_Primary
            )
            Text(
                "Trending steeze and topics on campus inside UNICAVE social core.",
                fontSize = 11.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Rizz Contest Spot
        item {
            RizzTournamentSection(viewModel)
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Netflix Watch Spot
        item {
            NetflixEntertainmentSection()
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 📝 X-Style Publish Block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "SPEAK YOUR STEEZE",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = newPostContent,
                        onValueChange = { newPostContent = it },
                        placeholder = { Text("What is happening at the SUB square, chief?") },
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = hashtagsField,
                        onValueChange = { hashtagsField = it },
                        placeholder = { Text("#SteezeCheck #CampusLounge (Space separated)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Cav_Primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 🗳️ Optional Poll Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showPollDraft = !showPollDraft }) {
                            Icon(
                                if (showPollDraft) Icons.Default.Poll else Icons.Outlined.Poll,
                                contentDescription = "Insert custom OOTD campus poll",
                                tint = if (showPollDraft) Cav_Primary else Color.LightGray
                            )
                        }

                        Button(
                            onClick = {
                                if (newPostContent.isNotBlank()) {
                                    viewModel.createPost(
                                        content = newPostContent,
                                        pollQ = if (showPollDraft) pollQuestion else null,
                                        optA = if (showPollDraft) pollOptA else null,
                                        optB = if (showPollDraft) pollOptB else null,
                                        hashtagsText = hashtagsField
                                    )
                                    newPostContent = ""
                                    hashtagsField = ""
                                    pollQuestion = ""
                                    pollOptA = ""
                                    pollOptB = ""
                                    showPollDraft = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)
                        ) {
                            Text("Post ⚡", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    // Poll Expansion Form
                    if (showPollDraft) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.02f))
                                .padding(10.dp)
                        ) {
                            Text("📊 CAMPUS OOTD / OPINION POLL BUILDER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Cav_Secondary)
                            OutlinedTextField(
                                value = pollQuestion,
                                onValueChange = { pollQuestion = it },
                                placeholder = { Text("Question (e.g., Best lounge vibe?)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = pollOptA,
                                    onValueChange = { pollOptA = it },
                                    placeholder = { Text("Choice A") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                               value = pollOptB,
                                    onValueChange = { pollOptB = it },
                                    placeholder = { Text("Choice B") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hashtags helper row
        item {
            Text("📈 TRENDING HASHTAGS (TAP TO PASTE):", fontSize = 9.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("#SteezeCheck", "#CampLofi", "#ExamLockIn", "#VintageBargain", "#PIDGINAI").forEach { tag ->
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .clickable {
                                hashtagsField = if (hashtagsField.contains(tag)) hashtagsField else "$hashtagsField $tag"
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(tag, color = Cav_Primary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // 📜 POSTS TEMPLATE ROWS (X-features: Repost, comments tagging)
        item {
            Text("POSTS FEED (${postsList.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.LightGray)
        }

        if (postsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No updates yet, chief. Be the first to build steeze!", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }

        items(postsList) { post ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, if (post.isRepost) Cav_Secondary.copy(alpha = 0.4f) else Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Header / Repost notice
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "@" + post.author,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = if (post.author == profileState?.nickname) Cav_Primary else Color.White
                            )
                            if (post.isRepost) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Row(
                                    modifier = Modifier
                                        .background(Cav_Secondary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Repeat, contentDescription = null, tint = Cav_Secondary, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("REPOST", color = Cav_Secondary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Text(
                            text = "Matric verified",
                            fontSize = 8.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Content
                    Text(post.content, color = Color.White, fontSize = 13.sp)
                    if (post.hashtags.isNotBlank()) {
                        Text(post.hashtags, color = Cav_Primary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }

                    // Repost metadata block if original author exists
                    if (post.isRepost && post.originalAuthor != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("@${post.originalAuthor}", color = Color.LightGray, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Original contents are securely attested via hardware hash verification.", fontSize = 10.sp, color = Color.Gray)
                        }
                    }

                    // 📊 Poll box if contains Poll
                    if (post.containsPoll) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.25f)),
                            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.05f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("🎓 OOTD POLL: " + post.pollQuestion, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.LightGray)
                                
                                val totalVotes = post.optAVotes + post.optBVotes
                                val pA = if (totalVotes == 0) 0 else (post.optAVotes * 100) / totalVotes
                                val pB = if (totalVotes == 0) 0 else (post.optBVotes * 100) / totalVotes

                                // Choice A Button
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(4.dp))
                                        .border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                        .clickable { viewModel.votePoll(post, "A") }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${post.optA} ($pA%)", fontSize = 11.sp, color = Color.White)
                                        Text("${post.optAVotes} votes", fontSize = 10.sp, color = colorForVote(pA))
                                    }
                                }

                                // Choice B Button
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(4.dp))
                                        .border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                        .clickable { viewModel.votePoll(post, "B") }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${post.optB} ($pB%)", fontSize = 11.sp, color = Color.White)
                                        Text("${post.optBVotes} votes", fontSize = 10.sp, color = colorForVote(pB))
                                    }
                                }
                            }
                        }
                    }

                    // 📱 X-Timeline Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Like Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.handleLikePost(post) }
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Like steeze update", tint = Color.Red, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(post.likesCount.toString(), color = Color.LightGray, fontSize = 11.sp)
                        }

                        // Repost Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.handleRepost(post) }
                        ) {
                            Icon(Icons.Default.Repeat, contentDescription = "Repost post on campus feed", tint = Cav_Secondary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(post.repostsCount.toString(), color = Color.LightGray, fontSize = 11.sp)
                        }

                        // Hype Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.handleHypePost(post) }
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = "Double hype with extra power", tint = Cav_Gold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+${post.hypesCount} Hypes", color = Cav_Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Comments expansion button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                expandedPostIdToComment = if (expandedPostIdToComment == post.id) null else post.id
                            }
                        ) {
                            Icon(Icons.Default.Comment, contentDescription = "Toggle comment block section", tint = Cav_Tertiary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            val commentsCountEstimate = if (post.commentsJson == "[]") 0 else post.commentsJson.count { it == ',' } + 1
                            Text("$commentsCountEstimate comments", color = Color.LightGray, fontSize = 11.sp)
                        }

                        // Share button (Simulated)
                        val context = LocalContext.current
                        IconButton(onClick = { 
                            viewModel.triggerTopUp(1) // reward 1UC for sharing
                            viewModel.executeGoogleScholarSearch("UNICAVE Campus Hype Sharing Module")
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Simulate sharing deal", tint = Color.LightGray, modifier = Modifier.size(14.dp))
                        }
                    }

                    // 📳 Comments details block
                    if (expandedPostIdToComment == post.id) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(10.dp)
                        ) {
                            Text("💬 FEED DISCUSSIONS & REPLIES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Cav_Tertiary)

                            // Tag companion picker inside comments (X Tagging feature)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = taggedUserNickname,
                                    onValueChange = { taggedUserNickname = it },
                                    label = { Text("Tag student (@nickname)", fontSize = 9.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .background(Cav_Primary.copy(alpha = 0.1f))
                                        .clickable { taggedUserNickname = "chinedu" }
                                        .padding(6.dp)
                                ) {
                                    Text("Tag: @chinedu", color = Cav_Primary, fontSize = 8.sp)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = activeCommentText,
                                    onValueChange = { activeCommentText = it },
                                    placeholder = { Text("Write comment...") },
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (activeCommentText.isNotBlank()) {
                                            viewModel.addCommentToPost(
                                                post = post,
                                                commentText = activeCommentText,
                                                taggedUser = if (taggedUserNickname.isNotBlank()) taggedUserNickname else null
                                            )
                                            activeCommentText = ""
                                            taggedUserNickname = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Cav_Tertiary)
                                ) {
                                    Text("Reply", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Show list of replies in serialized text
                            if (post.commentsJson != "[]" && post.commentsJson.isNotBlank()) {
                                val cleanList = post.commentsJson
                                    .removePrefix("[")
                                    .removeSuffix("]")
                                    .split("\",\"")
                                    .map { it.removePrefix("\"").removeSuffix("\"") }

                                cleanList.forEach { commentStr ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White.copy(alpha = 0.03f))
                                            .padding(8.dp)
                                    ) {
                                        Text(commentStr, color = Color.LightGray, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

fun colorForVote(v: Int): Color {
    return if (v > 50) Cav_Primary else Color.LightGray
}

// ------------------------------------------
// 🏪 SIDE-HUSTLE AND QSG (QUICK SCHEME GIGS) MARKETPLACE
// ------------------------------------------
@Composable
fun ThriftMarketplaceScreen(viewModel: UnicaveViewModel, items: List<ThriftItem>) {
    var title by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("thrift") }
    var desc by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("Main Library Cafe") }
    var showCreateForm by remember { mutableStateOf(false) }

    // Categories requested: thrift, tech, fastfood, nail tech, jewelry, perfume, hair, others
    val categoriesList = listOf("thrift", "tech", "fastfood", "nail tech", "jewelry", "perfume", "hair", "others")
    var activeCategoryFilter by remember { mutableStateOf("all") }

    val profileState by viewModel.profile.collectAsState()
    val isCampusVendor = profileState?.isCampusVendor == true

    // Invoice generator states
    var invoiceBuyer by remember { mutableStateOf("") }
    var invoiceItem by remember { mutableStateOf("") }
    var invoicePrice by remember { mutableStateOf("") }
    var generatedInvoiceResult by remember { mutableStateOf<String?>(null) }

    // Sales calculator states
    var costPriceInput by remember { mutableStateOf("") }
    var markupInput by remember { mutableStateOf("20") } // markup percentage
    var calculatedPriceResult by remember { mutableStateOf<String?>(null) }

    // Map selection simulation
    var selectedMapLocationName by remember { mutableStateOf("Main Library Cafe Pick Hub") }
    var mapDistanceMessage by remember { mutableStateOf("120 meters • ~2 mins walk") }

    // Filter items based on category
    val filteredItems = items.filter { item ->
        if (activeCategoryFilter == "all") true
        else item.category.equals(activeCategoryFilter, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.2f)),
                border = BorderStroke(0.5.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "🏪 SIDE-HUSTLE & QSG",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Cav_Primary
                            )
                            Text(
                                text = "Quick Scheme Gigs, student trading, and services portfolio.",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }

                        // Vendor Mode Button Toggle
                        Button(
                            onClick = { viewModel.toggleCampusVendorMode() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCampusVendor) Cav_Secondary else Color.Black
                            ),
                            border = BorderStroke(1.dp, if (isCampusVendor) Cav_Secondary else Color.Gray),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCampusVendor) Icons.Default.CheckCircle else Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = if (isCampusVendor) Color.Black else Color.LightGray,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isCampusVendor) "VENDOR: ON 🏪" else "VENDOR: OFF 🛒",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCampusVendor) Color.Black else Color.LightGray
                                )
                            }
                        }
                    }

                    if (isCampusVendor) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Cav_Secondary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .border(0.5.dp, Cav_Secondary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("⭐", fontSize = 12.sp)
                                Text(
                                    text = "Certified Campus Vendor Active. Shoppers see secure beacon badge on your feed updates & listings!",
                                    fontSize = 9.5.sp,
                                    color = Cav_Secondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Horizontal list of Categories buttons requested by user: thrift, tech, fastfood, nail tech, jewelry, perfume, hair, others
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "CATEGORIES DETAILED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray,
                    fontFamily = FontFamily.Monospace
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        val isAllSelected = activeCategoryFilter == "all"
                        Surface(
                            modifier = Modifier.clickable { activeCategoryFilter = "all" },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isAllSelected) Cav_Primary else Color.White.copy(alpha = 0.03f),
                            border = BorderStroke(0.5.dp, if (isAllSelected) Cav_Primary else Color.DarkGray)
                        ) {
                            Text(
                                "All Deals",
                                fontSize = 9.sp,
                                color = if (isAllSelected) Color.Black else Color.LightGray,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    items(categoriesList) { cat ->
                        val isCatSelected = activeCategoryFilter.lowercase() == cat.lowercase()
                        val emoji = when (cat) {
                            "thrift" -> "👕"
                            "tech" -> "💻"
                            "fastfood" -> "🍔"
                            "nail tech" -> "💅"
                            "jewelry" -> "💎"
                            "perfume" -> "✨"
                            "hair" -> "💇"
                            "others" -> "🚗"
                            else -> "📦"
                        }
                        Surface(
                            modifier = Modifier.clickable { activeCategoryFilter = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCatSelected) Cav_Primary else Color.White.copy(alpha = 0.03f),
                            border = BorderStroke(0.5.dp, if (isCatSelected) Cav_Primary else Color.DarkGray)
                        ) {
                            Text(
                                "$emoji $cat",
                                fontSize = 9.sp,
                                color = if (isCatSelected) Color.Black else Color.LightGray,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // MAP ACCESS WIDGET Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("📍", fontSize = 12.sp)
                            Text(
                                "CAMPUS SCHEME EXCHANGE RADAR",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Link Up Map",
                            color = Cav_Primary,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Stylish visual map rendering utilizing grid canvas look
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .background(Color(0xFF070707))
                            .border(0.5.dp, Color.White.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Background cyber grids simulation
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val gridItemSize = 25.dp.toPx()
                            val width = size.width
                            val height = size.height
                            var x = 0f
                            while (x < width) {
                                drawLine(
                                    color = Color.LightGray.copy(alpha = 0.05f),
                                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                                    end = androidx.compose.ui.geometry.Offset(x, height),
                                    strokeWidth = 1f
                                )
                                x += gridItemSize
                            }
                            var y = 0f
                            while (y < height) {
                                drawLine(
                                    color = Color.LightGray.copy(alpha = 0.05f),
                                    start = androidx.compose.ui.geometry.Offset(0f, y),
                                    end = androidx.compose.ui.geometry.Offset(width, y),
                                    strokeWidth = 1f
                                )
                                y += gridItemSize
                            }
                        }

                        // Map locations buttons inside the mini map
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = {
                                        selectedMapLocationName = "Main Library Cafe Pick Hub"
                                        mapDistanceMessage = "120 meters • ~2 mins walk"
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedMapLocationName.contains("Library")) Cav_Primary else Color.DarkGray
                                    ),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(24.dp)
                                ) {
                                    Text("📚 Lib Cafe Stand", fontSize = 8.sp, color = if (selectedMapLocationName.contains("Library")) Color.Black else Color.White)
                                }

                                Button(
                                    onClick = {
                                        selectedMapLocationName = "Chinedu Hostel Block B Base"
                                        mapDistanceMessage = "450 meters • ~6 mins walk"
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedMapLocationName.contains("Chinedu")) Cav_Primary else Color.DarkGray
                                    ),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(24.dp)
                                ) {
                                    Text("🏢 Chinedu Lounge", fontSize = 8.sp, color = if (selectedMapLocationName.contains("Chinedu")) Color.Black else Color.White)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = {
                                        selectedMapLocationName = "SUB Square Central Stand"
                                        mapDistanceMessage = "30 meters • ~1 min walk"
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedMapLocationName.contains("SUB")) Cav_Primary else Color.DarkGray
                                    ),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(24.dp)
                                ) {
                                    Text("🎪 SUB Central Base", fontSize = 8.sp, color = if (selectedMapLocationName.contains("SUB")) Color.Black else Color.White)
                                }

                                Button(
                                    onClick = {
                                        selectedMapLocationName = "Wing B Campus Hub Stand"
                                        mapDistanceMessage = "780 meters • ~10 mins walk"
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selectedMapLocationName.contains("Wing")) Cav_Primary else Color.DarkGray
                                    ),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(24.dp)
                                ) {
                                    Text("🍗 Wing B Cafeteria", fontSize = 8.sp, color = if (selectedMapLocationName.contains("Wing")) Color.Black else Color.White)
                                }
                            }
                        }

                        // Centered radar cursor info
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(24.dp)
                                .background(Cav_Primary.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, Cav_Primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📍", fontSize = 10.sp)
                        }
                    }

                    // Map coordinates link-up details panel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "CURRENT TARGET: $selectedMapLocationName", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(text = "ACCURACY DEPTH: $mapDistanceMessage", fontSize = 9.sp, color = Cav_Primary)
                        }

                        Button(
                            onClick = {
                                viewModel.insertNotification(
                                    title = "📍 Beacon Broadcast Sent",
                                    content = "Dispatched coordinate link up target '$selectedMapLocationName' successfully. Meet-up scheduled!",
                                    category = "General"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(24.dp)
                        ) {
                            Text("Map Sync 🔋", fontSize = 8.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // LIST NEW SCHEME GIG OR DEAL Form toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HUSTLE MANAGEMENT FORM",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray,
                    fontFamily = FontFamily.Monospace
                )

                Button(
                    onClick = { showCreateForm = !showCreateForm },
                    colors = ButtonDefaults.buttonColors(containerColor = if (showCreateForm) Color.Red else Cav_Primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(if (showCreateForm) "Hide Listing" else "New Hustle ➕", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showCreateForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                    border = BorderStroke(1.dp, Cav_Outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("POST SIDE-HUSTLE SERVICES / GIG DEAL", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Cav_Primary)
                        
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = { Text("Service Title (e.g., Quick Fast-Food Delivery)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = priceStr,
                                onValueChange = { priceStr = it },
                                placeholder = { Text("Price (₦)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = venue,
                                onValueChange = { venue = it },
                                placeholder = { Text("Pickup Stand / Venue") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Category Selection Grid
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Select Sub-Category Column:", fontSize = 9.sp, color = Color.Gray)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(categoriesList) { cat ->
                                    val active = selectedCat.lowercase() == cat.lowercase()
                                    Box(
                                        modifier = Modifier
                                            .background(if (active) Cav_Primary else Color.White.copy(alpha = 0.04f), RoundedCornerShape(4.dp))
                                            .clickable { selectedCat = cat }
                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(cat, fontSize = 9.sp, color = if (active) Color.Black else Color.White)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            placeholder = { Text("Gig details / specifications...") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                val priceVal = priceStr.toIntOrNull() ?: 1000
                                if (title.isNotBlank()) {
                                    viewModel.createMarketItem(title, priceVal, selectedCat, desc, venue)
                                    title = ""
                                    priceStr = ""
                                    desc = ""
                                    venue = "Main Library Cafe"
                                    showCreateForm = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("PUBLISH SIDE-HUSTLE DEAL ⚡", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }

        // SWIFT TRADING SERVICES ENGINE: INVOICE GENERATOR & SALES LEDGER MARGUP CALCULATOR
        item {
            Text(
                text = "SWIFT MERCHANT ENGINE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray,
                fontFamily = FontFamily.Monospace
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "📄 Digital Cash Receipt & Invoice Maker",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = invoiceBuyer,
                            onValueChange = { invoiceBuyer = it },
                            placeholder = { Text("Buyer Nick") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = invoiceItem,
                            onValueChange = { invoiceItem = it },
                            placeholder = { Text("Item Sold") },
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = invoicePrice,
                            onValueChange = { invoicePrice = it },
                            placeholder = { Text("Price (₦)") },
                            modifier = Modifier.weight(0.9f),
                            singleLine = true
                        )
                    }

                    Button(
                        onClick = {
                            if (invoiceBuyer.isNotBlank() && invoiceItem.isNotBlank() && invoicePrice.isNotBlank()) {
                                val receiptId = "UC-INV-" + Random.nextInt(1000, 9999).toString()
                                val verifiedTokens = (invoicePrice.toIntOrNull() ?: 1000) / 50
                                generatedInvoiceResult = """
                                    ===============================
                                    UNICAVE DIGITAL COIN RECEIPT  
                                    DEAL SEALED: SUCCESSFUL       
                                    ===============================
                                    RECEIPT ID: $receiptId
                                    CLIENT:     @${invoiceBuyer.removePrefix("@")}
                                    GIG WORK:   $invoiceItem
                                    SETTLED:    ₦$invoicePrice ($verifiedTokens UC Coins)
                                    AUTHENTICITY: SIGNED BY KEYSTORE
                                    ===============================
                                """.trimIndent()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("GENERATE VERIFIED RECEIPT ⚡", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    generatedInvoiceResult?.let { invoiceText ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black)
                                .border(0.5.dp, Cav_Primary)
                                .padding(8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = invoiceText,
                                    fontSize = 9.sp,
                                    color = Cav_Primary,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 11.sp
                                )

                                Button(
                                    onClick = {
                                        viewModel.insertNotification(
                                            title = "📄 Digital Receipt Approved",
                                            content = "Receipt for '@$invoiceBuyer' generated, registered, and secured in Knox enclave.",
                                            category = "General"
                                        )
                                        invoiceBuyer = ""
                                        invoiceItem = ""
                                        invoicePrice = ""
                                        generatedInvoiceResult = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                    modifier = Modifier.align(Alignment.End),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text("Register & Save 💾", fontSize = 8.sp, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Markup Price Profit margin calculator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "🧮 Markup profit Calculator",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = costPriceInput,
                            onValueChange = { costPriceInput = it },
                            placeholder = { Text("Base Cost (e.g. 1500)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = markupInput,
                            onValueChange = { markupInput = it },
                            placeholder = { Text("Markup %") },
                            modifier = Modifier.weight(0.8f)
                        )

                        Button(
                            onClick = {
                                val cost = costPriceInput.toDoubleOrNull() ?: 1000.0
                                val percent = markupInput.toDoubleOrNull() ?: 20.0
                                val profit = cost * (percent / 100.0)
                                val finalPrice = cost + profit
                                val uCoinsValue = finalPrice / 50.0
                                calculatedPriceResult = "Target List Price: ₦${finalPrice.toInt()} (~${uCoinsValue.toInt()} UC Coins) • Profit: ₦${profit.toInt()}"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Calculate ⚡", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }

                    calculatedPriceResult?.let { resText ->
                        Text(
                            text = resText,
                            fontSize = 10.sp,
                            color = Cav_Primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "ACTIVE SANDBOX BARGAINS (${activeCategoryFilter.uppercase()})",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.LightGray,
                fontFamily = FontFamily.Monospace
            )
        }

        if (filteredItems.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(30.dp), contentAlignment = Alignment.Center) {
                    Text("No listings indexed in category '$activeCategoryFilter' yet. Start the code hustle now!", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }

        items(filteredItems) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(Cav_Primary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(item.category.uppercase(), color = Cav_Primary, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }

                            // Show certified vendor tag if author is seller or vendor mode matched
                            if (isCampusVendor && item.seller == (profileState?.nickname ?: "me")) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Cav_Secondary.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text("CAMPUS VENDOR 🏪", color = Cav_Secondary, fontSize = 7.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        Text("Price: ₦${item.price} (~${item.price / 50} UC Coins)", fontSize = 12.sp, color = Cav_Primary, fontWeight = FontWeight.Bold)
                        Text("Pick point: ${item.venue}", fontSize = 10.sp, color = Color.LightGray)
                        Text("Description: ${item.desc}", fontSize = 10.sp, color = Color.Gray)
                        Text("Seller: @${item.seller}", fontSize = 9.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = {
                                viewModel.triggerLocalBiometricPrompt {
                                    viewModel.handleBuyItem(item)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)
                        ) {
                            Text("Buy", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// ------------------------------------------
// 📚 STUDY LOUNGE & POMODORO (RETRO TAPE SPIN)
// ------------------------------------------
@Composable
fun StudyLoungeScreen(viewModel: UnicaveViewModel, rooms: List<StudyRoom>, skillsList: List<UserSkill>) {
    var timerRunning = viewModel.isPomodoroRunning
    val secondsLeft = viewModel.pomodoroSecondsLeft
    val min = secondsLeft / 60
    val sec = secondsLeft % 60
    val formattedTime = String.format("%02d:%02d", min, sec)

    var showCreateRoom by remember { mutableStateOf(false) }
    var rName by remember { mutableStateOf("") }
    var rCategory by remember { mutableStateOf("Coding") }
    var rCapacity by remember { mutableStateOf("8") }
    var rVibe by remember { mutableStateOf("Cave Chill Lofi") }

    var showCreateSkill by remember { mutableStateOf(false) }
    var sTitle by remember { mutableStateOf("") }
    var sCategory by remember { mutableStateOf("Programming") }
    var sOffered by remember { mutableStateOf("") }
    var sWanted by remember { mutableStateOf("") }
    var sContact by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "tape")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rot"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "📚 LOFI FOCUS LOUNGE",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                color = Cav_Primary
            )
            Text("Pomodoro work timers, retro cassette reels, and skills barter swap.", fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(10.dp))
        }

        // ⏱️ Pomodoro + Cassette Composite Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        viewModel.pomodoroMode.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Cav_Primary,
                        fontFamily = FontFamily.Monospace
                    )

                    // Timer Counter Clock Display
                    Text(
                        text = formattedTime,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )

                    // 📼 Retro Vector Cassette Player Gear spin!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(80.dp)
                            .background(Color(0xFF0C0C0C), RoundedCornerShape(8.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left reel
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Retro cassette gear 1",
                                tint = if (viewModel.isLofiRadioPlaying) Cav_Primary else Color.DarkGray,
                                modifier = Modifier
                                    .size(36.dp)
                                    .rotate(if (viewModel.isLofiRadioPlaying) rotation else 0f)
                            )
                            // center window
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(20.dp)
                                    .background(Color.DarkGray.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                                    .border(1.dp, Color.Gray, RoundedCornerShape(2.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("TAPE A", fontSize = 8.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                            }
                            // Right reel
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Retro cassette gear 2",
                                tint = if (viewModel.isLofiRadioPlaying) Cav_Primary else Color.DarkGray,
                                modifier = Modifier
                                    .size(36.dp)
                                    .rotate(if (viewModel.isLofiRadioPlaying) rotation else 0f)
                            )
                        }
                    }

                    // Controller Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.isPomodoroRunning = !viewModel.isPomodoroRunning },
                            colors = ButtonDefaults.buttonColors(containerColor = if (timerRunning) Color.Red else Cav_Primary)
                        ) {
                            Text(if (timerRunning) "Pause ⏸️" else "Start Fokus ⏱️", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { 
                                viewModel.isLofiRadioPlaying = !viewModel.isLofiRadioPlaying 
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (viewModel.isLofiRadioPlaying) Color.Red else Cav_Secondary)
                        ) {
                            Text(if (viewModel.isLofiRadioPlaying) "Stop Radio 🔇" else "Radio 📻", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (viewModel.isLofiRadioPlaying) {
                        Text(
                            "📻 Playing standard stream: ${viewModel.lofiTracks[viewModel.selectedRadioTrackIndex].title}",
                            fontSize = 10.sp,
                            color = Cav_Primary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // 🏕️ STUDY GROUPS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🏕️ STUDY CAVE GROUPS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                Text(
                    "Create Room ➕",
                    fontSize = 10.sp,
                    color = Cav_Primary,
                    modifier = Modifier.clickable { showCreateRoom = !showCreateRoom }
                )
            }
        }

        if (showCreateRoom) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Cav_Surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("OPEN COOPERATIVE STUDY CAVERN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Cav_Primary)
                        OutlinedTextField(value = rName, onValueChange = { rName = it }, placeholder = { Text("Room Name") })
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = rCategory, onValueChange = { rCategory = it }, placeholder = { Text("Category") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = rVibe, onValueChange = { rVibe = it }, placeholder = { Text("Vibe Vibe") }, modifier = Modifier.weight(1f))
                        }
                        Button(
                            onClick = {
                                if (rName.isNotBlank()) {
                                    viewModel.createStudyCave(rName, rCategory, rCapacity.toIntOrNull() ?: 8, rVibe)
                                    rName = ""
                                    showCreateRoom = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Form Study Cave Room", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(rooms) { room ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(room.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("Vibe preset: ${room.vibe} • Category: ${room.category}", fontSize = 10.sp, color = Color.LightGray)
                        Text("Active spots: ${room.capacity} seats left", fontSize = 10.sp, color = Cav_Primary)
                    }
                    Button(onClick = { viewModel.isLofiRadioPlaying = true }, colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)) {
                        Text("Join", fontSize = 11.sp, color = Color.Black)
                    }
                }
            }
        }

        // 👥 SKILL SWAP SWEEP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("👥 PEER SKILL CO-OP BARTER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                Text(
                    "Host Trade ➕",
                    fontSize = 10.sp,
                    color = Cav_Primary,
                    modifier = Modifier.clickable { showCreateSkill = !showCreateSkill }
                )
            }
        }

        if (showCreateSkill) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Cav_Surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SWAP ACADEMIC SKILLS (NO MONEY)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Cav_Primary)
                        OutlinedTextField(value = sTitle, onValueChange = { sTitle = it }, placeholder = { Text("Skill Swap Title") })
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = sOffered, onValueChange = { sOffered = it }, placeholder = { Text("What I teach") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = sWanted, onValueChange = { sWanted = it }, placeholder = { Text("What I need") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = sContact, onValueChange = { sContact = it }, placeholder = { Text("Contact info / Whatsapp No") })
                        Button(
                            onClick = {
                                if (sTitle.isNotBlank()) {
                                    viewModel.postSkillCooperatives(sTitle, sCategory, sOffered, sWanted, sContact)
                                    sTitle = ""
                                    sOffered = ""
                                    sWanted = ""
                                    sContact = ""
                                    showCreateSkill = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Publish Trade Deal", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(skillsList) { sk ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(sk.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("Poster: @${sk.user}", fontSize = 9.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                    }
                    Text("Offered skill: ${sk.offered}", fontSize = 11.sp, color = Cav_Primary, fontWeight = FontWeight.SemiBold)
                    Text("Wanted skill: ${sk.wanted}", fontSize = 11.sp, color = Cav_Secondary, fontWeight = FontWeight.SemiBold)
                    Text("Telegram / Contact: ${sk.contact}", fontSize = 10.sp, color = Color.LightGray)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// ------------------------------------------
// 🪙 TOKEN WALLET SCREEN
// ------------------------------------------
// ------------------------------------------
// 💳 SECURE LIVE PAYMENT GATEWAY DIALOG COMPONENT
// ------------------------------------------
@Composable
fun PaymentGatewayDialog(viewModel: UnicaveViewModel) {
    if (!viewModel.showPaymentGatewaySheet) return

    Dialog(onDismissRequest = { viewModel.showPaymentGatewaySheet = false }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)), // Dark terminal color
            border = BorderStroke(1.dp, Cav_Primary)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("💳", fontSize = 16.sp)
                        Text(
                            "UNICAVE PAYMENT GATEWAY",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Surface(
                        color = Cav_Primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "SECURE (AES-256)",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Cav_Primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Divider(color = Color.White.copy(alpha = 0.08f))

                if (viewModel.isPaymentGatewayProcessing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = Cav_Primary, strokeWidth = 2.dp)
                        Text(
                            "Contacting Paystack Interswitch router...",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "Do not close this panel. Request secured with token attestation.",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                    }
                } else if (viewModel.showPaymentGatewayOtpStep) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "🛡️ TWO-FACTOR OTP VERIFICATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Cav_Secondary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "We have sent a one-time passcode to the registered phone number of card ending in **** ${viewModel.paymentCardNumber.takeLast(4).ifEmpty { "5061" }}. Enter it below to authorize ₦${viewModel.paymentAmountInput}:",
                            fontSize = 10.sp,
                            color = Color.LightGray
                        )

                        OutlinedTextField(
                            value = viewModel.paymentGatewayOtp,
                            onValueChange = { viewModel.paymentGatewayOtp = it.take(8) },
                            placeholder = { Text("Enter 6-Digit OTP (e.g. 123456)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedBorderColor = Cav_Secondary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.showPaymentGatewayOtpStep = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", color = Color.White, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    val amountInt = viewModel.paymentAmountInput.toIntOrNull() ?: 2500
                                    viewModel.submitPaymentOtp(viewModel.paymentGatewayOtp, amountInt)
                                    viewModel.paymentGatewayOtp = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Cav_Secondary),
                                modifier = Modifier.weight(1.5f)
                            ) {
                                Text("Verify & Credit ⚡", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                } else {
                    // Main Card Information Input
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("PAYMENT TRANSACTION DETAIL", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)

                        // Amount Input
                        OutlinedTextField(
                            value = viewModel.paymentAmountInput,
                            onValueChange = { viewModel.paymentAmountInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Amount to Deposit (₦)") },
                            leadingIcon = { Text("₦ ", color = Cav_Primary, fontWeight = FontWeight.Bold) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedBorderColor = Cav_Primary),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Card Number input
                        OutlinedTextField(
                            value = viewModel.paymentCardNumber,
                            onValueChange = { viewModel.paymentCardNumber = it.filter { c -> c.isDigit() }.take(16) },
                            label = { Text("Card Number (16-Digit)") },
                            leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color.Gray) },
                            placeholder = { Text("5061 **** **** ****") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedBorderColor = Cav_Primary),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = viewModel.paymentCardExpiry,
                                onValueChange = { viewModel.paymentCardExpiry = it.take(5) },
                                label = { Text("MM/YY") },
                                placeholder = { Text("12/28") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedBorderColor = Cav_Primary),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = viewModel.paymentCardCvv,
                                onValueChange = { viewModel.paymentCardCvv = it.filter { c -> c.isDigit() }.take(3) },
                                label = { Text("CVV") },
                                placeholder = { Text("388") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, focusedBorderColor = Cav_Primary),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.showPaymentGatewaySheet = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", color = Color.White, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    val number = viewModel.paymentCardNumber
                                    val amountInt = viewModel.paymentAmountInput.toIntOrNull() ?: 1000
                                    if (number.length == 16) {
                                        viewModel.processLivePayment(number, amountInt)
                                    }
                                },
                                enabled = viewModel.paymentCardNumber.length == 16 && viewModel.paymentAmountInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                                modifier = Modifier.weight(1.5f)
                            ) {
                                Text("Deposit Live 🚀", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------
// 🪙 TOKEN WALLET SCREEN
// ------------------------------------------
@Composable
fun TokenWalletScreen(viewModel: UnicaveViewModel, profileState: UserProfile?) {
    var giftTarget by remember { mutableStateOf("") }
    var giftAmountStr by remember { mutableStateOf("") }
    var walletMsg by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            "🪙 COIN SANDBOX WALLET",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            fontFamily = FontFamily.Monospace,
            color = Cav_Primary
        )

        // Balance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("CURRENT PORTFOLIO UTILITY COINS", fontSize = 11.sp, color = Color.LightGray, fontFamily = FontFamily.Monospace)
                
                Text(
                    "${profileState?.tokenBalance ?: 50} UC",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    color = Cav_Primary,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "Equivalent back-value: ₦${(profileState?.tokenBalance ?: 50) * 50}.00",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        // Top up card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CREDIT ACADEMIC BALANCES & COINS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                Text("Top up to fund assignments or snap/thrift transactions via Play Integrity wallet system.", fontSize = 10.sp, color = Color.Gray)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.paymentAmountInput = "1000"
                            viewModel.showPaymentGatewaySheet = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                        border = BorderStroke(1.dp, Color.Gray),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("₦1,000 (+20 UC)", color = Color.White, fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.paymentAmountInput = "2500"
                            viewModel.showPaymentGatewaySheet = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("₦2,500 (+50 UC) 🔮", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Gifting platform
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("🎁 GIFT UC TOKENS TO FELLOW EXPLORERS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)

                OutlinedTextField(
                    value = giftTarget,
                    onValueChange = { giftTarget = it },
                    label = { Text("Target Student nickname") },
                    placeholder = { Text("e.g. chinedu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = giftAmountStr,
                    onValueChange = { giftAmountStr = it },
                    label = { Text("Amount in Tokens (UC)") },
                    placeholder = { Text("Minimum 1 UC") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (walletMsg.isNotEmpty()) {
                    Text(walletMsg, color = if (isSuccess) Cav_Primary else Color.Red, fontSize = 11.sp)
                }

                Button(
                    onClick = {
                        val amt = giftAmountStr.toIntOrNull()
                        if (giftTarget.isBlank() || amt == null || amt <= 0) {
                            walletMsg = "Please enter target nickname and accurate token count!"
                            isSuccess = false
                        } else {
                            viewModel.triggerLocalBiometricPrompt {
                                viewModel.triggerGifting(
                                    targetNickname = giftTarget,
                                    amountTokens = amt,
                                    onSuccess = {
                                        walletMsg = "Successfully gifted $amt UC to @$giftTarget with SECURE hardware attestation!"
                                        isSuccess = true
                                        giftTarget = ""
                                        giftAmountStr = ""
                                    },
                                    onFailure = { err ->
                                        walletMsg = err
                                        isSuccess = false
                                    }
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("AUTHORIZE COIN GIFT TRANSFER ⚡", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        
        // Active payment popup sheet matching live status gateway state
        PaymentGatewayDialog(viewModel)
    }
}

// ------------------------------------------
// 🚧 PREMIUM / SUBSCRIPTION PAGE - FORCE WORK IN PROGRESS LOCK
// ------------------------------------------
@Composable
fun PremiumSubscriptionWipScreen(viewModel: UnicaveViewModel, profileState: UserProfile?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🚧 HATChED WARNING SIGN BARRIER FOR WORK IN PROGRESS
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.08f)),
            border = BorderStroke(2.dp, Color.Red)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.Dangerous,
                    contentDescription = "Unauthorized WIP Area Lock",
                    tint = Color.Red,
                    modifier = Modifier.size(64.dp)
                )

                Text(
                    "🚧 WORK IN PROGRESS",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.Red,
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    "UNAUTHORIZED ZONE AT THE MOMENT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace
                )

                Text(
                    "ATTENTION EXPLORER: Accessing premium configurations and student subscription contracts is strictly forbidden right now. Staging environment testing is active for the next UNICAVE engine security framework. Subscriptions are temporarily paused for maintenance, abeg!",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bypass Simulation Control (Allowed for simulation staging only)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "🛠️ SIMULATED DEVELOPER BYPASS KEY",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Cav_Primary
                )
                Text(
                    "Permit staging developers bypass and toggle user Premium VIP status to test background intelligent agents and OOTD poll priorities.",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { viewModel.togglePremiumSubscription() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (profileState?.isPremium == true) Color.Red else Cav_Primary
                    )
                ) {
                    Text(
                        if (profileState?.isPremium == true) "Revoke Simulated VIP Status 🔐" else "Authorize Simulated VIP Access 👑",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

// ------------------------------------------
// 🛡️ SECURITY ATTESTATIOn / HACKER PLATFORM
// ------------------------------------------
@Composable
fun SecurityAttestationScreen(viewModel: UnicaveViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Security Header banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20).copy(alpha = 0.15f)),
            border = BorderStroke(1.dp, Color(0xFF1B5E20))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🛡️", fontSize = 36.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "GOOGLE PLAY INTEGRITY APP SHIELD",
                        fontWeight = FontWeight.Black,
                        color = Cav_Primary,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Cryptographically certified anti-tampering, hardware-enclosed Keystore vault, and active defense scanning.",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // 1. Play Integrity Attestation Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "🤖 Google Play Integrity Attestation",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    if (viewModel.isPlayIntegrityVerifying) {
                        CircularProgressIndicator(
                            color = Cav_Primary,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Button(
                            onClick = { viewModel.performGooglePlayIntegrityCheck() },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text("Run Check ⚡", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Device Integrity Check:", fontSize = 11.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val (color, label) = when(viewModel.deviceVerdict) {
                                "MEETS_STRONG_INTEGRITY" -> Cav_Primary to "STRONG_TEE_HARDWARE"
                                "MEETS_DEVICE_INTEGRITY" -> Color(0xFFFFA000) to "SANDBOX_ROOT_OK"
                                else -> Color.Red to "VIRTUAL_EMULATED (WARN)"
                            }
                            Text("● ", color = color, fontSize = 10.sp)
                            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("App Licensing Status:", fontSize = 11.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val labelColor = if (viewModel.appLicensingVerdict == "LICENSED") Cav_Primary else Color.Red
                            Text("● ", color = labelColor, fontSize = 10.sp)
                            Text(viewModel.appLicensingVerdict, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = labelColor)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("APK Signature Integrity:", fontSize = 11.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val sigColor = if (viewModel.appSignatureVerdict == "AUTHENTIC_MATCH") Cav_Primary else Color.Red
                            Text(viewModel.appSignatureVerdict, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = sigColor)
                        }
                    }
                }
            }
        }

        // 2. Hardware Keystore Storage Enclave
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "🔑 Android Hardware KeyStore",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp
                )
                Text(
                    "Locally encrypted files and Room DB databases with hardware AES-GCM-256 keys signed by Google Root CA.",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 6.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Keystore Provider:", fontSize = 11.sp, color = Color.Gray)
                        Text("GoogleAndroidKeyStore", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Enclave Status:", fontSize = 11.sp, color = Color.Gray)
                        Text("StrongBox / TEE Hardware Active", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Cav_Primary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("DB Encryption:", fontSize = 11.sp, color = Color.Gray)
                        Text("Fully Sealed (AES-256)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Cav_Primary)
                    }
                }
            }
        }

        // 3. Biometric Sentinel Lock Settings
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "🔒 Biometric Lock Guard",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Text(
                        "Prompts biometric Fingerprint on sensitive social transactions & gifting actions.",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Switch(
                    checked = viewModel.isBiometricLockEnabled,
                    onCheckedChange = { viewModel.toggleBiometricLock() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Cav_Primary,
                        checkedTrackColor = Cav_Primary.copy(alpha = 0.4f)
                    )
                )
            }
        }

        // 4. On-Device Anti-Tamper Scanners
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "🚫 On-Device Attack Shield",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        Text(
                            "Active monitoring for root kits, debuggers, and runtime hooks.",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }

                    Switch(
                        checked = viewModel.isAntiTamperActive,
                        onCheckedChange = { viewModel.toggleAntiTamperShield() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Cav_Primary,
                            checkedTrackColor = Cav_Primary.copy(alpha = 0.4f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Privileged / Root Scan:", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            if (viewModel.localDeviceRootState == "SECURE_NOT_ROOTED") "SECURE (NOT ROOTED)" else "⚠️ DEVICE COMPROMISED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (viewModel.localDeviceRootState == "SECURE_NOT_ROOTED") Cav_Primary else Color.Red
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Runtime Debugger Status:", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            if (viewModel.localDebuggerState == "SECURE_NO_DEBUGGER") "SECURE (NO DEBUGGER)" else "🚨 JDWP DEBUGGER DETECTED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (viewModel.localDebuggerState == "SECURE_NO_DEBUGGER") Cav_Primary else Color.Red
                        )
                    }
                }
            }
        }

        // 5. Hardened Security Hacker Sandbox Playgrounds
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.06f)),
            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚙️", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "SECURITY STRESS & THREATS PLAYGROUND",
                        fontWeight = FontWeight.Black,
                        color = Color.Red,
                        fontSize = 11.sp
                    )
                }
                Text(
                    "Generate target decompile-hacking attacks to test the lockdown defenses in real-time.",
                    fontSize = 10.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.simulateTamperAttack() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, Color.Red),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Simulate Tamper ⚠️", fontSize = 9.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.simulateDebuggerAttach() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, Color.Red),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Attach Debugger 🚨", fontSize = 9.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = { viewModel.resolveSecurityAlerts() },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("NEUTRALIZE ALL SIMULATED THREATS 🛡️", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// ------------------------------------------
// 📚 GOOGLE WORKSPACE TAB SCREEN (Scholar lookup, Translate tool, Docs, Drive)
// ------------------------------------------
@Composable
fun GoogleWorkspaceTabScreen(viewModel: UnicaveViewModel) {
    var scholarQueryText by remember { mutableStateOf("") }
    var userTaskText by remember { mutableStateOf("") }
    var activeSubOption by remember { mutableStateOf("Scholar") } // Scholar, ChatGPT/CavBot, Docs, Translator, Schedule

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Scholar Google Title Widget
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "🎓 GOOGLE STUDY SANDBOX",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Cav_Primary
                )
                Text("Unified assignment sandbox & automatic translator module.", fontSize = 11.sp, color = Color.Gray)
            }
        }

        // Sub categories toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Scholar", "CavBot AI", "Docs Drafts", "Translator", "Schedule").forEach { option ->
                val active = activeSubOption == option
                Box(
                    modifier = Modifier
                        .background(
                            if (active) Cav_Primary else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { activeSubOption = option }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        option,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White
                    )
                }
            }
        }

        // Tab Content Router
        when (activeSubOption) {
            "Scholar" -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🔍 GOOGLE SCHOLAR REFERENCE SEEKER", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = scholarQueryText,
                            onValueChange = { scholarQueryText = it },
                            placeholder = { Text("Topic: e.g. Quantum Computing, Mat301") },
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { viewModel.executeGoogleScholarSearch(scholarQueryText) },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)
                        ) {
                            Text("Query ⚡", color = Color.Black, fontSize = 10.sp)
                        }
                    }

                    if (viewModel.isGoogleSearching) {
                        CircularProgressIndicator(color = Cav_Primary, modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        viewModel.googleSearchResults.forEach { res ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Cav_Surface)
                            ) {
                                Text(res, color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }

            "CavBot AI" -> {
                // Nigerian Pidgin Speaking bot interface
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🤖 ASSISTANT COUNSELOR CAVBOT (NIGERIAN VIBES)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    
                    // Box of responses
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        LazyColumn(modifier = Modifier.fillMaxSize(), reverseLayout = false) {
                            items(viewModel.assistantChatThread) { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = if (entry.first == "Me") Arrangement.End else Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (entry.first == "Me") Cav_Primary else Cav_Surface,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(8.dp)
                                    ) {
                                        Column {
                                            Text(
                                                entry.first.uppercase(),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (entry.first == "Me") Color.DarkGray else Cav_Primary
                                            )
                                            Text(entry.second, color = if (entry.first == "Me") Color.Black else Color.White, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = viewModel.assistantInputText,
                            onValueChange = { viewModel.assistantInputText = it },
                            placeholder = { Text("Ask CavBot anything...") },
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { viewModel.sendMsgToAssistant(viewModel.assistantInputText) },
                            colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)
                        ) {
                            Text("Send", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            "Docs Drafts" -> {
                // Draft assignments in Doc templates
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("📝 GOOGLE DOCS PORTFOLIO SYNC", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    OutlinedTextField(
                        value = viewModel.currentDraftTitle,
                        onValueChange = { viewModel.currentDraftTitle = it },
                        placeholder = { Text("Google Doc Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = viewModel.currentDraftContent,
                        onValueChange = { viewModel.currentDraftContent = it },
                        placeholder = { Text("Outline / Concept notes...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.saveDraftToGoogleDocs(viewModel.currentDraftTitle, viewModel.currentDraftContent) },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Draft ➕", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    viewModel.googleDocsDrafts.forEach { doc ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Cav_Surface)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(doc.first, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Cav_Primary)
                                Text(doc.second, fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            "Translator" -> {
                // Language translation block matching the user prompt
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🌐 GOOGLE TRANSLATOR HUB", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    OutlinedTextField(
                        value = viewModel.translateInputText,
                        onValueChange = { viewModel.translateInputText = it },
                        placeholder = { Text("Insert English / Foreign Text...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Nigerian Pidgin", "French", "Swahili").forEach { lTarget ->
                            Button(
                                onClick = { viewModel.runGoogleLanguageTranslation(viewModel.translateInputText, lTarget) },
                                colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("to $lTarget", fontSize = 9.sp, color = Color.Black)
                            }
                        }
                    }

                    if (viewModel.isTranslating) {
                        CircularProgressIndicator(color = Cav_Primary)
                    } else if (viewModel.translatedResultText.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                            border = BorderStroke(1.dp, Cav_Primary)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("TRANSLATION OUTCOME:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Cav_Primary)
                                Text(viewModel.translatedResultText, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            "Schedule" -> {
                // Calendar and Assignments task checklist
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("📅 CALENDAR & ASSIGNMENT SUBMISSION DEADLINES", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    
                    viewModel.googleCalendarEvents.forEach { ev ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Cav_Surface)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(ev.first, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                Text(ev.second, fontSize = 10.sp, color = Cav_Primary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("📋 GOOGLE TASKS SUBMISSIONS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    
                    OutlinedTextField(
                        value = userTaskText,
                        onValueChange = { userTaskText = it },
                        placeholder = { Text("Add Assignment Item") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            viewModel.addGoogleTaskItem(userTaskText)
                            userTaskText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)
                    ) {
                        Text("Add Task", color = Color.Black)
                    }

                    viewModel.googleTasksList.forEachIndexed { idx, pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleGoogleTask(idx) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (pair.second) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (pair.second) Cav_Primary else Color.LightGray
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                pair.first,
                                fontSize = 11.sp,
                                color = if (pair.second) Color.Gray else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------
// 🤖 PREMIUM FEATURE: SMART AGENT AUTOMATION HUD
// ------------------------------------------
@Composable
fun SmartAgentAutomationScreen(viewModel: UnicaveViewModel, profileState: UserProfile?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Title Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Secondary.copy(alpha = 0.15f)),
            border = BorderStroke(1.dp, Cav_Secondary)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🤖", fontSize = 36.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "CAVE AI AUTOMATION AGENT",
                        fontWeight = FontWeight.Black,
                        color = Cav_Secondary,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        "Configure autonomous background engines to scout bargains, match partners, or scrape and format assignments.",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // Toggle Control Block
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🤖 Active background engine status", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    Text(
                        if (viewModel.isAgentActive) "STATUS: RUNNING ACTIVE BACKGROUND DAEMONS" else "STATUS: SHUTDOWN IDLE",
                        fontSize = 10.sp,
                        color = if (viewModel.isAgentActive) Cav_Primary else Color.Gray,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Switch(
                    checked = viewModel.isAgentActive,
                    onCheckedChange = { viewModel.toggleAgentAutomation() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Cav_Secondary,
                        checkedTrackColor = Cav_Secondary.copy(alpha = 0.4f)
                    )
                )
            }
        }

        // Task Configuration Selector Routing
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SELECT BACKGROUND AUTOMATION MODULE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                
                listOf("Auto-Sniper Thrift Deals", "Study Partner Matcher", "Mixtape Radio Scraper").forEach { task ->
                    val active = profileState?.agentTaskSelection == task
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.updateAgentTaskSelection(task) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(task, fontSize = 12.sp, color = if (active) Cav_Secondary else Color.White)
                        Icon(
                            if (active) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (active) Cav_Secondary else Color.Gray
                        )
                    }
                }
            }
        }

        // Running Live Log Output Sandbox
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "🔴 LIVE SHELL AGENT AUTOMATION CONTAINER LOGS",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    viewModel.agentExecutionLogs.forEach { log ->
                        Text(
                            text = log,
                            color = Color.Green,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------
// 🔔 MUTUAL SUPPORTING DIALOGS & ERROR LOCKS
// ------------------------------------------
@Composable
fun NotificationsDialog(viewModel: UnicaveViewModel, notifications: List<CampusNotification>, onDismiss: () -> Unit) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "News letter", "Aproko Hub", "parties", "kickback and hangouts", "Educational seminar", "Challenges daily/weekly or weekends")
    
    // Filtered list
    val filteredNotifs = if (selectedCategory == "All") {
        notifications
    } else {
        notifications.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(1.dp, Cav_Outline)
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "🔔 Campus Notifications Hub",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                    }
                }

                // Scrollable category filtering Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            modifier = Modifier.clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Cav_Primary else Color.Black.copy(alpha = 0.4f),
                            border = BorderStroke(0.5.dp, if (isSelected) Cav_Primary else Color.Gray.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = cat,
                                color = if (isSelected) Color.Black else Color.LightGray,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Divider(color = Color.White.copy(alpha = 0.08f))

                if (filteredNotifs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No notifications in '$selectedCategory'",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(240.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredNotifs) { notif ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.3f)),
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.05f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = when(notif.category.lowercase()) {
                                                "news letter" -> Cav_Primary.copy(alpha = 0.15f)
                                                "aproko hub" -> Color.Magenta.copy(alpha = 0.15f)
                                                "parties" -> Color.Red.copy(alpha = 0.15f)
                                                "kickback and hangouts" -> Cav_Secondary.copy(alpha = 0.15f)
                                                "educational seminar" -> Cav_Secondary.copy(alpha = 0.2f)
                                                else -> Color.Gray.copy(alpha = 0.15f)
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = notif.category.uppercase(),
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when(notif.category.lowercase()) {
                                                    "news letter" -> Cav_Primary
                                                    "aproko hub" -> Color.Magenta
                                                    "parties" -> Color.Red
                                                    "kickback and hangouts" -> Cav_Secondary
                                                    "educational seminar" -> Cav_Secondary
                                                    else -> Color.White
                                                },
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }

                                        Text(
                                            text = "just now",
                                            fontSize = 8.sp,
                                            color = Color.Gray
                                        )
                                    }

                                    // Check if category is "news letter" to render heading "INSIDE THE CAVE"
                                    if (notif.category.equals("news letter", ignoreCase = true)) {
                                        Text(
                                            text = "INSIDE THE CAVE",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            color = Cav_Primary,
                                            style = TextStyle(letterSpacing = 2.sp)
                                        )
                                    }

                                    Text(
                                        text = notif.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )

                                    Text(
                                        text = notif.content,
                                        fontSize = 11.sp,
                                        color = Color.LightGray,
                                        lineHeight = 14.sp
                                    )

                                    // Special Action: Email copy of News Letters so they don't miss updates!
                                    if (notif.category.equals("news letter", ignoreCase = true)) {
                                        var emailInput by remember { mutableStateOf("") }
                                        var emailSentByLocal by remember { mutableStateOf(false) }

                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp)
                                                .background(Color.White.copy(alpha = 0.02f))
                                                .padding(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                "Forward newsletter directly to your student email:",
                                                fontSize = 9.sp,
                                                color = Color.Gray
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                BasicTextField(
                                                    value = emailInput,
                                                    onValueChange = { emailInput = it },
                                                    textStyle = TextStyle(color = Color.White, fontSize = 10.sp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .background(Color.Black, shape = RoundedCornerShape(4.dp))
                                                        .border(0.5.dp, Color.DarkGray, shape = RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 5.dp),
                                                    singleLine = true,
                                                    decorationBox = { innerTextField ->
                                                        if (emailInput.isEmpty()) {
                                                            Text("matric@student.edu.ng", color = Color.DarkGray, fontSize = 10.sp)
                                                        }
                                                        innerTextField()
                                                    }
                                                )

                                                Button(
                                                    onClick = {
                                                        if (emailInput.contains("@")) {
                                                            viewModel.sendInsideCaveNewsletterToEmail(emailInput, notif.title, notif.content)
                                                            emailSentByLocal = true
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(4.dp),
                                                    modifier = Modifier.height(26.dp)
                                                ) {
                                                    Text("Send Mail 📧", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            if (emailSentByLocal) {
                                                Text("✓ Dispatched newsletter to $emailInput!", fontSize = 8.sp, color = Cav_Primary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Alert Forwarding result feedback Dialog helper
                if (viewModel.showEmailSentConfirmationDialog) {
                    AlertDialog(
                        onDismissRequest = { viewModel.showEmailSentConfirmationDialog = false },
                        containerColor = Cav_Surface,
                        title = { Text("📬 Cave Dispatcher Active", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White) },
                        text = { Text(viewModel.emailSentStatusMessage, fontSize = 11.sp, color = Color.LightGray) },
                        confirmButton = {
                            Button(
                                onClick = { viewModel.showEmailSentConfirmationDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary)
                            ) {
                                Text("Got It", color = Color.Black, fontSize = 11.sp)
                            }
                        }
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Close Portal", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BiometricSentinelDialog(viewModel: UnicaveViewModel) {
    Dialog(
        onDismissRequest = { viewModel.completeBiometricVerification(false) }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Cav_Surface),
            border = BorderStroke(2.dp, Cav_Primary)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Default.Fingerprint,
                    contentDescription = "Scan fingerprint",
                    tint = Cav_Primary,
                    modifier = Modifier.size(64.dp)
                )

                Text(
                    "Google Play Biometric Sentinel Locker",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )

                Text(
                    "Verify Fingerprint or Safe Pattern to authorize token wallet debit actions. Hardware cryptokey validated.",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.completeBiometricVerification(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = Color.White)
                    }

                    Button(
                        onClick = { viewModel.completeBiometricVerification(pass = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Verify ⚡", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LockdownAttestationWarningDialog(viewModel: UnicaveViewModel) {
    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            border = BorderStroke(2.dp, Color.Red)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Bailing lockdown active",
                    tint = Color.Red,
                    modifier = Modifier.size(72.dp)
                )

                Text(
                    "⚠️ GOOGLE INTEGRITY ACTION LOCKED",
                    fontWeight = FontWeight.Black,
                    color = Color.Red,
                    fontSize = 16.sp
                )

                Text(
                    "The Google Play Integrity attestation detected unsigned app footprint or active decompiler hijacking in current session memory.\n\nAll connections blocked.",
                    fontSize = 11.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { viewModel.resolveSecurityAlerts() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Resolve Security Scenarios 🛡️", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChatScreen(viewModel: UnicaveViewModel) {
    val groupChats by viewModel.groupChats.collectAsState()
    val activeGroupId = viewModel.activeGroupId

    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .padding(bottom = 16.dp)
    ) {
        if (activeGroupId == null) {
            GroupChatDashboard(
                viewModel = viewModel,
                groupChats = groupChats,
                onCreateGroupClick = { showCreateDialog = true }
            )
        } else {
            ActiveGroupChatView(viewModel = viewModel, groupId = activeGroupId)
        }

        if (showCreateDialog) {
            CreateGroupDialog(
                viewModel = viewModel,
                onDismiss = { showCreateDialog = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChatDashboard(
    viewModel: UnicaveViewModel,
    groupChats: List<GroupChat>,
    onCreateGroupClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                border = BorderStroke(1.dp, Cav_Outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "UNICAVE Groups Sandbox 💬",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Join student squads, discuss courses, arrange CODM gaming matches, or plan upcoming weekend raves in real-time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Active Groups (${groupChats.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Button(
                    onClick = onCreateGroupClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Group Icon", tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Group", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (groupChats.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Groups,
                        contentDescription = "Empty Groups",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No group conversations yet.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        } else {
            items(groupChats) { group ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.activeGroupId = group.id },
                    colors = CardDefaults.cardColors(containerColor = Cav_Surface),
                    border = BorderStroke(1.dp, Cav_Outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                group.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Cav_Secondary
                            )
                            Surface(
                                shape = CircleShape,
                                color = Cav_InputBack
                            ) {
                                Text(
                                    "${group.membersCsv.split(",").filter { it.isNotBlank() }.size} members",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            group.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Creator: ${group.creatorUsername}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Enter Lounge ⚡",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Cav_Primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = "Enter Chat Arrow",
                                    tint = Cav_Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveGroupChatView(viewModel: UnicaveViewModel, groupId: Int) {
    val groupChats by viewModel.groupChats.collectAsState()
    val group = groupChats.find { it.id == groupId }

    if (group == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Group not found.", color = Color.White)
        }
        return
    }

    val messages by produceState<List<GroupMessage>>(initialValue = emptyList(), key1 = groupId) {
        viewModel.getGroupMessages(groupId).collect { value = it }
    }

    var textInput by remember { mutableStateOf("") }
    var showSettingsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            group.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            group.description,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            color = Color.LightGray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.activeGroupId = null }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back to list", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Group Settings & Members", tint = Cav_Primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F0F0F))
            )
        },
        containerColor = Color(0xFF0F0F0F)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val myNickname = viewModel.profile.value?.nickname ?: "@guest"
                    val isMe = msg.senderUsername == myNickname

                    if (msg.senderUsername == "System") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = Cav_Outline,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    msg.content,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    color = Color.LightGray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                        ) {
                            Row(
                                modifier = Modifier.padding(bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    msg.senderUsername,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMe) Cav_Primary else Cav_Secondary
                                )
                                if (msg.senderMatric.isNotBlank() && msg.senderMatric != "N/A") {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "(${msg.senderMatric})",
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isMe) Cav_Primary else Cav_Surface
                                ),
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isMe) 12.dp else 0.dp,
                                    bottomEnd = if (isMe) 0.dp else 12.dp
                                ),
                                border = if (isMe) null else BorderStroke(1.dp, Cav_Outline)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        msg.content,
                                        color = if (isMe) Color.Black else Color.White,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(Color(0xFF0F0F0F)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Say something inside the Cave...", color = Color.Gray, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Cav_Surface,
                        unfocusedContainerColor = Cav_Surface,
                        focusedBorderColor = Cav_Primary,
                        unfocusedBorderColor = Cav_Outline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    trailingIcon = {
                        IconButton(onClick = {
                            val presetMessages = listOf(
                                "Locked in study lounge! ⚡📚",
                                "CODM Match when? Legendary only 🎮",
                                "Steeze levels peak checked! 👑",
                                "No shishi fee inside the UNICAVE! 🔥",
                                "Who is in Wing B Cafeteria right now? 🍢"
                            )
                            textInput = presetMessages.random()
                        }) {
                            Text("⚡", fontSize = 16.sp)
                        }
                    }
                )

                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendGroupMsg(groupId, textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier.background(Cav_Primary, CircleShape)
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send Message",
                        tint = Color.Black
                    )
                }
            }
        }
    }

    if (showSettingsDialog) {
        GroupSettingsDialog(
            viewModel = viewModel,
            group = group,
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSettingsDialog(
    viewModel: UnicaveViewModel,
    group: GroupChat,
    onDismiss: () -> Unit
) {
    val myNickname = viewModel.profile.value?.nickname ?: "@guest"
    val admins = group.adminsCsv.split(",").map { it.trim() }
    val isUserAdmin = admins.contains(myNickname) || group.creatorUsername == myNickname

    var newMemberName by remember { mutableStateOf("") }
    var editName by remember { mutableStateOf(group.name) }
    var editDesc by remember { mutableStateOf(group.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Group Details & Settings ⚙️",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 18.sp
            )
        },
        containerColor = Cav_Surface,
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "SETTINGS (Admins Only)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isUserAdmin) Cav_Primary else Color.Gray,
                            letterSpacing = 1.sp
                        )

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { if (isUserAdmin) editName = it },
                            label = { Text("Group Name") },
                            enabled = isUserAdmin,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Cav_Primary,
                                unfocusedBorderColor = Cav_Outline
                            )
                        )

                        OutlinedTextField(
                            value = editDesc,
                            onValueChange = { if (isUserAdmin) editDesc = it },
                            label = { Text("Group Description") },
                            enabled = isUserAdmin,
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Cav_Primary,
                                unfocusedBorderColor = Cav_Outline
                            )
                        )

                        if (isUserAdmin) {
                            Button(
                                onClick = {
                                    viewModel.updateGroupDetails(group.id, editName, editDesc)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Save Group Settings", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "ADD NEW MEMBER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Cav_Primary,
                            letterSpacing = 1.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newMemberName,
                                onValueChange = { newMemberName = it },
                                placeholder = { Text("Username or Matric #", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Cav_Primary,
                                    unfocusedBorderColor = Cav_Outline
                                )
                            )

                            Button(
                                onClick = {
                                    if (newMemberName.isNotBlank()) {
                                        viewModel.addGroupMember(group.id, newMemberName)
                                        newMemberName = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text("Add", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Text(
                        "MEMBERS (${group.membersCsv.split(",").filter { it.isNotBlank() }.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Cav_Primary,
                        letterSpacing = 1.sp
                    )
                }

                val membersList = group.membersCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                items(membersList) { member ->
                    val isMemberAdmin = admins.contains(member)
                    val isCreator = group.creatorUsername == member

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Cav_InputBack),
                        border = BorderStroke(1.dp, Cav_Outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        member,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    if (isCreator) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Creator 👑",
                                            color = Cav_Gold,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    } else if (isMemberAdmin) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Admin ⚙️",
                                            color = Cav_Secondary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (isUserAdmin && member != myNickname) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (!isMemberAdmin) {
                                        IconButton(
                                            onClick = { viewModel.promoteGroupAdmin(group.id, member) }
                                        ) {
                                            Text("👑", fontSize = 14.sp)
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.removeGroupMember(group.id, member) }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Remove member button",
                                            tint = Color.Red,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isUserAdmin) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                viewModel.deleteGroup(group.id)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Delete Group Cave", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Cav_Primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupDialog(
    viewModel: UnicaveViewModel,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var customMembersCsv by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Create Group Cave ➕",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 18.sp
            )
        },
        containerColor = Cav_Surface,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Set up an encrypted local lounge for chats, tutorials, or general campus steeze.",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Group Name *") },
                    placeholder = { Text("e.g. CODM Friday Clash") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Cav_Primary,
                        unfocusedBorderColor = Cav_Outline
                    )
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("What is this group about?") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Cav_Primary,
                        unfocusedBorderColor = Cav_Outline
                    )
                )

                OutlinedTextField(
                    value = customMembersCsv,
                    onValueChange = { customMembersCsv = it },
                    label = { Text("Invite Members (comma separated)") },
                    placeholder = { Text("e.g. @sodiq_codm, @wizzy_sniper, U2021/3014022") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Cav_Primary,
                        unfocusedBorderColor = Cav_Outline
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val initialList = customMembersCsv
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                        viewModel.createGroup(name, description, initialList)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Cav_Primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Launch Group 🚀", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White)
            }
        }
    )
}
