package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

import com.elbowroom.game.*;

/** Kart racing in three dimensions: the road is a big picture that is projected onto the ground, line by line. */
public class NeonGp extends BigGame {
    static final int K = 8, S = 420, LAPS = 3, TS = 1024;
    static final float WORLD = 4096, HALF = 155;
    static final float[][] ROUTE = {
            {900, 700, 1700, 560, 2500, 640, 3300, 900, 3420, 1650, 2700, 1900, 2250, 2350, 2900, 2750, 3450, 3200, 2700, 3560, 1750, 3440, 1500, 2700, 1150, 2150, 640, 1550},
            {700, 1000, 1400, 620, 2050, 1080, 2700, 640, 3400, 1100, 3350, 1900, 2700, 2200, 3300, 2800, 2900, 3500, 2050, 3250, 1650, 2550, 1150, 3150, 640, 2600, 900, 1800},
            {820, 820, 1650, 700, 2150, 1250, 1700, 1800, 2300, 2150, 3000, 1650, 3050, 900, 3560, 1300, 3500, 2300, 2950, 2850, 3200, 3450, 2300, 3560, 1500, 3100, 750, 3350, 600, 2300, 1050, 1600},
            {1000, 1000, 2048, 640, 3100, 1000, 3460, 2048, 3100, 3100, 2300, 3000, 2048, 2350, 1500, 2100, 1300, 2700, 1650, 3420, 800, 3300, 600, 2048},
            {760, 900, 1500, 700, 2200, 900, 2500, 1500, 3100, 1200, 3500, 700, 3560, 1700, 3100, 2300, 3500, 3000, 2900, 3520, 2100, 3300, 1900, 2600, 1300, 2400, 1000, 3100, 560, 2500, 900, 1700},
            {620, 1400, 1200, 700, 2100, 640, 3000, 700, 3540, 1300, 3400, 2100, 2600, 1900, 2000, 1500, 1500, 2000, 2100, 2600, 3000, 2700, 3400, 3300, 2500, 3560, 1500, 3450, 700, 2900, 560, 2100},
            {1100, 700, 1800, 950, 2300, 560, 3100, 700, 3540, 1400, 3050, 1900, 3500, 2500, 3300, 3300, 2500, 3500, 2200, 2900, 1700, 2500, 1500, 3200, 900, 3500, 540, 2800, 950, 2200, 560, 1400},
            {900, 1100, 1700, 640, 2700, 800, 3500, 700, 3480, 1700, 2700, 2048, 3480, 2500, 3300, 3480, 2300, 3300, 1700, 3560, 900, 3300, 640, 2500, 1300, 1900}};
    static final int[] FOG = {0xFF2A1458, 0xFFCFE6FA, 0xFF5A1F1A, 0xFF8FD0FF, 0xFFB8E0B0, 0xFFF0C890, 0xFFFFC8E4, 0xFF2A2C4A}, SKY = {0xFF0C0626, 0xFF5FA8EA, 0xFF1A0A18, 0xFF2F7FE0, 0xFF4FA0B8, 0xFFD88A4A, 0xFFB87AE8, 0xFF05060F};
    static final int NITRO = 0, ROCKET = 1, OIL = 2, GUARD = 3, PULSE = 4, TRIPLE = 5, STAR = 6, GOOSE = 7;
    static final String[] ITEM = {"NITRO", "ROCKET", "OIL", "SHIELD", "PULSE", "TRIPLE NITRO"};
    static final int[] PRIZE = {10, 8, 6, 5, 4, 3, 2, 1};

    int track, race;
    final float[] tx = new float[S + 1], ty = new float[S + 1], nx = new float[S + 1], ny = new float[S + 1];
    final float[] x = new float[K], y = new float[K], z = new float[K], vz = new float[K], a0 = new float[K], va = new float[K], v = new float[K], boost = new float[K], spin = new float[K], guard = new float[K], slow = new float[K],
            charge = new float[K], steer = new float[K], fallen = new float[K], when = new float[K], lean = new float[K], use = new float[K], line0 = new float[K], ox = new float[K], oy = new float[K], itemSpin = new float[K];
    final int[] at = new int[K], lap = new int[K], item = new int[K], many = new int[K], place = new int[K], drift = new int[K], pts = new int[K];
    final boolean[] home = new boolean[K];
    final Look[] look = new Look[K];
    int homeCount;
    float raceT, ending = -1, table0 = -1, late;

    /** Boxes along the road: step, side, seconds until it is back. */
    static final int BOX = 18, PAD = 8;
    final int[] boxAt = new int[BOX];
    final float[] boxSide = new float[BOX], boxGone = new float[BOX];
    final int[] padAt = new int[PAD];
    final float[] padSide = new float[PAD];
    final int[] rampAt = {-1, -1};
    /** Rockets and oil: 0 none. */
    static final int M = 14;
    final int[] mk = new int[M], mo = new int[M], mt = new int[M];
    final float[] mx = new float[M], my = new float[M], ma = new float[M], ml = new float[M];

    static final int D = 70;
    final float[] dx = new float[D], dy = new float[D];
    final int[] dk = new int[D];

    public NeonGp() {
        split = true;
        labelA = "ITEM";
        labelB = "DRIFT";
    }

    protected void init() {
        for (int i = 0; i < K; i++) {
            look[i] = i < n ? Look.of[i] : Look.random(rnd, Look.HATS, Look.EXTRAS);
            if (i >= n) look[i].color = (i * 2 + 3) % Look.PAINT.length;
        }
        track = cup() ? level == 4 ? 0 : 4 : level > 4 ? level - 1 : level;
        start();
    }

    /** Four tracks in a row, points for every race. */
    boolean cup() {
        return level == 4 || level == 9;
    }

    /** The three speeds of the menu. */
    float haste() {
        return stage == 0 ? 1 : stage == 1 ? 1.13f : 1.28f;
    }

    void start() {
        float[] r = ROUTE[track];
        int m = r.length / 2;
        for (int k = 0; k <= S; k++) {
            float q = (float) (k % S) / S * m;
            int b0 = (int) q, a1 = (b0 + m - 1) % m, c1 = (b0 + 1) % m, d1 = (b0 + 2) % m;
            float f = q - b0;
            tx[k] = spline(r[a1 * 2], r[b0 * 2], r[c1 * 2], r[d1 * 2], f);
            ty[k] = spline(r[a1 * 2 + 1], r[b0 * 2 + 1], r[c1 * 2 + 1], r[d1 * 2 + 1], f);
        }
        for (int k = 0; k <= S; k++) {
            int p = (k + S - 1) % S, q = (k + 1) % S;
            float ex = tx[q] - tx[p], ey = ty[q] - ty[p], l = Math.max(0.01f, dist(0, 0, ex, ey));
            nx[k] = -ey / l;
            ny[k] = ex / l;
        }
        for (int i = 0; i < K; i++) {
            // the grid: robots in front, people behind them
            int slot = i < n ? K - 1 - i : i - n, k = (S - 5 - slot * 3 + S) % S;
            float side = (slot % 2 == 0 ? -0.42f : 0.42f) * HALF;
            x[i] = tx[k] + nx[k] * side;
            y[i] = ty[k] + ny[k] * side;
            a0[i] = va[i] = ang(ny[k], -nx[k]);
            at[i] = k;
            lap[i] = 0;
            v[i] = z[i] = vz[i] = boost[i] = spin[i] = guard[i] = slow[i] = charge[i] = steer[i] = fallen[i] = lean[i] = 0;
            item[i] = -1;
            drift[i] = 0;
            home[i] = false;
            line0[i] = rr(-0.5f, 0.5f);
            use[i] = 2;
            place[i] = slot;
        }
        homeCount = 0;
        late = 30;
        raceT = 0;
        ending = -1;
        for (int k = 0; k < BOX; k++) {
            boxAt[k] = (k / 3 * S / 6 + 34) % S;
            boxSide[k] = (k % 3 - 1) * 0.55f;
            boxGone[k] = 0;
        }
        java.util.Random q = new java.util.Random(track * 31 + 5);
        for (int k = 0; k < PAD; k++) {
            padAt[k] = (k * S / PAD + 14 + q.nextInt(18)) % S;
            padSide[k] = (q.nextInt(3) - 1) * 0.5f;
        }
        rampAt[0] = track == 1 ? -1 : 120 + track * 23;
        rampAt[1] = track == 1 ? -1 : 300 + track * 17;
        for (int k = 0; k < M; k++) mk[k] = 0;
        for (int k = 0; k < D; k++) {
            for (int tries = 0; tries < 30; tries++) {
                int p = q.nextInt(S);
                float side = (q.nextBoolean() ? 1 : -1) * (HALF + 90 + q.nextFloat() * 330);
                dx[k] = tx[p] + nx[p] * side;
                dy[k] = ty[p] + ny[p] * side;
                boolean free = true;
                for (int s = 0; s < S; s += 4) free &= dist(dx[k], dy[k], tx[s], ty[s]) > HALF + 78;
                if (free) break;
            }
            dk[k] = q.nextInt(3);
        }
        for (int k = 0; k < 4; k++) camA[k] = Float.NaN;
        paintMap(track);
    }

    static float spline(float a, float b, float c, float d, float t) {
        return 0.5f * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
    }

    // ---------------------------------------------------------------- the ground picture

    private int[] map;

    private void paintMap(int k) {
        map = Terrain.map;
        if (map != null && Terrain.holds("neon" + k)) return;
        Bitmap b = Bitmap.createBitmap(TS, TS, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float s = TS / WORLD, keep = res;
        res = s;
        c.scale(s, s);
        java.util.Random r = new java.util.Random(k + 3);
        int[] base = {0xFF150A34, 0xFFEAF3FC, 0xFF3A1A1E, 0xFFBFE4FF, 0xFF4F9A48, 0xFFE8B870, 0xFFFFD0E6, 0xFF8A8EA4};
        rect(c, 0, 0, WORLD, WORLD, base[k]);
        if (k != 0) Scene.skin(c, k == 1 || k == 3 ? Scene.SNOWY : k == 4 ? Scene.GRASS : k == 5 ? Scene.SAND : Scene.STONE, 0, 0, WORLD, WORLD, 0, 5);
        if (k == 0) {
            for (int q = 0; q <= 32; q++) {
                line(c, q * 128, 0, q * 128, WORLD, 9, q % 4 == 0 ? 0xFFB02AE0 : 0xFF3F2288);
                line(c, 0, q * 128, WORLD, q * 128, 9, q % 4 == 0 ? 0xFF2AA0E0 : 0xFF3F2288);
            }
        } else if (k == 1) {
            for (int q = 0; q < 260; q++) glow(c, r.nextFloat() * WORLD, r.nextFloat() * WORLD, 60 + r.nextFloat() * 160, q % 2 == 0 ? 0x55A8CCEA : 0x88FFFFFF);
        } else if (k == 2) {
            for (int q = 0; q < 150; q++) {
                float x0 = r.nextFloat() * WORLD, y0 = r.nextFloat() * WORLD, z0 = 40 + r.nextFloat() * 150;
                oval(c, x0, y0, z0 * 1.2f, z0, 0xFFB8300E);
                oval(c, x0, y0, z0, z0 * 0.8f, 0xFFFF7A1E);
                oval(c, x0 - z0 * 0.2f, y0, z0 * 0.5f, z0 * 0.36f, 0xFFFFD23F);
            }
        } else if (k == 3) for (int q = 0; q < 200; q++) glow(c, r.nextFloat() * WORLD, r.nextFloat() * WORLD, 90 + r.nextFloat() * 240, 0xAAFFFFFF);
        else if (k == 4) {
            for (int q = 0; q < 900; q++) circ(c, r.nextFloat() * WORLD, r.nextFloat() * WORLD, 12 + r.nextFloat() * 34, q % 3 == 0 ? 0xFF3F8A40 : q % 3 == 1 ? 0xFF62B054 : 0xFF459048);
            // a river winds through the jungle
            for (int pass = 0; pass < 2; pass++) for (int q = 0; q < 60; q++) line(c, q * WORLD / 60, 2048 + sin(q * 0.42f) * 330, (q + 1) * WORLD / 60, 2048 + sin((q + 1) * 0.42f) * 330, pass == 0 ? 330 : 270, pass == 0 ? 0xFFD8C88A : 0xFF3FA8D8);
        } else if (k == 5) {
            for (int q = 0; q < 260; q++) {
                float x0 = r.nextFloat() * WORLD, y0 = r.nextFloat() * WORLD;
                for (int e = 0; e < 4; e++) line(c, x0, y0 + e * 26, x0 + 150, y0 + e * 26 + 18, 9, 0x55B07838);
            }
            for (int q = 0; q < 60; q++) glow(c, r.nextFloat() * WORLD, r.nextFloat() * WORLD, 200, 0x55FFE0A0);
        } else if (k == 6) {
            for (int q = 0; q < 700; q++) {
                int[] sweet = {0xFFFF8AC0, 0xFFFFE27A, 0xFF8FE8D8, 0xFFB98CFF, WHITE};
                float x0 = r.nextFloat() * WORLD, y0 = r.nextFloat() * WORLD, g = r.nextFloat() * 6;
                line(c, x0, y0, x0 + cos(g) * 40, y0 + sin(g) * 40, 13, sweet[q % 5]);
            }
        } else for (int q = 0; q < 220; q++) {
            float x0 = r.nextFloat() * WORLD, y0 = r.nextFloat() * WORLD, z0 = 20 + r.nextFloat() * 110;
            circ(c, x0, y0, z0, 0xFF7A7E94);
            circ(c, x0 + z0 * 0.1f, y0 + z0 * 0.1f, z0 * 0.8f, 0xFF6A6E84);
            arc(c, x0, y0, z0, 190, 130, 8, 0xFFB0B4C8);
        }
        int[] rim = {0xFF2AF0FF, 0xFFE8344F, 0xFFFFB02E, 0xFFFFFFFF, 0xFFF0E0A8, 0xFFD8483A, 0xFFFF4F9A, 0xFF5FE0FF}, rim2 = {0xFFFF3FC0, 0xFFFFFFFF, 0xFF4A1A14, 0xFF7A5CFF, 0xFF8A5A34, 0xFFFFF4E0, 0xFFFFFFFF, 0xFF3A4068},
                road = {0xFF2C2450, 0xFFA9BCD6, 0xFF6A5458, 0xFFD8A8F0, 0xFF9A7A52, 0xFF7A6A64, 0xFF8A5A48, 0xFF4A5070}, road2 = {0xFF342B5E, 0xFFB4C6DE, 0xFF745E62, 0xFFE2B8F6, 0xFFA4845A, 0xFF84746C, 0xFF966452, 0xFF545A7C};
        stripe(c, HALF * 2 + 74, alpha(0xFF100820, 0.5f), 0, 1);
        for (int q = 0; q < S; q += 4) for (int z0 = 0; z0 < 4; z0++) line(c, tx[q + z0], ty[q + z0], tx[q + z0 + 1], ty[q + z0 + 1], HALF * 2 + 42, q / 4 % 2 == 0 ? rim[k] : rim2[k]);
        stripe(c, HALF * 2, road[k], 0, 1);
        for (int q = 0; q < S; q += 12) for (int z0 = 0; z0 < 6; z0++) line(c, tx[q + z0], ty[q + z0], tx[q + z0 + 1], ty[q + z0 + 1], HALF * 1.9f, road2[k]);
        for (int q = 0; q < S; q++) if (q % 6 < 3) line(c, tx[q], ty[q], tx[q + 1], ty[q + 1], 10, k == 0 ? 0xFF7A5CFF : 0xAAFFFFFF);
        // start line, arrows that speed you up, ramps
        for (int e = 0; e < 12; e++) for (int f = 0; f < 3; f++) {
            float o = (e - 5.5f) / 6 * HALF, x0 = tx[0] + nx[0] * o + ny[0] * (f - 1) * 26, y0 = ty[0] + ny[0] * o - nx[0] * (f - 1) * 26;
            circ(c, x0, y0, 15, (e + f) % 2 == 0 ? WHITE : 0xFF17112A);
        }
        for (int q = 0; q < PAD; q++) {
            int p = padAt[q];
            float x0 = tx[p] + nx[p] * padSide[q] * HALF, y0 = ty[p] + ny[p] * padSide[q] * HALF, h = ang(ny[p], -nx[p]);
            c.save();
            c.translate(x0, y0);
            c.rotate(h * 57.29578f);
            rect(c, -62, -42, 62, 42, 0xFF123A6A);
            for (int e = -1; e <= 1; e++) {
                line(c, -14 + e * 38, -30, 14 + e * 38, 0, 15, 0xFF4FE0FF);
                line(c, -14 + e * 38, 30, 14 + e * 38, 0, 15, 0xFF4FE0FF);
            }
            c.restore();
        }
        for (int q : rampAt) if (q >= 0) {
            c.save();
            c.translate(tx[q], ty[q]);
            c.rotate(ang(ny[q], -nx[q]) * 57.29578f);
            for (int e = 0; e < 4; e++) rect(c, -60 + e * 30, -HALF, -45 + e * 30, HALF, e == 3 ? 0xFFFFFFFF : 0xFFFFB02E);
            c.restore();
        }
        res = keep;
        map = Terrain.keep(b, "neon" + k);
    }

    private void stripe(Canvas c, float w, int col, int from, int step) {
        for (int q = from; q < S; q += step) line(c, tx[q], ty[q], tx[q + step], ty[q + step], w, col);
    }

    // ---------------------------------------------------------------- driving

    protected void pressA(int i, boolean dn) {
        if (dn) fireItem(i);
    }

    protected float ready(int i, int k) {
        return k == 0 ? item[i] >= 0 && itemSpin[i] <= 0 ? 1 : 0.001f : 1;
    }

    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) prize(c, itemSpin[i] > 0 ? (int) (t * 14) % 8 : item[i], x0, y0, s * 1.15f);
        else {
            arc(c, x0 - s * 0.2f, y0 + s * 0.5f, s * 1.1f, 250, 100, s * 0.28f, col);
            arrow(c, x0 + s * 0.85f, y0 - s * 0.05f, s * 0.42f, 0.7f, col);
        }
    }

    static void prize(Canvas c, int k, float x, float y, float s) {
        switch (k) {
            case NITRO:
            case TRIPLE:
                for (int q = 0; q < (k == TRIPLE ? 3 : 1); q++) {
                    float x0 = x + (k == TRIPLE ? (q - 1) * s * 0.62f : 0), z0 = k == TRIPLE ? 0.7f : 1;
                    obox(c, x0 - s * 0.3f * z0, y - s * 0.6f * z0, x0 + s * 0.3f * z0, y + s * 0.75f * z0, s * 0.2f, 0xFF2F9BFF);
                    poly(c, 0xFFFFD23F, x0 + s * 0.1f, y - s * 0.4f * z0, x0 - s * 0.2f, y + s * 0.14f, x0, y + s * 0.14f, x0 - s * 0.1f, y + s * 0.6f * z0, x0 + s * 0.2f, y, x0, y);
                }
                break;
            case ROCKET:
                obox(c, x - s * 0.25f, y - s * 0.5f, x + s * 0.25f, y + s * 0.6f, s * 0.2f, 0xFFE8EDF7);
                poly(c, 0xFFFF4B55, x - s * 0.3f, y - s * 0.42f, x, y - s * 0.95f, x + s * 0.3f, y - s * 0.42f);
                poly(c, 0xFFFF4B55, x - s * 0.25f, y + s * 0.3f, x - s * 0.6f, y + s * 0.75f, x - s * 0.2f, y + s * 0.6f);
                poly(c, 0xFFFF4B55, x + s * 0.25f, y + s * 0.3f, x + s * 0.6f, y + s * 0.75f, x + s * 0.2f, y + s * 0.6f);
                break;
            case OIL:
                oval(c, x, y + s * 0.2f, s * 0.8f, s * 0.42f, 0xFF120E1E);
                oval(c, x - s * 0.2f, y + s * 0.1f, s * 0.3f, s * 0.12f, 0x99B98CFF);
                break;
            case GUARD:
                circ(c, x, y, s * 0.75f, 0x885FD4FF);
                ring(c, x, y, s * 0.75f, s * 0.14f, 0xFF9FF0FF);
                break;
            case STAR: star(c, x, y, s * 0.95f, sin(time * 3) * 0.3f, GOLD); break;
            case GOOSE: goose(c, x - s * 0.1f, y + s * 0.3f, s * 0.6f, 1, true); break;
            case PULSE:
                for (int q = 0; q < 3; q++) ring(c, x, y, s * (0.25f + q * 0.26f), s * 0.12f, q % 2 == 0 ? 0xFFFFD23F : 0xFFFF7BF0);
                break;
            default:
        }
    }

    void fireItem(int i) {
        if (item[i] < 0 || itemSpin[i] > 0 || spin[i] > 0 || home[i] || fallen[i] > 0) return;
        int k = item[i];
        boolean me = i < n && human[i];
        switch (k) {
            case NITRO:
            case TRIPLE:
                boost[i] = 1.5f;
                if (me) snd(Sfx.POWER);
                if (k == TRIPLE && --many[i] > 0) return;
                break;
            case ROCKET:
                put(1, x[i] + cos(a0[i]) * 70, y[i] + sin(a0[i]) * 70, a0[i], i, 5);
                snd(Sfx.ROCKET);
                break;
            case OIL:
                put(2, x[i] - cos(a0[i]) * 80, y[i] - sin(a0[i]) * 80, 0, i, 40);
                if (me) snd(Sfx.SPLASH);
                break;
            case GUARD:
                guard[i] = 7;
                if (me) snd(Sfx.BUBBLE);
                break;
            case STAR:
                shine[i] = 5;
                if (me) snd(Sfx.POWER);
                break;
            case GOOSE:
                // it flies to whoever is in front
                put(3, x[i] + cos(a0[i]) * 70, y[i] + sin(a0[i]) * 70, a0[i], i, 14);
                snd(Sfx.HONK);
                break;
            default:
                snd(Sfx.EMP);
                for (int j = 0; j < K; j++) if (place[j] < place[i] && !home[j] && shine[j] <= 0) {
                    if (guard[j] > 0) guard[j] = 0;
                    else {
                        slow[j] = 2.6f;
                        charge[j] = 0;
                    }
                }
        }
        item[i] = -1;
    }

    void put(int kind, float x0, float y0, float h, int who, float life) {
        for (int k = 0; k < M; k++) if (mk[k] == 0) {
            mk[k] = kind;
            mx[k] = x0;
            my[k] = y0;
            ma[k] = h;
            mo[k] = who;
            ml[k] = life;
            mt[k] = at[who];
            return;
        }
    }

    /** Only used when a test plays a person's seat: the wheel and the pedals are then moved by the robot. */
    protected void bot(int i, float dt) {
        if (!human[i]) return;
        float keep = steer[i];
        int d0 = drift[i];
        drive(i, dt);
        stick(i, steer[i], 0);
        button(i, 1, drift[i] != 0);
        steer[i] = keep;
        drift[i] = d0;
    }

    /** Steers racer i like a robot would. */
    void drive(int i, float dt) {
        float skill = i < n ? sk[i] : 0.45f + i * 0.055f;
        int look0 = 5 + (int) (v[i] / 82), p = (at[i] + look0) % S;
        float side = line0[i] * 0.55f;
        // Keep clear of oil, go for boxes.
        for (int k = 0; k < M; k++) if (mk[k] == 2 && dist(mx[k], my[k], x[i], y[i]) < 420) side = side > 0 ? -0.6f : 0.6f;
        if (item[i] < 0) for (int k = 0; k < BOX; k++) if (boxGone[k] <= 0 && (boxAt[k] - at[i] + S) % S < 26) side = boxSide[(k / 3) * 3 + i % 3];
        float gx = tx[p] + nx[p] * side * HALF, gy = ty[p] + ny[p] * side * HALF, off = adiff(ang(gx - x[i], gy - y[i]), a0[i]);
        steer[i] += (clamp(off * 2.6f, -1, 1) - steer[i]) * Math.min(1, dt * 9);
        int q = (at[i] + 20) % S;
        float bend = Math.abs(adiff(ang(ny[q], -nx[q]), ang(ny[at[i]], -nx[at[i]])));
        easy[i] = bend > 0.9f ? 0.72f : bend > 0.6f ? 0.86f : 1;
        boolean want = bend > 0.55f && bend < 1.3f && skill > 0.4f && v[i] > 330 && Math.abs(off) > 0.12f;
        if (drift[i] == 0 && want && Math.abs(steer[i]) > 0.35f) drift[i] = steer[i] > 0 ? 1 : -1;
        else if (drift[i] != 0 && (bend < 0.3f || off * drift[i] < -0.1f)) letGo(i);
        use[i] -= dt;
        if (item[i] >= 0 && itemSpin[i] <= 0 && use[i] < 0) {
            use[i] = rr(1, 4);
            if (item[i] != ROCKET || place[i] > 0) fireItem(i);
            else item[i] = -1;
        }
    }

    final float[] easy = new float[K];

    void letGo(int i) {
        if (drift[i] != 0) {
            if (charge[i] > 1.5f) boost[i] = Math.max(boost[i], 1.25f);
            else if (charge[i] > 0.65f) boost[i] = Math.max(boost[i], 0.6f);
            if (charge[i] > 0.65f && i < n && human[i]) snd(Sfx.WHOOSH);
        }
        drift[i] = 0;
        charge[i] = 0;
    }

    void crash(int i) {
        if (shine[i] > 0) return;
        if (guard[i] > 0) {
            guard[i] = 0;
            if (i < n) snd(Sfx.METAL);
            return;
        }
        if (spin[i] > 0) return;
        spin[i] = 1.05f;
        v[i] *= 0.3f;
        boost[i] = 0;
        drift[i] = 0;
        charge[i] = 0;
        shake[Math.min(3, i)] = i < n ? 1 : shake[Math.min(3, i)];
        if (i < n) {
            snd(Sfx.CRASH);
            if (human[i] && !mute) Sfx.vibrate(60);
        }
    }

    final float[] shake = new float[4], shine = new float[K];

    protected void update(float dt) {
        clocks(dt);
        if (table0 >= 0) {
            table0 += dt;
            if (table0 > 5.5f) {
                table0 = -1;
                track = ++race + (level == 9 ? 4 : 0);
                start();
                snd(Sfx.GONG);
            }
            return;
        }
        raceT += dt;
        for (int i = 0; i < K; i++) {
            boolean me = i < n && human[i] && !home[i];
            if (me) {
                steer[i] += (clamp(sx[i] * 1.15f, -1, 1) - steer[i]) * Math.min(1, dt * 14);
                if (b[i] && drift[i] == 0 && Math.abs(steer[i]) > 0.3f && v[i] > 260 && z[i] <= 0) {
                    drift[i] = steer[i] > 0 ? 1 : -1;
                    snd(Sfx.DRIFT);
                }
                if (!b[i] && drift[i] != 0) letGo(i);
            } else drive(i, dt);
            move(i, dt);
        }
        for (int i = 0; i < 4; i++) shake[i] = Math.max(0, shake[i] - dt * 2.5f);
        for (int i = 0; i < K; i++) for (int j = 0; j < i; j++) {
            float ex = x[i] - x[j], ey = y[i] - y[j], d = dist(0, 0, ex, ey);
            if (d > 58 || d < 0.1f || Math.abs(z[i] - z[j]) > 40) continue;
            float o = (58 - d) / 2 / d;
            x[i] += ex * o;
            y[i] += ey * o;
            x[j] -= ex * o;
            y[j] -= ey * o;
            // A shielded or boosting kart shoves the other one away.
            if ((guard[i] > 0 || shine[i] > 0) && guard[j] <= 0 && shine[j] <= 0) crash(j);
            else if ((guard[j] > 0 || shine[j] > 0) && guard[i] <= 0 && shine[i] <= 0) crash(i);
            else if ((i < n || j < n) && chance(0.2f)) snd(Sfx.METAL);
        }
        things(dt);
        rank();
        boolean all = true;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) all &= home[i];
        // Latecomers get half a minute once the first rival is home.
        if (homeCount > 0) late -= dt;
        if (ending < 0 && (all || homeCount == K || late <= 0)) ending = 0;
        if (ending >= 0) {
            ending += dt;
            if (ending > 3) {
                for (int i = 0; i < K; i++) pts[i] += PRIZE[place[i]];
                for (int i = 0; i < n; i++) score[i] = cup() ? pts[i] : K - place[i];
                if (cup() && race < 3) table0 = 0;
                else {
                    int first = 0;
                    for (int i = 1; i < K; i++) if (pts[i] > pts[first]) first = i;
                    if (cup()) deed(first, Progress.CUPS, 1);
                    finish();
                }
            }
        }
    }

    void move(int i, float dt) {
        boost[i] -= dt;
        guard[i] -= dt;
        slow[i] -= dt;
        shine[i] -= dt;
        spin[i] -= dt;
        itemSpin[i] -= dt;
        if (fallen[i] > 0) {
            fallen[i] -= dt;
            z[i] -= 520 * dt;
            if (fallen[i] <= 0) {
                x[i] = tx[at[i]];
                y[i] = ty[at[i]];
                a0[i] = va[i] = ang(ny[at[i]], -nx[at[i]]);
                z[i] = 160;
                vz[i] = 0;
                v[i] = 60;
            }
            return;
        }
        // where on the road are we?
        int best = at[i];
        float bd = 1e9f;
        for (int k = -6; k <= 14; k++) {
            int p = (at[i] + k + S) % S;
            float d = dist(x[i], y[i], tx[p], ty[p]);
            if (d < bd) {
                bd = d;
                best = p;
            }
        }
        if (best < 40 && at[i] > S - 40) {
            lap[i]++;
            if (lap[i] > LAPS && !home[i]) {
                home[i] = true;
                when[i] = raceT;
                homeCount++;
                if (homeCount == 1) deed(i, Progress.RACES, 1);
                if (i < n) {
                    snd(homeCount == 1 ? Sfx.APPLAUSE : Sfx.WIN);
                    snd(Sfx.VOICE + i);
                }
            } else if (lap[i] == LAPS && i < n && human[i]) snd(Sfx.HURRY);
            else if (i < n && human[i] && lap[i] > 1) snd(Sfx.BELL);
        } else if (best > S - 40 && at[i] < 40) lap[i]--;
        at[i] = best;
        boolean off = bd > HALF + 20 && z[i] <= 0;
        if (off && track == 3) {
            fallen[i] = 1.1f;
            boost[i] = 0;
            letGo(i);
            if (i < n) snd(Sfx.WHISTLE);
            return;
        }
        float lead = 0;
        if (human[0] && i >= n || !human[Math.min(i, 3)]) {
            // Rivals wait a little for people and hurry when they are behind.
            float me = progress(i), him = progress(0);
            lead = clamp((him - me) / 260, -0.13f, 0.1f);
        }
        float skill = i < n ? human[i] ? 1 : 0.93f + sk[i] * 0.06f : 0.915f + i * 0.008f, top = 640 * haste() * skill * (1 + lead);
        if (!(i < n && human[i])) top *= easy[i];
        if (boost[i] > 0) top *= 1.42f;
        if (slow[i] > 0) top *= 0.55f;
        if (shine[i] > 0) top *= 1.2f;
        if (off && shine[i] <= 0) top *= boost[i] > 0 ? 0.8f : track == 2 ? 0.34f : track == 5 ? 0.4f : 0.46f;
        if (home[i]) top *= 0.62f;
        boolean brake = i < n && human[i] && !home[i] && sy[i] > 0.75f;
        if (brake) top = 60;
        if (spin[i] > 0) top = 40;
        v[i] += clamp(top - v[i], -dt * (brake || off ? 900 : 420), dt * (boost[i] > 0 ? 1500 : 330));
        float turn = 2.05f * steer[i] * clamp(v[i] / 260, 0, 1) * (0.8f + 0.2f * haste()) * (v[i] > 700 ? 0.86f : 1);
        if (drift[i] != 0) {
            // Inside a drift the stick only opens or closes the arc.
            turn = drift[i] * (1.3f + 0.95f * steer[i] * drift[i]);
            if (v[i] < 220) letGo(i);
            else charge[i] += dt * (0.75f + 0.5f * Math.abs(steer[i]));
            lean[i] += (drift[i] * 0.42f - lean[i]) * Math.min(1, dt * 7);
        } else lean[i] += (steer[i] * 0.13f - lean[i]) * Math.min(1, dt * 8);
        if (z[i] <= 0) a0[i] += turn * dt;
        float grip = (track == 1 ? 3.4f : 7.5f) * (drift[i] != 0 ? 0.62f : 1);
        va[i] += adiff(a0[i], va[i]) * Math.min(1, dt * grip);
        x[i] += cos(va[i]) * v[i] * dt;
        y[i] += sin(va[i]) * v[i] * dt;
        if (z[i] > 0 || vz[i] > 0) {
            vz[i] -= (track == 7 ? 420 : 900) * dt;
            z[i] += vz[i] * dt;
            if (z[i] <= 0) {
                z[i] = 0;
                vz[i] = 0;
                if (i < n && human[i]) snd(Sfx.LAND);
            }
        }
        // the outer fence
        float far = HALF + (track == 3 ? 900 : 470);
        if (bd > far) {
            x[i] += (tx[best] - x[i]) / bd * (bd - far);
            y[i] += (ty[best] - y[i]) / bd * (bd - far);
            v[i] *= 0.96f;
        }
        for (int k = 0; k < D; k++) if (z[i] < 60 && Math.abs(dx[k] - x[i]) < 44 && Math.abs(dy[k] - y[i]) < 44 && dist(dx[k], dy[k], x[i], y[i]) < 44) {
            float d = Math.max(1, dist(dx[k], dy[k], x[i], y[i]));
            x[i] = dx[k] + (x[i] - dx[k]) / d * 45;
            y[i] = dy[k] + (y[i] - dy[k]) / d * 45;
            if (v[i] > 200 && i < n) snd(Sfx.HIT);
            v[i] *= 0.4f;
        }
        for (int k = 0; k < PAD; k++) if (z[i] <= 0 && dist(x[i], y[i], tx[padAt[k]] + nx[padAt[k]] * padSide[k] * HALF, ty[padAt[k]] + ny[padAt[k]] * padSide[k] * HALF) < 62 && boost[i] < 0.5f) {
            boost[i] = 0.95f;
            if (i < n && human[i]) snd(Sfx.POWER);
        }
        for (int p : rampAt) if (p >= 0 && z[i] <= 0 && vz[i] <= 0 && Math.abs((at[i] - p + S + S / 2) % S - S / 2) <= 1 && bd < HALF && v[i] > 300) {
            vz[i] = 330;
            z[i] = 1;
            boost[i] = Math.max(boost[i], 0.4f);
            if (i < n && human[i]) snd(Sfx.JUMP);
        }
        if (item[i] < 0 && !home[i]) for (int k = 0; k < BOX; k++) {
            int p = boxAt[k];
            if (boxGone[k] > 0 || dist(x[i], y[i], tx[p] + nx[p] * boxSide[k] * HALF, ty[p] + ny[p] * boxSide[k] * HALF) > 58) continue;
            boxGone[k] = 5;
            // Those behind get the stronger things.
            float q = rnd.nextFloat() * (0.55f + place[i] * 0.09f);
            item[i] = q < 0.2f ? OIL : q < 0.36f ? GUARD : q < 0.6f ? NITRO : q < 0.8f ? ROCKET : q < 0.92f ? TRIPLE : q < 1.03f ? STAR : q < 1.12f ? GOOSE : PULSE;
            many[i] = 3;
            itemSpin[i] = 0.8f;
            use[i] = rr(1.2f, 4);
            if (i < n && human[i]) snd(Sfx.ROLL);
            break;
        }
    }

    float progress(int i) {
        return home[i] ? 1e6f - when[i] : lap[i] * S + at[i];
    }

    void rank() {
        for (int i = 0; i < K; i++) {
            place[i] = 0;
            for (int j = 0; j < K; j++) if (j != i && (progress(j) > progress(i) || progress(j) == progress(i) && j < i)) place[i]++;
        }
    }

    void things(float dt) {
        for (int k = 0; k < BOX; k++) boxGone[k] -= dt;
        for (int k = 0; k < M; k++) if (mk[k] > 0) {
            ml[k] -= dt;
            if (ml[k] <= 0) {
                mk[k] = 0;
                continue;
            }
            if (mk[k] == 3) {
                int j = -1;
                for (int q = 0; q < K; q++) if (!home[q] && (j < 0 || place[q] < place[j])) j = q;
                if (j < 0) {
                    mk[k] = 0;
                    continue;
                }
                for (int q = 0; q < 20; q++) {
                    int p = (mt[k] + 1) % S;
                    if (dist(mx[k], my[k], tx[p], ty[p]) < dist(mx[k], my[k], tx[mt[k]], ty[mt[k]])) mt[k] = p;
                }
                int p = (mt[k] + 8) % S;
                boolean close = dist(x[j], y[j], mx[k], my[k]) < 700;
                float to = close ? ang(x[j] - mx[k], y[j] - my[k]) : ang(tx[p] - mx[k], ty[p] - my[k]);
                ma[k] = turn(ma[k], to, dt * 7);
                mx[k] += cos(ma[k]) * 1350 * dt;
                my[k] += sin(ma[k]) * 1350 * dt;
                if (dist(x[j], y[j], mx[k], my[k]) < 60) {
                    guard[j] = 0;
                    crash(j);
                    if (j < n || mo[k] < n) {
                        snd(Sfx.HONK);
                        snd(Sfx.BOOM);
                    }
                    mk[k] = 0;
                }
                continue;
            }
            if (mk[k] == 1) {
                // It follows the road until it sees somebody in front.
                int goal = -1;
                float bd = 700;
                for (int j = 0; j < K; j++) if (j != mo[k] && place[j] < place[mo[k]] && !home[j]) {
                    float d = dist(x[j], y[j], mx[k], my[k]);
                    if (d < bd) {
                        bd = d;
                        goal = j;
                    }
                }
                for (int q = 0; q < 14; q++) {
                    int p = (mt[k] + 1) % S;
                    if (dist(mx[k], my[k], tx[p], ty[p]) < dist(mx[k], my[k], tx[mt[k]], ty[mt[k]])) mt[k] = p;
                }
                int p = (mt[k] + 7) % S;
                float to = goal >= 0 ? ang(x[goal] - mx[k], y[goal] - my[k]) : ang(tx[p] - mx[k], ty[p] - my[k]);
                ma[k] = turn(ma[k], to, dt * 5);
                mx[k] += cos(ma[k]) * 1150 * dt;
                my[k] += sin(ma[k]) * 1150 * dt;
            }
            for (int j = 0; j < K; j++) {
                if (j == mo[k] && (mk[k] == 1 || ml[k] > 39) || z[j] > 40 || fallen[j] > 0 || dist(x[j], y[j], mx[k], my[k]) > (mk[k] == 1 ? 54 : 46)) continue;
                crash(j);
                if (mk[k] == 1 && (j < n || mo[k] < n)) snd(Sfx.BOOM);
                mk[k] = 0;
                break;
            }
        }
    }

    // ---------------------------------------------------------------- the three-dimensional view

    private static final Bitmap[] FLOOR = new Bitmap[4];
    private static final int[][] PIX = new int[4][];
    private static final float RS = 2.5f, EYE = 122, BACK = 262;
    private final float[] camA = new float[4], camX = new float[4], camY = new float[4];
    private static Bitmap skyline;
    private static int skylineOf = -1;
    private static final Bitmap[] DECO = new Bitmap[24];
    private final float[] depth = new float[160];
    private final int[] what = new int[160];

    private void paintSkyline() {
        if (skylineOf == track && skyline != null) return;
        skylineOf = track;
        if (skyline == null) skyline = Bitmap.createBitmap(1024, 128, Bitmap.Config.ARGB_8888);
        skyline.eraseColor(0);
        Canvas c = new Canvas(skyline);
        java.util.Random r = new java.util.Random(track + 9);
        float keep = res;
        res = 1;
        if (track == 0) for (int pass = 0; pass < 2; pass++) for (float x0 = -10; x0 < 1034; ) {
            float w = 26 + r.nextFloat() * 40, h = (pass == 0 ? 66 : 34) + r.nextFloat() * (pass == 0 ? 56 : 34);
            rect(c, x0, 128 - h, x0 + w - 2, 128, pass == 0 ? 0xFF2A1560 : 0xFF180A3A);
            for (float yy = 134 - h; yy < 124; yy += 8) for (float xx = x0 + 4; xx < x0 + w - 7; xx += 8) if (r.nextInt(3) > 0) rect(c, xx, yy, xx + 4, yy + 4, r.nextInt(4) == 0 ? 0xFFFF5FD0 : r.nextInt(3) == 0 ? 0xFF5FE8FF : 0xFFFFD27A);
            x0 += w;
        }
        else if (track == 4) {
            Scene.hills(c, 1024, 96, 40, 0xFF6FB880, 4);
            for (int k = 0; k < 34; k++) Scene.palm(c, k * 31 + r.nextInt(14), 132, 0.42f + r.nextFloat() * 0.3f);
        } else if (track == 5) {
            for (int k = 0; k < 6; k++) {
                float x0 = 60 + k * 180 + r.nextInt(50), h = 50 + r.nextInt(50);
                poly(c, 0xFFD89A54, x0 - h * 1.1f, 128, x0, 128 - h, x0 + h * 1.1f, 128);
                poly(c, 0xFFB87A3C, x0, 128 - h, x0 + h * 1.1f, 128, x0 + h * 0.2f, 128);
            }
        } else if (track == 6) for (int k = 0; k < 18; k++) {
            float x0 = k * 58 + r.nextInt(20), h = 40 + r.nextInt(46);
            circ(c, x0, 128 - h * 0.3f, h * 0.62f, k % 3 == 0 ? 0xFFFF9BD0 : k % 3 == 1 ? 0xFFFFE8A0 : 0xFFA8F0E0);
            if (k % 2 == 0) dot(c, x0, 128 - h * 0.95f, 9, 0xFFFF4F6D);
        }
        else if (track == 7) {
            dot(c, 300, 52, 34, 0xFF4F9BE8);
            for (int k = 0; k < 5; k++) oval(c, 288 + k * 9, 44 + k * 7 % 20, 9, 4, 0xAA76D08A);
            Scene.peaks(c, 1024, 128, 46, 0xFF5A5E78, false, 8);
        } else if (track == 3) for (int k = 0; k < 26; k++) Scene.cloud(c, k * 42, 96 + r.nextInt(30), 0.5f + r.nextFloat() * 0.5f, 0xFFF4FAFF);
        else {
            Scene.peaks(c, 1024, 128, 92, track == 1 ? 0xFF8FB4E0 : 0xFF3A1622, track == 1, 5);
            if (track == 2) for (int k = 0; k < 5; k++) glow(c, 100 + k * 210, 40 + k * 13 % 30, 50, 0xCCFF6A1E);
        }
        res = keep;
    }

    /** Things beside the road, three per track, painted once. */
    private static Bitmap deco(int k) {
        if (DECO[k] != null) return DECO[k];
        DECO[k] = Bitmap.createBitmap(200, 300, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(DECO[k]);
        c.translate(100, 290);
        float keep = res;
        res = 1;
        switch (k) {
            case 0:
                for (int e = 0; e < 2; e++) obox(c, -10 + e * 60 - 30, -230, 10 + e * 60 - 30, 0, 4, 0xFF3A2A78);
                obox(c, -90, -270, 90, -170, 10, 0xFF1A0E40);
                frame(c, -80, -260, 80, -180, 8, 7, 0xFFFF3FC0);
                star(c, 0, -220, 30, 0, 0xFF5FE8FF);
                break;
            case 1:
                obox(c, -9, -250, 9, 0, 4, 0xFF2A2058);
                glow(c, 0, -250, 60, 0xEE5FE8FF);
                dot(c, 0, -250, 22, 0xFFBFF8FF);
                break;
            case 2:
                for (int e = 0; e < 5; e++) obox(c, -36 + e * 4, -50 - e * 46, 36 - e * 4, -8 - e * 46, 5, e % 2 == 0 ? 0xFFFF3FC0 : 0xFF6A4BFF);
                break;
            case 3:
            case 4: Scene.pine(c, 0, -14, 1.9f, 0xFF2F8F63, true); break;
            case 5: {
                float[] p = {-50, 0, -34, -120, 0, -190, 30, -110, 54, 0};
                opoly(c, 0xFF8FD8FF, 8, p, 5);
                gpoly(c, 0xFFF2FCFF, 0xFF6FB8EA, p, 5);
                break;
            }
            case 6: {
                float[] p = {-80, 0, -50, -110, -10, -150, 40, -100, 84, 0};
                opoly(c, 0xFF4A2A2E, 9, p, 5);
                gpoly(c, 0xFF7A4A48, 0xFF2A1418, p, 5);
                line(c, -20, -130, 4, -40, 8, 0xFFFF7A1E);
                line(c, 4, -40, 30, -10, 8, 0xFFFF7A1E);
                break;
            }
            case 7:
                obox(c, -8, -120, 8, 0, 4, 0xFF3A2024);
                for (int e = 0; e < 3; e++) glow(c, 0, -140 - e * 20, 50 - e * 10, 0xCCFF8A2E);
                poly(c, 0xFFFFD23F, -20, -120, 0, -210, 20, -120);
                poly(c, 0xFFFF7A1E, -28, -110, -8, -170, 12, -110);
                break;
            case 8:
                for (int e = -2; e <= 2; e++) line(c, 0, -190, e * 40, -210 + Math.abs(e) * 22, 15, 0xFF2A6A4A);
                line(c, 0, 0, 10, -190, 20, 0xFF6A4A34);
                break;
            case 9: Scene.cloud(c, 0, -60, 1.05f, 0xFFFFFFFF); break;
            case 10:
                obox(c, -8, -200, 8, 0, 4, WHITE);
                for (int e = 0; e < 3; e++) dot(c, 0, -210 - e * 1, 46 - e * 14, e % 2 == 0 ? 0xFFFF6FBE : WHITE);
                break;
            case 12: Scene.palm(c, -14, -6, 1.7f); break;
            case 13: Scene.tree(c, 0, -10, 1.7f, 0xFF3F9A4A); break;
            case 14:
                // a stone head of long ago
                obox(c, -46, -150, 46, 0, 16, 0xFF8A9080);
                for (int e = -1; e <= 1; e += 2) obox(c, e * 20 - 11, -112, e * 20 + 11, -92, 4, 0xFF4A5048);
                obox(c, -9, -96, 9, -56, 4, 0xFFA0A694);
                obox(c, -24, -42, 24, -28, 4, 0xFF4A5048);
                for (int e = 0; e < 4; e++) circ(c, -40 + e * 26, -146, 11, 0xFF5FAF54);
                break;
            case 15: Scene.cactus(c, 0, -10, 2); break;
            case 16: Scene.rock(c, 0, -14, 1.9f, 0xFFD89A5A); break;
            case 17:
                for (int e = -1; e <= 1; e += 2) obox(c, e * 50 - 13, -170, e * 50 + 13, 0, 4, 0xFFE8C48A);
                obox(c, -80, -200, 80, -166, 5, 0xFFD8A860);
                circ(c, 0, -183, 10, 0xFFD8483A);
                break;
            case 18:
                obox(c, -7, -150, 7, 0, 3, WHITE);
                for (int e = 0; e < 5; e++) line(c, -7, -140 + e * 30, 7, -128 + e * 30, 6, 0xFFFF4F6D);
                for (int e = 0; e < 4; e++) circ(c, 0, -196, 52 - e * 13, e % 2 == 0 ? 0xFFFF6FBE : 0xFFFFE8F4);
                break;
            case 19:
                // a cake with a cherry
                obox(c, -56, -70, 56, 0, 12, 0xFFC98A5A);
                obox(c, -56, -86, 56, -56, 14, 0xFFFFB8DC);
                for (int e = 0; e < 5; e++) circ(c, -44 + e * 22, -56, 9, 0xFFFFB8DC);
                dot(c, 0, -100, 17, 0xFFFF3F5A);
                break;
            case 20:
                for (int e = 0; e < 3; e++) dot(c, (e - 1) * 46, -30 - e % 2 * 26, 32, e == 0 ? 0xFF8FE8D8 : e == 1 ? 0xFFFFE27A : 0xFFB98CFF);
                break;
            case 21: Scene.rock(c, 0, -14, 1.8f, 0xFF9CA0B8); break;
            case 22:
                // a rocket ready to leave
                float[] hull = {0, -270, 28, -190, 28, -60, -28, -60, -28, -190};
                opoly(c, 0xFFF0F3FA, 7, hull, 5);
                poly(c, 0xFFFF5F5F, 0, -270, 21, -210, -21, -210);
                circ(c, 0, -160, 13, 0xFF5FC8FF);
                for (int e = -1; e <= 1; e += 2) poly(c, 0xFFFF5F5F, e * 28, -110, e * 58, -30, e * 28, -60);
                break;
            case 23:
                pie(c, 0, -10, 66, 180, 180, 0x665FD8FF);
                arc(c, 0, -10, 66, 180, 180, 7, 0xFFD8ECFF);
                obox(c, -72, -18, 72, 0, 4, 0xFF6A7090);
                Scene.tree(c, 0, -20, 0.36f, 0xFF5FBF5A);
                break;
            default: {
                for (int e = 0; e < 3; e++) star(c, (e - 1) * 46, -120 - e % 2 * 60, 40, e, 0xFFFFD23F);
            }
        }
        res = keep;
        return DECO[k];
    }

    @Override
    protected void view(Canvas c, int q, float w, float h) {
        int i = seat[q], fog = FOG[track];
        paintSkyline();
        // the camera swings after the kart
        float want = va[i] + adiff(a0[i], va[i]) * 0.35f;
        if (Float.isNaN(camA[q])) camA[q] = want;
        camA[q] += adiff(want, camA[q]) * 0.13f;
        float ca = cos(camA[q]), sa = sin(camA[q]), eye = EYE + z[i] * 0.55f * (fallen[i] > 0 ? 0 : 1), hz = h * 0.37f + (shake[i] > 0 ? sin(time * 60) * shake[i] * 7 : 0), f = Math.max(w * 0.6f, h * 1.05f), zoom = boost[i] > 0 ? 0.9f : 1;
        f *= zoom;
        camX[q] = x[i] - ca * BACK;
        camY[q] = y[i] - sa * BACK;
        gbox(c, 0, 0, w, hz + 2, 0, SKY[track], fog);
        if (track == 0 || track == 7) for (int k = 0; k < 26; k++) circ(c, ((k * 137.5f - camA[q] * 400) % w + w) % w, k * 53 % (int) (hz * 0.7f), 1.6f, 0xCCFFFFFF);
        float sh = h * 0.2f, sw = sh * 8, sx1 = -((camA[q] / 6.2832f % 1 + 1) % 1) * sw * 1.2f;
        for (float x0 = sx1 % sw - sw; x0 < w; x0 += sw) if (x0 + sw > 0) image(c, skyline, x0, hz - sh, x0 + sw, hz + 1);
        ground(c, q, w, h, hz, f, ca, sa, eye, fog);
        // everything that stands up, far to near
        int m = 0;
        for (int k = 0; k < D && m < 110; k++) if ((dx[k] - camX[q]) * ca + (dy[k] - camY[q]) * sa > BACK + 20) m = see(m, k, dx[k], dy[k], q, ca, sa);
        // Karts right in front of the lens would hide the road.
        for (int k = 0; k < K; k++) if (k == i || (x[k] - camX[q]) * ca + (y[k] - camY[q]) * sa > BACK * 0.72f) m = see(m, 100 + k, x[k], y[k], q, ca, sa);
        for (int k = 0; k < BOX; k++) if (boxGone[k] <= 0) m = see(m, 200 + k, tx[boxAt[k]] + nx[boxAt[k]] * boxSide[k] * HALF, ty[boxAt[k]] + ny[boxAt[k]] * boxSide[k] * HALF, q, ca, sa);
        for (int k = 0; k < M; k++) if (mk[k] > 0) m = see(m, 300 + k, mx[k], my[k], q, ca, sa);
        m = see(m, 400, tx[0], ty[0], q, ca, sa);
        for (int k = 1; k < m; k++) {
            float dd = depth[k];
            int ww = what[k], j = k - 1;
            while (j >= 0 && depth[j] < dd) {
                depth[j + 1] = depth[j];
                what[j + 1] = what[j];
                j--;
            }
            depth[j + 1] = dd;
            what[j + 1] = ww;
        }
        for (int k = 0; k < m; k++) stand(c, what[k], depth[k], q, w, h, hz, f, ca, sa, eye, i);
        if (boost[i] > 0) for (int k = 0; k < 16; k++) {
            float g = k * 0.3927f + time, r0 = h * (0.5f + (time * 3 + k * 0.37f) % 0.5f);
            line(c, w / 2 + cos(g) * r0, hz + sin(g) * r0, w / 2 + cos(g) * r0 * 1.35f, hz + sin(g) * r0 * 1.35f, 4, 0x66FFFFFF);
        }
        if (slow[i] > 0) rect(c, 0, 0, w, h, alpha(0xFFB060FF, 0.18f + 0.08f * sin(time * 30)));
    }

    private int see(int m, int id, float x0, float y0, int q, float ca, float sa) {
        float ex = x0 - camX[q], ey = y0 - camY[q], d = ex * ca + ey * sa;
        if (d < 90 || d > 2900 || Math.abs(ey * ca - ex * sa) > d * 1.5f + 160) return m;
        depth[m] = d;
        what[m] = id;
        return m + 1;
    }

    private void ground(Canvas c, int q, float w, float h, float hz, float f, float ca, float sa, float eye, int fog) {
        long began = System.nanoTime();
        float rs = RS * coarse();
        int bw = Math.round(w / rs), top = (int) (hz / rs), bh = Math.round(h / rs) - top;
        if (FLOOR[q] == null || FLOOR[q].getWidth() != bw || FLOOR[q].getHeight() < bh || FLOOR[q].getHeight() > bh + 40) {
            FLOOR[q] = Bitmap.createBitmap(bw, bh + 12, Bitmap.Config.ARGB_8888);
            PIX[q] = new int[bw * (bh + 12)];
        }
        int[] p = PIX[q];
        int fr = fog >> 16 & 255, fg = fog >> 8 & 255, fb = fog & 255;
        float ts = TS / WORLD * 65536;
        for (int j = 0; j < bh; j++) {
            float yy = (top + j + 0.5f) * rs - hz;
            if (yy < 0.6f) yy = 0.6f;
            float d = eye * f / yy, st = d / f * rs, x0 = camX[q] + ca * d + sa * (w / 2) * d / f, y0 = camY[q] + sa * d - ca * (w / 2) * d / f;
            int u = (int) ((long) (x0 * ts)), t0 = (int) ((long) (y0 * ts)), du = (int) (-sa * st * ts), dv = (int) (ca * st * ts), o = j * bw;
            int k = (int) (256 * clamp((d - 500) / 2100, 0, 1));
            if (d > 3400) {
                java.util.Arrays.fill(p, o, o + bw, fog);
                continue;
            }
            if (k == 0) for (int i = 0; i < bw; i++) {
                p[o + i] = map[(t0 >> 16 & TS - 1) << 10 | u >> 16 & TS - 1];
                u += du;
                t0 += dv;
            }
            else {
                int r1 = fr * k, g1 = fg * k, b1 = fb * k, n0 = 256 - k;
                for (int i = 0; i < bw; i++) {
                    int s = map[(t0 >> 16 & TS - 1) << 10 | u >> 16 & TS - 1];
                    p[o + i] = 0xFF000000 | ((s >> 16 & 255) * n0 + r1 >> 8) << 16 | ((s >> 8 & 255) * n0 + g1 >> 8) << 8 | (s & 255) * n0 + b1 >> 8;
                    u += du;
                    t0 += dv;
                }
            }
        }
        FLOOR[q].setPixels(p, 0, bw, 0, 0, bw, bh);
        took(System.nanoTime() - began, q);
        c.save();
        c.clipRect(0, hz - 1, w, h);
        image(c, FLOOR[q], 0, top * rs, w, (top + FLOOR[q].getHeight()) * rs);
        c.restore();
    }

    /** Draws one standing thing with its foot on the ground. */
    private void stand(Canvas c, int id, float d, int q, float w, float h, float hz, float f, float ca, float sa, float eye, int me) {
        float s = f / d;
        if (id < 100) {
            float sx0 = w / 2 + ((dy[id] - camY[q]) * ca - (dx[id] - camX[q]) * sa) * s, by = hz + eye * s, hh = 300 * s, ww = 200 * s;
            image(c, deco(track * 3 + dk[id]), sx0 - ww / 2, by - hh, sx0 + ww / 2, by + 10 * s);
            return;
        }
        if (id < 200) {
            int i = id - 100;
            float sx0 = w / 2 + ((y[i] - camY[q]) * ca - (x[i] - camX[q]) * sa) * s, by = hz + (eye - z[i]) * s;
            if (fallen[i] > 0 && z[i] < -700) return;
            if (z[i] >= 0) shadow(c, sx0, hz + eye * s, 38 * s);
            kart(c, i, sx0, by, s, adiff(a0[i] + (spin[i] > 0 ? spin[i] * 12 : 0) + lean[i] * 0.9f, camA[q]), i == me);
            return;
        }
        if (id < 300) {
            int p = boxAt[id - 200];
            float x0 = tx[p] + nx[p] * boxSide[id - 200] * HALF, y0 = ty[p] + ny[p] * boxSide[id - 200] * HALF, sx0 = w / 2 + ((y0 - camY[q]) * ca - (x0 - camX[q]) * sa) * s, by = hz + (eye - 34 - sin(time * 4 + id) * 6) * s, r = 27 * s, k = 0.75f + 0.25f * Math.abs(cos(time * 2 + id));
            glow(c, sx0, by, r * 2, 0x88FFFFFF);
            gbox(c, sx0 - r * k - 2, by - r - 2, sx0 + r * k + 2, by + r + 2, r * 0.3f, 0xFFFFFFFF, 0xFFB9A8FF);
            gbox(c, sx0 - r * k, by - r, sx0 + r * k, by + r, r * 0.25f, 0xCCFF7BF0, 0xCC5F9BFF);
            if (r > 5) otext(c, "?", sx0, by, r * 1.3f, WHITE);
            return;
        }
        if (id < 400) {
            int k = id - 300;
            float sx0 = w / 2 + ((my[k] - camY[q]) * ca - (mx[k] - camX[q]) * sa) * s, by = hz + eye * s;
            if (s < 0.05f) return;
            if (mk[k] == 2) {
                oval(c, sx0, by, 46 * s, 14 * s, 0xFF120E1E);
                oval(c, sx0 - 10 * s, by - 3 * s, 18 * s, 4 * s, 0x99B98CFF);
            } else if (mk[k] == 3) {
                goose(c, sx0, by - (70 + sin(t * 9) * 9) * s, 24 * s, cos(ma[k] - camA[q]) >= 0 ? 1 : -1, (int) (t * 5) % 2 == 0);
            } else {
                glow(c, sx0, by - 26 * s, 60 * s, 0xDDFF9A2E);
                prize(c, ROCKET, sx0, by - 28 * s, 26 * s);
            }
            return;
        }
        // the arch over the start
        float[] e = new float[4];
        for (int k = 0; k < 2; k++) {
            float side = (k == 0 ? -1 : 1) * (HALF + 40), x0 = tx[0] + nx[0] * side, y0 = ty[0] + ny[0] * side, ex = x0 - camX[q], ey = y0 - camY[q], dd = Math.max(30, ex * ca + ey * sa), s1 = f / dd;
            e[k * 2] = w / 2 + (ey * ca - ex * sa) * s1;
            e[k * 2 + 1] = s1;
            float by = hz + eye * s1;
            obox(c, e[k * 2] - 11 * s1, by - 250 * s1, e[k * 2] + 11 * s1, by, 3 * s1, 0xFF4A3A90);
        }
        float t0 = hz + (eye - 250) * e[1], t1 = hz + (eye - 250) * e[3], b0 = hz + (eye - 190) * e[1], b1 = hz + (eye - 190) * e[3];
        poly(c, INK, e[0], t0 - 4, e[2], t1 - 4, e[2], b1 + 4, e[0], b0 + 4);
        for (int k = 0; k < 14; k++) for (int j = 0; j < 2; j++) if ((k + j) % 2 == 0) {
            float u0 = k / 14f, u1 = (k + 1) / 14f, xa = e[0] + (e[2] - e[0]) * u0, xb = e[0] + (e[2] - e[0]) * u1, ta = t0 + (t1 - t0) * u0, tb = t0 + (t1 - t0) * u1, ba = b0 + (b1 - b0) * u0, bb = b0 + (b1 - b0) * u1;
            poly(c, WHITE, xa, ta + (ba - ta) * j / 2, xb, tb + (bb - tb) * j / 2, xb, tb + (bb - tb) * (j + 1) / 2, xa, ta + (ba - ta) * (j + 1) / 2);
        }
    }

    /** A kart at scale s with its wheels at (x0, y0); rel is its heading seen from the camera. */
    private void kart(Canvas c, int i, float x0, float y0, float s, float rel, boolean me) {
        if (s < 0.05f) return;
        int col = Look.PAINT[look[i].color], dk0 = shade(col, 0.35f);
        boolean rear = Math.abs(adiff(rel, 0)) < 1.75f;
        float turn0 = sin(rel), w = 34 * s, sk0 = turn0 * 16 * s, bob = v[i] > 100 && z[i] <= 0 ? sin(time * 34 + i) * 0.8f * s : 0;
        if (slow[i] > 0) s *= 0.8f;
        if (boost[i] > 0) for (int e = -1; e <= 1; e += 2) {
            float fl = 22 + rr(0, 16);
            glow(c, x0 + e * 15 * s, y0 - 14 * s, 30 * s, 0xCCFF9A2E);
            poly(c, 0xFFFF7A1E, x0 + e * 15 * s - 8 * s, y0 - 17 * s, x0 + e * 15 * s + 8 * s, y0 - 17 * s, x0 + e * 15 * s, y0 - 17 * s + fl * s);
            poly(c, 0xFFFFF0A0, x0 + e * 15 * s - 4 * s, y0 - 17 * s, x0 + e * 15 * s + 4 * s, y0 - 17 * s, x0 + e * 15 * s, y0 - 17 * s + fl * 0.55f * s);
        }
        // far wheels, body, driver, near wheels
        for (int e = -1; e <= 1; e += 2) box(c, x0 + e * 27 * s + sk0 - 7 * s, y0 - 31 * s, x0 + e * 27 * s + sk0 + 7 * s, y0 - 11 * s, 4 * s, 0xFF17132A);
        y0 += bob;
        box(c, x0 - w - 2 * s, y0 - 33 * s, x0 + w + 2 * s, y0 - 5 * s, 9 * s, INK);
        gbox(c, x0 - w, y0 - 31 * s, x0 + w, y0 - 7 * s, 8 * s, light(col, 0.25f), dk0);
        if (rear) {
            Look.drawRear(c, look[i], x0 + sk0 * 0.4f, y0 - 47 * s, 26 * s);
            box(c, x0 - w * 0.92f, y0 - 30 * s, x0 + w * 0.92f, y0 - 9 * s, 6 * s, col);
            box(c, x0 - w * 0.6f, y0 - 25 * s, x0 + w * 0.6f, y0 - 14 * s, 4 * s, dk0);
            for (int e = -1; e <= 1; e += 2) {
                box(c, x0 + e * 26 * s - 5 * s, y0 - 24 * s, x0 + e * 26 * s + 5 * s, y0 - 17 * s, 2 * s, 0xFFFF3A4A);
                circ(c, x0 + e * 13 * s, y0 - 11 * s, 5 * s, 0xFF8A93AE);
                circ(c, x0 + e * 13 * s, y0 - 11 * s, 3 * s, 0xFF17132A);
            }
            line(c, x0 - w * 1.05f, y0 - 41 * s, x0 + w * 1.05f, y0 - 41 * s, 6 * s, dk0);
        } else {
            Look.draw(c, look[i], x0 + sk0 * 0.4f, y0 - 47 * s, 26 * s, 0, 0, spin[i] > 0 ? DIZZY : ANGRY);
            box(c, x0 - w * 0.95f, y0 - 28 * s, x0 + w * 0.95f, y0 - 6 * s, 9 * s, col);
            for (int e = -1; e <= 1; e += 2) circ(c, x0 + e * 23 * s, y0 - 18 * s, 6 * s, 0xFFFFF6C0);
        }
        for (int e = -1; e <= 1; e += 2) {
            box(c, x0 + e * 33 * s - 9 * s, y0 - 24 * s, x0 + e * 33 * s + 9 * s, y0 + 1 * s, 5 * s, 0xFF0E0A1C);
            box(c, x0 + e * 33 * s - 5 * s, y0 - 18 * s, x0 + e * 33 * s + 5 * s, y0 - 6 * s, 3 * s, 0xFF6A7090);
        }
        if (drift[i] != 0 && charge[i] > 0.2f) {
            int sp = charge[i] > 1.5f ? 0xFFFF9A2E : charge[i] > 0.65f ? 0xFF5FD4FF : 0xFFFFF6C0;
            for (int e = 0; e < 5; e++) circ(c, x0 + (e % 2 == 0 ? -1 : 1) * 34 * s + rr(-9, 9) * s, y0 - rr(0, 14) * s, rr(2, 6) * s, sp);
        }
        if (shine[i] > 0) for (int e = 0; e < 5; e++) star(c, x0 + cos(t * 7 + e * 1.257f) * 44 * s, y0 - 36 * s + sin(t * 7 + e * 1.257f) * 34 * s, 9 * s, t * 9, Look.PAINT[(int) (t * 14 + e) % 8]);
        if (guard[i] > 0) {
            circ(c, x0, y0 - 38 * s, 56 * s, 0x445FD4FF);
            ring(c, x0, y0 - 38 * s, 56 * s, 4 * s, 0xDD9FF0FF);
        }
        if (!me && s > 0.35f && i < n) otext(c, NAME[i], x0, y0 - 104 * s, 17 * Math.min(1.2f, s), COL[i]);
    }

    // ---------------------------------------------------------------- signs

    static final String[] TH = {"1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th"};
    private final float[] mini = new float[S];

    @Override
    protected void hud(Canvas c, int q, float w, float h) {
        int i = seat[q];
        float g = grip(q);
        otext(c, TH[place[i]], w - 66 * g, 44 * g, 52 * g, place[i] == 0 ? GOLD : WHITE);
        otext(c, Tr.f("LAP #", Math.max(1, Math.min(LAPS, lap[i])) + "/" + LAPS), 70 * g, 26 * g, 24 * g, WHITE);
        text(c, clock(home[i] ? when[i] : raceT), 70 * g, 52 * g, 18 * g, 0xFFD8D0FF);
        // map of the track
        float ms = 92 * g / WORLD, mx0 = w / 2 - 46 * g, my0 = 6 * g;
        if (views > 1 || h < 500) mx0 = 150 * g;
        int m = 0;
        for (int k = 0; k + 6 <= S; k += 6) {
            mini[m++] = mx0 + tx[k] * ms;
            mini[m++] = my0 + ty[k] * ms;
            mini[m++] = mx0 + tx[k + 6] * ms;
            mini[m++] = my0 + ty[k + 6] * ms;
        }
        lines(c, mini, 0, m, 6 * g, 0x99100820);
        lines(c, mini, 0, m, 3 * g, 0xDDFFFFFF);
        for (int k = K - 1; k >= 0; k--) circ(c, mx0 + x[k] * ms, my0 + y[k] * ms, (k == i ? 5.5f : 4) * g, k == i ? WHITE : Look.PAINT[look[k].color]);
        circ(c, mx0 + x[i] * ms, my0 + y[i] * ms, 3.6f * g, COL[i]);
        if (home[i]) otext(c, place[i] == 0 ? "WINNER!" : "FINISH!", w / 2, h * 0.3f, 64 * g, GOLD);
        else if (lap[i] == LAPS && at[i] < 40) otext(c, "LAST LAP!", w / 2, h * 0.24f, 44 * g, GOLD);
        if (late < 30 && !home[i] && ending < 0) otext(c, Tr.f("RACE ENDS IN #", (int) Math.ceil(late)), w / 2, h * 0.24f, 26 * g, 0xFFFFB0B0);
        if (fallen[i] > 0) otext(c, "OOPS", w / 2, h * 0.3f, 50 * g, 0xFFFF8080);
        if (table0 >= 0) {
            rect(c, 0, 0, w, h, 0xAA100820);
            otext(c, Tr.f("AFTER RACE # OF 4", race + 1), w / 2, 34 * g, 28 * g, GOLD);
            int[] order = new int[K];
            for (int k = 0; k < K; k++) {
                int better = 0;
                for (int j = 0; j < K; j++) if (pts[j] > pts[k] || pts[j] == pts[k] && j < k) better++;
                order[better] = k;
            }
            for (int k = 0; k < K; k++) {
                float x0 = w / 2 + (k / 4 == 0 ? -1 : 1) * w * 0.2f, y0 = h * 0.3f + k % 4 * Math.min(62 * g, h * 0.17f);
                Look.draw(c, look[order[k]], x0 - 60 * g, y0, 18 * g, 0, 0, k == 0 ? HAPPY : CALM);
                otext(c, k + 1 + ".  " + pts[order[k]], x0 + 24 * g, y0, 26 * g, order[k] == i ? GOLD : WHITE);
            }
        }
    }

    public static String clock(float s) {
        int q = (int) (s * 10);
        return q / 600 + ":" + (q / 10 % 60 < 10 ? "0" : "") + q / 10 % 60 + "." + q % 10;
    }

    @Override
    public int result() {
        // Records are times, turned round so that higher is better.
        float best = 0;
        for (int i = 0; i < n; i++) if (home[i] && (human[i] || !human[0])) best = Math.max(best, 10000 - when[i] * 10);
        return cup() ? 0 : (int) best;
    }

    @Override
    public String summary() {
        int i = 0;
        for (int k = 1; k < n; k++) if (place[k] < place[i]) i = k;
        return cup() ? Tr.f("# POINTS IN THE CUP", Math.round(score[i])) : Tr.f("BEST TIME #", clock(when[i]));
    }

    @Override
    public String scoreText(int i) {
        return cup() ? String.valueOf(pts[i]) : Tr.t(TH[place[i]]);
    }

    @Override
    public int poster() {
        return 7;
    }

    @Override
    public boolean posing() {
        int m = 0;
        for (int j = 1; j < K; j++) if (z[j] <= 0 && (at[j] - at[0] + S) % S > 4 && (at[j] - at[0] + S) % S < 26) m++;
        int p = (at[0] + 14) % S;
        return m > 3 && z[0] <= 0 && spin[0] <= 0 && dist(x[0], y[0], tx[at[0]], ty[at[0]]) < HALF * 0.6f && Math.abs(adiff(ang(ny[p], -nx[p]), a0[0])) < 0.25f;
    }
}
