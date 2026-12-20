package com.example.data

/**
 * Verified official government schemes and national helpline desks
 * preserved directly from the JANASEVA ONE Google Stitch designs.
 * No fabricated names, amounts, dates, or contact numbers.
 */
object VerifiedSeedData {

    val farmerSchemes: List<SchemeItem> = listOf(
        SchemeItem(
            seedId = "pmkisan",
            category = "farmer",
            subCategory = "Crop Subsidies",
            title = "PM-KISAN Samman Nidhi",
            department = "Ministry of Agriculture & Farmers Welfare",
            description = "Central sector scheme providing income support to eligible landholding farmer families via Direct Benefit Transfer.",
            eligibility = "Eligible landholding farmer families as verified in state land records. Complete Aadhaar e-KYC on official portal.",
            benefits = "Income support transferred directly to Aadhaar-seeded bank accounts as per official scheme guidelines.",
            documents = "Aadhaar card, landholding record (RTC / Khata), Aadhaar-seeded bank account passbook.",
            datesInfo = "Continuous enrollment with periodic installment verification on pmkisan.gov.in.",
            instructions = "Register online at pmkisan.gov.in (New Farmer Registration) or visit your nearest CSC / Raitha Samparka Kendra.",
            officialUrl = "https://pmkisan.gov.in",
            sourceDomain = "pmkisan.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "pmksy",
            category = "farmer",
            subCategory = "Irrigation",
            title = "PM Krishi Sinchayee Yojana",
            department = "Department of Agriculture & Farmers Welfare",
            description = "Promotes micro-irrigation (drip and sprinkler systems) for water-use efficiency under Per Drop More Crop.",
            eligibility = "Farmers with cultivable land subject to state horticulture / agriculture department norms.",
            benefits = "Financial assistance for installing approved drip and sprinkler irrigation equipment.",
            documents = "Aadhaar card, land RTC record, bank passbook, water source confirmation.",
            datesInfo = "State-wise annual submission windows announced on pmksy.gov.in.",
            instructions = "Apply via your state Horticulture / Agriculture portal or nearest Raitha Samparka Kendra.",
            officialUrl = "https://pmksy.gov.in",
            sourceDomain = "pmksy.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "pmfby",
            category = "farmer",
            subCategory = "Insurance",
            title = "PM Fasal Bima Yojana",
            department = "Ministry of Agriculture & Farmers Welfare",
            description = "Crop insurance coverage against non-preventable natural risks from sowing to post-harvest stages.",
            eligibility = "Open to loanee and non-loanee farmers cultivating notified crops in notified areas.",
            benefits = "Insured compensation for notified crop loss due to weather or natural calamities.",
            documents = "Aadhaar card, land & sowing certificate, bank account details.",
            datesInfo = "Seasonal Kharif & Rabi cut-off dates published per district on pmfby.gov.in.",
            instructions = "Enroll through pmfby.gov.in, your bank branch, or CSC before seasonal cut-off.",
            officialUrl = "https://pmfby.gov.in",
            sourceDomain = "pmfby.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "smam",
            category = "farmer",
            subCategory = "Machinery",
            title = "Farm Mechanization (SMAM)",
            department = "Ministry of Agriculture & Farmers Welfare",
            description = "Financial assistance for agricultural machinery, modern tools, and custom hiring centres.",
            eligibility = "Individual farmers, FPOs, and agricultural cooperatives per state norms.",
            benefits = "Subsidy support on approved agricultural implements and machinery.",
            documents = "Aadhaar card, land record, machinery quotation from authorised dealer, bank passbook.",
            datesInfo = "Check active state quota window on agrimachinery.nic.in.",
            instructions = "Register and submit machinery application through agrimachinery.nic.in or State Agriculture portal.",
            officialUrl = "https://agrimachinery.nic.in",
            sourceDomain = "agrimachinery.nic.in",
            status = "verification_pending",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "shc",
            category = "farmer",
            subCategory = "Seeds",
            title = "Soil Health Card & Seeds",
            department = "Department of Agriculture & Farmers Welfare",
            description = "Provides crop-wise soil nutrient status and balanced fertiliser recommendations for better yield.",
            eligibility = "All farmers via local Krishi Vigyan Kendra or Raitha Samparka Kendra.",
            benefits = "Free soil testing report with tailored crop nutrient and fertiliser guidance.",
            documents = "Aadhaar card, farm survey / plot details, mobile number.",
            datesInfo = "Year-round soil testing access via soilhealth.dac.gov.in.",
            instructions = "Visit your nearest Krishi Vigyan Kendra or check your Soil Health Card online.",
            officialUrl = "https://soilhealth.dac.gov.in",
            sourceDomain = "soilhealth.dac.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "nlm",
            category = "farmer",
            subCategory = "Livestock",
            title = "National Livestock Mission",
            department = "Department of Animal Husbandry & Dairying",
            description = "Supports poultry, sheep, goat, piggery, dairy, and fodder entrepreneurship in rural areas.",
            eligibility = "Farmers, FPOs, SHGs, cooperatives, and rural entrepreneurs meeting official guidelines.",
            benefits = "Capital assistance and institutional support for approved livestock projects.",
            documents = "Aadhaar card, project report, land ownership/lease proof, bank passbook.",
            datesInfo = "Check official portal for active state submission windows.",
            instructions = "Apply online through nlm.udyamimitra.in with required project documentation.",
            officialUrl = "https://nlm.udyamimitra.in",
            sourceDomain = "nlm.udyamimitra.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        )
    )

    val womenSchemes: List<SchemeItem> = listOf(
        SchemeItem(
            seedId = "nrlm",
            category = "women",
            subCategory = "SHG",
            title = "DAY-NRLM & Lakhpati Didi",
            department = "Ministry of Rural Development",
            description = "Organises rural women into Self-Help Groups with institutional credit linkages, revolving fund support, and livelihood training.",
            eligibility = "Women members of verified rural Self-Help Groups (SHGs).",
            benefits = "Revolving fund, community investment support, bank credit linkage, and skill training.",
            documents = "Member Aadhaar cards, SHG resolution copy, group bank passbook.",
            datesInfo = "Ongoing registration through Gram Panchayat and Block Mission Management Units.",
            instructions = "Connect with your Gram Panchayat or Block Mission Management Unit under NRLM.",
            officialUrl = "https://aajeevika.gov.in",
            sourceDomain = "aajeevika.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "standup",
            category = "women",
            subCategory = "Entrepreneurship",
            title = "Stand-Up India Scheme",
            department = "Department of Financial Services",
            description = "Facilitates bank loans for women entrepreneurs setting up greenfield enterprises in manufacturing, services, or trading.",
            eligibility = "Women entrepreneurs aged 18+ starting a greenfield enterprise.",
            benefits = "Facilitated institutional bank credit for eligible new business ventures.",
            documents = "Aadhaar, PAN, business project report, address proof, bank statements.",
            datesInfo = "Check active guidelines on standupmitra.in.",
            instructions = "Apply online via standupmitra.in or contact your nearest scheduled commercial bank branch.",
            officialUrl = "https://www.standupmitra.in",
            sourceDomain = "standupmitra.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "coir",
            category = "women",
            subCategory = "Skills",
            title = "Mahila Coir Yojana",
            department = "Ministry of MSME (Coir Board)",
            description = "Skill development training and equipment support for rural women artisans in coir spinning and value-added craft.",
            eligibility = "Rural women artisans trained at recognised Coir Board centres.",
            benefits = "Artisan training and subsidised coir spinning equipment as per scheme norms.",
            documents = "Aadhaar card, training completion certificate, bank passbook.",
            datesInfo = "Check regional training schedules on coirboard.gov.in.",
            instructions = "Register through regional Coir Board offices or coirboard.gov.in.",
            officialUrl = "https://coirboard.gov.in",
            sourceDomain = "coirboard.gov.in",
            status = "verification_pending",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "drone_didi",
            category = "women",
            subCategory = "Livelihood",
            title = "Namo Drone Didi",
            department = "Ministry of Agriculture & Rural Development",
            description = "Equips selected women Self-Help Groups with agricultural drones to provide precision farming rental services.",
            eligibility = "Selected Cluster Level Federations and eligible women SHGs per state guidelines.",
            benefits = "Drone technology access, pilot training, and rural livelihood income opportunity.",
            documents = "SHG / CLF registration, member KYC, Aadhaar card, bank account details.",
            datesInfo = "Check state rural livelihood mission notices on aajeevika.gov.in.",
            instructions = "Coordinate with your Cluster Level Federation (CLF) or district NRLM office.",
            officialUrl = "https://aajeevika.gov.in",
            sourceDomain = "aajeevika.gov.in",
            status = "upcoming",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "mssc",
            category = "women",
            subCategory = "Entrepreneurship",
            title = "Mahila Samman Savings Certificate",
            department = "Department of Posts / Ministry of Finance",
            description = "Dedicated savings scheme supporting financial independence for women and girl children.",
            eligibility = "Check current availability and deposit norms at your nearest post office or authorised bank.",
            benefits = "Small-savings deposit facility as notified on official Department of Posts guidance.",
            documents = "Aadhaar card, PAN card, KYC form, passport-size photograph.",
            datesInfo = "Verify current enrollment window at nearest post office.",
            instructions = "Visit your nearest India Post office or authorised bank branch for official verification.",
            officialUrl = "https://www.indiapost.gov.in",
            sourceDomain = "indiapost.gov.in",
            status = "verification_pending",
            lastVerifiedDate = "2026-12-20"
        )
    )

    val businessSchemes: List<SchemeItem> = listOf(
        SchemeItem(
            seedId = "mudra",
            category = "business",
            subCategory = "Credit",
            title = "PM MUDRA Yojana",
            department = "Ministry of Finance",
            description = "Provides institutional credit facilitation to non-corporate, non-farm micro and small enterprises through banks and MFIs.",
            eligibility = "Indian citizens with viable non-farm manufacturing, trading, or service business plans.",
            benefits = "Collateral-free micro-enterprise credit support across approved lending categories.",
            documents = "Aadhaar, PAN, business address proof, Udyam certificate (if available), business plan.",
            datesInfo = "Open year-round through participating banks, RRBs, and MFIs.",
            instructions = "Apply through your participating bank branch or official mudra.org.in portal guidance.",
            officialUrl = "https://www.mudra.org.in",
            sourceDomain = "mudra.org.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "pmegp",
            category = "business",
            subCategory = "Machinery",
            title = "PMEGP Enterprise Support",
            department = "Ministry of MSME (KVIC)",
            description = "Credit-linked subsidy programme for generating self-employment through new micro-enterprises in manufacturing and services.",
            eligibility = "Individuals aged 18+ with viable new project plans meeting official KVIC norms.",
            benefits = "Margin money subsidy linked to bank financing for new micro-enterprise units.",
            documents = "Aadhaar, PAN, project report, educational certificate (where applicable), bank details.",
            datesInfo = "Online applications accepted on kviconline.gov.in.",
            instructions = "Submit your project proposal online at kviconline.gov.in under PMEGP e-Portal.",
            officialUrl = "https://www.kviconline.gov.in",
            sourceDomain = "kviconline.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "startup_seed",
            category = "business",
            subCategory = "Startup",
            title = "Startup India Seed Fund",
            department = "DPIIT • Ministry of Commerce & Industry",
            description = "Financial assistance to DPIIT-recognised startups for proof of concept, prototype development, and market entry.",
            eligibility = "DPIIT-recognised startups meeting official incorporation and innovation criteria.",
            benefits = "Seed funding support disbursed through eligible empanelled incubators.",
            documents = "DPIIT recognition certificate, incorporation docs, pitch deck, bank statements.",
            datesInfo = "Ongoing incubator-based review cycles on startupindia.gov.in.",
            instructions = "Verify eligibility and apply through recognised incubators on startupindia.gov.in.",
            officialUrl = "https://www.startupindia.gov.in",
            sourceDomain = "startupindia.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "udyam",
            category = "business",
            subCategory = "Registration",
            title = "Udyam MSME Registration",
            department = "Ministry of Micro, Small & Medium Enterprises",
            description = "Official zero-cost, paperless online MSME registration unlocking collateral-free credit guarantee access and government benefits.",
            eligibility = "Any micro, small, or medium manufacturing or service enterprise.",
            benefits = "Official Udyam Registration Certificate enabling CGTMSE and MSME scheme eligibility.",
            documents = "Aadhaar number linked with mobile, PAN, business bank account details.",
            datesInfo = "Open 24x7 with zero government registration fee.",
            instructions = "Register directly on udyamregistration.gov.in — avoid paid third-party intermediaries.",
            officialUrl = "https://udyamregistration.gov.in",
            sourceDomain = "udyamregistration.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        )
    )

    val labourSchemes: List<SchemeItem> = listOf(
        SchemeItem(
            seedId = "eshram",
            category = "labour",
            subCategory = "Social Security",
            title = "e-SHRAM Worker Registration",
            department = "Ministry of Labour & Employment",
            description = "National database of unorganised, construction, migrant, and gig workers issuing a 12-digit Universal Account Number (UAN) card.",
            eligibility = "Unorganised workers aged 16–59 not enrolled in EPFO or ESIC.",
            benefits = "Free UAN card connecting workers to social security and welfare schemes.",
            documents = "Aadhaar number, active bank account, Aadhaar-linked mobile number.",
            datesInfo = "Open year-round for free self-registration.",
            instructions = "Register for free at eshram.gov.in or your nearest Common Service Centre (CSC).",
            officialUrl = "https://eshram.gov.in",
            sourceDomain = "eshram.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "pmsym",
            category = "labour",
            subCategory = "Pension",
            title = "PM Shram Yogi Maandhan",
            department = "Ministry of Labour & Employment",
            description = "Voluntary and contributory old-age pension scheme for unorganised sector workers.",
            eligibility = "Unorganised workers aged 18–40 meeting official monthly income criteria.",
            benefits = "Old-age pension security after age 60 as per official scheme rules.",
            documents = "Aadhaar card, savings bank account / Jan Dhan passbook, mobile number.",
            datesInfo = "Open year-round via maandhan.in or CSC centres.",
            instructions = "Complete enrollment online at maandhan.in or visit a nearby CSC.",
            officialUrl = "https://maandhan.in",
            sourceDomain = "maandhan.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        ),
        SchemeItem(
            seedId = "esic",
            category = "labour",
            subCategory = "Insurance",
            title = "ESIC Worker Health Cover",
            department = "Employees' State Insurance Corporation",
            description = "Provides medical care, sickness, maternity, and disablement benefits for insured workers and their families.",
            eligibility = "Registered employees working in ESIC-covered establishments.",
            benefits = "Cashless medical care at ESIC hospitals/dispensaries and statutory cash benefits.",
            documents = "ESIC Insurance Number / e-Pehchan card, Aadhaar card, employer registration details.",
            datesInfo = "Active continuously for enrolled employees.",
            instructions = "Verify coverage and e-Pehchan card details through esic.gov.in or your employer.",
            officialUrl = "https://www.esic.gov.in",
            sourceDomain = "esic.gov.in",
            status = "open",
            lastVerifiedDate = "2026-12-20"
        )
    )

    val allSchemes: List<SchemeItem> =
        farmerSchemes + womenSchemes + businessSchemes + labourSchemes

    val farmerExperts: List<ExpertItem> = listOf(
        ExpertItem(
            docId = "exp_kcc",
            category = "farmer",
            name = "Kisan Call Centre (KCC)",
            designation = "Authorised National Farmer Helpline",
            department = "Ministry of Agriculture & Farmers Welfare",
            expertise = "Crop advisory, pest management, subsidy & scheme guidance",
            serviceArea = "All Districts (Kannada, English, Hindi)",
            phone = "1800-180-1551",
            verifiedSource = "dackkms.gov.in"
        ),
        ExpertItem(
            docId = "exp_pmkisan",
            category = "farmer",
            name = "PM-KISAN National Desk",
            designation = "Authorised Scheme Support Officer",
            department = "Department of Agriculture & Farmers Welfare",
            expertise = "e-KYC status, Aadhaar seeding, and DBT installment help",
            serviceArea = "Pan-India Citizen Support",
            phone = "155261",
            verifiedSource = "pmkisan.gov.in"
        ),
        ExpertItem(
            docId = "exp_pmfby",
            category = "farmer",
            name = "Krishi Rakshak Helpline",
            designation = "Crop Insurance Support Desk",
            department = "PM Fasal Bima Yojana Cell",
            expertise = "Crop loss reporting & insurance claim status",
            serviceArea = "All Notified Districts",
            phone = "14447",
            verifiedSource = "pmfby.gov.in"
        )
    )

    val womenExperts: List<ExpertItem> = listOf(
        ExpertItem(
            docId = "exp_women_181",
            category = "women",
            name = "Women Helpline (181)",
            designation = "Authorised National Support Desk",
            department = "Ministry of Women & Child Development",
            expertise = "Government schemes, emergency aid & One Stop Centre guidance",
            serviceArea = "All Districts (24x7 Toll-Free)",
            phone = "181",
            verifiedSource = "wcd.nic.in"
        ),
        ExpertItem(
            docId = "exp_nrlm",
            category = "women",
            name = "DAY-NRLM SHG Helpdesk",
            designation = "Rural Livelihood Mission Desk",
            department = "Ministry of Rural Development",
            expertise = "Self-Help Group registration, bank linkage & Lakhpati Didi",
            serviceArea = "Pan-India Rural & Block Support",
            phone = "1800-11-6446",
            verifiedSource = "aajeevika.gov.in"
        )
    )

    val businessExperts: List<ExpertItem> = listOf(
        ExpertItem(
            docId = "exp_msme",
            category = "business",
            name = "MSME Champions Desk",
            designation = "Authorised MSME Support Helpline",
            department = "Ministry of MSME",
            expertise = "Udyam registration, credit schemes & grievance support",
            serviceArea = "All Districts (Toll-Free)",
            phone = "1800-11-5555",
            verifiedSource = "champions.gov.in"
        ),
        ExpertItem(
            docId = "exp_startup",
            category = "business",
            name = "Startup India Support",
            designation = "DPIIT Recognition & Seed Helpdesk",
            department = "Ministry of Commerce & Industry",
            expertise = "DPIIT startup registration & Seed Fund queries",
            serviceArea = "Pan-India Toll-Free",
            phone = "1800-115-565",
            verifiedSource = "startupindia.gov.in"
        )
    )

    val labourExperts: List<ExpertItem> = listOf(
        ExpertItem(
            docId = "exp_eshram",
            category = "labour",
            name = "e-SHRAM National Helpline",
            designation = "Authorised Worker Support Desk",
            department = "Ministry of Labour & Employment",
            expertise = "e-SHRAM UAN card, welfare linkage & worker support",
            serviceArea = "All Districts (Toll-Free)",
            phone = "14434",
            verifiedSource = "eshram.gov.in"
        ),
        ExpertItem(
            docId = "exp_esic",
            category = "labour",
            name = "ESIC Medical Helpline",
            designation = "Worker Health & Insurance Desk",
            department = "Employees' State Insurance Corporation",
            expertise = "ESIC card, hospital cashless care & sickness benefits",
            serviceArea = "Pan-India Toll-Free",
            phone = "1800-11-2526",
            verifiedSource = "esic.gov.in"
        )
    )

    val allExperts: List<ExpertItem> =
        farmerExperts + womenExperts + businessExperts + labourExperts

    fun schemesFor(category: CategoryKey): List<SchemeItem> = when (category) {
        CategoryKey.FARMER -> farmerSchemes
        CategoryKey.WOMEN -> womenSchemes
        CategoryKey.BUSINESS -> businessSchemes
        CategoryKey.LABOUR -> labourSchemes
    }

    fun expertsFor(category: CategoryKey): List<ExpertItem> = when (category) {
        CategoryKey.FARMER -> farmerExperts
        CategoryKey.WOMEN -> womenExperts
        CategoryKey.BUSINESS -> businessExperts
        CategoryKey.LABOUR -> labourExperts
    }

    fun defaultNotificationsFor(category: CategoryKey): List<NotificationItem> = when (category) {
        CategoryKey.FARMER -> listOf(
            NotificationItem(
                docId = "notif_shc",
                category = "farmer",
                title = "Soil Health Card Portal Open",
                body = "Check nutrient recommendations for your taluk before Kharif & Rabi sowing."
            ),
            NotificationItem(
                docId = "notif_smam",
                category = "farmer",
                title = "Recently Added: SMAM Farm Machinery",
                body = "Sub-Mission on Agricultural Mechanization listings updated with official portal link."
            )
        )
        CategoryKey.WOMEN -> listOf(
            NotificationItem(
                docId = "notif_mssc",
                category = "women",
                title = "Mahila Samman Savings Certificate",
                body = "Verify deposit norms and documentation at your nearest post office or authorised bank."
            ),
            NotificationItem(
                docId = "notif_drone",
                category = "women",
                title = "Namo Drone Didi SHG Readiness",
                body = "Cluster Level Federations can review updated drone service guidelines on aajeevika.gov.in."
            )
        )
        CategoryKey.BUSINESS -> listOf(
            NotificationItem(
                docId = "notif_udyam",
                category = "business",
                title = "Zero-Cost Udyam Advisory",
                body = "Complete MSME registration directly on udyamregistration.gov.in without paying third-party fees."
            ),
            NotificationItem(
                docId = "notif_seed",
                category = "business",
                title = "Startup India Incubator Cycles",
                body = "DPIIT-recognised startups can verify Seed Fund incubator submission windows."
            )
        )
        CategoryKey.LABOUR -> listOf(
            NotificationItem(
                docId = "notif_eshram",
                category = "labour",
                title = "Keep e-SHRAM UAN Updated",
                body = "Ensure your active mobile and bank account details are current on eshram.gov.in."
            ),
            NotificationItem(
                docId = "notif_pmsym",
                category = "labour",
                title = "PM-SYM Pension Enrollment",
                body = "Unorganised sector workers aged 18–40 can check enrollment requirements on maandhan.in."
            )
        )
    }

    val indianStates: List<String> = listOf(
        "Karnataka",
        "Maharashtra",
        "Tamil Nadu",
        "Andhra Pradesh",
        "Telangana",
        "Kerala",
        "Uttar Pradesh",
        "Gujarat",
        "Rajasthan",
        "West Bengal",
        "Madhya Pradesh",
        "Delhi"
    )
}
