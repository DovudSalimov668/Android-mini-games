package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Tap the pipes to turn them until the water can run from the tap to the barrel. */
public class LeakyPipes extends PadGame {
    static final int CO = 6, RO = 4, N = CO * RO;
    static final float Q = 76, GX = L + 12, GY = 18;
    /** Openings of every pipe as bits: 1 right, 2 down, 4 left, 8 up. */
    final int[][] pipe = new int[4][N], aim = new int[4][N];
    final int[][] path = new int[4][N];
    final int[] plen = new int[4], from = new int[4], to = new int[4], solved = new int[4], step = new int[4];
    final float[][] turn = new float[4][N];
    final boolean[][] wet = new boolean[4][N];
    final float[] flow = {-1, -1, -1, -1}, used = new float[4];
    static final int[] DX = {1, 0, -1, 0}, DY = {0, 1, 0, -1};
    java.util.Random[] deal = new java.util.Random[4];

    protected void init() {
        theme = Scene.LAB;
        paper = 0xFF2F5A86;
        rushes = true;
        limit = 52;
        long seed = rnd.nextLong();
        for (int i = 0; i < n; i++) {
            // Everybody gets the same puzzles in the same order.
            deal[i] = new java.util.Random(seed);
            fresh(i);
        }
    }

    static int spin(int p) { return (p << 1 | p >> 3) & 15; }

    void fresh(int i) {
        java.util.Random r = deal[i];
        int want = Math.min(14, 7 + solved[i]);
        for (int tries = 0; ; tries++) {
            boolean[] was = new boolean[N];
            int k = r.nextInt(RO) * CO, m = 0;
            from[i] = k / CO;
            while (true) {
                was[k] = true;
                path[i][m++] = k;
                if (k % CO == CO - 1 && m >= want - 2 && r.nextInt(3) > 0) break;
                int d = -1;
                for (int q = 0; q < 8 && d < 0; q++) {
                    int e = r.nextInt(4), a = k % CO + DX[e], b = k / CO + DY[e];
                    if (e == 2 && r.nextInt(3) > 0) continue;
                    if (a >= 0 && b >= 0 && a < CO && b < RO && !was[a + b * CO]) d = e;
                }
                if (d < 0) break;
                k += DX[d] + DY[d] * CO;
            }
            plen[i] = m;
            to[i] = k / CO;
            if (k % CO == CO - 1 && m >= Math.min(want - 2, 6) && m <= want + 3 || tries > 400 && k % CO == CO - 1) break;
        }
        for (int k = 0; k < N; k++) {
            aim[i][k] = 0;
            pipe[i][k] = r.nextInt(3) == 0 ? 5 : 3;
        }
        for (int q = 0; q < plen[i]; q++) {
            int k = path[i][q], in = q == 0 ? 4 : side(k, path[i][q - 1]), out0 = q == plen[i] - 1 ? 1 : side(k, path[i][q + 1]);
            aim[i][k] = pipe[i][k] = in | out0;
        }
        for (int k = 0; k < N; k++) {
            for (int q = r.nextInt(4); q > 0; q--) pipe[i][k] = spin(pipe[i][k]);
            if (aim[i][k] > 0 && pipe[i][k] == aim[i][k] && r.nextInt(4) > 0) pipe[i][k] = spin(pipe[i][k]);
            turn[i][k] = 0;
        }
        flow[i] = -1;
        used[i] = 0;
        fill(i);
        if (wet[i][path[i][plen[i] - 1]] && (pipe[i][path[i][plen[i] - 1]] & 1) != 0) pipe[i][path[i][0]] = spin(pipe[i][path[i][0]]);
        fill(i);
    }

    static int side(int k, int o) {
        return o == k + 1 ? 1 : o == k + CO ? 2 : o == k - 1 ? 4 : 8;
    }

    /** Spreads the water from the tap through everything that is connected. */
    void fill(int i) {
        java.util.Arrays.fill(wet[i], false);
        int k = from[i] * CO, in = 4;
        while ((pipe[i][k] & in) != 0 && !wet[i][k]) {
            wet[i][k] = true;
            int o = pipe[i][k] & ~in, d = o == 1 ? 0 : o == 2 ? 1 : o == 4 ? 2 : 3, a = k % CO + DX[d], b = k / CO + DY[d];
            if (a < 0 || b < 0 || a >= CO || b >= RO) {
                if (o == 1 && k == to[i] * CO + CO - 1) flow[i] = 0;
                return;
            }
            k = a + b * CO;
            in = o == 1 ? 4 : o == 4 ? 1 : o == 2 ? 8 : 2;
        }
    }

    @Override
    protected void down(int i, float x, float y) {
        int a = (int) Math.floor((x - GX) / Q), b = (int) Math.floor((y - GY) / Q);
        if (a < 0 || b < 0 || a >= CO || b >= RO || flow[i] >= 0) return;
        int k = a + b * CO;
        pipe[i][k] = spin(pipe[i][k]);
        turn[i][k] = 1;
        snd(Sfx.METAL);
        fill(i);
        if (flow[i] >= 0) snd(Sfx.SPLASH);
    }

    protected void bot(int i, float dt) {
        if (flow[i] >= 0 || !every(i, dt, 0.16f, 0.62f - sk[i] * 0.34f)) return;
        if (chance((1 - sk[i]) * 0.3f)) {
            int k = ri(N);
            if (aim[i][k] == 0) down(i, GX + (k % CO + 0.5f) * Q, GY + (k / CO + 0.5f) * Q);
            return;
        }
        for (int q = 0; q < plen[i]; q++) {
            int k = path[i][q];
            if (pipe[i][k] == aim[i][k]) continue;
            down(i, GX + (k % CO + 0.5f) * Q, GY + (k / CO + 0.5f) * Q);
            return;
        }
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            used[i] += dt;
            for (int k = 0; k < N; k++) turn[i][k] = Math.max(0, turn[i][k] - dt * 8);
            if (flow[i] < 0) continue;
            flow[i] += dt * 1.7f;
            if (flow[i] < 1) continue;
            solved[i]++;
            boolean quick = used[i] < 4 + plen[i] * 0.45f;
            int p = 3 + (quick ? 2 : 0);
            point(i, p, MX, MY, "+" + p);
            if (quick) fx.say(worldX(i, MX), worldY(i, MY - 60), "QUICK!", 32, GOLD);
            snd(Sfx.POWER);
            pop(i, R - 10, GY + (to[i] + 0.5f) * Q, 0xFF6FD4FF, 18);
            fresh(i);
        }
    }

    @Override
    protected int mood(int i) {
        return flow[i] >= 0 ? HAPPY : CALM;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -90, 1100, 430, 0, 0xFF6F9CC8, 0xFF3F6A9A);
        for (int k = -6; k < 13; k++) line(c, k * 90, -90, k * 90, 430, 3, 0x22102040);
        obox(c, GX - 7, GY - 7, GX + CO * Q + 7, GY + RO * Q + 7, 12, 0xFF2A4468);
        for (int k = 0; k < N; k++) {
            float x = GX + k % CO * Q, y = GY + k / CO * Q;
            gbox(c, x + 2, y + 2, x + Q - 2, y + Q - 2, 8, 0xFF4F78A8, 0xFF3C6090);
        }
    }

    /** One pipe, drawn as straight thick lines from the middle to its openings. */
    void piece(Canvas c, int p, float x, float y, float rot, int body, boolean full) {
        c.save();
        c.rotate(-rot * 90, x, y);
        for (int pass = 0; pass < 3; pass++) {
            int col = pass == 0 ? INK : pass == 1 ? body : full ? 0xFF7FE0FF : light(body, 0.35f);
            float w = pass == 0 ? 36 : pass == 1 ? 28 : full ? 15 : 7;
            for (int d = 0; d < 4; d++) if ((p >> d & 1) != 0) line(c, x, y - (pass == 2 && !full ? 5 : 0), x + DX[d] * (Q / 2 - 15), y + DY[d] * (Q / 2 - 15) - (pass == 2 && !full ? 5 : 0), w, col);
        }
        for (int d = 0; d < 4; d++) if ((p >> d & 1) != 0) {
            float ex = x + DX[d] * (Q / 2 - 6), ey = y + DY[d] * (Q / 2 - 6), hx = DX[d] != 0 ? 6 : 20, hy = DX[d] != 0 ? 20 : 6;
            obox(c, ex - hx, ey - hy, ex + hx, ey + hy, 3, body);
        }
        c.restore();
    }

    /** Straight and bent, dry and wet: four pictures that are turned as needed. */
    private static final Bitmap[] SPRITE = new Bitmap[4];

    private void pipe(Canvas c, int p, float x, float y, float rot, boolean full) {
        boolean bent = p != 5 && p != 10;
        int k = (bent ? 1 : 0) + (full ? 2 : 0), turns = p == 6 || p == 10 ? 1 : p == 12 ? 2 : p == 9 ? 3 : 0;
        if (SPRITE[k] == null) {
            SPRITE[k] = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888);
            Canvas m = new Canvas(SPRITE[k]);
            m.scale(1.5f, 1.5f);
            piece(m, bent ? 3 : 5, 40, 40, 0, full ? 0xFF4FB4E8 : 0xFFB9C3D6, full);
        }
        c.save();
        c.rotate(turns * 90 - rot * 90, x, y);
        image(c, SPRITE[k], x - 40, y - 40, x + 40, y + 40);
        c.restore();
    }

    protected void panel(Canvas c, int i) {
        float ty = GY + (from[i] + 0.5f) * Q, by = GY + (to[i] + 0.5f) * Q;
        obox(c, GX - 26, ty - 13, GX + 2, ty + 13, 4, 0xFFE8604F);
        obox(c, GX - 22, ty - 30, GX - 6, ty - 12, 4, 0xFFE8604F);
        for (int k = 0; k < N; k++) {
            float x = GX + (k % CO + 0.5f) * Q, y = GY + (k / CO + 0.5f) * Q;
            pipe(c, pipe[i][k], x, y, turn[i][k], wet[i][k]);
        }
        // the barrel fills up as the water arrives
        float lv = flow[i] < 0 ? 0 : flow[i];
        obox(c, R - 11, by - 26, R + 20, by + 26, 6, 0xFFB5723A);
        gbox(c, R - 8, by + 23 - 46 * lv, R + 17, by + 23, 4, 0xFF9FE8FF, 0xFF3FA0E8);
        line(c, R - 9, by - 12, R + 18, by - 12, 4, 0xFF5A3A1E);
        line(c, R - 9, by + 12, R + 18, by + 12, 4, 0xFF5A3A1E);
        if (lv > 0) for (int k = 0; k < 4; k++) circ(c, R - 4 + k * 6, by - 28 - Math.abs(sin(time * 12 + k)) * 14, 4, 0xFF9FE8FF);
    }
}
