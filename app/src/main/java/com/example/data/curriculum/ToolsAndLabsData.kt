package com.example.data.curriculum

object ToolsAndLabsData {

    val allSteps: List<FlowchartStep> by lazy {
        CurriculumStep1To5.steps + CurriculumStep6To10.steps
    }

    val allLessons: List<LessonItem> by lazy {
        allSteps.flatMap { it.lessons }
    }

    val tools: List<ReconTool> = listOf(
        ReconTool(
            id = "tool_google",
            name = "Google Dorking",
            category = ToolCategory.VERTICAL_RECON,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Search engine operator များသုံးပြီး Target domain ပေါ်ရှိ API paths, exposed files နှင့် subdomains များကို ရှာဖွေခြင်း။",
            installationCmd = "# Browser-based (No installation required)",
            usageExample = "site:target-example.com inurl:api OR ext:js",
            chainingNotesMm = "Vertical Recon အဆင့် (၁) ဖြစ်ပြီး Target tech stack နှင့် Public endpoints များကို ပထမဆုံး မြင်စေသည်။",
            githubUrl = "https://github.com/cipher387/Dorks-collections-list"
        ),
        ReconTool(
            id = "tool_wayback",
            name = "Wayback Machine / waybackurls",
            category = ToolCategory.VERTICAL_RECON,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Web Archive မှတစ်ဆင့် Target ၏ ယခင် version URLs, ဖျက်လိုက်သော JS ဖိုင်များနှင့် Legacy endpoints များ ရှာဖွေခြင်း။",
            installationCmd = "go install github.com/tomnomnom/waybackurls@latest",
            usageExample = "echo target-example.com | waybackurls | grep -i '\\.js$' | sort -u",
            chainingNotesMm = "Vertical Recon အဆင့် (၂) ဖြစ်ပြီး Legacy endpoints များကို `gau` output နှင့် ပေါင်းစပ်နိုင်သည်။",
            githubUrl = "https://github.com/tomnomnom/waybackurls"
        ),
        ReconTool(
            id = "tool_gau",
            name = "gau (GetAllUrls)",
            category = ToolCategory.VERTICAL_RECON,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "Wayback Machine, AlienVault OTX, Common Crawl နှင့် URLScan တို့မှ Known URLs များကို တစ်ပြိုင်နက် ဆွဲထုတ်ပေးသည်။",
            installationCmd = "go install github.com/lc/gau/v2/cmd/gau@latest",
            usageExample = "gau target-example.com --subs --threads 5 | sort -u > gau_urls.txt",
            chainingNotesMm = "Vertical Recon အဆင့် (၃) — `hakrawler` နှင့် ပေါင်းပြီး `.js` ဖိုင်များကို စစ်ထုတ်ရန် အသုံးပြုသည်။",
            githubUrl = "https://github.com/lc/gau"
        ),
        ReconTool(
            id = "tool_hakrawler",
            name = "hakrawler",
            category = ToolCategory.VERTICAL_RECON,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "Live web application ကို လျင်မြန်စွာ Crawl လုပ်ပြီး Active endpoints, forms နှင့် JS links များကို ဖော်ထုတ်ပေးသည်။",
            installationCmd = "go install github.com/hakluke/hakrawler@latest",
            usageExample = "echo https://target-example.com | hakrawler -d 3 -u -subs",
            chainingNotesMm = "Vertical Recon အဆင့် (၄) — `httprobe` output ကို `hakrawler` သို့ Pipe လုပ်ပြီး JS files များ စုဆောင်းနိုင်သည်။",
            githubUrl = "https://github.com/hakluke/hakrawler"
        ),
        ReconTool(
            id = "tool_censys",
            name = "Censys",
            category = ToolCategory.HORIZONTAL_RECON,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "Internet-wide scan နှင့် SSL/TLS certificate data များမှ Subdomains, Open ports နှင့် Origin servers များ ရှာဖွေခြင်း။",
            installationCmd = "pip install censys",
            usageExample = "censys search 'services.tls.certificates.leaf_data.names: target-example.com'",
            chainingNotesMm = "Cloudflare/CDN နောက်ကွယ်မှ Origin IPs နှင့် Shadow subdomains များကို ရှာရာတွင် အထူးအသုံးဝင်သည်။",
            githubUrl = "https://github.com/censys/censys-python"
        ),
        ReconTool(
            id = "tool_subfinder",
            name = "Subfinder",
            category = ToolCategory.HORIZONTAL_RECON,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Passive online APIs များစွာမှ Valid subdomains များကို အမြန်ဆုံး စုစည်းပေးသည့် ProjectDiscovery tool။",
            installationCmd = "go install -v github.com/projectdiscovery/subfinder/v2/cmd/subfinder@latest",
            usageExample = "subfinder -d target-example.com -all -silent -o subfinder.txt",
            chainingNotesMm = "Horizontal pipeline ၏ အခြေခံ Tool ဖြစ်ပြီး `Findomain` နှင့် `Assetfinder` တို့နှင့် တွဲသုံးသည်။",
            githubUrl = "https://github.com/projectdiscovery/subfinder"
        ),
        ReconTool(
            id = "tool_knockpy",
            name = "Knockpy",
            category = ToolCategory.HORIZONTAL_RECON,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "Wordlist brute-forcing နှင့် Passive sources ပေါင်းစပ်ပြီး Subdomains နှင့် HTTP status codes စစ်ဆေးသည့် Python tool။",
            installationCmd = "pip install knockpy",
            usageExample = "knockpy -d target-example.com --recon",
            chainingNotesMm = "Passive tools များ မတွေ့နိုင်သော Internal/Dev subdomain names များကို Wordlist ဖြင့် ရှာပေးသည်။",
            githubUrl = "https://github.com/guelfoweb/knock"
        ),
        ReconTool(
            id = "tool_sublist3r",
            name = "Sublist3r",
            category = ToolCategory.HORIZONTAL_RECON,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Search engines (Google, Bing, Yahoo, Baidu) နှင့် Passive databases များမှ Subdomains ရှာဖွေသည့် Python script။",
            installationCmd = "git clone https://github.com/aboul3la/Sublist3r.git && pip install -r Sublist3r/requirements.txt",
            usageExample = "python3 sublist3r.py -d target-example.com -o sublist3r.txt",
            chainingNotesMm = "Output ကို အခြား Subdomain tools များနှင့် ပေါင်းပြီး `sort -u` ဖြင့် Duplicate ဖယ်ရှားပါ။",
            githubUrl = "https://github.com/aboul3la/Sublist3r"
        ),
        ReconTool(
            id = "tool_aquatone",
            name = "Aquatone",
            category = ToolCategory.HORIZONTAL_RECON,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "Live HTTP hosts များကို Screenshot ရိုက်ပြီး Visual HTML report ထုတ်ပေးသဖြင့် Login/Admin panels များကို လျင်မြန်စွာ ခွဲခြားနိုင်သည်။",
            installationCmd = "# Download release binary from GitHub michenriksen/aquatone",
            usageExample = "cat live_hosts.txt | aquatone -out ./aquatone_report",
            chainingNotesMm = "`httprobe` မှ ထွက်လာသော Live URLs များကို Aquatone သို့ Pipe လုပ်ပြီး Visual triage ပြုလုပ်ပါ။",
            githubUrl = "https://github.com/michenriksen/aquatone"
        ),
        ReconTool(
            id = "tool_findomain",
            name = "Findomain",
            category = ToolCategory.HORIZONTAL_RECON,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Rust ဖြင့် တည်ဆောက်ထားပြီး Certificate Transparency logs မှ Subdomains များကို စက္ကန့်ပိုင်းအတွင်း ရှာပေးသည်။",
            installationCmd = "# Install prebuilt binary from Findomain/Findomain releases",
            usageExample = "findomain -t target-example.com -u findomain.txt",
            chainingNotesMm = "အမြန်ဆုံး Subdomain enumerator တစ်ခုဖြစ်ပြီး Subdomain monitoring တွင်လည်း သုံးနိုင်သည်။",
            githubUrl = "https://github.com/Findomain/Findomain"
        ),
        ReconTool(
            id = "tool_assetfinder",
            name = "Assetfinder",
            category = ToolCategory.HORIZONTAL_RECON,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Target domain နှင့် ဆက်စပ်နေသည့် Subdomains နှင့် Associated domains များကို ရှာဖွေပေးသည့် Lightweight Go tool။",
            installationCmd = "go install github.com/tomnomnom/assetfinder@latest",
            usageExample = "assetfinder --subs-only target-example.com > assetfinder.txt",
            chainingNotesMm = "Unix pipe philosophy အတိုင်း `sort -u | httprobe` နှင့် တိုက်ရိုက် ချိတ်ဆက်အသုံးပြုနိုင်သည်။",
            githubUrl = "https://github.com/tomnomnom/assetfinder"
        ),
        ReconTool(
            id = "tool_httprobe",
            name = "httprobe & sort -u",
            category = ToolCategory.PIPELINE,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Subdomain tool ၇ ခုလုံး၏ Output များကို `sort -u` ဖြင့် Duplicate ဖယ်ရှားပြီး တကယ် Web server ဖွင့်ထားသော Live URLs များ စစ်ထုတ်ခြင်း။",
            installationCmd = "go install github.com/tomnomnom/httprobe@latest",
            usageExample = "cat *.txt | sort -u | httprobe -c 50 > live_hosts.txt",
            chainingNotesMm = "Horizontal Recon pipeline ၏ နောက်ဆုံး Funnel ဖြစ်ပြီး `Aquatone` နှင့် `hakrawler` သို့ ဆက်ပို့သည်။",
            githubUrl = "https://github.com/tomnomnom/httprobe"
        ),
        ReconTool(
            id = "burp_json_beautifier",
            name = "JSON Beautifier",
            category = ToolCategory.BURP_EXTENSION,
            difficulty = DifficultyLevel.BEGINNER,
            purposeMm = "Minified ဖြစ်နေသော API JSON request/response payloads များကို ဖတ်ရလွယ်ကူစေရန် အလိုအလျောက် Format ချပေးသည်။",
            installationCmd = "# Burp Suite -> Extensions -> BApp Store -> Install 'JSON Beautifier'",
            usageExample = "Proxy/Repeater တွင် JSON Tab ကို နှိပ်ပြီး Nested API objects များကို ဖတ်ရှုစစ်ဆေးပါ။",
            chainingNotesMm = "API & Endpoint Analysis နှင့် Excessive Data Exposure ရှာဖွေရာတွင် အချိန်ကုန်သက်သာစေသည်။",
            githubUrl = "https://github.com/PortSwigger/json-beautifier"
        ),
        ReconTool(
            id = "burp_content_type",
            name = "Content-Type Converter",
            category = ToolCategory.BURP_EXTENSION,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "HTTP Request ၏ Body format ကို Form URL-encoded မှ JSON သို့မဟုတ် XML သို့ အလိုအလျောက် ပြောင်းလဲပေးသည်။",
            installationCmd = "# Burp Suite -> Extensions -> BApp Store -> Install 'Content Type Converter'",
            usageExample = "Right-click Request -> Extensions -> Content Type Converter -> Convert to JSON/XML",
            chainingNotesMm = "Server parser က XML/JSON format ပြောင်းလိုက်ချိန်တွင် Validation bypass သို့မဟုတ် XXE ဖြစ်မဖြစ် စစ်ဆေးနိုင်သည်။",
            githubUrl = "https://github.com/PortSwigger/content-type-converter"
        ),
        ReconTool(
            id = "burp_authorize",
            name = "Authorize",
            category = ToolCategory.BURP_EXTENSION,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "High-privilege user ၏ Requests များကို Low-privilege သို့မဟုတ် Unauthenticated session ဖြင့် Replay လုပ်ပြီး IDOR/BAC အလိုအလျောက် စစ်ဆေးပေးသည်။",
            installationCmd = "# Burp Suite -> Extensions -> BApp Store -> Install 'Autorize' (Jython required)",
            usageExample = "Authorize Tab တွင် User B ၏ Cookie/Authorization header ထည့်ပြီး 'Autorize is on' ဖွင့်ထားပါ။",
            chainingNotesMm = "Cosmin ၏ အကြိုက်ဆုံး IDORs နှင့် API Broken Access Control များကို ရှာရန် အစွမ်းထက်ဆုံး Plugin ဖြစ်သည်။",
            githubUrl = "https://github.com/PortSwigger/autorize"
        ),
        ReconTool(
            id = "burp_upload_scanner",
            name = "Upload Scanner",
            category = ToolCategory.BURP_EXTENSION,
            difficulty = DifficultyLevel.ADVANCED,
            purposeMm = "File upload endpoints များတွင် Extension bypass, Content-Type spoofing, Path traversal နှင့် SVG XSS များကို စနစ်တကျ စစ်ဆေးပေးသည်။",
            installationCmd = "# Burp Suite -> Extensions -> BApp Store -> Install 'Upload Scanner'",
            usageExample = "Multipart upload request ကို Right-click -> Send to Upload Scanner",
            chainingNotesMm = "File upload ပါသော Profile avatar, Resume, Invoice import functions များတွင် အသုံးပြုပါ။",
            githubUrl = "https://github.com/modzero/mod0BurpUploadScanner"
        ),
        ReconTool(
            id = "burp_reflector",
            name = "Reflector (XSS Reflector)",
            category = ToolCategory.BURP_EXTENSION,
            difficulty = DifficultyLevel.INTERMEDIATE,
            purposeMm = "Flowchart အတိုင်း Cosmin သည် XSS အတွက် Reflector plugin ကိုသာ သုံးပြီး Reflected parameters နှင့် Unencoded special chars များကို ဖမ်းယူသည်။",
            installationCmd = "# Clone https://github.com/elkokc/reflector -> Build JAR or load in Burp Extensions",
            usageExample = "Burp Proxy ဖြင့် Target ကို Browse လုပ်ရင်း Reflector Tab တွင် Red/Yellow reflected inputs များကို စစ်ဆေးပါ။",
            chainingNotesMm = "Manual testing အာရုံစိုက်နေချိန်တွင် နောက်ကွယ်မှ Passive reflected XSS candidates များကို အလိုအလျောက် ရှာပေးသည်။",
            githubUrl = "https://github.com/elkokc/reflector"
        ),
        ReconTool(
            id = "burp_param_miner",
            name = "Param Miner",
            category = ToolCategory.BURP_EXTENSION,
            difficulty = DifficultyLevel.ADVANCED,
            purposeMm = "Hidden Query/Body parameters နှင့် HTTP Headers များကို ရှာဖွေပေးသည်။ Cosmin သည် Param Miner ဖြင့် SSRF ရှာတွေ့ခဲ့ဖူးသည်။",
            installationCmd = "# Burp Suite -> Extensions -> BApp Store -> Install 'Param Miner'",
            usageExample = "Right-click Request -> Extensions -> Param Miner -> Guess query/header params",
            chainingNotesMm = "တွေ့ရှိသော Hidden parameter (`url`, `callback`, `dest`) များကို SSRF နှင့် Reflected XSS အတွက် ထပ်မံစစ်ဆေးပါ။",
            githubUrl = "https://github.com/PortSwigger/param-miner"
        )
    )

    val quizzes: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1",
            moduleId = "step_1",
            moduleLabel = "Step 1: Background & Mindset",
            questionMm = "Cosmin (inhibitor181) သည် HackerOne တွင် စတင်ပြီးနောက် ပထမဆုံး Impactful Bug ကို အချိန်မည်မျှအကြာတွင် တွေ့ရှိခဲ့သနည်း?",
            options = listOf(
                "၁ ပတ်အကြာ",
                "၃ လအကြာ ($100 အောက် Non-impactful)",
                "၅ လအကြာ (First impactful bug)",
                "OSCP Certificate ရပြီးမှ"
            ),
            correctIndex = 2,
            explanationMm = "Cosmin သည် ၃ လအကြာတွင် ပထမဆုံး Valid bug ($100 အောက်, ဥပမာ missing SPF) ရခဲ့ပြီး ၅ လအကြာမှသာ ပထမဆုံး Impactful bug ကို တွေ့ရှိခဲ့သည်။ သူ့တွင် OSCP ကဲ့သို့ Certifications မရှိပါ။"
        ),
        QuizQuestion(
            id = "q2",
            moduleId = "step_1",
            moduleLabel = "Step 1: Background & Mindset",
            questionMm = "Cosmin သည် CTF များတွင် အားနည်းသော်လည်း မည်သည့် Platform ဖြင့် ၆ လကြာ လက်တွေ့လေ့ကျင့်ခဲ့သနည်း?",
            options = listOf(
                "PentesterLab",
                "Metasploit Unleashed",
                "Kernel Exploitation Labs",
                "Reverse Engineering Bootcamp"
            ),
            correctIndex = 0,
            explanationMm = "Flowchart တွင် 'Bad with CTFs... been doing some PentesterLab for the last 6 months' ဟု အတိအကျ ဖော်ပြထားသည်။"
        ),
        QuizQuestion(
            id = "q3",
            moduleId = "step_2",
            moduleLabel = "Step 2A: Vertical Recon",
            questionMm = "Flowchart ပါ Vertical Recon ၏ မှန်ကန်သော အစီအစဉ်မှာ မည်သည်နည်း?",
            options = listOf(
                "Subfinder → Knockpy → Aquatone → Censys",
                "1. Google → 2. Wayback Machine → 3. gau → 4. hakrawler → 5. JavaScript Files",
                "1. ffuf → 2. dirsearch → 3. Param Miner → 4. Authorize",
                "1. Censys → 2. Findomain → 3. Assetfinder → 4. httprobe"
            ),
            correctIndex = 1,
            explanationMm = "Vertical Recon သည် Target တစ်ခုတည်းပေါ်တွင် Google → Wayback Machine → gau → hakrawler → JavaScript Files အစီအစဉ်အတိုင်း လုပ်ဆောင်သည်။"
        ),
        QuizQuestion(
            id = "q4",
            moduleId = "step_2",
            moduleLabel = "Step 2B: Horizontal Recon",
            questionMm = "Horizontal Recon tools ၇ ခုလုံးကို Script ဖြင့် Run ပြီးနောက် Duplicate ဖယ်ရှားကာ Live Web Hosts စစ်ထုတ်ရန် မည်သည့် Command chain ကို သုံးသနည်း?",
            options = listOf(
                "cat *.txt | dirsearch -e php",
                "sort -u နှင့် httprobe",
                "unminify-js && ffuf",
                "nmap -p- && sqlmap"
            ),
            correctIndex = 1,
            explanationMm = "Flowchart အတိုင်း Tool ၇ ခုလုံး (Censys, Subfinder, Knockpy, Sublist3r, Aquatone, Findomain, Assetfinder) ပြီးနောက် `sort unique & httprobe` ဖြင့် Live hosts များ စစ်ထုတ်သည်။"
        ),
        QuizQuestion(
            id = "q5",
            moduleId = "step_3",
            moduleLabel = "Step 3: JavaScript Recon",
            questionMm = "Cosmin သည် JavaScript ဖိုင်တစ်ခုကို ချဉ်းကပ်သည့်အခါ Flowchart အရ မည်သို့လုပ်ဆောင်သနည်း?",
            options = listOf(
                "JS ဖိုင်ကို အမြဲ Unminify လုပ်ပြီး Automated tool များဖြင့်သာ Scan သည်",
                "Unminify မလုပ်ဘဲ Known endpoint ကို JS ထဲတွင် ရှာပြီး ဆင်တူ Suffixes များကို လိုက်ရှာသည်",
                "JS ဖိုင်များကို လုံးဝမဖတ်ဘဲ dirsearch ဖြင့်သာ Brute-force လုပ်သည်",
                "Client-side JS တွင် Bug မရှိနိုင်ဟု ယူဆသည်"
            ),
            correctIndex = 1,
            explanationMm = "Flowchart: Doesn't unminify or use automated tools → Step 1: Find an endpoint → Step 2: Look for the already known endpoint in the JS file → Step 3: Search for similar suffix."
        ),
        QuizQuestion(
            id = "q6",
            moduleId = "step_5",
            moduleLabel = "Step 5: Burp Suite Workflow",
            questionMm = "Cosmin သည် Bug အများစုကို ကိုယ်တိုင် (Manual) ရှာသော်လည်း XSS အတွက် မည်သည့် Burp Plugin ကို အသုံးပြုသနည်း?",
            options = listOf(
                "Authorize",
                "JSON Beautifier",
                "Reflector (github.com/elkokc/reflector)",
                "Upload Scanner"
            ),
            correctIndex = 2,
            explanationMm = "Flowchart တွင် 'He manually looks for every bug except for XSS → For XSS he uses a burp plugin called Reflector → Finds reflected xss' ဟု ဖော်ပြထားသည်။"
        ),
        QuizQuestion(
            id = "q7",
            moduleId = "step_5",
            moduleLabel = "Step 5: Burp Extensions",
            questionMm = "Cosmin သည် Burp Suite plugin `param-miner` ကို အသုံးပြုပြီး မည်သည့် High-Impact Vulnerability ကို ရှာတွေ့ခဲ့ဖူးသနည်း?",
            options = listOf(
                "Missing SPF Record",
                "SSRF (Server-Side Request Forgery)",
                "Clickjacking",
                "Outdated jQuery"
            ),
            correctIndex = 1,
            explanationMm = "Flowchart မှတ်ချက်တွင် 'param-miner - Hidden parameters → Once found SSRF with param-miner' ဟု အတိအကျ ဖော်ပြထားသည်။"
        ),
        QuizQuestion(
            id = "q8",
            moduleId = "step_6",
            moduleLabel = "Step 6: Vulnerability Hunting",
            questionMm = "Cosmin ၏ Favorite Bug Classes များမှာ မည်သည်တို့ဖြစ်ပြီး မည်သည့်နေရာတွင် အဓိက ရှာဖွေသနည်း?",
            options = listOf(
                "Missing SPF & Clickjacking — Static HTML pages",
                "Information Disclosure & IDORs — Mostly APIs",
                "CSRF & Open Redirect — Marketing blogs",
                "Buffer Overflow — Desktop installers"
            ),
            correctIndex = 1,
            explanationMm = "Flowchart: 'Favorite Bug Classes: Info disclosure and IDORS → How to look for them? → Mostly APIs'. Programs နှင့် Hackers များသည် Impact ကြီးမားသောကြောင့် နှစ်သက်ကြသည်။"
        ),
        QuizQuestion(
            id = "q9",
            moduleId = "step_7",
            moduleLabel = "Step 7: API & Endpoint Analysis",
            questionMm = "Developer များ၏ Endpoint/Parameter naming rules များကို လေ့လာခြင်း၏ အဓိကအကျိုးကျေးဇူးမှာ မည်သည်နည်း?",
            options = listOf(
                "Server CPU usage ကို လျှော့ချပေးသည်",
                "မသိသေးသော Unlisted API endpoints များနှင့် Parameters များကို Logically ခန့်မှန်းရှာဖွေနိုင်သည်",
                "TLS certificates များကို အလိုအလျောက် Renew လုပ်ပေးသည်",
                "Google Search rank တက်စေသည်"
            ),
            correctIndex = 1,
            explanationMm = "Developer များသည် Endpoint နှင့် Parameter များကို Consistent pattern များဖြင့် အမည်ပေးကြသဖြင့် Structure ကို နားလည်ပါက Hidden/Sibling endpoints များကို ခန့်မှန်းနိုင်သည်။"
        ),
        QuizQuestion(
            id = "q10",
            moduleId = "step_8",
            moduleLabel = "Step 8: Strategy & Live Events",
            questionMm = "Target အသစ် (Live Event) တစ်ခုတွင် Cosmin ၏ Task List ၃ ခု ပြီးဆုံးသွားသောအခါ Bug အများစုကို မည်သည့်နေရာတွင် တွေ့ရှိလေ့ရှိသနည်း?",
            options = listOf(
                "dirsearch wordlist မှ 403 pages များတွင်",
                "Site functions များ တစ်ခုနှင့်တစ်ခု အပြန်အလှန် အလုပ်လုပ်ပုံ (Interactions) တွင်",
                "robots.txt ဖိုင်ထဲတွင်",
                "Favicon hash ထဲတွင်"
            ),
            correctIndex = 1,
            explanationMm = "1. Goes through API, 2. Goes through each function (login, signup), 3. Reads documentation → Functions များ တစ်ခုနှင့်တစ်ခု မည်သို့ ချိတ်ဆက်အလုပ်လုပ်သနည်းကို မြင်သောအခါ Bug အများစု တွေ့ရသည်။"
        ),
        QuizQuestion(
            id = "q11",
            moduleId = "step_9",
            moduleLabel = "Step 9: Daily Schedule & Burnout",
            questionMm = "Flowchart အရ Burnout ဖြစ်နေချိန် သို့မဟုတ် Hunt လုပ်ချင်စိတ် မရှိချိန်တွင် Cosmin ဘာလုပ်သနည်း?",
            options = listOf(
                "တစ်နေ့ ၁၈ နာရီ တိုးပြီး ffuf run သည်",
                "နားလိုက်သည် — Burnout ဖြစ်နေချိန်တွင် Productive မဖြစ်နိုင်သောကြောင့် ဖြစ်သည်",
                "Random targets များကို Spam report တင်သည်",
                "OSCP exam ချက်ချင်းဖြေသည်"
            ),
            correctIndex = 1,
            explanationMm = "Learned Tip: 'Hunting too much burns you out and when you are burnt out you will not be productive' — ထို့ကြောင့် စိတ်မပါချိန်တွင် နားချိန်ယူရန် အကြံပြုထားသည်။"
        ),
        QuizQuestion(
            id = "q12",
            moduleId = "step_10",
            moduleLabel = "Step 10: Learning Tips",
            questionMm = "New Bug Hunters များအတွက် Flowchart အောက်ခြေရှိ အဓိကသတိပေးချက်မှာ မည်သည်နည်း?",
            options = listOf(
                "၂ ပတ်အတွင်း ချမ်းသာလာမည်",
                "Steep learning curve ရှိသဖြင့် အချိန်များစွာ ရင်းနှီးမြှုပ်နှံရန် အသင့်ဖြစ်နေပါ၊ စိတ်ရှည်ပါ၊ အကုန်ဖတ်ပါ (Read everything)",
                "Automated scanners များကိုသာ ၁၀၀% ယုံကြည်ပါ",
                "Authentication မပါသော Static pages များကိုသာ စစ်ပါ"
            ),
            correctIndex = 1,
            explanationMm = "Tips for new Bug hunters: 'Know that this will take a long time and be ready to invest that time ... it's a really steep learning curve → Read everything'."
        )
    )

    val labs: List<PracticeLab> = listOf(
        PracticeLab(
            id = "lab_vertical_dork",
            titleEn = "Lab 1: Vertical Recon — Google Dork & gau Filter",
            titleMm = "လေ့ကျင့်ခန်း (၁) - Vertical Recon Dorking နှင့် JS ဖိုင်ခွဲထုတ်ခြင်း",
            category = "Step 2A: Vertical Recon",
            difficulty = DifficultyLevel.BEGINNER,
            scenarioMm = "သင်သည် ခွင့်ပြုချက်ရထားသော `portal.safe-lab.example` ၏ Vertical Recon ကို Google Dork နှင့် `gau` ဖြင့် စတင်နေသည်။",
            targetSnippet = """
                # Collected gau URLs from portal.safe-lab.example:
                https://portal.safe-lab.example/assets/logo.png
                https://portal.safe-lab.example/static/js/app.8f3c1.js
                https://portal.safe-lab.example/styles/main.css
                https://portal.safe-lab.example/static/js/admin-routes.2a91b.js
                https://portal.safe-lab.example/login?next=/dashboard
            """.trimIndent(),
            taskPromptMm = "အထက်ပါ URL များထဲမှ JavaScript ဖိုင် (၂) ခုအနက် Internal/Admin endpoint pattern များ ပါဝင်နိုင်ခြေအမြင့်ဆုံး ဖိုင်နာမည်ကို ရိုက်ထည့်ပါ (သို့မဟုတ် `.js` filename အတိအကျ ဖြေပါ)။",
            hintMm = "admin နှင့် routes ပါဝင်သော `.js` filename ကို ကြည့်ပါ။",
            expectedTokens = listOf("admin-routes.2a91b.js"),
            solutionExplanationMm = "`admin-routes.2a91b.js` သည် Admin UI routes များနှင့် Internal API endpoints များ ပါဝင်နိုင်သဖြင့် Step 3 JS Recon အတွက် ဦးစားပေး စစ်ဆေးရမည့် Vertical Recon ပစ်မှတ်ဖြစ်သည်။"
        ),
        PracticeLab(
            id = "lab_horizontal_pipe",
            titleEn = "Lab 2: Horizontal Recon — Tool Chaining Pipeline",
            titleMm = "လေ့ကျင့်ခန်း (၂) - Horizontal Recon Tool Chaining Pipeline တည်ဆောက်ခြင်း",
            category = "Step 2B: Horizontal Recon",
            difficulty = DifficultyLevel.INTERMEDIATE,
            scenarioMm = "Subfinder, Assetfinder နှင့် Findomain တို့မှ ထွက်လာသော Raw subdomains ဖိုင် `subs.txt` ထဲတွင် Duplicate များနှင့် Offline domains များ ရောနေသည်။",
            targetSnippet = """
                cat subs.txt | _______ | _______ > live_hosts.txt
            """.trimIndent(),
            taskPromptMm = "Flowchart ပါ Horizontal Recon pipeline အတိုင်း Duplicate ဖယ်ရှားပြီး Live HTTP/HTTPS hosts စစ်ထုတ်ရန် Pipe ၂ ခု (`cmd1 | cmd2`) ကို ဖြည့်စွက်ရေးသားပါ။",
            hintMm = "sort unique command နှင့် TomNomNom ၏ probe tool ကို သုံးပါ။",
            expectedTokens = listOf("sort -u", "httprobe"),
            solutionExplanationMm = "`cat subs.txt | sort -u | httprobe` သည် Duplicate subdomains များကို ဖယ်ရှားပြီး တကယ် HTTP/HTTPS ဖွင့်ထားသော Live targets များကိုသာ Aquatone သို့မဟုတ် Burp သို့ ပို့ပေးသည်။"
        ),
        PracticeLab(
            id = "lab_js_suffix",
            titleEn = "Lab 3: JS Recon — Known Endpoint → Similar Suffix",
            titleMm = "လေ့ကျင့်ခန်း (၃) - JS ဖိုင်ထဲမှ Similar Suffix Endpoint ရှာဖွေခြင်း",
            category = "Step 3: JS Recon",
            difficulty = DifficultyLevel.INTERMEDIATE,
            scenarioMm = "Browser Network tab တွင် Known endpoint `/api/v2/account/profile` ကို တွေ့ခဲ့ပြီး Minified JS ဖိုင်ထဲတွင် `account/profile` ကို Search လုပ်လိုက်သောအခါ အောက်ပါ Code block ကို တွေ့ရသည်။",
            targetSnippet = """
                t.getProfile=()=>a.get("/api/v2/account/profile"),
                t.updateEmail=e=>a.post("/api/v2/account/email",e),
                t.exportPiiDump=()=>a.get("/api/v2/account/debug-export-tokens"),
                t.getPrefs=()=>a.get("/api/v2/account/prefs")
            """.trimIndent(),
            taskPromptMm = "Known endpoint အနီးတွင် Developer ရေးထားသော Sensitive hidden endpoint path အပြည့်အစုံကို ဖော်ထုတ်ရိုက်ထည့်ပါ။",
            hintMm = "debug သို့မဟုတ် export-tokens ပါသော `/api/v2/account/...` path ကို ကြည့်ပါ။",
            expectedTokens = listOf("/api/v2/account/debug-export-tokens"),
            solutionExplanationMm = "Cosmin ၏ Step 3 နည်းလမ်းအတိုင်း Unminify မလုပ်ဘဲ Known endpoint (`/api/v2/account/profile`) ကို Search လုပ်ရုံဖြင့် အနီးရှိ `/api/v2/account/debug-export-tokens` suffix endpoint ကို ချက်ချင်းတွေ့နိုင်သည်။"
        ),
        PracticeLab(
            id = "lab_burp_reflector",
            titleEn = "Lab 4: Burp Suite — Reflector XSS Triage",
            titleMm = "လေ့ကျင့်ခန်း (၄) - Burp Reflector ဖြင့် Reflected XSS ခွဲခြမ်းစိတ်ဖြာခြင်း",
            category = "Step 5: Burp Workflow",
            difficulty = DifficultyLevel.INTERMEDIATE,
            scenarioMm = "Authorized lab `https://lab.example/search?q=reflectTest` ကို Browse လုပ်နေစဉ် Burp Reflector plugin က Parameter `q` ကို Highlight ပြလာသည်။",
            targetSnippet = """
                # Request:
                GET /search?q=reflectTest"<svg/onload=console.log(1)> HTTP/1.1

                # Response Snippet:
                <div class="search-header">Results for: reflectTest"<svg/onload=console.log(1)></div>
            """.trimIndent(),
            taskPromptMm = "Response ထဲသို့ Input ကို Unencoded ပြန်ထည့်ထားသော Vulnerable parameter နာမည်ကို ရိုက်ထည့်ပါ။",
            hintMm = "Query parameter နာမည် (`q`) ကို ဖော်ပြပါ။",
            expectedTokens = listOf("q"),
            solutionExplanationMm = "Parameter `q` ၏ တန်ဖိုးထဲရှိ `\"` နှင့် `<svg>` characters များကို HTML entity encoding (`&lt;`, `&quot;`) မလုပ်ဘဲ Response HTML ထဲသို့ တိုက်ရိုက်ပြန်ထည့်ထားသောကြောင့် Reflected XSS ဖြစ်ပွားခြင်းဖြစ်သည်။"
        ),
        PracticeLab(
            id = "lab_param_miner_ssrf",
            titleEn = "Lab 5: Param Miner — Hidden Parameter SSRF",
            titleMm = "လေ့ကျင့်ခန်း (၅) - Param Miner ဖြင့် Hidden Parameter SSRF ရှာဖွေခြင်း",
            category = "Step 5 & 6: Param Miner / SSRF",
            difficulty = DifficultyLevel.ADVANCED,
            scenarioMm = "Authorized PDF preview endpoint `/api/v1/preview` ပေါ်တွင် Burp Param Miner ကို Run လိုက်သောအခါ Hidden parameter တစ်ခု တွေ့ရှိခဲ့သည်။",
            targetSnippet = """
                POST /api/v1/preview HTTP/1.1
                Content-Type: application/json

                { "templateId": "invoice_01" }

                # Param Miner discovered hidden query param:
                # ?fetch_url=https://collab-check.oast-lab.example/ping
                # Result: Burp Collaborator received DNS & HTTP GET from Server IP!
            """.trimIndent(),
            taskPromptMm = "Param Miner မှ ရှာတွေ့ပြီး Out-of-band SSRF interaction ဖြစ်စေခဲ့သော Hidden parameter နာမည်ကို ရိုက်ထည့်ပါ။",
            hintMm = "Query string ထဲရှိ parameter key နာမည်ကို ကြည့်ပါ။",
            expectedTokens = listOf("fetch_url"),
            solutionExplanationMm = "`fetch_url` hidden parameter ကို Server backend က URL validation မလုပ်ဘဲ Fetch လုပ်လိုက်သဖြင့် SSRF ဖြစ်ပွားကြောင်း Safe OOB Collaborator ping ဖြင့် Confirm လုပ်နိုင်ခဲ့သည်။"
        ),
        PracticeLab(
            id = "lab_idor_api",
            titleEn = "Lab 6: API Analysis — IDOR (BOLA) Verification",
            titleMm = "လေ့ကျင့်ခန်း (၆) - API Endpoint ပေါ်တွင် IDOR / AuthZ စစ်ဆေးခြင်း",
            category = "Step 6 & 7: IDOR & API",
            difficulty = DifficultyLevel.INTERMEDIATE,
            scenarioMm = "သင်သည် Test Account B (ID: 2042) ၏ Bearer token ကို Authorize plugin တွင် ထည့်ထားပြီး Test Account A (ID: 1009) ၏ Profile settings ကို စစ်ဆေးနေသည်။",
            targetSnippet = """
                GET /api/v1/billing/tenants/1009/api-keys HTTP/1.1
                Host: api.lab.local
                Authorization: Bearer eyJhbGciOi...<ACCOUNT_B_2042>

                HTTP/1.1 200 OK
                { "tenantId": 1009, "secretKeyPrefix": "sk_live_demo_..." }
            """.trimIndent(),
            taskPromptMm = "ဤ Response တွင် ဖြစ်ပွားနေသော Vulnerability class နာမည် (`IDOR`) ကို ရိုက်ထည့်ပါ။",
            hintMm = "Authentication အောင်မြင်သော်လည်း Owner ဟုတ်မုတ် စစ်ဆေးသော Authorization check ပျက်ကွက်နေသည်။",
            expectedTokens = listOf("idor"),
            solutionExplanationMm = "Account B ၏ Valid JWT (AuthN မှန်) ဖြင့် Account A (`1009`) ၏ API keys ကို ရရှိနေခြင်းသည် Object-level Authorization (AuthZ) မစစ်ဆေးသောကြောင့် ဖြစ်ပွားသည့် High-Impact IDOR + Information Disclosure ဖြစ်သည်။"
        ),
        PracticeLab(
            id = "lab_api_naming",
            titleEn = "Lab 7: API Naming Rules — Predict Missing Endpoint",
            titleMm = "လေ့ကျင့်ခန်း (၇) - Developer Naming Rules ဖြင့် Hidden API ခန့်မှန်းခြင်း",
            category = "Step 7: API Naming",
            difficulty = DifficultyLevel.ADVANCED,
            scenarioMm = "Target API ၏ Documentation နှင့် JS ဖိုင်များတွင် Developer များသည် အောက်ပါ Naming convention ကို တိကျစွာ လိုက်နာထားသည်ကို တွေ့ရသည်။",
            targetSnippet = """
                GET  /api/v2/users/export_profile
                POST /api/v2/users/export_activity
                GET  /api/v2/orgs/export_members
                # What is the most likely v2 endpoint to export billing invoices for orgs?
            """.trimIndent(),
            taskPromptMm = "Developer naming convention အရ Orgs များ၏ Billing invoices များကို Export လုပ်နိုင်မည့် Endpoint path ကို ခန့်မှန်းရိုက်ထည့်ပါ (`/api/v2/orgs/export_...`)။",
            hintMm = "`export_profile`, `export_activity`, `export_members` ပုံစံအတိုင်း `invoices` ကို ပေါင်းစပ်ကြည့်ပါ။",
            expectedTokens = listOf("/api/v2/orgs/export_invoices"),
            solutionExplanationMm = "Developer များ၏ Consistent `export_<resource>` naming rule ကို နားလည်ခြင်းဖြင့် Documentation တွင် မပါသေးသော `/api/v2/orgs/export_invoices` ကဲ့သို့ Endpoints များကို ခန့်မှန်းပြီး Authorization စစ်ဆေးနိုင်သည်။"
        )
    )
}
