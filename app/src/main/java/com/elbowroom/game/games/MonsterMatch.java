package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Turn over two cards. A pair is yours and you go again. The golden pair counts three. */
public class MonsterMatch extends MiniGame {
    int cols = 6, rows = 3, cur, one = -1, two = -1, left, streak;
    final int M = 18;
    final int[] card = new int[M], own = new int[M];
    final float[] open = new float[M];
    /** What each robot remembers: seen[i][k] is how sure it is of card k. */
    final float[][] seen = new float[4][M];
    final Look[] face = new Look[9];
    float cw, ch, gx, gy, wait, think = 1, idle;

    protected void init() {
        theme = Scene.FAIR;
        limit = 160;
        ch = Math.min((ah - 40) / rows, 200);
        cw = Math.min(ch * 0.82f, (aw - 60) / cols);
        gx = cx - cols * cw / 2;
        gy = cy - rows * ch / 2 + 6;
        for (int k = 0; k < 9; k++) {
            boolean same = true;
            while (same) {
                face[k] = Look.random(rnd, Look.HATS, 8);
                face[k].color = (k * 3 + 1) % Look.PAINT.length;
                same = false;
                for (int q = 0; q < k; q++) same |= face[q].hat == face[k].hat;
            }
        }
        for (int k = 0; k < M; k++) card[k] = k / 2;
        for (int k = M - 1; k > 0; k--) {
            int j = ri(k + 1), v = card[k];
            card[k] = card[j];
            card[j] = v;
        }
        left = M;
        cur = ri(n);
    }

    @Override
    public int turn() {
        return cur;
    }

    float kx(int k) { return gx + (k % cols + 0.5f) * cw; }

    float ky(int k) { return gy + (k / cols + 0.5f) * ch; }

    void flip(int k) {
        if (own[k] > 0 || k == one || two >= 0) return;
        snd(Sfx.CARD);
        idle = 0;
        for (int i = 0; i < n; i++) seen[i][k] = 0.55f + sk[i] * 0.45f;
        if (one < 0) {
            one = k;
            think = rr(0.5f, 0.9f);
            return;
        }
        two = k;
        wait = card[one] == card[two] ? 0.6f : 1.25f;
    }

    @Override
    protected void tap(float x, float y) {
        if (!human[cur] || two >= 0) return;
        for (int k = 0; k < M; k++) if (Math.abs(x - kx(k)) < cw / 2 && Math.abs(y - ky(k)) < ch / 2) {
            flip(k);
            return;
        }
    }

    boolean knows(int i, int k) {
        return own[k] == 0 && rnd.nextFloat() < seen[i][k];
    }

    int choose(int i) {
        if (one >= 0) {
            for (int k = 0; k < M; k++) if (k != one && card[k] == card[one] && knows(i, k)) return k;
        } else for (int a = 0; a < M; a++) for (int b = 0; b < a; b++) if (card[a] == card[b] && knows(i, a) && knows(i, b)) return a;
        // Something nobody has looked at yet, if possible.
        for (int tries = 0; tries < 60; tries++) {
            int k = ri(M);
            if (own[k] == 0 && k != one && (seen[i][k] <= 0 || tries > 30)) return k;
        }
        for (int k = 0; k < M; k++) if (own[k] == 0 && k != one) return k;
        return 0;
    }

    protected void bot(int i, float dt) {
        if (i != cur || two >= 0) return;
        think -= dt;
        if (think <= 0) flip(choose(i));
    }

    protected void update(float dt) {
        for (int k = 0; k < M; k++) {
            float want = own[k] > 0 || k == one || k == two ? 1 : 0;
            open[k] += clamp(want - open[k], -dt * 5, dt * 5);
        }
        if (two >= 0) {
            wait -= dt;
            if (wait > 0) return;
            if (card[one] == card[two]) {
                own[one] = own[two] = cur + 1;
                left -= 2;
                streak++;
                float mx = (kx(one) + kx(two)) / 2, my = (ky(one) + ky(two)) / 2;
                gain(cur, card[one] == 0 ? 3 : 1, mx, my);
                snd(card[one] == 0 ? Sfx.TILL : Sfx.BELL);
                for (int q = 0; q < 2; q++) fx.burst(kx(q == 0 ? one : two), ky(q == 0 ? one : two), COL[cur], 14, 320);
            } else {
                snd(Sfx.SLIDE);
                streak = 0;
                cur = (cur + 1) % n;
                // Memories fade.
                for (int i = 0; i < n; i++) for (int k = 0; k < M; k++) seen[i][k] *= 0.9f + sk[i] * 0.1f;
            }
            one = two = -1;
            think = rr(0.6f, 1.1f);
            idle = 0;
            if (left == 0) finish();
            return;
        }
        idle += dt;
        if (idle > 7) flip(choose(cur));
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        slab(c, gx - 22, gy - 20, gx + cols * cw + 22, gy + rows * ch + 14, 26, 13, 0xFF3FA878);
        box(c, gx - 12, gy - 10, gx + cols * cw + 12, gy + rows * ch + 4, 18, 0x33104030);
    }

    public void draw(Canvas c) {
        glow(c, spawnX(cur, 0.97f), spawnY(cur, 0.62f), 260, alpha(COL[cur], 0.7f));
        for (int k = 0; k < M; k++) {
            float x = kx(k), y = ky(k), w = Math.abs(cos(open[k] * 3.1416f)), hw = (cw / 2 - 7) * Math.max(0.04f, w), hh = ch / 2 - 8, up = sin(open[k] * 3.1416f) * 12;
            boolean front = open[k] > 0.5f;
            int o = own[k] - 1;
            y -= up;
            if (o < 0) glow(c, x, y + hh * 0.7f + up, hw * 1.4f, 0x55103020);
            box(c, x - hw - 4, y - hh - 4, x + hw + 4, y + hh + 8, 14, INK);
            if (front) {
                boolean au = card[k] == 0;
                gbox(c, x - hw, y - hh, x + hw, y + hh, 11, o >= 0 ? light(COL[o], 0.3f) : au ? 0xFFFFF0A8 : WHITE, o >= 0 ? COL[o] : au ? GOLD : 0xFFDCE4F4);
                c.save();
                c.scale(Math.max(0.05f, w), 1, x, y);
                if (au) for (int q = 0; q < 4; q++) star(c, x + (q % 2 == 0 ? -1 : 1) * (cw / 2 - 22), y + (q < 2 ? -1 : 1) * (hh - 15), 8, time * 2, WHITE);
                Look.draw(c, face[card[k]], x, y + ch * 0.1f, Math.min(cw * 0.27f, ch * 0.24f), 0, 0, o >= 0 ? HAPPY : CALM);
                c.restore();
            } else {
                gbox(c, x - hw, y - hh, x + hw, y + hh, 11, 0xFF9A7BFF, 0xFF6A48D8);
                c.save();
                c.scale(Math.max(0.05f, w), 1, x, y);
                frame(c, x - cw / 2 + 15, y - hh + 8, x + cw / 2 - 15, y + hh - 8, 8, 4, 0x66FFFFFF);
                otext(c, "?", x, y, ch * 0.42f, 0xFFFFE9A8);
                c.restore();
            }
        }
        if (idle > 3 && two < 0) gbox(c, gx, gy - 34, gx + Math.max(12, cols * cw * (1 - idle / 7)), gy - 25, 5, LIGHT[cur], COL[cur]);
        float bx = spawnX(cur, 0.97f), by = spawnY(cur, 0.62f);
        shadow(c, bx, by + 40, 44);
        critter(c, cur, bx, by, 40 + sin(time * 6) * 2, clamp((cx - bx) / 100, -1, 1), 0, streak > 0 ? HAPPY : CALM);
    }
}
