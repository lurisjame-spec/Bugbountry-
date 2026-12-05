# Bug Bounty Learning Assistant

A complete offline-capable & cloud-synced Android learning companion built in **Kotlin + Jetpack Compose (MVVM)**, converting every step, branch, tool, plugin, and learning tip from **Nahamsec Stream Interview Notes #22 (Cosmin / `inhibitor181`)** into structured lessons in **Burmese (Myanmar)** while retaining standard English security terminology.

---

## Core Features

1. **10-Step Flowchart Curriculum (Offline Ready)**
   - **Step 1:** Hacker Background & Mindset (Cosmin `inhibitor181`, H1 June 2016, Rank 28th, negative signal, 3-month <$100 non-impactful bugs vs 5-month impactful bug, full-stack dev background, no OSCP/certs, self-learning, PentesterLab).
   - **Step 2A (Vertical Recon):** `Google` → `Wayback Machine` → `gau` → `hakrawler` → `JavaScript Files` + automation.
   - **Step 2B (Horizontal Recon):** `Censys` → `Subfinder` → `Knockpy` → `Sublist3r` → `Aquatone` → `Findomain` → `Assetfinder` + chaining scripts + `sort -u` + `httprobe`.
   - **Step 3:** JavaScript Recon (no blind unminify/tools; find known endpoint → search JS → hunt similar suffixes + API patterns).
   - **Step 4:** Main Recon Workflow (assets, organization, attack surface, prioritization, useful vs duplicate).
   - **Step 5:** Burp Suite Workflow & Extensions (`JSON Beautifier`, `Content-Type Converter`, `Authorize`, `Upload Scanner`, `Reflector - XSS`, `Param Miner` + SSRF).
   - **Step 6:** Vulnerability Hunting (`Information Disclosure`, `IDOR`, `SSRF`, `XSS`, `Missing SPF Record`, `Hidden Parameters`, `API Vulnerabilities`).
   - **Step 7:** API & Endpoint Analysis (naming conventions, parameters, AuthN vs AuthZ, sample HTTP flows).
   - **Step 8:** Bug Hunting Strategy (avoid blind `ffuf`/`dirsearch`, live event 3-task checklist, cross-function interactions, H1 disclosures).
   - **Step 9:** Daily Schedule (`8 AM – 2 PM`, `11 AM – 5 PM`, `~9 hours/day` + burnout prevention).
   - **Step 10:** All 9 Learned Tips from the interview.
2. **Interactive Tools & Practice**
   - Pinch-to-zoom original **Nahamsec Notes #22** diagram viewer
   - **Tool Library** (18 recon tools & Burp extensions with copyable setup/usage commands + official GitHub repository links)
   - **7 Authorized Practice Labs** with answer verification & Burmese explanations
   - **12-Question Interactive Quiz** with module filtering & score persistence
   - **Bug Report Notebook & Study Notes** with one-tap **PDF Export & Share**
3. **Dual-Mode Burmese Gemini AI Tutor**
   - **Built-in Firebase AI Logic** (`Firebase.ai` + App Check) requiring zero user API keys
   - **Personal Gemini API Key Mode** supporting both **Free Tier** and **Paid / Billing-Enabled** keys encrypted locally with **Android Keystore (AES-256-GCM)**, model selection, connection & quota testing (`HTTP 429` / `401` / `403` / `404` guidance), and one-tap key replacement or clearing.

---

## APK Installation Instructions (Android 16 & Xiaomi HyperOS)

### Exporting & Installing the APK
1. In Google AI Studio, open the project settings/export menu to generate the APK, **or** push this repository to GitHub and download `bug-bounty-learning-assistant-packages` from **GitHub Actions → Workflow Run → Artifacts** (or **Releases**).
2. Transfer `bug-bounty-learning-assistant-debug.apk` (or `bug-bounty-learning-assistant-release.apk`) to your Android device.
3. Tap the APK file in your device file manager and allow **Install unknown apps** for your file manager/browser.

### Xiaomi HyperOS / MIUI Compatibility Notes
- **MIUI / HyperOS Optimization & USB Install:** If installing via ADB during local development (`adb install -r app-debug.apk`), enable **Developer Options → USB debugging** and **Install via USB** (or **Disable Verify apps over USB**).
- **Package Installer Prompt:** On HyperOS, allow the **"Install via Package Installer"** security scan prompt when prompted for sideloaded APKs.
- **IME / Keyboard Resize:** Configured with `android:windowSoftInputMode="adjustResize"` and edge-to-edge `WindowInsets` (`imePadding()`) so the Burmese AI Tutor input bar remains visible above the keyboard on HyperOS and Android 16 (`targetSdk = 36`).

---

## Security & Configuration Notes
- **Never commit private API keys** to Git or `.env`. Personal user Gemini API keys are entered inside the app's **Settings** screen and encrypted in hardware-backed **Android Keystore**.
- **Google Sign-In & Cloud Sync:** Progress, bookmarks, study notes, quiz attempts, and bug reports sync per authenticated Google user to Cloud Firestore under strict owner-only security rules (`users/{userId}/...`).
- **Release Signing in GitHub Actions:** Add `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` to GitHub Repository **Secrets** to enable automated Release APK & AAB signing in `.github/workflows/android.yml`.
