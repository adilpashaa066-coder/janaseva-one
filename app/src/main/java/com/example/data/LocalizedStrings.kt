package com.example.data

/**
 * Core localized labels for Kannada, English, and Hindi across starting screens,
 * bottom navigation, scheme details, and AI chatbot prompts.
 */
object LocalizedStrings {
    fun tagline(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Your Gateway to Government Benefits."
        AppLanguage.KANNADA -> "ಸರ್ಕಾರಿ ಸೌಲಭ್ಯಗಳಿಗೆ ನಿಮ್ಮ ಹೆಬ್ಬಾಗಿಲು."
        AppLanguage.HINDI -> "सरकारी योजनाओं का आपका प्रवेश द्वार।"
    }

    fun splashIntro(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Dedicated workspaces for Farmers, Women Empowerment, Small Businesses & Labour Welfare with verified schemes, multilingual Gemini AI, and direct official helplines."
        AppLanguage.KANNADA -> "ರೈತರು, ಮಹಿಳಾ ಸಬಲೀಕರಣ, ಸಣ್ಣ ಉದ್ಯಮ ಮತ್ತು ಕಾರ್ಮಿಕ ಕಲ್ಯಾಣಕ್ಕಾಗಿ ಪರಿಶೀಲಿತ ಯೋಜನೆಗಳು, ಬಹುಭಾಷಾ AI ಮತ್ತು ಅಧಿಕೃತ ಸಹಾಯವಾಣಿಗಳು."
        AppLanguage.HINDI -> "किसानों, महिला सशक्तिकरण, छोटे व्यवसाय और श्रमिक कल्याण के लिए सत्यापित योजनाएं, बहुभाषी AI और सीधी आधिकारिक हेल्पलाइन।"
    }

    fun continueWithGoogle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Continue with Google"
        AppLanguage.KANNADA -> "Google ಮೂಲಕ ಮುಂದುವರಿಯಿರಿ"
        AppLanguage.HINDI -> "Google से जारी रखें"
    }

    fun navHome(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Home"
        AppLanguage.KANNADA -> "ಮುಖಪುಟ"
        AppLanguage.HINDI -> "होम"
    }

    fun navSchemes(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Schemes"
        AppLanguage.KANNADA -> "ಯೋಜನೆಗಳು"
        AppLanguage.HINDI -> "योजनाएं"
    }

    fun navChatbot(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "AI Chatbot"
        AppLanguage.KANNADA -> "AI ಸಹಾಯಕ"
        AppLanguage.HINDI -> "AI चैटबॉट"
    }

    fun navExpertHelp(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Expert Help"
        AppLanguage.KANNADA -> "ತಜ್ಞರ ನೆರವು"
        AppLanguage.HINDI -> "विशेषज्ञ मदद"
    }

    fun callNow(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Call Now"
        AppLanguage.KANNADA -> "ಈಗ ಕರೆ ಮಾಡಿ"
        AppLanguage.HINDI -> "अभी कॉल करें"
    }

    fun switchZone(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Switch"
        AppLanguage.KANNADA -> "ಬದಲಿಸಿ"
        AppLanguage.HINDI -> "बदलें"
    }

    fun askPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Ask about verified schemes..."
        AppLanguage.KANNADA -> "ಪರಿಶೀಲಿತ ಯೋಜನೆಗಳ ಬಗ್ಗೆ ಕೇಳಿ..."
        AppLanguage.HINDI -> "सत्यापित योजनाओं के बारे में पूछें..."
    }

    fun suggestedQuestionsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Suggested Questions"
        AppLanguage.KANNADA -> "ಸೂಚಿಸಿದ ಪ್ರಶ್ನೆಗಳು"
        AppLanguage.HINDI -> "सुझाए गए प्रश्न"
    }

    fun profileTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Set Up Your Profile"
        AppLanguage.KANNADA -> "ನಿಮ್ಮ ಪ್ರೊಫೈಲ್ ಹೊಂದಿಸಿ"
        AppLanguage.HINDI -> "अपनी प्रोफ़ाइल सेट करें"
    }

    fun selectZoneTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Select Your Zone"
        AppLanguage.KANNADA -> "ನಿಮ್ಮ ವಿಭಾಗವನ್ನು ಆಯ್ಕೆಮಾಡಿ"
        AppLanguage.HINDI -> "अपना क्षेत्र चुनें"
    }

    fun welcomeBack(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Welcome back"
        AppLanguage.KANNADA -> "ನಮಸ್ಕಾರ"
        AppLanguage.HINDI -> "नमस्कार"
    }

    fun saveScheme(lang: AppLanguage, saved: Boolean): String = when {
        saved && lang == AppLanguage.KANNADA -> "ಉಳಿಸಲಾಗಿದೆ"
        saved && lang == AppLanguage.HINDI -> "सहेजा गया"
        saved -> "Saved"
        lang == AppLanguage.KANNADA -> "ಯೋಜನೆ ಉಳಿಸಿ"
        lang == AppLanguage.HINDI -> "योजना सहेजें"
        else -> "Save Scheme"
    }

    fun officialApplyLink(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Official Apply Link"
        AppLanguage.KANNADA -> "ಅಧಿಕೃತ ಅರ್ಜಿ ಲಿಂಕ್"
        AppLanguage.HINDI -> "आधिकारिक आवेदन लिंक"
    }
}
