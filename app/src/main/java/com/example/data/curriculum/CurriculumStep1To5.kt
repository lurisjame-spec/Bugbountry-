package com.example.data.curriculum

object CurriculumStep1To5 {

    val steps: List<FlowchartStep> = listOf(
        FlowchartStep(
            id = "step_1",
            stepNumber = 1,
            branchLabel = "Origin & Mindset",
            titleEn = "Step 1: Hacker Background & Mindset",
            titleMm = "အဆင့် (၁) - ဟက်ကာနောက်ခံနှင့် စိတ်နေသဘောထား",
            subtitleMm = "Cosmin (inhibitor181) ၏ ခရီးစဉ်၊ Full-Stack Developer အတွေးအခေါ်နှင့် ကိုယ်တိုင်လေ့လာမှု",
            difficulty = DifficultyLevel.BEGINNER,
            lessons = listOf(
                LessonItem(
                    id = "s1_l1",
                    stepNumber = 1,
                    titleEn = "Cosmin (inhibitor181) Profile & HackerOne Journey",
                    titleMm = "Cosmin (inhibitor181) ၏ HackerOne ခရီးစဉ်နှင့် ပထမဆုံး Bug များ",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "၂၀၁၆ ဇွန်လတွင် HackerOne စတင်ဝင်ရောက်ခဲ့ပြီး Rank 28th အထိ တက်လှမ်းနိုင်ခဲ့ပုံ။",
                    detailedExplanationMm = """
                        Nahamsec Stream Interview Notes #22 ၏ အဓိက ဇာတ်ကောင်မှာ Cosmin (handle: inhibitor181) ဖြစ်ပါသည်။
                        
                        • HackerOne စတင်ဝင်ရောက်သည့်အချိန်: June 2016 (Rank 28th အထိ ရောက်ရှိခဲ့သည်)။
                        • ပထမဆုံး Valid Bug: ၃ လအကြာတွင် တွေ့ရှိခဲ့သော်လည်း Impact မကြီးဘဲ Bounty $100 အောက်သာ ရရှိခဲ့သည် (ဥပမာ - Missing SPF Record ကဲ့သို့ Non-impactful bug)။
                        • HackerOne Signal အနှုတ် (Negative Signal): အစပိုင်းတွင် Signal အနှုတ်ပြခဲ့ဖူးသော်လည်း စိတ်မပျက်ဘဲ ဆက်လက်ကြိုးစားခဲ့သည်။
                        • ပထမဆုံး Impactful Bug: စတင်ပြီး ၅ လအကြာမှသာ အကျိုးသက်ရောက်မှုကြီးမားသော ပထမဆုံး Bug ကို တွေ့ရှိခဲ့သည်။
                        
                        သင်ခန်းစာ: Bug Bounty တွင် ချက်ချင်းကြီး ဝင်ငွေရရန် မလွယ်ကူပါ။ ပထမ ၃ လမှ ၅ လအထိ အမှားများ၊ Informative/Duplicate များမှတစ်ဆင့် သင်ယူရင်း အတွေ့အကြုံ စုဆောင်းရပါသည်။
                    """.trimIndent(),
                    learningTipMm = "Being self-taught is possible — မည်သူမဆို ကိုယ်တိုင်လေ့လာပြီး ထိပ်တန်း Bug Hunter ဖြစ်လာနိုင်ပါသည်။"
                ),
                LessonItem(
                    id = "s1_l2",
                    stepNumber = 1,
                    titleEn = "Full-Stack Developer Background & No Certifications",
                    titleMm = "Full-Stack Developer အတွေ့အကြုံနှင့် Security Certifications မလိုအပ်ခြင်း",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "OSCP ကဲ့သို့ Certificate များ မရှိသော်လည်း Developer အမြင်က Bug ရှာရာတွင် အထောက်အကူပြုပုံ။",
                    detailedExplanationMm = """
                        Cosmin သည် Bug Bounty မစတင်မီ Full-Stack Developer တစ်ဦးဖြစ်ခဲ့သည်။ ထို့ကြောင့် Website များ၊ API များနှင့် Database များကို Developer များ မည်သို့တည်ဆောက်သနည်းဆိုသည့် Mentality (အတွေးအခေါ်) ကို နားလည်ထားသည်။
                        
                        • No Security Certifications (ex. OSCP): သူ့တွင် OSCP ကဲ့သို့သော Security Certificate တစ်ခုမျှ မရှိပါ။
                        • Developer Mentality ၏ အားသာချက်: Developer တစ်ဦးအနေဖြင့် Endpoint များကို မည်သို့အမည်ပေးမလဲ၊ Authorization စစ်ဆေးမှု မေ့ကျန်နိုင်သည့် နေရာများက ဘယ်နေရာလဲဆိုတာကို ခန့်မှန်းနိုင်သည်။
                        • သင်ခန်းစာ: Web Development (HTTP, JSON, REST API, JS, Auth flow) ကို နားလည်ခြင်းသည် Certificate များစွာထက် ပိုမိုအရေးကြီးပါသည်။
                    """.trimIndent(),
                    learningTipMm = "Developer တစ်ဦးလို တွေးတောတတ်လာပါက Authorization logic flaw များကို ပိုမိုလွယ်ကူစွာ မြင်နိုင်ပါသည်။"
                ),
                LessonItem(
                    id = "s1_l3",
                    stepNumber = 1,
                    titleEn = "Self-Learning: Reading, Hacktivity, Twitter & PentesterLab",
                    titleMm = "H1 Hacktivity, Twitter နှင့် PentesterLab ဖြင့် ကိုယ်တိုင်လေ့လာနည်း",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "CTF များတွင် အားနည်းသော်လည်း PentesterLab ၆ လနှင့် Hacktivity ဖတ်ရှုခြင်းဖြင့် တိုးတက်လာပုံ။",
                    detailedExplanationMm = """
                        Cosmin ကိုယ်တိုင် ဝန်ခံထားသည်မှာ သူသည် CTF (Capture The Flag) များတွင် မတော်ကြောင်း ("Bad with CTFs") ဖြစ်သည်။ သို့သော် လက်တွေ့ Real-world Web Vulnerabilities များကို အောက်ပါနည်းလမ်းများဖြင့် လေ့လာခဲ့သည်-
                        
                        1. Read Everything: Cybersecurity blog များ၊ Write-up များနှင့် Documentation များကို အကုန်ဖတ်ရှုခြင်း။
                        2. HackerOne Hacktivity: တကယ့် Bug Hunter များ တင်ထားသည့် Public Disclosed Reports များကို နေ့စဉ်လေ့လာခြင်း။
                        3. Twitter (X) Infosec Community: Security researcher များ၏ Recon tip များနှင့် Bug write-up အသစ်များကို Follow လုပ်ခြင်း။
                        4. PentesterLab (6 months): လက်တွေ့ Web Vulnerability များကို စနစ်တကျ လေ့ကျင့်ရန် ၆ လကြာ PentesterLab ကို အသုံးပြုခဲ့ခြင်း။
                    """.trimIndent(),
                    authorizedLabExercise = "HackerOne Hacktivity (https://hackerone.com/hacktivity) တွင် 'IDOR' နှင့် 'Information Disclosure' tag များဖြင့် Disclosed Report ၃ ခုကို ဖတ်ရှုပြီး Root Cause ကို မှတ်စုရေးပါ။",
                    learningTipMm = "Google is always your best friend — နားမလည်သည့် Term တိုင်း၊ Header တိုင်းကို Google တွင် ချက်ချင်းရှာဖွေပါ။"
                )
            )
        ),
        FlowchartStep(
            id = "step_2a",
            stepNumber = 2,
            branchLabel = "Recon Path A",
            titleEn = "Step 2A: Vertical Reconnaissance",
            titleMm = "အဆင့် (၂-က) - Vertical Recon (Target တစ်ခုတည်းကို နက်နက်ရှိုင်းရှိုင်း စစ်ဆေးခြင်း)",
            subtitleMm = "မူရင်း Flowchart အစီအစဉ်: 1. Google → 2. Wayback Machine → 3. gau → 4. hakrawler → 5. JavaScript Files",
            difficulty = DifficultyLevel.INTERMEDIATE,
            lessons = listOf(
                LessonItem(
                    id = "s2a_l1",
                    stepNumber = 2,
                    titleEn = "1. Google (Google Dorking)",
                    titleMm = "၁။ Google — Google Dorking ဖြင့် Target အချက်အလက်ရှာဖွေခြင်း",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "Vertical Recon ၏ ပထမဆုံးအဆင့်: Target domain တစ်ခုတည်းပေါ်ရှိ Hidden endpoints, files နှင့် subdomains များကို Google Dorks ဖြင့် ရှာဖွေခြင်း။",
                    detailedExplanationMm = """
                        Vertical Recon ဆိုသည်မှာ Main Domain သို့မဟုတ် Target Application တစ်ခုတည်းကို အတွင်းကျကျ ရှာဖွေခြင်းဖြစ်သည်။
                        
                        • ရည်ရွယ်ချက် (Purpose): Google Search Index ထဲတွင် ကျန်ရှိနေသော API endpoints, sensitive PDF/config files, dev/staging subdomains နှင့် admin login pages များကို ရှာဖွေရန်။
                        • Google သည် အမြဲတမ်း သင်၏ အကောင်းဆုံးမိတ်ဆွေ (Google is always your best friend) ဖြစ်သည်။
                        • Authorized Scope: Bug Bounty Program Scope ထဲတွင် ပါဝင်သော Domain များပေါ်တွင်သာ Dork များကို အသုံးပြုရမည်။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        site:target-example.com inurl:api
                        site:target-example.com filetype:json OR filetype:yaml
                        site:target-example.com ext:js "api/v1"
                        site:*.target-example.com -www
                    """.trimIndent(),
                    authorizedLabExercise = "သင်ခွင့်ပြုချက်ရထားသော Public Bug Bounty Program တစ်ခု (သို့မဟုတ် example.com lab) အတွက် Google Dork ၃ မျိုး ရေးသားပြီး Scope စစ်ဆေးပါ။",
                    learningTipMm = "Google is always your best friend."
                ),
                LessonItem(
                    id = "s2a_l2",
                    stepNumber = 2,
                    titleEn = "2. Wayback Machine",
                    titleMm = "၂။ Wayback Machine — သမိုင်းဝင် URL များနှင့် ဖျက်ပစ်ပြီး Endpoint ဟောင်းများ ရှာဖွေခြင်း",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "Web Archive မှတစ်ဆင့် Target ၏ ယခင် version များ၊ endpoint ဟောင်းများနှင့် JS file ဟောင်းများကို ပြန်လည်စစ်ဆေးခြင်း။",
                    detailedExplanationMm = """
                        Wayback Machine (web.archive.org) သည် Website များ၏ ယခင် Snapshot များကို သိမ်းဆည်းထားသော Archive ဖြစ်သည်။
                        
                        • ရည်ရွယ်ချက်: Developer များ UI မှ ဖျက်လိုက်သော်လည်း Backend Server တွင် ဆက်လက်အလုပ်လုပ်နေသေးသည့် Legacy API endpoints, Admin paths နှင့် Parameters ဟောင်းများကို ရှာဖွေနိုင်သည်။
                        • CDX API ဖြင့်လည်း Target URL အားလုံးကို JSON/Text format ဖြင့် ထုတ်ယူနိုင်သည်။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        # Wayback Machine CDX API query (authorized domain only)
                        curl -s "https://web.archive.org/cdx/search/cdx?url=*.target-example.com/*&output=text&fl=original&collapse=urlkey" | sort -u
                    """.trimIndent(),
                    githubUrl = "https://github.com/tomnomnom/waybackurls",
                    learningTipMm = "Legacy endpoints များတွင် Modern security checks များ မပါဝင်တတ်သဖြင့် ဂရုတစိုက် စစ်ဆေးပါ။"
                ),
                LessonItem(
                    id = "s2a_l3",
                    stepNumber = 2,
                    titleEn = "3. gau (GetAllUrls)",
                    titleMm = "၃။ gau — Archive မျိုးစုံမှ URL များကို အလိုအလျောက် စုစည်းခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "AlienVault OTX, Wayback Machine, Common Crawl နှင့် URLScan တို့မှ Known URLs များကို တစ်ပြိုင်နက် ထုတ်ယူသည့် Go Tool။",
                    detailedExplanationMm = """
                        gau (GetAllUrls) သည် Corben Leo (@lc) ဖန်တီးထားသော မြန်ဆန်သည့် URL fetching tool ဖြစ်သည်။
                        
                        • ရည်ရွယ်ချက်: Target domain တစ်ခုအတွက် Wayback Machine, OTX, Common Crawl, URLScan စသည့် Source များစွာမှ Known URLs များကို စက္ကန့်ပိုင်းအတွင်း စုစည်းပေးသည်။
                        • JS files များ၊ Parameters ပါသော URL များ (.php?id=, ?redirect=) ကို လျင်မြန်စွာ ခွဲထုတ်နိုင်သည်။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        # Installation (Go 1.20+)
                        go install github.com/lc/gau/v2/cmd/gau@latest

                        # Usage & filtering JavaScript files
                        echo "target-example.com" | gau --threads 5 | grep -iE "\.js$" | sort -u
                        gau target-example.com --blacklist png,jpg,gif,css,woff
                    """.trimIndent(),
                    githubUrl = "https://github.com/lc/gau",
                    learningTipMm = "gau output ကို grep နှင့် တွဲသုံးပြီး .js ဖိုင်များနှင့် API parameters များကို ခွဲထုတ်ပါ။"
                ),
                LessonItem(
                    id = "s2a_l4",
                    stepNumber = 2,
                    titleEn = "4. hakrawler",
                    titleMm = "၄။ hakrawler — Web Spidering ဖြင့် Live Links နှင့် JS Files ရှာဖွေခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Live web application ကို Crawl လုပ်ပြီး Endpoint အသစ်များ၊ Forms နှင့် JavaScript ဖိုင်များကို ရှာဖွေပေးသည့် Fast Go Web Crawler။",
                    detailedExplanationMm = """
                        gau သည် Historical (သမိုင်းဝင်) URL များကို ရှာသော်လည်း hakrawler (Luke Stephens / hakluke) သည် Live Application ကို တိုက်ရိုက် Crawl လုပ်ပြီး လက်ရှိအလုပ်လုပ်နေသော Links, Endpoints နှင့် JavaScript Files များကို ထုတ်ပေးသည်။
                        
                        • ရည်ရွယ်ချက်: Modern Single Page Apps (SPA) နှင့် Live pages များထဲမှ Hidden paths, forms နှင့် linked JS bundles များကို ရှာဖွေရန်။
                        • Custom headers (Cookie သို့မဟုတ် Authorization) ထည့်ပြီး Authenticated crawl ပြုလုပ်နိုင်သည်။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        # Installation
                        go install github.com/hakluke/hakrawler@latest

                        # Usage with depth & unique sorting
                        echo "https://target-example.com" | hakrawler -d 3 -u -subs
                    """.trimIndent(),
                    githubUrl = "https://github.com/hakluke/hakrawler",
                    learningTipMm = "Live crawling လုပ်သည့်အခါ Program ၏ Rate-limit စည်းကမ်းကို အမြဲလေးစားပါ။"
                ),
                LessonItem(
                    id = "s2a_l5",
                    stepNumber = 2,
                    titleEn = "5. JavaScript Files (Vertical Recon Culmination)",
                    titleMm = "၅။ JavaScript Files — Main Program အတွက် JS ဖိုင်များ စုစည်းအလိုအလျောက်စစ်ဆေးခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Vertical Recon ၏ အဓိကပန်းတိုင်: JS files များကို စုစည်းပြီး Cosmin ၏ Main Program အတွက် Custom Automation ဖြင့် စောင့်ကြည့်ခြင်း။",
                    detailedExplanationMm = """
                        Vertical Recon ၏ ၅ ခုမြောက်နှင့် အရေးကြီးဆုံးအဆင့်မှာ JavaScript Files များ ဖြစ်သည်။
                        
                        • Flowchart မှတ်ချက်: "He has a tool that automates javascript files for his main program" — Cosmin သည် သူ၏ အဓိက Bug Bounty Program ကြီးများအတွက် JavaScript ဖိုင်အသစ်များနှင့် ပြောင်းလဲသွားသော Endpoint များကို အလိုအလျောက် စောင့်ကြည့်သည့် Tool ကို အသုံးပြုသည်။
                        • ဘာကြောင့် JS Files တွေက အရေးကြီးတာလဲ? Frontend JS များထဲတွင် Admin API routes, Internal microservice endpoints, Feature flags နှင့် Dev naming patterns များ ပါဝင်နေတတ်သောကြောင့် ဖြစ်သည်။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        # Collect live JS URLs using gau + hakrawler + httpx/httprobe
                        cat urls.txt | grep -Eo "https?://[^ ]+\.js(\?[^ ]*)?" | sort -u > js_files.txt
                    """.trimIndent(),
                    learningTipMm = "Know your target and start automating it — သင်အာရုံစိုက်ထားသော Main Program ၏ JS ဖိုင်များကို စောင့်ကြည့်ပါ။"
                )
            )
        ),
        FlowchartStep(
            id = "step_2b",
            stepNumber = 2,
            branchLabel = "Recon Path B",
            titleEn = "Step 2B: Horizontal Reconnaissance",
            titleMm = "အဆင့် (၂-ခ) - Horizontal Recon (Subdomains နှင့် Attack Surface ချဲ့ထွင်ရှာဖွေခြင်း)",
            subtitleMm = "မူရင်း Flowchart: Censys, Subfinder, Knockpy, Sublist3r, Aquatone, Findomain, Assetfinder + Chaining + sort -u + httprobe",
            difficulty = DifficultyLevel.INTERMEDIATE,
            lessons = listOf(
                LessonItem(
                    id = "s2b_l1",
                    stepNumber = 2,
                    titleEn = "Censys, Subfinder & Assetfinder (Passive Enumeration)",
                    titleMm = "၁-၂-၇။ Censys, Subfinder နှင့် Assetfinder — Passive Subdomain ရှာဖွေခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Target server ကို တိုက်ရိုက် Load မပေးဘဲ SSL Certificates နှင့် Passive Sources များမှ Subdomains ရှာဖွေခြင်း။",
                    detailedExplanationMm = """
                        Horizontal Recon ဆိုသည်မှာ အဖွဲ့အစည်းတစ်ခုပိုင်ဆိုင်သည့် Subdomains များ၊ IP ranges များနှင့် Assets အားလုံးကို ကျယ်ကျယ်ပြန့်ပြန့် ရှာဖွေခြင်းဖြစ်သည်။
                        
                        1. Censys: Internet-wide scan data နှင့် SSL/TLS certificates များမှတစ်ဆင့် Target ၏ Subdomains, Open ports နှင့် Origin IPs များကို ရှာဖွေပေးသည်။
                        2. Subfinder (ProjectDiscovery): Passive online sources များစွာမှ Valid subdomains များကို အမြန်ဆုံး စုစည်းပေးသည့် Go tool ဖြစ်သည်။
                        7. Assetfinder (TomNomNom): ပေးထားသော Domain နှင့် ဆက်စပ်နေသည့် Subdomains နှင့် Domains များကို Passive sources မှ ရှာပေးသည်။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        # Install Subfinder & Assetfinder
                        go install -v github.com/projectdiscovery/subfinder/v2/cmd/subfinder@latest
                        go install github.com/tomnomnom/assetfinder@latest

                        # Run passive discovery
                        subfinder -d target-example.com -silent -o subfinder.txt
                        assetfinder --subs-only target-example.com > assetfinder.txt
                    """.trimIndent(),
                    githubUrl = "https://github.com/projectdiscovery/subfinder"
                ),
                LessonItem(
                    id = "s2b_l2",
                    stepNumber = 2,
                    titleEn = "Knockpy, Sublist3r, Findomain & Aquatone",
                    titleMm = "၃-၄-၅-၆။ Knockpy, Sublist3r, Findomain နှင့် Aquatone Visual Recon",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Tool မျိုးစုံသုံးပြီး Subdomain coverage မြှင့်တင်ခြင်းနှင့် Aquatone ဖြင့် Screenshot/Visual triage ပြုလုပ်ခြင်း။",
                    detailedExplanationMm = """
                        Tool တစ်ခုတည်းက Subdomains အားလုံးကို မတွေ့နိုင်ပါ။ ထို့ကြောင့် Cosmin သည် Tool ၇ ခုလုံးကို Script တစ်ခုတည်းဖြင့် ချိတ်ဆက်သုံးခဲ့သည်-
                        
                        3. Knockpy: Wordlist နှင့် Passive checks များသုံးပြီး Subdomains များနှင့် HTTP response status များကို စစ်ဆေးသည့် Python tool။
                        4. Sublist3r: Search engines (Google, Yahoo, Bing, Netcraft, VirusTotal) များမှ Subdomains များ စုစည်းပေးသည့် Python tool။
                        5. Aquatone (michenriksen): တွေ့ရှိထားသော Live domains များကို Headless browser ဖြင့် Screenshot ရိုက်ကူးပြီး HTML report ထုတ်ပေးသဖြင့် စိတ်ဝင်စားဖွယ် Login/Admin panel များကို မျက်စိဖြင့် လျင်မြန်စွာ စစ်ဆေးနိုင်သည်။
                        6. Findomain: Rust ဖြင့် ရေးသားထားပြီး Certificate Transparency logs များမှ Subdomains များကို အလွန်မြန်ဆန်စွာ ရှာပေးသည့် Cross-platform tool။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        # Knockpy & Sublist3r
                        pip install knockpy
                        git clone https://github.com/aboul3la/Sublist3r.git

                        # Findomain
                        findomain -t target-example.com -u findomain.txt

                        # Aquatone screenshot triage
                        cat live_hosts.txt | aquatone -out ./aquatone_report
                    """.trimIndent(),
                    githubUrl = "https://github.com/michenriksen/aquatone"
                ),
                LessonItem(
                    id = "s2b_l3",
                    stepNumber = 2,
                    titleEn = "Chaining Tools, sort -u & httprobe Automation",
                    titleMm = "Tool Chaining Automation Script, sort -u နှင့် httprobe",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Horizontal Recon tool ၇ ခုလုံးကို Bash Script ဖြင့် ချိတ်ဆက်ပြီး Duplicate ဖယ်ရှားကာ Live Web Hosts များ စစ်ထုတ်ခြင်း။",
                    detailedExplanationMm = """
                        Flowchart မှတ်ချက်: "Chained some tools and made a script to run them all → sort unique & httprobe"
                        
                        1. Run All Tools: Censys, Subfinder, Knockpy, Sublist3r, Findomain, Assetfinder တို့၏ Output များကို ဖိုင်တစ်ခုတည်းသို့ စုပေါင်းပါ။
                        2. sort -u (Sort Unique): Tool များစွာမှ ထပ်နေသော Subdomain များကို ဖယ်ရှားပါ။
                        3. httprobe (TomNomNom): Domain နာမည်သက်သက်ထဲမှ တကယ် HTTP/HTTPS ဖွင့်ထားပြီး အလုပ်လုပ်နေသော Live Web Servers များကိုသာ စစ်ထုတ်ပါ။
                        4. Aquatone: Live hosts များကို Visual inspection လုပ်ရန် Screenshot ယူပါ။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        #!/usr/bin/env bash
                        DOMAIN="${'$'}1"
                        subfinder -d "${'$'}DOMAIN" -silent >> raw_subs.txt
                        assetfinder --subs-only "${'$'}DOMAIN" >> raw_subs.txt
                        findomain -t "${'$'}DOMAIN" -q >> raw_subs.txt
                        sort -u raw_subs.txt -o unique_subs.txt
                        cat unique_subs.txt | httprobe -c 50 > live_hosts.txt
                        cat live_hosts.txt | aquatone -out "./aquatone_${'$'}DOMAIN"
                    """.trimIndent(),
                    githubUrl = "https://github.com/tomnomnom/httprobe",
                    learningTipMm = "Automate your recon process — ထပ်တလဲလဲ လုပ်ရသော Recon အဆင့်များကို Script ဖြင့် အလိုအလျောက် လုပ်ဆောင်ပါ။"
                )
            )
        ),
        FlowchartStep(
            id = "step_3",
            stepNumber = 3,
            branchLabel = "Deep JS Analysis",
            titleEn = "Step 3: JavaScript Recon",
            titleMm = "အဆင့် (၃) - JavaScript ဖိုင်များကို ခွဲခြမ်းစိတ်ဖြာခြင်း (JS Recon)",
            subtitleMm = "မူရင်း Flowchart ၇ ဆင့်: Unminify မလုပ်ဘဲ Known Endpoint မှတစ်ဆင့် Suffix နှင့် API Pattern များ ရှာဖွေနည်း",
            difficulty = DifficultyLevel.INTERMEDIATE,
            lessons = listOf(
                LessonItem(
                    id = "s3_l1",
                    stepNumber = 3,
                    titleEn = "Steps 1-2: Discover JS Files & Why Not Blindly Unminify",
                    titleMm = "အဆင့် ၁-၂။ JS ဖိုင်များ ရှာဖွေခြင်းနှင့် Unminify/Automated Tool များ အလွန်အကျွံ မသုံးရသည့်အကြောင်းရင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Cosmin သည် JS ဖိုင်များကို Unminify မလုပ်ဘဲ Context-driven approach ဖြင့် ကိုယ်တိုင်စစ်ဆေးပုံ။",
                    detailedExplanationMm = """
                        Flowchart အချက်အလက်: "Doesn't unminify or use automated tools → How to approach a javascript file?"
                        
                        • ဘာကြောင့် Automated JS-parsing tools တွေကိုချည်း အားမကိုးတာလဲ? Automated link finders (ဥပမာ LinkFinder) များသည် Noise (အမှိုက် strings) များစွာ ထုတ်ပေးပြီး Parameter context နှင့် Business logic ကို နားမလည်နိုင်ပါ။
                        • Unminify မလုပ်ဘဲ ဖတ်နည်း: Browser DevTools (Pretty Print `{}`) သို့မဟုတ် Text editor Search (`Ctrl+F`) ဖြင့် သင်သိပြီးသား Endpoint path ကို တိုက်ရိုက် ရှာဖွေခြင်းက ပိုမိုမြန်ဆန်တိကျသည်။
                    """.trimIndent(),
                    authorizedLabExercise = "Authorized Lab တစ်ခု၏ Network tab တွင် `/api/v1/profile` request ကိုတွေ့ပါက bundle.js ထဲတွင် `\"profile\"` သို့မဟုတ် `\"/api/v1/\"` ကို တိုက်ရိုက် Search လုပ်ကြည့်ပါ။"
                ),
                LessonItem(
                    id = "s3_l2",
                    stepNumber = 3,
                    titleEn = "Steps 3-5: Find Endpoint → Known Endpoint → Similar Suffixes",
                    titleMm = "အဆင့် ၃-၅။ Endpoint ရှာခြင်း → Known Endpoint ရှာခြင်း → Similar Suffixes ရှာဖွေခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Flowchart ၏ အဓိက JS Hunting ၃ ဆင့်: Known endpoint ကို Anchor အဖြစ်သုံးပြီး အနီးနားရှိ Hidden endpoints များ ဖော်ထုတ်နည်း။",
                    detailedExplanationMm = """
                        Flowchart တွင် အတိအကျဖော်ပြထားသော JS File စစ်ဆေးနည်း ၃ ဆင့်-
                        
                        • Step 1: Find an endpoint — Application ကို Browser/Burp ဖြင့် အသုံးပြုရင်း တကယ်ခေါ်နေသည့် Endpoint တစ်ခုကို ရှာပါ (ဥပမာ `/api/v2/user/settings`)။
                        • Step 2: Look for the already known endpoint in the javascript file — ထိုသိပြီးသား Endpoint string (`user/settings`) ကို JS ဖိုင်ထဲတွင် Search လုပ်ပါ။
                        • Step 3: Search for similar suffix — ထို Known endpoint ၏ ပတ်ဝန်းကျင် code block ထဲတွင် Developer များ ရေးထားလေ့ရှိသော ဆင်တူ Suffix/Prefix များကို လိုက်ရှာပါ (ဥပမာ `user/export`, `user/impersonate`, `user/billing-token`, `_internal`)။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        // Minified JS snippet example (Authorized Lab):
                        e.getProfile=function(t){return r.get("/api/v2/users/"+t+"/profile")}
                        // Searching "/api/v2/users/" reveals hidden sibling endpoints right next to it:
                        e.getAuditLogs=function(t){return r.get("/api/v2/users/"+t+"/audit-export?format=json")}
                    """.trimIndent(),
                    learningTipMm = "Know your target and start automating it."
                ),
                LessonItem(
                    id = "s3_l3",
                    stepNumber = 3,
                    titleEn = "Steps 6-7: API Endpoint Structures & Dev Naming Conventions",
                    titleMm = "အဆင့် ၆-၇။ API Endpoint Structure နှင့် Developer များ၏ အမည်ပေးပုံစည်းမျဉ်းများ",
                    difficulty = DifficultyLevel.ADVANCED,
                    summaryMm = "Developer များ Endpoint နှင့် Parameter များကို အမည်ပေးသည့် စည်းမျဉ်းများကို ဖမ်းမိပါက Unlisted endpoints များကို ခန့်မှန်းနိုင်ပုံ။",
                    detailedExplanationMm = """
                        Flowchart မှတ်ချက်: "*The devs of the target have rules/structures of naming their endpoints/parameters*"
                        
                        • Developer များသည် Consistent naming conventions (ဥပမာ camelCase vs snake_case, `/v1/resource/{uuid}/action`, `?include_deleted=true`) ကို အသုံးပြုကြသည်။
                        • ဥပမာ - JS ထဲတွင် `GET /api/v1/orgs/{orgId}/members` နှင့် `POST /api/v1/orgs/{orgId}/invites` ကို တွေ့ပါက `DELETE /api/v1/orgs/{orgId}/members/{userId}` သို့မဟုတ် `/api/v1/orgs/{orgId}/invoices` ရှိမရှိကို Logically စဉ်းစားစစ်ဆေးနိုင်သည်။
                        • Parameter naming များ (ဥပမာ `account_id`, `tenantId`, `redirect_uri`, `callbackUrl`) ကို မှတ်သားထားခြင်းဖြင့် IDOR နှင့် SSRF အတွက် အခွင့်အလမ်းများ ရရှိမည်။
                    """.trimIndent(),
                    authorizedLabExercise = "သင်လေ့လာနေသော Lab ၏ JS file ထဲမှ endpoint ၅ ခုကို စာရင်းပြုစုပြီး Prefix, Version, Resource noun နှင့် Query parameter naming convention ကို ခွဲခြားကြည့်ပါ။"
                )
            )
        ),
        FlowchartStep(
            id = "step_4",
            stepNumber = 4,
            branchLabel = "Post-Recon Triage",
            titleEn = "Step 4: Main Recon Workflow",
            titleMm = "အဆင့် (၄) - Recon ပြီးနောက် လုပ်ဆောင်ရမည့် အဓိက Workflow",
            subtitleMm = "တွေ့ရှိထားသော Assets များကို နားလည်ခြင်း၊ စီစဉ်ခြင်း၊ Attack Surface ခွဲခြားခြင်းနှင့် Duplicate ရှောင်ရှားခြင်း",
            difficulty = DifficultyLevel.INTERMEDIATE,
            lessons = listOf(
                LessonItem(
                    id = "s4_l1",
                    stepNumber = 4,
                    titleEn = "1-2. Understand Discovered Assets & Organize Endpoints",
                    titleMm = "၁-၂။ တွေ့ရှိထားသော Assets များကို နားလည်ခြင်းနှင့် Endpoints များ စနစ်တကျ စီစဉ်ခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Recon output များစွာထဲတွင် ပျောက်မသွားစေရန် Live hosts နှင့် Endpoints များကို Functional groups အလိုက် ခွဲခြားစုစည်းနည်း။",
                    detailedExplanationMm = """
                        Recon လုပ်ပြီးနောက် Subdomains ရာချီ၊ URL ထောင်ချီ ထွက်လာတတ်သည်။ မစီစဉ်ဘဲ စမ်းသပ်ပါက အချိန်ကုန်ပြီး Bug မတွေ့ဘဲ ဖြစ်တတ်သည်။
                        
                        1. Asset Categorization: Aquatone screenshots နှင့် httprobe output များကို ကြည့်ပြီး Marketing static sites များကို ဖယ်ထုတ်ကာ Web Apps, API Gateways, Admin Portals နှင့် Legacy Staging apps များကို ခွဲခြားပါ။
                        2. Endpoint Organization: Auth endpoints (login, signup, reset), User/Org management, File upload/export, Payment/Billing နှင့် Webhook endpoints ဟူ၍ Folder/Notes ခွဲထားပါ။
                    """.trimIndent(),
                    learningTipMm = "Burp Suite Target Site Map တွင် Scope filter ဖွင့်ထားပြီး Folder အလိုက် စစ်ဆေးပါ။"
                ),
                LessonItem(
                    id = "s4_l2",
                    stepNumber = 4,
                    titleEn = "3-5. Attack Surface, Prioritization & Useful vs Duplicate Findings",
                    titleMm = "၃-၅။ Attack Surface ခွဲခြားခြင်း၊ ဦးစားပေးရွေးချယ်ခြင်းနှင့် Useful vs Duplicate",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Bounty ရနိုင်ခြေမြင့်သော Attack surface ကို ရွေးချယ်နည်းနှင့် Non-impactful / Duplicate များကို ရှောင်ရှားနည်း။",
                    detailedExplanationMm = """
                        • Identify Attack Surfaces: Login မလိုဘဲ ဝင်နိုင်သော Public pages များထက် Authentication, Multi-tenant Role checks, Object IDs, File Upload နှင့် Server-side URL fetch များပါသော နေရာများက Attack Surface ပိုကြီးသည်။
                        • Prioritize Findings: 1) Broken Access Control / IDOR, 2) Sensitive Info Disclosure (Tokens, PII), 3) SSRF / Auth Bypass, 4) Stored/Reflected XSS တို့ကို ဦးစားပေးပါ။
                        • Useful vs Duplicate / Non-Impactful: Cosmin ၏ ပထမ ၃ လအတွေ့အကြုံအရ Missing SPF Record, Clickjacking on non-sensitive pages, Best-practice headers မပါခြင်းတို့သည် Out-of-scope သို့မဟုတ် Informative/Low bounty သာ ဖြစ်တတ်သည်။
                    """.trimIndent()
                )
            )
        ),
        FlowchartStep(
            id = "step_5",
            stepNumber = 5,
            branchLabel = "Proxy & Extensions",
            titleEn = "Step 5: Burp Suite Workflow & Plugins",
            titleMm = "အဆင့် (၅) - Burp Suite အသုံးပြုပုံနှင့် အရေးကြီး Plugins ၆ ခု",
            subtitleMm = "XSS မှလွဲ၍ Manual စစ်ဆေးခြင်း၊ Reflector Plugin နှင့် Burp Extensions အားလုံး",
            difficulty = DifficultyLevel.INTERMEDIATE,
            lessons = listOf(
                LessonItem(
                    id = "s5_l1",
                    stepNumber = 5,
                    titleEn = "Manual Testing Approach & Reflector for Reflected XSS",
                    titleMm = "XSS မှလွဲ၍ Manual စစ်ဆေးနည်းနှင့် Reflected XSS အတွက် Reflector Plugin",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Flowchart: 'He manually looks for every bug except for XSS → For XSS he uses a burp plugin called Reflector'",
                    detailedExplanationMm = """
                        Cosmin ၏ Burp Suite Workflow သည် အလွန်ရှင်းလင်းသည်-
                        
                        1. Manual Testing First: Logic bugs, IDORs, Auth flaws နှင့် API vulnerabilities များကို Automated scanner ဖြင့် မရှာဘဲ Burp Repeater တွင် Request/Response တစ်ခုချင်းစီကို ကိုယ်တိုင် (Manually) စစ်ဆေးသည်။
                        2. Automated XSS Detection via Reflector: XSS အတွက်မူ `Reflector` (https://github.com/elkokc/reflector) Burp Suite plugin ကို အသုံးပြုသည်။
                        3. Reflector အလုပ်လုပ်ပုံ (Authorized Lab): Browser မှ Request များ Burp Proxy ကို ဖြတ်သွားသည့်အခါ Reflector သည် Query/Body parameter တန်ဖိုးများ Response body ထဲတွင် ပြန်ပေါ် (Reflect) နေခြင်း ရှိမရှိ Passive စောင့်ကြည့်ပြီး Special characters (`\"`, `'`, `<`, `>`) များ Encode မလုပ်ဘဲ ထွက်လာပါက Reflected XSS ဖြစ်နိုင်ခြေကို Highlight ပြပေးသည်။
                    """.trimIndent(),
                    githubUrl = "https://github.com/elkokc/reflector",
                    authorizedLabExercise = "Authorized XSS Lab တစ်ခုတွင် Reflector plugin ဖွင့်ပြီး Search parameter (`?q=testref123`) ကို ဝင်ကြည့်ပါ။ ထို့နောက် `<` နှင့် `\"` များ Unencoded reflect ဖြစ်မဖြစ် စစ်ဆေးပါ။"
                ),
                LessonItem(
                    id = "s5_l2",
                    stepNumber = 5,
                    titleEn = "JSON Beautifier, Content-Type Converter & Authorize",
                    titleMm = "JSON Beautifier, Content-Type Converter နှင့် Authorize Extensions",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "API JSON များကို ဖတ်ရလွယ်အောင် ပြင်ခြင်း၊ XML/JSON format ပြောင်းစစ်ခြင်းနှင့် IDOR/BAC အလိုအလျောက်စစ်သော Authorize။",
                    detailedExplanationMm = """
                        1. JSON Beautifier: Minified ဖြစ်နေသော API JSON request/response များကို Burp Proxy/Repeater တွင် Indent များဖြင့် ရှင်းရှင်းလင်းလင်း မြင်ရစေသည်။
                        2. Content-Type Converter: `application/x-www-form-urlencoded` မှ `application/json` သို့မဟုတ် XML သို့ ပြောင်းလဲပေးသည်။ Backend parser က Content-Type ပြောင်းလိုက်ချိန်တွင် Validation bypass သို့မဟုတ် XXE ဖြစ်မဖြစ် စစ်ဆေးရာတွင် အသုံးဝင်သည်။
                        3. Authorize: IDOR နှင့် Broken Access Control ရှာဖွေရာတွင် မရှိမဖြစ် Plugin ဖြစ်သည်။ User A (Admin/Owner) ဖြင့် Browse လုပ်သမျှ Request တိုင်းကို User B (Low-privilege/Unauthenticated) ၏ Cookie/JWT Token ဖြင့် နောက်ကွယ်မှ အလိုအလျောက် Replay လုပ်ပြီး Access Control Bypass ရှိမရှိ အရောင်ခွဲပြပေးသည်။
                    """.trimIndent(),
                    githubUrl = "https://github.com/PortSwigger/autorize",
                    learningTipMm = "Authorize extension ကို ဖွင့်ထားပြီး High-privilege account ဖြင့် App feature အားလုံးကို နှိပ်ကြည့်ခြင်းသည် IDOR ရှာရန် အမြန်ဆုံးနည်းဖြစ်သည်။"
                ),
                LessonItem(
                    id = "s5_l3",
                    stepNumber = 5,
                    titleEn = "Upload Scanner, Reflector & Param Miner (SSRF Case Study)",
                    titleMm = "Upload Scanner, Reflector နှင့် Param Miner (SSRF တွေ့ရှိခဲ့ပုံ)",
                    difficulty = DifficultyLevel.ADVANCED,
                    summaryMm = "File upload စစ်ဆေးခြင်းနှင့် Param Miner ဖြင့် Hidden parameters ရှာရင်း SSRF တွေ့ရှိခဲ့သည့် Cosmin ၏ အတွေ့အကြုံ။",
                    detailedExplanationMm = """
                        4. Upload Scanner: Avatar, Document, CSV import စသည့် File upload feature များတွင် Extension bypass, MIME spoofing, Path traversal, Stored XSS (SVG) နှင့် Polyglot upload များကို စနစ်တကျ စစ်ဆေးပေးသည်။
                        5. Reflector - XSS: Passive & active parameter reflection checking ဖြင့် Reflected XSS များကို ဖမ်းယူပေးသည်။
                        6. Param Miner (James Kettle / PortSwigger): Burp BApp Store မှ ထိပ်တန်း Extension ဖြစ်ပြီး Request ထဲတွင် UI မှ မပြထားသော Hidden Query Parameters, Body Parameters နှင့် HTTP Headers (`X-Forwarded-Host`, `callback`, `url`, `debug`) များကို Cache-safe နည်းလမ်းဖြင့် ရှာဖွေပေးသည်။
                        
                        • Flowchart Highlight: "Once found SSRF with param-miner" — Cosmin သည် Param Miner ဖြင့် Hidden parameter တစ်ခုကို ရှာတွေ့ခဲ့ရာမှ Server-Side Request Forgery (SSRF) Bug ကြီးတစ်ခုကို ရှာဖွေတွေ့ရှိခဲ့ဖူးသည်။
                    """.trimIndent(),
                    githubUrl = "https://github.com/PortSwigger/param-miner",
                    codeOrCommandExample = """
                        # Burp Param Miner workflow:
                        Right-click Request -> Extensions -> Param Miner -> Guess params -> Guess query/header params
                        # Watch Burp Collaborator / Issue tab for hidden parameters like ?proxy_url= or X-Host
                    """.trimIndent()
                )
            )
        )
    )
}
