package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Your blob soaks up neighbours of the colour you tap. Biggest puddle wins, and every pearl counts as four. */
public class InkFlood extends MiniGame {
    static final int[] IC = {0xFFF25C6E, 0xFF45B8F0, 0xFFFFCB3D, 0xFF7A5CE0, 0xFF46C98B, 0xFFFF9BD2};
    int cols = 14, rows = 8, cur, still;
    float cell, gx, gy, think = 1, idle;
    int[] g, own;
    final int[] cc = new int[4];
    final float[] pop = new float[4];

    protected void init() {
        theme = Scene.LAB;
        limit = 130;
        cell = Math.min((aw - 20) / cols, (ah - 20) / rows);
        gx = cx - cols * cell / 2;
        gy = cy - rows * cell / 2 + 6;
        g = new int[cols * rows];
        own = new int[cols * rows];
        pearl = new boolean[cols * rows];
        wet = new float[cols * rows];
        // Two pearls in every quarter, mirrored so that nobody starts closer to one.
        for (int q = 0; q < 2; q++) {
            int a = 2 + ri(cols / 2 - 2), b = q == 0 ? 0 : rows / 2 - 1;
            pearl[a + b * cols] = pearl[cols - 1 - a + b * cols] = pearl[a + (rows - 1 - b) * cols] = pearl[cols - 1 - a + (rows - 1 - b) * cols] = true;
        }
        for (int k = 0; k < g.length; k++) g[k] = ri(6);
        for (int i = 0; i < n; i++) {
            int k = home(i);
            cc[i] = g[k] = i;
            own[k] = i + 1;
        }
        for (int i = 0; i < n; i++) {
            soak(i, cc[i]);
            score[i] = area(i);
        }
        cur = ri(n);
    }

    boolean[] pearl;
    float[] wet;

    @Override
    public int turn() {
        return cur;
    }

    int home(int i) {
        return (i == 0 || i == 3 ? 0 : cols - 1) + (i == 0 || i == 2 ? rows - 1 : 0) * cols;
    }

    boolean taken(int col) {
        for (int i = 0; i < n; i++) if (cc[i] == col) return true;
        return false;
    }

    int area(int i) {
        int q = 0;
        for (int k = 0; k < own.length; k++) if (own[k] == i + 1) q += pearl[k] ? 4 : 1;
        return q;
    }

    /** Recolours player i's blob and absorbs every touching cell of that colour. Returns cells won. */
    int soak(int i, int col) {
        int won = 0;
        cc[i] = col;
        boolean go = true;
        while (go) {
            go = false;
            for (int k = 0; k < g.length; k++) {
                if (own[k] != 0 || g[k] != col || !touches(k, i + 1)) continue;
                own[k] = i + 1;
                wet[k] = 1;
                won += pearl[k] ? 4 : 1;
                go = true;
            }
        }
        for (int k = 0; k < g.length; k++) if (own[k] == i + 1) g[k] = col;
        return won;
    }

    boolean touches(int k, int o) {
        int a = k % cols, b = k / cols;
        return a > 0 && own[k - 1] == o || a < cols - 1 && own[k + 1] == o || b > 0 && own[k - cols] == o || b < rows - 1 && own[k + cols] == o;
    }

    /** Cells that a colour would win right now, one ring deep plus connected cells. */
    int worth(int i, int col) {
        int[] keep = own.clone(), kg = g.clone();
        float[] kw = wet.clone();
        int kc = cc[i], w = soak(i, col);
        System.arraycopy(keep, 0, own, 0, own.length);
        System.arraycopy(kg, 0, g, 0, g.length);
        System.arraycopy(kw, 0, wet, 0, wet.length);
        cc[i] = kc;
        return w;
    }

    void play(int col) {
        if (taken(col)) {
            snd(Sfx.BUZZ);
            return;
        }
        int w = soak(cur, col);
        still = w > 0 ? 0 : still + 1;
        score[cur] = area(cur);
        pop[cur] = 0.4f;
        if (w > 0) fx.say(spawnX(cur, 0.8f), spawnY(cur, 0.7f), "+" + w, 40, LIGHT[cur]);
        snd(w > 5 ? Sfx.SPLASH : Sfx.BUBBLE);
        if (w > 9) fx.punch = Math.min(1, w * 0.04f);
        int free = 0;
        for (int o : own) if (o == 0) free++;
        cur = (cur + 1) % n;
        think = rr(0.45f, 0.95f);
        idle = 0;
        if (free == 0 || still >= n * 2) finish();
    }

    @Override
    protected void tap(float x, float y) {
        if (!human[cur]) return;
        int a = (int) Math.floor((x - gx) / cell), b = (int) Math.floor((y - gy) / cell);
        if (a < 0 || b < 0 || a >= cols || b >= rows) return;
        play(g[a + b * cols]);
    }

    /** What the best colour after this one would win. */
    int later(int i, int col) {
        int[] keep = own.clone(), kg = g.clone();
        float[] kw = wet.clone();
        int kc = cc[i], b = 0;
        soak(i, col);
        for (int k = 0; k < 6; k++) if (k != col && !taken(k)) b = Math.max(b, worth(i, k));
        System.arraycopy(keep, 0, own, 0, own.length);
        System.arraycopy(kg, 0, g, 0, g.length);
        System.arraycopy(kw, 0, wet, 0, wet.length);
        cc[i] = kc;
        return b;
    }

    int best(int i, float noise) {
        int b = -1;
        float bv = -1;
        for (int k = 0; k < 6; k++) if (!taken(k)) {
            float v = worth(i, k) + (noise < 3 ? later(i, k) * 0.75f : 0) + rnd.nextFloat() * noise;
            if (v > bv) {
                bv = v;
                b = k;
            }
        }
        return b;
    }

    protected void bot(int i, float dt) {
        if (i != cur) return;
        think -= dt;
        if (think <= 0) play(best(i, (1 - sk[i]) * 7));
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) pop[i] -= dt;
        for (int k = 0; k < wet.length; k++) if (wet[k] > 0) wet[k] -= dt * 2.6f;
        idle += dt;
        if (idle > 7) play(best(cur, 0));
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        slab(c, gx - 16, gy - 16, gx + cols * cell + 16, gy + rows * cell + 12, 20, 16, 0xFF6A5AB0);
        box(c, gx - 6, gy - 6, gx + cols * cell + 6, gy + rows * cell + 6, 12, 0xFF1E1440);
    }

    public void draw(Canvas c) {
        glow(c, gx + (home(cur) % cols + 0.5f) * cell, gy + (home(cur) / cols + 0.5f) * cell, 260, alpha(COL[cur], 0.7f));
        for (int k = 0; k < g.length; k++) {
            float l = gx + k % cols * cell, u = gy + k / cols * cell;
            boolean dull = own[k] == 0 && taken(g[k]);
            int col = IC[g[k]];
            if (own[k] > 0) {
                float w = Math.max(0, wet[k]);
                rect(c, l, u, l + cell, u + cell, mix(col, WHITE, w * 0.6f));
                // slow highlights make the puddle look liquid
                float q = sin(time * 1.6f + k * 1.9f) * 0.5f + 0.5f;
                oval(c, l + cell * (0.3f + q * 0.3f), u + cell * 0.34f, cell * 0.2f, cell * 0.08f, 0x38FFFFFF);
            } else {
                int m = dull ? mix(col, 0xFF1E1440, 0.62f) : col;
                box(c, l + 3, u + 5, l + cell - 3, u + cell - 1, 11, shade(m, 0.42f));
                box(c, l + 3, u + 2, l + cell - 3, u + cell - 6, 11, m);
                if (!dull) box(c, l + 10, u + 6, l + cell - 10, u + 11, 2.5f, 0x66FFFFFF);
            }
            if (pearl[k]) {
                float px0 = l + cell / 2, py0 = u + cell / 2 - 1, r = cell * 0.23f;
                glow(c, px0, py0, r * 2.2f, 0x99FFFFFF);
                circ(c, px0, py0, r + 2.5f, 0xFF7A6A9A);
                gcirc(c, px0, py0, r, WHITE, 0xFFD8C8F0);
                circ(c, px0 - r * 0.35f, py0 - r * 0.35f, r * 0.24f, WHITE);
            }
        }
        for (int pass = 0; pass < 2; pass++) for (int k = 0; k < g.length; k++) {
            int o = own[k];
            boolean mine = o == cur + 1;
            if (o == 0 || mine != (pass == 1)) continue;
            float l = gx + k % cols * cell, u = gy + k / cols * cell, w = mine ? 7 : 5;
            int col = mine ? WHITE : INK;
            if (k % cols > 0 && own[k - 1] != o) line(c, l, u, l, u + cell, w, col);
            if (k % cols < cols - 1 && own[k + 1] != o) line(c, l + cell, u, l + cell, u + cell, w, col);
            if (k / cols > 0 && own[k - cols] != o) line(c, l, u, l + cell, u, w, col);
            if (k / cols < rows - 1 && own[k + cols] != o) line(c, l, u + cell, l + cell, u + cell, w, col);
        }
        for (int i = 0; i < n; i++) {
            int k = home(i);
            float x = gx + (k % cols + 0.5f) * cell, y = gy + (k / cols + 0.5f) * cell;
            shadow(c, x, y + cell * 0.36f, cell * 0.46f);
            critter(c, i, x, y, cell * 0.41f + (pop[i] > 0 ? 8 : 0) + (i == cur ? sin(time * 7) * 3 : 0), 0, 0, pop[i] > 0 ? HAPPY : i == cur ? CALM : SLEEPY);
            float tx = x + (i == 0 || i == 3 ? -1 : 1) * (cell * 0.5f + 50);
            if (i == cur) arrow(c, tx, y + 44, 13 + sin(time * 7) * 2, i == 0 || i == 3 ? 0 : 3.1416f, WHITE);
        }
        if (idle > 3) gbox(c, gx, gy - 34, gx + Math.max(12, cols * cell * (1 - idle / 7)), gy - 23, 5, LIGHT[cur], COL[cur]);
    }
}
