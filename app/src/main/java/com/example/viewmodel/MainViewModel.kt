package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.api.GeminiService
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class AppTab {
    PROFILE_LIST,
    COMMAND_CENTER,
    DEBATE,
    SIMULATOR,
    WAR_ROOM,
    INVESTOR_PREP,
    CO_FOUNDER,
    AGENT_DIRECTORY
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application.applicationContext,
            AppDatabase::class.java,
            "bizos_database"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository: BusinessRepository by lazy {
        BusinessRepository(database.businessDao())
    }

    // --- State Streams ---
    val allProfiles: StateFlow<List<BusinessProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedProfileId = MutableStateFlow<Int?>(null)
    val selectedProfileId: StateFlow<Int?> = _selectedProfileId.asStateFlow()

    private val _selectedProfile = MutableStateFlow<BusinessProfile?>(null)
    val selectedProfile: StateFlow<BusinessProfile?> = _selectedProfile.asStateFlow()

    private val _selectedTab = MutableStateFlow(AppTab.PROFILE_LIST)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    // Dynamic relational flows tied to the selected profile ID
    val alerts: StateFlow<List<CompetitorAlert>> = _selectedProfileId
        .flatMapLatest { id ->
            if (id != null) repository.getAlertsForBusiness(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val debates: StateFlow<List<AgentDebate>> = _selectedProfileId
        .flatMapLatest { id ->
            if (id != null) repository.getDebatesForBusiness(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scenarios: StateFlow<List<SimulationScenario>> = _selectedProfileId
        .flatMapLatest { id ->
            if (id != null) repository.getScenariosForBusiness(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val coFounderMessages: StateFlow<List<CoFounderMessage>> = _selectedProfileId
        .flatMapLatest { id ->
            if (id != null) repository.getMessagesForBusiness(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Loading & UI States ---
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _isDebating = MutableStateFlow(false)
    val isDebating: StateFlow<Boolean> = _isDebating.asStateFlow()

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating: StateFlow<Boolean> = _isSimulating.asStateFlow()

    private val _isSendingChat = MutableStateFlow(false)
    val isSendingChat: StateFlow<Boolean> = _isSendingChat.asStateFlow()

    private val _apiError = MutableStateFlow<String?>(null)
    val apiError: StateFlow<String?> = _apiError.asStateFlow()

    init {
        // Automatically set the most recently created profile as selected, if available
        viewModelScope.launch {
            allProfiles.collectLatest { list ->
                if (list.isNotEmpty() && _selectedProfileId.value == null) {
                    selectProfile(list.first().id)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectProfile(id: Int) {
        _selectedProfileId.value = id
        viewModelScope.launch(Dispatchers.IO) {
            val profile = repository.getProfileById(id)
            _selectedProfile.value = profile
        }
    }

    /**
     * Creates and runs complete multi-agent analysis on a new business.
     */
    fun createAndAnalyzeProfile(
        name: String,
        description: String,
        industry: String,
        targetAudience: String,
        onSuccess: () -> Unit
    ) {
        if (_isAnalyzing.value) return
        if (name.isBlank() || description.isBlank()) {
            _apiError.value = "Profile registration requires valid Name and Concept Description."
            return
        }

        viewModelScope.launch {
            _isAnalyzing.value = true
            _apiError.value = null
            try {
                // Fetch deep insight package from Gemini Service
                val jsonString = GeminiService.analyzeBusiness(name, description, industry, targetAudience)
                
                // Parse scores out of JSON
                val jsonObj = JSONObject(jsonString)
                val health = jsonObj.optInt("healthScore", 60)
                val failure = jsonObj.optInt("failureScore", 30)
                val readiness = jsonObj.optInt("readinessScore", 50)
                val investorReadiness = jsonObj.optInt("investorReadinessScore", 50)
                val pmf = jsonObj.optInt("pmfScore", 45)
                val opportunity = jsonObj.optInt("opportunityScore", 70)
                val compIndex = jsonObj.optInt("competitionIndex", 50)
                val innovation = jsonObj.optInt("innovationScore", 60)

                val marketGaps = jsonObj.optJSONArray("marketGaps")?.toString() ?: ""
                val socialSentiment = jsonObj.optJSONObject("socialSentiment")?.toString() ?: ""
                val trends = jsonObj.optJSONArray("trends")?.toString() ?: ""
                val innovations = jsonObj.optJSONArray("innovations")?.toString() ?: ""
                val founderPsych = jsonObj.optJSONObject("founderPsych")?.toString() ?: ""
                val gtm = jsonObj.optJSONObject("gtm")?.toString() ?: ""

                val profile = BusinessProfile(
                    name = name,
                    description = description,
                    industry = industry,
                    targetAudience = targetAudience,
                    healthScore = health,
                    failureScore = failure,
                    readinessScore = readiness,
                    investorReadinessScore = investorReadiness,
                    pmfScore = pmf,
                    opportunityScore = opportunity,
                    competitionIndex = compIndex,
                    innovationScore = innovation,
                    marketGapsJson = marketGaps,
                    socialListeningJson = socialSentiment,
                    trendsJson = trends,
                    productInnovationsJson = innovations,
                    founderPsychologyJson = founderPsych,
                    gtmStrategyJson = gtm
                )

                val insertedId = repository.insertProfile(profile)
                selectProfile(insertedId.toInt())
                
                // Add initial friendly message from AI Co-Founder in DB
                repository.insertMessage(
                    CoFounderMessage(
                        businessId = insertedId.toInt(),
                        sender = "CO_FOUNDER",
                        message = "Hey there! I'm your AI Co-Founder. I've finished digesting your startup core blueprint, and populated our BizOS dashboards. Let's build something epic! What section of our strategy should we stress-test first?"
                    )
                )

                _selectedTab.value = AppTab.COMMAND_CENTER
                onSuccess()
            } catch (e: Exception) {
                _apiError.value = "Strategy compilation failed: ${e.message}. Please check keys or try again."
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    /**
     * Conducts a formal visually debated board session.
     */
    fun startAgentDebate(topic: String) {
        if (_isDebating.value) return
        val currentProfile = _selectedProfile.value ?: return
        if (topic.isBlank()) return

        viewModelScope.launch {
            _isDebating.value = true
            _apiError.value = null
            try {
                val debateJson = GeminiService.conductDebate(
                    currentProfile.name,
                    currentProfile.description,
                    topic
                )
                
                val newDebate = AgentDebate(
                    businessId = currentProfile.id,
                    topic = topic,
                    debateHistoryJson = debateJson
                )
                repository.insertDebate(newDebate)
            } catch (e: Exception) {
                _apiError.value = "Formal debate aborted: ${e.message}"
            } finally {
                _isDebating.value = false
            }
        }
    }

    /**
     * Simulations of high-risk scenarios.
     */
    fun runStrategySimulation(query: String) {
        if (_isSimulating.value) return
        val currentProfile = _selectedProfile.value ?: return
        if (query.isBlank()) return

        viewModelScope.launch {
            _isSimulating.value = true
            _apiError.value = null
            try {
                val scoreMetrics = mapOf(
                    "healthScore" to currentProfile.healthScore,
                    "failureScore" to currentProfile.failureScore,
                    "opportunityScore" to currentProfile.opportunityScore,
                    "competitionIndex" to currentProfile.competitionIndex
                )

                val simJsonString = GeminiService.simulateScenario(
                    currentProfile.name,
                    currentProfile.description,
                    scoreMetrics,
                    query
                )

                val jsonObj = JSONObject(simJsonString)
                val rev = jsonObj.optString("revenuePrediction", "Simulation pending...")
                val gro = jsonObj.optString("growthPrediction", "Simulation pending...")
                val risk = jsonObj.optString("riskChanges", "Simulation pending...")
                val comp = jsonObj.optString("competitiveImpact", "Simulation pending...")
                val scoresObj = jsonObj.optJSONObject("newScores")
                
                val nextScenario = SimulationScenario(
                    businessId = currentProfile.id,
                    query = query,
                    revenuePrediction = rev,
                    growthPrediction = gro,
                    riskChanges = risk,
                    competitiveImpact = comp,
                    newScoresJson = scoresObj?.toString() ?: ""
                )

                repository.insertScenario(nextScenario)

                // Optional: Update current profile scores to reflect mutated simulation state
                if (scoresObj != null) {
                    val mutatedProfile = currentProfile.copy(
                        healthScore = scoresObj.optInt("healthScore", currentProfile.healthScore),
                        failureScore = scoresObj.optInt("failureScore", currentProfile.failureScore),
                        opportunityScore = scoresObj.optInt("opportunityScore", currentProfile.opportunityScore),
                        competitionIndex = scoresObj.optInt("competitionIndex", currentProfile.competitionIndex)
                    )
                    repository.updateProfile(mutatedProfile)
                    _selectedProfile.value = mutatedProfile
                }

            } catch (e: Exception) {
                _apiError.value = "Simulation interrupted: ${e.message}"
            } finally {
                _isSimulating.value = false
            }
        }
    }

    /**
     * Mentoring chat interface actions.
     */
    fun sendCoFounderChat(message: String) {
        if (_isSendingChat.value) return
        val currentProfile = _selectedProfile.value ?: return
        if (message.isBlank()) return

        viewModelScope.launch {
            _isSendingChat.value = true
            try {
                // Save user message immediately to Room db
                val userMsg = CoFounderMessage(
                    businessId = currentProfile.id,
                    sender = "USER",
                    message = message
                )
                repository.insertMessage(userMsg)

                // Compile history
                val historyList = coFounderMessages.value.map { it.sender to it.message }

                // Query Gemini
                val reply = GeminiService.getCoFounderReply(
                    currentProfile.name,
                    currentProfile.description,
                    historyList,
                    message
                )

                // Save co-founder reply to Room db
                val replyMsg = CoFounderMessage(
                    businessId = currentProfile.id,
                    sender = "CO_FOUNDER",
                    message = reply
                )
                repository.insertMessage(replyMsg)

            } catch (e: Exception) {
                _apiError.value = "Co-founder failed to respond: ${e.message}"
            } finally {
                _isSendingChat.value = false
            }
        }
    }

    /**
     * Clear active profile's scenarios
     */
    fun deleteProfile(profile: BusinessProfile) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteProfile(profile)
            if (_selectedProfileId.value == profile.id) {
                _selectedProfileId.value = null
                _selectedProfile.value = null
                _selectedTab.value = AppTab.PROFILE_LIST
            }
        }
    }

    fun clearApiError() {
        _apiError.value = null
    }
}
