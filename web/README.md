# 🚀 Multi-Agent Business Research & Strategy Platform (WEB VERSION)

This directory contains the highly optimized, fully responsive Web version of **BizOS**. It is structured as a light-weight React SPA backed by Tailwind CSS, featuring full, offline-capable fallback modes and complete client-side **Gemini API** integrations.

## 🌟 Primary Features Built:
1.  **Register Business Profiles**: Setup startup names, industry segments, descriptions, and audiences.
2.  **Interactive Strategy Command Center**: Track business health index scores, PMF metrics, social complaints, untapped market niches, GTM pathways, and founder cognitive debiasing commitment lists.
3.  **Autonomous Board Debate Colosseum**: Run sequentially debated discussions about your business decisions between six specialized Board Agents (Research, Risk, Finance, Competitors, Critics, Strategy).
4.  **Strategic Risk Simulator Sandbox**: Run stress scenarios (such as direct competitor clones or acquisition surge events) to calculate impact damages.
5.  **War Room Threat Feed**: Real-time sweeps listing competitor hazard warnings.
6.  **Investor Prep core Deck**: Complete pitch blueprints, SWOT analyses, and addressable TAM/SAM/SOM value indicators.
7.  **Co-Founder Mentor Chat**: A context-aware chat assistant that has a permanent memory of your active business profile parameters.
8.  **Strategic Agent Directory**: Executive biographies for each of the 16 virtual agents.

---

## ⚡ How to Deploy on Vercel (1-Click)

The codebase has been prepared with custom `vercel.json` and build commands to compile instantly on Vercel.

### Method A: Import via GitHub (Recommended)
1.  Push your Git repository to GitHub.
2.  Go to your [Vercel Dashboard](https://vercel.com/dashboard) and click **Add New** ➔ **Project**.
3.  Import your repository.
4.  In the Vercel configure screen:
    -   Under **Root Directory**, click **Edit** and select either the `web` or `vercel` directory.
    -   Framework Preset will automatically detect **Vite** or **Other**.
    -   **(Optional)** Click **Environment Variables** and add:
        *   `VITE_GEMINI_API_KEY` = `your_gemini_api_key_here` (obtained from Google AI Studio).
5.  Click **Deploy**! Your site is live in under 30 seconds.

### Method B: Deploy via Vercel CLI (Local terminal)
If you have Vercel CLI installed on your machine, run these commands inside the `web` or `vercel` directory:
```bash
cd web
npm install
vercel --prod
```

---

## ⚙️ How to use locally
If you want to run or test the layout on your local machine:
1.  Navigate into the workspace folder:
    ```bash
    cd web # or cd vercel
    ```
2.  Install required packages:
    ```bash
    npm install
    ```
3.  Boot up the development engine:
    ```bash
    npm run dev
    ```
4.  Open the address `http://localhost:3000` in your web browser. Enjoy!
