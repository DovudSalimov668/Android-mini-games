package com.elbowroom.game;

import java.util.HashMap;

/** Russian and English. Texts are written in English in the code and looked up here when drawn. */
public final class Tr {
    private Tr() {}

    public static boolean ru;
    static final HashMap<String, String> RU = new HashMap<>();
    /** Set by tests: collects English texts that have no translation. */
    static java.util.Set<String> missing;

    public static String t(String s) {
        if (!ru || s == null) return s;
        String r = RU.get(s);
        if (r != null) return r;
        if (missing != null) for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z') {
                missing.add(s);
                break;
            }
        }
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
