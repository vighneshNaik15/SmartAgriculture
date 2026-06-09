import java.awt.*;

/**
 * AppSettings - Global singleton for theme and language settings
 */
public class AppSettings {

    public enum Language { ENGLISH, HINDI, MARATHI }
    public enum Theme { LIGHT, DARK }

    private static Language currentLanguage = Language.ENGLISH;
    private static Theme currentTheme = Theme.LIGHT;

    // ── Theme Colors ─────────────────────────────────────────────
    public static Color getBg()         { return currentTheme == Theme.DARK ? new Color(18, 18, 18)   : Color.WHITE; }
    public static Color getCardBg()     { return currentTheme == Theme.DARK ? new Color(30, 30, 30)   : Color.WHITE; }
    public static Color getSidebarBg()  { return currentTheme == Theme.DARK ? new Color(24, 24, 24)   : Color.WHITE; }
    public static Color getNavBg()      { return currentTheme == Theme.DARK ? new Color(10, 10, 10)   : Color.WHITE; }
    public static Color getTextPrimary(){ return currentTheme == Theme.DARK ? new Color(240, 240, 240): new Color(17, 24, 39); }
    public static Color getTextSecondary(){return currentTheme == Theme.DARK ? new Color(160,160,160) : new Color(107, 114, 128); }
    public static Color getBorder()     { return currentTheme == Theme.DARK ? new Color(50, 50, 50)   : new Color(229, 231, 235); }
    public static Color getInputBg()    { return currentTheme == Theme.DARK ? new Color(40, 40, 40)   : new Color(249, 250, 251); }
    public static Color getHeroBg1()    { return currentTheme == Theme.DARK ? new Color(10, 40, 20)   : new Color(240, 253, 244); }
    public static Color getHeroBg2()    { return currentTheme == Theme.DARK ? new Color(15, 55, 28)   : new Color(220, 252, 231); }
    public static Color getAccent()     { return new Color(22, 101, 52); }
    public static Color getAccentLight(){ return currentTheme == Theme.DARK ? new Color(20, 60, 35)   : new Color(240, 253, 244); }

    // ── Language ─────────────────────────────────────────────────
    public static Language getLanguage() { return currentLanguage; }
    public static Theme getTheme()       { return currentTheme; }

    public static void setLanguage(Language lang) { currentLanguage = lang; }
    public static void setTheme(Theme theme)       { currentTheme = theme; }
    public static void toggleTheme() {
        currentTheme = (currentTheme == Theme.LIGHT) ? Theme.DARK : Theme.LIGHT;
    }
    public static boolean isDark() { return currentTheme == Theme.DARK; }

    // ── Font Support for Devnagari (Hindi/Marathi) ────────────────
    public static Font getFont(int style, int size) {
        if (currentLanguage == Language.HINDI || currentLanguage == Language.MARATHI) {
            return new Font("Nirmala UI", style, size);
        }
        return new Font("Segoe UI", style, size);
    }

    public static Font getFont(String family, int style, int size) {
        if ("Segoe UI".equalsIgnoreCase(family) && (currentLanguage == Language.HINDI || currentLanguage == Language.MARATHI)) {
            return new Font("Nirmala UI", style, size);
        }
        return new Font(family, style, size);
    }

    // ── Translations ─────────────────────────────────────────────
    public static String t(String key) {
        switch (currentLanguage) {
            case HINDI:   return HINDI_MAP.getOrDefault(key, key);
            case MARATHI: return MARATHI_MAP.getOrDefault(key, key);
            default:      return key;
        }
    }

    // Hindi translations
    private static final java.util.Map<String, String> HINDI_MAP = new java.util.HashMap<>();
    // Marathi translations
    private static final java.util.Map<String, String> MARATHI_MAP = new java.util.HashMap<>();

    static {
        // Hindi
        HINDI_MAP.put("Smart Agriculture", "स्मार्ट कृषि");
        HINDI_MAP.put("for a Better Tomorrow", "बेहतर कल के लिए");
        HINDI_MAP.put("Welcome Back", "वापस स्वागत है");
        HINDI_MAP.put("Sign in to manage your farm", "अपना खेत प्रबंधित करने के लिए साइन इन करें");
        HINDI_MAP.put("Username", "उपयोगकर्ता नाम");
        HINDI_MAP.put("Password", "पासवर्ड");
        HINDI_MAP.put("Sign In", "साइन इन");
        HINDI_MAP.put("Register here", "यहाँ पंजीकरण करें");
        HINDI_MAP.put("Logout", "लॉग आउट");
        HINDI_MAP.put("Crop Management", "फसल प्रबंधन");
        HINDI_MAP.put("Crop Suggestion", "फसल सुझाव");
        HINDI_MAP.put("Market Prices", "बाजार मूल्य");
        HINDI_MAP.put("Weather", "मौसम");
        HINDI_MAP.put("Equipment", "उपकरण");
        HINDI_MAP.put("Reports", "रिपोर्ट");
        HINDI_MAP.put("Admin Panel", "व्यवस्थापक पैनल");
        HINDI_MAP.put("Get Started", "शुरू करें");
        HINDI_MAP.put("Total Crops", "कुल फसलें");
        HINDI_MAP.put("Farmers Connected", "किसान जुड़े");
        HINDI_MAP.put("Crops Analyzed", "फसलें विश्लेषित");
        HINDI_MAP.put("Villages Covered", "गाँव कवर किए");
        HINDI_MAP.put("Average Yield Increase", "औसत उपज वृद्धि");
        HINDI_MAP.put("Quick Access Modules", "त्वरित पहुँच मॉड्यूल");
        HINDI_MAP.put("AI Crop Recommendation", "AI फसल सिफारिश");
        HINDI_MAP.put("Real-time Weather", "वास्तविक समय मौसम");
        HINDI_MAP.put("Market Insights", "बाजार अंतर्दृष्टि");
        HINDI_MAP.put("Expert Guidance", "विशेषज्ञ मार्गदर्शन");
        HINDI_MAP.put("Add Crop", "फसल जोड़ें");
        HINDI_MAP.put("Update", "अपडेट");
        HINDI_MAP.put("Delete", "हटाएं");
        HINDI_MAP.put("Clear", "साफ करें");
        HINDI_MAP.put("Search", "खोजें");
        HINDI_MAP.put("Crop Name", "फसल का नाम");
        HINDI_MAP.put("Season", "मौसम");
        HINDI_MAP.put("Fertilizer Used", "उपयोग किया गया उर्वरक");
        HINDI_MAP.put("Water Requirement", "पानी की आवश्यकता");
        HINDI_MAP.put("Expected Yield", "अपेक्षित उपज");
        HINDI_MAP.put("Home", "होम");
        HINDI_MAP.put("Fertilizer", "उर्वरक");
        HINDI_MAP.put("Weather Info", "मौसम जानकारी");
        HINDI_MAP.put("Generate Report", "रिपोर्ट बनाएं");
        HINDI_MAP.put("Dark Mode", "डार्क मोड");
        HINDI_MAP.put("Light Mode", "लाइट मोड");
        HINDI_MAP.put("Disease Predictor", "रोग निदानकर्ता");
        HINDI_MAP.put("AI Crop Disease Diagnostic Center", "AI फसल रोग निदान केंद्र");
        HINDI_MAP.put("Upload a photo of a fruit or vegetable to diagnose health", "स्वास्थ्य की जांच के लिए फल या सब्जी की तस्वीर अपलोड करें");
        HINDI_MAP.put("Disease Detector", "रोग डिटेक्टर");
        HINDI_MAP.put("Upload Photo", "फोटो अपलोड करें");
        HINDI_MAP.put("Analyzing leaf/fruit surface...", "पत्ती/फल की सतह का विश्लेषण...");
        HINDI_MAP.put("Organic Remedy", "जैविक उपचार");
        HINDI_MAP.put("Chemical Remedy", "रासायनिक उपचार");
        HINDI_MAP.put("Fresh (Healthy)", "ताजा (स्वस्थ)");
        HINDI_MAP.put("Tomato Late Blight", "टमाटर लेट ब्लाइट");
        HINDI_MAP.put("Apple Scab", "सेब पपड़ी");
        HINDI_MAP.put("Healthy", "स्वस्थ");
        HINDI_MAP.put("Diseased", "रोगग्रस्त");
        HINDI_MAP.put("Reset", "रीसेट करें");

        // Marathi
        MARATHI_MAP.put("Smart Agriculture", "स्मार्ट शेती");
        MARATHI_MAP.put("for a Better Tomorrow", "उज्ज्वल उद्यासाठी");
        MARATHI_MAP.put("Welcome Back", "पुन्हा स्वागत आहे");
        MARATHI_MAP.put("Sign in to manage your farm", "आपली शेती व्यवस्थापित करण्यासाठी साइन इन करा");
        MARATHI_MAP.put("Username", "वापरकर्ता नाव");
        MARATHI_MAP.put("Password", "पासवर्ड");
        MARATHI_MAP.put("Sign In", "साइन इन");
        MARATHI_MAP.put("Register here", "येथे नोंदणी करा");
        MARATHI_MAP.put("Logout", "लॉग आउट");
        MARATHI_MAP.put("Crop Management", "पीक व्यवस्थापन");
        MARATHI_MAP.put("Crop Suggestion", "पीक सूचना");
        MARATHI_MAP.put("Market Prices", "बाजार भाव");
        MARATHI_MAP.put("Weather", "हवामान");
        MARATHI_MAP.put("Equipment", "उपकरणे");
        MARATHI_MAP.put("Reports", "अहवाल");
        MARATHI_MAP.put("Admin Panel", "प्रशासक पॅनेल");
        MARATHI_MAP.put("Get Started", "सुरू करा");
        MARATHI_MAP.put("Total Crops", "एकूण पिके");
        MARATHI_MAP.put("Farmers Connected", "शेतकरी जोडले");
        MARATHI_MAP.put("Crops Analyzed", "पिके विश्लेषित");
        MARATHI_MAP.put("Villages Covered", "गावे समाविष्ट");
        MARATHI_MAP.put("Average Yield Increase", "सरासरी उत्पादन वाढ");
        MARATHI_MAP.put("Quick Access Modules", "जलद प्रवेश मॉड्यूल");
        MARATHI_MAP.put("AI Crop Recommendation", "AI पीक शिफारस");
        MARATHI_MAP.put("Real-time Weather", "रिअल-टाइम हवामान");
        MARATHI_MAP.put("Market Insights", "बाजार अंतर्दृष्टी");
        MARATHI_MAP.put("Expert Guidance", "तज्ञ मार्गदर्शन");
        MARATHI_MAP.put("Add Crop", "पीक जोडा");
        MARATHI_MAP.put("Update", "अपडेट");
        MARATHI_MAP.put("Delete", "हटवा");
        MARATHI_MAP.put("Clear", "साफ करा");
        MARATHI_MAP.put("Search", "शोधा");
        MARATHI_MAP.put("Crop Name", "पिकाचे नाव");
        MARATHI_MAP.put("Season", "हंगाम");
        MARATHI_MAP.put("Fertilizer Used", "वापरलेले खत");
        MARATHI_MAP.put("Water Requirement", "पाण्याची गरज");
        MARATHI_MAP.put("Expected Yield", "अपेक्षित उत्पादन");
        MARATHI_MAP.put("Home", "मुख्यपृष्ठ");
        MARATHI_MAP.put("Fertilizer", "खत");
        MARATHI_MAP.put("Weather Info", "हवामान माहिती");
        MARATHI_MAP.put("Generate Report", "अहवाल तयार करा");
        MARATHI_MAP.put("Dark Mode", "डार्क मोड");
        MARATHI_MAP.put("Light Mode", "लाइट मोड");
        MARATHI_MAP.put("Disease Predictor", "रोग निदानकर्ता");
        MARATHI_MAP.put("AI Crop Disease Diagnostic Center", "AI पीक रोग निदान केंद्र");
        MARATHI_MAP.put("Upload a photo of a fruit or vegetable to diagnose health", "आरोग्य तपासण्यासाठी फळ किंवा भाजीचे छायाचित्र अपलोड करा");
        MARATHI_MAP.put("Disease Detector", "रोग डिटेक्टर");
        MARATHI_MAP.put("Upload Photo", "फोटो अपलोड करा");
        MARATHI_MAP.put("Analyzing leaf/fruit surface...", "पाने/फळांच्या पृष्ठभागाचे विश्लेषण...");
        MARATHI_MAP.put("Organic Remedy", "सेंद्रिय उपाय");
        MARATHI_MAP.put("Chemical Remedy", "रासायनिक उपाय");
        MARATHI_MAP.put("Fresh (Healthy)", "ताजे (निरोगी)");
        MARATHI_MAP.put("Tomato Late Blight", "टोमॅटो लेट ब्लाइट");
        MARATHI_MAP.put("Apple Scab", "सफरचंद खरुज");
        MARATHI_MAP.put("Healthy", "निरोगी");
        MARATHI_MAP.put("Diseased", "रोगग्रस्त");
        MARATHI_MAP.put("Reset", "रीसेट करा");
    }
}

