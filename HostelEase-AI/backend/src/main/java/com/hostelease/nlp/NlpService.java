package com.hostelease.nlp;

import java.text.Normalizer;
import java.util.*;

/**
 * Rule-based multilingual NLP engine (English, Hindi, Marathi; Devanagari and romanized text).
 * It is NOT a trained machine-learning model and reports no confidence values.
 *
 * Sentiment score conversion:
 *   sum  = sum of word weights (negation flips sign, intensifier x1.5)
 *   raw  = tanh(sum / 3)                 -> range (-1, 1), 0 when no signal words
 *   score = round((raw + 1) / 2 * 100)   -> 0..100, 50 = neutral
 * Sentiment emoji (e.g. 😡 😟 🙂 😄) are scored like words, so a complaint can express its mood with emoji alone.
 * Labels: 0-19 Very Negative, 20-39 Negative, 40-59 Neutral, 60-79 Positive, 80-100 Very Positive.
 *
 * Language handling: sentiment, category and hazard rules for all three languages are applied together
 * (complaints are often code-mixed). The detected language is reported for transparency only.
 * Negation: English negators come BEFORE the word ("not good"); Hindi/Marathi negators come AFTER
 * ("अच्छा नहीं", "चांगले नाही"), so both windows are checked for the Hindi/Marathi negator set.
 * Devanagari words are matched by prefix (3+ characters) to tolerate inflection.
 */
public class NlpService {
    public static final String MODEL_NAME = "HostelEase Rule-Based NLP (English/Hindi/Marathi lexicon + keyword rules)";
    public static final String MODEL_VERSION = "2.0.0";

    public record Analysis(String sentimentLabel, int sentimentScore, String moodEmoji,
                           String category, String urgency, boolean hazardDetected,
                           List<String> signals, String explanation,
                           String modelName, String modelVersion, String method,
                           String language, String languageName) {}

    /** Sentiment emoji -> weight (same scale as the word lexicon). Keyed by Unicode code point. */
    private static final Map<Integer, Double> EMOJI_LEXICON = new HashMap<>();
    private static void emo(double weight, int... codePoints) { for (int cp : codePoints) EMOJI_LEXICON.put(cp, weight); }

    private static String n(String s) { return Normalizer.normalize(s, Normalizer.Form.NFC).toLowerCase(Locale.ROOT); }

    private static final Map<String, Double> LEXICON = new HashMap<>();      // exact match (Latin + Devanagari)
    private static final Map<String, Double> DEV_LEXICON = new HashMap<>();  // prefix match (Devanagari, len >= 3)
    private static final Set<String> NEGATORS = Set.of("not", "no", "never", "isn't", "wasn't", "don't", "doesn't", "cannot", "can't", "without");
    private static final Set<String> POST_NEGATORS = new HashSet<>();
    private static final Set<String> INTENSIFIERS = new HashSet<>();
    private static final Map<String, List<String>> CATEGORY_KEYWORDS = new LinkedHashMap<>();
    private record Hazard(String phrase, String level) {}
    private static final List<Hazard> HAZARDS = new ArrayList<>();
    private static final List<String> LEVELS = List.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private static final Set<String> MR_DEV = new HashSet<>(), HI_DEV = new HashSet<>(), MR_ROM = new HashSet<>(), HI_ROM = new HashSet<>();

    private static List<String> words(String s) {
        List<String> out = new ArrayList<>();
        for (String w : s.split("[\\s,]+")) if (!w.isBlank()) out.add(n(w));
        return out;
    }
    private static void lex(double weight, String list) {
        for (String w : words(list)) { LEXICON.put(w, weight); if (isDev(w) && w.length() >= 3) DEV_LEXICON.put(w, weight); }
    }
    private static void cat(String name, String csv) {
        List<String> kws = new ArrayList<>();
        for (String k : csv.split(",")) if (!k.isBlank()) kws.add(n(k.trim()));
        CATEGORY_KEYWORDS.put(name, kws);
    }
    private static void hz(String level, String csv) {
        for (String p : csv.split(",")) if (!p.isBlank()) HAZARDS.add(new Hazard(n(p.trim()), level));
    }
    private static boolean isDev(String tok) { return !tok.isEmpty() && tok.charAt(0) >= 0x0900 && tok.charAt(0) <= 0x097F; }

    static {
        // ---- sentiment: English ----
        lex(-1.5, "terrible awful worst horrible disgusting filthy dirty unacceptable pathetic angry furious unsafe dangerous broken stinks smell rotten stale bad poor useless frustrated frustrating worried scared harassed disconnected dark leaking contaminated sparks sparking exposed shock fire smoke stolen theft threat sewage overflowing");
        lex(-1.0, "slow delayed problem issue complaint failing fails failed noisy noise pending irritating annoying uncomfortable damaged");
        lex(1.2, "good nice clean helpful fixed resolved working great thanks thank satisfied comfortable quick prompt improved");
        lex(2.0, "excellent amazing wonderful fantastic perfect awesome love loved delicious outstanding superb");
        // ---- sentiment: Hindi + Marathi (Devanagari) ----
        lex(-1.5, "खराब गंदा गंदी गंदे गंदगी बदबू भयानक बेकार परेशान गुस्सा असुरक्षित खतरनाक टूटा सड़ा बासी घटिया घाण घाणेरडा घाणेरडी घाणेरडे दुर्गंध भयंकर त्रास राग धोकादायक तुटलेले तुटले शिळे सडलेले निकृष्ट भीती निराश");
        lex(-1.0, "धीमा धीमी देरी समस्या शिकायत शोर हळू उशीर तक्रार गोंधळ गोंगाट");
        lex(1.2, "अच्छा अच्छी अच्छे बढ़िया साफ धन्यवाद शुक्रिया संतुष्ट चांगले चांगला चांगली छान स्वच्छ आभार समाधान उत्तम मस्त");
        lex(2.0, "उत्कृष्ट शानदार बेहतरीन अप्रतिम");
        // ---- sentiment: romanized Hindi/Marathi ----
        lex(-1.5, "kharab kharaab gandi ganda gandagi badbu bekar pareshan ghatiya ghan ghanerda ghaneri durgandh tras bhayankar");
        lex(-1.0, "deri ushir halu shor awaaz samasya shikayat");
        lex(1.2, "accha achha achi achcha badhiya saaf swachh dhanyavaad dhanyavad shukriya chhan changla changle changli uttam mast");
        lex(2.0, "shandar behtareen apratim utkrusht");

        // ---- sentiment: emoji (so a complaint can carry its mood without any sentiment word) ----
        emo(-3.0, 0x1F621, 0x1F92C, 0x1F47F);                                   // 😡 🤬 👿  very negative
        emo(-2.0, 0x1F620, 0x1F624, 0x1F4A2, 0x1F92E, 0x1F922);                 // 😠 😤 💢 🤮 🤢  negative (strong)
        emo(-1.5, 0x1F61F, 0x1F61E, 0x1F622, 0x1F62D, 0x1F623, 0x1F629, 0x1F62B,
                  0x1F615, 0x2639, 0x1F641, 0x1F612, 0x1F44E, 0x1F630, 0x1F628, 0x1F627, 0x1F625); // 😟 😞 😢 😭 😣 😩 😫 😕 ☹ 🙁 😒 👎 😰 😨 😧 😥
        emo(1.2, 0x1F642, 0x1F60A, 0x1F44D, 0x1F44C, 0x1F60C, 0x263A, 0x1F600, 0x1F64F); // 🙂 😊 👍 👌 😌 ☺ 😀 🙏  positive
        emo(2.0, 0x1F604, 0x1F603, 0x1F601, 0x1F60D, 0x1F929, 0x1F970, 0x2764, 0x1F44F, 0x1F389, 0x1F31F); // 😄 😃 😁 😍 🤩 🥰 ❤ 👏 🎉 🌟  very positive

        INTENSIFIERS.addAll(words("very extremely really absolutely totally worst completely बहुत बेहद एकदम खूप अतिशय फारच प्रचंड bahut bahot khup khoop atishay"));
        POST_NEGATORS.addAll(words("नहीं नही नाही नाहीत नाहीये नाहीए nahi nahin nahiye nahiyet nai"));

        // ---- categories ----
        cat("Food and mess", "food, mess, meal, breakfast, lunch, dinner, canteen, rice, chapati, stale, cook, menu, worm, insect in,"
                + "खाना, खाने, भोजन, मेस, नाश्ता, दाल, चावल, रोटी, जेवण, भात, चपाती, कीड़े, कीडे, अळी,"
                + "khana, jevan, jevnat, bhojan");
        cat("Water supply", "water, tap, drinking, tank, geyser, no water, pipeline, hot water,"
                + "पानी, पाणी, नल, नळ, टंकी, टाकी, गीजर, पाइप, पाईप,"
                + "paani, jal supply");
        cat("Electricity", "electric, power, light, fan, socket, switch, wire, voltage, spark, bulb, current, short circuit,"
                + "बिजली, वीज, लाइट, लाईट, पंखा, पंखे, स्विच, सॉकेट, तार, वायर, करंट, बल्ब, ठिणग, चिंगारी, शॉर्ट सर्किट,"
                + "bijli, thinagya, chingari, pankha");
        cat("Wi-Fi and internet", "wifi, wi-fi, internet, router, network, bandwidth, connection,"
                + "वाईफाई, वाईफाय, वायफाय, वायफाई, वाय-फाय, वाई-फाई, इंटरनेट, नेटवर्क, राउटर, राऊटर");
        cat("Room maintenance", "door, window, cupboard, furniture, bed, lock, ceiling, paint, chair, table, mattress, wall,"
                + "दरवाजा, दरवाजे, दरवाज़ा, खिड़की, खिडकी, अलमारी, कपाट, पलंग, बिस्तर, गद्दा, गादी, छत, दीवार, भिंत, ताला, कुलूप, कुर्सी, खुर्ची, फर्नीचर,"
                + "darwaza, khidki, almari, gaddha");
        cat("Cleanliness", "clean, dust, garbage, trash, sweep, mop, dirty, pest, cockroach, rats, mosquito,"
                + "सफाई, सफ़ाई, कचरा, झाड़ू, झाडू, मच्छर, डास, कॉकरोच, झुरळ, चूहे, उंदीर, धूल, धूळ, स्वच्छता, घाण, गंदगी,"
                + "safai, kachra, jhadu, machchhar");
        cat("Washroom and sanitation", "washroom, toilet, bathroom, flush, drain, sewage, urinal, shower, sanitation, commode,"
                + "शौचालय, बाथरूम, टॉयलेट, नाली, गटार, फ्लश, शावर, संडास, स्नानगृह, सीवेज,"
                + "shauchalay, bathroom, sandas");
        cat("Security", "security, guard, theft, stolen, stranger, gate, cctv, intruder, unsafe, harass, threat,"
                + "सुरक्षा, गार्ड, चोरी, चोर, गेट, अजनबी, अनोळखी, सीसीटीवी, धमकी, असुरक्षित,"
                + "chori, suraksha, dhamki");
        cat("Noise", "noise, noisy, loud, music, party, shouting, disturb,"
                + "शोर, आवाज, गोंगाट, गाना, गाणे, म्यूज़िक, म्युझिक, संगीत, पार्टी,"
                + "shor, awaaz, aawaj");

        // ---- hazard / urgency rules (explicit phrases only; never sentiment alone) ----
        hz("CRITICAL", "spark, exposed wire, short circuit, electric shock, fire, smoke, gas leak, contaminated, sewage overflow, assault, threat, intruder, harass,"
                + "चिंगारी, ठिणग, खुला तार, नंगा तार, उघडी वायर, उघडे तार, खुली वायर, उघडा तार, शॉर्ट सर्किट, करंट लग, करंट लाग, शॉक, आग लग, आग लागल, आगीत, धुआं, धूर, गैस लीक, गॅस गळती, दूषित, सीवेज ओवरफ्लो, हमला, हल्ला, धमकी, घुसखोर, छेड़छाड़, छेडछाड, उत्पीड़न, छळ,"
                + "chingari, chingaari, thinagya, thingya, nanga taar, khula taar, aag lag, dhuan, dhamki, dhamkee");
        hz("HIGH", "food poisoning, no water, no electricity, power cut, disconnected, no power, stranger, theft, stolen, overflowing, blocked drain, worm, insect in,"
                + "पानी नहीं, पाणी नाही, बिजली नहीं, बिजली गुल, बिजली कट, बिजली चली गई, वीज नाही, वीज गेली, वीज खंडित, लाइट नहीं, लाईट नाही, लाइट गई, लाईट गेली, फूड पॉइजनिंग, फूड पॉयझनिंग, खाने में कीड़े, जेवणात अळी, कीड़े, अळी, चोरी, अजनबी, अनोळखी, नाली जाम, गटार तुंबले, ओवरफ्लो,"
                + "paani nahi, pani nahi, paani nahin, pani nahin, paani nahiye, bijli nahi, bijli nahin, bijli gayi, bijli gul, light nahi, light gayi, vij nahi, vij gele, chori hui, chori zali, ajnabi, anolkhi");
        hz("MEDIUM", "cockroach, leak, not working, broken, slow, smell, dirty, noise,"
                + "काम नहीं कर, काम नाही करत, टूट, तुटल, लीक, गळती, बदबू, दुर्गंध, गंदा, गंदी, घाण, धीमा, हळू, शोर, गोंगाट, झुरळ,"
                + "badbu, kaam nahi kar");

        MR_DEV.addAll(words("आहे आहेत नाही नाहीत नाहीये नाहीए माझ्या माझे माझी मला झाला झाली झाले आणि खूप येत होत केले तुमच्या आमच्या फार गेली गेले मध्ये"));
        HI_DEV.addAll(words("है हैं नहीं नही मेरे मेरी मेरा मुझे में और बहुत रहा रही रहे था थी थे गया गई हो"));
        MR_ROM.addAll(words("aahe ahe aahet nahiye nahiyet majhya majhi mala zala zali zale khup"));
        HI_ROM.addAll(words("hai hain mera meri mujhe raha rahi rahe nahin bahut"));
    }

    // ---------- public API ----------
    public Analysis analyze(String text) {
        String t = text == null ? "" : n(text);
        List<String> tokens = new ArrayList<>();
        for (String s : t.split("[^\\p{L}\\p{M}\\p{N}'-]+")) if (!s.isEmpty()) tokens.add(s);
        List<String> signals = new ArrayList<>();
        String language = detectLanguage(t, tokens);

        double sum = 0;
        for (int i = 0; i < tokens.size(); i++) {
            Double w = weight(tokens.get(i));
            if (w == null) continue;
            double v = w;
            boolean negated = false;
            for (int k = Math.max(0, i - 2); k < i; k++) {
                if (NEGATORS.contains(tokens.get(k))) negated = true;
                if (INTENSIFIERS.contains(tokens.get(k))) v *= 1.5;
            }
            for (int k = i + 1; k <= Math.min(tokens.size() - 1, i + 2); k++)
                if (POST_NEGATORS.contains(tokens.get(k))) negated = true;
            if (negated) v = -v;
            sum += v;
            signals.add((negated ? "not " : "") + tokens.get(i) + (v > 0 ? " (+)" : " (-)"));
        }
        // emoji pass: each sentiment emoji contributes its weight (repeating an emoji strengthens the signal)
        Map<Integer, Integer> emojiCounts = new LinkedHashMap<>();
        t.codePoints().forEach(cp -> { if (EMOJI_LEXICON.containsKey(cp)) emojiCounts.merge(cp, 1, Integer::sum); });
        for (var e : emojiCounts.entrySet()) {
            double w = EMOJI_LEXICON.get(e.getKey());
            sum += w * e.getValue();
            signals.add("emoji " + new String(Character.toChars(e.getKey())) + (e.getValue() > 1 ? " x" + e.getValue() : "") + (w > 0 ? " (+)" : " (-)"));
        }
        double raw = Math.tanh(sum / 3.0);
        int score = Math.max(0, Math.min(100, (int) Math.round((raw + 1.0) / 2.0 * 100.0)));
        String label = labelFor(score);

        String category = "Other";
        int best = 0;
        List<String> catSignals = new ArrayList<>();
        for (var e : CATEGORY_KEYWORDS.entrySet()) {
            List<String> hits = new ArrayList<>();
            for (String kw : e.getValue()) if (t.contains(kw)) hits.add(kw);
            if (hits.size() > best) { best = hits.size(); category = e.getKey(); catSignals = hits; }
        }
        for (String k : catSignals) signals.add("category keyword: " + k);

        String urgency = "LOW";
        boolean hazard = false;
        for (Hazard h : HAZARDS) {
            if (t.contains(h.phrase())) {
                signals.add("hazard rule: " + h.phrase() + " -> " + h.level());
                if (LEVELS.indexOf(h.level()) > LEVELS.indexOf(urgency)) urgency = h.level();
                if (!h.level().equals("MEDIUM")) hazard = true;
            }
        }
        String explanation = "Language: " + languageName(language) + ". Sentiment " + label + " (score " + score + "/100); category '" + category
                + "'; urgency " + urgency + " based on explicit hazard rules" + (hazard ? " (hazard detected)." : ".")
                + " Rule-based, not a trained model.";
        return new Analysis(label, score, emojiFor(label), category, urgency, hazard, signals, explanation,
                MODEL_NAME, MODEL_VERSION, "rule-based", language, languageName(language));
    }

    private static Double weight(String tok) {
        Double w = LEXICON.get(tok);
        if (w != null) return w;
        if (isDev(tok) && tok.length() >= 3) {
            Double bestW = null; int bestLen = 0;
            for (var e : DEV_LEXICON.entrySet())
                if (tok.startsWith(e.getKey()) && e.getKey().length() > bestLen) { bestW = e.getValue(); bestLen = e.getKey().length(); }
            return bestW;
        }
        return null;
    }

    /** Heuristic script + marker-word detection. Hindi and Marathi share Devanagari, so marker words decide. */
    static String detectLanguage(String t, List<String> tokens) {
        int dev = 0, lat = 0;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= 0x0900 && c <= 0x097F) dev++; else if (Character.isLetter(c)) lat++;
        }
        if (dev > 0 && dev * 2 >= lat) {
            int mr = 0, hi = 0;
            for (String s : tokens) { if (MR_DEV.contains(s)) mr++; if (HI_DEV.contains(s)) hi++; }
            if (mr > hi) return "mr";
            if (hi > mr) return "hi";
            return "hi-mr";
        }
        int mr = 0, hi = 0;
        for (String s : tokens) { if (MR_ROM.contains(s)) mr++; if (HI_ROM.contains(s)) hi++; }
        if (mr > hi) return "mr-Latn";
        if (hi > 0) return "hi-Latn";
        return "en";
    }

    public static String languageName(String code) {
        if (code == null) return "English";
        return switch (code) {
            case "mr" -> "Marathi";
            case "hi" -> "Hindi";
            case "hi-mr" -> "Hindi or Marathi (Devanagari)";
            case "mr-Latn" -> "Marathi (romanized)";
            case "hi-Latn" -> "Hindi (romanized)";
            default -> "English";
        };
    }

    public static String labelFor(int s) {
        if (s < 20) return "Very Negative";
        if (s < 40) return "Negative";
        if (s < 60) return "Neutral";
        if (s < 80) return "Positive";
        return "Very Positive";
    }

    public static String emojiFor(String label) {
        return switch (label) {
            case "Very Negative" -> "\uD83D\uDE21";
            case "Negative" -> "\uD83D\uDE1F";
            case "Neutral" -> "\uD83D\uDE10";
            case "Positive" -> "\uD83D\uDE42";
            default -> "\uD83D\uDE04";
        };
    }
}
