package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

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

    /** Props are painted in detail once and then copied, whatever their size. */
    private static final int TREE = 0, PINE = 1, WHITE_PINE = 2, BUSH = 3, PALM = 4, ROCK = 5, CLOUD = 6, CACTUS = 7, HOUSE = 8, WHITE_HOUSE = 9, CRATE = 10, GOOSE = 11, LOUD_GOOSE = 12, SNOWMAN = 13, FLEECE = 14, SCALES = 15, WARTS = 16;
    private static final int SHELF = 26, PL = 112, PT = 158, PW0 = 224, PH0 = 200;
    private static final Bitmap[] PROP = new Bitmap[SHELF];
    private static final long[] PROP_OF = new long[SHELF], PROP_AT = new long[SHELF];
    private static long propClock;
    private static final Paint COPY = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final RectF SPOT = new RectF();

    private static void prop(Canvas c, int kind, int a, int b, float x, float y, float s) {
        long id = ((long) (a & 0xFFFFFF) << 24 | b & 0xFFFFFF) << 5 | kind + 1;
        int old = 0, at = -1;
        for (int k = 0; k < SHELF && at < 0; k++) {
            if (PROP_OF[k] == id) at = k;
            else if (PROP_AT[k] < PROP_AT[old]) old = k;
        }
        if (at < 0) {
            at = old;
            float z = (fine ? 1.7f : 1.15f) * (kind == GOOSE || kind == LOUD_GOOSE ? 1.5f : 1), keep = res;
            boolean was = lite;
            int w = Math.round(PW0 * z), h = Math.round(PH0 * z);
            if (PROP[at] == null || PROP[at].getWidth() != w) PROP[at] = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            else PROP[at].eraseColor(0);
            // smooth when it is drawn much smaller
            PROP[at].setHasMipMap(kind == GOOSE || kind == LOUD_GOOSE);
            Canvas q = new Canvas(PROP[at]);
            q.scale(z, z);
            q.translate(PL, PT);
            res = z;
            lite = false;
            make(q, kind, a | 0xFF000000, b | 0xFF000000);
            res = keep;
            lite = was;
            PROP_OF[at] = id;
        }
        PROP_AT[at] = ++propClock;
        SPOT.set(x - PL * s, y - PT * s, x + (PW0 - PL) * s, y + (PH0 - PT) * s);
        c.drawBitmap(PROP[at], null, SPOT, COPY);
    }

    /** Forgets the props, when the graphics setting changes. */
    static void forget() {
        for (int k = 0; k < SHELF; k++) {
            PROP_OF[k] = 0;
            PROP[k] = null;
        }
    }

    public static void tree(Canvas c, float x, float y, float s, int leaf) {
        prop(c, TREE, leaf, 0, x, y, s);
    }

    public static void pine(Canvas c, float x, float y, float s, int leaf, boolean snow) {
        prop(c, snow ? WHITE_PINE : PINE, leaf, 0, x, y, s);
    }

    public static void bush(Canvas c, float x, float y, float s, int leaf) {
        prop(c, BUSH, leaf, 0, x, y, s);
    }

    public static void palm(Canvas c, float x, float y, float s) {
        prop(c, PALM, 0, 0, x, y, s);
    }

    public static void rock(Canvas c, float x, float y, float s, int col) {
        prop(c, ROCK, col, 0, x, y, s);
    }

    /** Clouds may be see-through. */
    public static void cloud(Canvas c, float x, float y, float s, int col) {
        COPY.setAlpha(col >>> 24);
        prop(c, CLOUD, col, 0, x, y, s);
        COPY.setAlpha(255);
    }

    public static void cactus(Canvas c, float x, float y, float s) {
        prop(c, CACTUS, 0, 0, x, y, s);
    }

    public static void house(Canvas c, float x, float y, float s, int wall, int roof, boolean snow) {
        prop(c, snow ? WHITE_HOUSE : HOUSE, wall, roof, x, y, s);
    }

    public static void crate(Canvas c, float x, float y, float s) {
        prop(c, CRATE, 0, 0, x, y, s / 40);
    }

    /** The goose, r is half of its body. */
    static void goose(Canvas c, float x, float y, float r, float dir, boolean open) {
        c.save();
        c.translate(x, y);
        c.scale(dir, 1);
        prop(c, open ? LOUD_GOOSE : GOOSE, 0, 0, 0, r / 3, r / 60);
        c.restore();
    }

    /** A snowman; s is the radius of the lower ball around x, y. */
    public static void snowman(Canvas c, float x, float y, float s) {
        prop(c, SNOWMAN, 0, 0, x, y, s / 32);
    }

    /** The wool of a sheep. */
    public static void fleece(Canvas c, float x, float y, float r, int col) {
        prop(c, FLEECE, col, 0, x, y + r * 0.9f, r / 40);
    }

    /** Scales, or warts, over an oval that has been painted. */
    public static void hide(Canvas c, float x, float y, float rx, float ry, boolean scales, int col) {
        c.save();
        c.translate(x, y);
        c.scale(1, ry / rx);
        prop(c, scales ? SCALES : WARTS, col, 0, 0, rx * 58 / 90, rx / 90);
        c.restore();
    }

    private static float cos(double a) {
        return (float) Math.cos(a);
    }

    private static float sin(double a) {
        return (float) Math.sin(a);
    }

    /** Leaves in clumps: dark ones below, bright ones where the sun comes from. */
    private static void foliage(Canvas c, float[] p, int leaf, int count, Random r) {
        for (int k = 0; k < p.length; k += 3) circ(c, p[k], p[k + 1], p[k + 2] + 3.2f, edge(leaf));
        for (int k = 0; k < p.length; k += 3) circ(c, p[k], p[k + 1], p[k + 2], shade(leaf, 0.34f));
        for (int pass = 0; pass < 3; pass++) for (int k = 0; k < count; k++) {
            int q = r.nextInt(p.length / 3) * 3;
            float a = rr(r, 0, 6.283f), d = (float) Math.sqrt(r.nextFloat()) * (1.02f - pass * 0.12f), ux = cos(a) * d, uy = sin(a) * d;
            float x = p[q] + ux * p[q + 2], y = p[q + 1] + uy * p[q + 2], sun = 0.5f - ux * 0.36f - uy * 0.5f + rr(r, -0.16f, 0.16f);
            if (pass == 1 && sun < 0.35f || pass == 2 && sun < 0.72f) continue;
            int col = sun < 0.5f ? mix(shade(leaf, 0.36f), leaf, sun * 2) : mix(leaf, light(mix(leaf, 0xFFFFF08A, 0.22f), 0.3f), (sun - 0.5f) * 1.7f);
            float z = rr(r, 3.2f, 5.6f);
            c.save();
            c.rotate(rr(r, 0, 180), x, y);
            oval(c, x, y, z, z * 0.52f, col);
            c.restore();
        }
    }

    private static void trunk(Canvas c, float w, float top, int col, Random r) {
        float[] p = {-w * 0.8f, top, w * 0.8f, top, w, -12, w * 2.1f, 4, w * 0.6f, 2, 0, 6, -w * 0.7f, 2, -w * 2, 5, -w * 1.05f, -12};
        opoly(c, col, 5, p, 9);
        for (int k = 0; k < 7; k++) {
            float x = rr(r, -w * 0.8f, w * 0.8f), y = rr(r, top + 4, -10);
            line(c, x, y, x + rr(r, -1, 1), y + rr(r, 6, 13), 1.6f, k % 3 == 0 ? light(col, 0.25f) : shade(col, 0.35f));
        }
        line(c, -w * 0.55f, top + 4, -w * 0.7f, -8, 2.4f, light(col, 0.22f));
    }

    private static void make(Canvas c, int kind, int a, int b) {
        Random r = new Random(kind * 31 + 5);
        switch (kind) {
            case TREE:
                glow(c, 6, 5, 60, 0x66081020);
                trunk(c, 8, -46, 0xFF8A5B3A, r);
                foliage(c, new float[]{-26, -58, 26, 28, -56, 28, 0, -86, 32, -14, -66, 24, 16, -72, 24}, a, 230, r);
                break;
            case BUSH:
                glow(c, 4, 7, 52, 0x55081020);
                foliage(c, new float[]{-24, -8, 18, 0, -18, 24, 24, -8, 18, 6, -2, 20}, a, 130, r);
                for (int k = 0; k < 7; k++) {
                    float x = rr(r, -30, 32), y = rr(r, -30, 6);
                    circ(c, x, y, 3, 0xFF8F1F3A);
                    circ(c, x - 0.6f, y - 0.8f, 2.2f, 0xFFFF5F6D);
                }
                break;
            case PINE:
            case WHITE_PINE:
                glow(c, 5, 4, 52, 0x66081020);
                trunk(c, 7, -20, 0xFF7A5236, r);
                for (int k = 0; k < 4; k++) {
                    float w = 47 - k * 9.5f, y = -10 - k * 20, t = y - 38;
                    // a skirt with a ragged hem
                    int m = 9;
                    float[] p = new float[(m * 2 + 2) * 2];
                    p[0] = 0;
                    p[1] = t;
                    for (int q = 0; q <= m * 2; q++) {
                        float u = q / (m * 2f) * 2 - 1;
                        p[q * 2 + 2] = u * w * (q % 2 == 0 ? 1 : 0.94f);
                        p[q * 2 + 3] = y - Math.abs(u) * 5 + (q % 2 == 0 ? 5 : -3);
                    }
                    opoly(c, a, 5, p, m * 2 + 2);
                    gpoly(c, light(a, 0.12f), shade(a, 0.34f), p, m * 2 + 2);
                    for (int q = 0; q < 34; q++) {
                        float u = rr(r, -0.95f, 0.95f), v = rr(r, 0.15f, 1), x = u * w * v, yy = t + (y - t) * v;
                        line(c, x, yy - 5, x + u * 4, yy + 2, 1.7f, u < 0 ? light(a, rr(r, 0.12f, 0.34f)) : shade(a, rr(r, 0, 0.3f)));
                    }
                    if (kind == WHITE_PINE) {
                        float[] n = {0, t - 2, w * 0.36f, y - 21, w * 0.24f, y - 15, w * 0.1f, y - 21, -w * 0.05f, y - 12, -w * 0.22f, y - 19, -w * 0.42f, y - 11, -w * 0.5f, y - 16};
                        poly(c, 0xFFB9D2F0, n, 8);
                        for (int q = 0; q < 16; q += 2) n[q] = n[q] * 0.86f - 1.5f;
                        poly(c, 0xFFFBFDFF, n, 8);
                        for (int q = 0; q < 5; q++) oval(c, rr(r, -w * 0.8f, w * 0.7f), y - rr(r, 0, 5), rr(r, 4, 8), 2.6f, 0xFFF2F8FF);
                    }
                }
                break;
            case PALM:
                glow(c, 12, 3, 44, 0x66081020);
                for (int k = 0; k < 12; k++) {
                    float x = k * k * 0.15f, y = -9 * k, w = 9 - k * 0.22f;
                    obox(c, x - w, y - 10, x + w, y + 1, 3, k % 2 == 0 ? 0xFFB07A44 : 0xFF9A6838);
                    line(c, x - w + 2, y - 7, x + w - 5, y - 7, 1.5f, 0x55FFE0A8);
                    line(c, x - w + 1, y - 1, x + w - 1, y - 1, 1.6f, 0x55402010);
                }
                for (int k = 0; k < 8; k++) {
                    float an = -3.05f + k * 0.43f, l = 62, x0 = 20, y0 = -112, px = x0, py = y0;
                    int col = k % 2 == 0 ? 0xFF3F9A4A : 0xFF58B85E;
                    for (int pass = 0; pass < 2; pass++) for (int q = 1; q <= 13; q++) {
                        float u = q / 13f, x = x0 + cos(an) * l * u, y = y0 + sin(an) * l * 0.55f * u + 30 * u * u - 10 * sin(u * 3.14f), g = 15 * sin(Math.min(1, u * 1.15f + 0.12f) * 3.0f) + 3, dx = cos(an) * 5;
                        if (q == 1) {
                            px = x0;
                            py = y0;
                        }
                        if (pass == 0) {
                            line(c, x, y, x + dx, y + g, 6, edge(col));
                            line(c, x, y, x + dx, y - g * 0.55f, 6, edge(col));
                        } else {
                            line(c, x, y, x + dx, y + g, 3.4f, shade(col, 0.16f));
                            line(c, x, y, x + dx, y - g * 0.55f, 3.4f, light(col, 0.18f));
                            line(c, px, py, x, y, 2.4f, light(col, 0.42f));
                        }
                        px = x;
                        py = y;
                    }
                }
                for (int k = -1; k <= 1; k++) dot(c, 20 + k * 9, -103 + (k == 0 ? 5 : 0), 7, 0xFF7A4A28);
                break;
            case ROCK: {
                glow(c, 4, 11, 46, 0x66081020);
                float[] p = {-31, 12, -28, -6, -10, -24, 13, -21, 30, -3, 29, 13, 8, 17, -16, 16};
                opoly(c, a, 6, p, 8);
                gpoly(c, light(a, 0.22f), shade(a, 0.4f), p, 8);
                poly(c, light(a, 0.42f), -27, -6, -10, -23, 12, -20, 2, -10, -14, -5);
                poly(c, light(a, 0.16f), 12, -20, 29, -3, 16, 0, 2, -10);
                poly(c, shade(a, 0.16f), -27, -6, -14, -5, -12, 14, -29, 11);
                poly(c, shade(a, 0.3f), 16, 0, 29, -3, 28, 12, 10, 15);
                line(c, 2, -10, -2, 0, 1.6f, shade(a, 0.5f));
                line(c, -2, 0, 4, 9, 1.6f, shade(a, 0.5f));
                for (int k = 0; k < 26; k++) circ(c, rr(r, -22, 22), rr(r, -16, 12), rr(r, 0.6f, 1.5f), k % 2 == 0 ? alpha(WHITE, 0.3f) : 0x44100820);
                for (int k = 0; k < 16; k++) oval(c, rr(r, -30, -6), rr(r, 8, 15), rr(r, 2.5f, 4.5f), 2.2f, k % 2 == 0 ? 0xFF6FAF4F : 0xFF4F8F42);
                break;
            }
            case CLOUD: {
                float[] p = {-54, 8, 25, -34, -4, 26, -14, -14, 34, 16, -17, 36, 40, -4, 28, 56, 8, 22, 0, 12, 24, 26, 12, 24, -28, 12, 24};
                for (int k = 0; k < p.length; k += 3) circ(c, p[k], p[k + 1] + 6, p[k + 2], mix(shade(a, 0.1f), 0xFF9FB4E6, 0.35f));
                for (int k = 0; k < p.length; k += 3) circ(c, p[k], p[k + 1], p[k + 2], a);
                for (int k = 0; k < 40; k++) {
                    int q = r.nextInt(p.length / 3) * 3;
                    float an = rr(r, 0, 6.283f), d = rr(r, 0, 0.72f) * p[q + 2], x = p[q] + cos(an) * d - 3, y = p[q + 1] + sin(an) * d * 0.9f - 4;
                    glow(c, x, y, rr(r, 10, 22), y < -6 ? 0x88FFFFFF : y < 8 ? 0x33FFFFFF : 0x1A8FA4DC);
                }
                for (int k = 6; k < 18; k += 3) circ(c, p[k] - 7, p[k + 1] - 8, p[k + 2] * 0.55f, alpha(WHITE, 0.55f));
                break;
            }
            case CACTUS: {
                glow(c, 5, 4, 40, 0x66081020);
                int g = 0xFF4FA866;
                float[][] q = {{-34, -54, -19, -24, 7.5f}, {-30, -35, -9, -22, 6}, {18, -64, 33, -32, 7.5f}, {9, -44, 29, -31, 6}, {-12, -76, 12, 4, 12}};
                for (float[] e : q) obox(c, e[0], e[1], e[2], e[3], e[4], g);
                for (float[] e : q) if (e[3] - e[1] > 20) for (float x = e[0] + 4; x < e[2] - 2; x += 4.6f) {
                    line(c, x, e[1] + 7, x, e[3] - 6, 1.7f, x < (e[0] + e[2]) / 2 ? light(g, 0.3f) : shade(g, 0.28f));
                    for (float y = e[1] + 9; y < e[3] - 6; y += 9) line(c, x - 1.6f, y - 1.4f, x + 1.6f, y + 1.4f, 1.1f, 0xFFE8FFE8);
                }
                bloom(c, 2, -70, 1.25f, 0xFFFF7FBF);
                bloom(c, -27, -50, 0.8f, 0xFFFFD25A);
                break;
            }
            case HOUSE:
            case WHITE_HOUSE: {
                boolean snow = kind == WHITE_HOUSE;
                glow(c, 6, 5, 92, 0x55081020);
                obox(c, 22, -112, 38, -76, 3, 0xFFB0604A);
                for (int k = 0; k < 3; k++) line(c, 24, -104 + k * 9, 36, -104 + k * 9, 1.4f, 0x66401818);
                obox(c, -50, -62, 50, 4, 4, a);
                for (int k = 0; k < 6; k++) line(c, -48, -52 + k * 10, 48, -52 + k * 10, 1.4f, alpha(shade(a, 0.5f), 0.45f));
                Grain.rub(c, Grain.CLOUDS, -48, -60, 48, 2, 0.5f, alpha(shade(a, 0.5f), 0.25f));
                obox(c, -53, -2, 53, 6, 2, 0xFF9A95A8);
                float[] p = {-64, -58, 0, -112, 64, -58};
                opoly(c, b, 6, p, 3);
                gpoly(c, light(b, 0.22f), shade(b, 0.26f), p, 3);
                for (int row = 0; row < 5; row++) {
                    float y = -64 - row * 9.6f, w = 57 - row * 11.4f;
                    for (float x = -w; x < w; x += 9) arc(c, x + 4.5f, y, 4.8f, 0, 180, 1.8f, alpha(shade(b, 0.55f), 0.75f));
                }
                poly(c, 0x33100820, -48, -56, 48, -56, 48, -48, -48, -51);
                if (snow) {
                    float[] q = {-63, -60, 0, -114, 63, -60, 48, -66, 38, -59, 24, -72, 12, -63, -2, -74, -18, -64, -32, -73, -46, -61};
                    poly(c, 0xFFB9D2F0, q, 11);
                    for (int k = 0; k < 22; k += 2) {
                        q[k] = q[k] * 0.95f - 1;
                        q[k + 1] -= 3;
                    }
                    poly(c, 0xFFFBFDFF, q, 11);
                    oval(c, 30, -112, 10, 4, 0xFFFBFDFF);
                    for (int k = 0; k < 7; k++) line(c, -50 + k * 16, -56, -50 + k * 16, -56 + rr(r, 5, 12), 2.4f, 0xDDE8F6FF);
                }
                obox(c, -12, -36, 12, 3, 4, shade(b, 0.2f));
                line(c, 0, -32, 0, 0, 1.4f, 0x55100820);
                circ(c, 7, -16, 2, GOLD);
                for (int k = -1; k <= 1; k += 2) {
                    float x = k * 31;
                    glow(c, x, -36, 36, 0x88FFE08A);
                    obox(c, x - 11, -47, x + 11, -25, 2, 0xFFFFF4E0);
                    gbox(c, x - 8.5f, -44.5f, x + 8.5f, -27.5f, 1, 0xFFFFF3B8, 0xFFFFC65A);
                    line(c, x, -44, x, -28, 2, 0xFFFFF4E0);
                    line(c, x - 8, -36, x + 8, -36, 2, 0xFFFFF4E0);
                    obox(c, x - 12, -25, x + 12, -20, 1, 0xFF9A6236);
                    for (int q = -2; q <= 2; q++) circ(c, x + q * 4.6f, -27, 2.8f, snow ? 0xFFF6FBFF : q % 2 == 0 ? 0xFFFF6F8A : 0xFF5FB65A);
                }
                break;
            }
            case GOOSE:
            case LOUD_GOOSE: {
                float gp = kind == LOUD_GOOSE ? 12 : 1.8f, y0 = -20;
                int cool = 0xFFC4CCE8;
                float[] tail = {-52, y0 + 6, -78, y0 - 10, -70, y0 + 4, -80, y0 + 10, -66, y0 + 14, -72, y0 + 24, -48, y0 + 30};
                opoly(c, WHITE, 5, tail, 7);
                for (int k = 0; k < 2; k++) {
                    float g = k == 0 ? 4 : 0;
                    int cc = k == 0 ? INK : 0xFFF6F8FF;
                    oval(c, -12, y0 + 21, 51 + g, 33 + g, cc);
                    line(c, 24, y0 + 14, 30, y0 - 46, 22 + g * 2, cc);
                    circ(c, 33, y0 - 57, 19 + g, cc);
                }
                gbox(c, 20, y0 - 44, 26, y0 + 8, 3, 0x66FFFFFF, 0x00FFFFFF);
                line(c, 38, y0 - 38, 35, y0 + 6, 5, 0x449FAEDC);
                lit(c, -12, y0 + 21, 51, 33);
                lit(c, 33, y0 - 57, 19, 19);
                // down on the breast, then the wing with three rows of feathers
                for (int k = 0; k < 60; k++) {
                    float x = rr(r, -54, 36), y = y0 + rr(r, -4, 50), dx = (x + 12) / 47, dy = (y - y0 - 21) / 29;
                    if (dx * dx + dy * dy < 1) arc(c, x, y, 3.4f, 20, 130, 1.2f, 0x4A9FAAD0);
                }
                float[] wing = {-46, y0 + 6, -20, y0 - 2, 6, y0 + 6, 12, y0 + 18, 0, y0 + 32, -30, y0 + 38, -62, y0 + 26};
                opoly(c, cool, 1.4f, wing, 7);
                gpoly(c, WHITE, 0xFFD8DFF4, wing, 7);
                for (int row = 0; row < 3; row++) for (int k = 0; k < 7 - row; k++) {
                    float x = -48 + k * 8.4f + row * 3, y = y0 + 27 - row * 8 - k * 0.6f;
                    oval(c, x, y, 7, 4.6f, 0xFFB4BEDE);
                    oval(c, x + 1.2f, y - 1.2f, 6.4f, 4, row == 0 ? 0xFFE4E9F8 : WHITE);
                }
                // neck feathers, cheek, eye
                for (int k = 0; k < 14; k++) arc(c, 27 + k % 3 * 5 - 3, y0 - 40 + k * 3.6f, 3, 30, 120, 1.1f, 0x4A9FAAD0);
                glow(c, 34, y0 - 50, 9, 0x66FF9AA8);
                circ(c, 37, y0 - 61, 6, INK);
                circ(c, 35.4f, y0 - 63, 2.1f, WHITE);
                float bx = 48, by = y0 - 57;
                poly(c, INK, bx - 3, by - 13 - gp, bx + 38, by - gp * 1.8f, bx - 3, by + 3 - gp * 0.4f);
                poly(c, INK, bx - 3, by + 13 + gp, bx + 35, by + gp * 1.8f, bx - 3, by - 3 + gp * 0.4f);
                if (kind == LOUD_GOOSE) poly(c, 0xFFE8506A, bx, by - 5, bx + 20, by - 3, bx + 20, by + 4, bx, by + 6);
                float[] up = {bx, by - 8.4f - gp, bx + 30, by - gp * 1.8f, bx, by - gp * 0.4f}, low = {bx, by + 8.4f + gp, bx + 27, by + gp * 1.8f, bx, by + gp * 0.4f};
                gpoly(c, 0xFFFFC05A, 0xFFF07A1E, up, 3);
                gpoly(c, 0xFFF08A2A, 0xFFC85A14, low, 3);
                circ(c, bx + 9, by - 4.5f - gp, 1.3f, 0xFF8A3A0A);
                break;
            }
            case SNOWMAN: {
                glow(c, 5, 30, 50, 0x55102040);
                for (int k = 0; k < 2; k++) {
                    float y = k == 0 ? 0 : -23, q = k == 0 ? 32 : 20;
                    circ(c, 0, y, q + 3, 0xFF6F93BC);
                    gcirc(c, 0, y, q, WHITE, 0xFFB4CFEE);
                    Grain.lay(c, Grain.SNOW, -q, y - q, q, y + q, q, 90, 0x885A8AC8, 0xAAFFFFFF);
                    lit(c, 0, y, q, q);
                    sparkle(c, -q * 0.6f, y - q * 0.7f, q * 0.6f, y + q * 0.5f, 9, r);
                    // scarf between the two
                    if (k == 0) {
                        obox(c, -17, -14, 17, -5, 4, 0xFFE8485A);
                        obox(c, 7, -10, 15, 11, 3, 0xFFE8485A);
                        for (int q0 = 0; q0 < 5; q0++) line(c, -13 + q0 * 7, -13, -13 + q0 * 7, -6, 2.2f, 0xFFFFE0E0);
                    }
                }
                obox(c, -17, -14, 17, -6, 4, 0xFFE8485A);
                for (int k = 0; k < 5; k++) line(c, -13 + k * 6.5f, -13, -13 + k * 6.5f, -7, 2, 0xFFFFD8D8);
                for (int k = -1; k <= 1; k += 2) {
                    line(c, k * 28, -2, k * 45, -17, 5, INK);
                    line(c, k * 28, -2, k * 45, -17, 2.6f, 0xFF8A5A34);
                    line(c, k * 39, -11, k * 46, -8, 2.6f, 0xFF8A5A34);
                    circ(c, k * 7, -28, 3.2f, INK);
                    circ(c, k * 7 - 1, -29, 1, WHITE);
                }
                float[] nose = {-2, -25, -2, -18, 17, -20};
                opoly(c, 0xFFFF9440, 2, nose, 3);
                for (int k = 0; k < 4; k++) circ(c, -7 + k * 4.4f, -14.5f - (k == 0 || k == 3 ? 1.6f : 0), 1.4f, INK);
                for (int k = 0; k < 2; k++) dot(c, 0, 4 + k * 12, 3, 0xFF3A3450);
                break;
            }
            case FLEECE: {
                float[] p = new float[42];
                for (int k = 0; k < 14; k++) {
                    p[k * 3] = cos(k * 0.449) * 27;
                    p[k * 3 + 1] = -36 + sin(k * 0.449) * 19;
                    p[k * 3 + 2] = 18;
                }
                for (int k = 0; k < 14; k++) circ(c, p[k * 3], p[k * 3 + 1], 21, edge(a));
                for (int k = 0; k < 14; k++) circ(c, p[k * 3], p[k * 3 + 1], 18, shade(a, 0.18f));
                // curls, light ones on top
                for (int k = 0; k < 150; k++) {
                    float an = rr(r, 0, 6.283f), d = (float) Math.sqrt(r.nextFloat()), x = cos(an) * d * 39, y = -36 + sin(an) * d * 31, sun = clamp(0.62f - cos(an) * d * 0.3f - sin(an) * d * 0.42f, 0, 1);
                    circ(c, x, y, 5, shade(a, 0.22f * (1 - sun)));
                    arc(c, x, y, 3.2f, rr(r, 0, 360), 250, 1.5f, sun > 0.6f ? light(a, 0.7f) : shade(a, 0.3f));
                }
                break;
            }
            case SCALES:
            case WARTS:
                if (kind == SCALES) for (int j = -9; j < 10; j++) for (int i = -8; i < 9; i++) {
                    float x = i * 12 + (j & 1) * 6, y = -58 + j * 9.6f;
                    if (x * x + (y + 58) * (y + 58) > 82 * 82) continue;
                    float sun = clamp(0.5f - x / 230 - (y + 58) / 170, 0, 1);
                    arc(c, x, y, 6.2f, 10, 160, 1.7f, alpha(shade(a, 0.55f), 0.55f));
                    arc(c, x, y - 1.6f, 5.2f, 25, 130, 1.1f, alpha(light(a, 0.6f), 0.5f * sun));
                }
                else for (int k = 0; k < 90; k++) {
                    float an = rr(r, 0, 6.283f), d = (float) Math.sqrt(r.nextFloat()) * 84, x = cos(an) * d, y = -58 + sin(an) * d, z = rr(r, 1.5f, 5.5f);
                    circ(c, x + 0.8f, y + 1.2f, z, alpha(shade(a, 0.5f), 0.45f));
                    circ(c, x, y, z * 0.86f, alpha(light(a, 0.12f), 0.8f));
                    circ(c, x - z * 0.3f, y - z * 0.3f, z * 0.32f, alpha(WHITE, 0.45f));
                }
                break;
            default: { // CRATE, 80 units wide
                glow(c, 4, 42, 62, 0x66081020);
                obox(c, -40, -40, 40, 40, 5, 0xFFC98F55);
                for (int k = 0; k < 4; k++) {
                    gbox(c, -36, -36 + k * 18, 36, -20 + k * 18, 2, light(0xFFC98F55, 0.08f + k % 2 * 0.1f), shade(0xFFC98F55, 0.12f));
                    Grain.rub(c, Grain.CLOUDS, -36, -36 + k * 18, 36, -20 + k * 18, 0, 1.6f, 0.12f, 0, 0x66603010);
                }
                line(c, -27, -27, 27, 23, 13, 0xFF7A4A24);
                line(c, -27, -27, 27, 23, 10, 0xFFB07A44);
                frame(c, -34, -34, 34, 32, 3, 9, 0xFF7A4A24);
                frame(c, -34, -34, 34, 32, 3, 6.5f, 0xFFB9824A);
                for (int e = 0; e < 4; e++) {
                    float x = e % 2 == 0 ? -34 : 34, y = e < 2 ? -34 : 32;
                    circ(c, x, y, 3, 0xFF5A4A5A);
                    circ(c, x - 0.8f, y - 0.8f, 1.4f, 0xFFD8D4E8);
                }
            }
        }
    }

    /** A blossom without a stem. */
    private static void bloom(Canvas c, float x, float y, float s, int col) {
        for (int k = 0; k < 6; k++) oval(c, x + cos(k * 1.047) * 4.6f * s, y + sin(k * 1.047) * 4.6f * s, 3.7f * s, 3.7f * s, shade(col, 0.22f));
        for (int k = 0; k < 6; k++) circ(c, x + cos(k * 1.047) * 4.3f * s, y + sin(k * 1.047) * 4.3f * s - 0.5f * s, 2.9f * s, k == 3 || k == 4 ? light(col, 0.4f) : col);
        circ(c, x, y, 2.8f * s, 0xFFE8A01E);
        circ(c, x - 0.6f * s, y - 0.7f * s, 1.8f * s, 0xFFFFE27A);
    }

    public static void flower(Canvas c, float x, float y, float s, int col) {
        line(c, x, y, x + s, y - 11 * s, 2.2f * s, 0xFF3F8F43);
        line(c, x, y - 2 * s, x - 5 * s, y - 6 * s, 2.6f * s, 0xFF55A84F);
        line(c, x, y - 3 * s, x + 5 * s, y - 6 * s, 2.6f * s, 0xFF3F8F43);
        bloom(c, x + s, y - 13 * s, s, col);
    }

    private static void mushroom(Canvas c, float x, float y, float s, int col) {
        glow(c, x + 2, y + 2, 14 * s, 0x55081020);
        obox(c, x - 3.5f * s, y - 10 * s, x + 3.5f * s, y + 1, 3 * s, 0xFFFFF0DC);
        float[] p = {x - 11 * s, y - 8 * s, x - 7 * s, y - 16 * s, x, y - 19 * s, x + 7 * s, y - 16 * s, x + 11 * s, y - 8 * s};
        opoly(c, col, 3 * s, p, 5);
        for (int k = -1; k <= 1; k++) circ(c, x + k * 5 * s, y - (k == 0 ? 15 : 11) * s, 1.9f * s, 0xEEFFFFFF);
    }

    private static void pebbles(Canvas c, float l, float t, float r0, float b, int count, int col, Random r) {
        for (int k = 0; k < count; k++) {
            float x = rr(r, l, r0), y = rr(r, t, b), z = rr(r, 2, 5.5f);
            oval(c, x + 1.5f, y + 1.8f, z, z * 0.66f, 0x55100820);
            oval(c, x, y, z, z * 0.66f, shade(col, rr(r, 0, 0.3f)));
            oval(c, x - z * 0.25f, y - z * 0.2f, z * 0.45f, z * 0.25f, light(col, 0.45f));
        }
    }

    /** How much of the small stuff is painted: a weak phone gets less, so that it starts sooner. */
    private static int many(int k) {
        return lite ? k / 3 : fine ? k : k / 2;
    }

    private static int nn(float area, float each) {
        return many(Math.min(2600, Math.round(area / each)));
    }

    /** Light that ripples over the bottom of clear water. */
    private static void ripples(Canvas c, float l, float t, float r0, float b, float size, float k) {
        Grain.rub(c, Grain.VEINS, l, t, r0, b, 0, size * 1.5f, size * 0.8f, 0, alpha(0xFFBFF4FF, k));
        Grain.rub(c, Grain.VEINS, l, t, r0, b, 0, size, size * 0.6f, 24, alpha(WHITE, k * 0.7f));
    }

    public static void hills(Canvas c, float w, float y, float h, int col, long seed) {
        Random r = new Random(seed);
        for (float x = -80; x < w + 160; x += h * 1.5f) {
            float q = h * rr(r, 0.8f, 1.35f);
            float m = x + rr(r, -20, 20);
            gcirc(c, m, y + q * 0.72f, q, light(col, 0.2f), shade(col, 0.16f));
            for (int k = 0; k < many(26); k++) {
                float a = rr(r, -2.6f, -0.5f), d = q * rr(r, 0.72f, 0.985f), gx = m + cos(a) * d, gy = y + q * 0.72f + sin(a) * d;
                line(c, gx, gy, gx + rr(r, -2, 2), gy - rr(r, 4, 8), 2, k % 2 == 0 ? light(col, 0.26f) : shade(col, 0.16f));
            }
        }
    }

    public static void peaks(Canvas c, float w, float y, float h, int col, boolean snow, long seed) {
        Random r = new Random(seed);
        for (float x = -60; x < w + 120; x += h * 1.05f) {
            float q = h * rr(r, 0.7f, 1.25f), m = x + rr(r, -30, 30);
            float[] p = {m - q * 0.95f, y, m - q * 0.2f, y - q * 0.82f, m, y - q, m + q * 0.28f, y - q * 0.74f, m + q * 0.95f, y};
            gpoly(c, light(col, 0.2f), shade(col, 0.06f), p, 5);
            poly(c, alpha(0xFF1B1035, 0.13f), m, y - q, m + q * 0.28f, y - q * 0.74f, m + q * 0.95f, y, m + q * 0.12f, y);
            // ridges and gullies
            for (int k = 0; k < many(9); k++) {
                float u = rr(r, 0.25f, 0.9f), side = rr(r, -0.8f, 0.8f), gx = m + side * q * u, gy = y - q + u * q;
                line(c, gx, gy, gx + side * q * 0.16f + rr(r, -4, 4), Math.min(y, gy + q * 0.17f), 2.4f, side < 0 ? alpha(WHITE, 0.2f) : 0x22100830);
            }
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
        // a lawn: thousands of blades in quiet tones, then some tufts that stand out
        for (int k = 0; k < nn((r0 - l) * (b - t), 330); k++) {
            float x = rr(r, l, r0), y = rr(r, t, b), z = rr(r, 5, 10), u = rr(r, -3, 3);
            line(c, x, y, x + u, y - z, 1.7f, k % 3 == 0 ? light(col, rr(r, 0.08f, 0.2f)) : shade(col, rr(r, 0.03f, 0.15f)));
        }
        for (int k = 0; k < count / 2; k++) {
            float x = rr(r, l, r0), y = rr(r, t, b), s = rr(r, 0.7f, 1.25f);
            oval(c, x + 1, y, 8 * s, 2.6f * s, 0x22081808);
            for (int q = -2; q <= 2; q++) line(c, x + q * 1.6f * s, y, x + q * 4 * s, y - (13 - Math.abs(q) * 2.4f) * s, 2.1f, q < 0 ? light(col, 0.26f) : shade(col, 0.1f + q * 0.05f));
        }
    }

    /** Tiny glints on snow and water. */
    private static void sparkle(Canvas c, float l, float t, float r0, float b, int count, Random r) {
        for (int k = 0; k < count; k++) {
            float x = rr(r, l, r0), y = rr(r, t, b), z = rr(r, 1, 1.9f);
            circ(c, x, y, z, 0xDDFFFFFF);
            if (k % 6 == 0) {
                line(c, x - z * 3.4f, y, x + z * 3.4f, y, 1, 0x99FFFFFF);
                line(c, x, y - z * 3.4f, x, y + z * 3.4f, 1, 0x99FFFFFF);
            }
        }
    }

    /** Wind ripples: a bright line with its shade underneath, again and again. */
    private static void dunes(Canvas c, float l, float t, float r0, float b, int col, Random r) {
        Grain.lay(c, Grain.SAND, l, t, r0, b, 0, 440, 0x99A05A1C, 0x88FFF4CE);
        Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0, 3.4f, 1.8f, 6, 0x4AC0702A);
        Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0, 1.4f, 0.8f, 14, 0x55FFF0BC);
        Grain.rub(c, Grain.DUST, l, t, r0, b, 1, 0x3A8A4A18);
        // waves of the wind, broken here and there
        for (float y = t + 8; y < b; y += 15) {
            float o = rr(r, 0, 6.28f), py = 0;
            for (float x = l; x < r0; x += 9) {
                float ny = y + sin(x * 0.021 + o * 0.12 + y * 0.03) * 7 + sin(x * 0.057 + y) * 2.4f, k = sin(x * 0.013 + o) + sin(x * 0.031 + y * 0.7);
                if (x > l && k > 0.1f) {
                    float a = Math.min(1, k) * 0.42f;
                    line(c, x - 9, py + 2.6f, x, ny + 2.6f, 2.4f, alpha(0xFFA85E22, a * 0.7f));
                    line(c, x - 9, py, x, ny, 2, alpha(0xFFFFF4CE, a));
                }
                py = ny;
            }
        }
    }

    /** Earth or rock of one square in a big picture. */
    public static void earth(Canvas c, float l, float t, float s, boolean stone) {
        Grain.tile(c, stone ? Grain.ROCK : Grain.DIRT, l, t, s, 330, 0x88201008, 0x44FFF0D8);
    }

    /** The surface of a real road. */
    public static void asphalt(Canvas c, float l, float t, float r0, float b) {
        Grain.lay(c, Grain.ASPHALT, l, t, r0, b, 0, 460, 0xAA120C24, 0x55FFFFFF);
    }

    /** Ripples of light over water that a game has painted itself. */
    public static void water(Canvas c, float w, float h, float k) {
        ripples(c, 0, 0, w, h, 1.5f, k);
    }

    public static void ripple(Canvas c, float size, float z, float k) {
        ripples(c, 0, 0, size, size, z, k);
    }

    public static void nebula(Canvas c, float w, float h, int col) {
        Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, w / 256, h / 128, 0, alpha(col, 0.3f));
        Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, w / 512, h / 300, 0, alpha(light(col, 0.4f), 0.16f));
    }

    public static void haze(Canvas c, float w, float h, int col) {
        Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 3, 0.45f, 0, col);
    }

    /** A ball with bands of cloud and craters under its light. */
    public static void planet(Canvas c, float x, float y, float r, int col) {
        glow(c, x, y, r * 1.5f, alpha(light(col, 0.3f), 0.45f));
        circ(c, x, y, r + 2.5f, edge(col));
        circ(c, x, y, r, col);
        Grain.rub(c, Grain.CLOUDS, x - r, y - r, x + r, y + r, r, r / 60, r / 420, -14, alpha(shade(col, 0.55f), 0.8f));
        Grain.rub(c, Grain.CLOUDS, x - r, y - r, x + r, y + r, r, r / 90, r / 300, -14, alpha(light(col, 0.7f), 0.55f));
        Grain.rub(c, Grain.DUST, x - r, y - r, x + r, y + r, r, r / 90, r / 90, 0, alpha(shade(col, 0.7f), 0.35f));
        lit(c, x, y, r, r);
        lit(c, x, y, r, r);
    }

    /** Use has left its marks on a wall texture of 64 pixels. */
    public static void wear64(Canvas c, int seed) {
        Random r = new Random(seed);
        Grain.rub(c, Grain.CLOUDS, 0, 0, 64, 64, 0.25f, 0x2A100818);
        Grain.rub(c, Grain.DUST, 0, 0, 64, 64, 0.5f, 0x22100818);
        for (int k = 0; k < 7; k++) {
            float x = r.nextFloat() * 60, y = r.nextFloat() * 60;
            line(c, x, y, x + r.nextFloat() * 9, y + r.nextFloat() * 5, 0.8f, k % 2 == 0 ? 0x33FFFFFF : 0x33000010);
        }
    }

    /** Gives a plain surface that a game has painted the look of a material. */
    public static void skin(Canvas c, int kind, float l, float t, float r0, float b, float rad) {
        skin(c, kind, l, t, r0, b, rad, 1);
    }

    /** The same with a coarser pattern, for grounds that are seen from far away. */
    public static void skin(Canvas c, int kind, float l, float t, float r0, float b, float rad, float z) {
        Random r = new Random((long) (l * 7 + b));
        switch (kind) {
            case GRASS:
                Grain.lay(c, Grain.GRASS, l, t, r0, b, rad, 420 * z, 0x99184A10, 0x77F4FFA0);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 1.6f, z * 1.6f, 0, 0x33104A18);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 0.9f, z * 0.9f, 50, 0x33FFFFA0);
                Grain.rub(c, Grain.DUST, l, t, r0, b, rad, z * 1.3f, z * 2.2f, 0, 0x33104A18);
                break;
            case ICE:
            case SNOWY:
                if (kind == SNOWY) Grain.lay(c, Grain.SNOW, l, t, r0, b, rad, 460 * z, 0x885A86C0, 0x88FFFFFF);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 2.2f, z * 1.2f, -20, 0x445FB4EC);
                Grain.rub(c, Grain.VEINS, l, t, r0, b, rad, z * 1.5f, z * 1.5f, 0, 0x99FFFFFF);
                break;
            case WOOD:
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 2.6f, z * 0.12f, 0, 0x66502608);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 1.7f, z * 0.07f, 0, 0x44FFE2B0);
                break;
            case SAND:
            case DIRT:
                Grain.lay(c, kind == SAND ? Grain.SAND : Grain.DIRT, l, t, r0, b, rad, 400 * z, 0x99683208, 0x88FFF2C8);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 1.2f, z * 0.9f, 0, 0x55703A10);
                Grain.rub(c, Grain.DUST, l, t, r0, b, rad, z * 1.2f, z * 1.2f, 0, 0x55502408);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 0.6f, z * 0.5f, 40, 0x33FFE8B8);
                break;
            default:
                Grain.lay(c, Grain.STONE, l, t, r0, b, rad, 380 * z, 0x4A100828, 0x30FFFFFF);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, rad, z * 1.4f, z * 1.4f, 0, 0x33100828);
                Grain.rub(c, Grain.DUST, l, t, r0, b, rad, z * 1, z * 1, 0, 0x2A100828);
        }
    }

    private static void frost(Canvas c, float l, float t, float r0, float b, Random r) {
        Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0, 2.6f, 1.3f, -20, 0x445FB4EC);
        Grain.rub(c, Grain.VEINS, l, t, r0, b, 1.7f, 0x77FFFFFF);
        Grain.rub(c, Grain.VEINS, l, t, r0, b, 0, 1.2f, 1.2f, 60, 0x443A8FC8);
        // cuts of skates
        for (int k = 0; k < many(40); k++) {
            float x = rr(r, l, r0), y = rr(r, t, b), z = rr(r, 60, 200);
            arc(c, x, y, z, rr(r, 0, 360), rr(r, 15, 40), 1.4f, 0x77FFFFFF);
        }
        sparkle(c, l, t, r0, b, many(40), r);
    }

    /** Fibres and knots of one board. */
    private static void planks(Canvas c, float l, float t, float r0, float b, Random r) {
        float o = rr(r, 0, 90);
        c.save();
        c.clipRect(l, t, r0, b);
        Grain.lay(c, Grain.PLANKS, l - o * 7, t - o * 3, r0, b, 0, 900, 0x88401C06, 0x66FFE8C0);
        Grain.rub(c, Grain.CLOUDS, l - o, t - o, r0, b, 0, 2.6f, 0.1f, 0, 0x44502608);
        Grain.rub(c, Grain.CLOUDS, l - o, t - o - 30, r0, b, 0, 1.7f, 0.055f, 0, 0x44FFE2B0);
        if (r.nextInt(3) == 0) {
            float x = rr(r, l + 24, r0 - 24), y = (t + b) / 2 + rr(r, -8, 8);
            for (int k = 3; k > 0; k--) oval(c, x, y, k * 5.5f, k * 2.8f, k % 2 == 0 ? 0x55703A14 : 0x77502608);
        }
        c.restore();
        line(c, l + 3, t + 2, r0 - 3, t + 2, 1.6f, 0x55FFF0D0);
        line(c, l + 3, b - 1, r0 - 3, b - 1, 2, 0x55401C08);
        for (int e = 0; e < 2; e++) circ(c, e == 0 ? l + 8 : r0 - 8, (t + b) / 2, 1.9f, 0x88402010);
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
                Grain.lay(c, Grain.GRASS, 0, 0, w, h, 0, 420, 0x99143C10, 0x66F4FFA0);
                if (dusk) Grain.lay(c, Grain.LEAVES, 0, 0, w, h, 0, 520, 0x55401808, 0x66E8A040);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 2.2f, alpha(shade(g, 0.5f), 0.4f));
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 1.3f, 1.3f, 40, alpha(0xFFFFF7A0, 0.16f));
                grass(c, 0, 0, w, h, 170, g, r);
                pebbles(c, 0, 0, w, h, many(26), 0xFFB9B4A8, r);
                for (int k = 0; k < 7; k++) mushroom(c, r.nextBoolean() ? rr(r, 20, 120) : w - rr(r, 20, 120), rr(r, 60, h - 20), rr(r, 0.7f, 1.05f), k % 2 == 0 ? 0xFFE8483F : 0xFFD89A4F);
                if (dusk) for (int k = 0; k < many(90); k++) {
                    float x = rr(r, 0, w), y = rr(r, 0, h);
                    c.save();
                    c.rotate(rr(r, 0, 180), x, y);
                    oval(c, x, y, 5, 2.6f, new int[]{0xFFD8722E, 0xFFE8A83A, 0xFFB04A2A}[k % 3]);
                    c.restore();
                }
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
                Grain.lay(c, Grain.SNOW, 0, 0, w, h, 0, 480, 0x774A78B8, 0x88FFFFFF);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 3.4f, 1.6f, 0, 0x3A5F98DE);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 1.6f, 0.8f, 12, 0x77FFFFFF);
                for (int k = 0; k < 40; k++) arc(c, rr(r, 0, w), rr(r, 0, h), rr(r, 12, 26), 200, 130, 3, 0x66FFFFFF);
                sparkle(c, 0, 0, w, h, many(130), r);
                for (int s = 0; s < 2; s++) for (int k = 0; k < 5; k++) {
                    float x = s == 0 ? rr(r, 18, 100) : w - rr(r, 18, 100), y = 140 + k * (h - 190) / 4;
                    if (k == 2) house(c, x, y, 0.62f, 0xFFE8A06A, 0xFFB5475A, true);
                    else pine(c, x, y, rr(r, 0.85f, 1.1f), 0xFF3E8F7A, true);
                }
                break;
            case DESERT:
                bg(c, w, h, 0xFFE3A862, 0xFFB9743E);
                dunes(c, 0, 0, w, h, 0xFFCE8A4C, r);
                pebbles(c, 0, 0, w, h, many(60), 0xFFC99A6A, r);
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
                ripples(c, 0, 0, w, h, 1.5f, 0.3f);
                sparkle(c, 0, 0, w, h * 0.7f, many(70), r);
                break;
            case DEEP:
                bg(c, w, h, 0xFF2FA4D8, 0xFF0B2E5E);
                for (int k = 0; k < 7; k++) {
                    float x = w * (k + 0.3f) / 7;
                    poly(c, 0x14FFFFFF, x, -20, x + 70, -20, x + 190 - k * 20, h, x + 20 - k * 20, h);
                }
                ripples(c, 0, 0, w, h * 0.5f, 1.8f, 0.16f);
                hills(c, w, h - 34, 90, 0xFF2A6C93, seed + 1);
                hills(c, w, h - 6, 60, 0xFFD9B778, seed + 2);
                Grain.rub(c, Grain.VEINS, 0, h - 60, w, h, 0, 1, 0.5f, 0, 0x44FFFFFF);
                pebbles(c, 0, h - 40, w, h, many(60), 0xFFC9A878, r);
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
                // nebula, and the dust of the milky way
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 4.2f, 3.4f, -24, 0x557A3FC8);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 2.6f, 2.2f, -30, 0x2EFF5FA8);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 3.2f, 2.4f, -18, 0x223FC8FF);
                stars(c, w, h, many(520), r);
                for (int k = 0; k < 9; k++) {
                    float x = rr(r, 0, w), y = rr(r, 0, h), z = rr(r, 7, 15);
                    glow(c, x, y, z * 1.6f, 0x88CFE0FF);
                    line(c, x - z, y, x + z, y, 1.3f, 0xAAFFFFFF);
                    line(c, x, y - z, x, y + z, 1.3f, 0xAAFFFFFF);
                }
                break;
            case CITY:
                bg(c, w, h, 0xFF3A2A78, 0xFFE0709A);
                stars(c, w, h * 0.5f, 90, r);
                glow(c, w * 0.74f, h * 0.24f, 190, 0x66FFE9B0);
                circ(c, w * 0.74f, h * 0.24f, 54, 0xFFFFF0C8);
                for (int k = 0; k < 7; k++) circ(c, w * 0.74f + rr(r, -34, 34), h * 0.24f + rr(r, -34, 34), rr(r, 4, 11), 0x33D8A878);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h * 0.8f, 0, 4, 0.7f, 0, 0x55FFB0C8);
                for (int row = 0; row < 3; row++) {
                    int col = new int[]{0xFF6A4A9A, 0xFF4B3580, 0xFF2E2260}[row];
                    for (float x = -20; x < w + 40; ) {
                        float bw = rr(r, 60, 120), bh = rr(r, 150, 330) - row * 46, y = h - bh;
                        gbox(c, x, y, x + bw, h + 40, 4, light(col, 0.1f), shade(col, 0.2f));
                        for (float yy = y + 16; yy < h - 14; yy += 24) for (float xx = x + 12; xx < x + bw - 12; xx += 19) if (r.nextInt(3) > 0) rect(c, xx, yy, xx + 9, yy + 12, r.nextInt(4) == 0 ? 0xFFFFE08A : alpha(0xFFFFE08A, 0.25f));
                        // sunset on the edge, things on the roof
                        rect(c, x, y, x + 3, h, alpha(0xFFFFB0A8, 0.4f - row * 0.1f));
                        rect(c, x - 3, y, x + bw + 3, y + 5, light(col, 0.22f));
                        if (r.nextBoolean()) {
                            float ax = x + rr(r, 14, bw - 14);
                            line(c, ax, y, ax, y - 26, 2.4f, shade(col, 0.2f));
                            circ(c, ax, y - 27, 2.6f, 0xFFFF5F6D);
                        } else gbox(c, x + bw * 0.3f, y - 15, x + bw * 0.62f, y, 3, light(col, 0.12f), shade(col, 0.2f));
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
                        planks(c, x + 2, y + 2, x + 188, y + 58, r);
                    }
                }
                break;
            case KITCHEN:
                for (float y = 0; y < h; y += 66) for (float x = 0; x < w; x += 66) {
                    boolean odd = ((int) (x / 66) + (int) (y / 66)) % 2 == 0;
                    int col = odd ? 0xFF6FC0D8 : 0xFF86D2E4;
                    rect(c, x, y, x + 67, y + 67, 0xFF4F9DB8);
                    gbox(c, x + 2, y + 2, x + 64, y + 64, 6, light(col, 0.2f), shade(col, 0.06f));
                    line(c, x + 9, y + 9, x + 30, y + 9, 3, 0x66FFFFFF);
                    poly(c, 0x1EFFFFFF, x + 6, y + 40, x + 40, y + 6, x + 56, y + 6, x + 6, y + 56);
                    rect(c, x + 4, y + 60, x + 62, y + 63, 0x22103A50);
                    if (r.nextInt(16) == 0) bloom(c, x + 33, y + 33, 2.6f, r.nextBoolean() ? 0xFFFFFFFF : 0xFFFFE08A);
                }
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 2.4f, 0x33104A60);
                break;
            case CANDY:
                bg(c, w, h, 0xFFFFC4DC, 0xFFFF93B8);
                stripes(c, w, h, 70, 0, 0x22FFFFFF);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 2, 0x44FFFFFF);
                for (int k = 0; k < many(260); k++) {
                    float x = rr(r, 0, w), y = rr(r, 0, h), a = rr(r, 0, 6.28f);
                    line(c, x, y, x + cos(a) * 8, y + sin(a) * 8, 4, new int[]{0xFFFF6FA5, 0xFFFFE14D, 0xFF7FD4FF, 0xFFB4F06A, 0xFFFFFFFF}[k % 5]);
                }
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
                Grain.lay(c, Grain.ROCK, 0, 0, w, h, 0, 620, 0xCC120830, 0x66B0A0FF);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 1.7f, 0x44140A34);
                Grain.rub(c, Grain.VEINS, 0, 0, w, h, 1.5f, 0x55120828);
                Grain.rub(c, Grain.VEINS, 0, 0, w, h, 0, 1.5f, 1.5f, 1, 0x228F7BFF);
                pebbles(c, 0, 40, w, h, many(70), 0xFF7A68B8, r);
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
                    if (k % 3 == 2) {
                        oval(c, x - q * 0.1f, y - q * 0.08f, q * 0.8f, q * 0.28f, 0xFF5A1620);
                        arc(c, x, y, q * 0.62f, 200, 80, 2, 0x88FF9A4A);
                    }
                }
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 2, 1.1f, 0, 0x667A0E14);
                Grain.rub(c, Grain.VEINS, 0, 0, w, h, 0, 1.7f, 1, 0, 0x99FFE86A);
                Grain.rub(c, Grain.VEINS, 0, 0, w, h, 0, 2.6f, 1.5f, 30, 0x66FFFFD0);
                break;
            case SKY:
                bg(c, w, h, 0xFF4FB2F2, 0xFFCBEFFF);
                glow(c, w * 0.8f, h * 0.16f, 260, 0x99FFF6C0);
                circ(c, w * 0.8f, h * 0.16f, 46, 0xFFFFF6C8);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 5, 1.1f, -4, 0x44FFFFFF);
                for (int k = 0; k < 9; k++) cloud(c, rr(r, 0, w), rr(r, 40, h * 0.75f), rr(r, 0.3f, 0.6f), 0x99E6F6FF);
                for (int k = 0; k < 11; k++) cloud(c, rr(r, 0, w), rr(r, 40, h - 20), rr(r, 0.6f, 1.5f), 0xFFEAF6FF);
                break;
            case STAGE:
                bg(c, w, h, 0xFF3A1A66, 0xFF160A30);
                for (int k = 0; k < 15; k++) gbox(c, k * w / 14 - 40, -20, k * w / 14 + 18, h, 18, k % 2 == 0 ? 0xFF7A1F5A : 0xFF8F2A68, 0xFF3A0F38);
                // folds and weave of the velvet
                for (int k = 0; k < 15; k++) {
                    float x = k * w / 14 - 40;
                    gbox(c, x + 6, -20, x + 14, h, 4, 0x66FFA8D0, 0x11FFA8D0);
                    gbox(c, x + 46, -20, x + 58, h, 4, 0x77180420, 0x99180420);
                }
                Grain.lay(c, Grain.CARPET, 0, 0, w, h, 0, 260, 0x66200830, 0x33FFC8E8);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 0.4f, 3.5f, 0, 0x44200830);
                Grain.rub(c, Grain.DUST, 0, 0, w, h, 1.2f, 0x18FFC8E8);
                for (float x = 0; x < w; x += 26) {
                    line(c, x + 13, 0, x + 13, 15, 7, 0xFFB87A1E);
                    line(c, x + 12, 0, x + 12, 13, 3.4f, 0xFFFFD86A);
                }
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
                Grain.lay(c, Grain.LEAVES, 0, 0, w, h, 0, 460, 0x99042A1C, 0x556FE090);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 1.5f, 0x55052A20);
                for (int k = 0; k < nn(w * h, 520); k++) {
                    // the floor of the forest: small leaves on top of each other
                    float x = rr(r, 0, w), y = rr(r, 0, h);
                    int col = k % 3 == 0 ? 0xFF3FA868 : k % 3 == 1 ? 0xFF1F7A54 : 0xFF2A8F5E;
                    c.save();
                    c.rotate(rr(r, 0, 180), x, y);
                    oval(c, x, y, 8, 3.2f, alpha(col, 0.75f));
                    line(c, x - 7, y, x + 7, y, 1, alpha(light(col, 0.4f), 0.6f));
                    c.restore();
                }
                for (int k = 0; k < 40; k++) {
                    boolean side = k % 2 == 0;
                    float x = side ? rr(r, -20, 110) : w - rr(r, -20, 110), y = rr(r, 20, h), a = side ? rr(r, -40, 40) : 180 + rr(r, -40, 40), q = rr(r, 46, 88);
                    int col = k % 3 == 0 ? 0xFF3FB46A : k % 3 == 1 ? 0xFF2A8F5A : 0xFF57C46F;
                    c.save();
                    c.rotate(a, x, y);
                    oval(c, x + q * 0.5f, y, q * 0.62f, q * 0.22f, edge(col));
                    oval(c, x + q * 0.5f, y, q * 0.57f, q * 0.18f, col);
                    oval(c, x + q * 0.5f, y - q * 0.05f, q * 0.5f, q * 0.1f, light(col, 0.14f));
                    for (int v = 1; v < 7; v++) for (int e = -1; e <= 1; e += 2) line(c, x + q * v * 0.13f, y, x + q * (v * 0.13f + 0.11f), y + e * q * 0.13f * sin(v * 0.45f), 1.6f, e < 0 ? light(col, 0.3f) : shade(col, 0.25f));
                    line(c, x, y, x + q, y, 3, light(col, 0.4f));
                    c.restore();
                }
                break;
            case LAB:
                bg(c, w, h, 0xFF4C5C8C, 0xFF252C52);
                for (float y = 30; y < h; y += 90) for (float x = 0; x < w; x += 120) {
                    gbox(c, x + 3, y - 27, x + 117, y + 57, 8, 0xFF53659A, 0xFF3C4A78);
                    line(c, x + 12, y - 24, x + 108, y - 24, 2, 0x55C8DCFF);
                    line(c, x + 12, y + 54, x + 108, y + 54, 2.4f, 0x66101838);
                    for (int s = 0; s < 4; s++) {
                        float sx = x + (s % 2 == 0 ? 14 : 106), sy = y + (s < 2 ? -17 : 47);
                        circ(c, sx, sy + 1, 4, 0x88101838);
                        circ(c, sx, sy, 3.4f, 0xFF8FA2D8);
                        line(c, sx - 2, sy - 1.4f, sx + 2, sy + 1.4f, 1.2f, 0xFF3A4878);
                    }
                    int kind = r.nextInt(6);
                    if (kind == 0) for (int v = 0; v < 5; v++) line(c, x + 36, y - 5 + v * 9, x + 84, y - 5 + v * 9, 4, 0xFF28325A);
                    else if (kind == 1) for (int v = 0; v < 3; v++) {
                        glow(c, x + 42 + v * 18, y + 14, 15, v == 1 ? 0x887CFFB0 : 0x88FF7F8F);
                        dot(c, x + 42 + v * 18, y + 14, 5, v == 1 ? 0xFF7CFFB0 : 0xFFFF7F8F);
                    }
                }
                Grain.lay(c, Grain.METAL, 0, 0, w, h, 0, 700, 0x88101838, 0x66C8DCFF);
                Grain.rub(c, Grain.CLOUDS, 0, 0, w, h, 0, 2, 2, 0, 0x26101838);
                Grain.rub(c, Grain.VEINS, 0, 0, w, h, 0, 1.2f, 0.7f, 30, 0x14FFFFFF);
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
                line(c, wx, wy, wx - 70, wy + 210, 9, 0xFF9AA8D0);
                line(c, wx, wy, wx + 70, wy + 210, 9, 0xFFC8D4F0);
                hills(c, w, h - 190, 120, 0xFFA8DDB0, seed + 5);
                hills(c, w, h - 150, 110, 0xFF8FD87A, seed);
                // pennants from side to side
                for (int k = 0; k < 40; k++) {
                    float x = k * w / 39, y = 26 + sin(k * 0.8) * 7;
                    line(c, x, y, x + w / 39, 26 + sin((k + 1) * 0.8) * 7, 2.4f, 0xFF7A6A9A);
                    poly(c, new int[]{0xFFFF6B7E, 0xFFFFD23F, 0xFF5FC8FF, 0xFF7FE08A}[k % 4], x - 9, y, x + 9, y + 1, x, y + 21);
                }
                for (int k = 0; k < 3; k++) {
                    float x = w * (0.52f + k * 0.18f), y = h - 130;
                    for (int q = 0; q < 6; q++) gbox(c, x - 78 + q * 26, y - 60, x - 52 + q * 26, y + 60, 0, q % 2 == 0 ? 0xFFFF7F8F : 0xFFFFF6EC, q % 2 == 0 ? 0xFFC93A52 : 0xFFDCCFC4);
                    float[] p = {x - 92, y - 56, x, y - 128, x + 92, y - 56};
                    opoly(c, 0xFFFFC93C, 7, p, 3);
                    gpoly(c, 0xFFFFE38A, 0xFFF0A51E, p, 3);
                    for (int q = -2; q <= 2; q++) line(c, x, y - 126, x + q * 32, y - 57, 2, 0x66B0701E);
                    for (int q = 0; q < 6; q++) circ(c, x - 65 + q * 26, y - 55, 12, q % 2 == 0 ? 0xFFFF7F8F : 0xFFFFF6EC);
                    glow(c, x, y + 4, 70, 0x44FFE9A0);
                    line(c, x, y - 128, x, y - 146, 3, 0xFF7A5A3A);
                    poly(c, 0xFFFF5F7A, x, y - 146, x + 22, y - 139, x, y - 132);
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
                Grain.lay(c, Grain.GRASS, l, t, r0, b, 0, 420, 0x88205A14, 0x66FAFFB0);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 2, alpha(shade(base, 0.5f), 0.3f));
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0, 1.1f, 1.1f, 50, 0x26FFFFA0);
                grass(c, l + 10, t + 14, r0 - 10, b - 6, 90, base, r);
                for (int k = 0; k < many(46); k++) {
                    // clover
                    float x = rr(r, l + 20, r0 - 20), y = rr(r, t + 26, b - 12);
                    for (int e = 0; e < 3; e++) circ(c, x + cos(e * 2.09 - 1.57) * 3, y + sin(e * 2.09 - 1.57) * 3, 2.6f, shade(base, 0.24f));
                }
                for (int k = 0; k < 16; k++) flower(c, rr(r, l + 20, r0 - 20), rr(r, t + 26, b - 10), 0.8f, k % 2 == 0 ? 0xFFFFFFFF : 0xFFFFE08A);
                break;
            case ICE:
                for (int k = 0; k < 16; k++) glow(c, rr(r, l, r0), rr(r, t, b), rr(r, 60, 150), k % 2 == 0 ? 0x44FFFFFF : 0x223A8FD0);
                for (int k = 0; k < 24; k++) {
                    float x = rr(r, l, r0), y = rr(r, t, b), z = rr(r, 20, 70);
                    line(c, x, y, x + z, y - z * 0.5f, 3, 0x66FFFFFF);
                    if (k % 3 == 0) line(c, x + z * 0.4f, y - z * 0.2f, x + z * 0.6f, y + z * 0.1f, 2.5f, 0x448FC4E8);
                }
                frost(c, l, t, r0, b, r);
                break;
            case SAND:
                dunes(c, l, t, r0, b, base, r);
                pebbles(c, l + 12, t + 12, r0 - 12, b - 12, many(34), 0xFFCFA878, r);
                break;
            case WOOD:
                for (float y = t; y < b; y += 54) {
                    gbox(c, l, y + 1, r0, y + 52, 0, light(base, rr(r, 0.02f, 0.16f)), shade(base, rr(r, 0.02f, 0.1f)));
                    rect(c, l, y + 52, r0, y + 55, 0x55502A10);
                    planks(c, l, y + 1, r0, y + 52, r);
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
                    line(c, x + 9, y + 6, x + z - 12, y + 6, 2, 0x66FFFFFF);
                    line(c, x + 6, y + 9, x + 6, y + z - 12, 2, 0x44FFFFFF);
                    line(c, x + 9, y + z - 5, x + z - 9, y + z - 5, 2.4f, 0x33100828);
                    if (kind == STONE && r.nextInt(5) == 0) {
                        float px = x + rr(r, 14, z - 20), py = y + 4;
                        for (int e = 0; e < 4; e++) {
                            float qx = px + rr(r, -9, 9), qy = py + z / 5;
                            line(c, px, py, qx, qy, 1.8f, 0x66201838);
                            line(c, px + 1.4f, py, qx + 1.4f, qy, 1, 0x44FFFFFF);
                            px = qx;
                            py = qy;
                        }
                    }
                    if (kind == STONE && r.nextInt(6) == 0) for (int e = 0; e < 7; e++) oval(c, x + rr(r, 0, 26), y + z - rr(r, 0, 9), rr(r, 3, 6), 2.6f, e % 2 == 0 ? 0xAA6F9F5A : 0xAA4F7F4A);
                }
                Grain.lay(c, Grain.STONE, l, t, r0, b, 0, 420, kind == STONE ? 0x44201838 : 0x1E201838, kind == STONE ? 0x44FFFFFF : 0x33FFFFFF);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 1.1f, 0x2E201838);
                Grain.rub(c, Grain.DUST, l, t, r0, b, 0.9f, kind == STONE ? 0x22201838 : 0x0A201838);
                break;
            case CARPET:
                oval(c, l + w / 2, t + q / 2, w * 0.45f, q * 0.44f, shade(base, 0.16f));
                oval(c, l + w / 2, t + q / 2, w * 0.41f, q * 0.39f, light(base, 0.1f));
                oval(c, l + w / 2, t + q / 2, w * 0.25f, q * 0.22f, shade(base, 0.12f));
                for (int k = 0; k < 28; k++) star(c, l + w / 2 + (float) Math.cos(k * 0.2244f) * w * 0.33f, t + q / 2 + (float) Math.sin(k * 0.2244f) * q * 0.31f, 9, k, k % 2 == 0 ? 0xFFFFD98A : 0xFFFFB3D1);
                // embroidery, then the weave over everything
                for (int k = 0; k < 90; k++) {
                    double a = k * 0.0698;
                    circ(c, l + w / 2 + cos(a) * w * 0.43f, t + q / 2 + sin(a) * q * 0.415f, 2.6f, k % 2 == 0 ? 0xFFFFE3A0 : light(base, 0.4f));
                    if (k % 5 == 0) bloom(c, l + w / 2 + cos(a) * w * 0.21f, t + q / 2 + sin(a) * q * 0.175f, 1.5f, k % 10 == 0 ? 0xFFFFC0DC : 0xFFFFE3A0);
                }
                for (float y = t; y < b; y += 5) line(c, l, y, r0, y, 1, 0x1C2A1038);
                for (float x = l; x < r0; x += 5) line(c, x, t, x, b, 1, 0x14FFFFFF);
                Grain.lay(c, Grain.CARPET, l, t, r0, b, 0, 300, 0x882A1038, 0x55FFFFFF);
                for (float y = t + 12; y < b - 12; y += 9) for (int e = 0; e < 2; e++) line(c, e == 0 ? l + 3 : r0 - 3, y, e == 0 ? l + 17 : r0 - 17, y, 3, 0xAAFFF0D8);
                break;
            case SNOWY:
                for (int k = 0; k < 30; k++) glow(c, rr(r, l, r0), rr(r, t, b), rr(r, 40, 120), k % 2 == 0 ? 0x66FFFFFF : 0x28A0C4F0);
                Grain.lay(c, Grain.SNOW, l, t, r0, b, 0, 480, 0x666A9CD8, 0xAAFFFFFF);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0, 2.8f, 1.5f, 8, 0x4A9CC8F6);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0, 1.1f, 0.6f, 14, 0x99FFFFFF);
                for (int k = 0; k < 24; k++) {
                    float x = rr(r, l, r0), y = rr(r, t, b), g = rr(r, 12, 30);
                    arc(c, x, y + 2.5f, g, 205, 120, 4, 0x55A0C0E8);
                    arc(c, x, y, g, 205, 120, 3, 0xBBFFFFFF);
                }
                // somebody small was here before
                for (int k = 0; k < 3; k++) {
                    float x = rr(r, l + 60, r0 - 160), y = rr(r, t + 60, b - 60), a = rr(r, -0.5f, 0.5f);
                    for (int e = 0; e < 7; e++) {
                        float px = x + cos(a) * e * 18 - sin(a) * (e % 2 * 9), py = y + sin(a) * e * 18 + cos(a) * (e % 2 * 9);
                        oval(c, px, py + 1, 4.4f, 3.2f, 0x66FFFFFF);
                        oval(c, px, py, 4, 2.8f, 0x5588A8D8);
                    }
                }
                sparkle(c, l, t, r0, b, many(120), r);
                break;
            case METAL:
                for (float y = t; y < b; y += 82) for (float x = l; x < r0; x += 82) {
                    gbox(c, x + 2, y + 2, x + 80, y + 80, 6, light(base, rr(r, 0.05f, 0.2f)), shade(base, 0.1f));
                    line(c, x + 8, y + 4, x + 74, y + 4, 2, 0x55FFFFFF);
                    line(c, x + 8, y + 78, x + 74, y + 78, 2.4f, 0x44101830);
                    for (int s = 0; s < 4; s++) {
                        float sx = x + (s % 2 == 0 ? 11 : 71), sy = y + (s < 2 ? 11 : 71);
                        circ(c, sx, sy + 1, 4, 0x66101830);
                        circ(c, sx, sy, 3.2f, 0xFFC8D2EC);
                    }
                    if (r.nextInt(3) == 0) for (int e = 0; e < 16; e++) line(c, x + 22 + e % 4 * 12 + e / 4 % 2 * 5, y + 26 + e / 4 * 10, x + 28 + e % 4 * 12 + e / 4 % 2 * 5, y + 22 + e / 4 * 10, 2.6f, 0x44FFFFFF);
                }
                Grain.lay(c, Grain.METAL, l, t, r0, b, 0, 700, 0x88101838, 0x77E8F0FF);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0, 2, 2, 0, 0x26101830);
                Grain.rub(c, Grain.VEINS, l, t, r0, b, 0, 1.3f, 0.6f, 30, 0x1EFFFFFF);
                break;
            case DIRT:
                Grain.lay(c, Grain.DIRT, l, t, r0, b, 0, 380, 0xBB401C08, 0x88FFE0B0);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 1.3f, 0x55502A10);
                Grain.rub(c, Grain.VEINS, l, t, r0, b, 1, 0x55401C08);
                pebbles(c, l + 8, t + 8, r0 - 8, b - 8, many(60), 0xFFB09070, r);
                for (int k = 0; k < 120; k++) circ(c, rr(r, l, r0), rr(r, t, b), rr(r, 2, 6), k % 2 == 0 ? 0x44603818 : 0x44FFE0B0);
                break;
            case FELT:
                for (int k = 0; k < 14; k++) glow(c, rr(r, l, r0), rr(r, t, b), rr(r, 90, 190), k % 2 == 0 ? 0x2AFFFFFF : 0x22001810);
                Grain.rub(c, Grain.DUST, l, t, r0, b, 1, 0x44083828);
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 0.8f, 0x22FFFFFF);
                break;
            default: // NEON
                for (float x = l; x < r0; x += 62) line(c, x, t, x, b, 2, 0x337F6BFF);
                for (float y = t; y < b; y += 62) line(c, l, y, r0, y, 2, 0x337F6BFF);
                for (float x = l; x < r0; x += 62) for (float y = t; y < b; y += 62) if (r.nextInt(5) == 0) {
                    gbox(c, x + 3, y + 3, x + 59, y + 59, 5, 0x33B08FFF, 0x0A7F6BFF);
                    glow(c, x, y, 13, 0x88B8A8FF);
                }
                Grain.rub(c, Grain.CLOUDS, l, t, r0, b, 2, 0x338A5FFF);
        }
        // light falls in from the upper left, the far edge is in shade
        glow(c, l + w * 0.22f, t + q * 0.14f, w * 0.42f, 0x44FFFFFF);
        if (kind != NEON) {
            glow(c, r0 - w * 0.06f, b + q * 0.05f, w * 0.4f, 0x3A140A34);
            // the raised rim throws a narrow shade
            gbox(c, l, t, r0, t + 20, 0, 0x33140A34, 0x00140A34);
        }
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
                    if (theme == SEA) {
                        // glints that wander over the waves
                        float g = Math.max(0, (float) Math.sin(t * 2.2f));
                        line(c, x - 9 * g, y, x + 9 * g, y, 2.4f * g, 0xCCFFFFFF);
                    }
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
                    } else {
                        if (theme != MEADOW) glow(c, lx, ly, 11 + 3 * (float) Math.sin(t * 3), 0x99F4FF8A);
                        circ(c, lx, ly, 2.2f, theme == MEADOW ? 0x99FFFFFF : 0xFFFFF9C0);
                    }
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
