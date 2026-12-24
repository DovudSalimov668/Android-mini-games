package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Which step comes first? Tap the signs in the right order until one number is left. */
public class FirstStep extends Quest {
    final java.util.ArrayList<String>[] e = lists();
    final String[] whole = new String[4];
    final float[] pop0 = new float[4];
    final int[] popAt = new int[4], end = new int[4];

    @SuppressWarnings("unchecked")
    private static java.util.ArrayList<String>[] lists() {
        return new java.util.ArrayList[]{new java.util.ArrayList<String>(), new java.util.ArrayList<String>(), new java.util.ArrayList<String>(), new java.util.ArrayList<String>()};
    }

    protected void init() {
        theme = Scene.LAB;
        paper = 0xFFD8E8FF;
        desk = 0xFF3A4A7A;
        begin(85);
    }

    private static boolean sign(String s) {
        return s.equals("+") || s.equals("−") || strong(s);
    }

    private static boolean strong(String s) {
        return s.equals("·") || s.equals("×") || s.equals(":") || s.equals("÷");
    }

    private static boolean number(String s) {
        return Character.isDigit(s.charAt(0));
    }

    void ask(int i) {
        String was = whole[i], t = Sums.times(), d = Sums.over();
        do {
            int a = 2 + ri(8), b = 2 + ri(8), q = 2 + ri(8), p = 2 + ri(8), k = ri(100);
            String s;
            if (grade[i] == 0) s = k < 50 ? (a + b) + " − " + b + " + " + q : a + " + " + b + " − " + (1 + ri(a + b - 1));
            else if (grade[i] == 1) s = k < 40 ? a + " + " + b + t + "2" : k < 70 ? (b * 3 + a) + " − " + b + t + "3" : "(" + a + " + " + b + ")" + t + "2";
            else if (grade[i] == 2) s = k < 25 ? (a * b + q * 3) + " − " + a + t + b : k < 50 ? "(" + a + " + " + b + ")" + t + q : k < 75 ? a * b + d + a + " + " + q + t + p : q + t + "(" + (a + b) + " − " + a + ")";
            else s = k < 25 ? "(" + (a + b) + " − " + b + ")" + t + q + " + " + p * 2 + d + "2" : k < 50 ? ((a + b) * q + p) + " − (" + a + " + " + b + ")" + t + q
                    : k < 75 ? a * b + d + "(" + (a + p) + " − " + p + ") + " + q + t + p : p + " + " + a + t + "(" + (b + q) + " − " + q + ") − " + (1 + ri(a * b));
            whole[i] = s;
        } while (whole[i].equals(was));
        e[i].clear();
        for (String s : whole[i].replace("(", "( ").replace(")", " )").trim().split(" +")) e[i].add(s);
        pop0[i] = 0;
    }

    /** May the sign at place k be worked out now? */
    boolean may(int i, int k) {
        java.util.ArrayList<String> q = e[i];
        if (!number(q.get(k - 1)) || !number(q.get(k + 1))) return false;
        if (q.contains("(") && !(q.indexOf("(") < k && k < q.indexOf(")"))) return false;
        boolean s = strong(q.get(k));
        if (k - 2 >= 0 && sign(q.get(k - 2)) && (strong(q.get(k - 2)) || !s)) return false;
        return s || k + 2 >= q.size() || !strong(q.get(k + 2));
    }

    private int first(int i) {
        for (int k = 1; k < e[i].size() - 1; k++) if (sign(e[i].get(k)) && may(i, k)) return k;
        return 1;
    }

    private float size(int i) {
        float w = 0;
        for (String s : e[i]) w += wide(s, 54);
        return Math.min(54, 54 * 440 / w);
    }

    private static float wide(String s, float size) {
        return sign(s) ? size * 1.25f : s.equals("(") || s.equals(")") ? size * 0.42f : width(s, size) + size * 0.1f;
    }

    private float at(int i, int k) {
        float z = size(i), all = 0, x = 0;
        for (int q = 0; q < e[i].size(); q++) {
            float w = wide(e[i].get(q), z);
            if (q < k) x += w;
            else if (q == k) x += w / 2;
            all += w;
        }
        return MX - all / 2 + x;
    }

    /** Would a tap at x hit the sign at place k? */
    boolean near(int i, float x, int k) {
        return Math.abs(x - at(i, k)) < 6;
    }

    @Override
    void touch(int i, float x, float y) {
        int k = -1;
        float best = 50;
        for (int q = 0; q < e[i].size(); q++) if (sign(e[i].get(q)) && Math.abs(x - at(i, q)) < best) {
            best = Math.abs(x - at(i, q));
            k = q;
        }
        if (k < 0 || y < 100) return;
        if (!may(i, k)) {
            int f = first(i);
            String s = e[i].get(f - 1) + " " + e[i].get(f) + " " + e[i].get(f + 1);
            lose(i, s, Tr.t(e[i].contains("(") ? "What is in brackets comes first." : strong(e[i].get(f)) && !strong(e[i].get(k)) ? "Times and divided by come before plus and minus." : "Steps of the same kind go from left to right."));
            return;
        }
        int a = Integer.parseInt(e[i].get(k - 1)), b = Integer.parseInt(e[i].get(k + 1));
        String s = e[i].get(k);
        int v = s.equals("+") ? a + b : s.equals("−") ? a - b : s.equals("·") || s.equals("×") ? a * b : a / b;
        e[i].set(k - 1, String.valueOf(v));
        e[i].remove(k + 1);
        e[i].remove(k);
        int o = e[i].indexOf("(");
        if (o >= 0 && e[i].get(o + 2).equals(")")) {
            e[i].remove(o + 2);
            e[i].remove(o);
            popAt[i] = o;
        } else popAt[i] = k - 1;
        pop0[i] = 1;
        snd(Sfx.ZAP);
        if (e[i].size() == 1) win(i, MX, 110);
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.8f, 2.2f - sk[i] * 0.8f)) return;
        int k = first(i);
        if (!chance(0.8f + 0.18f * sk[i])) for (int q = 1; q < e[i].size() - 1; q++) if (sign(e[i].get(q))) k = q;
        touch(i, at(i, k), 170);
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) pop0[i] = Math.max(0, pop0[i] - dt * 3);
    }

    @Override
    protected int goal() {
        return 9;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFCFE4FF, 0xFF8FB4E8);
        for (int k = 0; k < 12; k++) ring(c, -20 + k * 61, 40 + k * 83 % 260, 16 + k % 3 * 9, 3, 0x33FFFFFF);
        obox(c, 120, 104, 582, 236, 20, 0xFF24305A);
        gbox(c, 130, 114, 572, 226, 12, 0xFF101A38, 0xFF1C2A54);
        for (int k = 0; k < 9; k++) circ(c, 150 + k * 50, 262, 7, k % 3 == 0 ? 0xFFFF6B6B : k % 3 == 1 ? 0xFFFFD23F : 0xFF7CF29A);
    }

    protected void board(Canvas c, int i) {
        text(c, "tap the sign that comes first", MX, 46, fit("tap the sign that comes first", 25, 440), 0xFF2A3A6A);
        text(c, whole[i], MX, 80, fit(whole[i], 21, 400), 0xFF6A7AB0);
        float z = size(i);
        for (int k = 0; k < e[i].size(); k++) {
            String s = e[i].get(k);
            float x = at(i, k), up = k == popAt[i] ? pop0[i] : 0;
            if (sign(s)) {
                circ(c, x, 172 + sin(time * 4 + k) * 2, z * 0.52f, 0xFF4F6AE0);
                text(c, s, x, 171 + sin(time * 4 + k) * 2, z * 0.86f, WHITE);
            } else text(c, s, x, 172 - up * 10, z * (1 + up * 0.3f), up > 0 || joy[i] > 0 ? 0xFF9BFFB4 : 0xFFFFF6D0);
        }
        critter(c, i, MX, 290, 26, 0, -1, joy[i] > 0 ? HAPPY : CALM);
    }
}
