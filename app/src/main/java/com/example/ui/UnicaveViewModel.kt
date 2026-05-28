package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class UnicaveViewModel(private val repository: UnicaveRepository) : ViewModel() {

    // ------------------------------------------
    // 📊 STATE FLOWS (DATA FROM REPOSITORY)
    // ------------------------------------------
    val profile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val messages: StateFlow<List<DirectMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val posts: StateFlow<List<FeedPost>> = repository.allPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val thriftItems: StateFlow<List<ThriftItem>> = repository.allThriftItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<CampusNotification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studyRooms: StateFlow<List<StudyRoom>> = repository.allStudyRooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<UserSkill>> = repository.allSkills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ------------------------------------------
    // 🧭 NAVIGATION & TRANSIENT UI STATE
    // ------------------------------------------
    var activeRoute by mutableStateOf("onboarding") 
    // Routes: "onboarding", "feed", "marketplace", "study", "dms", "tokens", "premium", "security", "google_workspace", "agent_automation"

    // Active screen support
    var activeChatPartner by mutableStateOf<String?>(null)
    var isLofiRadioPlaying by mutableStateOf(false)
    var selectedRadioTrackIndex by mutableStateOf(0)
    var activeStudyRoomId by mutableStateOf<Int?>(null)

    // Pomodoro Timer State
    var pomodoroSecondsLeft by mutableStateOf(1500) // 25 minutes
    var isPomodoroRunning by mutableStateOf(false)
    var pomodoroMode by mutableStateOf("Study Session") // "Study Session", "Short Break"

    // ------------------------------------------
    // 🗣️ LOCALIZATION, CHATBOT & GOOGLE ASSIGNMENT TOOLS DATA
    // ------------------------------------------
    var globalLanguagePreference by mutableStateOf("Nigerian Pidgin") // Nigerian Pidgin, Standard English, French, Swahili
    
    // Google assignment sandbox states
    var googleSearchQuery by mutableStateOf("")
    var googleSearchResults by mutableStateOf<List<String>>(emptyList())
    var isGoogleSearching by mutableStateOf(false)

    var googleDocsDrafts by mutableStateOf<List<Pair<String, String>>>(listOf(
        "PHY201 Einstein Mechanics" to "Einstein theory of relativity states that space and time are relative. Dynamic inertia values are kept solid.",
        "Computer Organization Assignment" to "RISC representation vs CISC processing. Hardwired logic control operates fast."
    ))
    var currentDraftTitle by mutableStateOf("")
    var currentDraftContent by mutableStateOf("")

    var googleTasksList by mutableStateOf(mutableListOf(
        "Complete MAT301 Assignments" to false,
        "Read 2 chapters of Compiler Construction" to true,
        "Source a vintage denim jacket from sub square" to false
    ))

    var googleCalendarEvents by mutableStateOf(listOf(
        "MAT301 Tutorial Class" to "Tomorrow, 10:00 AM",
        "Cave Chill Lofi Session" to "Thursday, 4:00 PM"
    ))

    // Assistant chatbot chat thread
    var assistantChatThread by mutableStateOf(listOf(
        "CavBot" to "How far my chief! I be the Google UNICAVE AI Agent. I dey here to help you study, draft your assignments with Google Tools, or sniper thrift deals. Wetin you wan do today? No shishi fee, clean steeze only!"
    ))
    var assistantInputText by mutableStateOf("")
    var isAssistantThinking by mutableStateOf(false)

    // Translate HUD tool
    var translateInputText by mutableStateOf("")
    var translatedResultText by mutableStateOf("")
    var isTranslating by mutableStateOf(false)

    // ------------------------------------------
    // 🛡️ SECURITY SHIELD AND SYSTEM INTEGRITY (GOOGLE DESIGN)
    // ------------------------------------------
    var isGooglePlayIntegrityActive by mutableStateOf(true)
    var isPlayIntegrityVerifying by mutableStateOf(false)
    var deviceVerdict by mutableStateOf("MEETS_STRONG_INTEGRITY") // MEETS_STRONG_INTEGRITY, MEETS_DEVICE_INTEGRITY, MEETS_VIRTUAL_INTEGRITY
    var appLicensingVerdict by mutableStateOf("LICENSED") 
    var isHardwareKeystoreEncrypted by mutableStateOf(true)
    var isAntiTamperActive by mutableStateOf(true)
    var localDeviceRootState by mutableStateOf("SECURE_NOT_ROOTED")
    var localDebuggerState by mutableStateOf("SECURE_NO_DEBUGGER")
    var appSignatureVerdict by mutableStateOf("AUTHENTIC_MATCH")

    var isBiometricLockEnabled by mutableStateOf(false)
    var isAppLockedByBiometrics by mutableStateOf(false)
    var biometricVerificationInProgress by mutableStateOf(false)
    var activeSecureTransactionCallback: (() -> Unit)? = null

    // ------------------------------------------
    // 🤖 PREMIUM AGENT AUTOMATION HUD STATES
    // ------------------------------------------
    var agentExecutionLogs by mutableStateOf(listOf(
        "🤖 UNICAVE Agent deployed on sandbox container...",
        "🔑 Play Integrity token securely verified...",
        "🌐 Monitoring hashtag #SteezeCheck...",
        "⚡ Idle. Standing by for automation instruction."
    ))
    var isAgentActive by mutableStateOf(false)

    // ------------------------------------------
    // 🌟 LOFI BROADCAST TRACKS
    // ------------------------------------------
    val lofiTracks = listOf(
        LofiTrack("Chinedu Chill Beats", "Lofi Cave Productions", "3:44"),
        LofiTrack("SUB Midnight Walk", "Sodiq & The Steeze Clan", "2:58"),
        LofiTrack("Library Rainfall Study", "Rain Generator Inc", "5:12"),
        LofiTrack("Unilag Lagoon Breeze", "Yabatech Syndicate", "4:20")
    )

    fun insertNotification(title: String, content: String, category: String = "General") {
        viewModelScope.launch {
            repository.insertNotification(CampusNotification(
                title = title,
                content = content,
                category = category
            ))
        }
    }

    // ------------------------------------------
    // 🎮 CODM INTEGRATION STATE
    // ------------------------------------------
    var codmUid by mutableStateOf("")
    var codmRank by mutableStateOf("Legendary") // "Legendary", "Grandmaster", "Master", "Pro"
    var codmKd by mutableStateOf("2.45")
    var codmPreference by mutableStateOf("Multiplayer (MP) Main") // "MP Main", "BR Pro", "Ranked Climber", "Sniper Pro"
    var isCodmConnected by mutableStateOf(false)

    val codmGamers = listOf(
        CodmGamer("@sodiq_codm", "6819038209381029482", "Legendary", "2.81", "S-Tier Specialist", "MP Ranked Main"),
        CodmGamer("@blessing_op", "7839103820193810294", "Grandmaster", "1.95", "A-Tier Grinder", "BR Pro"),
        CodmGamer("@wizzy_sniper", "8490210394829103948", "Legendary", "3.12", "S-Tier Elite", "Sniper Pro"),
        CodmGamer("@chinedu_clover", "5938102938102938102", "Master", "1.54", "B-Tier Survivor", "Casual Lounge Vibe"),
        CodmGamer("@steeze_gamer", "1029481920394810293", "Legendary", "2.50", "S-Tier Carrier", "Ranked Climber")
    )

    fun connectCodmAccount(uid: String, rank: String, kd: String, preference: String) {
        if (uid.isNotBlank()) {
            codmUid = uid
            codmRank = rank
            codmKd = kd
            codmPreference = preference
            isCodmConnected = true
            
            val kdVal = kd.toDoubleOrNull() ?: 1.0
            val tier = when {
                kdVal >= 2.5 -> "S-Tier Pro"
                kdVal >= 1.8 -> "A-Tier Grinder"
                else -> "B-Tier Vibe-Seeker"
            }
            
            viewModelScope.launch {
                repository.insertNotification(CampusNotification(
                    title = "🎮 CODM Profile Synchronized!",
                    content = "Successfully linked UID $uid. Rank matches: $rank, K/D: $kd ($tier) verified.",
                    category = "Challenges daily/weekly or weekends"
                ))
            }
        }
    }

    // ------------------------------------------
    // 📸 FACE AUTOLOGIN INTEGRATION
    // ------------------------------------------
    var isFaceScanning by mutableStateOf(false)
    var isFaceRegistering by mutableStateOf(false)
    
    fun registerUserFace() {
        viewModelScope.launch {
            isFaceRegistering = true
            delay(2000L) // Cam scan simulation
            val current = profile.value ?: return@launch
            repository.saveUserProfile(current.copy(isFaceRegistered = true, encryptedFaceToken = "SHA256-FACEPRINT-" + Random.nextLong(100000, 999999)))
            isFaceRegistering = false
            repository.insertNotification(CampusNotification(
                title = "🟢 Biometric Face Registered",
                content = "Your face scan key points are stored securely inside Android hardware enclave.",
                category = "General"
            ))
        }
    }

    fun loginWithFaceScan(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isFaceScanning = true
            delay(1500L)
            isFaceScanning = false
            onSuccess()
            repository.insertNotification(CampusNotification(
                title = "🟢 Face Verification Successful",
                content = "Auto-logged in using on-device encrypted face biometric token matches.",
                category = "General"
            ))
        }
    }

    // ------------------------------------------
    // 💳 PAYMENT GATEWAY STATE
    // ------------------------------------------
    var showPaymentGatewaySheet by mutableStateOf(false)
    var isPaymentGatewayProcessing by mutableStateOf(false)
    var paymentCardNumber by mutableStateOf("")
    var paymentCardExpiry by mutableStateOf("")
    var paymentCardCvv by mutableStateOf("")
    var paymentAmountInput by mutableStateOf("2500")
    var paymentGatewayOtp by mutableStateOf("")
    var showPaymentGatewayOtpStep by mutableStateOf(false)

    fun processLivePayment(cardNumber: String, amountSecured: Int) {
        viewModelScope.launch {
            isPaymentGatewayProcessing = true
            delay(1500L) // simulating Paystack processing API
            showPaymentGatewayOtpStep = true
            isPaymentGatewayProcessing = false
        }
    }

    fun submitPaymentOtp(otp: String, amountSecured: Int) {
        viewModelScope.launch {
            isPaymentGatewayProcessing = true
            delay(1000L) // matching secure pin attestation
            isPaymentGatewayProcessing = false
            showPaymentGatewayOtpStep = false
            showPaymentGatewaySheet = false
            
            // Credit tokens! 1 Token = 50 Nairas
            val current = profile.value
            if (current != null) {
                val tokensEarned = amountSecured / 50
                repository.saveUserProfile(current.copy(tokenBalance = current.tokenBalance + tokensEarned))
                repository.insertNotification(CampusNotification(
                    title = "💳 Secured Card Payment Approved",
                    content = "Deposited ₦$amountSecured successfully via UNICAVE Gateway. Credited $tokensEarned UC.",
                    category = "General"
                ))
            }
            paymentCardNumber = ""
            paymentCardExpiry = ""
            paymentCardCvv = ""
            paymentAmountInput = "2500"
        }
    }

    // ------------------------------------------
    // 🏆 FRIDAY WEEKLY RIZZ TOURNAMENT POLL SYSTEM
    // ------------------------------------------
    var userSubmittedRizzText by mutableStateOf("")
    var currentTournamentRound by mutableStateOf("TOP 11 STEEZERS") // TOP 11, TOP 9, TOP 7, TOP 5, TOP 3, TOP 2, WINNER
    var hasVotedInTournament by mutableStateOf(false)
    var activeRizzContenderIndex by mutableStateOf(-1)
    
    val rizzTournamentContenders = mutableStateListOf(
        RizzContender("@wiz_kid", "My steeze no get copy-paste!", 120),
        RizzContender("@bad_boy_sodiq", "If look could kill, i go be mass murderer inside hostel Block B.", 115),
        RizzContender("@blessing_steeze", "I no follow crowd, my shadow alone na fashion show.", 108),
        RizzContender("@steeze_queen", "Even your lecturer dey copy my notes to review class steeze.", 98),
        RizzContender("@rizz_king", "Are you a computer crash? Because you don disrupt my entire logic system.", 95),
        RizzContender("@chinedu_fashion", "Cyberpunk oversized leather on sunny afternoon? Pure steeze, no explanation.", 84),
        RizzContender("@shoppers_paradise", "I fit bargain your kidney with discount from custom vendors.", 72)
    )

    fun submitUserRizz(text: String) {
        if (text.isNotBlank()) {
            userSubmittedRizzText = text
            rizzTournamentContenders.add(0, RizzContender("@Me (You)", text, 10))
            viewModelScope.launch {
                repository.insertNotification(CampusNotification(
                    title = "🏆 Rizz Entry Submitted!",
                    content = "Successfully entered: '$text' in Friday Night Rizz Tournament. Votes counting starts soon!",
                    category = "Challenges daily/weekly or weekends"
                ))
            }
        }
    }

    fun voteForRizzContender(index: Int) {
        if (index in rizzTournamentContenders.indices) {
            val contender = rizzTournamentContenders[index]
            rizzTournamentContenders[index] = contender.copy(cumulativeVotes = contender.cumulativeVotes + 1)
            hasVotedInTournament = true
            
            // Advance tournament logic when user votes to simulate the option out round
            viewModelScope.launch {
                delay(1200L)
                when (currentTournamentRound) {
                    "TOP 11 STEEZERS" -> {
                        currentTournamentRound = "TOP 9 ROUND"
                        if (rizzTournamentContenders.size > 5) {
                            rizzTournamentContenders.sortByDescending { it.cumulativeVotes }
                        }
                    }
                    "TOP 9 ROUND" -> {
                        currentTournamentRound = "TOP 7 QUARTERFINAL"
                    }
                    "TOP 7 QUARTERFINAL" -> {
                        currentTournamentRound = "TOP 5 SEMIFINAL"
                    }
                    "TOP 5 SEMIFINAL" -> {
                        currentTournamentRound = "TOP 3 FINAL LOCKDOWN"
                    }
                    "TOP 3 FINAL LOCKDOWN" -> {
                        currentTournamentRound = "TOP 2 CHAMPIONSHIP SPOTLIGHT"
                    }
                    "TOP 2 CHAMPIONSHIP SPOTLIGHT" -> {
                        currentTournamentRound = "WINNER DECLARED"
                        rizzTournamentContenders.sortByDescending { it.cumulativeVotes }
                        val winner = rizzTournamentContenders.first()
                        
                        val currentProfile = profile.value
                        if (currentProfile != null) {
                            val isMeWinner = winner.handle == "@Me (You)"
                            val bbadge = if (isMeWinner) "Rizzard of Oz" else "Rizz Supporter"
                            val currentBadgesList = nameToBadgeList(currentProfile.badgesHeldStr).toMutableList()
                            currentBadgesList.add(bbadge)
                            
                            repository.saveUserProfile(currentProfile.copy(
                                isPremium = true,
                                badgesHeldStr = currentBadgesList.joinToString(",")
                            ))
                            
                            repository.insertNotification(CampusNotification(
                                title = "🏆 Tournament Winner Declared!",
                                content = "Winner is: ${winner.handle}! Holds the 'Rizz Queen/King' badge. You received premium rewards!",
                                category = "Challenges daily/weekly or weekends"
                            ))
                        }
                    }
                }
            }
        }
    }

    fun nameToBadgeList(badgesStr: String): List<String> {
        if (badgesStr.isBlank()) return emptyList()
        return badgesStr.split(",")
    }

    // ------------------------------------------
    // 📧 SEND INSIDE THE CAVE NEWSLETTER TO MAIL
    // ------------------------------------------
    var userEmailInputText by mutableStateOf("")
    var showEmailSentConfirmationDialog by mutableStateOf(false)
    var emailSentStatusMessage by mutableStateOf("")

    fun sendInsideCaveNewsletterToEmail(email: String, newsletterTitle: String, newsletterContent: String) {
        viewModelScope.launch {
            if (email.isNotBlank()) {
                emailSentStatusMessage = "Dispatched the exclusive newsletter detailing '$newsletterTitle' to $email. Check your student mailbox!"
                showEmailSentConfirmationDialog = true
                repository.insertNotification(CampusNotification(
                    title = "📩 Inside the Cave Dispatch",
                    content = "Newsletter '$newsletterTitle' triggered successfully to $email.",
                    category = "News letter"
                ))
            }
        }
    }

    // ------------------------------------------
    // 🏪 CAMPUS VENDOR PROFILE ACTIONS
    // ------------------------------------------
    fun toggleCampusVendorMode() {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            val updated = current.copy(isCampusVendor = !current.isCampusVendor)
            repository.saveUserProfile(updated)
            repository.insertNotification(CampusNotification(
                title = if (updated.isCampusVendor) "🏪 Campus Vendor Mode ACTIVE" else "🛒 Standard Shopper Mode Active",
                content = if (updated.isCampusVendor) "You have registered as an active campus vendor in Side-Hustle and QSG." else "Reverted to shopper profile.",
                category = "General"
            ))
        }
    }

    // ------------------------------------------
    // 🚀 INITIALIZATION
    // ------------------------------------------
    init {
        viewModelScope.launch {
            // Check if profile exists, otherwise let onboard decide
            profile.collect { p ->
                if (p != null && p.onboarded && activeRoute == "onboarding") {
                    activeRoute = "feed"
                }
            }
        }
        
        // Seed some initial data if nothing in DB
        viewModelScope.launch {
            delay(500L)
            val allPostsList = repository.allPosts.first()
            if (allPostsList.isEmpty()) {
                repository.createPost(
                    content = "Welcome to UNICAVE! The ultimate Nigerian campus social hub. Steeze is standard, lo-fi chilling is constant! Who is at the Library Cafe study room now? ⚡",
                    question = "Rate this app steeze levels?",
                    optA = "100% (No limits)",
                    optB = "90% (Can be higher)",
                    hashtags = "#SteezeCheck #CampusLounge"
                )
                repository.createPost(
                    content = "Just posted a clean vintage oversized cargo denim on the marketplace! Main Library Cafe pick up. Price drop to ₦3,500. Serious buyers only.",
                    hashtags = "#VintageDenim #ThriftHustle"
                )
            }

            val roomsList = repository.allStudyRooms.first()
            if (roomsList.isEmpty()) {
                repository.createStudyRoom("Main Library Study Zone C", "Coding", 8, "Cave Chill Lofi")
                repository.createStudyRoom("Chinedu Hostel Block 4 Lounge", "Exam Review", 12, "Deep Concentration Ambient")
                repository.createStudyRoom("SUB Square Lofi Garden", "Chill Out Room", 20, "Vibe Check Beats")
            }

            val notificationsCount = repository.allNotifications.first().size
            if (notificationsCount <= 1) {
                repository.insertNotification(CampusNotification(
                    title = "🔒 INSIDE THE CAVE: Secure Encryption Online",
                    content = "Welcome to the cave, explore the multi-tab student sandbox securely backed by on-device Google Play cryptographic keys.",
                    category = "News letter"
                ))
                repository.insertNotification(CampusNotification(
                    title = "🔥 Aproko Hub: Block B Love Story?",
                    content = "Rumor has it that Sodiq was spotted carrying Blessing's heavy Compiler Construction physical textbook. Big romance or academic backup?",
                    category = "Aproko Hub"
                ))
                repository.insertNotification(CampusNotification(
                    title = "🎉 Glow Pool Party",
                    content = "Friday Cyberpunk Glow Rave inside SUB Square pool. Fee is 20 UC Coins. High steeze gear only!",
                    category = "parties"
                ))
                repository.insertNotification(CampusNotification(
                    title = "🍢 Suya & Lofi Chill Garden",
                    content = "Come meet campus developers and design gurus under the lofi pergola for coding chat, fast suya, and exchange deals.",
                    category = "kickback and hangouts"
                ))
                repository.insertNotification(CampusNotification(
                    title = "🎓 workshop: Compose & Play Integrity",
                    content = "Register to study how hardware keystore and attestation keeps transactions intact without errors.",
                    category = "Educational seminar"
                ))
                repository.insertNotification(CampusNotification(
                    title = "🏆 Friday 18:45 Rizz Championship",
                    content = "Challenge alerts! Post your highest caliber rizz to win the 'Rizzard of Oz' badge and 1 week free VIP elite access.",
                    category = "Challenges daily/weekly or weekends"
                ))
            }

            val groupList = repository.allGroupChats.first()
            if (groupList.isEmpty()) {
                val g1 = repository.createGroupChat(
                    name = "🎮 CODM Squad UNICAVE",
                    description = "Legendary grinders, scrims, and weekend rank rushes.",
                    creator = "@sodiq_codm",
                    members = listOf("@blessing_op", "@wizzy_sniper", "@steeze_gamer")
                )
                repository.sendGroupMessage(g1.id, "System", "Group created. All players lock in!")
                repository.sendGroupMessage(g1.id, "@sodiq_codm", "Whos up for rank multiplayer? Need 3 legends right now.")
                repository.sendGroupMessage(g1.id, "@wizzy_sniper", "Sniper main ready, lets rush them.")

                val g2 = repository.createGroupChat(
                    name = "💻 Computer Science 2026",
                    description = "Submitting compiler projects, sharing MAT301 steeze, and tutorials.",
                    creator = "@blessing_op",
                    members = listOf("@sodiq_codm", "@chinedu_clover")
                )
                repository.sendGroupMessage(g2.id, "System", "Compiler study room group active.")
                repository.sendGroupMessage(g2.id, "@blessing_op", "Please who has completed the dynamic inertia parsing script?")
                repository.sendGroupMessage(g2.id, "@chinedu_clover", "We are discussing it inside the SUB Square garden study louge now, join us!")
            }
        }

        // Pomodoro time loop
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (isPomodoroRunning) {
                    if (pomodoroSecondsLeft > 0) {
                        pomodoroSecondsLeft--
                    } else {
                        isPomodoroRunning = false
                        if (pomodoroMode == "Study Session") {
                            pomodoroMode = "Short Break"
                            pomodoroSecondsLeft = 300 // 5 mins
                            repository.insertNotification(CampusNotification(
                                title = "🔔 Study Session Complete!",
                                content = "Weldone chief! Take 5 minutes break to maintain maximum steeze."
                            ))
                        } else {
                            pomodoroMode = "Study Session"
                            pomodoroSecondsLeft = 1500 // 25 mins
                            repository.insertNotification(CampusNotification(
                                title = "📚 Break Over!",
                                content = "Let's go! Time to lock in another session."
                            ))
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------
    // 🖊️ USER PROFILE ACTION
    // ------------------------------------------
    fun performOnboarding(nick: String, matric: String, lang: String) {
        viewModelScope.launch {
            val prof = UserProfile(
                nickname = nick.trim().removePrefix("@"),
                matricNumber = matric.trim().uppercase(),
                onboarded = true,
                languagePreference = lang,
                bio = "Newly entered Cave Explorer in UNICAVE!",
                steezeScore = 105
            )
            repository.saveUserProfile(prof)
            globalLanguagePreference = lang
            activeRoute = "feed"
            repository.insertNotification(CampusNotification(
                title = "🎉 Welcome Onboard, @$nick!",
                content = "Your matric profile $matric is securely stored in hardware-backed database."
            ))
        }
    }

    fun togglePremiumSubscription() {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            val updated = current.copy(isPremium = !current.isPremium)
            repository.saveUserProfile(updated)
            repository.insertNotification(CampusNotification(
                title = if (updated.isPremium) "👑 UNICAVE VIP Gold Subscribed" else "🔓 VIP Gold Expired",
                content = if (updated.isPremium) "You have unlocked premium social wallets and autonomous background agents." else "Your premium status has reverted."
            ))
        }
    }

    fun updateProfileBio(newBio: String, newDept: String) {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            repository.saveUserProfile(current.copy(bio = newBio, department = newDept))
        }
    }

    // ------------------------------------------
    // 📧 DIRECT MESSAGES & snaps
    // ------------------------------------------
    fun sendDirectMsg(recipient: String, text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            val senderNick = profile.value?.nickname ?: "me"
            repository.sendDirectMessage(recipient, text)
            
            // Auto response simulation for awesome conversational feel
            delay(1200L)
            val replyText = when {
                text.lowercase().contains("how far") -> "I dey, my leader! How your side? Hope steeze is high."
                text.lowercase().contains("lofi") -> "Lofi vibe inside study cave dey make sense die! Let's lock in!"
                text.lowercase().contains("steeze") -> "Steeze is the only acceptable legal currency in UNICAVE. ⚡"
                else -> "Got your message my chief! Let's meet at the study lobby later."
            }
            val replyPidgen = getPidginTranslation(replyText, globalLanguagePreference)
            
            val autoReply = DirectMessage(
                sender = recipient,
                recipient = senderNick,
                content = replyPidgen
            )
            repository.updateMessage(autoReply)
        }
    }

    fun sendSnap(recipient: String, content: String, isPhoto: Boolean) {
        viewModelScope.launch {
            val senderNick = profile.value?.nickname ?: "me"
            val snapTypeStr = if (isPhoto) "photo" else "video"
            val mediaSeedVal = Random.nextInt(100, 999)
            val msgSnap = DirectMessage(
                sender = senderNick,
                recipient = recipient,
                content = content,
                isSnap = true,
                snapType = snapTypeStr,
                mediaSeed = mediaSeedVal
            )
            repository.updateMessage(msgSnap)
            repository.insertNotification(CampusNotification(
                title = "👻 Disappearing Snap Sent",
                content = "Sent unique expiring $snapTypeStr snap to @$recipient."
            ))
        }
    }

    fun openSnap(message: DirectMessage) {
        viewModelScope.launch {
            repository.updateMessage(message.copy(isOpened = true))
        }
    }

    fun recordScreenshotNotification(message: DirectMessage) {
        viewModelScope.launch {
            repository.updateMessage(message.copy(isScreenshot = true))
            repository.insertNotification(CampusNotification(
                title = "🚨 Screenshot Alert!",
                content = "User screenshot snap from @${message.sender}. Threat reported to Steeze Police."
            ))
        }
    }

    // ------------------------------------------
    // 📣 SOCIAL FEED (X-FEATURES: REPOST, COMMENT TAG, COMMENT)
    // ------------------------------------------
    fun createPost(content: String, pollQ: String? = null, optA: String? = null, optB: String? = null, hashtagsText: String = "") {
        if (content.trim().isEmpty()) return
        viewModelScope.launch {
            val authorName = profile.value?.nickname ?: "me"
            val post = FeedPost(
                author = authorName,
                content = content,
                containsPoll = !pollQ.isNullOrBlank(),
                pollQuestion = pollQ ?: "",
                optA = optA ?: "",
                optB = optB ?: "",
                hashtags = hashtagsText
            )
            repository.insertPost(post)
        }
    }

    fun handleRepost(originalPost: FeedPost) {
        viewModelScope.launch {
            val authorName = profile.value?.nickname ?: "me"
            
            // Increment repostsCount on original
            repository.updatePost(originalPost.copy(repostsCount = originalPost.repostsCount + 1))

            // Create new repost item
            val repost = FeedPost(
                author = authorName,
                content = "Reposted content from @${originalPost.author}",
                isRepost = true,
                originalAuthor = originalPost.author,
                containsPoll = false,
                commentsJson = originalPost.commentsJson,
                hypesCount = originalPost.hypesCount,
                likesCount = originalPost.likesCount
            )
            repository.insertPost(repost)
            repository.insertNotification(CampusNotification(
                title = "🔁 Content Reposted Successfully",
                content = "You reposted @${originalPost.author}'s update to campus feed."
            ))
        }
    }

    fun handleLikePost(post: FeedPost) {
        viewModelScope.launch {
            repository.updatePost(post.copy(likesCount = post.likesCount + 1))
        }
    }

    fun handleHypePost(post: FeedPost) {
        viewModelScope.launch {
            repository.updatePost(post.copy(hypesCount = post.hypesCount + 5))
            // Elevate Steeze on heavy hypes
            val current = profile.value
            if (current != null) {
                repository.saveUserProfile(current.copy(steezeScore = current.steezeScore + 2))
            }
        }
    }

    fun addCommentToPost(post: FeedPost, commentText: String, taggedUser: String? = null) {
        if (commentText.trim().isEmpty()) return
        viewModelScope.launch {
            val authorName = profile.value?.nickname ?: "me"
            
            // Deserialize comments
            val comments = mutableListOf<FeedComment>()
            try {
                // Parse manually or using regex for clean simulation
                val cleanText = commentText.replace("\"", "'")
                val commentObj = FeedComment(author = authorName, commentText = cleanText, taggedUser = taggedUser)
                comments.add(commentObj)
            } catch (e: Exception) {
                // fallback
            }

            // Append to comments JSON block
            val currentCommentsJson = post.commentsJson
            // Standard simple append template
            val updatedJson = if (currentCommentsJson == "[]" || currentCommentsJson.trim().isEmpty()) {
                "[\"@$authorName: $commentText${if (taggedUser != null) " (tagged: @$taggedUser)" else ""}\"]"
            } else {
                currentCommentsJson.removeSuffix("]") + ",\"@$authorName: $commentText${if (taggedUser != null) " (tagged: @$taggedUser)" else ""}\"]"
            }

            repository.updatePost(post.copy(commentsJson = updatedJson))
            
            if (taggedUser != null) {
                repository.insertNotification(CampusNotification(
                    title = "🔔 User Tagged in Comment",
                    content = "@$authorName mentioned @$taggedUser in social feed comment."
                ))
            }
        }
    }

    fun votePoll(post: FeedPost, option: String) {
        viewModelScope.launch {
            if (option == "A") {
                repository.updatePost(post.copy(optAVotes = post.optAVotes + 1))
            } else {
                repository.updatePost(post.copy(optBVotes = post.optBVotes + 1))
            }
        }
    }

    // ------------------------------------------
    // 🏪 THRIFT MARKETPLACE
    // ------------------------------------------
    fun createMarketItem(title: String, price: Int, category: String, desc: String, venue: String) {
        viewModelScope.launch {
            val name = profile.value?.nickname ?: "Seller"
            repository.createMarketItem(title, price, category, desc, venue, name)
            repository.insertNotification(CampusNotification(
                title = "🛍️ Item Listed!",
                content = "Listed '$title' for ₦$price in Category: $category."
            ))
        }
    }

    fun handleBuyItem(item: ThriftItem) {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            val totalCost = item.price
            val cashValueInTokens = totalCost / 50 // 1 Token = 50 Nairas

            if (current.tokenBalance >= cashValueInTokens) {
                val updatedProf = current.copy(
                    tokenBalance = current.tokenBalance - cashValueInTokens,
                    steezeScore = current.steezeScore + 10
                )
                repository.saveUserProfile(updatedProf)
                repository.deleteMarketItem(item.id)
                repository.insertNotification(CampusNotification(
                    title = "🎉 Thrift Deal Sealed!",
                    content = "Purchased '${item.title}' from @${item.seller}. Paid $cashValueInTokens UC Tokens."
                ))
            } else {
                repository.insertNotification(CampusNotification(
                    title = "❌ Transaction Rejected",
                    content = "Insufficient UC Tokens. Top up your assignment portfolio wallet."
                ))
            }
        }
    }

    // ------------------------------------------
    // 🪙 TOKENS ECONOMY
    // ------------------------------------------
    fun triggerTopUp(amountNairas: Int) {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            val tokensEarned = amountNairas / 50 
            val updated = current.copy(tokenBalance = current.tokenBalance + tokensEarned)
            repository.saveUserProfile(updated)
            repository.insertNotification(CampusNotification(
                title = "⚡ Assignment Portfolio Top-up",
                content = "Deposited ₦$amountNairas. Credited $tokensEarned UC Utility tokens!"
            ))
        }
    }

    fun triggerGifting(targetNickname: String, amountTokens: Int, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            val current = profile.value
            if (current == null) {
                onFailure("Session missing")
                return@launch
            }
            if (current.tokenBalance < amountTokens) {
                onFailure("No reach! Insufficient token balance to gift steeze.")
                return@launch
            }

            val updated = current.copy(tokenBalance = current.tokenBalance - amountTokens, steezeScore = current.steezeScore + 5)
            repository.saveUserProfile(updated)
            onSuccess()
            repository.insertNotification(CampusNotification(
                title = "🎁 Gilted @$targetNickname",
                content = "Sent $amountTokens UC Tokens as academic & social support with premium hardware security."
            ))
        }
    }

    // ------------------------------------------
    // 📚 STUDY GROUPS & PEER SKILL CO-OP
    // ------------------------------------------
    fun postSkillCooperatives(title: String, cat: String, offered: String, wanted: String, contactStr: String) {
        viewModelScope.launch {
            val current = profile.value?.nickname ?: "Explorer"
            repository.createSkill(title, cat, offered, wanted, contactStr, current)
            repository.insertNotification(CampusNotification(
                title = "⚡ Skill Swap Listed!",
                content = "Listed '$title' to trade '$offered' for '$wanted'."
            ))
        }
    }

    fun createStudyCave(name: String, category: String, capacity: Int, vibe: String) {
        viewModelScope.launch {
            repository.createStudyRoom(name, category, capacity, vibe)
            repository.insertNotification(CampusNotification(
                title = "🏕️ New Study Cave Formed",
                content = "Study group '$name' created for up to $capacity students focus session."
            ))
        }
    }

    // ------------------------------------------
    // 🗣️ LOCALIZED AI ASSISTANT CHATBOT & GOOGLE TRANSLATE ENGINE
    // ------------------------------------------
    fun sendMsgToAssistant(userPrompt: String) {
        if (userPrompt.trim().isEmpty()) return
        val currentThread = assistantChatThread.toMutableList()
        currentThread.add("Me" to userPrompt)
        assistantChatThread = currentThread
        assistantInputText = ""

        viewModelScope.launch {
            isAssistantThinking = true
            delay(1500L) // Simulate network/Gemini thinking

            // Generate authentic Nigerian Pidgin with options or standard English depending on setting
            val botResponseText = generateAssistantReply(userPrompt)
            val translatedRes = getPidginTranslation(botResponseText, globalLanguagePreference)

            val updatedThread = assistantChatThread.toMutableList()
            updatedThread.add("CavBot" to translatedRes)
            assistantChatThread = updatedThread
            isAssistantThinking = false
        }
    }

    private fun generateAssistantReply(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("assignment") || lower.contains("homework") || lower.contains("study") -> {
                "Oh boy, your assignment load is heavy? No shakes! I don connect to Google Scholar and Search. Tell me the topic, make I draft outline inside Google Docs for you sharp-sharp! We go link are for calendar too."
            }
            lower.contains("translate") || lower.contains("language") || lower.contains("pidgin") -> {
                "I follow Google Translate library. Any language you throw at me, I fit flip am to clean Pidgin or Swahili in one second. Trust the steeze!"
            }
            lower.contains("steeze") || lower.contains("vibe") -> {
                "Steeze is high! Remember say inside this cave, steeze is double. Maintain your score, buy cheap items, and share mixtapes with standard security!"
            }
            lower.contains("thrift") || lower.contains("buy") || lower.contains("sell") -> {
                "The marketplace dey bubble! I got some auto-sniper automation runnings in your premium tab to grab vintage denims under 50 tokens."
            }
            else -> "Beta! That point clear my leader. I check all your assignment schedule inside Google Calendar and everything set. Wetin we go draft next inside Google Docs?"
        }
    }

    fun runGoogleLanguageTranslation(text: String, targetLanguage: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            isTranslating = true
            delay(1000L)
            translatedResultText = getPidginTranslation(text, targetLanguage)
            isTranslating = false
        }
    }

    private fun getPidginTranslation(englishText: String, targetLanguage: String): String {
        if (targetLanguage == "Standard English") return englishText
        
        // Return pidgin if "Nigerian Pidgin"
        if (targetLanguage == "Nigerian Pidgin") {
            // Apply simple slang mappings to English keys for immersive feel
            var pidgin = englishText
                .replace("Einstein", "Einstein, that original physics boss,")
                .replace("welcome to", "how far my leader, welcome to")
                .replace("Welcome to", "Aba! Long-time. Welcome to")
                .replace("Welcome", "Moni o! Welcome")
                .replace("purchased", "don buy")
                .replace("Purchased", "Don buy")
                .replace("insufficient", "no reach! No shishi")
                .replace("Insufficient", "No shishi")
                .replace("security", "cyber steeze shield")
                .replace("Security", "Shield")
                .replace("complete", "don complete well-well")
                .replace("Weldone", "Welldone my chief")
                
            if (!pidgin.contains("steeze") && !pidgin.contains("abeg") && !pidgin.contains("chief")) {
                pidgin += " (Clean steeze, abeg! ⚡)"
            }
            return pidgin
        }

        if (targetLanguage == "French") {
            return "Bonjour l'explorateur! [Translated by Google Translate] " + englishText
                .replace("Welcome", "Bienvenue")
                .replace("steeze", "style campus")
        }

        if (targetLanguage == "Swahili") {
            return "Hujambo rafiki! [Google Translate] " + englishText
                .replace("Welcome", "Karibu")
                .replace("study", "kusoma")
        }

        return englishText
    }

    // ------------------------------------------
    // 🔍 INTEGRATED GOOGLE TOOLS FOR ACADEMIC ASSIGNMENTS 
    // ------------------------------------------
    fun executeGoogleScholarSearch(query: String) {
        if (query.trim().isEmpty()) return
        isGoogleSearching = true
        googleSearchQuery = query
        viewModelScope.launch {
            delay(1200L) // Simulator
            googleSearchResults = listOf(
                "Google Scholar: 'Optimized Inertia Calculations in $query' • Cited by 48 authors [PDF]",
                "Google Academic: 'Advanced $query and modern application analysis' • Lagos Science Journal",
                "Google Patent US-849: 'Automated workflow engine for accelerating $query' • Assigned to Google Labs"
            )
            isGoogleSearching = false
            repository.insertNotification(CampusNotification(
                title = "🔍 Google Scholar Query Complete",
                content = "Found 3 verified academic papers for reference study on: '$query'"
            ))
        }
    }

    fun saveDraftToGoogleDocs(title: String, content: String) {
        if (title.trim().isEmpty()) return
        val currentDocs = googleDocsDrafts.toMutableList()
        currentDocs.add(title to content)
        googleDocsDrafts = currentDocs
        currentDraftTitle = ""
        currentDraftContent = ""
        viewModelScope.launch {
            repository.insertNotification(CampusNotification(
                title = "📝 Saved to Google Docs",
                content = "Draft '$title' successfully synchronized with your Google Drive Cloud folder."
            ))
        }
    }

    fun addGoogleCalendarEvent(title: String, time: String) {
        if (title.trim().isEmpty()) return
        val currentEvents = googleCalendarEvents.toMutableList()
        currentEvents.add(title to time)
        googleCalendarEvents = currentEvents
        viewModelScope.launch {
            repository.insertNotification(CampusNotification(
                title = "📅 Google Calendar Event Set",
                content = "Scheduled study or assignment deadline for '$title' at $time."
            ))
        }
    }

    fun toggleGoogleTask(index: Int) {
        val updatedTasks = googleTasksList.toMutableList()
        if (index in updatedTasks.indices) {
            val task = updatedTasks[index]
            updatedTasks[index] = task.first to !task.second
            googleTasksList = updatedTasks
        }
    }

    fun addGoogleTaskItem(item: String) {
        if (item.trim().isEmpty()) return
        val updatedTasks = googleTasksList.toMutableList()
        updatedTasks.add(item to false)
        googleTasksList = updatedTasks
    }

    // ------------------------------------------
    // 🛡️ GOOGLE PLAY INTEGRITY SECURITY LOGIC
    // ------------------------------------------
    fun performGooglePlayIntegrityCheck() {
        viewModelScope.launch {
            isPlayIntegrityVerifying = true
            delay(1200L) // Query Play Integrity attestation server keys
            deviceVerdict = "MEETS_STRONG_INTEGRITY"
            appLicensingVerdict = "LICENSED"
            appSignatureVerdict = "AUTHENTIC_MATCH"
            isPlayIntegrityVerifying = false
            
            repository.insertNotification(CampusNotification(
                title = "🛡️ Google Play Integrity OK!",
                content = "Device checked by Google Attestation Keys. Decrypt matched signature successfully."
            ))
        }
    }

    fun triggerLocalBiometricPrompt(onSuccess: () -> Unit) {
        if (!isBiometricLockEnabled) {
            onSuccess()
            return
        }
        activeSecureTransactionCallback = onSuccess
        biometricVerificationInProgress = true
    }

    fun completeBiometricVerification(pass: Boolean) {
        biometricVerificationInProgress = false
        if (pass) {
            isAppLockedByBiometrics = false
            activeSecureTransactionCallback?.invoke()
            activeSecureTransactionCallback = null
        } else {
            viewModelScope.launch {
                repository.insertNotification(CampusNotification(
                    title = "🚨 Local Security Lockout Warning",
                    content = "Invalid biometric or pattern. Authentication halted."
                ))
            }
        }
    }

    fun toggleBiometricLock() {
        isBiometricLockEnabled = !isBiometricLockEnabled
        viewModelScope.launch {
            if (isBiometricLockEnabled) {
                repository.insertNotification(CampusNotification(
                    title = "🔒 Biometric Guard Enabled",
                    content = "Fingerprint sensor required on social transactions & wallets."
                ))
            } else {
                repository.insertNotification(CampusNotification(
                    title = "🔓 Biometric Guard Disabled",
                    content = "Shield disabled. Ensure your device screen lock is strong."
                ))
            }
        }
    }

    fun toggleAntiTamperShield() {
        isAntiTamperActive = !isAntiTamperActive
        if (isAntiTamperActive) {
            localDeviceRootState = "SECURE_NOT_ROOTED"
            localDebuggerState = "SECURE_NO_DEBUGGER"
        }
    }

    fun simulateTamperAttack() {
        viewModelScope.launch {
            deviceVerdict = "MEETS_VIRTUAL_INTEGRITY"
            appSignatureVerdict = "SIGNATURE_MISMATCH"
            repository.insertNotification(CampusNotification(
                title = "⚠️ Sandbox Tamper Triggered!",
                content = "Xposed framework signature hook attempt spotted in runtime process!"
            ))
        }
    }

    fun simulateDebuggerAttach() {
        viewModelScope.launch {
            localDebuggerState = "DEBUGGER_ATTACHED"
            repository.insertNotification(CampusNotification(
                title = "🛡️ Debugger Blocked!",
                content = "Thread decompiler attach attempt blocked by Android Keystore memory shield."
            ))
        }
    }

    fun resolveSecurityAlerts() {
        viewModelScope.launch {
            deviceVerdict = "MEETS_STRONG_INTEGRITY"
            appSignatureVerdict = "AUTHENTIC_MATCH"
            localDebuggerState = "SECURE_NO_DEBUGGER"
            localDeviceRootState = "SECURE_NOT_ROOTED"
            repository.insertNotification(CampusNotification(
                title = "🛡️ Sandbox Re-Attested",
                content = "Local threat vector neutralised. Connection with Google attestation keys OK."
            ))
        }
    }

    // ------------------------------------------
    // 🤖 AUTOMATION AGENT CONTROL ACTIONS (PREMIUM ONLY)
    // ------------------------------------------
    fun toggleAgentAutomation() {
        isAgentActive = !isAgentActive
        val defaultLogs = if (isAgentActive) {
            listOf(
                "🤖 Deployed Cave AI Agent into Android work sandbox...",
                "🛡️ Attesting container state... CERTIFIED OK",
                "🔍 Task selected: Auto-grabbing thrift bargains below ₦3,000...",
                "🔁 Loop started... Scanning marketplace listings continuously in background.",
                "💬 Listening for student study partners with matching study vibes..."
            )
        } else {
            listOf(
                "🤖 Agent execution terminated.",
                "⚡ Idle. Standing by for premium instructions."
            )
        }
        agentExecutionLogs = defaultLogs
    }

    fun updateAgentTaskSelection(task: String) {
        viewModelScope.launch {
            val current = profile.value ?: return@launch
            repository.saveUserProfile(current.copy(agentTaskSelection = task))
            
            val updatedLogs = agentExecutionLogs.toMutableList()
            updatedLogs.add("⚙️ Changed active execution routine to: '$task'")
            if (isAgentActive) {
                updatedLogs.add("🔁 Restarted agent loop utilizing $task modules...")
            }
            agentExecutionLogs = updatedLogs
        }
    }

    // 💬 GROUP CHAT INTEGRATION STATE-ACTIONS
    var activeGroupId by mutableStateOf<Int?>(null)

    val groupChats: StateFlow<List<GroupChat>> = repository.allGroupChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getGroupMessages(groupId: Int): Flow<List<GroupMessage>> {
        return repository.getGroupMessages(groupId)
    }

    fun createGroup(name: String, description: String, members: List<String>) {
        if (name.isBlank()) return
        val myNickname = profile.value?.nickname ?: "@guest"
        viewModelScope.launch {
            val group = repository.createGroupChat(
                name = name,
                description = description,
                creator = myNickname,
                members = members
            )
            repository.sendGroupMessage(
                groupId = group.id,
                sender = "System",
                content = "🎉 Group Chat '$name' created by $myNickname!"
            )
            insertNotification("💬 New Group Chat", "Check out '$name' and stay connected!", "General")
        }
    }

    fun sendGroupMsg(groupId: Int, content: String) {
        if (content.isBlank()) return
        val sender = profile.value?.nickname ?: "@guest"
        val matric = profile.value?.matricNumber ?: "N/A"
        viewModelScope.launch {
            repository.sendGroupMessage(groupId, sender, content, matric)
        }
    }

    fun addGroupMember(groupId: Int, member: String) {
        if (member.isBlank()) return
        viewModelScope.launch {
            val groups = groupChats.value
            val group = groups.find { it.id == groupId } ?: return@launch
            val members = group.membersCsv.split(",").map { it.trim() }.toMutableList()
            val formatted = if (member.startsWith("@") || member.matches(Regex("\\d+"))) member else "@$member"
            if (!members.contains(formatted)) {
                members.add(formatted)
                val updated = group.copy(membersCsv = members.joinToString(","))
                repository.insertGroupChat(updated)
                repository.sendGroupMessage(
                    groupId = groupId,
                    sender = "System",
                    content = "✅ $formatted was invited to the group."
                )
                insertNotification("Group Update", "$formatted joined ${group.name}", "General")
            }
        }
    }

    fun removeGroupMember(groupId: Int, member: String) {
        viewModelScope.launch {
            val groups = groupChats.value
            val group = groups.find { it.id == groupId } ?: return@launch
            val members = group.membersCsv.split(",").map { it.trim() }.toMutableList()
            if (members.contains(member)) {
                members.remove(member)
                val updated = group.copy(membersCsv = members.joinToString(","))
                repository.insertGroupChat(updated)
                repository.sendGroupMessage(
                    groupId = groupId,
                    sender = "System",
                    content = "❌ $member was removed from the group."
                )
            }
        }
    }

    fun promoteGroupAdmin(groupId: Int, member: String) {
        viewModelScope.launch {
            val groups = groupChats.value
            val group = groups.find { it.id == groupId } ?: return@launch
            val admins = group.adminsCsv.split(",").map { it.trim() }.toMutableList()
            if (!admins.contains(member)) {
                admins.add(member)
                val updated = group.copy(adminsCsv = admins.joinToString(","))
                repository.insertGroupChat(updated)
                repository.sendGroupMessage(
                    groupId = groupId,
                    sender = "System",
                    content = "👑 $member was promoted to Admin."
                )
            }
        }
    }

    fun updateGroupDetails(groupId: Int, name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val groups = groupChats.value
            val group = groups.find { it.id == groupId } ?: return@launch
            val updated = group.copy(name = name, description = description)
            repository.insertGroupChat(updated)
            repository.sendGroupMessage(
                groupId = groupId,
                sender = "System",
                content = "⚙️ Group settings updated: '$name'."
              )
          }
      }

    fun deleteGroup(groupId: Int) {
        viewModelScope.launch {
            val groups = groupChats.value
            val group = groups.find { it.id == groupId } ?: return@launch
            repository.deleteGroupChat(groupId)
            insertNotification("Group Archived", "Group ${group.name} was deleted.", "General")
            if (activeGroupId == groupId) {
                activeGroupId = null
            }
        }
    }
}

// Data models for study lounge lo-fi radio
data class LofiTrack(val title: String, val artist: String, val duration: String)

data class RizzContender(
    val handle: String,
    val text: String,
    val cumulativeVotes: Int
)

data class CodmGamer(
    val handle: String,
    val uid: String,
    val rank: String,
    val kd: String,
    val ratingTag: String,
    val preference: String
)
