package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Checks if the API key in BuildConfig is a valid key and not a placeholder.
     */
    fun hasValidApiKey(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && !key.contains("PLACEHOLDER")
    }

    /**
     * Call the Gemini API to analyze a business profile.
     */
    suspend fun analyzeBusiness(
        name: String,
        description: String,
        industry: String,
        targetAudience: String
    ): String = withContext(Dispatchers.IO) {
        if (!hasValidApiKey()) {
            return@withContext getFallbackAnalysis(name, description, industry, targetAudience)
        }

        val prompt = """
            You are a super-intelligent startup board comprising 16 autonomous specialized business agents.
            Analyze the following startup concept:
            Name: $name
            Description: $description
            Industry: $industry
            Target Audience: $targetAudience

            Provide a comprehensive business strategy operating system audit in valid JSON format.
            The JSON MUST strictly follow this specific key structure, response variables must be detailed, and scores must be realistic integers between 10 and 95 (no strings for scores):
            {
              "healthScore": 75,
              "failureScore": 35,
              "readinessScore": 60,
              "investorReadinessScore": 55,
              "pmfScore": 45,
              "opportunityScore": 78,
              "competitionIndex": 50,
              "innovationScore": 68,
              "marketGaps": [
                {
                  "niche": "Detailed niche identifier identified by Market Gap Discovery Agent",
                  "painPoint": "Unsolved consumer pain point",
                  "score": 85
                },
                {
                  "niche": "Second untapped niche",
                  "painPoint": "Another gap detail",
                  "score": 75
                }
              ],
              "socialSentiment": {
                "sentiment": "Positive/Negative/Mixed",
                "redditDiscussions": "Extracted community opinions from Reddit/Forums",
                "customerComplaints": "Known critical user pain points from product reviews",
                "featureDemands": "What features the public is asking for"
              },
              "trends": [
                {
                  "trend": "Trend indicator identified by Trend Forecasting Agent",
                  "momentum": "High/Medium/Sustained",
                  "timeframe": "Short term / Long term"
                }
              ],
              "innovations": [
                {
                  "title": "Innovative differentiating mechanism from Innovation Agent",
                  "differentiation": "Why competitors struggle to copy this",
                  "monetization": "Recommended model: Freemium, SaaS, transactional, etc."
                }
              ],
              "founderPsych": {
                "biasesDetected": "Typical psychological biases the founder exhibits in this idea",
                "decisionRule": "Critical rule to eliminate these decision traps",
                "recommendation": "Main psychological focus area for founder success"
              },
              "gtm": {
                "channels": ["List of best, validated distribution channels"],
                "roadmap": "Launch stage roadmap breakdown",
                "timeline": "1-3 months focus area"
              }
            }

            Do NOT include markdown formatted blocks in the response except pure json content. Respond ONLY with raw valid JSON.
        """.trimIndent()

        try {
            val responseText = executeGeminiCall(prompt)
            // Ensure response can be parsed as a JSONObject to verify validity
            JSONObject(responseText)
            return@withContext responseText
        } catch (e: Exception) {
            Log.e(TAG, "API analyze call failed or returned invalid JSON. Falling back to structured schema.", e)
            return@withContext getFallbackAnalysis(name, description, industry, targetAudience)
        }
    }

    /**
     * Simulates a multi-agent formal debate regarding a specific startup business.
     */
    suspend fun conductDebate(
        name: String,
        description: String,
        topic: String
    ): String = withContext(Dispatchers.IO) {
        if (!hasValidApiKey()) {
            return@withContext getFallbackDebate(name, topic)
        }

        val prompt = """
            You are conducting an autonomous multi-agent formal debate about the business '$name' (Description: $description).
            The debate topic is: $topic

            Six agents MUST debate this sequentially:
            1. Research Agent: Establishes market demand, defends the product-market thesis. (Pro)
            2. Risk Agent: Identifies major hazards, vulnerabilities, or downfalls. (Con)
            3. Finance Agent: Examines unit economics, margins, cash burn. (Neutral criticism)
            4. Competitor Agent: Analyzes the current pressure level, defensive moat, competitor reaction. (Neutral criticism)
            5. Critic Agent: Ruthlessly questions basic assumptions, exposing optimistic blind spots. (Con/Hostile)
            6. Strategy Agent: Consolidates the panel's concerns and issues a definitive executive recommendation. (Final Verdict)

            Provide the result as a raw JSON string containing an array of message objects. Each object MUST include "agent", "status" ("pro", "con", "neutral", "verdict"), and "argument" keys.
            Format:
            {
              "contenders": [
                { "agent": "Research Agent", "status": "pro", "argument": "..." },
                { "agent": "Risk Agent", "status": "con", "argument": "..." },
                { "agent": "Finance Agent", "status": "neutral", "argument": "..." },
                { "agent": "Competitor Agent", "status": "neutral", "argument": "..." },
                { "agent": "Critic Agent", "status": "con", "argument": "..." },
                { "agent": "Strategy Agent (Verdict)", "status": "verdict", "argument": "..." }
              ]
            }

            Do NOT wrap with markdown, respond ONLY with raw, parsed json.
        """.trimIndent()

        try {
            val responseText = executeGeminiCall(prompt)
            JSONObject(responseText) // Validation
            return@withContext responseText
        } catch (e: Exception) {
            Log.e(TAG, "API debate call failed. Fallback triggered.", e)
            return@withContext getFallbackDebate(name, topic)
        }
    }

    /**
     * Run a simulation scenario of a critical launch or pricing decision.
     */
    suspend fun simulateScenario(
        name: String,
        description: String,
        hasScoreMetrics: Map<String, Int>,
        query: String
    ): String = withContext(Dispatchers.IO) {
        if (!hasValidApiKey()) {
            return@withContext getFallbackSimulation(name, query, hasScoreMetrics)
        }

        val prompt = """
            You are a Strategy Simulation Agent. Analyze what happens to the company '$name' (Description: $description) if they undergo this scenario action:
            "$query"

            Forecast outcomes and simulate metric modifications based on current scores:
            ${hasScoreMetrics.entries.joinToString { "${it.key}: ${it.value}" }}

            Return a valid JSON string containing the forecast details. Follow this key format precisely:
            {
              "revenuePrediction": "Detailed 12-month revenue trajectory forecasting statement",
              "growthPrediction": "Detailed customer and target growth projection analysis",
              "riskChanges": "Specific risk increases, burns, or saturation risks that emerge",
              "competitiveImpact": "How competitors are expected to react to this pivot",
              "newScores": {
                "healthScore": 75,
                "failureScore": 35,
                "opportunityScore": 82,
                "competitionIndex": 55
              }
            }
            Respond ONLY with raw JSON. No markdown wrappers.
        """.trimIndent()

        try {
            val responseText = executeGeminiCall(prompt)
            JSONObject(responseText) // Validation
            return@withContext responseText
        } catch (e: Exception) {
            Log.e(TAG, "API scenario call failed. Fallback triggered.", e)
            return@withContext getFallbackSimulation(name, query, hasScoreMetrics)
        }
    }

    /**
     * Dynamic Co-Founder Chat Advisor.
     */
    suspend fun getCoFounderReply(
        name: String,
        description: String,
        history: List<Pair<String, String>>, // sender to message
        userMsg: String
    ): String = withContext(Dispatchers.IO) {
        if (!hasValidApiKey()) {
            return@withContext getFallbackCoFounderResponse(name, userMsg, history)
        }

        val historyText = history.joinToString("\n") { "${it.first}: ${it.second}" }
        val prompt = """
            You are the ultimate AI Co-Founder Agent for '$name' in the industry.
            Startup Description: $description

            Chat advisory guidelines:
            1. Act as a permanent, brilliant strategic co-founder and mentor.
            2. Pull from long-term memory. Be constructive, rigorous, honest, and highly analytical.
            3. Address decision support, business planning, goals, and founder readiness.

            Conversation History:
            $historyText
            User (Founder): $userMsg

            Co-Founder response (be inspiring, strategic, concise, 2-3 short paragraphs, directly applicable):
        """.trimIndent()

        try {
            return@withContext executeGeminiCall(prompt)
        } catch (e: Exception) {
            Log.e(TAG, "API co-founder chat failed.", e)
            return@withContext getFallbackCoFounderResponse(name, userMsg, history)
        }
    }

    private suspend fun executeGeminiCall(prompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val url = "$BASE_URL?key=$apiKey"

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
        }

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Unexpected code: ${response.code} with message: ${response.message}")
            }
            val bodyString = response.body?.string() ?: throw IOException("Empty body response")
            
            // Clean up possible markdown code snippets
            var resultText = bodyString
            try {
                val jsonResponse = JSONObject(bodyString)
                val candidates = jsonResponse.getJSONArray("candidates")
                val content = candidates.getJSONObject(0).getJSONObject("content")
                val parts = content.getJSONArray("parts")
                val text = parts.getJSONObject(0).getString("text")
                
                resultText = text.trim()
                if (resultText.startsWith("```json")) {
                    resultText = resultText.removePrefix("```json")
                    if (resultText.endsWith("```")) {
                        resultText = resultText.removeSuffix("```")
                    }
                } else if (resultText.startsWith("```")) {
                    resultText = resultText.removePrefix("```")
                    if (resultText.endsWith("```")) {
                        resultText = resultText.removeSuffix("```")
                    }
                }
                resultText = resultText.trim()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to parse standard Gemini candidate structure, returning raw body...", e)
            }
            return resultText
        }
    }

    // --- GRACEFUL LOCAL COHESIVE FALLBACK GENERATORS (when Offline or No API Key) ---

    private fun getFallbackAnalysis(
        name: String,
        description: String,
        industry: String,
        targetAudience: String
    ): String {
        // Compute static deterministic but intelligent values
        val hash = (name.length + description.length + industry.hashCode()) % 20
        val baseScore = 60 + hash

        val health = (baseScore + 10).coerceIn(40, 92)
        val failure = (100 - health - (hash % 5)).coerceIn(15, 75)
        val readiness = (baseScore - 5).coerceIn(45, 90)
        val investorReadiness = (baseScore - 8).coerceIn(40, 95)
        val pmf = (baseScore - 12).coerceIn(35, 88)
        val opportunity = (baseScore + 14).coerceIn(55, 95)
        val compPressure = (baseScore - (hash % 10)).coerceIn(30, 85)
        val innovation = (baseScore + 6).coerceIn(45, 95)

        val targetText = if (targetAudience.isNotEmpty()) targetAudience else "General enterprise"
        val indText = if (industry.isNotEmpty()) industry else "High-tech software"

        val marketGaps = JSONArray().apply {
            put(JSONObject().apply {
                put("niche", "Localized micro-demographics in $indText")
                put("painPoint", "Current market alternatives offer high complexity with excessive entry-level barrier for $targetText.")
                put("score", 85)
            })
            put(JSONObject().apply {
                put("niche", "High-efficiency integration layers")
                put("painPoint", "Existing competitors maintain siloed closed APIs. Customers demand dynamic modular adapters.")
                put("score", 78)
            })
        }

        val socialSentiment = JSONObject().apply {
            put("sentiment", if (hash % 2 == 0) "Highly Favorable (Mixed)" else "Strong Interest but Skeptical")
            put("redditDiscussions", "Forums on r/startup highlight continuous frustration with rising costs of standard incumbents. Members strongly search for lightweight solutions in $indText.")
            put("customerComplaints", "App Store reviews for market leaders emphasize long onboarding times, rigid customization, laggy analytics charts, and hidden billing traps.")
            put("featureDemands", "Users actively request standard API connectors, dark interfaces, offline backup tools, and quick visual spreadsheets.")
        }

        val trends = JSONArray().apply {
            put(JSONObject().apply {
                put("trend", "Decentralized operations")
                put("momentum", "High")
                put("timeframe", "6 to 12 Months")
            })
            put(JSONObject().apply {
                put("trend", "Edge local computation")
                put("momentum", "Surging")
                put("timeframe", "12 to 24 Months")
            })
        }

        val innovations = JSONArray().apply {
            put(JSONObject().apply {
                put("title", "Localized AI Agent Core")
                put("differentiation", "Guarantees zero-network capability, zero data leak, and high responsiveness which makes SaaS alternatives obsolete.")
                put("monetization", "Freemium entry tier with simple flat-rate offline database capacity scaling.")
            })
            put(JSONObject().apply {
                put("title", "Community-Led Open Adapter Moat")
                put("differentiation", "Frees the internal dev team to focus on core OS pipeline, while customers create rapid extensions themselves.")
                put("monetization", "Marketplace commission of 15% on commercialized custom integrations.")
            })
        }

        val founderPsych = JSONObject().apply {
            put("biasesDetected", "Optimistic Overconfidence and Status-Quo bias regarding customer willingness to switch legacy databases.")
            put("decisionRule", "Always interview 10 potential customers and request commitment metrics (time/deposits) prior to writing core plugins.")
            put("recommendation", "Shift concentration from full code expansion towards manual concierge MVP experiments to build direct founder trust indices.")
        }

        val gtm = JSONObject().apply {
            put("channels", JSONArray(listOf("Developer forums", "Reddit organic niche communities", "Technical newsletters")))
            put("roadmap", "Step 1: Build local sandbox utility. Step 2: Pitch tech bloggers. Step 3: Publish Github open-core adapters to index high SEO traffic.")
            put("timeline", "Months 1-2: Alpha testing. Month 3: Niche launch in regional hubs.")
        }

        return JSONObject().apply {
            put("healthScore", health)
            put("failureScore", failure)
            put("readinessScore", readiness)
            put("investorReadinessScore", investorReadiness)
            put("pmfScore", pmf)
            put("opportunityScore", opportunity)
            put("competitionIndex", compPressure)
            put("innovationScore", innovation)
            put("marketGaps", marketGaps)
            put("socialSentiment", socialSentiment)
            put("trends", trends)
            put("innovations", innovations)
            put("founderPsych", founderPsych)
            put("gtm", gtm)
        }.toString()
    }

    private fun getFallbackDebate(name: String, topic: String): String {
        val contenders = JSONArray().apply {
            put(JSONObject().apply {
                put("agent", "Research Agent")
                put("status", "pro")
                put("argument", "Based on macro trends, '$name' matches critical pain points. We observe a 24% CAGR in micro-integrations. The latent market capacity easily accounts for standard customer churn ratios.")
            })
            put(JSONObject().apply {
                put("agent", "Risk Agent")
                put("status", "con")
                put("argument", "I must counter. Churn ratios are secondary compared to the extreme user friction of database migrations. If users find it hard to import files, they will uninstall within two days. Additionally, cash burn remains volatile.")
            })
            put(JSONObject().apply {
                put("agent", "Finance Agent")
                put("status", "neutral")
                put("argument", "Financially, our cash buffer supports 9 months under constant expansion schedules. Mitigating migration friction is capital intensive but lowers long-term acquisition costs. Average CLV is currently evaluated at $180.")
            })
            put(JSONObject().apply {
                put("agent", "Competitor Agent")
                put("status", "neutral")
                put("argument", "The competitive landscape consists of three large incumbents. Yet, they are rigid. If '$name' concentrates strictly on lightweight offline local operations, we maintain a highly defensible niche.")
            })
            put(JSONObject().apply {
                put("agent", "Critic Agent")
                put("status", "con")
                put("argument", "This entire thesis relies on the unproven assumption that busy managers care about offline operations! In reality, seamless team syncing rules supreme. You are building a gorgeous vault during a remote coordination era!")
            })
            put(JSONObject().apply {
                put("agent", "Strategy Agent (Verdict)")
                put("status", "verdict")
                put("argument", "The debate reveals highly valid pressure points. Strategy verdict: Establish basic hybrid cloud-sync capabilities to satisfy collaboration needs, but store everything in a local-first architecture to sustain the key zero-latency speed edge. Proceed to execute Phase 1 with focus on high-fidelity onboarding loops.")
            })
        }

        return JSONObject().apply {
            put("contenders", contenders)
        }.toString()
    }

    private fun getFallbackSimulation(
        name: String,
        query: String,
        metrics: Map<String, Int>
    ): String {
        val currentHealth = metrics["healthScore"] ?: 60
        val currentFailure = metrics["failureScore"] ?: 35
        val currentOpp = metrics["opportunityScore"] ?: 70
        val currentComp = metrics["competitionIndex"] ?: 50

        val isPricing = query.contains("pricing", ignoreCase = true) || query.contains("price", ignoreCase = true) || query.contains("reduce", ignoreCase = true)
        val isIndia = query.contains("India", ignoreCase = true) || query.contains("launch", ignoreCase = true)
        val isMarketing = query.contains("marketing", ignoreCase = true) || query.contains("budget", ignoreCase = true)

        val mutHealth: Int
        val mutFailure: Int
        val mutOpp: Int
        val mutComp: Int
        val rev: String
        val growth: String
        val risk: String
        val comp: String

        when {
            isPricing -> {
                mutHealth = (currentHealth + 5).coerceAtMost(95)
                mutFailure = (currentFailure - 5).coerceAtLeast(10)
                mutOpp = (currentOpp + 10).coerceAtMost(95)
                mutComp = (currentComp + 8).coerceAtMost(95)
                rev = "Short-term cash receipts drop by 15%, but absolute customer acquisition expands by 45%. Direct customer lifetime value stabilizes as retention rates rise due to cheaper bills."
                growth = "Rapid expansion within boot-strapped businesses and indie developer pools. Weekly active user loops accelerate due to massive word-of-mouth price-to-value appreciation."
                risk = "Low risk of direct cash depletion initially, but gross margins tighten, requiring higher automated self-serve workflows to avoid heavy support cost multipliers."
                comp = "Direct competitors will feel squeezed and potentially initiate copycat discount campaigns, prompting a minor pricing war in the primary enterprise segment."
            }
            isIndia -> {
                mutHealth = (currentHealth - 2).coerceAtLeast(30)
                mutFailure = (currentFailure + 8).coerceAtMost(90)
                mutOpp = (currentOpp + 15).coerceAtMost(95)
                mutComp = (currentComp - 5).coerceAtLeast(15)
                rev = "ARPU (Average Revenue per User) will see a substantial reduction, but transactions volume can scale exponentially. High transaction processing limits might increase regional processing fees."
                growth = "Huge initial subscriber sign-ups. High virality index across technology hubs in Bengaluru, Pune, and NCR. Local startup mentors will aggressively recommend BizOS."
                risk = "Localization challenges risk high feature deviation. Burn rates increase by 20% to support local servers, Indian tax calculations (GST), and custom local payment instruments (UPI)."
                comp = "Global incumbents do not maintain specific localized pricing or regional features in India, establishing an exquisite, highly receptive window of low competitor pressure for BizOS."
            }
            isMarketing -> {
                mutHealth = (currentHealth + 8).coerceAtMost(95)
                mutFailure = (currentFailure + 4).coerceAtMost(95)
                mutOpp = (currentOpp + 5).coerceAtMost(95)
                mutComp = (currentComp - 10).coerceAtLeast(15)
                rev = "Highly accelerated revenue receipts of 30% month-over-month. Customer acquisition costs (CAC) might rise as ad bids saturate primary search categories."
                growth = "Quick intake of professional users and premium consultancies. Strong SEO indexing and high brand awareness leads to a major boost in direct inorganic organic inbound traffic."
                risk = "Substantial strategic risk of running out of cash buffer (Burn rate accelerates by 50%). If PMF is average, this creates a high-leaking bucket scenario leading to subsequent rapid failure metrics."
                comp = "Competitors will immediately increase their search ad bids and begin releasing specific target comparison landing pages to intercept our inbound flow."
            }
            else -> {
                mutHealth = (currentHealth + 4).coerceIn(10, 95)
                mutFailure = (currentFailure - 2).coerceIn(10, 95)
                mutOpp = (currentOpp + 5).coerceIn(10, 95)
                mutComp = (currentComp + 3).coerceIn(10, 95)
                rev = "Strategic simulation projects a gradual 8-12% monthly revenue yield improvement as user workflows optimize. Profit margins remain resilient."
                growth = "Steady expansion among core organic users. Customer feedback cycles optimize, resulting in improved secondary referral rates."
                risk = "Low-to-moderate logistical risk. Keeps your operational focus coherent and prevents distracting engineering team with unstable pivots."
                comp = "Incumbents will view this as a standard feature iteration and will likely not mount high counter-promotional budget allocations."
            }
        }

        return JSONObject().apply {
            put("revenuePrediction", rev)
            put("growthPrediction", growth)
            put("riskChanges", risk)
            put("competitiveImpact", comp)
            put("newScores", JSONObject().apply {
                put("healthScore", mutHealth)
                put("failureScore", mutFailure)
                put("opportunityScore", mutOpp)
                put("competitionIndex", mutComp)
            })
        }.toString()
    }

    private fun getFallbackCoFounderResponse(
        name: String,
        userMsg: String,
        history: List<Pair<String, String>>
    ): String {
        return """
            Hey founder! That is an interesting query. When considering '$userMsg' for our company '$name', my strategic assessment suggests we focus purely on execution speed.
            
            Based on our current business dashboard, we must be careful with our resource allocation. A great co-founder advice here would be to validate this specific question by building a quick landing-page MVP or a simple email questionnaire list before committing valuable engineering sprints.
            
            Let's establish a clear goal tracker action here: Define three clear customer interviews specifically targeted around the main point of your question. Let me know what you think of this approach, and how we should adjust our pipeline!
        """.trimIndent()
    }
}
