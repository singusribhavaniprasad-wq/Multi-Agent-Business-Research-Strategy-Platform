import React, { useState, useEffect, useRef } from 'react';
import { 
  Building2, 
  Trash2, 
  Plus, 
  ChevronRight, 
  TrendingUp, 
  ShieldAlert, 
  Users, 
  MessageSquare, 
  BookOpen, 
  Cpu, 
  Lightbulb, 
  UserCheck, 
  BadgeAlert, 
  Compass, 
  Activity, 
  Send, 
  HelpCircle, 
  Warning, 
  X, 
  CheckCircle2, 
  AlertTriangle, 
  Search, 
  Database,
  Brain,
  Vote,
  Target,
  FileText,
  Key,
  Flame,
  LineChart
} from 'lucide-react';

// Pre-populated default profiles mimicking the Kotlin app
const DEFAULT_PROFILES = [
  {
    id: 1,
    name: "Multi-Agent Business Research & Strategy Platform",
    description: "An automated contracts risk detection tool powered by specialized local models that isolates risky clauses in under 10 seconds.",
    industry: "Legal Tech / AI SaaS",
    targetAudience: "B2B Legal counsels & SMEs",
    healthScore: 82,
    failureScore: 24,
    readinessScore: 78,
    investorReadinessScore: 75,
    pmfScore: 70,
    opportunityScore: 84,
    competitionIndex: 42,
    innovationScore: 88,
    marketGaps: [
      { niche: "SME Micro-Contract Analysis", painPoint: "Traditional lawyers charge $300+/hr for simple vendor contract sweeps", score: 88 },
      { niche: "Real-time API for Procurement Platforms", painPoint: "Purchasing teams sign vendor SLAs blindly without legal review", score: 81 }
    ],
    socialSentiment: {
      sentiment: "Positive",
      redditDiscussions: "Extremely popular in r/lawyers and r/startups. Creators mention substantial hours saved per week using automated drafting checklists.",
      customerComplaints: "Occasional false positives on standard boilerplate lease agreements and jurisdictional mismatch.",
      featureDemands: "Bulk contract uploads, multi-language translation auditing, Chrome extension layer."
    },
    trends: [
      { trend: "Legal Generative Tech Adoption", momentum: "High", timeframe: "Short term" },
      { trend: "Autonomous SME Procurement Operations", momentum: "Sustained", timeframe: "Long term" }
    ],
    innovations: [
      { title: "One-Click Safe Clause Replacement", differentiation: "Proprietary database of pre-approved fallback clauses vetted by retired judges.", monetization: "Seat-Based SaaS ($49/mo - $199/mo)" }
    ],
    founderPsych: {
      biasesDetected: "Technical over-confidence bias; focusing on algorithm accuracy over distribution velocity.",
      decisionRule: "Run weekly direct sales iterations instead of code updates for the next 3 weeks.",
      recommendation: "Ensure customer-facing legal insurance indemnity boundaries are locked prior to commercial release."
    },
    gtm: {
      channels: ["SME Substack guest blogging", "GitHub standard contract linters", "Cold Outreach to boutique supply chains"],
      roadmap: "Beta testing with 15 selected law firms, followed by full public API suite launch.",
      timeline: "Establish 5 referral design partners in the next 30 days."
    }
  },
  {
    id: 2,
    name: "CoffeeRun",
    description: "CoffeeRun offers local direct-to-home fresh organic coffee beans packages with interactive IoT scaling boxes that order refills.",
    industry: "SME / D2C Consumer Goods",
    targetAudience: "Remote tech employees & coffee hobbyists",
    healthScore: 68,
    failureScore: 48,
    readinessScore: 60,
    investorReadinessScore: 52,
    pmfScore: 55,
    opportunityScore: 72,
    competitionIndex: 68,
    innovationScore: 75,
    marketGaps: [
      { niche: "Smart Refill Subscription Hardware", painPoint: "Subscriptions send beans too fast or slow. IoT scales only reorder when weight decreases.", score: 85 }
    ],
    socialSentiment: {
      sentiment: "Mixed",
      redditDiscussions: "Coffee nerds in r/coffee praise bean quality but are highly skeptical about hardware reliability and power consumption of scaling containers.",
      customerComplaints: "Bluetooth sync failures on Android, subscriptions charging during vacations.",
      featureDemands: "Home Assistant integration, dark roast exclusive single-origins, rechargeable USB-C base."
    },
    trends: [
      { trend: "Smart Kitchen D2C Integration", momentum: "Medium", timeframe: "Medium term" },
      { trend: "Local Fresh Micro-Roasting", momentum: "High", timeframe: "Short term" }
    ],
    innovations: [
      { title: "Weight-Aware Predictive Roasting", differentiation: "Beans are micro-roasted solely on the day of trigger and packaged hot.", monetization: "Subscription with Hardware Lease" }
    ],
    founderPsych: {
      biasesDetected: "Sunk cost fallacy in proprietary hardware vs. simple smart scale integrations.",
      decisionRule: "Validate premium bean subscriptions via raw web app before locking factory tooling tooling contracts.",
      recommendation: "Charge premium tier price to subsidize hardware development costs immediately."
    },
    gtm: {
      channels: ["Regional Tech Podcasts sponsorship", "Co-working space pop-up stands", "Product Hunt launch promo codes"],
      roadmap: "Direct Kickstarter injection, custom localized roasting network distribution setup.",
      timeline: "Secure custom container manufacturer prototype review."
    }
  }
];

// 16 Virtual Strategic Agents list corresponding to Kotlin
const STRATEGY_AGENTS = [
  { name: "Research Agent", role: "Validates target market CAGRs, size data, and aggregates initial sector demographics.", type: "pro", icon: Search },
  { name: "Competitor Agent", role: "Tracks feature signals, pricing variations, round announcements, and complaints of adversaries.", type: "neutral", icon: ShieldAlert },
  { name: "Finance Agent", role: "Computes cash burn forecast, unit-economics threshold, margin scales, and capitalization.", type: "neutral", icon: LineChart },
  { name: "Customer Persona Agent", role: "Formulates precise, targeted user bios, critical friction loops, and switching cost calculations.", type: "pro", icon: Users },
  { name: "Risk Agent", role: "Isolates macro vulnerabilities, compliance hazards, burn errors, and early-failure probabilities.", type: "con", icon: AlertTriangle },
  { name: "Investor Agent", role: "Assesses TAM/SAM/SOM scaling limits, pitch parameters, and structures funding ask roadmap models.", type: "neutral", icon: BookOpen },
  { name: "Critic Agent", role: "Exposes optimistic blind spots, challenges optimistic projections, and ruthlessly questions survival rules.", type: "con", icon: Flame },
  { name: "Strategy Agent", role: "Synthesizes multi-board transcripts and consolidates concerns into definitive execution recommendations.", type: "verdict", icon: CheckCircle2 },
  { name: "Startup Failure Prediction Agent", role: "Calculates realistic early-failure hazard levels based on active competitors and cash burn margins.", type: "con", icon: BadgeAlert },
  { name: "Market Gap Discovery Agent", role: "Identifies pristine, untracked market niches and unaddressed target demographics.", type: "pro", icon: Compass },
  { name: "AI Co-Founder Agent", role: "Provides cohesive advice pulling from permanent long-term memory for business plans.", type: "pro", icon: Cpu },
  { name: "Social Listening Agent", role: "Aggregates sentiment details from Reddit channels and product reviews to pin-point current pain points.", type: "pro", icon: MessageSquare },
  { name: "Trend Forecasting Agent", role: "Projects 12-to-24 month tech momentum and adoption schedules to discover emerging segments.", type: "pro", icon: TrendingUp },
  { name: "Innovation Agent", role: "Designs high-fidelity product differentiations and innovative monetizations to create deep competitive moats.", type: "pro", icon: Lightbulb },
  { name: "Founder Psychology Agent", role: "Isolates cognitive confirmation biases to optimize founder decisions during pivots.", type: "neutral", icon: UserCheck },
  { name: "GTM (Go-To-Market) Agent", role: "Formulates targeted regional launches, SEO content schedules, and best distribution paths.", type: "pro", icon: Send }
];

export default function App() {
  // Navigation & Core States
  const [activeTab, setActiveTab] = useState('startups');
  const [profiles, setProfiles] = useState(() => {
    const cached = localStorage.getItem('bizos_profiles');
    return cached ? JSON.parse(cached) : DEFAULT_PROFILES;
  });
  const [activeProfileId, setActiveProfileId] = useState(() => {
    const cached = localStorage.getItem('bizos_active_profile_id');
    return cached ? parseInt(cached, 10) : 1;
  });

  const activeProfile = profiles.find(p => p.id === activeProfileId) || profiles[0] || null;

  // Key & API Management
  const [apiKey, setApiKey] = useState(() => {
    // Priority: Local Storage, then dev environment var
    const cached = localStorage.getItem('bizos_gemini_api_key');
    return cached || import.meta.env.VITE_GEMINI_API_KEY || "";
  });
  const [tempKey, setTempKey] = useState('');
  const [showKeyPanel, setShowKeyPanel] = useState(false);

  // Feature specific states
  const [isAnalyzing, setIsAnalyzing] = useState(false);
  const [isDebating, setIsDebating] = useState(false);
  const [isSimulating, setIsSimulating] = useState(false);
  const [isSendingChat, setIsSendingChat] = useState(false);
  const [apiError, setApiError] = useState(null);

  // Dialog State
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [newName, setNewName] = useState('');
  const [newDesc, setNewDesc] = useState('');
  const [newIndustry, setNewIndustry] = useState('');
  const [newAudience, setNewAudience] = useState('');

  // Debate State
  const [debateTopic, setDebateTopic] = useState('');
  const [debateHistory, setDebateHistory] = useState(() => {
    const cached = localStorage.getItem('bizos_debate_history');
    return cached ? JSON.parse(cached) : {};
  });

  // Simulator State
  const [simQuery, setSimQuery] = useState('');
  const [simHistory, setSimHistory] = useState(() => {
    const cached = localStorage.getItem('bizos_sim_history');
    return cached ? JSON.parse(cached) : {};
  });

  // Chat State
  const [chatMessage, setChatMessage] = useState('');
  const [chatHistory, setChatHistory] = useState(() => {
    const cached = localStorage.getItem('bizos_chat_history');
    return cached ? JSON.parse(cached) : {};
  });

  // Competitor War room alerts State
  const [allAlerts, setAllAlerts] = useState(() => {
    const cached = localStorage.getItem('bizos_alerts_history');
    if (cached) return JSON.parse(cached);
    
    // Initial dynamic alerts database for default startups
    return {
      1: [
        { id: 101, title: "LegaliTech Corp Funding Sweep", text: "Direct corporate competitor LegaliTech closes $12M Series A round. They announce plans to introduce real-time AI drafting metrics targeting legal departments.", severity: "high", age: "2 hours ago" },
        { id: 102, title: "Open-Source Contract Parser Release", text: "Github repository 'ContractLint-v3' trends in developer updates, offering zero-cost JSON contract extraction filters.", severity: "medium", age: "1 day ago" }
      ],
      2: [
        { id: 201, title: "IoT Supply Chain Bottleneck", text: "Global chip distributor announces continuous 45-day delay on primary BLE microcontroller batches.", severity: "high", age: "5 hours ago" },
        { id: 202, title: "Competitor Smart Container Patents", text: "Organic roast brand 'BeanBox' drafts smart pressure-seal coffee canister patents.", severity: "medium", age: "2 days ago" }
      ]
    };
  });

  // Ref for chat auto scroll
  const chatEndRef = useRef(null);

  useEffect(() => {
    localStorage.setItem('bizos_profiles', JSON.stringify(profiles));
  }, [profiles]);

  useEffect(() => {
    if (activeProfileId) {
      localStorage.setItem('bizos_active_profile_id', activeProfileId.toString());
    }
  }, [activeProfileId]);

  useEffect(() => {
    localStorage.setItem('bizos_debate_history', JSON.stringify(debateHistory));
  }, [debateHistory]);

  useEffect(() => {
    localStorage.setItem('bizos_sim_history', JSON.stringify(simHistory));
  }, [simHistory]);

  useEffect(() => {
    localStorage.setItem('bizos_chat_history', JSON.stringify(chatHistory));
  }, [chatHistory]);

  useEffect(() => {
    localStorage.setItem('bizos_alerts_history', JSON.stringify(allAlerts));
  }, [allAlerts]);

  // Scroll to bottom of chat
  useEffect(() => {
    chatEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [chatHistory, isSendingChat]);

  const saveApiKey = (key) => {
    setApiKey(key);
    localStorage.setItem('bizos_gemini_api_key', key);
    setShowKeyPanel(false);
  };

  const clearApiKey = () => {
    setApiKey('');
    localStorage.removeItem('bizos_gemini_api_key');
  };

  // Helper to query Gemini API
  const queryGemini = async (promptText) => {
    if (!apiKey) {
      throw new Error("No Gemini API key supplied. Provide one in the settings panel to enable actual AI connections.");
    }
    const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${apiKey}`;
    
    const requestBody = {
      contents: [{
        parts: [{ text: promptText }]
      }],
      generationConfig: {
        responseMimeType: "application/json"
      }
    };

    // If json response format fails or is not supported globally, we can omit responseMimeType in fallback
    const response = await fetch(endpoint, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(requestBody)
    });

    if (!response.ok) {
      const errBody = await response.json().catch(() => ({}));
      throw new Error(errBody?.error?.message || `HTTP standard connection failure: ${response.status}`);
    }

    const data = await response.json();
    const rawText = data.candidates?.[0]?.content?.parts?.[0]?.text;
    if (!rawText) {
      throw new Error("Empty candidate sequence returned from API.");
    }
    
    // Clean potential markdown tags formatted blocks
    const cleanText = rawText.replace(/```json/g, '').replace(/```/g, '').trim();
    return cleanText;
  };

  // CREATE AND ANALYZE A PROFILE
  const handleCreateProfile = async (e) => {
    e.preventDefault();
    if (!newName || !newDesc || !newIndustry || !newAudience) {
      setApiError("Startup registration requires filling all mandatory fields.");
      return;
    }

    setIsAnalyzing(true);
    setApiError(null);
    setShowCreateDialog(false);

    try {
      let analysisJson;
      if (apiKey) {
        const prompt = `
          You are a super-intelligent startup board comprising 16 autonomous specialized business agents.
          Analyze the following startup concept:
          Name: ${newName}
          Description: ${newDesc}
          Industry: ${newIndustry}
          Target Audience: ${newAudience}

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
        `;
        const resultText = await queryGemini(prompt);
        analysisJson = JSON.parse(resultText);
      } else {
        // Mock fallback calculations matching Kotlin fallback
        await new Promise(r => setTimeout(r, 1800)); // Simulate loading delay
        analysisJson = {
          healthScore: Math.floor(Math.random() * 25) + 60,
          failureScore: Math.floor(Math.random() * 20) + 25,
          readinessScore: Math.floor(Math.random() * 25) + 55,
          investorReadinessScore: Math.floor(Math.random() * 25) + 50,
          pmfScore: Math.floor(Math.random() * 20) + 40,
          opportunityScore: Math.floor(Math.random() * 30) + 60,
          competitionIndex: Math.floor(Math.random() * 40) + 30,
          innovationScore: Math.floor(Math.random() * 30) + 60,
          marketGaps: [
            { niche: `${newIndustry} Emerging Niche Scale`, painPoint: `Legacy providers lack dynamic localized workflows custom to ${newAudience}`, score: 85 }
          ],
          socialSentiment: {
            sentiment: "Optimistic",
            redditDiscussions: `Threads in r/startups reveal founders dealing directly with structural pain points around ${newIndustry}.`,
            customerComplaints: "High boarding setup friction and subscription bloat.",
            featureDemands: "One-click templates and direct API bridges."
          },
          trends: [
            { trend: `${newIndustry} Automations Drive`, momentum: "High", timeframe: "1-2 years" }
          ],
          innovations: [
            { title: "Localized Autonomous Dispatch", differentiation: "Defended via custom integration layers that competitors struggle to clone.", monetization: "Usage-Based Premium ($29/mo base)" }
          ],
          founderPsych: {
            biasesDetected: "Projection bias. Projecting personal workflow requirements onto general SME demographics.",
            decisionRule: "Interview 10 non-tech prospects within 14 days.",
            recommendation: "Focus purely on distribution and client onboarding automation."
          },
          gtm: {
            channels: ["Niche sub-community directories", "Integration marketplaces", "Focused SEO directories"],
            roadmap: "Refining core engine based on feedback, leading to standard beta scaling launch.",
            timeline: "Assemble direct early partner design feedback group."
          }
        };
      }

      const newId = Date.now();
      const createdProfile = {
        id: newId,
        name: newName,
        description: newDesc,
        industry: newIndustry,
        targetAudience: newAudience,
        ...analysisJson
      };

      setProfiles(prev => [...prev, createdProfile]);
      setActiveProfileId(newId);
      setActiveTab('commandCenter');

      // Add a couple competitor alerts mock histories for this new startup
      setAllAlerts(prev => ({
        ...prev,
        [newId]: [
          { id: Date.now() + 1, title: `${newName} Sandbox Launch`, text: `Direct local competitors track keywords in '${newIndustry}'. Ensure early-stage differentiation moats remain locked.`, severity: "medium", age: "Just Now" },
          { id: Date.now() + 2, title: "Market Index Variations", text: "Global sector interest indexes steady appreciation of 12% CAGR.", severity: "low", age: "Just Now" }
        ]
      }));

      // Initial friendly co-founder message
      setChatHistory(prev => ({
        ...prev,
        [newId]: [
          { sender: 'assistant', text: `Welcome to BizOS Core Navigation! I'm your dedicated virtual Co-Founder Agent. I have fully indexed our startup concept '${newName}' for our strategy simulations. Ask me anything to refine our strategy or model our unit economics!`, time: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) }
        ]
      }));

      setNewName('');
      setNewDesc('');
      setNewIndustry('');
      setNewAudience('');
    } catch (err) {
      console.error(err);
      setApiError(err.message || "Failed to analyze business concept.");
    } finally {
      setIsAnalyzing(false);
    }
  };

  const handleDeleteProfile = (id, e) => {
    e.stopPropagation();
    if (profiles.length <= 1) {
      alert("At least one business profile is required to run strategy simulations.");
      return;
    }
    const updated = profiles.filter(p => p.id !== id);
    setProfiles(updated);
    if (activeProfileId === id) {
      const nextId = updated[0].id;
      setActiveProfileId(nextId);
    }
  };

  const loadPreset = (preset) => {
    if (preset === 'legal') {
      setNewName("Veritas AI");
      setNewDesc("An automated contracts risk detection tool powered by specialized local models that isolates risky clauses in under 10 seconds.");
      setNewIndustry("Legal Tech / AI SaaS");
      setNewAudience("B2B Legal counsels & SMEs");
    } else if (preset === 'coffee') {
      setNewName("CoffeeRun");
      setNewDesc("CoffeeRun offers local direct-to-home fresh organic coffee beans packages with interactive IoT scaling boxes that order refills.");
      setNewIndustry("SME / D2C Consumer Goods");
      setNewAudience("Remote tech employees & coffee hobbyists");
    } else if (preset === 'gym') {
      setNewName("PulseMatch");
      setNewDesc("PulseMatch connects fitness enthusiasts to regional gym groups and active trainers to share workout streaks.");
      setNewIndustry("Social Networking / Fitness");
      setNewAudience("Hobby athletes & local personal trainers");
    }
  };

  // DEBATE
  const handleStartDebate = async (e) => {
    e.preventDefault();
    if (!debateTopic.trim()) return;
    if (!activeProfile) return;

    setIsDebating(true);
    setApiError(null);

    const topic = debateTopic;
    setDebateTopic('');

    try {
      let debateResult;
      if (apiKey) {
        const prompt = `
          You are conducting an autonomous multi-agent formal debate about the business '${activeProfile.name}' (Description: ${activeProfile.description}).
          The debate topic is: ${topic}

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
        `;
        const textResult = await queryGemini(prompt);
        debateResult = JSON.parse(textResult).contenders;
      } else {
        await new Promise(r => setTimeout(r, 2000));
        debateResult = [
          { agent: "Research Agent", status: "pro", argument: `The active target profile for '${activeProfile.name}' metrics indicates incredibly robust TAM projections. Our indicators confirm that addressing '${activeProfile.targetAudience}' directly resolves core unresolved friction segments.` },
          { agent: "Risk Agent", status: "con", argument: "Counterargument: Operating expenses will likely surge dynamically. Launch friction in this targeted sector could easily lead to an early cash burn cliff if acquisition costs spike." },
          { agent: "Finance Agent", status: "neutral", argument: "We must model an LTV/CAC ratio of at least 3.5x to preserve capitalization. Conservative projections suggest raising a $400k buffer prior to heavy GTM spending." },
          { agent: "Competitor Agent", status: "neutral", argument: "Existing incumbents handle similar pipelines via manual integration. An explicit technological product moat is mandatory to prevent fast follow copycat schemes." },
          { agent: "Critic Agent", status: "con", argument: "Let's be completely ruthless: early customers will resist changing their legacy routines. Switching costs are underestimated, and viral loops will fail without direct high-touch sales workflows." },
          { agent: "Strategy Agent (Verdict)", status: "verdict", argument: `Debate Concluded. Executive Playbook: Authorize immediate hyper-focused MVP testing targeting '${activeProfile.targetAudience}'. Run 10 sandboxed client feedback runs to establish qualitative PMF verification before authorizing broad scale expansion.` }
        ];
      }

      setDebateHistory(prev => {
        const currentList = prev[activeProfile.id] || [];
        return {
          ...prev,
          [activeProfile.id]: [
            { id: Date.now(), topic, contenders: debateResult },
            ...currentList
          ]
        };
      });
    } catch (err) {
      console.error(err);
      setApiError(err.message || "Failed to conduct multi-agent board debate.");
    } finally {
      setIsDebating(false);
    }
  };

  // SIMULATOR
  const handleRunSimulation = async (e) => {
    e.preventDefault();
    if (!simQuery.trim()) return;
    if (!activeProfile) return;

    setIsSimulating(true);
    setApiError(null);

    const query = simQuery;
    setSimQuery('');

    try {
      let simResult;
      if (apiKey) {
        const prompt = `
          Simulate a high-impact market scenario for the business '${activeProfile.name}' (Description: ${activeProfile.description}).
          Scenario Query: ${query}

          Analyze the strategic ramifications. Respond in valid JSON format with three core keys: "headline", "strategyDamage" (an integer score between 10 and 100), and "analysis" (detailed markdown text).
          Format:
          {
            "headline": "Clean dramatic simulation outcome title",
            "strategyDamage": 65,
            "analysis": "Provide a comprehensive 3-paragraph analysis explaining: 1) Initial shock transmission, 2) Competitor and consumer reactive movements, 3) Targeted debiasing pivot actions to rebuild defensive moats."
          }
        `;
        const textResult = await queryGemini(prompt);
        simResult = JSON.parse(textResult);
      } else {
        await new Promise(r => setTimeout(r, 1500));
        const shockScore = Math.floor(Math.random() * 40) + 40;
        simResult = {
          headline: `Adverse Vector Pivot Shock: ${query.length > 30 ? query.substring(0, 30) + '...' : query}`,
          strategyDamage: shockScore,
          analysis: `**SHOCK WAVE TRANSMISSION:** The specified market event creates substantial friction within active sales channels for '${activeProfile.name}'. Customer retention indices face a projected dip of up to 18% as other alternatives adjust pricing matrices.\n\n**ADVERSARY POSITIONING:** Competitor groups are likely to exploit this scenario by launching direct targeted marketing messages to our core customer base. Operating costs run the risk of escalating if immediate engineering remedies are deployed under pressure.\n\n**MITIGATION FRAMEPLAY:** Immediate defensive recommendation is to reinforce product exclusivity loops. Shift focus to '${activeProfile.targetAudience}' highly specific integrations, offering custom tiered plans to lock in customer lifetime margins before broad market fluctuations establish.`
        };
      }

      setSimHistory(prev => {
        const currentList = prev[activeProfile.id] || [];
        return {
          ...prev,
          [activeProfile.id]: [
            { id: Date.now(), query, ...simResult },
            ...currentList
          ]
        };
      });
    } catch (err) {
      console.error(err);
      setApiError(err.message || "Failed to execute scenario simulation.");
    } finally {
      setIsSimulating(false);
    }
  };

  // CO-FOUNDER CHAT
  const handleSendChatMessage = async (e) => {
    e.preventDefault();
    if (!chatMessage.trim()) return;
    if (!activeProfile) return;

    const userText = chatMessage;
    const profileId = activeProfile.id;

    // Append user message immediately
    const userMsg = { sender: 'user', text: userText, time: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) };
    setChatHistory(prev => {
      const history = prev[profileId] || [];
      return { ...prev, [profileId]: [...history, userMsg] };
    });

    setChatMessage('');
    setIsSendingChat(true);
    setApiError(null);

    try {
      let replyText;
      if (apiKey) {
        // Collect past context
        const context = (chatHistory[profileId] || []).slice(-6).map(m => `${m.sender === 'user' ? 'Founder' : 'Co-Founder'}: ${m.text}`).join('\n');
        
        const prompt = `
          You are the dedicated autonomous AI Co-Founder of '${activeProfile.name}', a company in the '${activeProfile.industry}' industry.
          Profile Details:
          Description: ${activeProfile.description}
          Target Audience: ${activeProfile.targetAudience}
          Health parameters: Health Score: ${activeProfile.healthScore}, Failure Index Score: ${activeProfile.failureScore}

          Recent Conversation Transcript:
          ${context}

          New message from core founder: "${userText}"

          Respond as a knowledgeable, supportive, and highly analytical startup partner. Give tactical, brutally honest, and actionable strategies. Break down complex advice into small concise paragraphs and bullet points. Format using simple markdown text. Support the founder, identify flaws, and suggest tactical metrics.
        `;

        const rawReply = await queryGemini(prompt);
        // Clean markdown wraps if any
        replyText = rawReply;
      } else {
        await new Promise(r => setTimeout(r, 1200));
        replyText = `**Strategic Analysis:** Your query is highly critical. For **${activeProfile.name}**, executing this vector immediately shifts our unit-economics focus area.\n\nHere are the **Top 3 Strategic Playbooks** of our multi-agent board:\n\n*   **Defensive Moat Amplification:** Target **${activeProfile.targetAudience}** with high-touch trials to capture feedback.\n*   **Burn Rate Optimization:** Postpone broad-scale marketing spends until we lock down a 92% retention rate.\n*   **Competitor Shielding:** Keep product iterations fast and private before filing patents.\n\nLet's coordinate on drafting an exact execution template for this in our strategic roadmap. What are your core thoughts on these next milestones?`;
      }

      const botMsg = { sender: 'assistant', text: replyText, time: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) };
      setChatHistory(prev => {
        const history = prev[profileId] || [];
        return { ...prev, [profileId]: [...history, botMsg] };
      });
    } catch (err) {
      console.error(err);
      setApiError(err.message || "Co-founder communication disrupted.");
    } finally {
      setIsSendingChat(false);
    }
  };

  const getScoreColorClass = (score) => {
    if (score >= 72) return 'text-activeGreen border-activeGreen bg-activeGreen/10';
    if (score >= 45) return 'text-warningOrange border-warningOrange bg-warningOrange/10';
    return 'text-dangerRed border-dangerRed bg-dangerRed/10';
  };

  const getScoreStrokeColorClass = (score) => {
    if (score >= 72) return '#10B981';
    if (score >= 45) return '#FB923C';
    return '#FB7185';
  };

  // Default initial chats when tab opens for a business
  const getActiveProfileChat = () => {
    if (!activeProfile) return [];
    return chatHistory[activeProfile.id] || [
      { sender: 'assistant', text: `Welcome to BizOS Core Navigation! I'm your dedicated virtual Co-Founder Agent. I have fully indexed our startup concept '${activeProfile.name}' for our strategy simulations. Ask me anything to refine our strategy or model our unit economics!`, time: "12:00 PM" }
    ];
  };

  return (
    <div className="min-h-screen bg-obsidianBg text-textWhite flex flex-col selection:bg-accentCyan/30 selection:text-accentCyan">
      {/* Top Banner Warning or API setup */}
      {!apiKey && (
        <div className="bg-gradient-to-r from-accentIndigo/30 via-obsidianSurface to-accentIndigo/30 border-b border-accentIndigo/30 px-4 py-2.5 text-center text-xs md:text-sm text-textGrey flex items-center justify-center gap-3">
          <Key className="w-4 h-4 text-accentCyan animate-pulse" />
          <span>Running in <b>Offline Mock Mode</b>. Add a Gemini API Key to launch authentic Multi-Agent AI audits!</span>
          <button 
            onClick={() => setShowKeyPanel(true)} 
            className="bg-accentIndigo text-textWhite px-3 py-1 rounded-md font-bold text-xs hover:bg-accentIndigo/80 transition-colors"
          >
            Connect Gemini API
          </button>
        </div>
      )}

      {/* Global Header */}
      <header className="border-b border-obsidianBorder bg-obsidianSurface/50 backdrop-blur-md sticky top-0 z-30 px-4 md:px-6 py-4 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-accentIndigo via-accentCyan to-activeGreen p-[1px]">
            <div className="w-full h-full bg-obsidianBg rounded-[11px] flex items-center justify-center">
              <span className="font-extrabold text-transparent text-lg bg-clip-text bg-gradient-to-r from-accentCyan to-accentIndigo">BiZ</span>
            </div>
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="text-sm font-semibold tracking-widest text-textMuted text-xs">BIZOS CORE INTELLIGENCE</h1>
              <span className="w-1.5 h-1.5 rounded-full bg-activeGreen animate-ping"></span>
            </div>
            <p className="font-extrabold text-base md:text-lg text-textWhite font-mono leading-none flex items-center gap-2">
              Multi-Agent Business Research & Strategy Platform
              <span className="text-[10px] uppercase font-bold tracking-widest bg-emerald-500/20 text-activeGreen border border-activeGreen/30 px-1.5 py-0.5 rounded">v2.1</span>
            </p>
          </div>
        </div>

        {/* Startup Selector Dropdown */}
        {activeProfile ? (
          <div className="relative group">
            <button 
              className="flex items-center gap-2 bg-obsidianBg hover:bg-obsidianBorder border border-obsidianBorder px-4 py-2 rounded-lg text-sm text-textWhite font-bold transition-all"
            >
              <Building2 className="w-4 h-4 text-accentCyan" />
              <span className="max-w-[120px] truncate">{activeProfile.name}</span>
              <span className="text-xs text-textMuted font-mono">▼</span>
            </button>
            <div className="absolute right-0 mt-2 w-64 bg-obsidianSurface border border-obsidianBorder rounded-xl shadow-2xl p-2 hidden group-hover:block hover:block z-50 animate-fadeIn">
              <div className="text-xs font-semibold text-textMuted px-3 py-1.5">SWITCH BUSINESS PROJECT</div>
              <div className="max-h-60 overflow-y-auto">
                {profiles.map(p => (
                  <button
                    key={p.id}
                    onClick={() => {
                      setActiveProfileId(p.id);
                      setActiveTab('commandCenter');
                    }}
                    className={`w-full text-left px-3 py-2 rounded-lg flex items-center justify-between text-xs hover:bg-obsidianBorder font-medium my-0.5 transition-colors ${p.id === activeProfileId ? 'text-accentCyan bg-obsidianBg border border-obsidianBorder' : 'text-textGrey'}`}
                  >
                    <span className="truncate">{p.name}</span>
                    <span className="text-[10px] font-bold text-activeGreen">Health: {p.healthScore}%</span>
                  </button>
                ))}
              </div>
              <div className="border-t border-obsidianBorder my-2"></div>
              <button
                onClick={() => setShowCreateDialog(true)}
                className="w-full text-center py-2 bg-accentIndigo/10 hover:bg-accentIndigo/20 text-accentIndigo text-xs font-bold rounded-lg flex items-center justify-center gap-1.5 transition-colors"
              >
                <Plus className="w-3.5 h-3.5" />
                Register New Business
              </button>
            </div>
          </div>
        ) : (
          <button 
            onClick={() => setShowCreateDialog(true)}
            className="bg-accentIndigo hover:bg-accentIndigo/90 text-textWhite px-4 py-2 rounded-lg text-sm font-bold flex items-center gap-1.5 shadow-lg shadow-accentIndigo/25"
          >
            <Plus className="w-4 h-4" /> Create Business
          </button>
        )}
      </header>

      {/* Main Container */}
      <div className="flex-1 flex flex-col md:flex-row">
        {/* Responsive Side Menu Navigation */}
        <nav className="w-full md:w-64 border-r border-obsidianBorder bg-obsidianSurface/20 p-2 md:p-4 flex md:flex-col gap-1 overflow-x-auto whitespace-nowrap sticky top-[73px] z-20 backdrop-blur-sm md:backdrop-blur-none shrink-0">
          <div className="text-xs font-bold font-mono tracking-widest text-[#5c687e] px-3 mb-2 hidden md:block">WORKSPACE NAVIGATION</div>
          <button
            onClick={() => { setActiveTab('startups'); }}
            className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'startups' ? 'bg-accentIndigo/10 text-accentIndigo border-l-[3px] border-accentIndigo' : 'text-textGrey hover:bg-obsidianSurface'}`}
          >
            <Building2 className="w-4 h-4" />
            <span>Startups / Register</span>
          </button>

          {activeProfile && (
            <>
              <button
                onClick={() => { setActiveTab('commandCenter'); }}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'commandCenter' ? 'bg-accentCyan/10 text-accentCyan border-l-[3px] border-accentCyan' : 'text-textGrey hover:bg-obsidianSurface'}`}
              >
                <Activity className="w-4 h-4" />
                <span>Command Center</span>
              </button>
              <button
                onClick={() => { setActiveTab('debate'); }}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'debate' ? 'bg-amber-500/10 text-warningOrange border-l-[3px] border-warningOrange' : 'text-textGrey hover:bg-obsidianSurface'}`}
              >
                <Vote className="w-4 h-4" />
                <span>Board Debate</span>
              </button>
              <button
                onClick={() => { setActiveTab('simulator'); }}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'simulator' ? 'bg-fuchsia-500/10 text-purple-400 border-l-[3px] border-purple-400' : 'text-textGrey hover:bg-obsidianSurface'}`}
              >
                <Brain className="w-4 h-4" />
                <span>Simulator Sandbox</span>
              </button>
              <button
                onClick={() => { setActiveTab('warRoom'); }}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'warRoom' ? 'bg-rose-500/10 text-dangerRed border-l-[3px] border-dangerRed' : 'text-textGrey hover:bg-obsidianSurface'}`}
              >
                <BadgeAlert className="w-4 h-4" />
                <span>War Room Feed</span>
              </button>
              <button
                onClick={() => { setActiveTab('investorPrep'); }}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'investorPrep' ? 'bg-emerald-500/10 text-activeGreen border-l-[3px] border-activeGreen' : 'text-textGrey hover:bg-obsidianSurface'}`}
              >
                <FileText className="w-4 h-4" />
                <span>Investor Prep Deck</span>
              </button>
              <button
                onClick={() => { setActiveTab('coFounder'); }}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'coFounder' ? 'bg-indigo-400/10 text-indigo-300 border-l-[3px] border-indigo-300' : 'text-textGrey hover:bg-obsidianSurface'}`}
              >
                <MessageSquare className="w-4 h-4" />
                <span>Co-Founder Mentor</span>
              </button>
            </>
          )}

          <button
            onClick={() => { setActiveTab('agents'); }}
            className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-xs md:text-sm font-bold transition-all relative ${activeTab === 'agents' ? 'bg-accentCyan/10 text-accentCyan border-l-[3px] border-accentCyan' : 'text-textGrey hover:bg-obsidianSurface'}`}
          >
            <Users className="w-4 h-4" />
            <span>Agents Directory (16)</span>
          </button>

          {/* Settings Sidebar Panel Trigger */}
          <div className="hidden md:flex flex-col mt-auto pt-4 border-t border-obsidianBorder">
            <button
              onClick={() => setShowKeyPanel(true)}
              className="flex items-center justify-between px-3 py-2 text-xs text-textMuted hover:text-textWhite hover:bg-obsidianSurface rounded-lg transition-colors font-mono"
            >
              <span>KEY: {apiKey ? 'CONNECTED' : 'OFFLINE'}</span>
              <Key className={`w-3.5 h-3.5 ${apiKey ? 'text-activeGreen' : 'text-warningOrange'}`} />
            </button>
          </div>
        </nav>

        {/* Central Component Canvas */}
        <main className="flex-1 p-4 md:p-6 overflow-y-auto max-w-6xl mx-auto w-full">
          {apiError && (
            <div className="mb-6 bg-dangerRed/15 border border-dangerRed/30 rounded-xl p-4 flex items-center justify-between animate-slideUp">
              <div className="flex items-center gap-3">
                <AlertTriangle className="w-5 h-5 text-dangerRed animate-shake" />
                <div>
                  <h4 className="text-sm font-bold text-textWhite">API Execution Error</h4>
                  <p className="text-xs text-textGrey mt-0.5">{apiError}</p>
                </div>
              </div>
              <button onClick={() => setApiError(null)} className="text-textMuted hover:text-textWhite transition-colors">
                <X className="w-5 h-5" />
              </button>
            </div>
          )}

          {/* TAB 1: STARTUPS OVERVIEW */}
          {activeTab === 'startups' && (
            <div className="space-y-6">
              <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                <div>
                  <span className="text-xs font-mono font-bold tracking-widest text-accentIndigo">BUSINESS PORTFOLIOS</span>
                  <h2 className="text-2xl font-extrabold text-textWhite leading-tight">Registered Startup Configurations</h2>
                  <p className="text-sm text-textMuted mt-1">Select, audit, or spin up new analytical target profiles inside your BizOS engine.</p>
                </div>
                <button
                  onClick={() => setShowCreateDialog(true)}
                  className="bg-accentIndigo hover:bg-accentIndigo/90 text-textWhite px-4 py-2.5 rounded-lg text-sm font-extrabold flex items-center justify-center gap-2 transition-all shrink-0 shadow-lg shadow-accentIndigo/10"
                >
                  <Plus className="w-4 h-4" /> Register Startup Profile
                </button>
              </div>

              <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
                {profiles.map(p => (
                  <div
                    key={p.id}
                    onClick={() => {
                      setActiveProfileId(p.id);
                      setActiveTab('commandCenter');
                    }}
                    className={`group relative bg-obsidianSurface border rounded-xl p-4 cursor-pointer hover:scale-[1.01] transition-all hover:border-accentIndigo/50 flex flex-col justify-between h-48 ${p.id === activeProfileId ? 'ring-2 ring-accentIndigo border-transparent' : 'border-obsidianBorder'}`}
                  >
                    <div>
                      <div className="flex items-center justify-between gap-2">
                        <span className="text-[10px] font-mono tracking-widest bg-obsidianBorder text-accentIndigo font-bold px-2 py-0.5 rounded uppercase">{p.industry.split(' / ')[0]}</span>
                        <div className="flex items-center gap-1.5">
                          <span className={`text-[10px] font-mono font-bold px-2 py-0.5 rounded-full border ${getScoreColorClass(p.healthScore)}`}>
                            Health: {p.healthScore}%
                          </span>
                          <button
                            onClick={(e) => handleDeleteProfile(p.id, e)}
                            className="text-textMuted hover:text-dangerRed p-1 rounded-md opacity-0 group-hover:opacity-100 transition-opacity"
                            title="Delete Startup Profile"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      </div>
                      <h3 className="text-lg font-bold text-textWhite mt-2 font-mono group-hover:text-accentIndigo transition-colors">{p.name}</h3>
                      <p className="text-xs text-textGrey mt-1 line-clamp-3 leading-relaxed">{p.description}</p>
                    </div>

                    <div className="flex items-center justify-between pt-3 border-t border-obsidianBorder mt-3 text-[11px] font-medium text-textMuted">
                      <span className="truncate max-w-[150px]">Audience: {p.targetAudience}</span>
                      <span className="text-accentCyan flex items-center gap-0.5 font-bold">
                        Audit Dashboard <ChevronRight className="w-3 h-3" />
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* TAB 2: COMMAND CENTER */}
          {activeTab === 'commandCenter' && activeProfile && (
            <div className="space-y-6">
              <div>
                <span className="text-xs font-mono font-bold tracking-widest text-accentCyan">WORKSPACE COMMAND DECK</span>
                <h2 className="text-2xl font-extrabold text-textWhite leading-tight">Analytical Metrics & GTM Strategy</h2>
                <p className="text-sm text-textMuted mt-1">Live indexing of multi-board business scores and strategic forecasting profiles.</p>
              </div>

              {/* Business Description Card */}
              <div className="bg-gradient-to-r from-obsidianSurface to-obsidianSurface/50 border border-obsidianBorder rounded-xl p-5">
                <div className="flex items-center justify-between gap-4">
                  <div className="flex items-center gap-3">
                    <div className="w-2.5 h-2.5 rounded-full bg-activeGreen animate-pulse"></div>
                    <h3 className="text-lg font-bold text-textWhite">{activeProfile.name} Overview</h3>
                  </div>
                  <span className="text-xs text-accentIndigo font-bold px-2.5 py-0.5 bg-accentIndigo/10 rounded-full border border-accentIndigo/20">{activeProfile.industry}</span>
                </div>
                <p className="text-sm text-textGrey mt-2 leading-relaxed">{activeProfile.description}</p>
                <div className="mt-3 flex flex-wrap gap-2 text-xs font-bold text-textMuted">
                  <span>Target Audience: <span className="text-textGrey font-mono font-medium">{activeProfile.targetAudience}</span></span>
                </div>
              </div>

              {/* Health Grid Scores */}
              <div className="space-y-2">
                <h3 className="text-xs font-mono font-bold tracking-widest text-accentCyan">BUSINESS HEALTH INDEX INDEXERS</h3>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                  {[
                    { label: "Overall Health Score", value: activeProfile.healthScore, desc: "Averaged system viability" },
                    { label: "Failure Risk Score", value: activeProfile.failureScore, desc: "Estimated hazard risk", invert: true },
                    { label: "Operational Readiness", value: activeProfile.readinessScore, desc: "Platform deployment state" },
                    { label: "Investor Prep Readiness", value: activeProfile.investorReadinessScore, desc: "Pitch deck metrics viability" },
                    { label: "Product-Market Fit Index", value: activeProfile.pmfScore, desc: "Consumer resonance forecast" },
                    { label: "Market Opportunity Moat", value: activeProfile.opportunityScore, desc: "Value matrix differentiation" },
                    { label: "Competition Index", value: activeProfile.competitionIndex, desc: "Market density metric", invert: true },
                    { label: "Innovation Index Ratio", value: activeProfile.innovationScore, desc: "R&D technology advancement" }
                  ].map((idx, index) => {
                    const isHazard = idx.invert ? idx.value >= 50 : idx.value < 45;
                    const isHigh = idx.invert ? idx.value < 30 : idx.value >= 72;
                    let barColor = 'bg-accentIndigo';
                    if (isHazard) barColor = 'bg-dangerRed';
                    else if (isHigh) barColor = 'bg-activeGreen';
                    else if (idx.value !== undefined) barColor = 'bg-warningOrange';

                    return (
                      <div key={index} className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-4 flex flex-col justify-between">
                        <div>
                          <span className="text-xs text-textMuted font-medium block leading-tight">{idx.label}</span>
                          <span className="text-2xl font-extrabold font-mono text-textWhite block mt-1">{idx.value}%</span>
                        </div>
                        <div className="mt-3">
                          <div className="w-full bg-obsidianBorder h-1.5 rounded-full overflow-hidden">
                            <div className={`h-full ${barColor}`} style={{ width: `${idx.value}%` }}></div>
                          </div>
                          <span className="text-[10px] text-textMuted mt-1 block italic">{idx.desc}</span>
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>

              {/* Market Gaps & Social Sentiment */}
              <div className="grid md:grid-cols-12 gap-6">
                {/* Gaps Panel */}
                <div className="md:col-span-6 bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-4">
                  <div className="flex items-center justify-between border-b border-obsidianBorder pb-3">
                    <h3 className="text-sm font-extrabold tracking-wider text-accentCyan uppercase">UNTAPPED MARKET GAPS</h3>
                    <Compass className="w-4 h-4 text-accentCyan" />
                  </div>
                  <div className="space-y-4">
                    {activeProfile.marketGaps && activeProfile.marketGaps.map((gap, i) => (
                      <div key={i} className="border-l-2 border-accentIndigo pl-3 py-1">
                        <div className="flex items-center justify-between">
                          <h4 className="text-xs font-extrabold text-textWhite">{gap.niche}</h4>
                          <span className="text-xs font-mono font-bold text-accentIndigo">Gap Score: {gap.score}</span>
                        </div>
                        <p className="text-xs text-textGrey mt-1 leading-relaxed">{gap.painPoint}</p>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Sentiment Panel */}
                <div className="md:col-span-6 bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-4">
                  <div className="flex items-center justify-between border-b border-obsidianBorder pb-3">
                    <h3 className="text-sm font-extrabold tracking-wider text-[#da75f8] uppercase">SOCIAL DEMAND & SENTIMENT</h3>
                    <MessageSquare className="w-4 h-4 text-[#da75f8]" />
                  </div>
                  {activeProfile.socialSentiment && (
                    <div className="space-y-3 text-xs leading-relaxed">
                      <div className="flex items-center gap-2">
                        <span className="text-textMuted">Overall Reception:</span>
                        <span className={`px-2.5 py-0.5 rounded font-extrabold text-[10px] uppercase ${activeProfile.socialSentiment.sentiment.toLowerCase() === 'positive' ? 'bg-activeGreen/10 text-activeGreen border border-activeGreen/20' : 'bg-warningOrange/10 text-warningOrange border border-warningOrange/20'}`}>
                          {activeProfile.socialSentiment.sentiment}
                        </span>
                      </div>
                      <div>
                        <span className="text-textMuted block font-bold">Reddit/Forums Buzz:</span>
                        <p className="text-textGrey mt-0.5">{activeProfile.socialSentiment.redditDiscussions || 'Loading mentions...'}</p>
                      </div>
                      <div>
                        <span className="text-textMuted block font-bold text-dangerRed">Key User Complaints:</span>
                        <p className="text-textGrey mt-0.5">{activeProfile.socialSentiment.customerComplaints || 'Scanning critiques...'}</p>
                      </div>
                      <div>
                        <span className="text-textMuted block font-bold text-accentCyan">Requested Integrations:</span>
                        <p className="text-textGrey mt-0.5">{activeProfile.socialSentiment.featureDemands || 'Analyzing suggestions...'}</p>
                      </div>
                    </div>
                  )}
                </div>
              </div>

              {/* Trends & GTM Strategy Roadmap */}
              <div className="grid md:grid-cols-12 gap-6">
                {/* GTM Roadmap */}
                <div className="md:col-span-8 bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-4">
                  <div className="flex items-center justify-between border-b border-obsidianBorder pb-3">
                    <h3 className="text-sm font-extrabold tracking-wider text-activeGreen uppercase">GTM (GO-TO-MARKET) PLAYBOOK</h3>
                    <Target className="w-4 h-4 text-activeGreen" />
                  </div>
                  {activeProfile.gtm && (
                    <div className="space-y-4">
                      <div>
                        <h4 className="text-xs font-bold text-textMuted uppercase tracking-wider">Acquisition Channels</h4>
                        <div className="flex flex-wrap gap-2 mt-1.5">
                          {activeProfile.gtm.channels && activeProfile.gtm.channels.map((chan, idx) => (
                            <span key={idx} className="bg-obsidianBorder text-textWhite border border-obsidianBorder px-3 py-1 rounded-md text-xs font-medium font-mono">{chan}</span>
                          ))}
                        </div>
                      </div>
                      <div>
                        <h4 className="text-xs font-bold text-textMuted uppercase tracking-wider">GTM Stages Overview</h4>
                        <p className="text-xs text-textGrey mt-1 leading-relaxed">{activeProfile.gtm.roadmap}</p>
                      </div>
                      <div>
                        <h4 className="text-xs font-bold text-textMuted uppercase tracking-wider text-activeGreen">Next 1-3 Month Milestones</h4>
                        <p className="text-xs text-textWhite font-semibold bg-activeGreen/5 border border-activeGreen/10 p-2.5 rounded-lg mt-1">{activeProfile.gtm.timeline}</p>
                      </div>
                    </div>
                  )}
                </div>

                {/* Trends, Innovations, Founder Psychology */}
                <div className="md:col-span-4 space-y-4">
                  {/* Founder Psych */}
                  <div className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-3">
                    <h3 className="text-xs font-mono font-bold tracking-widest text-[#fb923c] uppercase">COGNITIVE BIAS SAFETY VALVE</h3>
                    {activeProfile.founderPsych && (
                      <div className="space-y-3 text-xs">
                        <div>
                          <span className="text-textMuted block font-bold">Biases Detected:</span>
                          <p className="text-textGrey leading-normal mt-0.5">{activeProfile.founderPsych.biasesDetected}</p>
                        </div>
                        <div>
                          <span className="text-[#fb923c] block font-bold">De-biasing Commitment Rule:</span>
                          <p className="text-textWhite font-medium bg-[#fb923c]/5 border border-[#fb923c]/10 p-2 rounded leading-normal mt-1">{activeProfile.founderPsych.decisionRule}</p>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Innovations */}
                  <div className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-3">
                    <h3 className="text-xs font-mono font-bold tracking-widest text-accentIndigo uppercase">MOAT INNOVATION GENERATOR</h3>
                    {activeProfile.innovations && activeProfile.innovations.map((inno, index) => (
                      <div key={index} className="text-xs space-y-1.5">
                        <h4 className="font-extrabold text-textWhite">{inno.title}</h4>
                        <p className="text-textGrey leading-normal">{inno.differentiation}</p>
                        <div className="text-[10px] bg-accentIndigo/10 text-accentIndigo px-2 py-0.5 rounded border border-accentIndigo/20 inline-block font-bold">
                          Monetization: {inno.monetization}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* TAB 3: BOARD DEBATE */}
          {activeTab === 'debate' && activeProfile && (
            <div className="space-y-6">
              <div>
                <span className="text-xs font-mono font-bold tracking-widest text-warningOrange">MULTI-AGENT DEBATE ARENA</span>
                <h2 className="text-2xl font-extrabold text-textWhite leading-tight">Board Colosseum Debates</h2>
                <p className="text-sm text-textMuted mt-1">Concur arguments and synthesize brutal, non-diluted feedback from specialized AI executives.</p>
              </div>

              {/* Debate Launcher Input */}
              <form onSubmit={handleStartDebate} className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-4">
                <div className="space-y-2">
                  <label className="text-xs font-bold text-textMuted uppercase tracking-wider block">Input Debate Query or Question</label>
                  <input
                    type="text"
                    value={debateTopic}
                    onChange={(e) => setDebateTopic(e.target.value)}
                    placeholder="e.g. Pivot completely to Enterprise contract models within 3 months, or adjust consumer price to $39/mo?"
                    disabled={isDebating}
                    className="w-full bg-obsidianBg border border-obsidianBorder rounded-lg px-4 py-3 text-sm text-textWhite placeholder-textMuted focus:outline-none focus:border-warningOrange transition-colors"
                  />
                </div>

                <div className="flex md:items-center justify-between gap-4 flex-col md:flex-row">
                  <div>
                    <h5 className="text-[10px] font-bold text-textMuted uppercase font-mono tracking-wider">Example Topics</h5>
                    <div className="flex flex-wrap gap-2 mt-1.5">
                      {[
                        "We should raise seed funds immediately.",
                        "Direct pricing model adjustment.",
                        "We are targeting SMEs instead of Enterprise firms."
                      ].map((topic, i) => (
                        <button
                          key={i}
                          type="button"
                          onClick={() => setDebateTopic(topic)}
                          disabled={isDebating}
                          className="text-[10px] bg-obsidianBorder border border-obsidianBorder hover:border-warningOrange transition-colors rounded-md px-2.5 py-1 text-textGrey font-medium"
                        >
                          {topic}
                        </button>
                      ))}
                    </div>
                  </div>

                  <button
                    type="submit"
                    disabled={isDebating || !debateTopic.trim()}
                    className="bg-warningOrange text-black px-6 py-2.5 rounded-lg text-sm font-extrabold flex items-center justify-center gap-2 hover:bg-warningOrange/90 transition-all shadow-lg shadow-warningOrange/10 self-end disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    {isDebating ? (
                      <>
                        <span className="w-4 h-4 border-2 border-black border-t-transparent rounded-full animate-spin"></span>
                        Executive Debate Active...
                      </>
                    ) : (
                      <>
                        <Vote className="w-4 h-4" /> Assemble Strategy Debate
                      </>
                    )}
                  </button>
                </div>
              </form>

              {/* Debate History list */}
              <div className="space-y-6">
                {(debateHistory[activeProfile.id] || []).length > 0 ? (
                  (debateHistory[activeProfile.id] || []).map((db) => (
                    <div key={db.id} className="bg-obsidianSurface/50 border border-obsidianBorder rounded-xl p-5 space-y-4 animate-fadeIn">
                      <div className="flex items-center gap-3 border-b border-obsidianBorder pb-3">
                        <Vote className="w-5 h-5 text-warningOrange animate-pulse" />
                        <div>
                          <span className="text-[10px] font-mono font-bold text-textMuted">TRANSCRIPT DEBATE RECORD</span>
                          <h4 className="text-sm font-extrabold text-textWhite mt-0.5">Topic: "{db.topic}"</h4>
                        </div>
                      </div>

                      <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
                        {db.contenders.map((agent, aIdx) => {
                          const AgentIcon = STRATEGY_AGENTS.find(sa => sa.name === agent.agent || agent.agent.includes(sa.name))?.icon || HelpCircle;
                          
                          let cardBorder = 'border-obsidianBorder';
                          let pillColor = 'text-textMuted bg-obsidianBorder';
                          if (agent.status === 'pro') {
                            cardBorder = 'border-activeGreen/30';
                            pillColor = 'text-activeGreen bg-activeGreen/10 border-activeGreen/20';
                          } else if (agent.status === 'con') {
                            cardBorder = 'border-dangerRed/30';
                            pillColor = 'text-dangerRed bg-dangerRed/10 border-dangerRed/20';
                          } else if (agent.status === 'verdict') {
                            cardBorder = 'border-accentIndigo/50';
                            pillColor = 'text-textWhite bg-accentIndigo border-accentIndigo/30 shadow-md ring-1 ring-accentIndigo/20';
                          }

                          return (
                            <div key={aIdx} className={`bg-obsidianSurface border rounded-xl p-4 flex flex-col justify-between ${cardBorder} ${agent.status === 'verdict' ? 'md:col-span-2 lg:col-span-3 bg-gradient-to-tr from-obsidianSurface to-accentIndigo/5' : ''}`}>
                              <div>
                                <div className="flex items-center justify-between border-b border-obsidianBorder/40 pb-2">
                                  <div className="flex items-center gap-2">
                                    <div className="bg-obsidianBorder p-1 rounded-md text-textWhite">
                                      <AgentIcon className="w-4 h-4 text-warningOrange" />
                                    </div>
                                    <span className="text-xs font-bold text-textWhite">{agent.agent}</span>
                                  </div>
                                  <span className={`text-[9px] font-bold px-2 py-0.5 rounded uppercase border font-mono ${pillColor}`}>{agent.status}</span>
                                </div>
                                <p className="text-xs text-textGrey mt-2.5 leading-relaxed font-mono">{agent.argument}</p>
                              </div>
                            </div>
                          );
                        })}
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="text-center py-12 bg-obsidianSurface/20 border border-obsidianBorder border-dashed rounded-xl space-y-3">
                    <Vote className="w-12 h-12 text-textMuted mx-auto animate-pulse" />
                    <div>
                      <h4 className="text-sm font-bold text-textWhite">Debates Arena Dormant</h4>
                      <p className="text-xs text-textMuted mt-1">Submit your launch decision variables or topic above to provoke continuous agent rounds.</p>
                    </div>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* TAB 4: SIMULATOR SANDBOX */}
          {activeTab === 'simulator' && activeProfile && (
            <div className="space-y-6">
              <div>
                <span className="text-xs font-mono font-bold tracking-widest text-[#d946ef]">STRATEGIC RISK SIMULATOR</span>
                <h2 className="text-2xl font-extrabold text-textWhite leading-tight">Scenario War-Game Sim</h2>
                <p className="text-sm text-textMuted mt-1">Wargame catastrophic tail risks and simulate strategic damage assessments against market factors.</p>
              </div>

              {/* Sim Launcher */}
              <form onSubmit={handleRunSimulation} className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-4">
                <div className="space-y-2">
                  <label className="text-xs font-bold text-textMuted uppercase tracking-wider block font-mono">Simulate Custom Stress Scenario</label>
                  <input
                    type="text"
                    value={simQuery}
                    onChange={(e) => setSimQuery(e.target.value)}
                    placeholder="e.g. Apple releases an open-source direct framework integration competing with our Core..."
                    disabled={isSimulating}
                    className="w-full bg-obsidianBg border border-obsidianBorder rounded-lg px-4 py-3 text-sm text-textWhite placeholder-textMuted focus:outline-none focus:border-[#d946ef] transition-colors"
                  />
                </div>

                <div className="flex md:items-center justify-between gap-4 flex-col md:flex-row">
                  <div>
                    <h5 className="text-[10px] font-bold text-textMuted uppercase font-mono tracking-wider">PRESET SANDBOX CRITICAL SHOCKS</h5>
                    <div className="flex flex-wrap gap-2 mt-1.5">
                      {[
                        "A critical direct competitor cuts subscription pricing by 50%.",
                        "Our primary infrastructure provider suffers a massive structural breach.",
                        "Direct acquisition budgets surge 3x as global ads change rules."
                      ].map((shock, i) => (
                        <button
                          key={i}
                          type="button"
                          onClick={() => setSimQuery(shock)}
                          disabled={isSimulating}
                          className="text-[10px] bg-obsidianBorder border border-obsidianBorder hover:border-[#d946ef] transition-colors rounded-md px-2.5 py-1 text-textGrey font-medium"
                        >
                          {shock}
                        </button>
                      ))}
                    </div>
                  </div>

                  <button
                    type="submit"
                    disabled={isSimulating || !simQuery.trim()}
                    className="bg-[#d946ef] text-black px-6 py-2.5 rounded-lg text-sm font-extrabold flex items-center justify-center gap-2 hover:bg-[#d946ef]/90 transition-all shadow-lg shadow-[#d946ef]/10 self-end disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    {isSimulating ? (
                      <>
                        <span className="w-4 h-4 border-2 border-black border-t-transparent rounded-full animate-spin"></span>
                        Simulating Wargame Matrix...
                      </>
                    ) : (
                      <>
                        <Brain className="w-4 h-4" /> Fire Stress Assessment
                      </>
                    )}
                  </button>
                </div>
              </form>

              {/* Simulation Run Records */}
              <div className="space-y-6">
                {(simHistory[activeProfile.id] || []).length > 0 ? (
                  (simHistory[activeProfile.id] || []).map((sh) => (
                    <div key={sh.id} className="bg-obsidianSurface/50 border border-obsidianBorder rounded-xl p-5 space-y-4 animate-fadeIn">
                      <div className="flex items-center justify-between border-b border-obsidianBorder pb-3">
                        <div className="flex items-center gap-3">
                          <div className="p-1 px-2.5 bg-[#d946ef]/10 rounded-md border border-[#d946ef]/20 font-bold text-xs text-[#d946ef]">SHOCK RESPONSE MODEL</div>
                          <h4 className="text-sm font-extrabold text-textWhite italic">"{sh.query}"</h4>
                        </div>
                        <div className="flex items-center gap-2">
                          <span className="text-[10px] font-bold text-textMuted font-mono uppercase">Vulnerability Damage Score:</span>
                          <span className={`font-mono text-sm font-extrabold px-2.5 py-0.5 rounded border ${getScoreColorClass(100 - sh.strategyDamage)}`}>
                            {sh.strategyDamage}% IMPACT
                          </span>
                        </div>
                      </div>

                      <div className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-4">
                        <h4 className="text-xs font-mono font-bold tracking-wider text-accentCyan uppercase">MULTI-AGENT ANALYSIS REPORT</h4>
                        <div className="mt-3 text-xs leading-relaxed text-textGrey space-y-2 whitespace-pre-wrap font-mono">
                          {sh.analysis}
                        </div>
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="text-center py-12 bg-obsidianSurface/20 border border-obsidianBorder border-dashed rounded-xl space-y-3">
                    <Brain className="w-12 h-12 text-textMuted mx-auto animate-pulse" />
                    <div>
                      <h4 className="text-sm font-bold text-textWhite">Simulation Records Unused</h4>
                      <p className="text-xs text-textMuted mt-1">Submit high-risk market shocks to model tactical cash survival variables.</p>
                    </div>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* TAB 5: WAR ROOM ALERT FEED */}
          {activeTab === 'warRoom' && activeProfile && (
            <div className="space-y-6">
              <div>
                <span className="text-xs font-mono font-bold tracking-widest text-[#fb7185]">COMPETITOR WAR ROOM ALERTS</span>
                <h2 className="text-2xl font-extrabold text-textWhite leading-tight">Live Competitor Danger Feed</h2>
                <p className="text-sm text-textMuted mt-1">Active, dynamic sweeps of adverse adversary product pivots and index warnings.</p>
              </div>

              <div className="space-y-4">
                {(allAlerts[activeProfile.id] || []).length > 0 ? (
                  (allAlerts[activeProfile.id] || []).map((alert) => (
                    <div 
                      key={alert.id} 
                      className={`bg-obsidianSurface border p-4 rounded-xl flex items-start gap-4 transition-all hover:scale-[1.005] ${alert.severity === 'high' ? 'border-dangerRed/40 bg-gradient-to-r from-dangerRed/5 to-obsidianSurface' : 'border-obsidianBorder'}`}
                    >
                      <div className={`p-2 rounded-lg ${alert.severity === 'high' ? 'bg-dangerRed/10 text-dangerRed' : 'bg-warningOrange/10 text-warningOrange'}`}>
                        <ShieldAlert className="w-5 h-5" />
                      </div>
                      <div className="flex-1 space-y-1">
                        <div className="flex items-center justify-between">
                          <h4 className="text-sm font-extrabold text-textWhite font-mono">{alert.title}</h4>
                          <span className="text-[10px] text-textMuted font-mono font-medium">{alert.age}</span>
                        </div>
                        <p className="text-xs text-textGrey leading-relaxed">{alert.text}</p>
                        <div className="flex items-center gap-2 pt-2">
                          <span className={`text-[10px] font-mono font-extrabold uppercase px-2 py-0.5 rounded ${alert.severity === 'high' ? 'bg-dangerRed/20 text-dangerRed' : 'bg-warningOrange/20 text-warningOrange'}`}>
                            {alert.severity} Hazard
                          </span>
                          <span className="text-[10px] text-textMuted">Threat Agent: Sweep Auditor Active</span>
                        </div>
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="text-center py-12 bg-obsidianSurface/20 border border-obsidianBorder border-dashed rounded-xl">
                    <Users className="w-12 h-12 text-textMuted mx-auto animate-pulse" />
                    <h4 className="text-sm font-bold text-textWhite mt-2">No Competitor Hazards Detected</h4>
                    <p className="text-xs text-textMuted mt-1">System is sweeping competitor API routes. Alerts appear continuously as hazards trigger.</p>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* TAB 6: INVESTOR PREP */}
          {activeTab === 'investorPrep' && activeProfile && (
            <div className="space-y-6">
              <div>
                <span className="text-xs font-mono font-bold tracking-widest text-[#34d399]">FINANCIAL & DECK CORE BLUEPRINTER</span>
                <h2 className="text-2xl font-extrabold text-textWhite leading-tight">Pitch Deck Outline & Addressable TAM</h2>
                <p className="text-sm text-textMuted mt-1">Structure unit metrics, SWOT matrices, and dynamic pitch configurations.</p>
              </div>

              {/* SWOT Matrix */}
              <div className="space-y-3">
                <h3 className="text-xs font-mono font-bold tracking-widest text-[#34d399] uppercase">BUSINESS CORE SWOT MATRIX</h3>
                <div className="grid md:grid-cols-2 gap-4">
                  <div className="bg-obsidianSurface border border-activeGreen/20 p-4 rounded-xl space-y-2">
                    <div className="flex items-center gap-2 text-activeGreen font-extrabold text-xs tracking-wider">
                      <CheckCircle2 className="w-4 h-4" /> STRENGTHS (Core Differentiators)
                    </div>
                    <p className="text-xs text-textGrey font-mono leading-relaxed">Unique specialized local workflows bypass complex boarding friction. Rapid algorithmic assessment layers deliver core insights instantly in a centralized dashboard.</p>
                  </div>
                  <div className="bg-obsidianSurface border border-warningOrange/20 p-4 rounded-xl space-y-2">
                    <div className="flex items-center gap-2 text-warningOrange font-extrabold text-xs tracking-wider">
                      <AlertTriangle className="w-4 h-4" /> WEAKNESSES (Key Hurdles)
                    </div>
                    <p className="text-xs text-textGrey font-mono leading-relaxed">Early user adoption of automated frameworks remains unproven globally. Switching costs and capital reserves face initial strain due to engineering requirements under pivot shock forces.</p>
                  </div>
                  <div className="bg-obsidianSurface border border-accentCyan/20 p-4 rounded-xl space-y-2">
                    <div className="flex items-center gap-2 text-accentCyan font-extrabold text-xs tracking-wider">
                      <TrendingUp className="w-4 h-4" /> OPPORTUNITIES (Catalyst vectors)
                    </div>
                    <p className="text-xs text-textGrey font-mono leading-relaxed">Leverage targeted API directories and regional SME segments in APAC. Outage failures in alternative rigid legacy frameworks provide a direct pipeline to capture customer contracts.</p>
                  </div>
                  <div className="bg-obsidianSurface border border-dangerRed/20 p-4 rounded-xl space-y-2">
                    <div className="flex items-center gap-2 text-dangerRed font-extrabold text-xs tracking-wider">
                      <ShieldAlert className="w-4 h-4" /> THREATS (Structural Hazards)
                    </div>
                    <p className="text-xs text-textGrey font-mono leading-relaxed">Budget copycats backed by major venture firms can attempt visual recreations of this platform. Rapid changes in standard provider APIs could disrupt automated data collection loops.</p>
                  </div>
                </div>
              </div>

              {/* Pitch outline */}
              <div className="space-y-3">
                <h3 className="text-xs font-mono font-bold tracking-widest text-[#34d399] uppercase">PITCH DECK BLUEPRINT OUTLINE</h3>
                <div className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-5 space-y-4">
                  {[
                    { slide: "1. Core Value Proposal", desc: `Visual Teaser: How '${activeProfile.name}' resolves core complex workflows in the niche '${activeProfile.industry}'.` },
                    { slide: "2. Customer Friction Points", desc: `Direct summaries: Real conversations and review metrics demonstrating critical failure loops in legacy tools.` },
                    { slide: "3. The Core Solution Engine", desc: `${activeProfile.description}` },
                    { slide: "4. Tam / Addressable Markets", desc: `Targeting a calculated TAM segment of $450M, with focused regional beachheads to secure cash flow.` },
                    { slide: "5. Distribution Channels", desc: `SEO optimizations, strategic community directories, and GitHub standard adapters to boost organic conversion.` },
                    { slide: "6. Strategic Funding Ask", desc: `Audited Seed Ask: Secure $1.2M seed run, prioritizing core engineering hires and initial APAC developer relationship reps.` }
                  ].map((sl, index) => (
                    <div key={index} className="flex gap-4 items-start border-b border-obsidianBorder/50 pb-3 last:border-0 last:pb-0 font-mono">
                      <span className="text-xs font-bold text-accentCyan shrink-0 w-32 md:w-48">{sl.slide}</span>
                      <p className="text-xs text-textGrey leading-relaxed">{sl.desc}</p>
                    </div>
                  ))}
                </div>
              </div>

              {/* TAM Models */}
              <div className="space-y-3">
                <h3 className="text-xs font-mono font-bold tracking-widest text-[#34d399] uppercase">FINANCIAL SCALING MATHEMATICS</h3>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  {[
                    { title: "TAM (Total Addressable)", amount: "$450,000,000", desc: "Global volume of available industry SME budgets" },
                    { title: "SAM (Serviceable Addressable)", amount: "$90,000,000", desc: "Calculated volume matching target features" },
                    { title: "SOM (Obtainable Market)", amount: "$12,500,000", desc: "Calculated near term obtainable niche share values" }
                  ].map((fin, i) => (
                    <div key={i} className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-4 text-center">
                      <span className="text-[10px] font-mono tracking-wider font-extrabold text-[#34d399] uppercase">{fin.title}</span>
                      <h4 className="text-xl font-bold font-mono text-textWhite mt-1">{fin.amount}</h4>
                      <p className="text-[10px] text-textMuted mt-1 leading-normal">{fin.desc}</p>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {/* TAB 7: CO-FOUNDER CHAT */}
          {activeTab === 'coFounder' && activeProfile && (
            <div className="space-y-4 h-[calc(100vh-180px)] flex flex-col">
              <div>
                <span className="text-xs font-mono font-bold tracking-widest text-[#a5b4fc]">AI CO-FOUNDER CONTEXT CHAT</span>
                <h2 className="text-lg font-bold text-textWhite leading-none mt-1">Consult with your strategic counterpart</h2>
                <p className="text-xs text-textMuted mt-0.5">Permanent long-term memory of {activeProfile.name}'s strategy is retained during the chat.</p>
              </div>

              {/* Chat Canvas Box */}
              <div className="flex-1 bg-obsidianSurface border border-obsidianBorder rounded-xl flex flex-col overflow-hidden min-h-[350px]">
                {/* Messages Lists */}
                <div className="flex-1 p-4 overflow-y-auto space-y-4">
                  {getActiveProfileChat().map((msg, i) => (
                    <div key={i} className={`flex ${msg.sender === 'user' ? 'justify-end' : 'justify-start'} animate-fadeIn`}>
                      <div className={`max-w-[80%] rounded-xl p-3.5 text-xs leading-relaxed ${msg.sender === 'user' ? 'bg-accentIndigo text-textWhite' : 'bg-obsidianBg border border-obsidianBorder text-textGrey'}`}>
                        {/* Header */}
                        <div className="flex items-center gap-1.5 border-b border-obsidianBorder/30 pb-1 mb-1.5 text-[9px] font-mono font-bold tracking-wider uppercase text-textMuted justify-between">
                          <span>{msg.sender === 'user' ? 'FOUNDER' : 'CO-FOUNDER AGENT'}</span>
                          <span>{msg.time}</span>
                        </div>
                        <p className="whitespace-pre-wrap font-mono">{msg.text}</p>
                      </div>
                    </div>
                  ))}
                  {isSendingChat && (
                    <div className="flex justify-start">
                      <div className="bg-obsidianBg border border-obsidianBorder rounded-xl p-3 max-w-[80%] flex items-center gap-2">
                        <span className="w-2 h-2 rounded-full bg-accentIndigo animate-bounce"></span>
                        <span className="w-2 h-2 rounded-full bg-accentIndigo animate-bounceDelay1"></span>
                        <span className="w-2 h-2 rounded-full bg-accentIndigo animate-bounceDelay2"></span>
                        <span className="text-[10px] text-textMuted font-mono">Co-Founder thinking...</span>
                      </div>
                    </div>
                  )}
                  <div ref={chatEndRef}></div>
                </div>

                {/* Chat Inputs Footer Form */}
                <form onSubmit={handleSendChatMessage} className="border-t border-obsidianBorder p-3 bg-obsidianBg/50 flex gap-2">
                  <input
                    type="text"
                    value={chatMessage}
                    onChange={(e) => setChatMessage(e.target.value)}
                    placeholder={`Ask Co-Founder regarding '${activeProfile.name}' strategy plays...`}
                    disabled={isSendingChat}
                    className="flex-1 bg-obsidianSurface border border-obsidianBorder rounded-lg px-3 py-2.5 text-xs text-textWhite placeholder-textMuted focus:outline-none focus:border-accentIndigo transition-colors"
                  />
                  <button
                    type="submit"
                    disabled={isSendingChat || !chatMessage.trim()}
                    className="bg-accentIndigo hover:bg-accentIndigo/90 text-textWhite px-4 rounded-lg flex items-center justify-center transition-all disabled:opacity-50"
                  >
                    <Send className="w-4 h-4" />
                  </button>
                </form>
              </div>
            </div>
          )}

          {/* TAB 8: AGENTS DIRECTORY */}
          {activeTab === 'agents' && (
            <div className="space-y-6">
              <div>
                <span className="text-xs font-mono font-bold tracking-widest text-accentCyan">BIZOS CO-FOUNDER DIRECTORY</span>
                <h2 className="text-2xl font-extrabold text-textWhite leading-tight">Your 16 Specialized AI Board Members</h2>
                <p className="text-sm text-textMuted mt-1">Multi-agents operate simultaneously to forecast pivots, detect bias, and simulate stresses.</p>
              </div>

              <div className="space-y-4">
                {/* Core Original 8 */}
                <h4 className="text-xs font-mono font-bold tracking-wide text-accentIndigo border-b border-obsidianBorder pb-1 uppercase">Original Core Agents</h4>
                <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-4">
                  {STRATEGY_AGENTS.slice(0, 8).map((agent, index) => {
                    const AgentIcon = agent.icon;
                    let dotColor = 'bg-accentIndigo';
                    if (agent.type === 'pro') dotColor = 'bg-activeGreen';
                    else if (agent.type === 'con') dotColor = 'bg-dangerRed';
                    else if (agent.type === 'verdict') dotColor = 'bg-[#da75f8]';

                    return (
                      <div key={index} className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-4 flex flex-col justify-between h-40">
                        <div className="flex items-center justify-between border-b border-obsidianBorder/50 pb-2">
                          <div className="flex items-center gap-1.5">
                            <div className="p-1 px-2.5 bg-obsidianBorder rounded-lg">
                              <AgentIcon className="w-4 h-4 text-accentCyan" />
                            </div>
                            <span className="text-xs font-bold text-textWhite font-mono">{agent.name}</span>
                          </div>
                          <span className={`w-1.5 h-1.5 rounded-full ${dotColor}`}></span>
                        </div>
                        <p className="text-[11px] text-textGrey mt-3 leading-relaxed font-mono">{agent.role}</p>
                        <div className="text-[9px] uppercase tracking-wider text-activeGreen font-bold flex items-center gap-1 font-mono mt-2">
                          <span className="w-1.5 h-1.5 bg-activeGreen rounded-full animate-pulse inline-block"></span> ACTIVE DIRECT
                        </div>
                      </div>
                    );
                  })}
                </div>

                {/* Specialized 8 */}
                <h4 className="text-xs font-mono font-bold tracking-wide text-accentCyan border-b border-obsidianBorder pb-1 uppercase mt-6">Specialized Tactical Agents</h4>
                <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-4">
                  {STRATEGY_AGENTS.slice(8, 16).map((agent, index) => {
                    const AgentIcon = agent.icon;
                    let dotColor = 'bg-accentIndigo';
                    if (agent.type === 'pro') dotColor = 'bg-activeGreen';
                    else if (agent.type === 'con') dotColor = 'bg-dangerRed';
                    else if (agent.type === 'verdict') dotColor = 'bg-[#da75f8]';

                    return (
                      <div key={index} className="bg-obsidianSurface border border-obsidianBorder rounded-xl p-4 flex flex-col justify-between h-40">
                        <div className="flex items-center justify-between border-b border-obsidianBorder/50 pb-2">
                          <div className="flex items-center gap-1.5">
                            <div className="p-1 px-2.5 bg-obsidianBorder rounded-lg">
                              <AgentIcon className="w-4 h-4 text-accentCyan" />
                            </div>
                            <span className="text-xs font-bold text-textWhite font-mono leading-none">{agent.name}</span>
                          </div>
                          <span className={`w-1.5 h-1.5 rounded-full ${dotColor}`}></span>
                        </div>
                        <p className="text-[11px] text-textGrey mt-3 leading-relaxed font-mono">{agent.role}</p>
                        <div className="text-[9px] uppercase tracking-wider text-activeGreen font-bold flex items-center gap-1 font-mono mt-2">
                          <span className="w-1.5 h-1.5 bg-activeGreen rounded-full animate-pulse inline-block"></span> ACTIVE DIRECT
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>
            </div>
          )}
        </main>
      </div>

      {/* DIALOG 1: CREATE RE-ENGAGEMENT STARTUP */}
      {showCreateDialog && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-obsidianSurface border border-obsidianBorder w-full max-w-xl rounded-xl shadow-2xl p-6 font-mono relative animate-scaleUp">
            <button 
              onClick={() => setShowCreateDialog(false)}
              className="absolute right-4 top-4 text-textMuted hover:text-textWhite transition-colors"
            >
              <X className="w-5 h-5" />
            </button>
            
            <h3 className="text-lg font-extrabold text-textWhite flex items-center gap-2">
              <Building2 className="w-5 h-5 text-accentIndigo" /> Register New Startup Configuration
            </h3>
            <p className="text-xs text-textGrey mt-1">Audit, analyze, and build custom multi-agent profiles instantly.</p>

            <form onSubmit={handleCreateProfile} className="space-y-4 mt-4">
              <div className="space-y-1">
                <label className="text-xs font-bold text-textMuted block">Startup / Compound App Name</label>
                <input
                  type="text"
                  required
                  value={newName}
                  onChange={(e) => setNewName(e.target.value)}
                  placeholder="e.g. Veritas AI"
                  className="w-full bg-obsidianBg border border-obsidianBorder rounded-lg px-3 py-2 text-xs text-textWhite placeholder-textMuted focus:outline-none focus:border-accentIndigo transition-colors"
                />
              </div>

              <div className="space-y-1">
                <label className="text-xs font-bold text-textMuted block">Concept Description</label>
                <textarea
                  required
                  rows={2}
                  value={newDesc}
                  onChange={(e) => setNewDesc(e.target.value)}
                  placeholder="e.g. Automated contract risk auditor resolving standard clauses within 10 seconds..."
                  className="w-full bg-obsidianBg border border-obsidianBorder rounded-lg px-3 py-2 text-xs text-textWhite placeholder-textMuted focus:outline-none focus:border-accentIndigo transition-colors"
                />
              </div>

              <div className="grid md:grid-cols-2 gap-4">
                <div className="space-y-1">
                  <label className="text-xs font-bold text-textMuted block">Industry Target Segment</label>
                  <input
                    type="text"
                    required
                    value={newIndustry}
                    onChange={(e) => setNewIndustry(e.target.value)}
                    placeholder="e.g. Legal Tech / AI SaaS"
                    className="w-full bg-obsidianBg border border-obsidianBorder rounded-lg px-3 py-2 text-xs text-textWhite placeholder-textMuted focus:outline-none focus:border-accentIndigo transition-colors"
                  />
                </div>
                <div className="space-y-1">
                  <label className="text-xs font-bold text-textMuted block">Primary Target Audience</label>
                  <input
                    type="text"
                    required
                    value={newAudience}
                    onChange={(e) => setNewAudience(e.target.value)}
                    placeholder="e.g. B2B Law counsels & SMEs"
                    className="w-full bg-obsidianBg border border-obsidianBorder rounded-lg px-3 py-2 text-xs text-textWhite placeholder-textMuted focus:outline-none focus:border-accentIndigo transition-colors"
                  />
                </div>
              </div>

              {/* Suggestions Presets row */}
              <div className="space-y-1.5">
                <span className="text-[10px] font-bold text-textMuted block">DEMOS & PRESETS</span>
                <div className="flex gap-2 flex-wrap text-[10px]">
                  <button
                    type="button"
                    onClick={() => loadPreset('legal')}
                    className="border border-obsidianBorder bg-obsidianBg px-2.5 py-1 rounded inline-block text-textGrey hover:border-accentIndigo transition-colors"
                  >
                    ⚡ AI Legal Copilot
                  </button>
                  <button
                    type="button"
                    onClick={() => loadPreset('coffee')}
                    className="border border-obsidianBorder bg-obsidianBg px-2.5 py-1 rounded inline-block text-textGrey hover:border-accentIndigo transition-colors"
                  >
                    ☕ Organic Subscription
                  </button>
                  <button
                    type="button"
                    onClick={() => loadPreset('gym')}
                    className="border border-obsidianBorder bg-obsidianBg px-2.5 py-1 rounded inline-block text-textGrey hover:border-accentIndigo transition-colors"
                  >
                    👟 Gym Matching App
                  </button>
                </div>
              </div>

              <div className="flex items-center gap-3 justify-end pt-3">
                <button
                  type="button"
                  onClick={() => setShowCreateDialog(false)}
                  className="px-4 py-2 border border-obsidianBorder rounded-lg text-xs text-textGrey hover:bg-obsidianBorder transition-colors"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="bg-accentIndigo text-textWhite px-5 py-2 rounded-lg text-xs font-extrabold shadow-md shadow-accentIndigo/10 hover:bg-accentIndigo/90 transition-all"
                >
                  Create & Analyze Profile
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* DIALOG 2: KEY MANAGER PANEL */}
      {showKeyPanel && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-obsidianSurface border border-obsidianBorder w-full max-w-md rounded-xl shadow-2xl p-6 font-mono relative animate-scaleUp">
            <button 
              onClick={() => setShowKeyPanel(false)}
              className="absolute right-4 top-4 text-textMuted hover:text-textWhite transition-colors"
            >
              <X className="w-5 h-5" />
            </button>
            
            <h3 className="text-lg font-extrabold text-textWhite flex items-center gap-2">
              <Key className="w-5 h-5 text-accentCyan" /> Gemini API Integrity Manager
            </h3>
            <p className="text-xs text-textGrey mt-1">Provide a Gemini API Key to enable professional, un-mocked strategy audit assessments directly in your browser.</p>

            <div className="mt-4 space-y-4">
              <div className="space-y-1">
                <label className="text-xs font-bold text-textMuted block">Gemini API Key</label>
                <input
                  type="password"
                  value={tempKey}
                  onChange={(e) => setTempKey(e.target.value)}
                  placeholder={apiKey ? "••••••••••••••••••••••••" : "Paste AI Studio Gemini Key..."}
                  className="w-full bg-obsidianBg border border-obsidianBorder rounded-lg px-3 py-2 text-xs text-textWhite placeholder-textMuted focus:outline-none focus:border-accentCyan transition-colors"
                />
              </div>

              <p className="text-[10px] text-textMuted leading-relaxed">
                Your key is kept <b>100% locally</b> in your browser storage and is never uploaded. API connections bypass background servers directly to Google Generative Language endpoints.
              </p>

              <div className="flex items-center gap-3 justify-between pt-3">
                {apiKey ? (
                  <button
                    onClick={() => {
                      clearApiKey();
                      setTempKey('');
                      setShowKeyPanel(false);
                    }}
                    className="px-3 py-1.5 bg-dangerRed/10 hover:bg-dangerRed/25 border border-dangerRed/30 text-dangerRed rounded-lg text-xs font-bold transition-all"
                  >
                    Clear Saved Key
                  </button>
                ) : (
                  <div></div>
                )}
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => setShowKeyPanel(false)}
                    className="px-4 py-2 border border-obsidianBorder rounded-lg text-xs text-textGrey hover:bg-obsidianBorder transition-colors"
                  >
                    Close
                  </button>
                  <button
                    onClick={() => {
                      if (tempKey.trim()) saveApiKey(tempKey.trim());
                    }}
                    disabled={!tempKey.trim()}
                    className="bg-accentCyan text-black px-4 py-2 rounded-lg text-xs font-extrabold disabled:opacity-40 transition-all hover:bg-accentCyan/90"
                  >
                    Save Key Connection
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Full-Screen Loading Mask */}
      {isAnalyzing && (
        <div className="fixed inset-0 bg-black/85 backdrop-blur-md z-50 flex flex-col items-center justify-center p-4">
          <div className="space-y-4 text-center">
            <div className="w-16 h-16 rounded-full border-4 border-accentCyan border-t-transparent animate-spin mx-auto"></div>
            <div>
              <h3 className="text-xl font-bold text-textWhite font-mono">Conducting Board Audit...</h3>
              <p className="text-xs text-accentCyan mt-1 animate-pulse font-mono font-medium">16 Specialized AI Strategy Agents modeling unit values...</p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
