package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Dogfight in three dimensions over an endless land: the world wraps round, so nobody ever leaves it. */
public class SkyAces extends BigGame {
    static final int F = 8;
    static final float WS = 5200, LOW = 70, HIGH = 1000;
    static final int GOAL = 10, HUNT = 25;
    static final int[] FOG = {0xFFBFE6FA, 0xFFF0B888, 0xFFE88A8A}, SKY = {0xFF2F86E0, 0xFF6A5AB8, 0xFF3A2A78};
    final float[] x = new float[F], y = new float[F], z = new float[F], h = new float[F], climb = new float[F], roll = new float[F], v = new float[F], hp = new float[F], cool = new float[F], heat = new float[F], dead = new float[F], safe = new float[F], barrel = new float[F], barrelCool = new float[F], lock = new float[F], hurt = new float[F], mark = new float[F], mx = new float[F], my = new float[F],
            think = new float[F], evade = new float[F], flash = new float[F];
    final int[] frags = new int[F], rockets = new int[F], foe = new int[F], by = new int[F], goalB = new int[F];
    final boolean[] trig = new boolean[F], jam = new boolean[F];
    final Look[] look = new Look[F];
    final int[] points = new int[F];
    float clock = 240;

    static final int B = 120;
    final float[] bx = new float[B], by0 = new float[B], bz = new float[B], bvx = new float[B], bvy = new float[B], bvz = new float[B], bl = new float[B];
    final int[] bo = new int[B], bk = new int[B], bt = new int[B];
    static final int X = 70;
    final float[] ex = new float[X], ey = new float[X], ez = new float[X], et = new float[X], el = new float[X], er = new float[X];
    final int[] ec = new int[X];
    int en;
    /** Balloons: 0 target, 1 repair, 2 rockets. */
    static final int A = 34;
    final float[] ax0 = new float[A], ay0 = new float[A], az0 = new float[A], gone = new float[A];
    final int[] ak = new int[A];
    /** Things on the ground: position, height, kind. */
    static final int D = 90;
    final float[] dx0 = new float[D], dy0 = new float[D], dh = new float[D];
    final int[] dk = new int[D];
    static final int C0 = 26;
    final float[] cx0 = new float[C0], cy0 = new float[C0], cz0 = new float[C0];
    final String[] feed = new String[3];
    final int[] feedCol = new int[3];
    float feedT;

    public SkyAces() {
        split = true;
        labelA = "FIRE";
        labelB = "BARREL ROLL";
    }

    protected void init() {
        for (int i = 0; i < F; i++) {
            look[i] = i < n ? Look.of[i] : Look.random(rnd, Look.HATS, Look.EXTRAS);
            if (i >= n) look[i].color = (i * 3 + 1) % Look.PAINT.length;
            born(i);
            foe[i] = by[i] = goalB[i] = -1;
        }
        java.util.Random r = new java.util.Random(level + 3);
        for (int k = 0; k < D; k++) {
            dx0[k] = r.nextFloat() * WS;
            dy0[k] = r.nextFloat() * WS;
            dk[k] = r.nextInt(3);
            dh[k] = level == 0 ? 90 + r.nextFloat() * 60 : level == 1 ? dk[k] == 0 ? 300 + r.nextFloat() * 330 : 90 : dk[k] < 2 ? 210 + r.nextFloat() * 380 : 60;
            if (level == 0) for (int q = 0; q < 40 && !onLand(dx0[k], dy0[k]); q++) {
                dx0[k] = r.nextFloat() * WS;
                dy0[k] = r.nextFloat() * WS;
            }
        }
        for (int k = 0; k < C0; k++) {
            cx0[k] = rr(0, WS);
            cy0[k] = rr(0, WS);
            cz0[k] = rr(430, 900);
        }
        for (int k = 0; k < A; k++) balloon(k, stage == 2 ? k % 9 == 0 ? 1 : k % 9 == 1 ? 2 : 0 : k < 14 ? k % 2 + 1 : -1);
        paintLand();
        for (int k = 0; k < 4; k++) camH[k] = Float.NaN;
    }

    static final float[][] ISLE = {{900, 900, 620}, {2600, 700, 420}, {4100, 1300, 700}, {1500, 2600, 540}, {3200, 2900, 780}, {600, 4200, 560}, {2300, 4400, 480}, {4500, 4300, 520}};

    static boolean onLand(float px, float py) {
        for (float[] q : ISLE) if (dist(px, py, q[0], q[1]) < q[2] * 0.75f) return true;
        return false;
    }

    void balloon(int k, int kind) {
        ak[k] = kind;
        ax0[k] = rr(0, WS);
        ay0[k] = rr(0, WS);
        az0[k] = rr(220, 760);
        gone[k] = kind < 0 ? 1e9f : 0;
    }

    void born(int i) {
        float best = -1;
        for (int q = 0; q < 12; q++) {
            float px = rr(0, WS), py = rr(0, WS), d = 1e9f;
            for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && hp[j] > 0) d = Math.min(d, dist(0, 0, wrap(px - x[j]), wrap(py - y[j])));
            if (d > best) {
                best = d;
                x[i] = px;
                y[i] = py;
            }
        }
        z[i] = rr(380, 620);
        h[i] = rr(-3, 3);
        climb[i] = roll[i] = heat[i] = lock[i] = barrel[i] = 0;
        v[i] = 430;
        hp[i] = 100;
        dead[i] = 0;
        safe[i] = 2;
        rockets[i] = 1;
        jam[i] = false;
        camSnap[Math.min(3, i)] = i < 4;
    }

    final boolean[] camSnap = new boolean[4];

    static float wrap(float d) {
        d %= WS;
        return d > WS / 2 ? d - WS : d < -WS / 2 ? d + WS : d;
    }

    boolean friends(int i, int j) {
        return stage == 1 && i % 2 == j % 2;
    }

    // ---------------------------------------------------------------- fight

    protected void pressB(int i, boolean dn) {
        if (dn) spin(i);
    }

    void spin(int i) {
        if (barrelCool[i] > 0 || dead[i] > 0) return;
        barrel[i] = 0.55f;
        barrelCool[i] = 2.2f;
        safe[i] = Math.max(safe[i], 0.55f);
        near(Sfx.WHOOSH, i, 1);
    }

    protected float ready(int i, int k) {
        return k == 1 ? 1 - clamp(barrelCool[i] / 2.2f, 0, 1) : jam[i] ? 0.02f : 1 - clamp(heat[i], 0, 0.98f);
    }

    void near(int id, int i, float p) {
        float d = 1e9f;
        for (int k = 0; k < n; k++) if (human[k] || !human[0]) d = Math.min(d, dist(0, 0, wrap(x[i] - x[k]), wrap(y[i] - y[k])));
        float q = clamp(1.05f - d / 1500, 0, 1);
        if (q > 0.05f && !mute) Sfx.play(id, q * (d < 1 ? 0.8f : 0.6f), p);
    }

    /** The enemy closest to the nose within the cone, or -1. */
    int ahead(int i, float cone, float range) {
        int b0 = -1;
        float best = cone;
        for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !friends(i, j)) {
            float ddx = wrap(x[j] - x[i]), ddy = wrap(y[j] - y[i]), d = dist(0, 0, ddx, ddy);
            if (d > range || d < 30) continue;
            float off = Math.abs(adiff(ang(ddx, ddy), h[i])) + Math.abs((float) Math.atan2(z[j] - z[i], d) - pitch(i)) * 0.8f;
            if (off < best) {
                best = off;
                b0 = j;
            }
        }
        return b0;
    }

    float pitch(int i) {
        return climb[i] * 0.5f;
    }

    void fire(int i) {
        cool[i] = 0.085f;
        heat[i] += 0.055f;
        flash[i] = 0.05f;
        if (heat[i] >= 1) {
            jam[i] = true;
            if (i < n && human[i]) snd(Sfx.BUZZ);
        }
        float a0 = h[i] + rr(-0.012f, 0.012f), p = pitch(i) + rr(-0.012f, 0.012f);
        int j = ahead(i, 0.24f, 1300);
        if (j >= 0) {
            // The guns converge a little towards what is in front of them.
            float d = dist(0, 0, wrap(x[j] - x[i]), wrap(y[j] - y[i])), lead = d / 2100;
            float tx = wrap(x[j] - x[i]) + cos(h[j]) * v[j] * lead, ty = wrap(y[j] - y[i]) + sin(h[j]) * v[j] * lead;
            float k = i < n && human[i] ? 0.75f : 0.35f + skill(i) * 0.3f;
            a0 += adiff(ang(tx, ty), a0) * k;
            p += ((float) Math.atan2(z[j] - z[i], dist(0, 0, tx, ty)) - p) * k;
        } else {
            // balloons are helped as well
            for (int q = 0; q < A; q++) if (gone[q] <= 0) {
                float ddx = wrap(ax0[q] - x[i]), ddy = wrap(ay0[q] - y[i]), d = dist(0, 0, ddx, ddy);
                if (d > 1100 || Math.abs(adiff(ang(ddx, ddy), h[i])) > 0.16f) continue;
                float pp = (float) Math.atan2(az0[q] - z[i], d);
                if (Math.abs(pp - pitch(i)) > 0.3f) continue;
                a0 = ang(ddx, ddy);
                p = pp;
                break;
            }
        }
        for (int e = -1; e <= 1; e += 2) shot(i, 0, a0, p, 2100, 0.62f, e * 16, -1);
        near(Sfx.SHOT, i, 1.35f + rr(0, 0.1f));
    }

    void shot(int i, int kind, float a0, float p, float speed, float life, float side, int goal) {
        for (int k = 0; k < B; k++) if (bl[k] <= 0) {
            bk[k] = kind;
            bo[k] = i;
            bt[k] = goal;
            bl[k] = life;
            bx[k] = x[i] + cos(a0) * 40 - sin(a0) * side;
            by0[k] = y[i] + sin(a0) * 40 + cos(a0) * side;
            bz[k] = z[i] - 4;
            bvx[k] = cos(a0) * cos(p) * speed;
            bvy[k] = sin(a0) * cos(p) * speed;
            bvz[k] = sin(p) * speed;
            return;
        }
    }

    float skill(int i) {
        return i < n ? sk[i] : 0.3f + (i - n) * 0.1f;
    }

    void harm(int j, int who, float d) {
        if (safe[j] > 0 || dead[j] > 0 || overT >= 0) return;
        boolean person = j < n && human[j];
        if (person && !(who >= 0 && who < n && human[who])) d *= 0.55f;
        hp[j] -= d;
        hurt[j] = 1;
        by[j] = who;
        evade[j] = Math.max(evade[j], 1.2f);
        if (who >= 0) mark[who] = 1;
        if (person) {
            snd(Sfx.HIT);
            if (!mute) Sfx.vibrate(20);
        } else if (who >= 0 && who < n && human[who]) snd(Sfx.TICK);
        if (hp[j] > 0) return;
        fall(j, who);
    }

    void fall(int j, int who) {
        dead[j] = 2.8f;
        for (int k = 0; k < 9; k++) puff(x[j] + rr(-30, 30), y[j] + rr(-30, 30), z[j] + rr(-24, 24), rr(26, 60), rr(0.5f, 1), k % 3 == 0 ? 0xFFFFE27A : k % 3 == 1 ? 0xFFFF7A2E : 0xFF4A4250);
        near(Sfx.BOOM, j, 1);
        if (who >= 0 && who != j) {
            frags[who]++;
            points[who] += stage == 2 ? 2 : 1;
            deed(who, Progress.PLANES, 1);
            if (who < n && human[who]) snd(Sfx.COIN);
        } else points[j] = Math.max(0, points[j] - 1);
        if (j < n) snd(Sfx.VOICE + j);
        for (int k = 2; k > 0; k--) {
            feed[k] = feed[k - 1];
            feedCol[k] = feedCol[k - 1];
        }
        feed[0] = who < 0 || who == j ? Tr.f("# CRASHED", name(j)) : name(who) + "  \u2708  " + name(j);
        feedCol[0] = who >= 0 && who < n ? COL[who] : 0xFFFFFFFF;
        feedT = 4;
    }

    String name(int i) {
        return i < n ? Tr.t(NAME[i]) : Tr.t(Look.ANIMAL_NAME[look[i].animal]);
    }

    void puff(float px, float py, float pz, float r, float life, int col) {
        en = (en + 1) % X;
        ex[en] = px;
        ey[en] = py;
        ez[en] = pz;
        er[en] = r;
        et[en] = el[en] = life;
        ec[en] = col;
    }

    int team(int k) {
        int s = 0;
        for (int i = 0; i < F; i++) if (i % 2 == k) s += points[i];
        return s;
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (!human[i]) return;
        brain(i, dt);
        stick(i, mx[i], -my[i]);
        button(i, 0, trig[i]);
    }

    void brain(int i, float dt) {
        if (dead[i] > 0) return;
        float q = skill(i);
        think[i] -= dt;
        evade[i] -= dt;
        if (think[i] <= 0) {
            think[i] = rr(0.5f, 1.1f);
            float best = 1e9f;
            foe[i] = -1;
            for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !friends(i, j)) {
                float d = dist(0, 0, wrap(x[j] - x[i]), wrap(y[j] - y[i]));
                d *= 1 + 0.35f * Math.abs(adiff(ang(wrap(x[j] - x[i]), wrap(y[j] - y[i])), h[i]));
                // Do not all chase the same one.
                for (int k = 0; k < F; k++) if (k != i && foe[k] == j) d *= 1.35f;
                if (d < best) {
                    best = d;
                    foe[i] = j;
                }
            }
            goalB[i] = -1;
            if (stage == 2 || hp[i] < 45 || rockets[i] == 0 && chance(0.3f)) {
                best = stage == 2 ? 2200 : 900;
                for (int k = 0; k < A; k++) if (gone[k] <= 0) {
                    float d = dist(0, 0, wrap(ax0[k] - x[i]), wrap(ay0[k] - y[i])) * (1 + 0.4f * Math.abs(adiff(ang(wrap(ax0[k] - x[i]), wrap(ay0[k] - y[i])), h[i])));
                    if (d < best) {
                        best = d;
                        goalB[i] = k;
                    }
                }
            }
        }
        float tx = 0, ty = 0, tz = 420, off = 0;
        trig[i] = false;
        boolean gb = goalB[i] >= 0 && gone[goalB[i]] <= 0;
        if (gb) {
            int k = goalB[i];
            tx = wrap(ax0[k] - x[i]);
            ty = wrap(ay0[k] - y[i]);
            tz = az0[k];
        } else if (foe[i] >= 0) {
            int j = foe[i];
            float d = dist(0, 0, wrap(x[j] - x[i]), wrap(y[j] - y[i])), lead = d / 2100;
            tx = wrap(x[j] - x[i]) + cos(h[j]) * v[j] * lead;
            ty = wrap(y[j] - y[i]) + sin(h[j]) * v[j] * lead;
            tz = z[j];
        }
        float d = Math.max(1, dist(0, 0, tx, ty));
        off = adiff(ang(tx, ty), h[i]) + sin(t * 1.3f + i * 2) * (0.16f - q * 0.13f);
        float want = clamp((float) Math.atan2(tz - z[i], d) * 2, -1, 1);
        if (evade[i] > 0) {
            // somebody is behind: turn hard, roll sometimes
            mx[i] += ((i % 2 == 0 ? 1 : -1) - mx[i]) * Math.min(1, dt * 4);
            my[i] = sin(t * 2 + i) * 0.6f;
            if (chance(0.01f + q * 0.012f)) spin(i);
        } else {
            mx[i] += (clamp(off * 2.4f, -1, 1) - mx[i]) * Math.min(1, dt * (3 + q * 5));
            my[i] += (want - my[i]) * Math.min(1, dt * (3 + q * 5));
            float dp = (float) Math.atan2(tz - z[i], d) - pitch(i);
            trig[i] = d < (gb ? 700 : 850) && Math.abs(off) < 0.13f + 0.05f * (1 - q) && Math.abs(dp) < 0.2f && !jam[i] && heat[i] < 0.86f && (gb && ak[goalB[i]] == 0 || !gb);
        }
        // pull up in front of the ground and of towers
        if (z[i] < 190) my[i] = Math.max(my[i], 0.7f);
        for (int k = 0; k < D; k++) if (dh[k] > 200 && z[i] < dh[k] + 60) {
            float ddx = wrap(dx0[k] - x[i]), ddy = wrap(dy0[k] - y[i]), f0 = ddx * cos(h[i]) + ddy * sin(h[i]), s0 = ddy * cos(h[i]) - ddx * sin(h[i]);
            if (f0 > 0 && f0 < 520 && Math.abs(s0) < 100) mx[i] = s0 > 0 ? -1 : 1;
        }
    }

    // ---------------------------------------------------------------- time

    protected void update(float dt) {
        clocks(dt);
        clock -= dt;
        feedT -= dt;
        if (clock < 0) over();
        else if (clock < 10 && (int) clock != (int) (clock + dt)) snd(Sfx.HURRY);
        for (int i = 0; i < F; i++) plane(i, dt);
        for (int i = 0; i < F; i++) for (int j = 0; j < i; j++) if (dead[i] <= 0 && dead[j] <= 0 && Math.abs(z[i] - z[j]) < 34 && dist(0, 0, wrap(x[i] - x[j]), wrap(y[i] - y[j])) < 46 && safe[i] <= 0 && safe[j] <= 0) {
            harm(i, j, 40);
            harm(j, i, 40);
            z[i] += 40;
            z[j] -= 30;
        }
        for (int k = 0; k < B; k++) if (bl[k] > 0) missile(k, dt);
        for (int k = 0; k < X; k++) et[k] -= dt;
        for (int k = 0; k < A; k++) {
            if (gone[k] > 0) {
                gone[k] -= dt;
                if (gone[k] <= 0) balloon(k, ak[k]);
            } else az0[k] += sin(t + k) * 8 * dt;
        }
        for (int i = 0; i < n; i++) score[i] = stage == 1 ? team(i % 2) : points[i];
        int goal = stage == 2 ? HUNT : stage == 1 ? GOAL * 2 : GOAL;
        for (int i = 0; i < F; i++) if ((stage == 1 ? team(i % 2) : points[i]) >= goal) over();
    }

    void over() {
        if (overT < 0) finish();
    }

    void plane(int i, float dt) {
        cool[i] -= dt;
        safe[i] -= dt;
        barrel[i] -= dt;
        barrelCool[i] -= dt;
        flash[i] -= dt;
        hurt[i] = Math.max(0, hurt[i] - dt * 2);
        mark[i] = Math.max(0, mark[i] - dt * 5);
        if (dead[i] > 0) {
            dead[i] -= dt;
            z[i] = Math.max(20, z[i] - 220 * dt);
            if (chance(0.5f)) puff(x[i], y[i], z[i], rr(14, 28), 0.7f, 0xFF4A4250);
            if (dead[i] <= 0) born(i);
            return;
        }
        boolean me = i < n && human[i];
        if (me) {
            mx[i] = sx[i];
            my[i] = -sy[i];
            trig[i] = a[i];
        } else brain(i, dt);
        roll[i] += (clamp(mx[i], -1, 1) - roll[i]) * Math.min(1, dt * 6);
        climb[i] += (clamp(my[i], -1, 1) - climb[i]) * Math.min(1, dt * 5);
        h[i] += roll[i] * 1.55f * dt;
        // Diving is faster, climbing slower; a roll pushes forward.
        float want = 450 - climb[i] * 110 + (barrel[i] > 0 ? 230 : 0) + (!me ? skill(i) * 24 - 24 : 0);
        v[i] += (want - v[i]) * Math.min(1, dt * 1.6f);
        x[i] = (x[i] + cos(h[i]) * v[i] * dt + WS) % WS;
        y[i] = (y[i] + sin(h[i]) * v[i] * dt + WS) % WS;
        z[i] += sin(pitch(i)) * v[i] * 1.25f * dt;
        if (z[i] > HIGH) z[i] = HIGH;
        if (z[i] < LOW) {
            z[i] = LOW;
            if (climb[i] < -0.45f && safe[i] <= 0 && me) {
                hp[i] -= dt * 30;
                hurt[i] = Math.max(hurt[i], 0.4f);
                puff(x[i], y[i], 20, 22, 0.4f, level == 0 ? WHITE : 0xFFC8A080);
                if (hp[i] <= 0) {
                    fall(i, by[i] >= 0 && hurt[i] > 0.5f ? by[i] : -1);
                    return;
                }
            }
        }
        for (int k = 0; k < D; k++) if (dh[k] > 200 && z[i] < dh[k] && Math.abs(wrap(dx0[k] - x[i])) < 52 && Math.abs(wrap(dy0[k] - y[i])) < 52 && safe[i] <= 0) {
            hp[i] = 0;
            fall(i, -1);
            return;
        }
        heat[i] = Math.max(0, heat[i] - dt * (trig[i] && !jam[i] ? 0.12f : 0.5f));
        if (jam[i] && heat[i] < 0.25f) jam[i] = false;
        if (trig[i] && cool[i] <= 0 && !jam[i]) fire(i);
        // A rocket goes off by itself after a second of good aiming.
        int j = rockets[i] > 0 ? ahead(i, 0.3f, 1500) : -1;
        lock[i] = j >= 0 && trig[i] || j >= 0 && me ? lock[i] + dt : Math.max(0, lock[i] - dt * 2);
        if (lock[i] > 1.1f && trig[i] && j >= 0) {
            lock[i] = 0;
            rockets[i]--;
            shot(i, 1, h[i], pitch(i), 900, 3.2f, 0, j);
            near(Sfx.ROCKET, i, 1);
        }
        for (int k = 0; k < A; k++) if (gone[k] <= 0 && Math.abs(az0[k] - z[i]) < 62 && Math.abs(wrap(ax0[k] - x[i])) < 62 && Math.abs(wrap(ay0[k] - y[i])) < 62) burst(k, i);
        if (hp[i] < 40 && chance(0.25f)) puff(x[i] - cos(h[i]) * 30, y[i] - sin(h[i]) * 30, z[i], rr(9, 18), 0.8f, hp[i] < 20 ? 0xFF3A3440 : 0xFF9A94A0);
        if (me && (int) (t * 2.2f) != (int) ((t - dt) * 2.2f)) Sfx.play(Sfx.PLANE, mute ? 0 : 0.22f, 0.8f + v[i] / 2400);
    }

    void burst(int k, int i) {
        gone[k] = stage == 2 ? 5 : 12;
        for (int q = 0; q < 5; q++) puff(ax0[k] + rr(-20, 20), ay0[k] + rr(-20, 20), az0[k] + rr(-20, 20), rr(9, 18), 0.4f, ak[k] == 0 ? 0xFFFF5F8A : ak[k] == 1 ? 0xFF7CF29A : 0xFFFFD23F);
        near(Sfx.POP, i, 1);
        if (ak[k] == 1) {
            hp[i] = Math.min(100, hp[i] + 50);
            if (i < n && human[i]) snd(Sfx.HEAL);
        } else if (ak[k] == 2) {
            rockets[i] = Math.min(4, rockets[i] + 2);
            if (i < n && human[i]) snd(Sfx.RELOAD);
        } else {
            points[i]++;
            mark[i] = 1;
        }
    }

    void missile(int k, float dt) {
        bl[k] -= dt;
        if (bk[k] == 1) {
            int j = bt[k];
            if (j >= 0 && dead[j] <= 0) {
                float ddx = wrap(x[j] - bx[k]), ddy = wrap(y[j] - by0[k]), d = Math.max(1, dist(0, 0, ddx, ddy)), s = 950, q = Math.min(1, dt * (barrel[j] > 0 ? 0.2f : 3.6f));
                bvx[k] += (ddx / d * s - bvx[k]) * q;
                bvy[k] += (ddy / d * s - bvy[k]) * q;
                bvz[k] += ((z[j] - bz[k]) / d * s - bvz[k]) * q;
            }
            puff(bx[k], by0[k], bz[k], 11, 0.5f, 0xFFE8E4EC);
        }
        for (int s = 0; s < 2 && bl[k] > 0; s++) {
            bx[k] += bvx[k] * dt / 2;
            by0[k] += bvy[k] * dt / 2;
            bz[k] += bvz[k] * dt / 2;
            if (bz[k] < 10) {
                bl[k] = 0;
                break;
            }
            for (int j = 0; j < F; j++) if (j != bo[k] && dead[j] <= 0 && !friends(bo[k], j) && Math.abs(bz[k] - z[j]) < 32 && Math.abs(wrap(bx[k] - x[j])) < 36 && Math.abs(wrap(by0[k] - y[j])) < 36) {
                if (bk[k] == 1) {
                    for (int q = 0; q < 5; q++) puff(bx[k] + rr(-20, 20), by0[k] + rr(-20, 20), bz[k] + rr(-20, 20), rr(20, 40), 0.5f, q % 2 == 0 ? 0xFFFF8A2E : 0xFFFFE27A);
                    near(Sfx.BOOM, j, 1.2f);
                } else puff(bx[k], by0[k], bz[k], 9, 0.2f, 0xFFFFF0A0);
                harm(j, bo[k], bk[k] == 1 ? 55 : 7);
                bl[k] = 0;
                break;
            }
            if (bl[k] > 0 && bk[k] == 0) for (int q = 0; q < A; q++) if (gone[q] <= 0 && Math.abs(bz[k] - az0[q]) < 44 && Math.abs(wrap(bx[k] - ax0[q])) < 40 && Math.abs(wrap(by0[k] - ay0[q])) < 40) {
                burst(q, bo[k]);
                bl[k] = 0;
                break;
            }
        }
    }

    // ---------------------------------------------------------------- the land

    private void paintLand() {
        String id = "sky" + level;
        if (Terrain.holds(id)) return;
        Bitmap b = Bitmap.createBitmap(Terrain.SIZE, Terrain.SIZE, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float s = Terrain.SIZE / WS, keep = res;
        res = s;
        c.scale(s, s);
        java.util.Random r = new java.util.Random(level + 7);
        if (level == 0) {
            rect(c, 0, 0, WS, WS, 0xFF2F8FD8);
            Scene.ripple(c, WS, 7, 0.3f);
            for (int k = 0; k < 500; k++) {
                float x0 = r.nextFloat() * WS, y0 = r.nextFloat() * WS;
                line(c, x0, y0, x0 + 60, y0 + 8, 9, 0x44BFE8FF);
            }
            for (float[] q : ISLE) for (int ringK = 0; ringK < 4; ringK++) {
                float[] p = new float[36];
                for (int k = 0; k < 18; k++) {
                    float g = k * 0.349f, rad = q[2] * (0.83f + 0.17f * sin(k * 2.3f + q[0])) * (1.16f - ringK * 0.13f);
                    p[k * 2] = q[0] + cos(g) * rad;
                    p[k * 2 + 1] = q[1] + sin(g) * rad;
                }
                poly(c, new int[]{0xFF5FC8E8, 0xFFF4E2A8, 0xFF7CC860, 0xFF62B050}[ringK], p, 18);
            }
            for (int k = 0; k < 700; k++) {
                float x0 = r.nextFloat() * WS, y0 = r.nextFloat() * WS;
                if (onLand(x0, y0)) circ(c, x0, y0, 14 + r.nextFloat() * 16, k % 3 == 0 ? 0xFF4F9A44 : 0xFF6FBF58);
            }
        } else if (level == 1) {
            rect(c, 0, 0, WS, WS, 0xFFC8703E);
            Scene.skin(c, Scene.SAND, 0, 0, WS, WS, 0, 6);
            for (int k = 0; k < 420; k++) glow(c, r.nextFloat() * WS, r.nextFloat() * WS, 120 + r.nextFloat() * 260, k % 2 == 0 ? 0x55E89A58 : 0x558A3E28);
            for (int k = 0; k < 5; k++) for (int pass = 0; pass < 3; pass++) {
                float y0 = 400 + k * 1040, px = 0, py = y0;
                for (int q = 1; q <= 40; q++) {
                    float nx = q * WS / 40, ny = y0 + sin(q * 0.471f + k) * 260 * (q % 40 == 0 ? 0 : 1) * sin(q / 40f * 3.1416f) + 0;
                    line(c, px, py, nx, ny, new float[]{250, 170, 60}[pass], new int[]{0xFF8E4428, 0xFF7A3620, 0xFF4F9AB8}[pass]);
                    px = nx;
                    py = ny;
                }
            }
            for (int k = 0; k < 500; k++) circ(c, r.nextFloat() * WS, r.nextFloat() * WS, 8 + r.nextFloat() * 18, k % 2 == 0 ? 0xFFA85832 : 0xFFDC8A50);
        } else {
            rect(c, 0, 0, WS, WS, 0xFF5A5470);
            float st = WS / 20;
            for (int k = 0; k < 20; k++) for (int q = 0; q < 20; q++) {
                int col = r.nextInt(6) == 0 ? 0xFF4F8A54 : r.nextInt(3) == 0 ? 0xFF7A7090 : 0xFF696080;
                rect(c, k * st + 26, q * st + 26, (k + 1) * st - 26, (q + 1) * st - 26, col);
                if (col == 0xFF4F8A54) for (int e = 0; e < 5; e++) circ(c, k * st + 60 + r.nextFloat() * (st - 120), q * st + 60 + r.nextFloat() * (st - 120), 22, 0xFF3F7A46);
                else for (int e = 0; e < 3; e++) rect(c, k * st + 40 + e * 62, q * st + 44, k * st + 88 + e * 62, q * st + 92 + r.nextInt(90), light(col, 0.1f + r.nextFloat() * 0.14f));
            }
            for (int k = 0; k < 20; k++) for (float q = 0; q < WS; q += 70) {
                rect(c, k * st - 3, q, k * st + 3, q + 36, 0xFFFFD98A);
                rect(c, q, k * st - 3, q + 36, k * st + 3, 0xFFFFD98A);
            }
        }
        res = keep;
        Terrain.keep(b, id);
    }

    // ---------------------------------------------------------------- the view

    private static final Bitmap[] FLOOR = new Bitmap[4];
    private static final int[][] PIX = new int[4][];
    private static final float RS = 3;
    private final float[] camH = new float[4], camP = new float[4], camR = new float[4], camX = new float[4], camY = new float[4], camZ = new float[4];
    private final float[] depth = new float[260];
    private final int[] what = new int[260];
    private final Bitmap[] model = new Bitmap[F * 32];
    private static final Bitmap[] TOWER = new Bitmap[9];
    private static Bitmap cloud;
    private static final android.graphics.Paint THIN = new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);
    private static final android.graphics.RectF SPOT = new android.graphics.RectF();

    @Override
    protected void view(Canvas c, int q, float w, float hh) {
        int i = seat[q];
        float hd = h[i], pt = pitch(i);
        if (Float.isNaN(camH[q]) || camSnap[i]) {
            camH[q] = hd;
            camP[q] = pt;
            camSnap[i] = false;
        }
        camH[q] += adiff(hd, camH[q]) * 0.16f;
        camP[q] += (pt - camP[q]) * 0.12f;
        camR[q] += (roll[i] * 20 - camR[q]) * 0.12f;
        float ca = cos(camH[q]), sa = sin(camH[q]), f = Math.max(w * 0.62f, hh * 1.05f), over = 1.32f, bw0 = w * over, bh0 = hh * over + w * 0.2f, hz = bh0 * 0.5f + camP[q] * f * 0.95f - hh * 0.03f;
        camX[q] = x[i] - ca * 245;
        camY[q] = y[i] - sa * 245;
        camZ[q] = Math.max(36, z[i] + 58 - camP[q] * 90);
        c.save();
        c.translate(w / 2, hh / 2);
        c.rotate(-camR[q]);
        c.translate(-bw0 / 2, -bh0 / 2);
        gbox(c, 0, 0, bw0, Math.max(4, hz + 2), 0, SKY[level], FOG[level]);
        if (level == 2) {
            glow(c, bw0 * 0.5f - adiff(camH[q], 0.8f) * f, hz - 30, 260, 0xAAFFD98A);
            circ(c, bw0 * 0.5f - adiff(camH[q], 0.8f) * f, hz - 40, 46, 0xFFFFE9B0);
        } else circ(c, bw0 * 0.5f - adiff(camH[q], 2) * f, hz - 210, 34, 0xFFFFF6D0);
        // far mountains on the horizon turn with the view
        int far = mix(FOG[level], level == 0 ? 0xFF6FA8C8 : level == 1 ? 0xFF9A5A58 : 0xFF6A4A88, 0.55f);
        for (int k = 0; k < 14; k++) {
            float off = adiff(k * 0.4488f, camH[q]);
            if (Math.abs(off) > 1.3f) continue;
            float mx0 = bw0 / 2 + (float) Math.tan(off) * f, mh = 20 + k * 37 % 40;
            poly(c, far, mx0 - 130, hz + 2, mx0 - 30, hz - mh, mx0 + 30, hz - mh * 0.7f, mx0 + 140, hz + 2);
        }
        ground(c, q, bw0, bh0, hz, f, ca, sa);
        int m = 0;
        for (int k = 0; k < D; k++) m = see(m, k, dx0[k], dy0[k], q, ca, sa);
        for (int k = 0; k < F; k++) if (dead[k] <= 0 || k == i) m = see(m, 100 + k, x[k], y[k], q, ca, sa);
        for (int k = 0; k < A; k++) if (gone[k] <= 0) m = see(m, 200 + k, ax0[k], ay0[k], q, ca, sa);
        for (int k = 0; k < C0; k++) m = see(m, 300 + k, cx0[k], cy0[k], q, ca, sa);
        for (int k = 0; k < B; k++) if (bl[k] > 0) m = see(m, 400 + k, bx[k], by0[k], q, ca, sa);
        for (int k = 0; k < X; k++) if (et[k] > 0) m = see(m, 600 + k, ex[k], ey[k], q, ca, sa);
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
        for (int k = 0; k < m; k++) thing(c, what[k], depth[k], q, bw0, hz, f, ca, sa, i);
        c.restore();
        if (barrel[i] > 0 || v[i] > 520) for (int k = 0; k < 14; k++) {
            float g = k * 0.45f + time, r0 = hh * (0.5f + (time * 3 + k * 0.37f) % 0.5f);
            line(c, w / 2 + cos(g) * r0, hh / 2 + sin(g) * r0, w / 2 + cos(g) * r0 * 1.3f, hh / 2 + sin(g) * r0 * 1.3f, 4, 0x55FFFFFF);
        }
        if (hurt[i] > 0) rect(c, 0, 0, w, hh, alpha(0xFFFF2A3A, hurt[i] * 0.3f));
        aim(c, i, q, w, hh, f);
    }

    /** Four small windows do not need the whole horizon. */
    private float far() {
        return views > 2 ? 1750 : 2450;
    }

    private int see(int m, int id, float x0, float y0, int q, float ca, float sa) {
        float ddx = wrap(x0 - camX[q]), ddy = wrap(y0 - camY[q]), d = ddx * ca + ddy * sa;
        if (d < 60 || d > far() || m >= 258 || id >= 600 && d > far() * 0.45f || Math.abs(ddy * ca - ddx * sa) > d * 1.25f + 200) return m;
        depth[m] = d;
        what[m] = id;
        return m + 1;
    }

    private void ground(Canvas c, int q, float w, float hh, float hz, float f, float ca, float sa) {
        long began = System.nanoTime();
        float rs = RS * coarse();
        int bw = Math.round(w / rs), first = (int) Math.max(0, hz / rs), rows = Math.round(hh / rs) - first, all = Math.round(hh / rs) + 2;
        if (rows <= 0) return;
        if (FLOOR[q] == null || FLOOR[q].getWidth() != bw || FLOOR[q].getHeight() != all) {
            FLOOR[q] = Bitmap.createBitmap(bw, all, Bitmap.Config.ARGB_8888);
            PIX[q] = new int[bw * all];
        }
        Terrain.cast(PIX[q], bw, rows, first, rs, w, hz, f, ca, sa, camX[q], camY[q], camZ[q], WS, FOG[level], 700, 3600);
        FLOOR[q].setPixels(PIX[q], 0, bw, 0, 0, bw, rows);
        took(System.nanoTime() - began, q);
        c.save();
        c.clipRect(0, hz - 1, w, hh);
        image(c, FLOOR[q], 0, first * rs, w, (first + all) * rs);
        c.restore();
    }

    private void thing(Canvas c, int id, float d, int q, float w, float hz, float f, float ca, float sa, int me) {
        float s = f / d, fade = clamp((far() - d) / 500, 0, 1);
        if (id < 100) {
            float px = side(dx0[id], dy0[id], q, ca, sa, w, s), base = hz + camZ[q] * s, top = base - dh[id] * s, ww = (dh[id] > 200 ? 100 : dh[id] * 0.8f) * s;
            if (px < -ww || px > w + ww) return;
            // Far things fade into the haze.
            THIN.setAlpha((int) (255 * fade));
            SPOT.set(px - ww / 2, top, px + ww / 2, base + 3 * s);
            c.drawBitmap(tower(level * 3 + dk[id]), null, SPOT, THIN);
            return;
        }
        if (id < 200) {
            int i = id - 100;
            float px = side(x[i], y[i], q, ca, sa, w, s), py = hz - (z[i] - camZ[q]) * s;
            if (z[i] < 500) oval(c, px, hz + camZ[q] * s, 30 * s, 6 * s, 0x44100820);
            plane(c, i, px, py, s, adiff(h[i], camH[q]), i == me, q);
            return;
        }
        if (id < 300) {
            int k = id - 200;
            float px = side(ax0[k], ay0[k], q, ca, sa, w, s), py = hz - (az0[k] - camZ[q]) * s, r = 30 * s;
            int col = ak[k] == 0 ? Look.PAINT[k % 8] : ak[k] == 1 ? 0xFF4FD07A : 0xFFFFB02E;
            if (r > 3) line(c, px, py + r, px, py + r * 2.1f, Math.max(1, 2.5f * s), 0xFF6A5A50);
            circ(c, px, py, r + Math.max(1, 2.5f * s), INK);
            circ(c, px, py, r, col);
            if (r > 5) circ(c, px - r * 0.3f, py - r * 0.35f, r * 0.25f, 0xAAFFFFFF);
            if (r > 7) {
                if (ak[k] == 1) {
                    line(c, px - r * 0.45f, py, px + r * 0.45f, py, r * 0.28f, WHITE);
                    line(c, px, py - r * 0.45f, px, py + r * 0.45f, r * 0.28f, WHITE);
                } else if (ak[k] == 2) poly(c, WHITE, px, py - r * 0.6f, px + r * 0.32f, py + r * 0.5f, px - r * 0.32f, py + r * 0.5f);
                else star(c, px, py, r * 0.5f, 0, WHITE);
            }
            return;
        }
        if (id < 400) {
            int k = id - 300;
            float px = side(cx0[k], cy0[k], q, ca, sa, w, s), py = hz - (cz0[k] - camZ[q]) * s, r = (120 + k * 13 % 70) * s;
            if (px < -r || px > w + r || d < 130) return;
            if (cloud == null) {
                cloud = Bitmap.createBitmap(256, 128, Bitmap.Config.ARGB_8888);
                Canvas m = new Canvas(cloud);
                for (int e = 0; e < 14; e++) glow(m, 60 + e * 37 % 140, 66 + e * 23 % 26 - (e % 3) * 9, 42, 0xCCFFFFFF);
            }
            image(c, cloud, px - r, py - r * 0.5f, px + r, py + r * 0.5f);
            return;
        }
        if (id < 600) {
            int k = id - 400;
            float px = side(bx[k], by0[k], q, ca, sa, w, s), py = hz - (bz[k] - camZ[q]) * s;
            if (bk[k] == 1) {
                glow(c, px, py, 40 * s, 0xDDFF9A2E);
                circ(c, px, py, Math.max(2, 7 * s), WHITE);
                return;
            }
            // tracer: from where it is to where it was
            float ox0 = bx[k] - bvx[k] * 0.028f, oy0 = by0[k] - bvy[k] * 0.028f, oz0 = bz[k] - bvz[k] * 0.028f, ddx = wrap(ox0 - camX[q]), ddy = wrap(oy0 - camY[q]), d2 = ddx * ca + ddy * sa;
            if (d2 < 50) return;
            float s2 = f / d2, qx = side(ox0, oy0, q, ca, sa, w, s2), qy = hz - (oz0 - camZ[q]) * s2;
            if (views < 3 || d < 600) line(c, px, py, qx, qy, Math.max(2, 5 * s), 0xAAFFB02E);
            line(c, px, py, qx, qy, Math.max(1, 2.4f * s), 0xFFFFF6C0);
            return;
        }
        int k = id - 600;
        float a0 = et[k] / el[k], px = side(ex[k], ey[k], q, ca, sa, w, s), py = hz - (ez[k] - camZ[q]) * s;
        if (d > 90) circ(c, px, py, er[k] * (1.4f - 0.6f * a0) * s, alpha(ec[k], 0.85f * a0));
    }

    private float side(float x0, float y0, int q, float ca, float sa, float w, float s) {
        return w / 2 + (wrap(y0 - camY[q]) * ca - wrap(x0 - camX[q]) * sa) * s;
    }

    /** Trees, rocks and houses that stand on the ground. */
    private static Bitmap tower(int k) {
        if (TOWER[k] != null) return TOWER[k];
        TOWER[k] = Bitmap.createBitmap(100, 200, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(TOWER[k]);
        float keep = res;
        res = 1;
        if (k < 3) {
            c.translate(50, 194);
            c.scale(1.2f, 1.5f);
            if (k == 0) Scene.palm(c, -12, 0, 0.95f);
            else if (k == 1) Scene.tree(c, 0, 0, 0.82f, 0xFF4FA84A);
            else Scene.rock(c, 0, 0, 1, 0xFF9AA0B4);
        } else if (k == 3) {
            // a pillar of red rock
            float[] p = {8, 200, 18, 60, 10, 24, 30, 4, 70, 0, 90, 22, 80, 70, 94, 200};
            gpoly(c, 0xFFE8945A, 0xFF8A4428, p, 8);
            for (int q = 0; q < 5; q++) line(c, 16, 40 + q * 32, 84, 46 + q * 32, 5, 0x55602A18);
        } else if (k < 6) {
            c.translate(50, 194);
            c.scale(1.1f, 1.3f);
            if (k == 4) Scene.cactus(c, 0, 0, 1.1f);
            else Scene.rock(c, 0, 0, 1.2f, 0xFFC07A50);
        } else if (k < 8) {
            gbox(c, 6, 6, 94, 200, 4, k == 6 ? 0xFF6A5A98 : 0xFF50608E, k == 6 ? 0xFF3A2F62 : 0xFF2E3A60);
            java.util.Random r = new java.util.Random(k);
            for (int j = 0; j < 14; j++) for (int i = 0; i < 6; i++) if (r.nextInt(5) > 1) rect(c, 14 + i * 13, 16 + j * 13, 22 + i * 13, 23 + j * 13, r.nextInt(4) == 0 ? 0xFFFF9BC8 : 0xFFFFE0A0);
            rect(c, 46, 0, 52, 8, 0xFFFF4F4F);
        } else {
            c.translate(50, 190);
            Scene.house(c, 0, 0, 1.05f, 0xFFFFD9B0, 0xFFD8604A, false);
        }
        res = keep;
        return TOWER[k];
    }

    // ---------------------------------------------------------------- the planes: a small solid model, photographed from sixteen sides

    /** Triangles and quads: points as x forward, y right, z up. */
    private static final float[][] BODY = {
            {34, 0, 2, 12, -8, 9, 12, 8, 9}, {34, 0, 2, 12, 8, -6, 12, -8, -6}, {34, 0, 2, 12, 8, 9, 12, 8, -6}, {34, 0, 2, 12, -8, -6, 12, -8, 9},
            {12, -8, 9, 12, 8, 9, -34, 4, 4, -34, -4, 4}, {12, -8, -6, -34, -4, -1, -34, 4, -1, 12, 8, -6}, {12, 8, 9, 12, 8, -6, -34, 4, -1, -34, 4, 4}, {12, -8, 9, -34, -4, 4, -34, -4, -1, 12, -8, -6}};
    private static final float[][] WING = {{14, 0, 5, 6, 46, 9, -6, 46, 9, -6, 0, 5}, {14, 0, 5, -6, 0, 5, -6, -46, 9, 6, -46, 9}, {-26, 0, 4, -30, 17, 5, -37, 17, 5, -36, 0, 4}, {-26, 0, 4, -36, 0, 4, -37, -17, 5, -30, -17, 5}, {-24, 0, 4, -36, 0, 4, -38, 0, 21, -32, 0, 21}};

    /** The model from one side; `close` gives a finer picture for the plane right in front of the camera. */
    private Bitmap model(int i, int side, boolean close) {
        int id = i * 32 + side + (close ? 16 : 0);
        float zoom = close ? 2.6f : 1.2f;
        if (model[id] != null) return model[id];
        Bitmap b = Bitmap.createBitmap(Math.round(120 * zoom), Math.round(90 * zoom), Bitmap.Config.ARGB_8888);
        model[id] = b;
        Canvas c = new Canvas(b);
        c.scale(zoom, zoom);
        float keep = res, a0 = side * 0.3927f, ca = cos(a0), sa = sin(a0);
        res = zoom;
        int col = stage == 1 ? i % 2 == 0 ? 0xFFFF5A4F : 0xFF3F9BFF : Look.PAINT[look[i].color];
        int m = BODY.length + WING.length;
        float[] far = new float[m];
        float[][] flat = new float[m][];
        int[] tone = new int[m], ord = new int[m];
        for (int k = 0; k < m; k++) {
            float[] p = k < BODY.length ? BODY[k] : WING[k - BODY.length];
            int cnt = p.length / 3;
            float[] o = new float[cnt * 2];
            float dd = 0;
            for (int e = 0; e < cnt; e++) {
                // turned by the heading, seen slightly from above
                float fx0 = p[e * 3] * ca - p[e * 3 + 1] * sa, sx1 = p[e * 3] * sa + p[e * 3 + 1] * ca, up = p[e * 3 + 2];
                o[e * 2] = 60 + sx1;
                o[e * 2 + 1] = 45 - up * 0.95f - fx0 * 0.3f;
                dd += fx0 - up * 0.35f;
            }
            far[k] = dd / cnt;
            flat[k] = o;
            tone[k] = k < BODY.length ? k == 4 || k == 0 ? light(col, 0.22f) : k == 5 || k == 1 ? shade(col, 0.42f) : shade(col, 0.1f + 0.12f * Math.abs(sa)) : k - BODY.length < 2 ? light(col, 0.1f) : k - BODY.length == 4 ? 0xFFF2F4FA : shade(col, 0.05f);
            ord[k] = k;
        }
        for (int k = 1; k < m; k++) for (int j = k; j > 0 && far[ord[j - 1]] < far[ord[j]]; j--) {
            int q = ord[j];
            ord[j] = ord[j - 1];
            ord[j - 1] = q;
        }
        for (int pass = 0; pass < 2; pass++) for (int k : ord) {
            float[] o = flat[k];
            int cnt = o.length / 2;
            if (pass == 0) {
                for (int e = 0; e < cnt; e++) line(c, o[e * 2], o[e * 2 + 1], o[(e + 1) % cnt * 2], o[(e + 1) % cnt * 2 + 1], 5.5f, INK);
            } else poly(c, tone[k], o, cnt);
        }
        // roundels on the wings
        for (int e = -1; e <= 1; e += 2) {
            float fx0 = 1 * ca - e * 30 * sa, sx1 = 1 * sa + e * 30 * ca;
            circ(c, 60 + sx1, 45 - 8 - fx0 * 0.3f, 4.6f, WHITE);
            circ(c, 60 + sx1, 45 - 8 - fx0 * 0.3f, 2.4f, 0xFFE8344F);
        }
        res = keep;
        return b;
    }

    private void plane(Canvas c, int i, float px, float py, float s, float rel, boolean me, int q) {
        float turn0 = roll[i] * 42 + (barrel[i] > 0 ? (1 - barrel[i] / 0.55f) * 360 * (roll[i] >= 0 ? 1 : -1) : 0);
        boolean rear = Math.abs(adiff(rel, 0)) < 1.57f;
        if (safe[i] > 0 && barrel[i] <= 0 && (int) (safe[i] * 14) % 2 == 0) return;
        int side = me && Math.abs(rel) < 0.5f ? 0 : (int) (Math.floor(rel / 0.3927f + 0.5f) % 16 + 16) % 16;
        c.save();
        c.rotate((rear ? turn0 : -turn0) + (me ? 0 : camR[q] * 0.3f), px, py);
        float hw = 60 * s * 1.02f, hh = 45 * s * 1.02f;
        if (me && dead[i] > 0) {
            c.restore();
            return;
        }
        float a0 = t * 40;
        image(c, model(i, side, me), px - hw, py - hh, px + hw, py + hh);
        if (s > 0.5f) {
            // the pilot looks out of the cockpit
            if (rear) Look.drawRear(c, look[i], px, py - 12 * s, 9.5f * s);
            else Look.draw(c, look[i], px, py - 12 * s, 9.5f * s, 0, 0.2f, ANGRY);
        }
        if (Math.abs(sin(rel)) < 0.8f) line(c, px + sin(rel) * 34 * s + cos(a0) * 15 * s, py - 2 * s - cos(rel) * 10 * s + sin(a0) * 15 * s, px + sin(rel) * 34 * s - cos(a0) * 15 * s, py - 2 * s - cos(rel) * 10 * s - sin(a0) * 15 * s, Math.max(1, 2.4f * s), 0x99F0F0F0);
        if (flash[i] > 0) for (int e = -1; e <= 1; e += 2) star(c, px + e * 20 * s, py - 8 * s, 10 * s, t * 30, 0xFFFFF0A0);
        c.restore();
        if (!me) {
            boolean mate = friends(seat[q], i);
            float y0 = py - Math.max(30 * s, 16);
            otext(c, name(i), px, y0, Math.max(12, Math.min(19, 15 * s + 6)), mate ? 0xFF7CF29A : i < n ? COL[i] : WHITE);
            rect(c, px - 20, y0 + 10, px + 20, y0 + 14, 0xAA140A20);
            rect(c, px - 20, y0 + 10, px - 20 + 40 * clamp(hp[i] / 100, 0, 1), y0 + 14, mate ? 0xFF7CF29A : 0xFFFF5F5F);
        }
    }

    // ---------------------------------------------------------------- signs

    private void aim(Canvas c, int i, int q, float w, float hh, float f) {
        float g = grip(q), cx = w / 2, cy = hh * 0.5f - 6 * g - hh * 0.05f;
        if (dead[i] > 0) {
            rect(c, 0, 0, w, hh, 0x55200818);
            otext(c, by[i] < 0 ? Tr.t("OOPS") : Tr.f("BEATEN BY #", name(by[i])), cx, hh * 0.36f, 32 * g, 0xFFFF9A9A);
            otext(c, String.valueOf((int) Math.ceil(dead[i])), cx, hh * 0.36f + 50 * g, 46 * g, WHITE);
            return;
        }
        int col = mark[i] > 0 ? 0xFFFF4F5D : WHITE;
        ring(c, cx, cy, 22 * g, 2.5f * g, alpha(col, 0.85f));
        circ(c, cx, cy, 3 * g, col);
        if (lock[i] > 0.1f) {
            arc(c, cx, cy, 31 * g, -90, 360 * clamp(lock[i] / 1.1f, 0, 1), 5 * g, 0xFFFF5F3A);
            if (lock[i] > 0.5f && (int) (t * 9) % 2 == 0) otext(c, "LOCK", cx, cy - 46 * g, 17 * g, 0xFFFF7A5A);
        }
        // an arrow towards the nearest enemy that is out of sight
        int b0 = -1;
        float best = 1e9f;
        for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !friends(i, j)) {
            float d = dist(0, 0, wrap(x[j] - x[i]), wrap(y[j] - y[i]));
            if (d < best) {
                best = d;
                b0 = j;
            }
        }
        if (b0 >= 0) {
            float off = adiff(ang(wrap(x[b0] - x[i]), wrap(y[b0] - y[i])), h[i]);
            if (Math.abs(off) > 0.55f) {
                float e = off > 0 ? 1 : -1;
                arrow(c, cx + e * 92 * g, cy, 14 * g, e > 0 ? 0 : 3.1416f, 0xFFFF9A5A);
            }
            for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !friends(i, j) && trig[j]) {
                float back = adiff(ang(wrap(x[i] - x[j]), wrap(y[i] - y[j])), h[j]);
                if (Math.abs(back) < 0.3f && dist(0, 0, wrap(x[j] - x[i]), wrap(y[j] - y[i])) < 900 && Math.abs(adiff(ang(wrap(x[j] - x[i]), wrap(y[j] - y[i])), h[i])) > 1.8f && (int) (t * 6) % 2 == 0) {
                    otext(c, "BEHIND YOU!", cx, hh * 0.74f, 24 * g, 0xFFFF6B5A);
                    break;
                }
            }
        }
    }

    @Override
    protected void hud(Canvas c, int q, float w, float hh) {
        int i = seat[q];
        float g = grip(q), x0 = 14 * g, y0 = 22 * g;
        box(c, x0 - 4, y0 - 15 * g, x0 + 184 * g, y0 + 34 * g, 10 * g, 0x77100A1C);
        gbox(c, x0 + 2, y0 - 8 * g, x0 + 2 + 174 * g * clamp(hp[i] / 100, 0.02f, 1), y0 + 7 * g, 5 * g, 0xFF9CF0A8, 0xFF3FBF62);
        box(c, x0 + 2, y0 + 13 * g, x0 + 2 + 110 * g * clamp(heat[i], 0.02f, 1), y0 + 20 * g, 3 * g, jam[i] ? 0xFFFF4F4F : 0xFFFFB02E);
        for (int k = 0; k < rockets[i]; k++) poly(c, 0xFFFFE27A, x0 + (130 + k * 14) * g, y0 + 8 * g, x0 + (135 + k * 14) * g, y0 + 26 * g, x0 + (125 + k * 14) * g, y0 + 26 * g);
        // radar
        float r = 44 * g, rx = w - r - 10 * g, ry = r + 10 * g;
        circ(c, rx, ry, r + 3, 0xAA100A1C);
        ring(c, rx, ry, r, 2, 0x88FFFFFF);
        ring(c, rx, ry, r * 0.5f, 1.5f, 0x44FFFFFF);
        for (int k = 0; k < A; k++) if (gone[k] <= 0) blip(c, i, ax0[k], ay0[k], rx, ry, r, 2.4f * g, ak[k] == 0 ? 0xFFFF9BC8 : ak[k] == 1 ? 0xFF7CF29A : 0xFFFFD23F);
        for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0) blip(c, i, x[j], y[j], rx, ry, r, 4.6f * g, friends(i, j) ? 0xFF7CF29A : 0xFFFF5F5F);
        poly(c, WHITE, rx, ry - 6 * g, rx + 5 * g, ry + 5 * g, rx - 5 * g, ry + 5 * g);
        int goal = stage == 2 ? HUNT : stage == 1 ? GOAL * 2 : GOAL;
        float tx = views == 1 ? w / 2 - 130 : w * 0.52f;
        if (stage == 1) {
            otext(c, String.valueOf(team(i % 2)), tx - 26 * g, y0, 28 * g, 0xFF7CF29A);
            otext(c, ":", tx, y0, 26 * g, WHITE);
            otext(c, String.valueOf(team(1 - i % 2)), tx + 26 * g, y0, 28 * g, 0xFFFF8A8A);
        } else otext(c, points[i] + " / " + goal, tx, y0, 27 * g, WHITE);
        text(c, (int) Math.max(0, clock) / 60 + ":" + (Math.max(0, clock) % 60 < 10 ? "0" : "") + (int) Math.max(0, clock) % 60, views == 1 ? w / 2 + 130 : tx, views == 1 ? y0 : y0 + 28 * g, 19 * g, 0xFFF0ECFF);
        if (feedT > 0) for (int k = 0; k < (hh > 500 ? 3 : 1); k++) if (feed[k] != null) text(c, feed[k], w / 2, (hh > 500 ? 76 : 70 * g) + k * 20, 15 * g, alpha(feedCol[k], Math.min(1, feedT) * (1 - k * 0.25f)));
        text(c, Tr.f("HEIGHT #", (int) (z[i] / 5)), x0 + 60 * g, y0 + 48 * g, 14 * g, WHITE);
    }

    private void blip(Canvas c, int i, float x0, float y0, float rx, float ry, float r, float s, int col) {
        float ddx = wrap(x0 - x[i]), ddy = wrap(y0 - y[i]), f0 = ddx * cos(h[i]) + ddy * sin(h[i]), s0 = ddy * cos(h[i]) - ddx * sin(h[i]), d = dist(0, 0, f0, s0), k = Math.min(1, d / 1900) * r / Math.max(1, d);
        circ(c, rx + s0 * k, ry - f0 * k, s, col);
    }

    @Override
    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) super.icon(c, i, k, x0, y0, s, col);
        else {
            arc(c, x0, y0, s * 0.8f, 20, 280, s * 0.24f, col);
            arrow(c, x0 + s * 0.72f, y0 + s * 0.05f, s * 0.42f, 1.9f, col);
        }
    }

    @Override
    public int result() {
        int b0 = 0;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) b0 = Math.max(b0, points[i]);
        return b0;
    }

    @Override
    public String summary() {
        int b0 = 0;
        for (int i = 1; i < F; i++) if (points[i] > points[b0]) b0 = i;
        return Tr.f("BEST PILOT: # (#)", name(b0), points[b0]);
    }

    @Override
    public String scoreText(int i) {
        return String.valueOf(points[i]);
    }

    @Override
    public int poster() {
        return 8;
    }

    @Override
    public boolean posing() {
        int m = 0;
        for (int j = 1; j < F; j++) if (dead[j] <= 0) {
            float d = dist(0, 0, wrap(x[j] - x[0]), wrap(y[j] - y[0]));
            if (d < 620 && d > 90 && Math.abs(z[j] - z[0]) < 130 && Math.abs(adiff(ang(wrap(x[j] - x[0]), wrap(y[j] - y[0])), h[0])) < 0.45f) m++;
        }
        return m > 0 && dead[0] <= 0 && safe[0] <= 0 && Math.abs(roll[0]) > 0.3f && z[0] < 640;
    }
}
