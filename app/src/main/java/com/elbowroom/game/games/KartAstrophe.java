package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Shopping cart grand prix. Holding pulls you to the inside of the bend, letting go drifts you out. */
public class KartAstrophe extends MiniGame {
    static final int S = 240, LAPS = 5, ITEMS = 12;
    static final float HALF = 74;
    /** Centre line, its unit normal (pointing inwards) and the distance from the start. */
    final float[] tx = new float[S + 1], ty = new float[S + 1], nx = new float[S + 1], ny = new float[S + 1], len = new float[S + 1], bend = new float[S + 1];
    final float[] s = new float[4], d = new float[4], vd = new float[4], v = new float[4], boost = new float[4], spin = new float[4], when = new float[4], want = new float[4], tilt = new float[4];
    final int[] place = new int[4];
    int home;
    /** Things on the road: 0 boost pad, 1 oil, 2 crate, 3 bananas. */
    final float[] is = new float[ITEMS], id = new float[ITEMS], gone = new float[ITEMS];
    final int[] ik = new int[ITEMS];
    float total;

    protected boolean sameScenery() {
        return false;
    }

    protected void init() {
        theme = Scene.CITY;
        limit = 60;
        float ph = rr(0, 6.28f), rx = aw / 2 - 96, ry = ah / 2 - 84, dent = rr(0.05f, 0.11f);
        for (int k = 0; k <= S; k++) {
            float a = k * 6.28319f / S, r = 1 - dent + dent * cos(a * 3 + ph);
            tx[k] = cx + cos(a) * rx * r;
            ty[k] = cy + sin(a) * ry * r;
        }
        for (int k = 0; k <= S; k++) {
            int p = (k + S - 1) % S, q = (k + 1) % S;
            float dx = tx[q] - tx[p], dy = ty[q] - ty[p], l = dist(0, 0, dx, dy);
            nx[k] = -dy / l;
            ny[k] = dx / l;
            if (k > 0) len[k] = len[k - 1] + dist(tx[k], ty[k], tx[k - 1], ty[k - 1]);
        }
        total = len[S];
        for (int k = 0; k <= S; k++) bend[k] = adiff(ang(ny[(k + 6) % S], -nx[(k + 6) % S]), ang(ny[k], -nx[k]));
        int turn = ri(n);
        for (int i = 0; i < n; i++) {
            s[i] = -34;
            d[i] = 0.64f * (n == 1 ? 0 : ((i + turn) % n) * 2f / (n - 1) - 1);
            place[i] = -1;
        }
        for (int k = 0; k < ITEMS; k++) {
            is[k] = total * (k + 0.8f) / ITEMS + rr(-20, 20);
            id[k] = rr(-0.62f, 0.62f);
            ik[k] = k % 3 == 0 ? 0 : k % 3 == 1 ? 1 + ri(3) : chance(0.5f) ? 0 : 1 + ri(3);
        }
    }

    /** Index of the piece of road at distance q. */
    int at(float q) {
        q = (q % total + total) % total;
        int lo = 0, hi = S;
        while (hi - lo > 1) {
            int m = (lo + hi) / 2;
            if (len[m] <= q) lo = m;
            else hi = m;
        }
        return lo;
    }

    float wx(float q, float o) {
        int k = at(q);
        float f = ((q % total + total) % total - len[k]) / (len[k + 1] - len[k]);
        return tx[k] + (tx[k + 1] - tx[k]) * f + nx[k] * o * HALF;
    }

    float wy(float q, float o) {
        int k = at(q);
        float f = ((q % total + total) % total - len[k]) / (len[k + 1] - len[k]);
        return ty[k] + (ty[k + 1] - ty[k]) * f + ny[k] * o * HALF;
    }

    protected void press(int i) {
        snd(Sfx.SLIDE);
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] <= 0) {
            bt[i] = 0.12f + (1 - sk[i]) * 0.3f;
            float goal = 0.35f * sk[i], near = 330;
            for (int k = 0; k < ITEMS; k++) {
                float a = (is[k] - s[i]) % total;
                if (a < 0) a += total;
                if (a > near || gone[k] > 0) continue;
                near = a;
                goal = ik[k] == 0 ? id[k] : id[k] > d[i] ? Math.max(-0.7f, id[k] - 0.62f) : Math.min(0.7f, id[k] + 0.62f);
            }
            want[i] = goal + err(i, 0.3f);
        }
        btn(i, d[i] + vd[i] * 0.28f < want[i]);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            boost[i] -= dt;
            spin[i] -= dt;
            boolean in = held[i] && place[i] < 0 && spin[i] <= 0;
            if (spin[i] <= 0) vd[i] += (in ? 6.4f : -5.2f) * dt;
            vd[i] *= (float) Math.exp(-2.4f * dt);
            d[i] += vd[i] * dt;
            tilt[i] += ((in ? 1 : -1) * 14 - tilt[i]) * Math.min(1, dt * 8);
            float top = place[i] >= 0 ? 90 : spin[i] > 0 ? 60 : boost[i] > 0 ? 500 : 318;
            if (Math.abs(d[i]) > 0.8f) {
                // Scraping along the kerb costs speed.
                d[i] = Math.signum(d[i]) * 0.8f;
                if (Math.abs(vd[i]) > 1) snd(Sfx.LAND);
                vd[i] *= -0.3f;
                top *= 0.62f;
                if (chance(0.4f)) fx.puff(wx(s[i], d[i]), wy(s[i], d[i]), 0xCCD8C8A8);
            }
            // Nobody is ever hopelessly behind.
            float lead = -1e9f;
            for (int j = 0; j < n; j++) lead = Math.max(lead, s[j]);
            top *= 1 + clamp((lead - s[i]) / 4200, 0, 0.13f);
            v[i] += (top - v[i]) * Math.min(1, dt * (boost[i] > 0 ? 5 : 1.8f));
            // The inside of the bend is shorter.
            float b = bend[at(s[i])] / 6 * S / total;
            s[i] += v[i] * dt / Math.max(0.6f, 1 - d[i] * HALF * b);
            if (boost[i] > 0) fx.puff(wx(s[i] - 24, d[i]), wy(s[i] - 24, d[i]), chance(0.5f) ? 0xFFFFC23A : 0xFFFF7A3D);
            score[i] = Math.max(0, s[i] / total);
            if (place[i] < 0 && s[i] >= LAPS * total) {
                place[i] = home++;
                when[i] = t;
                fx.party(wx(s[i], d[i]), wy(s[i], d[i]), 26);
                fx.say(wx(s[i], d[i]), wy(s[i], d[i]) - 50, place[i] == 0 ? "WINNER!" : "FINISH!", 36, GOLD);
                snd(place[i] == 0 ? Sfx.APPLAUSE : Sfx.WIN);
                held[i] = false;
            }
        }
        for (int k = 0; k < ITEMS; k++) {
            gone[k] -= dt;
            if (gone[k] > 0) continue;
            for (int i = 0; i < n; i++) {
                float a = Math.abs((is[k] - s[i]) % total);
                a = Math.min(a, total - a);
                if (place[i] >= 0 || a > 28 || Math.abs(id[k] - d[i]) > 0.36f) continue;
                float x = wx(s[i], d[i]), y = wy(s[i], d[i]);
                if (ik[k] == 0) {
                    if (boost[i] < 0.6f) {
                        snd(Sfx.POWER);
                        fx.wave(x, y, 70, GOLD);
                    }
                    boost[i] = 1.1f;
                } else if (spin[i] <= 0) {
                    gone[k] = ik[k] == 1 ? 1 : 7;
                    spin[i] = ik[k] == 1 ? 0.75f : 0.55f;
                    v[i] *= 0.35f;
                    boost[i] = 0;
                    snd(ik[k] == 2 ? Sfx.CRASH : ik[k] == 1 ? Sfx.SLIDE : Sfx.BOING);
                    fx.burst(x, y, ik[k] == 1 ? 0xFF4A3F68 : ik[k] == 2 ? 0xFFC98F55 : GOLD, 14, 300);
                    fx.punch = Math.max(fx.punch, 0.3f);
                    if (human[i] && !mute) Sfx.vibrate(30);
                }
            }
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < i; j++) {
            float a = s[i] - s[j];
            a -= Math.round(a / total) * total;
            float o = d[i] - d[j];
            if (Math.abs(a) > 44 || Math.abs(o) > 0.5f || place[i] >= 0 || place[j] >= 0) continue;
            float q = o >= 0 ? 1 : -1;
            vd[i] += q * 9 * dt * 4;
            vd[j] -= q * 9 * dt * 4;
            if (chance(0.1f)) snd(Sfx.METAL);
        }
        if (home >= n || home > 0 && home >= n - 1 && t > when[first()] + 5) finish();
    }

    int first() {
        for (int i = 0; i < n; i++) if (place[i] == 0) return i;
        return 0;
    }

    @Override
    public float rankValue(int i) {
        return place[i] >= 0 ? 1000 - place[i] : score[i];
    }

    @Override
    public String scoreText(int i) {
        return place[i] >= 0 ? "OK" : Math.min(LAPS, 1 + (int) score[i]) + "/" + LAPS;
    }

    void road(Canvas c, float w, int col) {
        // Long strides are enough for wide lines, and three times faster to paint.
        for (int k = 0; k < S; k += 3) line(c, tx[k], ty[k], tx[k + 3], ty[k + 3], w, col);
    }

    protected void scenery(Canvas c) {
        bg(c, W, H, 0xFF8FDC74, 0xFF4F9F4A);
        java.util.Random r = new java.util.Random(7);
        for (int k = 0; k < 130; k++) {
            float x = r.nextFloat() * W, y = r.nextFloat() * H;
            for (int q = -1; q <= 1; q++) line(c, x, y, x + q * 4, y - 9, 2.6f, 0x662F7A35);
        }
        Scene.grass(c, 0, 0, W, H, 60, 0xFF6FBC5E, r);
        Scene.skin(c, Scene.GRASS, 0, 0, W, H, 0);
        for (int k = 0; k < S; k += 8) glow(c, tx[k], ty[k] + 14, HALF + 40, 0x44000000);
        road(c, HALF * 2 + 34, 0xFF33264F);
        for (int k = 0; k < S; k += 3) line(c, tx[k], ty[k], tx[k + 3], ty[k + 3], HALF * 2 + 24, k / 3 % 2 == 0 ? 0xFFFF5F6D : WHITE);
        road(c, HALF * 2 + 4, 0xFF6A6488);
        road(c, HALF * 2 - 22, 0xFF787299);
        // asphalt: grit, tyre marks, cracks
        for (int k = 0; k < 4200; k++) {
            float q = r.nextFloat() * total, o = r.nextFloat() * 1.8f - 0.9f;
            circ(c, wx(q, o), wy(q, o), 0.8f + r.nextFloat(), k % 3 == 0 ? 0x44FFFFFF : 0x44201838);
        }
        for (int e = -1; e <= 1; e += 2) for (float q = 0; q < total; q += 12) if ((int) (q / 170) % 3 != 0) line(c, wx(q, e * 0.26f), wy(q, e * 0.26f), wx(q + 12, e * 0.26f), wy(q + 12, e * 0.26f), 5, 0x33180F28);
        for (int k = 0; k < S; k += 6) line(c, tx[k], ty[k], tx[k + 3], ty[k + 3], 5, 0x88FFFFFF);
        // chequered line
        for (int a = 0; a < 10; a++) for (int b = 0; b < 2; b++) {
            float o = -0.9f + a * 0.2f;
            circ(c, wx(b * 13 - 6, o), wy(b * 13 - 6, o), 8, (a + b) % 2 == 0 ? WHITE : INK);
        }
        // the infield and the corners
        Scene.house(c, cx - 90, cy + 40, 0.9f, 0xFFFFD9A0, 0xFFE8604F, false);
        obox(c, cx + 20, cy - 44, cx + 190, cy + 40, 8, 0xFF5FB4FF);
        gbox(c, cx + 20, cy - 44, cx + 190, cy - 14, 6, 0xFFFF7F8F, 0xFFD8405A);
        text(c, "MEGA MART", cx + 105, cy - 29, fit("MEGA MART", 22, 150), WHITE);
        for (int k = 0; k < 3; k++) box(c, cx + 34 + k * 50, cy - 2, cx + 74 + k * 50, cy + 30, 4, 0xFFDDF3FF);
        for (int k = 0; k < 4; k++) {
            Scene.tree(c, k % 2 == 0 ? 70 : W - 70, k < 2 ? 268 : 500, 0.9f, 0xFF4FA850);
            Scene.bush(c, k % 2 == 0 ? 150 : W - 150, k < 2 ? 60 : H - 30, 0.7f, 0xFF57B257);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < ITEMS; k++) {
            if (gone[k] > 0 && ik[k] != 1) continue;
            float x = wx(is[k], id[k]), y = wy(is[k], id[k]);
            int q = at(is[k]);
            float a = ang(ny[q], -nx[q]);
            if (ik[k] == 0) {
                glow(c, x, y, 54, 0x99FFE27A);
                c.save();
                c.rotate(a * 57.3f, x, y);
                obox(c, x - 26, y - 22, x + 26, y + 22, 7, 0xFF3FB8FF);
                for (int z = 0; z < 2; z++) {
                    float o = (time * 40 + z * 24) % 48 - 24;
                    arrow(c, x + o * 0.7f, y, 12, 0, alpha(WHITE, 1 - Math.abs(o) / 30));
                }
                c.restore();
            } else if (ik[k] == 1) {
                oval(c, x, y, 30, 22, 0xFF2A2440);
                oval(c, x + 12, y + 10, 14, 9, 0xFF2A2440);
                oval(c, x - 8, y - 6, 12, 6, 0x55B9A8FF);
            } else if (ik[k] == 2) Scene.crate(c, x, y, 20);
            else for (int z = 0; z < 3; z++) {
                arc(c, x + z * 4 - 4, y - 10, 17, 20 + z * 22, 90, 10, INK);
                arc(c, x + z * 4 - 4, y - 10, 17, 20 + z * 22, 90, 6, 0xFFFFD83F);
            }
        }
        // the ones further down the screen are drawn on top
        boolean[] done0 = new boolean[4];
        for (int z = 0; z < n; z++) {
            int i = -1;
            for (int j = 0; j < n; j++) if (!done0[j] && (i < 0 || wy(s[j], d[j]) < wy(s[i], d[i]))) i = j;
            done0[i] = true;
            cart(c, i);
        }
    }

    void cart(Canvas c, int i) {
        float x = wx(s[i], d[i]), y = wy(s[i], d[i]);
        int q = at(s[i]);
        float a = ang(ny[q], -nx[q]) * 57.3f + tilt[i] + (spin[i] > 0 ? spin[i] * 720 : 0);
        if (boost[i] > 0) glow(c, x, y, 90, 0xAAFFB04F);
        shadow(c, x, y + 20, 42);
        c.save();
        c.rotate(a, x, y);
        for (int e = -1; e <= 1; e += 2) for (int f = -1; f <= 1; f += 2) obox(c, x + e * 19 - 7, y + f * 22 - 4, x + e * 19 + 7, y + f * 22 + 4, 3, 0xFF4A4468);
        obox(c, x - 27, y - 19, x + 31, y + 19, 7, DARK[i]);
        for (int e = -2; e <= 2; e++) line(c, x + e * 11, y - 16, x + e * 11, y + 16, 2.6f, light(COL[i], 0.4f));
        for (int e = -1; e <= 1; e++) line(c, x - 24, y + e * 11, x + 28, y + e * 11, 2.6f, light(COL[i], 0.4f));
        line(c, x - 36, y - 16, x - 36, y + 16, 9, INK);
        line(c, x - 36, y - 16, x - 36, y + 16, 5, COL[i]);
        c.restore();
        float hop = Math.abs(sin(time * 19 + i)) * 3;
        critter(c, i, x, y - 13 - hop, 23, cos(a / 57.3f), sin(a / 57.3f), spin[i] > 0 ? DIZZY : boost[i] > 0 ? HAPPY : CALM, 1, 1, tilt[i] * 0.6f);
    }
}
