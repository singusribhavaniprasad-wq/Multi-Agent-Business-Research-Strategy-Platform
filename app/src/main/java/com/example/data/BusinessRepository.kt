package com.example.data

import kotlinx.coroutines.flow.Flow

class BusinessRepository(private val businessDao: BusinessDao) {

    val allProfiles: Flow<List<BusinessProfile>> = businessDao.getAllProfiles()

    suspend fun getProfileById(id: Int): BusinessProfile? = businessDao.getProfileById(id)

    suspend fun insertProfile(profile: BusinessProfile): Long {
        val id = businessDao.insertProfile(profile)
        // Automatically pre-populate competitor war room alerts for realism on creation!
        generateCompetitorAlerts(id.toInt(), profile.name, profile.industry)
        return id
    }

    suspend fun updateProfile(profile: BusinessProfile) = businessDao.updateProfile(profile)

    suspend fun deleteProfile(profile: BusinessProfile) = businessDao.deleteProfile(profile)

    // --- Competitor Alerts ---
    fun getAlertsForBusiness(businessId: Int): Flow<List<CompetitorAlert>> =
        businessDao.getAlertsForBusiness(businessId)

    suspend fun insertAlert(alert: CompetitorAlert): Long = businessDao.insertAlert(alert)

    suspend fun clearAlertsForBusiness(businessId: Int) = businessDao.clearAlertsForBusiness(businessId)

    // --- Agent Debates ---
    fun getDebatesForBusiness(businessId: Int): Flow<List<AgentDebate>> =
        businessDao.getDebatesForBusiness(businessId)

    suspend fun insertDebate(debate: AgentDebate): Long = businessDao.insertDebate(debate)

    // --- Simulation Scenarios ---
    fun getScenariosForBusiness(businessId: Int): Flow<List<SimulationScenario>> =
        businessDao.getScenariosForBusiness(businessId)

    suspend fun insertScenario(scenario: SimulationScenario): Long = businessDao.insertScenario(scenario)

    // --- Co-Founder Messages ---
    fun getMessagesForBusiness(businessId: Int): Flow<List<CoFounderMessage>> =
        businessDao.getMessagesForBusiness(businessId)

    suspend fun insertMessage(message: CoFounderMessage): Long = businessDao.insertMessage(message)

    /**
     * Generates simulated real-time competitor intelligence data based on the business context.
     */
    private suspend fun generateCompetitorAlerts(businessId: Int, name: String, industry: String) {
        val indText = if (industry.isNotEmpty()) industry else "this segment"
        
        val alerts = listOf(
            CompetitorAlert(
                businessId = businessId,
                competitorName = "Incumbent Delta",
                type = "NEW_LAUNCH",
                title = "Launched cloud extension dashboard",
                content = "Incumbent Delta deployed a quick integration panel targeting remote software developers in $indText, adding basic multi-client support.",
                severity = "HIGH"
            ),
            CompetitorAlert(
                businessId = businessId,
                competitorName = "Venture Alpha",
                type = "FUNDING_ROUND",
                title = "Secured \$4.5M Seed Funding",
                content = "Venture Alpha announced a seed investment round led by Pioneer Capital. Press statements indicate they intend to expand sales representatives specifically inside $indText.",
                severity = "MEDIUM"
            ),
            CompetitorAlert(
                businessId = businessId,
                competitorName = "Incumbent Delta",
                type = "PRICING_CHANGE",
                title = "Discounted annual pricing tier by 15%",
                content = "Observed pricing changes on Delta's main check-out terminal. Annual pricing was cut to incentivize mid-market accounts. Represents defensive churn mitigation.",
                severity = "HIGH"
            ),
            CompetitorAlert(
                businessId = businessId,
                competitorName = "SaaSify Inc",
                type = "CUSTOMER_COMPLAINT",
                title = "Severe outages on APAC servers",
                content = "SaaSify suffers critical sync downtime, causing massive reports of data losses on Reddit communities. Ideal window to target frustrated regional consultants.",
                severity = "HIGH"
            ),
            CompetitorAlert(
                businessId = businessId,
                competitorName = "SaaSify Inc",
                type = "HIRING_ACTIVITY",
                title = "Recruiting 3 database security leads",
                content = "Job postings on LinkedIn show SaaSify is rapidly expanding their cyber protection division following last week's cloud outages.",
                severity = "LOW"
            ),
            CompetitorAlert(
                businessId = businessId,
                competitorName = "Incumbent Delta",
                type = "USER_REVIEWS",
                title = "Negative feedback on complex boarding steps",
                content = "Competitor customer feedback highlights long setup times. Multiple users on G2 complain that they spent weeks reading tutorials just to build standard sheets.",
                severity = "MEDIUM"
            )
        )
        
        for (alert in alerts) {
            businessDao.insertAlert(alert)
        }
    }
}
