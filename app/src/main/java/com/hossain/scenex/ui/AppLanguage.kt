package com.hossain.scenex.ui

enum class AppLang(val label: String) {
    EN("English"),
    BN("বাংলা"),
    HI("हिन्दी")
}

object Strings {
    fun selectModeTitle(lang: AppLang) = when (lang) {
        AppLang.EN -> "Select Working Mode"
        AppLang.BN -> "কাজের মোড নির্বাচন করুন"
        AppLang.HI -> "कार्य मोड चुनें"
    }

    fun rootModeTitle(lang: AppLang) = when (lang) {
        AppLang.EN -> "Root Mode (Full Control)"
        AppLang.BN -> "রুট মোড (সম্পূর্ণ নিয়ন্ত্রণ)"
        AppLang.HI -> "रूट मोड (पूर्ण नियंत्रण)"
    }

    fun basicModeTitle(lang: AppLang) = when (lang) {
        AppLang.EN -> "Basic / Read-Only Mode"
        AppLang.BN -> "বেসিক মোড (শুধু দেখা)"
        AppLang.HI -> "बेसिक मोड (केवल देखें)"
    }

    fun tabOverview(lang: AppLang) = when (lang) {
        AppLang.EN -> "Overview"
        AppLang.BN -> "ওভারভিউ"
        AppLang.HI -> "ओवरव्यू"
    }

    fun tabControl(lang: AppLang) = when (lang) {
        AppLang.EN -> "Control"
        AppLang.BN -> "কন্ট্রোল"
        AppLang.HI -> "कंट्रोल"
    }

    fun tabAbout(lang: AppLang) = when (lang) {
        AppLang.EN -> "About"
        AppLang.BN -> "অ্যাবাউট"
        AppLang.HI -> "अबाउट"
    }

    fun languageLabel(lang: AppLang) = when (lang) {
        AppLang.EN -> "Language"
        AppLang.BN -> "ভাষা"
        AppLang.HI -> "भाषा"
    }
}
