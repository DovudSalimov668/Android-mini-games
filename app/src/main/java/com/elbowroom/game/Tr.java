package com.elbowroom.game;

import java.util.HashMap;

/** Russian and English. Texts are written in English in the code and looked up here when drawn. */
public final class Tr {
    private Tr() {}

    public static boolean ru;
    /** First character of a text that must not be translated. */
    public static final char RAW = '\u0001';
    static final HashMap<String, String> RU = new HashMap<>();

    static {
        Ru.fill(RU);
    }

    /** Set by tests: collects English texts that have no translation. */
    static java.util.Set<String> missing;

    public static String t(String s) {
        // English that is being learnt stays English
        if (s != null && s.length() > 0 && s.charAt(0) == RAW) return s.substring(1);
        if (!ru || s == null) return s;
        String r = RU.get(s);
        if (r != null) return r;
        if (missing != null && s.matches("(?s).*[A-Za-z].*") && !s.matches("(?s).*[\u0400-\u04FF].*")) missing.add(s);
        return s;
    }

    /** Translates a pattern and fills in the blanks, each written as #. */
    public static String f(String pattern, Object... v) {
        String p = t(pattern);
        StringBuilder b = new StringBuilder();
        int k = 0;
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (c == '#' && k < v.length) b.append(v[k] instanceof String ? t((String) v[k++]) : String.valueOf(v[k++]));
            else b.append(c);
        }
        return b.toString();
    }
}
