package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "business_profiles")
data class BusinessProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val industry: String = "",
    val targetAudience: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    
    // Core KPIs (Scores from 0 to 100)
    val healthScore: Int = 50,
    val failureScore: Int = 30,
    val readinessScore: Int = 50,
    val investorReadinessScore: Int = 45,
    val pmfScore: Int = 40,
    val opportunityScore: Int = 60,
    val competitionIndex: Int = 50,
    val innovationScore: Int = 55,
    
    // JSON strings representing insights from specialized agents
    val marketGapsJson: String = "",
    val socialListeningJson: String = "",
    val trendsJson: String = "",
    val productInnovationsJson: String = "",
    val founderPsychologyJson: String = "",
    val gtmStrategyJson: String = ""
)

@Entity(
    tableName = "competitor_alerts",
    foreignKeys = [
        ForeignKey(
            entity = BusinessProfile::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId")]
)
data class CompetitorAlert(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val businessId: Int,
    val competitorName: String,
    val type: String, // "NEW_LAUNCH", "FEATURE_UPDATE", "PRICING_CHANGE", "FUNDING_ROUND", "CUSTOMER_COMPLAINT"
    val title: String,
    val content: String,
    val severity: String, // "HIGH", "MEDIUM", "LOW"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "agent_debates",
    foreignKeys = [
        ForeignKey(
            entity = BusinessProfile::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId")]
)
data class AgentDebate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val businessId: Int,
    val topic: String,
    val debateHistoryJson: String, // JSON payload representing list of messages in debate
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "simulation_scenarios",
    foreignKeys = [
        ForeignKey(
            entity = BusinessProfile::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId")]
)
data class SimulationScenario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val businessId: Int,
    val query: String,
    val revenuePrediction: String,
    val growthPrediction: String,
    val riskChanges: String,
    val competitiveImpact: String,
    val newScoresJson: String, // updated dynamic KPI values
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "co_founder_messages",
    foreignKeys = [
        ForeignKey(
            entity = BusinessProfile::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("businessId")]
)
data class CoFounderMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val businessId: Int,
    val sender: String, // "USER", "CO_FOUNDER"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface BusinessDao {
    @Query("SELECT * FROM business_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<BusinessProfile>>

    @Query("SELECT * FROM business_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Int): BusinessProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: BusinessProfile): Long

    @Update
    suspend fun updateProfile(profile: BusinessProfile)

    @Delete
    suspend fun deleteProfile(profile: BusinessProfile)

    // --- Competitor Alerts ---
    @Query("SELECT * FROM competitor_alerts WHERE businessId = :businessId ORDER BY timestamp DESC")
    fun getAlertsForBusiness(businessId: Int): Flow<List<CompetitorAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: CompetitorAlert): Long

    @Query("DELETE FROM competitor_alerts WHERE businessId = :businessId")
    suspend fun clearAlertsForBusiness(businessId: Int)

    // --- Agent Debates ---
    @Query("SELECT * FROM agent_debates WHERE businessId = :businessId ORDER BY timestamp DESC")
    fun getDebatesForBusiness(businessId: Int): Flow<List<AgentDebate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebate(debate: AgentDebate): Long

    // --- Simulation Scenarios ---
    @Query("SELECT * FROM simulation_scenarios WHERE businessId = :businessId ORDER BY timestamp DESC")
    fun getScenariosForBusiness(businessId: Int): Flow<List<SimulationScenario>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenario(scenario: SimulationScenario): Long

    // --- Co-Founder Messages ---
    @Query("SELECT * FROM co_founder_messages WHERE businessId = :businessId ORDER BY timestamp ASC")
    fun getMessagesForBusiness(businessId: Int): Flow<List<CoFounderMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: CoFounderMessage): Long
}

@Database(
    entities = [
        BusinessProfile::class,
        CompetitorAlert::class,
        AgentDebate::class,
        SimulationScenario::class,
        CoFounderMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessDao(): BusinessDao
}
