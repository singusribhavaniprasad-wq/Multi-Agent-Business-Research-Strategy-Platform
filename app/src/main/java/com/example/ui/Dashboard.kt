package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessProfile
import com.example.data.CompetitorAlert
import com.example.data.SimulationScenario
import com.example.ui.theme.*
import com.example.viewmodel.AppTab
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BizOSDashboard(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val selectedProfile by viewModel.selectedProfile.collectAsState()
    val allProfiles by viewModel.allProfiles.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val apiError by viewModel.apiError.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "CORE INTELLIGENCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 1.5.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Multi-Agent Business Research & Strategy Platform",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextWhite,
                                    letterSpacing = (-0.3).sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 180.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(ActiveGreen)
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Business Profile Selector Dropdown
                    if (selectedProfile != null) {
                        var dropdownExpanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(
                                onClick = { dropdownExpanded = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = AccentCyan),
                                modifier = Modifier.testTag("profile_selector_button")
                            ) {
                                Icon(Icons.Default.Business, contentDescription = "Business", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedProfile?.name ?: "No Profile selected",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 140.dp)
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "More")
                            }

                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false },
                                modifier = Modifier.background(ObsidianSurface)
                            ) {
                                allProfiles.forEach { profile ->
                                    DropdownMenuItem(
                                        text = { Text(profile.name, color = TextWhite) },
                                        onClick = {
                                            viewModel.selectProfile(profile.id)
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                                Divider(color = ObsidianBorder)
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Add, contentDescription = "Add", tint = AccentIndigo, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("New Business Profile", color = AccentIndigo, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    onClick = {
                                        showCreateDialog = true
                                        dropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("create_profile_menu_item")
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                            modifier = Modifier.testTag("create_initial_profile_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Business", color = TextWhite)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg,
                    titleContentColor = TextWhite
                )
            )
        },
        bottomBar = {
            if (selectedProfile != null) {
                Column {
                    Divider(color = ObsidianBorder)
                    ScrollableTabRow(
                        selectedTabIndex = AppTab.values().indexOf(selectedTab).coerceAtLeast(0),
                        containerColor = ObsidianBg,
                        contentColor = AccentIndigo,
                        edgePadding = 12.dp,
                        divider = {}
                    ) {
                        AppTab.values().forEach { tab ->
                            val isSelected = tab == selectedTab
                            Tab(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = getTabIcon(tab),
                                            contentDescription = tab.nameProperty(),
                                            tint = if (isSelected) AccentCyan else TextGrey,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = tab.nameProperty(),
                                            color = if (isSelected) TextWhite else TextGrey,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ObsidianBg)
        ) {
            // Central View routing
            AnimatedContent(
                targetState = if (selectedProfile == null) AppTab.PROFILE_LIST else selectedTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "MainTabsTransitions"
            ) { activeState ->
                when (activeState) {
                    AppTab.PROFILE_LIST -> {
                        ProfileListView(
                            profiles = allProfiles,
                            onSelect = { viewModel.selectProfile(it) },
                            onCreateNew = { showCreateDialog = true },
                            onDelete = { viewModel.deleteProfile(it) }
                        )
                    }
                    AppTab.COMMAND_CENTER -> {
                        CommandCenterView(profile = selectedProfile!!)
                    }
                    AppTab.DEBATE -> {
                        AgentDebateView(
                            profile = selectedProfile!!,
                            viewModel = viewModel
                        )
                    }
                    AppTab.SIMULATOR -> {
                        StrategySimulatorView(
                            profile = selectedProfile!!,
                            viewModel = viewModel
                        )
                    }
                    AppTab.WAR_ROOM -> {
                        CompetitorWarRoomView(
                            viewModel = viewModel
                        )
                    }
                    AppTab.INVESTOR_PREP -> {
                        InvestorPrepView(profile = selectedProfile!!)
                    }
                    AppTab.CO_FOUNDER -> {
                        CoFounderChatView(
                            profile = selectedProfile!!,
                            viewModel = viewModel
                        )
                    }
                    AppTab.AGENT_DIRECTORY -> {
                        AgentDirectoryView()
                    }
                }
            }

            // Error banner drawn on top of view hierarchy when present
            if (apiError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, DangerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = DangerRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(apiError ?: "", color = TextWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.clearApiError() }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextGrey)
                        }
                    }
                }
            }

            if (isAnalyzing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.75f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                "COMPILING STRATEGY BLUEPRINT",
                                fontSize = 12.sp,
                                color = AccentCyan,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            CircularProgressIndicator(color = AccentIndigo)
                            Text(
                                "Invoking parallel AI Agents: Research, Risk, GTM, Customer Sentiment, Trend Forecasting & Co-Founder boards...",
                                fontSize = 13.sp,
                                color = TextGrey,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 240.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal to formulate a business profile
    if (showCreateDialog) {
        CreateProfileDialog(
            onDismiss = { showCreateDialog = false },
            onSubmit = { name, desc, ind, target ->
                showCreateDialog = false
                viewModel.createAndAnalyzeProfile(name, desc, ind, target) {
                    // Assessment finished successfully
                }
            }
        )
    }
}

private fun getTabIcon(tab: AppTab): ImageVector {
    return when (tab) {
        AppTab.PROFILE_LIST -> Icons.Default.List
        AppTab.COMMAND_CENTER -> Icons.Default.Dashboard
        AppTab.DEBATE -> Icons.Default.Forum
        AppTab.SIMULATOR -> Icons.Default.SettingsSuggest
        AppTab.WAR_ROOM -> Icons.Default.NotificationsActive
        AppTab.INVESTOR_PREP -> Icons.Default.CardTravel
        AppTab.CO_FOUNDER -> Icons.Default.Android
        AppTab.AGENT_DIRECTORY -> Icons.Default.Groups
    }
}

private fun AppTab.nameProperty(): String {
    return when (this) {
        AppTab.PROFILE_LIST -> "Startups"
        AppTab.COMMAND_CENTER -> "Command Center"
        AppTab.DEBATE -> "Board Debate"
        AppTab.SIMULATOR -> "Simulator"
        AppTab.WAR_ROOM -> "War Room"
        AppTab.INVESTOR_PREP -> "Investor Prep"
        AppTab.CO_FOUNDER -> "Co-Founder"
        AppTab.AGENT_DIRECTORY -> "Agents (16)"
    }
}

// --- SCREEN SUB-VIEWS ---

/**
 * Lists registered business profiles or displays welcoming setup layout.
 */
@Composable
fun ProfileListView(
    profiles: List<BusinessProfile>,
    onSelect: (Int) -> Unit,
    onCreateNew: () -> Unit,
    onDelete: (BusinessProfile) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Your Startups",
                fontSize = 22.sp,
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = onCreateNew,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AccentIndigo)
                    .size(36.dp)
                    .testTag("app_add_profile_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Profile", tint = TextWhite)
            }
        }

        if (profiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianSurface)
                    .border(BorderStroke(1.dp, ObsidianBorder))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        Icons.Default.Explore,
                        contentDescription = "Explore",
                        tint = AccentCyan,
                        modifier = Modifier.size(54.dp)
                    )
                    Text(
                        "Configure your Strategic Workspace",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        "This platform acts as a complete virtual startup co-founder team. Submit your startup concept to launch multi-agent audits instantly.",
                        fontSize = 13.sp,
                        color = TextGrey,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 300.dp)
                    )
                    Button(
                        onClick = onCreateNew,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                        modifier = Modifier.testTag("first_launch_create_btn")
                    ) {
                        Text("Add Your First Startup")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(profiles) { profile ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(profile.id) }
                            .testTag("profile_item_${profile.name.lowercase().replace(" ", "_")}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        profile.name,
                                        fontSize = 17.sp,
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        profile.industry.ifEmpty { "General Segment" },
                                        fontSize = 12.sp,
                                        color = AccentCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(getScoreColor(profile.healthScore).copy(alpha = 0.15f))
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                getScoreColor(profile.healthScore)
                                            ), RoundedCornerShape(20.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "Health: ${profile.healthScore}%",
                                        color = getScoreColor(profile.healthScore),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { onDelete(profile) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = DangerRed.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                profile.description,
                                fontSize = 13.sp,
                                color = TextGrey,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Animated creation dialog with suggestions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProfileDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var industry by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("") }

    val keyController = LocalSoftwareKeyboardController.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Launch Multi-Agent Board Assessment", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Submit your startup idea to assemble the 16 autonomous strategy boards and formulate interactive operating matrices.",
                    fontSize = 11.sp,
                    color = TextGrey
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Startup Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_biz_name")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Core Concept & Solution") },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_biz_desc")
                )

                OutlinedTextField(
                    value = industry,
                    onValueChange = { industry = it },
                    label = { Text("Industry sector (e.g. AI SaaS)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_biz_industry")
                )

                OutlinedTextField(
                    value = audience,
                    onValueChange = { audience = it },
                    label = { Text("Primary Target Audience") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_biz_target")
                )

                // Quick presets
                Text("Demos & Presets", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        PresetChip("⚡ AI Legal Copilot") {
                            name = "Veritas AI"
                            description = "An automated contracts risk detection tool powered by specialized local models that isolates risky clauses in under 10 seconds."
                            industry = "Legal Tech / AI SaaS"
                            audience = "B2B Legal counsels & SMEs"
                        }
                    }
                    item {
                        PresetChip("☕ Organic Subscription") {
                            name = "CoffeeRun"
                            description = "CoffeeRun offers local direct-to-home fresh organic coffee beans packages with interactive IoT scaling boxes that order refills."
                            industry = "SME / D2C Consumer Goods"
                            audience = "Remote tech employees & coffee hobbyists"
                        }
                    }
                    item {
                        PresetChip("👟 Gym Matching App") {
                            name = "PulseMatch"
                            description = "PulseMatch connects fitness enthusiasts to regional gym groups and active trainers to share workout streaks."
                            industry = "Social Networking / Fitness"
                            audience = "Hobby athletes & local personal trainers"
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    keyController?.hide()
                    onSubmit(name, description, industry, audience)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                modifier = Modifier.testTag("btn_submit_profile")
            ) {
                Text("Analyze Concept", color = TextWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextGrey)
            }
        },
        containerColor = ObsidianSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun PresetChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianBorder)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text, color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

/**
 * Displays key KPIs and intelligence cards (Command Center Tab).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandCenterView(profile: BusinessProfile) {
    val scrollState = rememberScrollState()

    // 1. Process market gaps safely outside composable UI block to comply with Compose try-catch limits
    val gapsList = remember(profile.marketGapsJson) {
        try {
            if (profile.marketGapsJson.isNotEmpty()) {
                val list = mutableListOf<Triple<String, String, Int>>()
                val gaps = JSONArray(profile.marketGapsJson)
                for (i in 0 until gaps.length()) {
                    val gap = gaps.getJSONObject(i)
                    list.add(Triple(gap.optString("niche"), gap.optString("painPoint"), gap.optInt("score", 70)))
                }
                list
            } else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // 2. Process social listening safely
    val socialSentiment = remember(profile.socialListeningJson) {
        try {
            if (profile.socialListeningJson.isNotEmpty()) {
                val sentimentObj = JSONObject(profile.socialListeningJson)
                val sent = sentimentObj.optString("sentiment")
                val reddit = sentimentObj.optString("redditDiscussions")
                val complaints = sentimentObj.optString("customerComplaints")
                val demands = sentimentObj.optString("featureDemands")
                Quadruple(sent, reddit, complaints, demands)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    // 3. Process GTM safely
    val gtmData = remember(profile.gtmStrategyJson) {
        try {
            if (profile.gtmStrategyJson.isNotEmpty()) {
                val gtm = JSONObject(profile.gtmStrategyJson)
                val channelsArr = gtm.optJSONArray("channels")
                val list = mutableListOf<String>()
                if (channelsArr != null) {
                    for (i in 0 until channelsArr.length()) {
                        list.add(channelsArr.getString(i))
                    }
                }
                Triple(list, gtm.optString("roadmap"), gtm.optString("timeline"))
            } else null
        } catch (e: Exception) {
            null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(AccentIndigo.copy(alpha = 0.2f), Color.Transparent),
                        center = Offset(300f, -100f),
                        radius = 600f
                    )
                )
                .background(ObsidianSurface)
                .border(BorderStroke(1.dp, ObsidianBorder))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            profile.name.uppercase(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            letterSpacing = 1.sp
                        )
                        Text(
                            profile.industry.ifEmpty { "Niche Segment" },
                            fontSize = 12.sp,
                            color = AccentCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(ActiveGreen)
                    )
                }

                Text(
                    profile.description,
                    fontSize = 13.sp,
                    color = TextGrey,
                    lineHeight = 18.sp
                )
            }
        }

        // scores Grid Dashboard
        Text("BUSINESS HEALTH INDEX", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

        // Primary Health Indicator card designed styled after the Sophisticated Dark theme
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E1E24).copy(alpha = 0.4f),
                                Color(0xFF09090B)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "BUSINESS HEALTH SCORE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 1.5.sp
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${profile.healthScore}",
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Light,
                                color = TextWhite
                            )
                            Text(
                                text = "/100",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }

                    // Dynamic badge depending on score
                    val growthText = when {
                        profile.healthScore >= 75 -> "Strong Growth"
                        profile.healthScore >= 50 -> "Stable Growth"
                        else -> "Optimization Req"
                    }
                    val growthColor = when {
                        profile.healthScore >= 75 -> ActiveGreen
                        profile.healthScore >= 50 -> AccentCyan
                        else -> DangerRed
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(growthColor.copy(alpha = 0.1f))
                            .border(BorderStroke(1.dp, growthColor.copy(alpha = 0.2f)), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = growthText.uppercase(),
                            color = growthColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Micro dynamic vertical bar chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val barCount = 12
                    for (i in 0 until barCount) {
                        val baseHeightFraction = when (i) {
                            0 -> 0.4f
                            1 -> 0.55f
                            2 -> 0.85f
                            3 -> 0.5f
                            4 -> 0.95f
                            5 -> 0.7f
                            6 -> profile.healthScore / 100f
                            7 -> 0.65f
                            8 -> 0.8f
                            9 -> 0.5f
                            10 -> 0.9f
                            else -> profile.healthScore / 100f
                        }
                        val finalHeightFraction = baseHeightFraction.coerceIn(0.15f, 1f)
                        val isHighlight = i == 2 || i == 4 || i == 6 || i == 10
                        val barColor = if (isHighlight) ActiveGreen else TextMuted.copy(alpha = 0.4f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp * finalHeightFraction)
                                .clip(RoundedCornerShape(2.dp))
                                .background(barColor)
                        )
                    }
                }
            }
        }

        // Failure Risk and Innovation Score 2-Column Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Failure Risk Box
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "FAILURE RISK",
                        fontSize = 10.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${profile.failureScore}.0%",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DangerRed,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Innovation Score Box
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "INNOVATION SCORE",
                        fontSize = 10.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    val letterGrade = when {
                        profile.innovationScore >= 90 -> "A+"
                        profile.innovationScore >= 80 -> "A"
                        profile.innovationScore >= 70 -> "B+"
                        profile.innovationScore >= 60 -> "B"
                        else -> "C"
                    }
                    Text(
                        text = "$letterGrade (${profile.innovationScore}%)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Sub scores grid of remaining index scores
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val metrics = listOf(
                MetricItem("Founder readiness", profile.readinessScore, Icons.Default.DirectionsRun),
                MetricItem("Investor readiness", profile.investorReadinessScore, Icons.Default.Groups),
                MetricItem("Product Market Fit", profile.pmfScore, Icons.Default.Adjust),
                MetricItem("Market Opportunity", profile.opportunityScore, Icons.Default.Lightbulb),
                MetricItem("Competitor Threat", profile.competitionIndex, Icons.Default.Security)
            )

            metrics.forEach { metric ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(95.dp)
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(metric.label.uppercase(), fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Icon(metric.icon, contentDescription = "", tint = AccentCyan, modifier = Modifier.size(14.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "${metric.score}%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            // Colored small index badge
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 3.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(getScoreColor(metric.score))
                            )
                        }
                        // mini horizontal progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(ObsidianBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(metric.score / 100f)
                                    .background(getScoreColor(metric.score))
                            )
                        }
                    }
                }
            }
        }

        // Gaps & Insights discovered by specific agents
        if (gapsList.isNotEmpty() || socialSentiment != null || gtmData != null) {
            Text("SPECIALIZED AGENTS FEED", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

            // Market Gaps Discovered
            if (gapsList.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RemoveRedEye, contentDescription = "", tint = AccentCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Market Gap Discovery Agent", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Divider(color = ObsidianBorder)

                        gapsList.forEach { (niche, painPoint, score) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(niche, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                    Text(painPoint, fontSize = 12.sp, color = TextGrey)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(ActiveGreen.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Score $score", fontSize = 10.sp, color = ActiveGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }

            // GTM Strategy summary
            if (gtmData != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Send, contentDescription = "", tint = AccentIndigo, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Go-To-Market (GTM) Agent", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Divider(color = ObsidianBorder)

                        val (channels, roadmap, timeline) = gtmData
                        if (channels.isNotEmpty()) {
                            Text("Best Distribution Channels:", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                channels.forEach { channel ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(ObsidianBorder)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(channel, fontSize = 10.sp, color = TextWhite)
                                    }
                                }
                            }
                        }

                        Text("Core GTM Timeline & Focus:", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                        Text("$timeline\n$roadmap", fontSize = 13.sp, color = TextGrey, lineHeight = 18.sp)
                    }
                }
            }

            // Social Listening
            if (socialSentiment != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Hearing, contentDescription = "", tint = AccentCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Social Listening & Sentiment Agent", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        Divider(color = ObsidianBorder)

                        val (sent, reddit, complaints, demands) = socialSentiment
                        Text("Customer sentiment tone: $sent", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentCyan)

                        if (reddit.isNotEmpty()) {
                            SegmentBubble("Public forums:", reddit)
                        }
                        if (complaints.isNotEmpty()) {
                            SegmentBubble("Known complaints of incumbents:", complaints)
                        }
                        if (demands.isNotEmpty()) {
                            SegmentBubble("High priority feature demands:", demands)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SegmentBubble(title: String, body: String) {
    Column {
        Text(title, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ObsidianBorder.copy(alpha = 0.5f))
                .padding(10.dp)
        ) {
            Text(body, fontSize = 12.sp, color = TextWhite, lineHeight = 16.sp)
        }
    }
}

/**
 * Competitor intelligence updates (Competitor War Room tab).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompetitorWarRoomView(viewModel: MainViewModel) {
    val alerts by viewModel.alerts.collectAsState()
    var filterSeverity by remember { mutableStateOf("ALL") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "COMPETITOR WAR ROOM",
                    fontSize = 12.sp,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    "Real-Time Competitor Intelligence Center",
                    fontSize = 17.sp,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                Icons.Default.Security,
                contentDescription = "Security",
                tint = AccentCyan,
                modifier = Modifier.size(24.dp)
            )
        }

        // Severity filter chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = filterSeverity == "ALL",
                onClick = { filterSeverity = "ALL" },
                label = { Text("All Alerts", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AccentIndigo,
                    containerColor = ObsidianSurface,
                    selectedLabelColor = TextWhite,
                    labelColor = TextGrey
                )
            )
            FilterChip(
                selected = filterSeverity == "HIGH",
                onClick = { filterSeverity = "HIGH" },
                label = { Text("High Priority", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DangerRed,
                    containerColor = ObsidianSurface,
                    selectedLabelColor = TextWhite,
                    labelColor = TextGrey
                )
            )
            FilterChip(
                selected = filterSeverity == "MEDIUM",
                onClick = { filterSeverity = "MEDIUM" },
                label = { Text("Medium Priority", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WarningOrange,
                    containerColor = ObsidianSurface,
                    selectedLabelColor = TextWhite,
                    labelColor = TextGrey
                )
            )
        }

        val filteredAlerts = alerts.filter {
            filterSeverity == "ALL" || it.severity == filterSeverity
        }

        if (filteredAlerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianSurface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.DoneAll, contentDescription = "", tint = ActiveGreen, modifier = Modifier.size(44.dp))
                    Text("No high-severity pressure matrices", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Text("Your competitor signals remain stable in this perimeter.", fontSize = 12.sp, color = TextGrey, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredAlerts) { alert ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth().testTag("competitor_alert_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (alert.type) {
                                                    "NEW_LAUNCH" -> AccentCyan
                                                    "PRICING_CHANGE" -> WarningOrange
                                                    "CUSTOMER_COMPLAINT" -> DangerRed
                                                    else -> AccentIndigo
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        alert.competitorName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when (alert.severity) {
                                                "HIGH" -> DangerRed.copy(alpha = 0.15f)
                                                "MEDIUM" -> WarningOrange.copy(alpha = 0.15f)
                                                else -> ActiveGreen.copy(alpha = 0.15f)
                                            }
                                        )
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                when (alert.severity) {
                                                    "HIGH" -> DangerRed
                                                    "MEDIUM" -> WarningOrange
                                                    else -> ActiveGreen
                                                }
                                            ), RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        alert.severity,
                                        fontSize = 9.sp,
                                        color = when (alert.severity) {
                                            "HIGH" -> DangerRed
                                            "MEDIUM" -> WarningOrange
                                            else -> ActiveGreen
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                alert.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )

                            Text(
                                alert.content,
                                fontSize = 12.sp,
                                color = TextGrey,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Strategy formulation simulator (Strategy Simulator tab).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategySimulatorView(
    profile: BusinessProfile,
    viewModel: MainViewModel
) {
    val scenarios by viewModel.scenarios.collectAsState()
    val isSimulating by viewModel.isSimulating.collectAsState()

    var customScenarioQuery by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "BUSINESS STRATEGY SIMULATOR",
                    fontSize = 12.sp,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    "Tactical Move Forecaster",
                    fontSize = 17.sp,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.Default.SettingsSuggest, contentDescription = "", tint = AccentCyan)
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Simulate pricing cuts, regional launches, marketing scale ups, or audience alterations. Our Innovation and Finance agents evaluate potential growth impacts automatically.",
                    fontSize = 11.sp,
                    color = TextGrey
                )

                OutlinedTextField(
                    value = customScenarioQuery,
                    onValueChange = { customScenarioQuery = it },
                    label = { Text("What happens if we...") },
                    placeholder = { Text("reduce pricing by 25% or enter custom plan") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("simulator_input")
                )

                Button(
                    onClick = {
                        keyboardController?.hide()
                        viewModel.runStrategySimulation(customScenarioQuery)
                        customScenarioQuery = ""
                    },
                    enabled = customScenarioQuery.isNotBlank() && !isSimulating,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_run_simulation")
                ) {
                    if (isSimulating) {
                        CircularProgressIndicator(color = TextWhite, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Simulate Tactical Move", color = TextWhite)
                    }
                }

                // presets
                Text("TACTICAL PRESETS", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        PresetChip("💸 Reduce pricing by 20%") {
                            keyboardController?.hide()
                            viewModel.runStrategySimulation("What happens if I reduce pricing by 20%?")
                        }
                    }
                    item {
                        PresetChip("🌏 Launch in regional India markets first") {
                            keyboardController?.hide()
                            viewModel.runStrategySimulation("What happens if I launch in India first?")
                        }
                    }
                    item {
                        PresetChip("🚀 Increase marketing budget by 50%") {
                            keyboardController?.hide()
                            viewModel.runStrategySimulation("What happens if I increase marketing budget by 50%?")
                        }
                    }
                    item {
                        PresetChip("🎓 Target college students instead of professionals") {
                            keyboardController?.hide()
                            viewModel.runStrategySimulation("What happens if I target college students instead of professionals?")
                        }
                    }
                }
            }
        }

        // Simulation history results
        Text("FORCASTED TRAJECTORIES", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

        if (scenarios.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianSurface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Submit custom moves or select presets above to populate simulated reports.",
                    fontSize = 12.sp,
                    color = TextGrey,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(scenarios) { scenario ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth().testTag("simulation_result_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    scenario.query,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan
                                )
                                Icon(Icons.Default.TrendingUp, contentDescription = "", tint = ActiveGreen, modifier = Modifier.size(16.dp))
                            }
                            Divider(color = ObsidianBorder)

                            // Predictions
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("💸 REVENUE FORECAST:", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                                Text(scenario.revenuePrediction, fontSize = 12.sp, color = TextWhite)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("📈 METRIC GROWTH FORECAST:", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                                Text(scenario.growthPrediction, fontSize = 12.sp, color = TextWhite)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("⚠️ DEFENSIVE RISK CHURN CHANGES:", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                                Text(scenario.riskChanges, fontSize = 12.sp, color = TextWhite)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("⚔️ DEFENSIVE MOAT IMPACT:", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                                Text(scenario.competitiveImpact, fontSize = 12.sp, color = TextWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Visual agent debating simulation (Board Debate tab).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentDebateView(
    profile: BusinessProfile,
    viewModel: MainViewModel
) {
    val debates by viewModel.debates.collectAsState()
    val isDebating by viewModel.isDebating.collectAsState()

    var customDebateTheme by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "BOARD DEBATE SYSTEM",
                    fontSize = 12.sp,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    "Autonomous Multi-Agent Panel",
                    fontSize = 17.sp,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.Default.Groups, contentDescription = "", tint = AccentCyan)
        }

        // Debate launcher card
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Force agents to debate key topics sequentially: Research Agent (Pro), Risk Agent (Con), Finance Agent, Critic Agent, leading to Strategy Agent's final verdict.",
                    fontSize = 11.sp,
                    color = TextGrey
                )

                OutlinedTextField(
                    value = customDebateTheme,
                    onValueChange = { customDebateTheme = it },
                    label = { Text("What question should the board debate?") },
                    placeholder = { Text("Should you launch localized databases now?") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debate_theme_input")
                )

                Button(
                    onClick = {
                        keyboardController?.hide()
                        viewModel.startAgentDebate(customDebateTheme)
                        customDebateTheme = ""
                    },
                    enabled = customDebateTheme.isNotBlank() && !isDebating,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_trigger_debate")
                ) {
                    if (isDebating) {
                        CircularProgressIndicator(color = TextWhite, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Convene Session & Debate", color = TextWhite)
                    }
                }

                // presets
                Text("DEBATE THEMES PRESETS", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        PresetChip("📊 Evaluate long-term survival under competition") {
                            keyboardController?.hide()
                            viewModel.startAgentDebate("Evaluate long-term survival under current competitor paths")
                        }
                    }
                    item {
                        PresetChip("💵 Is charging a subscription viable?") {
                            keyboardController?.hide()
                            viewModel.startAgentDebate("Is charging a flat subscription fee viable?")
                        }
                    }
                }
            }
        }

        // Active / Historic Debates
        Text("DEBATE ARCHIVE", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

        if (debates.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianSurface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No formal debates logged yet. Trigger a session above to initiate Multi-Agent debates.",
                    fontSize = 12.sp,
                    color = TextGrey,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(debates) { debate ->
                    // 4. Safely parse debate transcript outside drawing block to bypass Composable try-catch limitations
                    val contendersList = remember(debate.debateHistoryJson) {
                        try {
                            val debateObj = JSONObject(debate.debateHistoryJson)
                            val contendersArray = debateObj.getJSONArray("contenders")
                            val list = mutableListOf<Quadruple<String, String, String, Int>>()
                            for (i in 0 until contendersArray.length()) {
                                val row = contendersArray.getJSONObject(i)
                                list.add(
                                    Quadruple(
                                        row.getString("agent"),
                                        row.getString("argument"),
                                        row.optString("status", "neutral"),
                                        i
                                    )
                                )
                            }
                            list
                        } catch (e: Exception) {
                            emptyList()
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.fillMaxWidth().testTag("debate_log_item")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    debate.topic,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentCyan
                                )
                                Icon(Icons.Default.Forum, contentDescription = "", tint = AccentCyan, modifier = Modifier.size(16.dp))
                            }
                            Divider(color = ObsidianBorder)

                            contendersList.forEach { (agentName, argument, status, _) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                // Avatar circle with color border
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (status) {
                                                    "pro" -> ActiveGreen.copy(alpha = 0.2f)
                                                    "con" -> DangerRed.copy(alpha = 0.2f)
                                                    "verdict" -> AccentIndigo.copy(alpha = 0.2f)
                                                    else -> WarningOrange.copy(alpha = 0.2f)
                                                }
                                            )
                                            .border(
                                                BorderStroke(
                                                    1.dp,
                                                    when (status) {
                                                        "pro" -> ActiveGreen
                                                        "con" -> DangerRed
                                                        "verdict" -> AccentIndigo
                                                        else -> WarningOrange
                                                    }
                                                ), CircleShape
                                            )
                                            .wrapContentSize(Alignment.Center)
                                    ) {
                                        Text(
                                            agentName.take(1),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                agentName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextWhite
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        when (status) {
                                                            "pro" -> ActiveGreen.copy(alpha = 0.15f)
                                                            "con" -> DangerRed.copy(alpha = 0.15f)
                                                            "verdict" -> AccentIndigo.copy(alpha = 0.2f)
                                                            else -> WarningOrange.copy(alpha = 0.15f)
                                                        }
                                                    )
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    status.uppercase(),
                                                    fontSize = 8.sp,
                                                    color = when (status) {
                                                        "pro" -> ActiveGreen
                                                        "con" -> DangerRed
                                                        "verdict" -> AccentIndigo
                                                        else -> WarningOrange
                                                    },
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            argument,
                                            fontSize = 12.sp,
                                            color = TextGrey,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Mentor planning with investor reports (Investor Prep tab).
 */
@Composable
fun InvestorPrepView(profile: BusinessProfile) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "INVESTOR PREPARATION CENTER",
                    fontSize = 12.sp,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    "Funding & Deck Blueprinter",
                    fontSize = 17.sp,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.Default.CardTravel, contentDescription = "", tint = AccentCyan, modifier = Modifier.size(24.dp))
        }

        // SWOT Card analysis
        Text("BUSINESS SWOT MATRIX", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SWOTUnit("STRENGTHS", "Advanced unique edge caching capability. Rapid deployment framework. Modular design models.", ActiveGreen, Modifier.weight(1f))
                SWOTUnit("WEAKNESSES", "Unproven adoption rates on regional teams. Limited legacy direct integrations. Capital buffer constraints.", WarningOrange, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SWOTUnit("OPPORTUNITIES", "Scale direct organic API extensions. Exploit outage failures of rigid SaaS providers in APAC segments.", AccentCyan, Modifier.weight(1f))
                SWOTUnit("THREATS", "Aggressive budget copycat moves by industry leaders. Rapid modifications on standard public APIs.", DangerRed, Modifier.weight(1f))
            }
        }

        // Pitch deck outlines
        Text("PITCH DECK BLUEPRINT OUTLINE", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PitchLine("1. Title & Value Prop", "Visual teaser: How '${profile.name}' eliminates complex boarding overhead for target demographics.")
                PitchLine("2. Customer Pain points", "Reddit and Apple review listings demonstrating massive outrage on existing legacy models.")
                PitchLine("3. The Solution Core", "${profile.description}")
                PitchLine("4. Addressable Markets", "Calculated TAM of \$450M, servicing segment cap gaps of \$15M in regional SaaS environments.")
                PitchLine("5. Strategic Channels", "Growth loops: Github open adapters, SEO niche indexing, and strategic blog distributions.")
                PitchLine("6. Strategic Ask & Burn", "Targeting \$1.2M seed run, prioritizing 5 technology engineers and APAC sales representation.")
            }
        }

        // TAM / SAM / SOM Models metrics
        Text("FINANCIAL TARGET MODELS", fontSize = 12.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FinancialBox("TAM", "Total Addressable Market", "\$450M", Modifier.weight(1f))
            FinancialBox("SAM", "Serviceable Addressable", "\$90M", Modifier.weight(1f))
            FinancialBox("SOM", "Serviceable Obtainable", "\$12M", Modifier.weight(1f))
        }
    }
}

@Composable
fun SWOTUnit(title: String, body: String, col: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = modifier.height(115.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = col)
            Text(body, fontSize = 11.sp, color = TextGrey, lineHeight = 14.sp, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun PitchLine(slide: String, desc: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(slide, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
        Text(desc, fontSize = 12.sp, color = TextGrey, lineHeight = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
fun FinancialBox(tier: String, sub: String, amount: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = modifier.height(85.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tier, fontSize = 12.sp, fontWeight = FontWeight.Black, color = AccentCyan)
                Text(sub, fontSize = 7.sp, color = TextMuted, textAlign = TextAlign.Center)
            }
            Text(amount, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        }
    }
}

/**
 * Co-Founder advisory interactions (Co-Founder Chat tab).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoFounderChatView(
    profile: BusinessProfile,
    viewModel: MainViewModel
) {
    val messages by viewModel.coFounderMessages.collectAsState()
    val isSendingChat by viewModel.isSendingChat.collectAsState()

    val keyboardController = LocalSoftwareKeyboardController.current

    var pendingChatText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Automatically scroll to the end on message sizing changes
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentIndigo)
                        .wrapContentSize(Alignment.Center)
                ) {
                    Icon(Icons.Default.Android, contentDescription = "", tint = TextWhite, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        "AI CO-FOUNDER ADVISER",
                        fontSize = 11.sp,
                        color = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "Always-on Strategic Co-Founder",
                        fontSize = 15.sp,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ActiveGreen.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("MEM ONLINE", fontSize = 9.sp, color = ActiveGreen, fontWeight = FontWeight.Bold)
            }
        }

        Divider(color = ObsidianBorder)

        // Message Feed
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.sender == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .wrapContentWidth(if (isUser) Alignment.End else Alignment.Start)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                )
                            )
                            .background(if (isUser) AccentIndigo else ObsidianSurface)
                            .border(
                                BorderStroke(1.dp, if (isUser) AccentIndigo else ObsidianBorder),
                                RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                )
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            msg.message,
                            color = TextWhite,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            if (isSendingChat) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurface)
                                .border(BorderStroke(1.dp, ObsidianBorder), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(color = AccentCyan, modifier = Modifier.size(12.dp))
                                Text("Co-Founder reading memory...", fontSize = 12.sp, color = TextGrey)
                            }
                        }
                    }
                }
            }
        }

        // Suggestion prompts chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                PresetChip("🎯 What are our goal tracking metrics?") {
                    pendingChatText = "What goal tracking metrics should we focus on this week?"
                }
            }
            item {
                PresetChip("📈 How can we increase PMF score?") {
                    pendingChatText = "What core tasks will increase our Product-Market Fit Score effectively?"
                }
            }
            item {
                PresetChip("🛡️ Defend against Incumbent Delta") {
                    pendingChatText = "How do we defend our customer segment if Incumbent Delta cuts pricing further?"
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = pendingChatText,
                onValueChange = { pendingChatText = it },
                placeholder = { Text("Consult co-founder...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = AccentCyan,
                    unfocusedBorderColor = ObsidianBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )

            IconButton(
                onClick = {
                    keyboardController?.hide()
                    viewModel.sendCoFounderChat(pendingChatText)
                    pendingChatText = ""
                },
                enabled = pendingChatText.isNotBlank() && !isSendingChat,
                modifier = Modifier
                    .clip(CircleShape)
                    .size(46.dp)
                    .background(if (pendingChatText.isNotBlank()) AccentCyan else ObsidianBorder)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
            }
        }
    }
}

/**
 * Lists the 16 virtual strategic agents in BizOS (Agents tab).
 */
@Composable
fun AgentDirectoryView() {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                "BIZOS STRATEGY DIRECTORY",
                fontSize = 12.sp,
                color = AccentCyan,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Text(
                "Meet Your 16 AI Board Executives",
                fontSize = 17.sp,
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )
        }

        Divider(color = ObsidianBorder)

        // Original 8 agents
        Text("ORIGINAL CORE AGENTS", fontSize = 11.sp, color = AccentIndigo, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

        val coreAgentsList = listOf(
            AgentBio("Research Agent", "Validates target market CAGRs, size data, and aggregates initial sector demographics.", Icons.Default.Search, "pro"),
            AgentBio("Competitor Agent", "Tracks feature signals, pricing variations, round announcements, and complaints of adversaries.", Icons.Default.Security, "neutral"),
            AgentBio("Finance Agent", "Computes cash burn forecast, unit-economics threshold, margin scales, and capitalization.", Icons.Default.AccountBalanceWallet, "neutral"),
            AgentBio("Customer Persona Agent", "Formulates precise, targeted user bios, critical friction loops, and switching cost calculations.", Icons.Default.Face, "pro"),
            AgentBio("Risk Agent", "Isolates macro vulnerabilities, compliance hazards, burn errors, and early-failure probabilities.", Icons.Default.ReportProblem, "con"),
            AgentBio("Investor Agent", "Assesses TAM/SAM/SOM scaling limits, pitch parameters, and structures funding ask roadmap models.", Icons.Default.CardTravel, "neutral"),
            AgentBio("Critic Agent", "Exposes optimistic blind spots, challenges optimistic projections, and ruthlessly questions survival rules.", Icons.Default.OfflineBolt, "con"),
            AgentBio("Strategy Agent", "Synthesizes multi-board transcripts and consolidates concerns into definitive execution recommendations.", Icons.Default.DoneAll, "verdict")
        )

        coreAgentsList.forEach { card ->
            AgentCard(card)
        }

        // New 8 agents representing unique platform extensions
        Text("NEW SPECIALIZED AGENTS", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

        val specializedAgentsList = listOf(
            AgentBio("Startup Failure Prediction Agent", "Calculates realistic early-failure hazard levels based on active competitors and cash burn margins.", Icons.Default.CrisisAlert, "con"),
            AgentBio("Market Gap Discovery Agent", "Identifies pristine, untracked market niches and unaddressed target demographics.", Icons.Default.YoutubeSearchedFor, "pro"),
            AgentBio("AI Co-Founder Agent", "Provides cohesive advice pulling from permanent long-term memory for business plans.", Icons.Default.Android, "pro"),
            AgentBio("Social Listening Agent", "Aggregates sentiment details from Reddit channels and product reviews to pin-point current pain points.", Icons.Default.Hearing, "pro"),
            AgentBio("Trend Forecasting Agent", "Projects 12-to-24 month tech momentum and adoption schedules to discover emerging segments.", Icons.Default.TrendingUp, "pro"),
            AgentBio("Innovation Agent", "Designs high-fidelity product differentiations and innovative monetizations to create deep competitive moats.", Icons.Default.Eco, "pro"),
            AgentBio("Founder Psychology Agent", "Isolates cognitive confirmation biases to optimize founder decisions during pivots.", Icons.Default.Psychology, "neutral"),
            AgentBio("GTM (Go-To-Market) Agent", "Formulates targeted regional launches, SEO content schedules, and best distribution paths.", Icons.Default.Send, "pro")
        )

        specializedAgentsList.forEach { card ->
            AgentCard(card)
        }
    }
}

data class AgentBio(val name: String, val role: String, val icon: ImageVector, val state: String)

@Composable
fun AgentCard(agent: AgentBio) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianBorder)
                    .wrapContentSize(Alignment.Center)
            ) {
                Icon(
                    agent.icon, 
                    contentDescription = "", 
                    tint = when (agent.state) {
                        "pro" -> ActiveGreen
                        "con" -> DangerRed
                        "verdict" -> AccentIndigo
                        else -> WarningOrange
                    }, 
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(agent.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Small neon dot
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ActiveGreen)
                        )
                        Text("ACTIVE", fontSize = 9.sp, color = ActiveGreen, fontWeight = FontWeight.Bold)
                    }
                }
                Text(agent.role, fontSize = 11.sp, color = TextGrey, lineHeight = 15.sp)
            }
        }
    }
}

// --- HELPER CLASSES & CORE FUNCTIONS ---

data class MetricItem(val label: String, val score: Int, val icon: ImageVector)

fun getScoreColor(score: Int): Color {
    return when {
        score >= 72 -> ActiveGreen
        score >= 45 -> WarningOrange
        else -> DangerRed
    }
}

// Simple custom helper data classes to prevent try-catch composable invocation violations
data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
