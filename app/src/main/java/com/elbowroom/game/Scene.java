package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import java.util.Random;

/**
 * Painted scenery. A scene is painted once into a picture when a game starts, so it can be as
 * detailed as it likes without slowing the game down. Moving bits (snow, leaves, bubbles) come on top.
 */
public final class Scene {
    private Scene() {}

    public static final int MEADOW = 0, SNOW = 1, DESERT = 2, SEA = 3, SPACE = 4, CITY = 5, ROOM = 6, KITCHEN = 7, CANDY = 8, CAVE = 9, SKY = 10, STAGE = 11, JUNGLE = 12,
            DUSK = 13, DEEP = 14, LAB = 15, FAIR = 16, LAVA = 17;
    /** Ground of an arena. */
    public static final int GRASS = 0, ICE = 1, SAND = 2, WOOD = 3, STONE = 4, CARPET = 5, SNOWY = 6, METAL = 7, DIRT = 8, TILE = 9, FELT = 10, NEON = 11;

    static float rr(Random r, float a, float b) {
        return a + r.nextFloat() * (b - a);
    }

    // ---------------------------------------------------------------- props

    public static void tree(Canvas c, float x, float y, float s, int leaf) {
        glow(c, x, y + 4 * s, 62 * s, 0x55000000);
        obox(c, x - 8 * s, y - 40 * s, x + 8 * s, y + 4 * s, 5 * s, 0xFF8A5B3A);
        float[] p = {-26, -58, 26, 28, -56, 28, 0, -86, 32, -14, -66, 24, 16, -72, 24};
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s, y + p[k + 1] * s, p[k + 2] * s + 3.5f, edge(leaf));
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s, y + p[k + 1] * s, p[k + 2] * s, shade(leaf, 0.12f));
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s - 5 * s, y + p[k + 1] * s - 7 * s, p[k + 2] * s * 0.72f, leaf);
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s - 9 * s, y + p[k + 1] * s - 12 * s, p[k + 2] * s * 0.34f, light(leaf, 0.28f));
    }

    public static void pine(Canvas c, float x, float y, float s, int leaf, boolean snow) {
        glow(c, x, y + 3 * s, 50 * s, 0x55000000);
        obox(c, x - 7 * s, y - 18 * s, x + 7 * s, y + 4 * s, 3 * s, 0xFF7A5236);
        for (int k = 0; k < 3; k++) {
            float w = (46 - k * 11) * s, b = y - (12 + k * 27) * s, t = b - 44 * s;
            float[] p = {x - w, b, x, t, x + w, b, x + w * 0.4f, b + 6 * s, x - w * 0.4f, b + 6 * s};
            opoly(c, leaf, 6 * s, p, 5);
            gpoly(c, light(leaf, 0.2f), shade(leaf, 0.25f), p, 5);
            if (snow) {
                float[] q = {x - w * 0.55f, b - 17 * s, x, t, x + w * 0.55f, b - 17 * s, x + w * 0.2f, b - 24 * s, x, b - 14 * s, x - w * 0.25f, b - 24 * s};
                poly(c, 0xFFF6FBFF, q, 6);
            }
        }
    }

    public static void bush(Canvas c, float x, float y, float s, int leaf) {
        glow(c, x, y + 6 * s, 52 * s, 0x44000000);
        float[] p = {-24, -8, 18, 0, -18, 24, 24, -8, 18, 6, -2, 20};
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s, y + p[k + 1] * s, p[k + 2] * s + 3.5f, edge(leaf));
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s, y + p[k + 1] * s, p[k + 2] * s, shade(leaf, 0.1f));
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s - 4 * s, y + p[k + 1] * s - 5 * s, p[k + 2] * s * 0.68f, light(leaf, 0.08f));
    }

    public static void palm(Canvas c, float x, float y, float s) {
        shadow(c, x + 10 * s, y + 2, 34 * s);
        for (int k = 0; k < 6; k++) obox(c, x - 7 * s + k * k * 0.6f * s, y - 18 * s * (k + 1), x + 8 * s + k * k * 0.6f * s, y - 18 * s * k + 2, 4 * s, k % 2 == 0 ? 0xFFB07A44 : 0xFF9A6838);
        float tx = x + 20 * s, ty = y - 112 * s;
        for (int k = 0; k < 6; k++) {
            float a = -2.9f + k * 0.55f, l = 58 * s, ex = tx + (float) Math.cos(a) * l, ey = ty + (float) Math.sin(a) * l * 0.55f + 22 * s, mx = (tx + ex) / 2, my = (ty + ey) / 2 - 16 * s;
            float[] p = {tx, ty - 5 * s, mx, my - 12 * s, ex, ey, mx, my + 7 * s, tx, ty + 6 * s};
            opoly(c, k % 2 == 0 ? 0xFF3F9A4A : 0xFF55B45C, 4 * s, p, 5);
        }
        for (int k = -1; k <= 1; k += 2) dot(c, tx + k * 7 * s, ty + 9 * s, 7 * s, 0xFF7A4A28);
    }

    public static void rock(Canvas c, float x, float y, float s, int col) {
        glow(c, x, y + 10 * s, 44 * s, 0x55000000);
        float[] p = {x - 30 * s, y + 12 * s, x - 26 * s, y - 8 * s, x - 8 * s, y - 24 * s, x + 14 * s, y - 20 * s, x + 30 * s, y - 2 * s, x + 28 * s, y + 13 * s};
        opoly(c, col, 7 * s, p, 6);
        gpoly(c, light(col, 0.3f), shade(col, 0.3f), p, 6);
        poly(c, alpha(WHITE, 0.25f), x - 20 * s, y - 7 * s, x - 7 * s, y - 19 * s, x + 7 * s, y - 16 * s, x - 4 * s, y - 8 * s);
    }

    public static void flower(Canvas c, float x, float y, float s, int col) {
        line(c, x, y, x, y - 11 * s, 2.5f * s, 0xFF3F8F43);
        for (int k = 0; k < 5; k++) circ(c, x + (float) Math.cos(k * 1.257f) * 4.4f * s, y - 13 * s + (float) Math.sin(k * 1.257f) * 4.4f * s, 3.4f * s, col);
        circ(c, x, y - 13 * s, 2.8f * s, GOLD);
    }

    public static void cloud(Canvas c, float x, float y, float s, int col) {
        float[] p = {-52, 8, 26, -22, -8, 34, 16, -14, 38, 50, 6, 27};
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s, y + p[k + 1] * s + 7 * s, p[k + 2] * s, shade(col, 0.13f));
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s, y + p[k + 1] * s, p[k + 2] * s, col);
        for (int k = 0; k < p.length; k += 3) circ(c, x + p[k] * s - 5 * s, y + p[k + 1] * s - 6 * s, p[k + 2] * s * 0.68f, light(col, 0.55f));
    }

    public static void cactus(Canvas c, float x, float y, float s) {
        glow(c, x, y + 3, 36 * s, 0x55000000);
        obox(c, x - 11 * s, y - 74 * s, x + 11 * s, y + 3, 11 * s, 0xFF4FA866);
        obox(c, x - 34 * s, y - 52 * s, x - 19 * s, y - 24 * s, 7 * s, 0xFF4FA866);
        obox(c, x - 30 * s, y - 34 * s, x - 9 * s, y - 22 * s, 5 * s, 0xFF4FA866);
        obox(c, x + 18 * s, y - 62 * s, x + 32 * s, y - 32 * s, 7 * s, 0xFF4FA866);
        obox(c, x + 9 * s, y - 42 * s, x + 29 * s, y - 31 * s, 5 * s, 0xFF4FA866);
        for (int k = 0; k < 4; k++) line(c, x - 3 * s, y - (62 - k * 15) * s, x + 3 * s, y - (60 - k * 15) * s, 2, 0xFFCFF0D4);
        flower(c, x + 2 * s, y - 70 * s, s * 0.9f, 0xFFFF7FBF);
    }

    public static void house(Canvas c, float x, float y, float s, int wall, int roof, boolean snow) {
        glow(c, x, y + 4, 90 * s, 0x44000000);
        obox(c, x - 50 * s, y - 62 * s, x + 50 * s, y + 4, 4, wall);
        float[] p = {x - 64 * s, y - 58 * s, x, y - 112 * s, x + 64 * s, y - 58 * s};
        opoly(c, roof, 7, p, 3);
        gpoly(c, light(roof, 0.25f), shade(roof, 0.2f), p, 3);
        if (snow) {
            float[] q = {x - 60 * s, y - 62 * s, x, y - 112 * s, x + 60 * s, y - 62 * s, x + 34 * s, y - 72 * s, x + 14 * s, y - 64 * s, x - 10 * s, y - 74 * s, x - 34 * s, y - 64 * s};
            poly(c, 0xFFF6FBFF, q, 7);
        }
        obox(c, x - 12 * s, y - 34 * s, x + 12 * s, y + 2, 4, shade(wall, 0.45f));
        for (int k = -1; k <= 1; k += 2) {
            glow(c, x + k * 31 * s, y - 36 * s, 34 * s, 0x66FFE08A);
            obox(c, x + k * 31 * s - 10 * s, y - 46 * s, x + k * 31 * s + 10 * s, y - 26 * s, 2, 0xFFFFE08A);
        }
    }

    public static void crate(Canvas c, float x, float y, float s) {
        shadow(c, x, y + s, s);
        obox(c, x - s, y - s, x + s, y + s, 5, 0xFFC98F55);
        line(c, x - s * 0.6f, y - s * 0.6f, x + s * 0.6f, y + s * 0.45f, s * 0.2f, 0xFF9A6636);
        frame(c, x - s * 0.72f, y - s * 0.72f, x + s * 0.72f, y + s * 0.58f, 3, s * 0.16f, 0xFFA8733F);
    }

    public static void hills(Canvas c, float w, float y, float h, int col, long seed) {
        Random r = new Random(seed);
        for (float x = -80; x < w + 160; x += h * 1.5f) {
            float q = h * rr(r, 0.8f, 1.35f);
            gcirc(c, x + rr(r, -20, 20), y + q * 0.72f, q, light(col, 0.12f), shade(col, 0.12f));
        }
    }

    public static void peaks(Canvas c, float w, float y, float h, int col, boolean snow, long seed) {
        Random r = new Random(seed);
        for (float x = -60; x < w + 120; x += h * 1.05f) {
            float q = h * rr(r, 0.7f, 1.25f), m = x + rr(r, -30, 30);
            float[] p = {m - q * 0.95f, y, m - q * 0.2f, y - q * 0.82f, m, y - q, m + q * 0.28f, y - q * 0.74f, m + q * 0.95f, y};
            gpoly(c, light(col, 0.2f), shade(col, 0.06f), p, 5);
            poly(c, alpha(0xFF1B1035, 0.13f), m, y - q, m + q * 0.28f, y - q * 0.74f, m + q * 0.95f, y, m + q * 0.12f, y);
            if (snow) poly(c, 0xFFF4FAFF, m - q * 0.26f, y - q * 0.74f, m, y - q, m + q * 0.28f, y - q * 0.74f, m + q * 0.12f, y - q * 0.62f, m, y - q * 0.7f, m - q * 0.12f, y - q * 0.6f);
        }
    }

    public static void stars(Canvas c, float w, float h, int count, Random r) {
        for (int k = 0; k < count; k++) {
            float x = rr(r, 0, w), y = rr(r, 0, h), s = rr(r, 0.8f, 2.4f);
            if (k % 9 == 0) glow(c, x, y, s * 7, 0x66BFD4FF);
            circ(c, x, y, s, k % 5 == 0 ? 0xFFFFE9B0 : 0xCCFFFFFF);
        }
    }

    public static void grass(Canvas c, float l, float t, float r0, float b, int count, int col, Random r) {
        for (int k = 0; k < count; k++) {
            float x = rr(r, l, r0), y = rr(r, t, b), s = rr(r, 0.7f, 1.3f);
            int q = k % 3 == 0 ? light(col, 0.18f) : shade(col, 0.12f);
            line(c, x, y, x - 4 * s, y - 10 * s, 3, q);
            line(c, x, y, x + 1, y - 13 * s, 3, q);
            line(c, x, y, x + 5 * s, y - 9 * s, 3, q);
        }
    }

    // ---------------------------------------------------------------- places

    /** Paints the surroundings over the whole screen. */
    public static void paint(Canvas c, int theme, float w, float h, long seed) {
        Random r = new Random(seed);
        switch (theme) {
            case MEADOW:
            case DUSK:
                boolean dusk = theme == DUSK;
                int g = dusk ? 0xFF6F8F4A : 0xFF5FB04F;
                bg(c, w, h, light(g, 0.06f), shade(g, 0.22f));
                for (int k = 0; k < 26; k++) glow(c, rr(r, 0, w), rr(r, 0, h), rr(r, 60, 150), k % 2 == 0 ? 0x22FFFFFF : 0x22003010);
                grass(c, 0, 0, w, h, 170, g, r);
                for (int k = 0; k < 34; k++) flower(c, rr(r, 0, w), rr(r, 14, h), rr(r, 0.8f, 1.2f), new int[]{0xFFFFFFFF, 0xFFFF9BD2, 0xFFFFD23F, 0xFFB9A3FF}[k % 4]);
                for (int s = 0; s < 2; s++) for (int k = 0; k < 5; k++) {
                    float x = s == 0 ? rr(r, 14, 104) : w - rr(r, 14, 104), y = 150 + k * (h - 210) / 4;
                    if (k % 2 == 0) tree(c, x, y, rr(r, 0.8f, 1.05f), dusk ? 0xFFC9803A : 0xFF4FA850);
                    else if (r.nextBoolean()) bush(c, x, y, 1, dusk ? 0xFF9A7A36 : 0xFF57B257);
                    else rock(c, x, y, 0.9f, 0xFF9AA0A8);
                }
                break;
            case SNOW:
                bg(c, w, h, 0xFFCFE4FA, 0xFF93B9E6);
                for (int k = 0; k < 40; k++) glow(c, rr(r, 0, w), rr(r, 0, h), rr(r, 50, 150), k % 2 == 0 ? 0x55FFFFFF : 0x223A6FB0);
                for (int k = 0; k < 60; k++) arc(c, rr(r, 0, w), rr(r, 0, h), rr(r, 12, 26), 200, 130, 4, 0x55FFFFFF);
                for (int s = 0; s < 2; s++) for (int k = 0; k < 5; k++) {
                    float x = s == 0 ? rr(r, 18, 100) : w - rr(r, 18, 100), y = 140 + k * (h - 190) / 4;
                    if (k == 2) house(c, x, y, 0.62f, 0xFFE8A06A, 0xFFB5475A, true);
                    else pine(c, x, y, rr(r, 0.85f, 1.1f), 0xFF3E8F7A, true);
                }
                break;
            case DESERT:
                bg(c, w, h, 0xFFE3A862, 0xFFB9743E);
                for (int k = 0; k < 60; k++) arc(c, rr(r, -40, w), rr(r, 0, h), rr(r, 40, 120), 205, 90, 4, k % 2 == 0 ? 0x33FFE9B8 : 0x22703A10);
                for (int s = 0; s < 2; s++) for (int k = 0; k < 5; k++) {
                    float x = s == 0 ? rr(r, 24, 96) : w - rr(r, 24, 96), y = 130 + k * (h - 180) / 4;
                    if (k % 2 == 0) cactus(c, x, y, rr(r, 0.8f, 1.05f));
                    else rock(c, x, y, rr(r, 0.8f, 1.2f), 0xFFC58A5A);
                }
                break;
            case SEA:
                bg(c, w, h, 0xFF36A9E0, 0xFF12568F);
                for (int k = 0; k < 90; k++) {
                    float x = rr(r, 0, w), y = rr(r, 0, h), q = rr(r, 16, 46);
                    arc(c, x, y, q, 210, 120, 5, k % 3 == 0 ? 0x55FFFFFF : 0x2A0A3A6A);
                }
                for (int k = 0; k < 14; k++) glow(c, rr(r, 0, w), rr(r, 0, h), rr(r, 90, 220), k % 2 == 0 ? 0x2A8FE8FF : 0x33001A40);
                break;
            case DEEP:
                bg(c, w, h, 0xFF2FA4D8, 0xFF0B2E5E);
                for (int k = 0; k < 7; k++) {
                    float x = w * (k + 0.3f) / 7;
                    poly(c, 0x14FFFFFF, x, -20, x + 70, -20, x + 190 - k * 20, h, x + 20 - k * 20, h);
                }
                hills(c, w, h - 34, 90, 0xFF2A6C93, seed + 1);
                hills(c, w, h - 6, 60, 0xFFD9B778, seed + 2);
                for (int k = 0; k < 16; k++) {
                    float x = rr(r, 0, w), y = h - rr(r, 6, 30);
                    int col = new int[]{0xFFFF7F92, 0xFFB98CFF, 0xFFFFB04F, 0xFF4FD0A8}[k % 4];
                    if (k % 2 == 0) for (int q = 0; q < 5; q++) line(c, x + (q - 2) * 7, y, x + (q - 2) * 14 + rr(r, -4, 4), y - rr(r, 24, 52), 8, shade(col, 0.1f * (q % 2)));
                    else for (int q = 0; q < 6; q++) circ(c, x + (float) Math.sin(q * 0.9f) * 6, y - q * 13, 8 - q, 0xFF3FA87A);
                }
                break;
            case SPACE:
                bg(c, w, h, 0xFF2B1B63, 0xFF0C0824);
                for (int k = 0; k < 22; k++) glow(c, rr(r, 0, w), rr(r, 0, h), rr(r, 120, 320), new int[]{0x2AFF4FA8, 0x2A4F8FFF, 0x2A8F4FFF, 0x223FE0C0}[k % 4]);
                stars(c, w, h, 260, r);
                break;
            case CITY:
                bg(c, w, h, 0xFF3A2A78, 0xFFE0709A);
                stars(c, w, h * 0.5f, 90, r);
                glow(c, w * 0.74f, h * 0.24f, 190, 0x66FFE9B0);
                circ(c, w * 0.74f, h * 0.24f, 54, 0xFFFFF0C8);
                for (int row = 0; row < 3; row++) {
                    int col = new int[]{0xFF6A4A9A, 0xFF4B3580, 0xFF2E2260}[row];
                    for (float x = -20; x < w + 40; ) {
                        float bw = rr(r, 60, 120), bh = rr(r, 150, 330) - row * 46, y = h - bh;
                        gbox(c, x, y, x + bw, h + 40, 4, light(col, 0.1f), shade(col, 0.2f));
                        for (float yy = y + 16; yy < h - 14; yy += 24) for (float xx = x + 12; xx < x + bw - 12; xx += 19) if (r.nextInt(3) > 0) rect(c, xx, yy, xx + 9, yy + 12, r.nextInt(4) == 0 ? 0xFFFFE08A : alpha(0xFFFFE08A, 0.25f));
                        x += bw + rr(r, 2, 14);
                    }
                }
                break;
            case ROOM:
                bg(c, w, h, 0xFFD69A66, 0xFFB0703F);
                for (float y = 0; y < h + 60; y += 60) {
                    float o = (y / 60) % 2 * 90;
                    for (float x = -o - 60; x < w; x += 190) {
                        gbox(c, x + 2, y + 2, x + 188, y + 58, 4, light(0xFFCB8B56, rr(r, 0, 0.16f)), shade(0xFFCB8B56, rr(r, 0, 0.12f)));
                        for (int k = 0; k < 3; k++) line(c, x + rr(r, 10, 60), y + 12 + k * 16, x + rr(r, 90, 178), y + 12 + k * 16 + rr(r, -3, 3), 2, 0x22502810);
                    }
                }
                break;
            case KITCHEN:
                for (float y = 0; y < h; y += 66) for (float x = 0; x < w; x += 66) {
                    boolean odd = ((int) (x / 66) + (int) (y / 66)) % 2 == 0;
                    int col = odd ? 0xFF6FC0D8 : 0xFF86D2E4;
                    rect(c, x, y, x + 67, y + 67, 0xFF4F9DB8);
                    gbox(c, x + 2, y + 2, x + 64, y + 64, 6, light(col, 0.2f), shade(col, 0.06f));
                    line(c, x + 9, y + 9, x + 30, y + 9, 3, 0x55FFFFFF);
                }
                break;
            case CANDY:
                bg(c, w, h, 0xFFFFC4DC, 0xFFFF93B8);
                stripes(c, w, h, 70, 0, 0x22FFFFFF);
                for (int k = 0; k < 26; k++) {
                    float x = rr(r, 0, w), y = rr(r, 0, h);
                    if (k % 3 == 0) {
                        line(c, x, y, x + 5, y + 52, 6, 0xFFFFFFFF);
                        dot(c, x, y, 23, new int[]{0xFF7FE0D0, 0xFFFFD25A, 0xFFB98CFF}[k / 3 % 3]);
                        arc(c, x, y, 13, 20, 280, 5, 0xAAFFFFFF);
                    } else dot(c, x, y, rr(r, 7, 13), new int[]{0xFFFF6FA5, 0xFFFFE14D, 0xFF7FD4FF, 0xFFB4F06A}[k % 4]);
                }
                break;
            case CAVE:
                bg(c, w, h, 0xFF4A3A7A, 0xFF1F1642);
                for (int k = 0; k < 40; k++) glow(c, rr(r, 0, w), rr(r, 0, h), rr(r, 60, 170), k % 2 == 0 ? 0x2A8F6BFF : 0x44100828);
                for (int k = 0; k < 24; k++) {
                    float x = rr(r, 0, w), q = rr(r, 26, 86);
                    boolean up = k % 2 == 0;
                    float y = up ? -4 : h + 4, d = up ? 1 : -1;
                    float[] p = {x - q * 0.4f, y, x + rr(r, -8, 8), y + d * q, x + q * 0.4f, y};
                    gpoly(c, up ? 0xFF2A1F55 : 0xFF6A55A8, up ? 0xFF6A55A8 : 0xFF2A1F55, p, 3);
                }
                for (int k = 0; k < 16; k++) {
                    float x = r.nextBoolean() ? rr(r, 6, 118) : w - rr(r, 6, 118), y = rr(r, 120, h - 30), q = rr(r, 10, 22);
                    int col = k % 2 == 0 ? 0xFF7FE8FF : 0xFFFF8AE0;
                    glow(c, x, y - q, q * 3.4f, alpha(col, 0.4f));
                    float[] p = {x - q * 0.5f, y, x - q * 0.2f, y - q * 1.9f, x + q * 0.15f, y - q * 2.2f, x + q * 0.55f, y};
                    opoly(c, col, 5, p, 4);
                    gpoly(c, light(col, 0.5f), shade(col, 0.15f), p, 4);
                }
                break;
            case LAVA:
                bg(c, w, h, 0xFFFF8A2A, 0xFFC4231A);
                for (int k = 0; k < 90; k++) {
                    float x = rr(r, 0, w), y = rr(r, 0, h), q = rr(r, 14, 50);
                    glow(c, x, y, q * 2, 0x55FFE04F);
                    oval(c, x, y, q, q * 0.42f, k % 3 == 0 ? 0xFFFFC23A : k % 3 == 1 ? 0xFFE8481F : 0xFF9A1A18);
                }
                break;
            case SKY:
                bg(c, w, h, 0xFF4FB2F2, 0xFFCBEFFF);
                glow(c, w * 0.8f, h * 0.16f, 260, 0x99FFF6C0);
                circ(c, w * 0.8f, h * 0.16f, 46, 0xFFFFF6C8);
                for (int k = 0; k < 11; k++) cloud(c, rr(r, 0, w), rr(r, 40, h - 20), rr(r, 0.6f, 1.5f), 0xFFE6F6FF);
                break;
            case STAGE:
                bg(c, w, h, 0xFF3A1A66, 0xFF160A30);
                for (int k = 0; k < 15; k++) gbox(c, k * w / 14 - 40, -20, k * w / 14 + 18, h, 18, k % 2 == 0 ? 0xFF7A1F5A : 0xFF8F2A68, 0xFF3A0F38);
                for (int k = 0; k < 5; k++) {
                    float x = w * (k + 0.5f) / 5;
                    int col = new int[]{0xFFFF5FA2, 0xFF5FD4FF, 0xFFFFD23F, 0xFF8CFF8A, 0xFFC68BFF}[k];
                    poly(c, alpha(col, 0.13f), x - 14, 0, x + 14, 0, x + 170, h, x - 170, h);
                    dot(c, x, 8, 17, 0xFF4A3A63);
                    circ(c, x, 14, 9, col);
                }
                break;
            case JUNGLE:
                bg(c, w, h, 0xFF2F9A6A, 0xFF10503F);
                for (int k = 0; k < 30; k++) glow(c, rr(r, 0, w), rr(r, 0, h), rr(r, 70, 170), k % 2 == 0 ? 0x226FE090 : 0x33002018);
                for (int k = 0; k < 40; k++) {
                    boolean side = k % 2 == 0;
                    float x = side ? rr(r, -20, 110) : w - rr(r, -20, 110), y = rr(r, 20, h), a = side ? rr(r, -40, 40) : 180 + rr(r, -40, 40), q = rr(r, 46, 88);
                    int col = k % 3 == 0 ? 0xFF3FB46A : k % 3 == 1 ? 0xFF2A8F5A : 0xFF57C46F;
                    c.save();
                    c.rotate(a, x, y);
                    oval(c, x + q * 0.5f, y, q * 0.62f, q * 0.22f, edge(col));
                    oval(c, x + q * 0.5f, y, q * 0.57f, q * 0.18f, col);
                    line(c, x, y, x + q, y, 3, light(col, 0.35f));
                    c.restore();
                }
                break;
            case LAB:
                bg(c, w, h, 0xFF4C5C8C, 0xFF252C52);
                for (float y = 30; y < h; y += 90) for (float x = 0; x < w; x += 120) {
                    gbox(c, x + 3, y - 27, x + 117, y + 57, 8, 0xFF53659A, 0xFF3C4A78);
                    for (int s = 0; s < 4; s++) circ(c, x + (s % 2 == 0 ? 14 : 106), y + (s < 2 ? -17 : 47), 3.4f, 0xFF8FA2D8);
                }
                for (int k = 0; k < 8; k++) glow(c, rr(r, 0, w), rr(r, 0, h), 150, 0x2A7FE8FF);
                break;
            default: // FAIR
                bg(c, w, h, 0xFF7ACBF4, 0xFFFFE7B8);
                for (int k = 0; k < 6; k++) cloud(c, rr(r, 0, w), rr(r, 50, 260), rr(r, 0.6f, 1.1f), 0xFFF0FAFF);
                float wx = w * 0.17f, wy = h * 0.42f;
                for (int k = 0; k < 12; k++) {
                    double a = k * Math.PI / 6;
                    line(c, wx, wy, wx + (float) Math.cos(a) * 150, wy + (float) Math.sin(a) * 150, 5, 0xAAFFFFFF);
                    dot(c, wx + (float) Math.cos(a) * 150, wy + (float) Math.sin(a) * 150, 17, new int[]{0xFFFF6B7E, 0xFF5FC8FF, 0xFFFFD23F, 0xFF7FE08A}[k % 4]);
                }
                ring(c, wx, wy, 150, 7, 0xCCFFFFFF);
                dot(c, wx, wy, 18, 0xFFFF6B7E);
                hills(c, w, h - 150, 110, 0xFF8FD87A, seed);
                for (int k = 0; k < 3; k++) {
                    float x = w * (0.52f + k * 0.18f), y = h - 130;
                    for (int q = 0; q < 6; q++) gbox(c, x - 78 + q * 26, y - 60, x - 52 + q * 26, y + 60, 0, q % 2 == 0 ? 0xFFFF7F8F : 0xFFFFF6EC, q % 2 == 0 ? 0xFFC93A52 : 0xFFDCCFC4);
                    float[] p = {x - 92, y - 56, x, y - 128, x + 92, y - 56};
                    opoly(c, 0xFFFFC93C, 7, p, 3);
                    gpoly(c, 0xFFFFE38A, 0xFFF0A51E, p, 3);
                }
        }
    }

    /** Paints an arena: a thick slab with the right texture. The side of the slab is `h` high. */
    public static void floor(Canvas c, int kind, float l, float t, float r0, float b, float rad, float h, long seed) {
        Random r = new Random(seed);
        int[] col = {0xFF93D66C, 0xFFCDEFFF, 0xFFEBCB8E, 0xFFD9A36A, 0xFFB9B4CC, 0xFFB58AC8, 0xFFF1F8FF, 0xFF8A97B8, 0xFFB98354, 0xFFEDE6F7, 0xFF2E9A78, 0xFF241A4D};
        int base = col[kind];
        slab(c, l, t, r0, b, rad, h, base);
        c.save();
        c.clipRect(l + 4, t + 4, r0 - 4, b - 4);
        float w = r0 - l, q = b - t;
        switch (kind) {
            case GRASS:
                for (float x = l; x < r0; x += 92) rect(c, x, t, x + 46, b, 0x12FFFFFF);
                for (int k = 0; k < 14; k++) glow(c, rr(r, l, r0), rr(r, t, b), rr(r, 50, 120), k % 2 == 0 ? 0x1E1A6A20 : 0x22FFFFB0);
                grass(c, l + 14, t + 18, r0 - 14, b - 8, 110, base, r);
                for (int k = 0; k < 16; k++) flower(c, rr(r, l + 20, r0 - 20), rr(r, t + 26, b - 10), 0.8f, k % 2 == 0 ? 0xFFFFFFFF : 0xFFFFE08A);
                break;
            case ICE:
                for (int k = 0; k < 16; k++) glow(c, rr(r, l, r0), rr(r, t, b), rr(r, 60, 150), k % 2 == 0 ? 0x44FFFFFF : 0x223A8FD0);
                for (int k = 0; k < 24; k++) {
                    float x = rr(r, l, r0), y = rr(r, t, b), z = rr(r, 20, 70);
                    line(c, x, y, x + z, y - z * 0.5f, 3, 0x66FFFFFF);
                    if (k % 3 == 0) line(c, x + z * 0.4f, y - z * 0.2f, x + z * 0.6f, y + z * 0.1f, 2.5f, 0x448FC4E8);
                }
                break;
            case SAND:
                for (int k = 0; k < 40; k++) arc(c, rr(r, l, r0), rr(r, t, b), rr(r, 24, 60), 205, 100, 4, k % 2 == 0 ? 0x33B5803A : 0x44FFF2CC);
                for (int k = 0; k < 70; k++) circ(c, rr(r, l, r0), rr(r, t, b), rr(r, 1.5f, 3.5f), k % 2 == 0 ? 0x55A8743A : 0x66FFF6DA);
                break;
            case WOOD:
                for (float y = t; y < b; y += 54) {
                    gbox(c, l, y + 1, r0, y + 52, 0, light(base, rr(r, 0.02f, 0.16f)), shade(base, rr(r, 0.02f, 0.1f)));
                    rect(c, l, y + 52, r0, y + 55, 0x55502A10);
                    for (int k = 0; k < 6; k++) {
                        float x = rr(r, l, r0);
                        line(c, x, y + rr(r, 10, 42), x + rr(r, 60, 190), y + rr(r, 10, 42), 2, 0x26502A10);
                    }
                    float x = rr(r, l + 60, r0 - 60);
                    rect(c, x, y, x + 3, y + 54, 0x55502A10);
                }
                break;
            case STONE:
            case TILE:
                float z = kind == TILE ? 58 : 74;
                for (float y = t; y < b; y += z) for (float x = l; x < r0; x += z) {
                    int k = light(base, rr(r, 0, 0.18f));
                    gbox(c, x + 2, y + 2, x + z - 2, y + z - 2, 8, light(k, 0.12f), shade(k, 0.08f));
                    line(c, x + 9, y + 7, x + z - 12, y + 7, 3, 0x44FFFFFF);
                }
                break;
            case CARPET:
                oval(c, l + w / 2, t + q / 2, w * 0.45f, q * 0.44f, shade(base, 0.16f));
                oval(c, l + w / 2, t + q / 2, w * 0.41f, q * 0.39f, light(base, 0.1f));
                oval(c, l + w / 2, t + q / 2, w * 0.25f, q * 0.22f, shade(base, 0.12f));
                for (int k = 0; k < 28; k++) star(c, l + w / 2 + (float) Math.cos(k * 0.2244f) * w * 0.33f, t + q / 2 + (float) Math.sin(k * 0.2244f) * q * 0.31f, 9, k, k % 2 == 0 ? 0xFFFFD98A : 0xFFFFB3D1);
                break;
            case SNOWY:
                for (int k = 0; k < 30; k++) glow(c, rr(r, l, r0), rr(r, t, b), rr(r, 40, 120), k % 2 == 0 ? 0x66FFFFFF : 0x28A0C4F0);
                for (int k = 0; k < 34; k++) arc(c, rr(r, l, r0), rr(r, t, b), rr(r, 10, 24), 200, 130, 4, 0x55A9C8EA);
                break;
            case METAL:
                for (float y = t; y < b; y += 82) for (float x = l; x < r0; x += 82) {
                    gbox(c, x + 2, y + 2, x + 80, y + 80, 6, light(base, rr(r, 0.05f, 0.2f)), shade(base, 0.1f));
                    for (int s = 0; s < 4; s++) circ(c, x + (s % 2 == 0 ? 11 : 71), y + (s < 2 ? 11 : 71), 3.2f, 0x66FFFFFF);
                }
                break;
            case DIRT:
                for (int k = 0; k < 120; k++) circ(c, rr(r, l, r0), rr(r, t, b), rr(r, 2, 6), k % 2 == 0 ? 0x44603818 : 0x44FFE0B0);
                break;
            case FELT:
                for (int k = 0; k < 14; k++) glow(c, rr(r, l, r0), rr(r, t, b), rr(r, 90, 190), k % 2 == 0 ? 0x2AFFFFFF : 0x22001810);
                break;
            default: // NEON
                for (float x = l; x < r0; x += 62) line(c, x, t, x, b, 2, 0x337F6BFF);
                for (float y = t; y < b; y += 62) line(c, l, y, r0, y, 2, 0x337F6BFF);
        }
        // light falls in from the upper left, the far edge is in shade
        glow(c, l + w * 0.22f, t + q * 0.14f, w * 0.42f, 0x33FFFFFF);
        c.restore();
        frame(c, l + 4, t + 5, r0 - 4, b - 2, rad, 5, alpha(WHITE, kind == NEON ? 0.18f : 0.4f));
    }

    // ---------------------------------------------------------------- life

    /** Small moving things in the air. Stateless: everything follows from the clock. */
    public static void air(Canvas c, int theme, float w, float h) {
        int n = theme == SNOW ? 44 : theme == SPACE ? 16 : theme == DEEP ? 24 : 18;
        for (int k = 0; k < n; k++) {
            float a = (float) Math.abs(Math.sin(k * 91.7 + 3.1) * 437.5) % 1, b = (float) Math.abs(Math.sin(k * 47.3 + 1.7) * 291.3) % 1, sp = 0.6f + b * 0.8f, t = time * sp + k * 7.3f;
            switch (theme) {
                case SNOW:
                    circ(c, (a * w + (float) Math.sin(t * 0.9f) * 26 + time * 14) % (w + 40) - 20, (b * h + t * 46) % (h + 40) - 20, 2.4f + b * 3.4f, 0xCCFFFFFF);
                    break;
                case DEEP:
                case SEA:
                    if (theme == SEA && k > 8) break;
                    float r = 3 + b * 7, y = h + 20 - (a * h + t * 52) % (h + 60), x = b * w + (float) Math.sin(t * 2) * 9;
                    ring(c, x, y, r, 2, 0x88FFFFFF);
                    circ(c, x - r * 0.3f, y - r * 0.3f, r * 0.25f, 0xAAFFFFFF);
                    break;
                case MEADOW:
                case DUSK:
                case JUNGLE:
                    float lx = (a * w + t * 26) % (w + 60) - 30, ly = b * h + (float) Math.sin(t * 1.3f) * 30;
                    if (k % 3 == 0) {
                        float f = Math.abs((float) Math.sin(t * 9)) * 6 + 1;
                        int col = k % 2 == 0 ? 0xFFFFC23A : 0xFFFF9BD2;
                        oval(c, lx - f * 0.6f, ly, f * 0.7f, 5, col);
                        oval(c, lx + f * 0.6f, ly, f * 0.7f, 5, col);
                    } else circ(c, lx, ly, 2.2f, theme == MEADOW ? 0x99FFFFFF : 0xBBFFF29A);
                    break;
                case SPACE:
                    float s = 0.5f + 0.5f * (float) Math.sin(t * 2.4f);
                    glow(c, a * w, b * h, 7 + s * 9, alpha(0xFFBFD8FF, s * 0.8f));
                    break;
                case CAVE:
                case LAVA:
                case STAGE:
                    float ey = h + 10 - (a * h + t * 40) % (h + 40);
                    glow(c, b * w + (float) Math.sin(t * 1.7f) * 20, ey, 7 + b * 7, theme == LAVA ? 0xCCFFE04F : theme == CAVE ? 0x99A8E8FF : 0x99FF9BE8);
                    break;
                case DESERT:
                    circ(c, (a * w + t * 90) % (w + 60) - 30, b * h + (float) Math.sin(t) * 12, 2.4f, 0x77FFEBC0);
                    break;
                case SKY:
                case FAIR:
                    if (k > 3) break;
                    float bx = (a * w + t * 40) % (w + 160) - 80, by = 60 + b * h * 0.4f + (float) Math.sin(t) * 14, fl = (float) Math.sin(t * 8) * 7;
                    arc(c, bx - 9, by + 5, 10, 200, 120, 3.5f, 0xAA3A4A6A);
                    arc(c, bx + 9, by + 5, 10, 220 + fl, 120, 3.5f, 0xAA3A4A6A);
                    break;
                default:
                    circ(c, (a * w + t * 12) % w, (b * h + (float) Math.sin(t) * 24 + h) % h, 1.8f, 0x55FFFFFF);
            }
        }
    }
}
