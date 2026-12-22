package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Your blob soaks up neighbours of the colour you tap. Biggest puddle wins. */
public class InkFlood extends MiniGame {
    static final int[] IC = {0xFFF25C6E, 0xFF45B8F0, 0xFFFFCB3D, 0xFF7A5CE0, 0xFF46C98B, 0xFFFF9BD2};
    int cols = 14, rows = 8, cur, still;
    float cell, gx, gy, think = 1, idle;
    int[] g, own;
    final int[] cc = new int[4];
    final float[] pop = new float[4];

    protected void init() {
        limit = 130;
        cell = Math.min((aw - 20) / cols, (ah - 20) / rows);
        gx = cx - cols * cell / 2;
        gy = cy - rows * cell / 2 + 6;
        g = new int[cols * rows];
        own = new int[cols * rows];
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

    int home(int i) {
        return (i == 0 || i == 3 ? 0 : cols - 1) + (i == 0 || i == 2 ? rows - 1 : 0) * cols;
    }

    boolean taken(int col) {
        for (int i = 0; i < n; i++) if (cc[i] == col) return true;
        return false;
    }

    int area(int i) {
        int q = 0;
        for (int o : own) if (o == i + 1) q++;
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
                won++;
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
        int kc = cc[i], w = soak(i, col);
        System.arraycopy(keep, 0, own, 0, own.length);
        System.arraycopy(kg, 0, g, 0, g.length);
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
        snd(w > 5 ? Sfx.SPLASH : Sfx.POP);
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

    int best(int i, float noise) {
        int b = -1;
        float bv = -1;
        for (int k = 0; k < 6; k++) if (!taken(k)) {
            float v = worth(i, k) + rnd.nextFloat() * noise;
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
        idle += dt;
        if (idle > 7) play(best(cur, 0));
    }

    public void draw(Canvas c) {
        bg(c, W, H, mix(COL[cur], 0xFF2B1B3D, 0.55f));
        obox(c, gx - 8, gy - 8, gx + cols * cell + 8, gy + rows * cell + 8, 14, 0xFF2B1B3D);
        for (int k = 0; k < g.length; k++) {
            float l = gx + k % cols * cell, u = gy + k / cols * cell;
            boolean mine = own[k] == cur + 1, dull = own[k] == 0 && taken(g[k]);
            if (own[k] > 0) rect(c, l, u, l + cell, u + cell, IC[g[k]]);
            else box(c, l + 3, u + 3, l + cell - 3, u + cell - 3, 10, dull ? mix(IC[g[k]], 0xFF2B1B3D, 0.6f) : IC[g[k]]);
            if (own[k] > 0) {
                int o = own[k];
                float w = mine ? 7 : 5;
                int col = mine ? WHITE : INK;
                if (k % cols > 0 && own[k - 1] != o) line(c, l, u, l, u + cell, w, col);
                if (k % cols < cols - 1 && own[k + 1] != o) line(c, l + cell, u, l + cell, u + cell, w, col);
                if (k / cols > 0 && own[k - cols] != o) line(c, l, u, l + cell, u, w, col);
                if (k / cols < rows - 1 && own[k + cols] != o) line(c, l, u + cell, l + cell, u + cell, w, col);
            }
        }
        for (int i = 0; i < n; i++) {
            int k = home(i);
            critter(c, i, gx + (k % cols + 0.5f) * cell, gy + (k / cols + 0.5f) * cell, cell * 0.4f + (pop[i] > 0 ? 8 : 0) + (i == cur ? sin(time * 7) * 3 : 0), 0, 0, pop[i] > 0 ? HAPPY : CALM);
        }
        if (idle > 3) box(c, gx, gy - 24, gx + cols * cell * (1 - idle / 7), gy - 16, 4, COL[cur]);
        for (int i = 0; i < n; i++) if (i == cur) {
            float x = cornerX(i) == 0 ? 62 : W - 62, y = cornerY(i) == 0 ? 214 : H - 214;
            otext(c, "GO!", x, y, 44, COL[i]);
        }
    }
}
