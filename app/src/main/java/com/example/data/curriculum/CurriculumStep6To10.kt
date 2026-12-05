package com.example.data.curriculum

object CurriculumStep6To10 {

    val steps: List<FlowchartStep> = listOf(
        FlowchartStep(
            id = "step_6",
            stepNumber = 6,
            branchLabel = "Favorite Bug Classes",
            titleEn = "Step 6: Vulnerability Hunting",
            titleMm = "အဆင့် (၆) - Vulnerability များ ရှာဖွေခြင်း (IDOR, Info Disclosure, SSRF, XSS, SPF, Hidden Params, API)",
            subtitleMm = "Cosmin ၏ အနှစ်သက်ဆုံး High-Impact Bug Classes များနှင့် Safe Validation မှ Professional Report ရေးသားပုံအထိ",
            difficulty = DifficultyLevel.ADVANCED,
            lessons = listOf(
                LessonItem(
                    id = "s6_l1",
                    stepNumber = 6,
                    titleEn = "Information Disclosure (High-Impact Favorite)",
                    titleMm = "Information Disclosure — အချက်အလက် ပေါက်ကြားမှု (အကြိုက်ဆုံး High-Impact Bug)",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Meaning, Cause, Detection, Safe Validation, Impact, Remediation နှင့် Report ရေးသားပုံ အပြည့်အစုံ။",
                    detailedExplanationMm = """
                        • Meaning: ခွင့်ပြုချက်မရှိသူများထံသို့ Sensitive data (PII, API keys, Internal stack traces, Private user records, Config backups) မတော်တဆ ပေါက်ကြားခြင်းဖြစ်သည်။
                        • How it occurs: Debug mode ဖွင့်ထားခြင်း၊ Over-fetching API responses (လိုအပ်သည်ထက် Database columns အကုန်ပြန်ပို့ခြင်း)၊ Public S3/JS configs သို့မဟုတ် Broken authorization checks ကြောင့် ဖြစ်ပွားသည်။
                        • How to identify: Burp Proxy history ထဲရှိ JSON responses များတွင် email, phone, token, internal_id, role များ ပါမပါ စစ်ဆေးပါ။ JS ဖိုင်များနှင့် Error responses များကိုလည်း စစ်ဆေးပါ။
                        • Safe validation: မိမိကိုယ်ပိုင် Test accounts ၂ ခုဖြင့်သာ စစ်ဆေးပါ။ အခြားသူများ၏ Data များစွာကို Bulk download မလုပ်ပါနှင့်။ Proof အဖြစ် Minimum 1 record (masked) ကိုသာ ပြပါ။
                        • Impact: Account Takeover (Tokens/Reset links ပေါက်ပါက)၊ GDPR/Privacy breach နှင့် Lateral movement တို့ ဖြစ်စေနိုင်သည်။
                        • Remediation: Response DTO/Serializer တွင် Explicit allowlist သုံးပြီး Public/Owner fields များကိုသာ Return ပြန်ပါ။ Production တွင် Stack traces ပိတ်ထားပါ။
                        • Professional Reporting: Endpoint, Auth state, ပေါက်ကြားသွားသော Sensitive fields များနှင့် Real-world attack scenario ကို တိကျစွာ ဖော်ပြပါ။
                    """.trimIndent(),
                    learningTipMm = "Most hackers and programs like IDORs and Info disclosures because of how impactful they are."
                ),
                LessonItem(
                    id = "s6_l2",
                    stepNumber = 6,
                    titleEn = "IDOR (Insecure Direct Object Reference)",
                    titleMm = "IDOR — အခြား User ၏ Object/Record များကို ဝင်ရောက်ကြည့်ရှုပြင်ဆင်နိုင်ခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Cosmin ၏ အဓိက Bounty အရင်းအမြစ်ဖြစ်သော IDOR ကို API များတွင် ရှာဖွေစစ်ဆေးပုံနှင့် Report ရေးနည်း။",
                    detailedExplanationMm = """
                        • Meaning: User-supplied identifier (`id=102`, `uuid`, `filename`) ကို Server က Authorization ("ဤ User သည် ထို Object ကို ပိုင်ဆိုင်သလား?") မစစ်ဆေးဘဲ တိုက်ရိုက် Access ပေးလိုက်ခြင်းဖြစ်သည်။
                        • How it occurs: Developer သည် Authentication (Login ဝင်ထားသလား) ကိုသာ စစ်ဆေးပြီး Object-level Authorization (BOLA) ကို မေ့လျော့ခြင်းကြောင့် ဖြစ်သည်။
                        • How to identify: 1) API endpoints (`Mostly APIs`) တွင် Numeric IDs, UUIDs, Emails, Slugs များပါသော Request တိုင်းကို မှတ်သားပါ။ 2) Account A ဖြင့် Resource ဖန်တီးပြီး ID ကို မှတ်ထားပါ။ 3) Account B ၏ Session/JWT ဖြင့် ထို ID ကို Authorize plugin သို့မဟုတ် Repeater ဖြင့် ခေါ်ကြည့်ပါ။
                        • Safe validation: Test Account A နှင့် Test Account B (မိမိပိုင် ၂ ခု) ကြားတွင်သာ စစ်ဆေးပါ။ Random real users များ၏ ID များကို Brute-force မလုပ်ပါနှင့်။
                        • Impact: PII ခိုးယူနိုင်ခြင်း၊ အခြား User ၏ Data များ ပြင်ဆင်/ဖျက်ဆီးနိုင်ခြင်း (Critical/High severity)။
                        • Remediation: Database query တိုင်းတွင် Owner/Tenant check (`WHERE id = :id AND owner_id = :currentUserId`) သို့မဟုတ် Policy middleware ထည့်သွင်းပါ။
                        • Professional Reporting: Account A & B setup, Exact HTTP request/response diff (sensitive data redacted) နှင့် Business impact ကို ရှင်းလင်းစွာ တင်ပြပါ။
                    """.trimIndent(),
                    codeOrCommandExample = """
                        GET /api/v2/invoices/49182 HTTP/1.1
                        Host: app.target-lab.local
                        Authorization: Bearer <USER_B_TOKEN>
                        # If server returns User A's invoice JSON -> Valid BOLA/IDOR!
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s6_l3",
                    stepNumber = 6,
                    titleEn = "SSRF (Server-Side Request Forgery) & Param Miner",
                    titleMm = "SSRF — Server မှတစ်ဆင့် Internal/External Request များ အတင်းအကျပ်ခေါ်ခိုင်းခြင်း",
                    difficulty = DifficultyLevel.ADVANCED,
                    summaryMm = "Param Miner ဖြင့် SSRF ရှာတွေ့ခဲ့သည့် Cosmin ၏ နည်းလမ်း၊ Safe OOB validation နှင့် Remediation။",
                    detailedExplanationMm = """
                        • Meaning: Attackers ပေးလိုက်သော URL/Host ကို Server က Validate မလုပ်ဘဲ Backend မှ တိုက်ရိုက် HTTP request လှမ်းခေါ်ခြင်းဖြစ်သည်။
                        • How it occurs: Webhook URLs, PDF generators, Avatar image URL fetchers, Proxy endpoints နှင့် Param Miner မှတွေ့သော Hidden parameters (`url`, `callback`, `dest`) များကြောင့် ဖြစ်သည်။
                        • How to identify: URL/Domain လက်ခံသော Parameter များနှင့် Param Miner မှတွေ့သော Hidden params များထဲသို့ Burp Collaborator / Controlled OOB listener domain ထည့်ပြီး DNS/HTTP callback ရမရ စစ်ဆေးပါ။
                        • Safe validation: Internal IP (`169.254.169.254`, `127.0.0.1`) များကို Cloud credentials ထုတ်ယူရန် အလွန်အကျွံ မစမ်းသပ်ပါနှင့်။ Out-of-band Collaborator ping သို့မဟုတ် Program scope ခွင့်ပြုသော Benign internal check ဖြင့်သာ Validate လုပ်ပါ။
                        • Impact: Internal network port scanning, Cloud metadata exposure, Internal admin APIs access။
                        • Remediation: Strict domain/IP allowlist, Private/Loopback/Link-local IP ranges ပိတ်ပင်ခြင်း (DNS rebinding ကာကွယ်မှုအပါအဝင်) နှင့် Redirect များကို Disable လုပ်ခြင်း။
                        • Professional Reporting: Collaborator DNS/HTTP interaction log, Vulnerable parameter name နှင့် Server IP header များကို ပြသပါ။
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s6_l4",
                    stepNumber = 6,
                    titleEn = "XSS (Cross-Site Scripting) & Reflector Plugin",
                    titleMm = "XSS — JavaScript Code ထိုးသွင်းတိုက်ခိုက်မှုနှင့် Reflector ဖြင့် ရှာဖွေခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Reflected/Stored/DOM XSS ဖြစ်ပွားပုံ၊ Safe PoC validation နှင့် Context-aware Output Encoding။",
                    detailedExplanationMm = """
                        • Meaning: Untrusted user input ကို Output encoding မလုပ်ဘဲ Browser HTML/JS context ထဲသို့ ပြန်ထည့်ပေးခြင်းကြောင့် JavaScript execute ဖြစ်သွားခြင်းဖြစ်သည်။
                        • How it occurs: Search query, Error messages, Profile bio, URL fragments (`location.hash`) တို့ကို HTML/DOM ထဲသို့ Unsafe (`innerHTML`) ဖြင့် ထည့်ခြင်း။
                        • How to identify: Cosmin ၏ Workflow အတိုင်း Burp Proxy + **Reflector** plugin ကို သုံးပြီး Unencoded characters (`<`, `>`, `\"`, `'`) ပြန်ထွက်သည့် Parameter များကို ရှာဖွေပါ။
                        • Safe validation: `alert(document.domain)` သို့မဟုတ် `console.log(document.domain)` ကဲ့သို့ Harmless PoC ကိုသာ မိမိ Browser တွင် ပြသပါ။ တကယ့် User session cookie များကို Exfiltrate မလုပ်ပါနှင့်။
                        • Impact: Session/Token theft (HttpOnly မပါပါက)၊ Victim ကိုယ်စား API actions များ လုပ်ဆောင်နိုင်ခြင်း။
                        • Remediation: Context-aware output encoding, Modern template/framework auto-escaping (React/Compose), Strict Content-Security-Policy (CSP) နှင့် `HttpOnly` cookies။
                        • Professional Reporting: Exact URL/Payload, Reflection context, CSP status နှင့် Execution screenshot ကို တင်ပြပါ။
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s6_l5",
                    stepNumber = 6,
                    titleEn = "Hidden Parameters (Param Miner) & Missing SPF Record",
                    titleMm = "Hidden Parameters ရှာဖွေခြင်းနှင့် Missing SPF Record (Non-Impactful ဥပမာ)",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Param Miner ဖြင့် Hidden attack surface ဖော်ထုတ်နည်းနှင့် Non-impactful bug များမှ ရုန်းထွက်နည်း။",
                    detailedExplanationMm = """
                        1. Hidden Parameters (High Value):
                           • Meaning: UI/Documentation တွင် မပါဝင်သော်လည်း Backend code က လက်ခံအလုပ်လုပ်နေသော Query/Body/Header parameters (`?debug=true`, `?admin=1`, `?callback=...`, `X-Forwarded-Host`)။
                           • How to identify: Burp Param Miner extension ကို Run ပြီး Response length/status/reflection ကွာခြားမှုကို စစ်ဆေးပါ။
                           • Impact: Hidden SSRF, Cache poisoning, Privilege bypass, Debug info leak။
                        
                        2. Missing SPF Record (Low / Non-Impactful Example from Notes):
                           • Flowchart မှတ်ချက်: "First valid bug after 3 months but not so impactful (Bounty less than 100$) — some non impactful bugs reported example: missing SPF record"
                           • Meaning: Email domain DNS TXT record တွင် SPF (Sender Policy Framework) မပါခြင်း သို့မဟုတ် `~all` / `?all` ဖြစ်နေခြင်း။
                           • ဘာကြောင့် Program အများစုက Out-of-scope / Informative ပေးတာလဲ? Modern mail providers များက DKIM/DMARC နှင့် Spam filters များ သုံးနေပြီဖြစ်၍ Impact နည်းပါးသောကြောင့် ဖြစ်သည်။ အစပိုင်းတွင် လေ့လာရန်သာ ကောင်းသော်လည်း နောက်ပိုင်းတွင် Impactful bugs (IDOR, Info Disclosure, SSRF) များကိုသာ အာရုံစိုက်သင့်သည်။
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s6_l6",
                    stepNumber = 6,
                    titleEn = "API Vulnerabilities (Mostly APIs)",
                    titleMm = "API Vulnerabilities — ခေတ်သစ် Bug Bounty ၏ အဓိကပစ်မှတ် API များ",
                    difficulty = DifficultyLevel.ADVANCED,
                    summaryMm = "Flowchart: 'Favorite Bug Classes: Info disclosure and IDORs → How to look for them? → Mostly APIs'",
                    detailedExplanationMm = """
                        Cosmin ၏ အဆိုအရ High-impact IDOR နှင့် Information Disclosure အများစုသည် Classic HTML pages များထက် **API Endpoints** (`/api/`, `/graphql`, `/v1/`, `/v2/`) များတွင် အများဆုံး တွေ့ရသည်။
                        
                        • Common API Vulnerability Patterns:
                          1. Broken Object Level Authorization (BOLA / IDOR) — Endpoint path/body ထဲရှိ ID ပြောင်းရုံဖြင့် အခြား User data ရခြင်း။
                          2. Excessive Data Exposure — API JSON response ထဲတွင် UI မှ မပြသော်လည်း Sensitive fields (`passwordHash`, `ssn`, `secretToken`) ပါဝင်နေခြင်း။
                          3. Broken Function Level Authorization (BFLA) — ပုံမှန် User token ဖြင့် Admin endpoint (`/api/v1/admin/users`) ကို ခေါ်နိုင်ခြင်း။
                          4. Mass Assignment — JSON body ထဲသို့ `{"role":"admin","verified":true}` ထည့်ပို့လိုက်ရာ Server က တိုက်ရိုက် Database သို့ Save လုပ်လိုက်ခြင်း။
                        • Safe Validation & Remediation: Test accounts ၂ ခုသုံးပြီး Least-privilege role checks, Strict input DTO allowlisting နှင့် GraphQL/REST rate-limiting များဖြင့် ကာကွယ်ရမည်။
                    """.trimIndent()
                )
            )
        ),
        FlowchartStep(
            id = "step_7",
            stepNumber = 7,
            branchLabel = "API Mastery",
            titleEn = "Step 7: API & Endpoint Analysis",
            titleMm = "အဆင့် (၇) - API နှင့် Endpoint ဖွဲ့စည်းပုံ ခွဲခြမ်းစိတ်ဖြာခြင်း",
            subtitleMm = "Endpoint structures, Dev naming conventions, Parameters, AuthN vs AuthZ နှင့် HTTP Request/Response လေ့ကျင့်ခန်းများ",
            difficulty = DifficultyLevel.ADVANCED,
            lessons = listOf(
                LessonItem(
                    id = "s7_l1",
                    stepNumber = 7,
                    titleEn = "1-3. Endpoint Structures, Dev Naming Conventions & Parameters",
                    titleMm = "၁-၃။ Endpoint Structure များ၊ Dev Naming Rules နှင့် Parameters ခွဲခြမ်းစိတ်ဖြာခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Flowchart: 'Also make sure to learn the structure of the endpoints' & 'The devs of the target have rules/structures of naming their endpoints/parameters'",
                    detailedExplanationMm = """
                        Target application တစ်ခု၏ API တစ်ခုလုံးကို Map ထုတ်နိုင်ရန် Developer များ၏ အမည်ပေးပုံစနစ်ကို နားလည်ရမည်-
                        
                        1. Endpoint Structure Breakdown:
                           `https://api.target.local/v2/organizations/{org_id}/projects/{project_id}/members?role=admin&include=tokens`
                           • Version: `/v1/`, `/v2/`, `/internal/` (v1 ဟောင်းများတွင် Security fix မပါတတ်ပါ!)
                           • Resource Hierarchy: Parent (`/organizations/{org_id}`) → Child (`/projects/{project_id}`)
                           • Action Suffixes: `/export`, `/invite`, `/archive`, `/impersonate`, `/bulk`
                        2. Dev Naming Conventions:
                           • အကယ်၍ Developer က `GET /api/v1/user_profile` နှင့် `POST /api/v1/update_email` ဟု `snake_case` သုံးပါက နောက်ထပ် Endpoint များသည်လည်း `delete_account`, `export_data`, `reset_api_key` ကဲ့သို့ ဖြစ်နေနိုင်သည်။
                        3. Parameters Classification:
                           • Path params (`/users/1045`) → IDOR စစ်ဆေးရန်
                           • Query params (`?sort=`, `?redirect_url=`, `?filter=`) → SQLi, Open Redirect, SSRF, XSS စစ်ဆေးရန်
                           • JSON Body params (`{"is_admin":true}`) → Mass Assignment စစ်ဆေးရန်
                    """.trimIndent(),
                    codeOrCommandExample = """
                        POST /api/v2/orgs/org_912/members/invite HTTP/1.1
                        Content-Type: application/json
                        Authorization: Bearer <MEMBER_JWT>

                        {
                          "email": "tester@lab.local",
                          "role": "owner",
                          "bypass_approval": true
                        }
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s7_l2",
                    stepNumber = 7,
                    titleEn = "4-6. API Functionality, Interesting Endpoints & AuthN vs AuthZ",
                    titleMm = "၄-၆။ API Functionality, စိတ်ဝင်စားဖွယ် Endpoints နှင့် AuthN vs AuthZ ကွာခြားချက်",
                    difficulty = DifficultyLevel.ADVANCED,
                    summaryMm = "Authentication (မည်သူနည်း) နှင့် Authorization (ဘာလုပ်ပိုင်ခွင့်ရှိသနည်း) ကွာခြားချက်နှင့် High-value API endpoints များ။",
                    detailedExplanationMm = """
                        4. Study API Functionality: Endpoint တစ်ခုချင်းစီသည် Business flow ထဲတွင် မည်သည့်အလုပ်လုပ်သနည်း (State transitions: Pending → Approved → Paid) ကို နားလည်အောင် လေ့လာပါ။
                        5. Interesting API Endpoints to Hunt:
                           • Multi-step workflows (`/checkout/confirm`, `/2fa/verify`, `/invite/accept`)
                           • Export/Report generators (`/reports/pdf`, `/export.csv`) — Info disclosure & SSRF ဖြစ်လွယ်သည်
                           • Role/Billing endpoints (`/billing/plan`, `/admin/impersonate`, `/api-keys`)
                           • Version mismatches (`/v1/` vs `/v2/` — v2 တွင် AuthZ စစ်သော်လည်း v1 တွင် မေ့နေတတ်သည်)
                        6. Authentication (AuthN) vs Authorization (AuthZ):
                           • Authentication (AuthN): "သင်ဘယ်သူလဲ?" (JWT, Session Cookie, API Key မှန်မမှန် စစ်ခြင်း)။
                           • Authorization (AuthZ): "သင်ဘာလုပ်ခွင့်ရှိသလဲ?" (User A သည် Org B ၏ Invoice ကို ကြည့်ခွင့်/ဖျက်ခွင့် ရှိမရှိ စစ်ခြင်း)။ Bug Bounty တွင် IDOR/BAC အများစုမှာ AuthN အောင်မြင်ပြီး AuthZ မစစ်မိသော နေရာများတွင် ဖြစ်ပွားသည်။
                    """.trimIndent(),
                    authorizedLabExercise = "Sample Lab Exercise: `GET /api/v1/reports/1001` နှင့် `GET /api/v2/reports/1001` နှစ်ခုလုံးကို Low-privilege token ဖြင့် နှိုင်းယှဉ်စစ်ဆေးပြီး Legacy version discrepancy ရှိမရှိ မှတ်တမ်းတင်ပါ။"
                )
            )
        ),
        FlowchartStep(
            id = "step_8",
            stepNumber = 8,
            branchLabel = "Execution Strategy",
            titleEn = "Step 8: Bug Hunting Strategy",
            titleMm = "အဆင့် (၈) - လက်တွေ့ Bug ရှာဖွေရေး မဟာဗျူဟာ (Strategy)",
            subtitleMm = "ffuf/dirsearch များ မလိုအပ်ဘဲ မသုံးခြင်း၊ Target ကို ကိုယ်တိုင်နားလည်ခြင်းနှင့် Live Events ချဉ်းကပ်နည်း",
            difficulty = DifficultyLevel.ADVANCED,
            lessons = listOf(
                LessonItem(
                    id = "s8_l1",
                    stepNumber = 8,
                    titleEn = "Avoid Unnecessary Fuzzing & Manual Target Comprehension",
                    titleMm = "မလိုအပ်သော Fuzzing (ffuf/dirsearch) ရှောင်ရှားခြင်းနှင့် Manual စစ်ဆေးခြင်း",
                    difficulty = DifficultyLevel.INTERMEDIATE,
                    summaryMm = "Flowchart: 'He doesn't use ffuf or dirsearch mostly just burp' — Noise မဖြစ်စေဘဲ Smart hunting လုပ်နည်း။",
                    detailedExplanationMm = """
                        Flowchart မှတ်ချက်: "He doesn't use ffuf or dirsearch mostly just burp"
                        
                        • ဘာကြောင့် Directory Fuzzing (ffuf/dirsearch) ကို အမြဲမသုံးတာလဲ?
                          1. WAF blocks & Rate limits: Bruteforce fuzzing သည် Target WAF ကို Trigger ဖြစ်စေပြီး သင်၏ IP Block ခံရတတ်သည်။
                          2. Disorganization: Random brute-force outputs ထက် Application ၏ JS files နှင့် Burp proxy history ထဲရှိ Real features များကို နားလည်အောင် ဖတ်ခြင်းက ပိုမိုတိကျသော High-impact bugs များ ရရှိစေသည်။
                        • Where Automation IS Useful: Horizontal recon (Subfinder/httprobe) နှင့် JS file monitoring ကဲ့သို့ Asset discovery တွင်သာ Automation ကို သုံးပြီး Vulnerability hunting ကိုမူ Manual + Burp (Authorize, Reflector, Param Miner) ဖြင့် လုပ်ဆောင်ပါ။
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s8_l2",
                    stepNumber = 8,
                    titleEn = "Approaching New Targets & Live Hacking Events (3-Task List)",
                    titleMm = "Target အသစ်နှင့် Live Hacking Events များတွင် ချဉ်းကပ်နည်း (Task ၃ ခု)",
                    difficulty = DifficultyLevel.ADVANCED,
                    summaryMm = "Flowchart: 1. Goes Through API, 2. Goes Through Each Function (login, signup), 3. Reads Documentation → Function Interactions!",
                    detailedExplanationMm = """
                        မိမိ မရင်းနှီးသေးသော Target အသစ်တစ်ခု (သို့မဟုတ် Live Hacking Event) သို့ ရောက်သည့်အခါ Cosmin အသုံးပြုသော Task List ၃ ခု-
                        
                        1. Goes Through API: Burp ဖွင့်ထားပြီး Application ခေါ်သမျှ API calls များကို ကြည့်ရှုစုစည်းပါ။
                        2. Goes Through Each Function (login, signup, settings, roles, billing): User တစ်ယောက်အနေဖြင့် Feature တိုင်းကို အစအဆုံး ကိုယ်တိုင် သုံးကြည့်ပါ။
                        3. Reads Documentation: Target ၏ Public API Docs, Help Center, Developer guides များကို အသေးစိတ် ဖတ်ပါ။
                        
                        • The Secret Insight: "When he is done with all the site functions he sees how they work with each other and thats where most bugs are!" — Feature တစ်ခုချင်းစီ မည်သို့ အပြန်အလှန် ချိတ်ဆက်အလုပ်လုပ်သနည်း (ဥပမာ Signup + Invite + Billing + Role change) ကို မြင်လာချိန်တွင် Logic Bugs နှင့် IDOR များ အများဆုံး တွေ့ရတတ်သည်။
                        • Public Disclosures: HackerOne Hacktivity မှ Same target သို့မဟုတ် Similar tech stack reports များကို လေ့လာပြီး Impactful bugs များပေါ်တွင်သာ အာရုံစိုက်ပါ။
                    """.trimIndent()
                )
            )
        ),
        FlowchartStep(
            id = "step_9",
            stepNumber = 9,
            branchLabel = "Schedule & Sustainability",
            titleEn = "Step 9: Daily Learning Schedule",
            titleMm = "အဆင့် (၉) - နေ့စဉ် လေ့လာမှုအချိန်ဇယားနှင့် Burnout ကာကွယ်ခြင်း",
            subtitleMm = "မူရင်း Interview မှတ်တမ်းပါ 8 AM–2 PM / 11 AM–5 PM (~9 Hours/Day) အချိန်ဇယားနှင့် စိတ်ပန်းနွမ်းနယ်မှု (Burnout) စီမံခန့်ခွဲနည်း",
            difficulty = DifficultyLevel.BEGINNER,
            lessons = listOf(
                LessonItem(
                    id = "s9_l1",
                    stepNumber = 9,
                    titleEn = "Cosmin's Hunting Schedule (~9 Hours/Day) & Sustainable Routine",
                    titleMm = "နေ့စဉ် အချိန်ဇယား (8 AM–2 PM, 11 AM–5 PM / ~9 Hours) နှင့် ရေရှည်တည်တံ့သော စနစ်",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "နေ့စဉ် Focus hours သတ်မှတ်နည်းနှင့် ကျောင်းသား/အလုပ်သမားများအတွက် ညှိနှိုင်းအသုံးပြုနည်း။",
                    detailedExplanationMm = """
                        မူရင်း Interview Notes တွင် ဖော်ပြထားသော Cosmin ၏ Hacking Schedule:
                        
                        • Focus Blocks: `8 AM – 2 PM` (မနက်ပိုင်း Deep Work) / `11 AM – 5 PM` (နေ့လယ်ပိုင်း Testing & Recon) — စုစုပေါင်း တစ်နေ့လျှင် ~9 hours per day (မှတ်တမ်းမူရင်း: 8AM - 2-5PM / 11AM - 8PM ~9 hours a day)။
                        • အချိန်ပိုင်း လေ့လာသူများအတွက် အကြံပြုချက်: သင်သည် အလုပ်တစ်ဖက် သို့မဟုတ် ကျောင်းတစ်ဖက် ရှိပါက ၉ နာရီ ပြည့်အောင် လုပ်ရန် မလိုပါ။ တစ်နေ့လျှင် ၂-၃ နာရီကို Focused deep-work block (ဖုန်း/Social media ပိတ်ပြီး Reading + Burp practice) အဖြစ် နေ့စဉ် မှန်မှန် လုပ်ဆောင်ခြင်းက ပိုမိုထိရောက်သည်။
                        
                        • နမူနာ နေ့စဉ် Study Block (Sustainable):
                          - Block 1 (30%): H1 Hacktivity / Disclosures / Write-ups ဖတ်ရှုခြင်း
                          - Block 2 (50%): Authorized Lab / Target Manual Hunting + JS Recon
                          - Block 3 (20%): Notes ရေးခြင်း၊ Recon scripts update လုပ်ခြင်း
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s9_l2",
                    stepNumber = 9,
                    titleEn = "Managing Burnout & Knowing When to Step Back",
                    titleMm = "Burnout ဖြစ်ခြင်းကို ရှောင်ရှားနည်းနှင့် နားချိန်ယူတတ်ခြင်း",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "Flowchart: 'Except when he has a burnout or doesn't feel like hunting' — 'Hunting too much burns you out and when you are burnt out you will not be productive'",
                    detailedExplanationMm = """
                        Cosmin ၏ အရေးကြီးဆုံး သတိပေးချက်တစ်ခုမှာ **Burnout** အကြောင်းဖြစ်သည်-
                        
                        • "Except when he has a burnout or doesn't feel like hunting" — စိတ်မပါသည့်နေ့ သို့မဟုတ် ပင်ပန်းနွမ်းနယ်နေချိန်တွင် အတင်းမရှာဘဲ နားလိုက်ပါ။
                        • "Hunting too much burns you out and when you are burnt out you will not be productive" — အလွန်အကျွံ Bug ရှာခြင်းသည် ဦးနှောက်ကို ပင်ပန်းစေပြီး Creative thinking ကို ကျဆင်းစေသဖြင့် Bug များကို မြင်နိုင်စွမ်း ပျောက်ဆုံးသွားတတ်သည်။
                        • Burnout ကာကွယ်နည်း:
                          1. တစ်ပတ်လျှင် အနည်းဆုံး ၁-၂ ရက် Screen မှ လုံးဝနားပါ။
                          2. Bounty မရသေးသည့် ရက်သတ္တပတ်များတွင် Outcome ($$) ထက် Process (အသစ်တစ်ခု သင်ယူနိုင်ခြင်း) ကိုသာ တိုင်းတာပါ။
                          3. အိပ်ချိန်၊ ကိုယ်လက်လှုပ်ရှားမှုနှင့် စိတ်အပန်းဖြေချိန်ကို မပျက်မကွက် ထားရှိပါ။
                    """.trimIndent(),
                    learningTipMm = "Hunting too much burns you out, and when you are burnt out you will not be productive."
                )
            )
        ),
        FlowchartStep(
            id = "step_10",
            stepNumber = 10,
            branchLabel = "All 9 Interview Tips",
            titleEn = "Step 10: Complete Learning Tips",
            titleMm = "အဆင့် (၁၀) - Flowchart ပါ အကြံပြုချက် (၉) ချက်လုံး အနှစ်ချုပ်",
            subtitleMm = "Nahamsec Stream Interview Notes #22 Cloud Bubbles များထဲမှ Learned Tips နှင့် Tips for New Bug Hunters အားလုံး",
            difficulty = DifficultyLevel.BEGINNER,
            lessons = listOf(
                LessonItem(
                    id = "s10_l1",
                    stepNumber = 10,
                    titleEn = "Tips 1–5: Self-Taught, Google, Automation, Target Mastery & Top Bugs",
                    titleMm = "အကြံပြုချက် (၁–၅) - ကိုယ်တိုင်သင်ယူမှု၊ Google၊ Automation နှင့် Impactful Bugs",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "မူရင်း Flowchart Cloud Tips ၅ ခုလုံး၏ အသေးစိတ် ရှင်းလင်းချက်။",
                    detailedExplanationMm = """
                        1. "Being self-taught is possible."
                           → တက္ကသိုလ် Security ဘွဲ့ သို့မဟုတ် OSCP မရှိလည်း ကိုယ်တိုင်ကြိုးစားလေ့လာရုံဖြင့် Top-30 Hacker ဖြစ်နိုင်သည်။
                        
                        2. "Google is always your best friend."
                           → Error message တိုင်း၊ Technology တိုင်းနှင့် Exploit pattern တိုင်းကို Google တွင် ရှာဖွေလေ့လာပါ။
                        
                        3. "Automate your recon process."
                           → Subfinder, Assetfinder, Findomain, sort -u, httprobe တို့ကို Script တစ်ခုတည်းဖြင့် ချိတ်ဆက်ပြီး အချိန်ကုန်သက်သာအောင် လုပ်ပါ။
                        
                        4. "Know your target and start automating it."
                           → Target တစ်ခုကို သေချာနားလည်လာပြီးနောက် ထို Target ၏ JS ဖိုင်များနှင့် Subdomains အသစ်များကို Monitor လုပ်သော Custom script များ တည်ဆောက်ပါ။
                        
                        5. "Most impactful bugs are often IDORs and information disclosures."
                           → Complexity မြင့်သော RCE များထက် API များပေါ်မှ IDOR နှင့် Info Disclosure များက ရှာဖွေရပိုလွယ်ပြီး Program များကလည်း Bounty ကောင်းကောင်း ပေးကြသည်။
                    """.trimIndent()
                ),
                LessonItem(
                    id = "s10_l2",
                    stepNumber = 10,
                    titleEn = "Tips 6–9: Endpoints, Competition, Patience & Continuous Reading",
                    titleMm = "အကြံပြုချက် (၆–၉) - Endpoint Structures၊ ယှဉ်ပြိုင်မှု၊ စိတ်ရှည်မှုနှင့် အမြဲဖတ်ရှုခြင်း",
                    difficulty = DifficultyLevel.BEGINNER,
                    summaryMm = "Flowchart ၏ အောက်ခြေရှိ Tips for New Bug Hunters နှင့် Endpoint structure အကြံပြုချက်များ။",
                    detailedExplanationMm = """
                        6. "Learn endpoint structures."
                           → ("Also make sure to learn the structure of the endpoints") Developer များ Endpoint နှင့် Parameter အမည်ပေးပုံကို လေ့လာခြင်းဖြင့် Hidden endpoints များကို ခန့်မှန်းနိုင်မည်။
                        
                        7. "Bug bounty is hard and competitive — but if you work hard it pays off."
                           → ယှဉ်ပြိုင်မှု ပြင်းထန်သော်လည်း စနစ်တကျ အလုပ်ကြိုးစားပါက ရေရှည်တွင် အကျိုးအမြတ် သေချာပေါက် ရရှိမည်။
                        
                        8. "Be patient because learning has a steep learning curve."
                           → ("Know that this will take a long time and be ready to invest that time ... it's a really steep learning curve") ပထမ ၃-၅ လတွင် Valid/Impactful bug မတွေ့သေးသော်လည်း စိတ်ရှည်ရှည်ဖြင့် အချိန်ရင်းနှီးမြှုပ်နှံပါ။
                        
                        9. "Read everything and continuously improve."
                           → Write-ups, H1 Hacktivity, Documentation နှင့် Security Twitter များကို နေ့စဉ်မပြတ် ဖတ်ရှုပြီး မိမိ၏ Skills ကို အမြဲမြှင့်တင်နေပါ။
                    """.trimIndent(),
                    learningTipMm = "Read everything — ဖတ်ရှုလေ့လာမှု မရပ်တန့်ခြင်းသည် အကောင်းဆုံး ရင်းနှီးမြှုပ်နှံမှု ဖြစ်သည်။"
                )
            )
        )
    )
}
