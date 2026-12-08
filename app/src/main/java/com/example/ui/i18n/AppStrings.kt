package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val nativeLabel: String) {
    HINDI("hi", "हिन्दी"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: HINDI
    }
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { HindiStrings }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

interface AppStrings {
    val language: AppLanguage
    val appName: String

    // Language Selector
    val chooseLanguageTitle: String
    val chooseLanguageSubtitle: String
    val continueInHindi: String
    val continueInEnglish: String
    val appLanguageCardTitle: String
    val appLanguageCardDesc: String

    // Bottom Navigation
    val navHome: String
    val navList: String
    val navSettings: String

    // Onboarding
    val onboardingTitle: String
    val onboardingSubtitle: String
    val editorNameLabel: String
    val editorNamePlaceholder: String
    val familyTitleOptionalLabel: String
    val familyTitlePlaceholder: String
    val createPinLabel: String
    val createPinPlaceholder: String
    val createPinHelper: String
    val scriptUrlOptionalLabel: String
    val scriptUrlPlaceholder: String
    val scriptUrlHelper: String
    val showScriptCodeToggle: String
    val hideScriptCodeToggle: String
    val scriptCodeGuideShort: String
    val copyFullCode: String
    val codeCopiedShort: String
    val continueButton: String
    val errEnterEditorName: String
    val errCreate4DigitPin: String
    val errUrlMustStartHttpsOrEmpty: String

    // Welcome Screen
    val welcomeMessage: String
    val tapToContinue: String
    fun greetUser(editorName: String): String
    fun timeGreeting(hourOfDay: Int): String

    // Home Screen
    fun editorByline(name: String): String
    val offlineBanner: String
    val micPermissionDenied: String
    val micStopContentDesc: String
    val micStartContentDesc: String
    val micListening: String
    val micInstruction: String
    val extractingDetails: String
    fun heardPrefix(spoken: String): String
    val nevtaDetailsHeader: String
    val clearFormContentDesc: String
    val fieldName: String
    val fieldNamePlaceholder: String
    val fieldPlace: String
    val fieldPlacePlaceholder: String
    val fieldAmount: String
    val fieldAmountPlaceholder: String
    val savingProgress: String
    val saveEntry: String
    val lastFiveTitle: String
    fun viewAllCount(count: Int): String
    val emptyHomeEntriesHint: String
    val syncPendingBadge: String

    // Diary List Screen
    val totalAmountLabel: String
    val entriesLabel: String
    fun pendingEntriesBanner(count: Int): String
    val syncingShort: String
    val syncNow: String
    val searchHint: String
    val searchContentDesc: String
    val clearSearchContentDesc: String
    val exportPdf: String
    val exportCsv: String
    val emptyDiaryMessage: String
    fun noSearchMatch(query: String): String
    fun serialLabel(serial: Int): String
    fun placeLine(place: String): String
    fun addedByLine(addedBy: String): String
    val duplicateCheckBadge: String

    // Network Status Badge
    fun offlineBadge(pendingCount: Int): String
    fun syncPendingCountBadge(pendingCount: Int): String
    val onlineBadge: String

    // Settings Screen
    val settingsTitle: String
    val setupSheetsCardTitle: String
    val setupSheetsCardDesc: String
    val openLinkAndCode: String
    val familyTitleSectionTitle: String
    val familyTitleSectionDesc: String
    val familyTitleInputLabel: String
    val familyTitleInputPlaceholder: String
    val saveTitleButton: String
    val editorSectionDesc: String
    val saveNameButton: String
    val syncAndBackupTitle: String
    val syncAndBackupDesc: String
    fun syncButtonLabel(count: Int): String
    val refreshButtonLabel: String
    val themeCardTitle: String
    val themeDarkActive: String
    val themeLightActive: String
    val appTagline: String
    val hiddenGearContentDesc: String

    // Admin Script Config Screen
    val backLabel: String
    val warningContentDesc: String
    val sensitiveSettingTitle: String
    val sensitiveSettingDesc: String
    fun waitSecondsText(seconds: Int): String
    val pinLabel: String
    val pinPlaceholder: String
    val wrongPinError: String
    val continueAction: String
    val googleSheetsSetupTitle: String
    val changeScriptLinkTitle: String
    val changePinOptionalLabel: String
    val changePinOptionalPlaceholder: String
    val scriptUrlLabel: String
    val errPinExact4Digits: String
    val errUrlMustStartHttps: String
    val saveLinkButton: String
    val removeLinkButton: String
    val cancelButton: String
    val appsScriptCodeSectionTitle: String
    val appsScriptStepsText: String

    // Dialogs
    val duplicateWarningContentDesc: String
    val duplicateFoundTitle: String
    fun duplicateFoundMessage(naam: String, pata: String, formattedAmount: String): String
    val newEntryLabel: String
    val yes: String
    val no: String
    val deleteConfirmContentDesc: String
    val deleteEntryTitle: String
    fun deleteEntryConfirmMessage(naam: String, formattedAmount: String): String
    val yesDeleteButton: String
    val editEntryTitle: String
    val forceSyncDuplicateButton: String
    val processingText: String
    val updateButton: String
    val deleteButton: String
    val closeButton: String

    // ViewModel / Repo / API / Speech / Exporter Messages
    val msgEnterEditorName: String
    fun msgEditorUpdated(name: String): String
    val msgFamilyTitleRemoved: String
    fun msgFamilyTitleSaved(title: String): String
    val msgEnterValidHttpsUrl: String
    val msgUrlSavedSyncing: String
    val msgUrlRemoved: String
    val msgScriptCodeCopied: String
    val msgExtractionError: String
    val msgEnterNameError: String
    val msgEnterPlaceError: String
    val msgEnterValidAmountError: String
    fun msgSavedOnline(naam: String, amount: Int): String
    fun msgSavedOffline(naam: String, amount: Int): String
    val msgRefreshFailed: String
    fun msgSyncedCount(count: Int): String
    fun msgConflictsCount(count: Int): String
    val msgNoPendingEntries: String
    val msgEntrySyncedSuccess: String
    val msgSyncFailed: String
    val msgEnterValidEditFields: String
    val msgEntryUpdated: String
    val msgUpdateFailed: String
    val msgEntryDeleted: String
    val msgDeleteFailed: String
    val msgFileOpenError: String
    val msgCsvSaved: String
    fun msgCsvFailed(err: String): String
    val msgPdfSaved: String
    fun msgPdfFailed(err: String): String
    val msgLanguageChanged: String

    // Repository & API errors
    val errUrlNotConfigured: String
    val errNoInternet: String
    val errInternetNeededForUpdate: String
    val errInternetNeededForDelete: String
    val errDuplicateConflict: String
    fun errServerHttp(code: Int): String
    val errLoadDataFailed: String
    val errNetworkConnectFailed: String
    val errUnknown: String
    val errSaveServerFailed: String
    val errUpdateFailedGeneric: String
    val errDeleteFailedGeneric: String

    // Speech & Parser notices
    val errSpeechUnavailable: String
    val errSpeechNoMatch: String
    val errSpeechTimeout: String
    val errSpeechAudio: String
    val errSpeechNetwork: String
    val errSpeechPermission: String
    val errSpeechGeneric: String
    val errNoSpeechCaptured: String
    val speechParserNotice: String

    // Export (CSV & PDF)
    val csvHeader: String
    val csvStatusSynced: String
    val csvStatusPending: String
    val csvStatusDuplicate: String
    fun csvTotalLine(count: Int, total: Long): String
    fun pdfTitle(familyTitle: String): String
    fun pdfExportDateLine(dateStr: String): String
    fun pdfSummaryLine(count: Int, formattedTotal: String): String
    fun pdfContinuationHeader(pageNumber: Int): String
    val pdfTableHeaders: List<String>
    fun pdfPageFooter(pageNumber: Int): String
}

object HindiStrings : AppStrings {
    override val language = AppLanguage.HINDI
    override val appName = "Nevta Diary"

    override val chooseLanguageTitle = "ऐप की भाषा चुनें / Choose Language"
    override val chooseLanguageSubtitle = "आप अपनी सुविधा के अनुसार हिन्दी या English में आगे बढ़ सकते हैं"
    override val continueInHindi = "हिन्दी में जारी रखें"
    override val continueInEnglish = "English"
    override val appLanguageCardTitle = "ऐप की भाषा (App Language)"
    override val appLanguageCardDesc = "पूरे ऐप की भाषा हिन्दी या English में बदलें।"

    override val navHome = "नेवता लिखें"
    override val navList = "पूरी डायरी"
    override val navSettings = "सेटिंग्स"

    override val onboardingTitle = "Nevta Diary में स्वागत है"
    override val onboardingSubtitle = "प्रथम सेटअप: भाषा, अपना नाम, परिवार शीर्षक, सुरक्षा PIN और Google Sheets लिंक दर्ज करें।"
    override val editorNameLabel = "संपादक का नाम"
    override val editorNamePlaceholder = "जैसे: राकेश कुमार"
    override val familyTitleOptionalLabel = "परिवार का नाम / शीर्षक (वैकल्पिक)"
    override val familyTitlePlaceholder = "जैसे: शर्मा परिवार"
    override val createPinLabel = "4-अंकीय सुरक्षा PIN बनाएं"
    override val createPinPlaceholder = "जैसे: 1234"
    override val createPinHelper = "भविष्य में Apps Script लिंक बदलने के लिए यही PIN लगेगा"
    override val scriptUrlOptionalLabel = "Google Apps Script लिंक (वैकल्पिक)"
    override val scriptUrlPlaceholder = "https://script.google.com/macros/s/.../exec"
    override val scriptUrlHelper = "चाहें तो अभी खाली छोड़ें और बाद में सेटिंग्स से जोड़ें"
    override val showScriptCodeToggle = "Google Sheets Apps Script कोड देखें / कॉपी करें"
    override val hideScriptCodeToggle = "Google Sheets कोड छिपाएं"
    override val scriptCodeGuideShort = "Google Sheets > Extensions > Apps Script में पेस्ट करें और Web App (Anyone) के रूप में Deploy करें:"
    override val copyFullCode = "पूरा कोड कॉपी करें"
    override val codeCopiedShort = "कोड कॉपी हो गया!"
    override val continueButton = "आगे बढ़ें"
    override val errEnterEditorName = "कृपया संपादक का नाम लिखें"
    override val errCreate4DigitPin = "कृपया 4 अंकों का सुरक्षा PIN बनाएं"
    override val errUrlMustStartHttpsOrEmpty = "लिंक https:// से शुरू होना चाहिए (या अभी खाली छोड़ दें)"

    override val welcomeMessage = "Nevta Diary में आपका हार्दिक स्वागत है"
    override val tapToContinue = "जारी रखने के लिए कहीं भी टैप करें"
    override fun greetUser(editorName: String) = "$editorName जी"
    override fun timeGreeting(hourOfDay: Int): String = when (hourOfDay) {
        in 5..11 -> "सुप्रभात"
        in 12..15 -> "शुभ दोपहर"
        in 16..20 -> "शुभ संध्या"
        else -> "शुभ रात्रि"
    }

    override fun editorByline(name: String) = "संपादक: $name"
    override val offlineBanner = "इंटरनेट नहीं है — प्रविष्टि फोन में सहेजी जाएगी और नेटवर्क आने पर अपने-आप सिंक होगी।"
    override val micPermissionDenied = "बोलकर नेवता लिखने के लिए माइक की अनुमति दें, या नीचे सीधे टाइप करें।"
    override val micStopContentDesc = "बोलना बंद करें"
    override val micStartContentDesc = "बोलकर नेवता दर्ज करें"
    override val micListening = "सुन रहे हैं… कृपया बोलें"
    override val micInstruction = "बोलने के लिए माइक दबाएं\nउदाहरण: \"रमेश यादव, हाजीपुर, 501\""
    override val extractingDetails = "विवरण निकाला जा रहा है..."
    override fun heardPrefix(spoken: String) = "सुना गया: \"$spoken\""
    override val nevtaDetailsHeader = "नेवता विवरण"
    override val clearFormContentDesc = "फ़ॉर्म साफ़ करें"
    override val fieldName = "नाम"
    override val fieldNamePlaceholder = "जैसे: रमेश यादव"
    override val fieldPlace = "पता / गाँव"
    override val fieldPlacePlaceholder = "जैसे: हाजीपुर"
    override val fieldAmount = "रकम (₹)"
    override val fieldAmountPlaceholder = "जैसे: 501"
    override val savingProgress = "सहेजा जा रहा है..."
    override val saveEntry = "सहेजें"
    override val lastFiveTitle = "अंतिम 5 प्रविष्टियाँ"
    override fun viewAllCount(count: Int) = "सभी देखें ($count)"
    override val emptyHomeEntriesHint = "अभी कोई प्रविष्टि नहीं है — ऊपर से पहली नेवता जोड़ें"
    override val syncPendingBadge = "सिंक बाकी"

    override val totalAmountLabel = "कुल नेवता राशि"
    override val entriesLabel = "प्रविष्टियाँ"
    override fun pendingEntriesBanner(count: Int) = "$count प्रविष्टियाँ सिंक बाकी हैं"
    override val syncingShort = "सिंक..."
    override val syncNow = "सिंक करें"
    override val searchHint = "नाम या पता से खोजें…"
    override val searchContentDesc = "खोजें"
    override val clearSearchContentDesc = "खोज साफ़ करें"
    override val exportPdf = "PDF डाउनलोड"
    override val exportCsv = "Excel / CSV"
    override val emptyDiaryMessage = "डायरी अभी खाली है।\nनीचे 'नेवता लिखें' टैब से पहली प्रविष्टि जोड़ें या ऊपर से खींचकर रिफ्रेश करें।"
    override fun noSearchMatch(query: String) = "\"$query\" के लिए कोई प्रविष्टि नहीं मिली।"
    override fun serialLabel(serial: Int) = "क्रम #$serial"
    override fun placeLine(place: String) = "पता: ${place.ifBlank { "-" }}"
    override fun addedByLine(addedBy: String) = "किसने जोड़ा: ${addedBy.ifBlank { "-" }}"
    override val duplicateCheckBadge = "डुप्लिकेट जाँच"

    override fun offlineBadge(pendingCount: Int) = if (pendingCount > 0) "ऑफलाइन ($pendingCount)" else "ऑफलाइन"
    override fun syncPendingCountBadge(pendingCount: Int) = "सिंक बाकी: $pendingCount"
    override val onlineBadge = "ऑनलाइन"

    override val settingsTitle = "सेटिंग्स"
    override val setupSheetsCardTitle = "Google Sheets लिंक सेटअप करें"
    override val setupSheetsCardDesc = "ऑनलाइन सिंक शुरू करने के लिए Google Apps Script कोड कॉपी करें और अपना लिंक जोड़ें।"
    override val openLinkAndCode = "लिंक और कोड खोलें"
    override val familyTitleSectionTitle = "परिवार का नाम / शीर्षक"
    override val familyTitleSectionDesc = "यहाँ अपने परिवार या आयोजन का शीर्षक लिखें — यह पूरे ऐप और PDF में दिखाई देगा।"
    override val familyTitleInputLabel = "परिवार का शीर्षक"
    override val familyTitleInputPlaceholder = "जैसे: शर्मा परिवार / पटेल परिवार"
    override val saveTitleButton = "शीर्षक सहेजें"
    override val editorSectionDesc = "डायरी में नई नेवता जोड़ने पर यही नाम 'किसने जोड़ा' के रूप में दर्ज होगा।"
    override val saveNameButton = "नाम सहेजें"
    override val syncAndBackupTitle = "सिंक और बैकअप"
    override val syncAndBackupDesc = "ऑफलाइन सहेजी गई प्रविष्टियाँ इंटरनेट आने पर स्वतः ऑनलाइन जुड़ जाती हैं।"
    override fun syncButtonLabel(count: Int) = "सिंक ($count)"
    override val refreshButtonLabel = "ताज़ा करें"
    override val themeCardTitle = "डार्क / लाइट थीम"
    override val themeDarkActive = "अभी डार्क मोड सक्रिय है (फ़ोन सेटिंग के अनुसार स्वतः)"
    override val themeLightActive = "अभी लाइट मोड सक्रिय है (फ़ोन सेटिंग के अनुसार स्वतः)"
    override val appTagline = "बिहार के शुभ अवसरों की पारंपरिक शगुन पुस्तिका"
    override val hiddenGearContentDesc = "डेवलपर स्क्रिप्ट सेटिंग"

    override val backLabel = "वापस जाएं"
    override val warningContentDesc = "चेतावनी"
    override val sensitiveSettingTitle = "चेतावनी: संवेदनशील सेटिंग!"
    override val sensitiveSettingDesc = "यह उन्नत डेवलपर क्षेत्र है। गलत Google Apps Script लिंक बदलने से ऐप का डेटा सेव और लोड होना बंद हो सकता है।"
    override fun waitSecondsText(seconds: Int) = "कृपया $seconds सेकंड प्रतीक्षा करें..."
    override val pinLabel = "PIN"
    override val pinPlaceholder = "अपना 4-अंकीय PIN दर्ज करें"
    override val wrongPinError = "गलत PIN! कृपया अपना बनाया हुआ सही PIN दर्ज करें।"
    override val continueAction = "जारी रखें (Continue)"
    override val googleSheetsSetupTitle = "Google Sheets सेटअप"
    override val changeScriptLinkTitle = "Apps Script लिंक बदलें"
    override val changePinOptionalLabel = "नया PIN बदलें (वैकल्पिक, 4 अंक)"
    override val changePinOptionalPlaceholder = "बदलने के लिए 4 अंक लिखें"
    override val scriptUrlLabel = "Google Apps Script URL"
    override val errPinExact4Digits = "PIN ठीक 4 अंकों का होना चाहिए"
    override val errUrlMustStartHttps = "लिंक https:// से शुरू होना चाहिए"
    override val saveLinkButton = "लिंक सहेजें"
    override val removeLinkButton = "लिंक हटाएं"
    override val cancelButton = "रद्द करें"
    override val appsScriptCodeSectionTitle = "Google Sheets Apps Script कोड"
    override val appsScriptStepsText =
        "1. नई Google Sheet खोलें → Extensions → Apps Script पर जाएं।\n" +
            "2. नीचे दिया पूरा कोड पेस्ट करके Save करें।\n" +
            "3. Deploy → New deployment → Web app चुनें।\n" +
            "4. 'Who has access' में Anyone चुनकर Deploy करें और मिला URL ऊपर पेस्ट करें।"

    override val duplicateWarningContentDesc = "डुप्लिकेट चेतावनी"
    override val duplicateFoundTitle = "समान प्रविष्टि मिली"
    override fun duplicateFoundMessage(naam: String, pata: String, formattedAmount: String) =
        "यह नाम पहले से है: $naam, $pata, $formattedAmount। फिर भी जोड़ें?"
    override val newEntryLabel = "नई प्रविष्टि:"
    override val yes = "हाँ"
    override val no = "नहीं"
    override val deleteConfirmContentDesc = "हटाने की पुष्टि"
    override val deleteEntryTitle = "प्रविष्टि हटाएं?"
    override fun deleteEntryConfirmMessage(naam: String, formattedAmount: String) =
        "क्या आप वाकई \"$naam\" ($formattedAmount) की नेवता प्रविष्टि हटाना चाहते हैं?"
    override val yesDeleteButton = "हाँ, हटाएं"
    override val editEntryTitle = "प्रविष्टि संपादित करें"
    override val forceSyncDuplicateButton = "डुप्लिकेट के बावजूद सिंक करें"
    override val processingText = "प्रक्रिया जारी है..."
    override val updateButton = "अपडेट करें"
    override val deleteButton = "हटाएं"
    override val closeButton = "बंद करें"

    override val msgEnterEditorName = "कृपया संपादक का नाम लिखें"
    override fun msgEditorUpdated(name: String) = "संपादक का नाम अपडेट हो गया: $name"
    override val msgFamilyTitleRemoved = "परिवार का शीर्षक हटाया गया"
    override fun msgFamilyTitleSaved(title: String) = "परिवार का शीर्षक सहेजा गया: $title"
    override val msgEnterValidHttpsUrl = "कृपया सही https:// Apps Script लिंक दर्ज करें"
    override val msgUrlSavedSyncing = "Apps Script लिंक सहेजा गया! डेटा सिंक हो रहा है..."
    override val msgUrlRemoved = "Apps Script लिंक हटाया गया"
    override val msgScriptCodeCopied = "Google Apps Script कोड कॉपी हो गया!"
    override val msgExtractionError = "विवरण निकालने में समस्या हुई"
    override val msgEnterNameError = "कृपया नाम दर्ज करें"
    override val msgEnterPlaceError = "कृपया पता / गाँव दर्ज करें"
    override val msgEnterValidAmountError = "कृपया सही रकम (संख्या में) दर्ज करें"
    override fun msgSavedOnline(naam: String, amount: Int) = "सफलतापूर्वक सहेजा गया! ($naam - ₹$amount)"
    override fun msgSavedOffline(naam: String, amount: Int) = "ऑफलाइन सहेजा गया (सिंक बाकी): $naam - ₹$amount"
    override val msgRefreshFailed = "रिफ्रेश नहीं हो सका"
    override fun msgSyncedCount(count: Int) = "$count प्रविष्टियाँ ऑनलाइन सिंक हो गईं!"
    override fun msgConflictsCount(count: Int) = "$count प्रविष्टि पहले से मौजूद है — कृपया सूची में जांचें"
    override val msgNoPendingEntries = "सिंक करने के लिए कोई लंबित प्रविष्टि नहीं है"
    override val msgEntrySyncedSuccess = "प्रविष्टि सफलतापूर्वक सिंक हो गई!"
    override val msgSyncFailed = "सिंक विफल रहा"
    override val msgEnterValidEditFields = "कृपया नाम, पता और सही रकम दर्ज करें"
    override val msgEntryUpdated = "प्रविष्टि अपडेट हो गई!"
    override val msgUpdateFailed = "अपडेट नहीं हो सका"
    override val msgEntryDeleted = "प्रविष्टि हटा दी गई"
    override val msgDeleteFailed = "हटाया नहीं जा सका"
    override val msgFileOpenError = "फ़ाइल खोली नहीं जा सकी"
    override val msgCsvSaved = "Excel / CSV फ़ाइल सफलतापूर्वक सहेजी गई!"
    override fun msgCsvFailed(err: String) = "CSV निर्यात विफल रहा: $err"
    override val msgPdfSaved = "PDF फ़ाइल सफलतापूर्वक सहेजी गई!"
    override fun msgPdfFailed(err: String) = "PDF निर्यात विफल रहा: $err"
    override val msgLanguageChanged = "ऐप की भाषा हिन्दी कर दी गई है"

    override val errUrlNotConfigured = "Google Apps Script लिंक सेट नहीं है। कृपया सेटिंग्स में लिंक जोड़ें।"
    override val errNoInternet = "इंटरनेट उपलब्ध नहीं है"
    override val errInternetNeededForUpdate = "अपडेट करने के लिए इंटरनेट आवश्यक है"
    override val errInternetNeededForDelete = "हटाने के लिए इंटरनेट आवश्यक है"
    override val errDuplicateConflict = "डुप्लिकेट त्रुटि"
    override fun errServerHttp(code: Int) = "सर्वर त्रुटि ($code)"
    override val errLoadDataFailed = "डेटा लोड करने में त्रुटि"
    override val errNetworkConnectFailed = "इंटरनेट से संपर्क नहीं हो सका"
    override val errUnknown = "अज्ञात त्रुटि"
    override val errSaveServerFailed = "सहेजने में सर्वर त्रुटि हुई"
    override val errUpdateFailedGeneric = "अपडेट करने में त्रुटि"
    override val errDeleteFailedGeneric = "हटाने में त्रुटि"

    override val errSpeechUnavailable = "इस डिवाइस पर वॉइस सेवा उपलब्ध नहीं है। कृपया विवरण टाइप करें।"
    override val errSpeechNoMatch = "आवाज़ समझ नहीं आई, कृपया फिर से बोलें।"
    override val errSpeechTimeout = "कोई आवाज़ सुनाई नहीं दी।"
    override val errSpeechAudio = "माइक्रोफ़ोन में समस्या आई।"
    override val errSpeechNetwork = "वॉइस पहचान के लिए इंटरनेट आवश्यक है, या कृपया टाइप करें।"
    override val errSpeechPermission = "माइक की अनुमति आवश्यक है।"
    override val errSpeechGeneric = "बोलने में त्रुटि हुई, कृपया पुनः प्रयास करें।"
    override val errNoSpeechCaptured = "कोई आवाज़ प्राप्त नहीं हुई।"
    override val speechParserNotice = "सुने गए शब्दों से ऑन-डिवाइस पार्सिंग द्वारा विवरण भरा गया है (उन्नत Gemini AI के लिए Firebase आवश्यक है)। कृपया विवरण जांच लें।"

    override val csvHeader = "क्रम,नाम,पता,रकम (₹),किसने जोड़ा,स्थिति"
    override val csvStatusSynced = "सहेजा गया"
    override val csvStatusPending = "सिंक बाकी"
    override val csvStatusDuplicate = "डुप्लिकेट जाँच बाकी"
    override fun csvTotalLine(count: Int, total: Long) = ",कुल प्रविष्टियाँ: $count,कुल रकम,$total,,"
    override fun pdfTitle(familyTitle: String) = if (familyTitle.isNotBlank()) {
        "Nevta Diary — ${familyTitle.trim()}"
    } else {
        "Nevta Diary — अभिलेख"
    }
    override fun pdfExportDateLine(dateStr: String) = "निर्यात दिनांक: $dateStr"
    override fun pdfSummaryLine(count: Int, formattedTotal: String) =
        "कुल प्रविष्टियाँ: $count     |     कुल नेवता राशि: $formattedTotal"
    override fun pdfContinuationHeader(pageNumber: Int) = "Nevta Diary — पृष्ठ $pageNumber"
    override val pdfTableHeaders = listOf("क्रम", "नाम", "पता", "रकम (₹)", "किसने जोड़ा")
    override fun pdfPageFooter(pageNumber: Int) = "पृष्ठ $pageNumber"
}

object EnglishStrings : AppStrings {
    override val language = AppLanguage.ENGLISH
    override val appName = "Nevta Diary"

    override val chooseLanguageTitle = "Choose App Language / भाषा चुनें"
    override val chooseLanguageSubtitle = "Members can continue in English or हिन्दी anytime"
    override val continueInHindi = "हिन्दी"
    override val continueInEnglish = "Continue in English"
    override val appLanguageCardTitle = "App Language (ऐप की भाषा)"
    override val appLanguageCardDesc = "Switch the entire app between English and हिन्दी."

    override val navHome = "Add Nevta"
    override val navList = "Full Diary"
    override val navSettings = "Settings"

    override val onboardingTitle = "Welcome to Nevta Diary"
    override val onboardingSubtitle = "First-time setup: select language, enter your name, family title, security PIN, and Google Sheets link."
    override val editorNameLabel = "Editor Name"
    override val editorNamePlaceholder = "e.g. Rakesh Kumar"
    override val familyTitleOptionalLabel = "Family Title / Event Name (Optional)"
    override val familyTitlePlaceholder = "e.g. Sharma Family"
    override val createPinLabel = "Create 4-digit Security PIN"
    override val createPinPlaceholder = "e.g. 1234"
    override val createPinHelper = "This PIN protects your Google Apps Script link in the future"
    override val scriptUrlOptionalLabel = "Google Apps Script Link (Optional)"
    override val scriptUrlPlaceholder = "https://script.google.com/macros/s/.../exec"
    override val scriptUrlHelper = "You can leave this empty now and add it later in Settings"
    override val showScriptCodeToggle = "View / Copy Google Sheets Apps Script Code"
    override val hideScriptCodeToggle = "Hide Google Sheets Code"
    override val scriptCodeGuideShort = "Paste into Google Sheets > Extensions > Apps Script and deploy as Web App (Anyone):"
    override val copyFullCode = "Copy Full Code"
    override val codeCopiedShort = "Code Copied!"
    override val continueButton = "Continue"
    override val errEnterEditorName = "Please enter the editor name"
    override val errCreate4DigitPin = "Please create a 4-digit security PIN"
    override val errUrlMustStartHttpsOrEmpty = "Link must start with https:// (or leave empty for now)"

    override val welcomeMessage = "Warm welcome to Nevta Diary"
    override val tapToContinue = "Tap anywhere to continue"
    override fun greetUser(editorName: String) = "$editorName Ji"
    override fun timeGreeting(hourOfDay: Int): String = when (hourOfDay) {
        in 5..11 -> "Good Morning (सुप्रभात)"
        in 12..15 -> "Good Afternoon (शुभ दोपहर)"
        in 16..20 -> "Good Evening (शुभ संध्या)"
        else -> "Good Night (शुभ रात्रि)"
    }

    override fun editorByline(name: String) = "Editor: $name"
    override val offlineBanner = "No internet — entry will be saved on this phone and synced automatically when online."
    override val micPermissionDenied = "Allow microphone permission to speak entries, or type directly below."
    override val micStopContentDesc = "Stop listening"
    override val micStartContentDesc = "Speak to add Nevta"
    override val micListening = "Listening… please speak"
    override val micInstruction = "Tap the mic to speak\nExample: \"Ramesh Yadav, Hajipur, 501\""
    override val extractingDetails = "Extracting details..."
    override fun heardPrefix(spoken: String) = "Heard: \"$spoken\""
    override val nevtaDetailsHeader = "Nevta Details"
    override val clearFormContentDesc = "Clear form"
    override val fieldName = "Name"
    override val fieldNamePlaceholder = "e.g. Ramesh Yadav"
    override val fieldPlace = "Address / Village"
    override val fieldPlacePlaceholder = "e.g. Hajipur"
    override val fieldAmount = "Amount (₹)"
    override val fieldAmountPlaceholder = "e.g. 501"
    override val savingProgress = "Saving..."
    override val saveEntry = "Save"
    override val lastFiveTitle = "Last 5 Entries"
    override fun viewAllCount(count: Int) = "View All ($count)"
    override val emptyHomeEntriesHint = "No entries yet — add your first Nevta above"
    override val syncPendingBadge = "Sync Pending"

    override val totalAmountLabel = "Total Nevta Amount"
    override val entriesLabel = "Entries"
    override fun pendingEntriesBanner(count: Int) = "$count entries pending sync"
    override val syncingShort = "Syncing..."
    override val syncNow = "Sync Now"
    override val searchHint = "Search by name or place…"
    override val searchContentDesc = "Search"
    override val clearSearchContentDesc = "Clear search"
    override val exportPdf = "Download PDF"
    override val exportCsv = "Excel / CSV"
    override val emptyDiaryMessage = "The diary is empty.\nAdd your first entry from the 'Add Nevta' tab or pull down to refresh."
    override fun noSearchMatch(query: String) = "No entries found for \"$query\"."
    override fun serialLabel(serial: Int) = "No. #$serial"
    override fun placeLine(place: String) = "Place: ${place.ifBlank { "-" }}"
    override fun addedByLine(addedBy: String) = "Added by: ${addedBy.ifBlank { "-" }}"
    override val duplicateCheckBadge = "Duplicate Check"

    override fun offlineBadge(pendingCount: Int) = if (pendingCount > 0) "Offline ($pendingCount)" else "Offline"
    override fun syncPendingCountBadge(pendingCount: Int) = "Pending: $pendingCount"
    override val onlineBadge = "Online"

    override val settingsTitle = "Settings"
    override val setupSheetsCardTitle = "Set up Google Sheets Link"
    override val setupSheetsCardDesc = "Copy the Google Apps Script code and add your link to start syncing online."
    override val openLinkAndCode = "Open Link & Code"
    override val familyTitleSectionTitle = "Family Title / Name"
    override val familyTitleSectionDesc = "Enter your family or event title — shown across the app and in PDF exports."
    override val familyTitleInputLabel = "Family Title"
    override val familyTitleInputPlaceholder = "e.g. Sharma Family / Patel Family"
    override val saveTitleButton = "Save Title"
    override val editorSectionDesc = "This name is recorded under 'Added by' whenever you add a new Nevta entry."
    override val saveNameButton = "Save Name"
    override val syncAndBackupTitle = "Sync & Backup"
    override val syncAndBackupDesc = "Entries saved offline are uploaded automatically when internet returns."
    override fun syncButtonLabel(count: Int) = "Sync ($count)"
    override val refreshButtonLabel = "Refresh"
    override val themeCardTitle = "Dark / Light Theme"
    override val themeDarkActive = "Dark mode active (follows system setting)"
    override val themeLightActive = "Light mode active (follows system setting)"
    override val appTagline = "Traditional digital ledger for auspicious wedding gifts"
    override val hiddenGearContentDesc = "Developer script settings"

    override val backLabel = "Back"
    override val warningContentDesc = "Warning"
    override val sensitiveSettingTitle = "Warning: Sensitive Setting!"
    override val sensitiveSettingDesc = "Advanced configuration area. Entering an invalid Google Apps Script link may stop saving and loading entries."
    override fun waitSecondsText(seconds: Int) = "Please wait $seconds seconds..."
    override val pinLabel = "PIN"
    override val pinPlaceholder = "Enter your 4-digit PIN"
    override val wrongPinError = "Incorrect PIN! Please enter the 4-digit PIN you created."
    override val continueAction = "Continue"
    override val googleSheetsSetupTitle = "Google Sheets Setup"
    override val changeScriptLinkTitle = "Change Apps Script Link"
    override val changePinOptionalLabel = "Change PIN (Optional, 4 digits)"
    override val changePinOptionalPlaceholder = "Enter 4 digits to update"
    override val scriptUrlLabel = "Google Apps Script URL"
    override val errPinExact4Digits = "PIN must be exactly 4 digits"
    override val errUrlMustStartHttps = "Link must start with https://"
    override val saveLinkButton = "Save Link"
    override val removeLinkButton = "Remove Link"
    override val cancelButton = "Cancel"
    override val appsScriptCodeSectionTitle = "Google Sheets Apps Script Code"
    override val appsScriptStepsText =
        "1. Open a new Google Sheet → Extensions → Apps Script.\n" +
            "2. Paste the full code below and Save.\n" +
            "3. Click Deploy → New deployment → Web app.\n" +
            "4. Set 'Who has access' to Anyone, Deploy, and paste the Web App URL above."

    override val duplicateWarningContentDesc = "Duplicate warning"
    override val duplicateFoundTitle = "Duplicate Entry Found"
    override fun duplicateFoundMessage(naam: String, pata: String, formattedAmount: String) =
        "This name already exists: $naam, $pata, $formattedAmount. Add anyway?"
    override val newEntryLabel = "New entry:"
    override val yes = "Yes"
    override val no = "No"
    override val deleteConfirmContentDesc = "Delete confirmation"
    override val deleteEntryTitle = "Delete Entry?"
    override fun deleteEntryConfirmMessage(naam: String, formattedAmount: String) =
        "Are you sure you want to delete \"$naam\" ($formattedAmount)?"
    override val yesDeleteButton = "Yes, Delete"
    override val editEntryTitle = "Edit Entry"
    override val forceSyncDuplicateButton = "Sync Despite Duplicate"
    override val processingText = "Processing..."
    override val updateButton = "Update"
    override val deleteButton = "Delete"
    override val closeButton = "Close"

    override val msgEnterEditorName = "Please enter the editor name"
    override fun msgEditorUpdated(name: String) = "Editor name updated: $name"
    override val msgFamilyTitleRemoved = "Family title removed"
    override fun msgFamilyTitleSaved(title: String) = "Family title saved: $title"
    override val msgEnterValidHttpsUrl = "Please enter a valid https:// Apps Script link"
    override val msgUrlSavedSyncing = "Apps Script link saved! Syncing data..."
    override val msgUrlRemoved = "Apps Script link removed"
    override val msgScriptCodeCopied = "Google Apps Script code copied!"
    override val msgExtractionError = "Could not extract details from speech"
    override val msgEnterNameError = "Please enter a name"
    override val msgEnterPlaceError = "Please enter a place / village"
    override val msgEnterValidAmountError = "Please enter a valid numeric amount"
    override fun msgSavedOnline(naam: String, amount: Int) = "Saved successfully! ($naam - ₹$amount)"
    override fun msgSavedOffline(naam: String, amount: Int) = "Saved offline (sync pending): $naam - ₹$amount"
    override val msgRefreshFailed = "Could not refresh entries"
    override fun msgSyncedCount(count: Int) = "$count entries synced online!"
    override fun msgConflictsCount(count: Int) = "$count entry already exists — please review in diary"
    override val msgNoPendingEntries = "No pending entries to sync"
    override val msgEntrySyncedSuccess = "Entry synced successfully!"
    override val msgSyncFailed = "Sync failed"
    override val msgEnterValidEditFields = "Please enter valid name, place, and amount"
    override val msgEntryUpdated = "Entry updated!"
    override val msgUpdateFailed = "Could not update entry"
    override val msgEntryDeleted = "Entry deleted"
    override val msgDeleteFailed = "Could not delete entry"
    override val msgFileOpenError = "Could not open file"
    override val msgCsvSaved = "Excel / CSV file saved successfully!"
    override fun msgCsvFailed(err: String) = "CSV export failed: $err"
    override val msgPdfSaved = "PDF file saved successfully!"
    override fun msgPdfFailed(err: String) = "PDF export failed: $err"
    override val msgLanguageChanged = "App language switched to English"

    override val errUrlNotConfigured = "Google Apps Script link is not set. Add it in Settings."
    override val errNoInternet = "No internet connection"
    override val errInternetNeededForUpdate = "Internet connection required to update"
    override val errInternetNeededForDelete = "Internet connection required to delete"
    override val errDuplicateConflict = "Duplicate conflict"
    override fun errServerHttp(code: Int) = "Server error ($code)"
    override val errLoadDataFailed = "Failed to load data"
    override val errNetworkConnectFailed = "Could not connect to internet"
    override val errUnknown = "Unknown error"
    override val errSaveServerFailed = "Server error while saving"
    override val errUpdateFailedGeneric = "Error updating entry"
    override val errDeleteFailedGeneric = "Error deleting entry"

    override val errSpeechUnavailable = "Voice recognition is unavailable on this device. Please type details."
    override val errSpeechNoMatch = "Could not recognize speech, please try again."
    override val errSpeechTimeout = "No speech detected."
    override val errSpeechAudio = "Microphone audio error."
    override val errSpeechNetwork = "Internet required for voice recognition, or type manually."
    override val errSpeechPermission = "Microphone permission is required."
    override val errSpeechGeneric = "Voice input error, please try again."
    override val errNoSpeechCaptured = "No voice input captured."
    override val speechParserNotice = "Filled using on-device speech parsing (Firebase is required for advanced Gemini AI). Please verify the fields."

    override val csvHeader = "Serial,Name,Place,Amount (INR),Added By,Status"
    override val csvStatusSynced = "Synced"
    override val csvStatusPending = "Sync Pending"
    override val csvStatusDuplicate = "Duplicate Check"
    override fun csvTotalLine(count: Int, total: Long) = ",Total Entries: $count,Total Amount,$total,,"
    override fun pdfTitle(familyTitle: String) = if (familyTitle.isNotBlank()) {
        "Nevta Diary — ${familyTitle.trim()}"
    } else {
        "Nevta Diary — Ledger"
    }
    override fun pdfExportDateLine(dateStr: String) = "Exported: $dateStr"
    override fun pdfSummaryLine(count: Int, formattedTotal: String) =
        "Total Entries: $count     |     Total Amount: $formattedTotal"
    override fun pdfContinuationHeader(pageNumber: Int) = "Nevta Diary — Page $pageNumber"
    override val pdfTableHeaders = listOf("No.", "Name", "Place", "Amount (₹)", "Added By")
    override fun pdfPageFooter(pageNumber: Int) = "Page $pageNumber"
}
