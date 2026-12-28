package com.example.data.content

import com.example.data.model.AppLanguage

data class BilingualOption(
    val id: String,
    val en: String,
    val ml: String,
    val enSub: String = "",
    val mlSub: String = "",
    val tagEn: String = "",
    val tagMl: String = ""
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.MALAYALAM) ml else en
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.MALAYALAM) mlSub else enSub
    fun tag(lang: AppLanguage): String = if (lang == AppLanguage.MALAYALAM) tagMl else tagEn
}

data class CareerTrackOption(
    val id: String,
    val en: String,
    val ml: String,
    val enSub: String,
    val mlSub: String,
    val salaryBand: String,
    val growthTagEn: String,
    val growthTagMl: String,
    val streamHint: String
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.MALAYALAM) ml else en
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.MALAYALAM) mlSub else enSub
    fun growthTag(lang: AppLanguage): String = if (lang == AppLanguage.MALAYALAM) growthTagMl else growthTagEn
}

object PlanningCatalog {
    val stages = listOf(
        BilingualOption("10th Class", "10th Class Student", "പത്താം ക്ലാസ് വിദ്യാർത്ഥി"),
        BilingualOption("Plus Two", "Plus One / Plus Two", "പ്ലസ് വൺ / പ്ലസ് ടു"),
        BilingualOption("College", "College Student", "കോളേജ് വിദ്യാർത്ഥി"),
        BilingualOption("Graduate", "Graduate / Job Seeker", "ബിരുദധാരി"),
        BilingualOption("Working", "Young Professional", "ജോലിക്കാരൻ / പ്രൊഫഷണൽ")
    )

    val tenthBoards = listOf(
        BilingualOption("Kerala SSLC", "Kerala State (SSLC)", "കേരള സ്റ്റേറ്റ് (SSLC)"),
        BilingualOption("CBSE", "CBSE", "സി.ബി.എസ്.ഇ (CBSE)"),
        BilingualOption("ICSE", "ICSE / ISC", "ഐ.സി.എസ്.ഇ (ICSE)"),
        BilingualOption("NIOS / Open", "NIOS / Open School", "എൻ.ഐ.ഒ.എസ് / ഓപ്പൺ"),
        BilingualOption("IGCSE / IB", "IGCSE / IB", "ഐ.ജി.സി.എസ്.ഇ / ഐ.ബി")
    )

    val tenthStreams = listOf(
        BilingualOption(
            "science_cs",
            "Science + Computer Science",
            "സയൻസ് + കമ്പ്യൂട്ടർ സയൻസ്",
            "Best for AI, Engineering, Tech & Space",
            "എ.ഐ, എൻജിനീയറിങ്, ടെക് മേഖലകൾക്ക് മികച്ചത്",
            "High Demand",
            "ഉയർന്ന ഡിമാൻഡ്"
        ),
        BilingualOption(
            "science_bio",
            "Science + Biology",
            "സയൻസ് + ബയോളജി",
            "Best for Medicine, Biotech & Research",
            "മെഡിസിൻ, ബയോടെക്, ഗവേഷണത്തിന്",
            "Top Track",
            "പ്രധാന ട്രാക്ക്"
        ),
        BilingualOption(
            "commerce",
            "Commerce + CS / Maths",
            "കൊമേഴ്‌സ് + സി.എസ് / മാത്‌സ്",
            "Best for Finance, CA, Business & Startup",
            "ഫിനാൻസ്, സി.എ, ബിസിനസ്, സ്റ്റാർട്ടപ്പ്",
            "Wealth Focus",
            "ധനകാര്യം"
        ),
        BilingualOption(
            "humanities",
            "Humanities / Arts",
            "ഹ്യുമാനിറ്റീസ് / ആർട്സ്",
            "Best for Law, Civil Services, Design & Media",
            "നിയമം, സിവിൽ സർവീസ്, ഡിസൈൻ, മീഡിയ",
            "Leadership",
            "നേതൃത്വം"
        ),
        BilingualOption(
            "polytechnic",
            "Polytechnic Diploma",
            "പോളിടെക്നിക് ഡിപ്ലോമ",
            "Hands-on technical engineering early track",
            "വേഗത്തിലുള്ള പ്രായോഗിക എൻജിനീയറിങ് പഠനം",
            "Skill First",
            "സ്കിൽ പ്രാധാന്യം"
        ),
        BilingualOption(
            "iti_vocational",
            "ITI / VHSE / Vocational",
            "ഐ.ടി.ഐ / വി.എച്ച്.എസ്.ഇ",
            "Fast job-ready trades, robotics & EV tech",
            "വേഗത്തിൽ ജോലി നേടാവുന്ന തൊഴിൽ പഠനം",
            "Fast Track",
            "വേഗത്തിലുള്ള പാത"
        )
    )

    val tenthSubjects = listOf(
        BilingualOption("maths", "Mathematics", "ഗണിതം"),
        BilingualOption("physics", "Physics", "ഭൗതികശാസ്ത്രം"),
        BilingualOption("chemistry", "Chemistry", "രസതന്ത്രം"),
        BilingualOption("biology", "Biology", "ജീവശാസ്ത്രം"),
        BilingualOption("cs", "Computer Science", "കമ്പ്യൂട്ടർ സയൻസ്"),
        BilingualOption("english", "English", "ഇംഗ്ലീഷ്"),
        BilingualOption("malayalam", "Malayalam", "മലയാളം"),
        BilingualOption("social", "Social Science", "സാമൂഹികശാസ്ത്രം"),
        BilingualOption("economics", "Economics", "സാമ്പത്തികശാസ്ത്രം"),
        BilingualOption("art", "Art & Design", "ചിത്രകല & ഡിസൈൻ")
    )

    val educationPaths = listOf(
        BilingualOption("btech", "B.Tech / B.E. Engineering", "ബി.ടെക് / എൻജിനീയറിങ്", "CS, AI, Robotics, Mechanical, Aero", "കമ്പ്യൂട്ടർ, എ.ഐ, റോബോട്ടിക്സ്, മെക്കാനിക്കൽ"),
        BilingualOption("mbbs", "MBBS / BDS / Medical", "എം.ബി.ബി.എസ് / മെഡിക്കൽ", "Doctor, Surgeon, Dentistry, Research", "ഡോക്ടർ, സർജൻ, ഡെന്റൽ, ഗവേഷണം"),
        BilingualOption("bca_bsc", "BCA / B.Sc Data & AI", "ബി.സി.എ / ബി.എസ്‌.സി ഡാറ്റ & എ.ഐ", "Software, Cloud, Cybersecurity, AI", "സോഫ്റ്റ്‌വെയർ, ക്ലൗഡ്, സൈബർ സെക്യൂരിറ്റി"),
        BilingualOption("bcom_ca", "B.Com / CA / BBA / Finance", "ബി.കോം / സി.എ / ബി.ബി.എ", "Chartered Accountant, FinTech, MBA", "ചാർട്ടേഡ് അക്കൗണ്ടന്റ്, ഫിൻടെക്, എം.ബി.എ"),
        BilingualOption("design_arch", "B.Des / B.Arch / Media", "ബി.ഡെസ് / ബി.ആർക്ക് / മീഡിയ", "UI/UX, Architecture, Film & Animation", "യു.ഐ/യു.എക്സ്, ആർക്കിടെക്ചർ, ഫിലിം"),
        BilingualOption("law_upsc", "BA LLB / Civil Services Prep", "നിയമം (LLB) / സിവിൽ സർവീസ്", "Advocate, Judge, IAS, IPS, IFS", "അഡ്വക്കേറ്റ്, ജഡ്ജ്, ഐ.എ.എസ്, ഐ.പി.എസ്"),
        BilingualOption("aviation", "Aviation / Marine / Defence", "ഏവിയേഷൻ / മറൈൻ / ഡിഫൻസ്", "Pilot, Merchant Navy, NDA Officer", "പൈലറ്റ്, മർച്ചന്റ് നേവി, എൻ.ഡി.എ ഓഫീസർ"),
        BilingualOption("skill_diploma", "Global Skill Diploma / Certs", "ഗ്ലോബൽ സ്കിൽ ഡിപ്ലോമ", "Fast-track coding, EV, Healthcare tech", "കോഡിംഗ്, ഇ.വി, ഹെൽത്ത്‌കെയർ സ്കിൽ")
    )

    val educationRegions = listOf(
        BilingualOption("kerala", "Top Colleges in Kerala", "കേരളത്തിലെ മികച്ച കോളേജുകൾ"),
        BilingualOption("india", "National (IIT / AIIMS / NIT)", "ദേശീയ സ്ഥാപനങ്ങൾ (IIT/AIIMS/NIT)"),
        BilingualOption("abroad_eu_uk", "Study Abroad (UK / Europe)", "വിദേശ പഠനം (UK / യൂറോപ്പ്)"),
        BilingualOption("abroad_us_ca", "Study Abroad (US / Canada)", "വിദേശ പഠനം (US / കാനഡ)"),
        BilingualOption("abroad_gulf_apac", "Dubai / Singapore / Japan", "ദുബായ് / സിംഗപ്പൂർ / ജപ്പാൻ"),
        BilingualOption("hybrid_online", "Global Online / Hybrid", "ഗ്ലോബൽ ഓൺലൈൻ / ഹൈബ്രിഡ്")
    )

    val entranceExams = listOf(
        BilingualOption("jee", "JEE Main & Advanced", "JEE മെയിൻ & അഡ്വാൻസ്ഡ്"),
        BilingualOption("neet", "NEET UG", "NEET യു.ജി"),
        BilingualOption("keam", "KEAM Kerala", "കീം (KEAM) കേരളം"),
        BilingualOption("cuet", "CUET UG", "CUET യു.ജി"),
        BilingualOption("ca_cat", "CA Foundation / IPMAT / CAT", "CA ഫൗണ്ടേഷൻ / IPMAT"),
        BilingualOption("clat_nid", "CLAT / NID / UCEED / NATA", "CLAT / NID / NATA"),
        BilingualOption("nda_ielts", "NDA / IELTS / SAT", "NDA / IELTS / SAT"),
        BilingualOption("direct", "Merit / Portfolio / Direct", "മെറിറ്റ് / പോർട്ട്ഫോളിയോ")
    )

    val learningModes = listOf(
        BilingualOption("practical", "Hands-on Projects & Labs", "പ്രായോഗിക പ്രോജക്ടുകളും ലാബുകളും"),
        BilingualOption("structured", "Structured Classes & Coaching", "ക്രമീകൃത ക്ലാസുകളും കോച്ചിംഗും"),
        BilingualOption("self_paced", "Self-Paced Digital + Mentors", "ഓൺലൈൻ സ്വയം പഠനവും മെന്റർമാരും"),
        BilingualOption("global_exchange", "Global Exchange & Internships", "ഗ്ലോബൽ ഇന്റേൺഷിപ്പുകൾ")
    )

    val careerTracks = listOf(
        CareerTrackOption("ai_engineer", "AI & Machine Learning Engineer", "എ.ഐ & മെഷീൻ ലേണിംഗ് എൻജിനീയർ", "Build next-gen models, agents & smart apps", "ആധുനിക എ.ഐ ആപ്പുകളും മോഡലുകളും നിർമ്മിക്കാം", "₹18L–₹80L+/yr", "Hyper Growth", "അതിവേഗ വളർച്ച", "Science CS"),
        CareerTrackOption("software_arch", "Software & Cloud Architect", "സോഫ്റ്റ്‌വെയർ & ക്ലൗഡ് ആർക്കിടെക്റ്റ്", "Design global web, mobile & cloud platforms", "ആഗോള ആപ്പുകളും ക്ലൗഡ് സിസ്റ്റങ്ങളും", "₹12L–₹60L+/yr", "High Demand", "ഉയർന്ന ഡിമാൻഡ്", "Science CS"),
        CareerTrackOption("doctor", "Doctor / Medical Specialist", "ഡോക്ടർ / മെഡിക്കൽ സ്പെഷ്യലിസ്റ്റ്", "Save lives, surgery, neuro, AI healthcare", "ചികിത്സ, സർജറി, ആധുനിക ആരോഗ്യരംഗം", "₹15L–₹75L+/yr", "Evergreen", "സ്ഥിരതയാർന്നത്", "Science Bio"),
        CareerTrackOption("entrepreneur", "Tech Founder / Entrepreneur", "ടെക് ഫൗണ്ടർ / സംരംഭകൻ", "Launch startups, products & scalable ventures", "സ്വന്തം സ്റ്റാർട്ടപ്പുകളും ബിസിനസുകളും", "Unlimited", "High Risk/Reward", "ഉയർന്ന സാധ്യത", "Any Stream"),
        CareerTrackOption("cybersecurity", "Cybersecurity Specialist", "സൈബർ സെക്യൂരിറ്റി വിദഗ്ധൻ", "Protect global networks, banks & AI systems", "ബാങ്കുകളെയും നെറ്റ്‌വർക്കുകളെയും സംരക്ഷിക്കാം", "₹12L–₹55L+/yr", "Fast Growing", "വേഗ വളർച്ച", "Science CS"),
        CareerTrackOption("finance_quant", "FinTech / Investment Banker", "ഫിൻടെക് / ഇൻവെസ്റ്റ്‌മെന്റ് ബാങ്കർ", "Wealth strategy, markets, CA & global finance", "ധനകാര്യം, ഓഹരിവിപണി, സി.എ മേഖല", "₹14L–₹70L+/yr", "High Income", "ഉയർന്ന വരുമാനം", "Commerce"),
        CareerTrackOption("product_design", "UX / Product Designer & Creator", "യു.എക്സ് / പ്രോഡക്ട് ഡിസൈനർ", "Shape futuristic apps, brands & digital media", "മനോഹരമായ ആപ്പുകളും ഡിസൈനുകളും", "₹10L–₹45L+/yr", "Creative Edge", "ക്രിയേറ്റീവ്", "Any Stream"),
        CareerTrackOption("civil_services", "IAS / IPS / Foreign Service", "ഐ.എ.എസ് / ഐ.പി.എസ് / ഐ.എഫ്.എസ്", "Lead public policy, nation building & diplomacy", "ഭരണരംഗവും രാജ്യസേവനവും", "₹12L–₹30L + Perks", "High Impact", "വലിയ സ്വാധീനം", "Humanities"),
        CareerTrackOption("aerospace", "Aerospace & Space Scientist", "എയ്റോസ്പേസ് & സ്പേസ് സയന്റിസ്റ്റ്", "ISRO, satellites, rockets & future aviation", "റോക്കറ്റ്, ഉപഗ്രഹ, ബഹിരാകാശ ഗവേഷണം", "₹12L–₹48L+/yr", "Frontier", "ഭാവി സാങ്കേതികത", "Science CS"),
        CareerTrackOption("robotics_ev", "Robotics & EV Engineer", "റോബോട്ടിക്സ് & ഇ.വി എൻജിനീയർ", "Autonomous machines, drones & green mobility", "റോബോട്ടുകൾ, ഡ്രോണുകൾ, ഇലക്ട്രിക് വാഹനങ്ങൾ", "₹10L–₹45L+/yr", "Future Core", "ഭാവി അടിസ്ഥാനം", "Science CS"),
        CareerTrackOption("pilot_aviation", "Commercial Pilot / Aviation", "കൊമേഴ്സ്യൽ പൈലറ്റ് / ഏവിയേഷൻ", "Global airline captain & aerospace leadership", "വിമാന പൈലറ്റ്, അന്താരാഷ്ട്ര യാത്രകൾ", "₹24L–₹90L+/yr", "Global Travel", "ലോകയാത്ര", "Science CS"),
        CareerTrackOption("content_media", "Digital Creator & Filmmaker", "ഡിജിറ്റൽ ക്രിയേറ്റർ & ഫിലിംമേക്കർ", "Cinema, YouTube, storytelling & brand empires", "സിനിമ, യൂട്യൂബ്, ബ്രാൻഡ് നിർമ്മാണം", "₹8L–₹1Cr+/yr", "Viral Scale", "വലിയ വളർച്ച", "Any Stream")
    )

    val lifestyleCities = listOf(
        BilingualOption("kerala_smart", "Kochi / Trivandrum Smart Hub", "കൊച്ചി / തിരുവനന്തപുരം സ്മാർട്ട് ഹബ്"),
        BilingualOption("bengaluru", "Bengaluru / Hyderabad Tech City", "ബെംഗളൂരു / ഹൈദരാബാദ് ടെക് സിറ്റി"),
        BilingualOption("dubai", "Dubai / Abu Dhabi Future City", "ദുബായ് / അബുദാബി"),
        BilingualOption("singapore_tokyo", "Singapore / Tokyo", "സിംഗപ്പൂർ / ടോക്കിയോ"),
        BilingualOption("london_eu", "London / Amsterdam / Berlin", "ലണ്ടൻ / ആംസ്റ്റർഡാം / ബെർലിൻ"),
        BilingualOption("nomad", "Digital Nomad (Global)", "ഡിജിറ്റൽ നോമാഡ് (ലോകം മുഴുവൻ)")
    )

    val lifestyleHomes = listOf(
        BilingualOption("smart_apartment", "Smart Sky Apartment", "സ്മാർട്ട് സ്കൈ അപ്പാർട്ട്മെന്റ്"),
        BilingualOption("modern_villa", "Modern Minimalist Villa", "ആധുനിക മിനിമലിസ്റ്റ് വില്ല"),
        BilingualOption("eco_retreat", "Green Smart Eco-Home", "പ്രകൃതി സൗഹൃദ ഇക്കോ ഹോം"),
        BilingualOption("waterfront", "Coastal / Waterfront Penthouse", "കടൽത്തീര പെന്റ്ഹൗസ്")
    )

    val lifestyleVehicles = listOf(
        BilingualOption("electric_car", "Luxury Electric SUV", "ലക്ഷ്വറി ഇലക്ട്രിക് എസ്.യു.വി"),
        BilingualOption("sports_ev", "Futuristic Sports EV", "ഫ്യൂച്ചറിസ്റ്റിക് സ്പോർട്സ് ഇ.വി"),
        BilingualOption("superbike_car", "City EV + Adventure Bike", "സിറ്റി ഇ.വി + അഡ്വഞ്ചർ ബൈക്ക്"),
        BilingualOption("public_green", "Minimalist / Rideshare & Flights", "മിനിമലിസ്റ്റ് യാത്ര / ഫ്ലൈറ്റുകൾ")
    )

    val lifestyleTravel = listOf(
        BilingualOption("quarterly", "4+ Countries Every Year", "വർഷത്തിൽ 4+ രാജ്യങ്ങൾ"),
        BilingualOption("twice_year", "2 International Trips / Year", "വർഷത്തിൽ 2 വിദേശ യാത്രകൾ"),
        BilingualOption("annual", "1 Big Dream Vacation / Year", "വർഷത്തിൽ 1 വലിയ യാത്ര"),
        BilingualOption("local_nature", "Monthly Nature & Weekend Escapes", "പ്രകൃതി സൗന്ദര്യ വാരാന്ത്യ യാത്രകൾ")
    )

    val lifestyleWorkBalance = listOf(
        BilingualOption("hybrid_flex", "Hybrid & Flexible Hours", "ഹൈബ്രിഡ് & ഫ്ലെക്സിബിൾ സമയം"),
        BilingualOption("remote_global", "100% Remote Global Work", "100% റിമോട്ട് ഗ്ലോബൽ വർക്ക്"),
        BilingualOption("high_drive", "High-Growth Founder Sprint", "ഹൈ-ഗ്രോത്ത് സ്റ്റാർട്ടപ്പ് ശൈലി"),
        BilingualOption("balanced_4day", "4-Day Work Week Balance", "4-ദിവസത്തെ ജോലി ബാലൻസ്")
    )

    val lifestyleWellness = listOf(
        BilingualOption("fitness_mind", "Gym, Running & Meditation", "ജിം, ഓട്ടം, ധ്യാനം"),
        BilingualOption("sports_outdoor", "Sports, Hiking & Adventure", "സ്പോർട്സ് & സാഹസിക യാത്ര"),
        BilingualOption("biohacking", "Longevity, Sleep & Biohacking", "ആരോഗ്യവും ഉറക്കവും"),
        BilingualOption("family_peace", "Slow Mornings & Family Time", "ശാന്തമായ പ്രഭാതവും കുടുംബസമയവും")
    )

    val investmentStyles = listOf(
        BilingualOption("safe_steady", "Safe & Steady (FD, Gold, Index)", "സുരക്ഷിതം (FD, സ്വർണ്ണം, ഇൻഡെക്സ്)"),
        BilingualOption("balanced_growth", "Balanced Growth (SIP + Stocks)", "സന്തുലിത വളർച്ച (SIP + ഓഹരി)"),
        BilingualOption("aggressive_wealth", "Aggressive (Tech, Startups, Global)", "ഉയർന്ന വളർച്ച (ടെക്, സ്റ്റാർട്ടപ്പ്)")
    )
}

object AppStrings {
    fun t(lang: AppLanguage, en: String, ml: String): String =
        if (lang == AppLanguage.MALAYALAM) ml else en
}
