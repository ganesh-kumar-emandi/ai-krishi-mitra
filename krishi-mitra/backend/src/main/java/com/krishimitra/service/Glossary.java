package com.krishimitra.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Crop vocabulary in English / Telugu / Hindi. Canonical crop codes: PADDY, COTTON, TOMATO, CHILLI, MAIZE. */
public final class Glossary {
    private Glossary() {}

    public static final List<String> SUPPORTED_CROPS = List.of("PADDY", "COTTON", "TOMATO", "CHILLI", "MAIZE");

    private static final Map<String, List<String>> ALIASES = Map.of(
            "PADDY", List.of("paddy", "rice", "dhan", "వరి", "ధాన్యం", "धान", "चावल"),
            "COTTON", List.of("cotton", "kapas", "పత్తి", "कपास"),
            "TOMATO", List.of("tomato", "tomatoes", "టమాటా", "టమోటా", "टमाटर"),
            "CHILLI", List.of("chilli", "chili", "chillies", "chilies", "mirchi", "మిర్చి", "మిరప", "मिर्च"),
            "MAIZE", List.of("maize", "corn", "makka", "మొక్కజొన్న", "मक्का"));

    private static final Map<String, String> DISPLAY = Map.of(
            "PADDY", "Paddy", "COTTON", "Cotton", "TOMATO", "Tomato", "CHILLI", "Chilli", "MAIZE", "Maize");

    /** AGMARKNET commodity names (verify against the dataset if a lookup returns no rows). */
    private static final Map<String, String> AGMARKNET = Map.of(
            "PADDY", "Paddy(Dhan)(Common)", "COTTON", "Cotton", "TOMATO", "Tomato",
            "CHILLI", "Dry Chillies", "MAIZE", "Maize");

    /** Returns a canonical crop code, or null if the text names none of the supported crops. */
    public static String canonicalCrop(String text) {
        if (text == null || text.isBlank()) return null;
        String t = text.toLowerCase(Locale.ROOT);
        for (var e : ALIASES.entrySet())
            for (String a : e.getValue()) if (t.contains(a)) return e.getKey();
        return null;
    }
    public static String display(String code) { return code == null ? null : DISPLAY.getOrDefault(code, code); }
    public static String agmarknetName(String codeOrText) {
        String c = canonicalCrop(codeOrText);
        return c == null ? codeOrText : AGMARKNET.get(c);
    }
}
