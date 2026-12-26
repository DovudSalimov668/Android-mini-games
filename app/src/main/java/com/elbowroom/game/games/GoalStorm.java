package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Arcade football, three against three with keepers. Boards all around, storm shots, sliding tackles. */
public class GoalStorm extends BigGame {
    /** Players 0..5 run, 6 and 7 are the keepers. Team = number % 2: 0 plays to the right, 1 to the left. */
    static final int P = 8, F = 6;
    static final int[] TEAM = {0xFFFF5A4F, 0xFF3F9BFF};
    static final String[] SIDE = {"RED TEAM", "BLUE TEAM"};
    final float[] x = new float[P], y = new float[P], vx = new float[P], vy = new float[P], face = new float[P], slide = new float[P], slideCool = new float[P], down = new float[P], charge = new float[P], power = new float[P], mx = new float[P], my = new float[P], kick = new float[P], homeX = new float[P], homeY = new float[P],
            think0 = new float[P], dive = new float[P], grab = new float[P], boost = new float[P];
    final boolean[] hold = new boolean[P];
    final Look[] look = new Look[P];
    final int[] goals = new int[2], own = new int[P];
    float bx, by, bz, bvx, bvy, bvz, storm, curl, rest = 1.6f, clock = 180, ending = -1, cheer, stormCol;
    int owner = -1, last = -1, before = -1, stormBy = -1, scorer = -1;
    final float[] tx = new float[16], ty = new float[16], tz = new float[16];
    int tn;

    public GoalStorm() {
        labelA = "HIT";
        labelB = "SLIDE";
    }

    float L() { return 92; }

    float R() { return W - 92; }

    static final float T = 96, D = 624, GOAL = 104;

    protected void init() {
        theme = -1;
        for (int i = 0; i < P; i++) {
            if (i < n) look[i] = Look.of[i];
            else {
                look[i] = Look.random(rnd, Look.HATS, Look.EXTRAS);
                look[i].color = i % 2 == 0 ? 0 : 1;
            }
        }
        if (stage == 2) clock = 1e6f;
        if (stage == 1) clock = 1e6f;
        kickOff(ri(2));
    }

    void kickOff(int team) {
        for (int i = 0; i < P; i++) {
            int s = i % 2 == 0 ? -1 : 1, q = i / 2;
            homeX[i] = i >= F ? (s < 0 ? L() + 34 : R() - 34) : W / 2 + s * (q == 0 ? 90 : 290);
            homeY[i] = i >= F ? H / 2 : q == 0 ? H / 2 + s * 20 : H / 2 + (q == 1 ? -135 : 135);
            x[i] = homeX[i];
            y[i] = homeY[i];
            vx[i] = vy[i] = slide[i] = down[i] = charge[i] = 0;
            hold[i] = false;
            face[i] = s < 0 ? 0 : 3.1416f;
        }
        bx = W / 2 + (team == 0 ? -40 : 40);
        by = H / 2;
        bz = bvx = bvy = bvz = storm = curl = 0;
        owner = last = before = -1;
        rest = 1.2f;
    }

    // ---------------------------------------------------------------- buttons

    protected void pressA(int i, boolean dn) {
        if (down[i] > 0 || rest > 0) return;
        hold[i] = dn;
        if (dn) charge[i] = 0.001f;
        else if (charge[i] > 0) {
            strike(i, sx[i], sy[i]);
            charge[i] = 0;
        }
    }

    protected void pressB(int i, boolean dn) {
        if (dn) tackle(i, sx[i], sy[i]);
    }

    protected float ready(int i, int k) {
        return k == 1 ? 1 - clamp(slideCool[i] / 1.3f, 0, 1) : charge[i] > 0.15f ? clamp((charge[i] - 0.15f) / 0.75f, 0.02f, 1) : power[i] >= 1 ? 1 : Math.max(0.02f, power[i]);
    }

    void tackle(int i, float dx, float dy) {
        if (slideCool[i] > 0 || down[i] > 0 || rest > 0) return;
        float l = dist(0, 0, dx, dy);
        if (l < 0.25f) {
            dx = cos(face[i]);
            dy = sin(face[i]);
            l = 1;
        }
        slideCool[i] = 1.3f;
        if (owner == i) {
            // with the ball: a burst of speed
            boost[i] = 0.45f;
            vx[i] = dx / l * 560;
            vy[i] = dy / l * 560;
        } else {
            slide[i] = 0.4f;
            vx[i] = dx / l * 660;
            vy[i] = dy / l * 660;
        }
        face[i] = ang(dx, dy);
        if (i < n) snd(Sfx.WHOOSH);
    }

    /** Pass or shot: short press passes unless the goal is in front, a long one shoots. */
    void strike(int i, float dx, float dy) {
        if (owner != i) {
            // a volley or a header when the ball is near
            if (dist(x[i], y[i], bx, by) > 74 || bz > 90) return;
        }
        int team = i % 2;
        float gx = team == 0 ? R() : L(), gy = H / 2, l = dist(0, 0, dx, dy), a0 = l > 0.25f ? ang(dx, dy) : face[i], c0 = clamp((charge[i] - 0.15f) / 0.75f, 0, 1), toGoal = ang(gx - x[i], gy - y[i]), dg = dist(x[i], y[i], gx, gy);
        boolean shot = c0 > 0.12f || Math.abs(adiff(a0, toGoal)) < 0.55f && dg < 430;
        owner = -1;
        grab[i] = 0.35f;
        kick[i] = 0.25f;
        before = last;
        last = i;
        if (!shot) {
            // to the team-mate who is best in that direction
            int to = -1;
            float best = 1e9f;
            for (int j = team; j < F; j += 2) if (j != i && down[j] <= 0) {
                float d = dist(x[i], y[i], x[j], y[j]), off = Math.abs(adiff(ang(x[j] - x[i], y[j] - y[i]), a0));
                if (off > 1.1f) continue;
                d *= 1 + off * 1.5f;
                if (d < best) {
                    best = d;
                    to = j;
                }
            }
            float v = 640;
            if (to >= 0) {
                float d = dist(x[i], y[i], x[to], y[to]);
                v = clamp(330 + d * 1.15f, 420, 900);
                a0 = ang(x[to] + vx[to] * d / v - x[i], y[to] + vy[to] * d / v - y[i]);
            }
            bvx = cos(a0) * v;
            bvy = sin(a0) * v;
            bvz = 0;
            storm = 0;
            power[i] = Math.min(1, power[i] + 0.12f);
            ping(Sfx.BALL, 0.7f, 1.1f);
        } else {
            // aim is helped towards the goal; the stick chooses the corner
            if (Math.abs(adiff(a0, toGoal)) < 0.9f) a0 = ang(gx - x[i], gy + clamp(dy, -1, 1) * GOAL * 0.75f + rr(-1, 1) * 30 - y[i]);
            float v = 760 + 520 * c0;
            boolean big = power[i] >= 1 && c0 > 0.85f;
            storm = big ? 1.4f : c0 > 0.6f ? 0.6f : 0;
            stormBy = big ? i : -1;
            if (big) {
                v = 1500;
                power[i] = 0;
                fx.flash = 0.4f;
                fx.shake = 12;
                snd(Sfx.ROAR);
                fx.wave(x[i], y[i], 150, GOLD);
                fx.say(x[i], y[i] - 70, "STORM SHOT!", 38, GOLD);
            }
            bvx = cos(a0) * v;
            bvy = sin(a0) * v;
            bvz = 60 + 170 * c0;
            curl = rr(-1, 1) * 120 * c0;
            ping(Sfx.BALL, 1, 0.85f);
        }
        bx = x[i] + cos(a0) * 34;
        by = y[i] + sin(a0) * 34;
    }

    void ping(int id, float v, float p) {
        if (!mute) Sfx.play(id, v, p);
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        // Seats 0..3 without a person are run by think(), like the others.
        if (human[i]) {
            think(i, dt);
            stick(i, mx[i], my[i]);
            if (want[i] != 0) {
                button(i, want[i] > 0 ? 0 : 1, true);
                if (want[i] < 2) button(i, want[i] > 0 ? 0 : 1, false);
                want[i] = 0;
            } else if (charge[i] > 0.6f) button(i, 0, false);
        }
    }

    final int[] want = new int[P];

    float quick(int i) {
        return i < n ? sk[i] : new float[]{0.45f, 0.62f, 0.78f}[Math.min(2, (int) (bestSkill() * 3))];
    }

    float bestSkill() {
        float s = 0.62f;
        for (int i = 0; i < n; i++) if (!human[i]) s = sk[i];
        return clamp(s, 0, 0.99f);
    }

    void think(int i, float dt) {
        int team = i % 2, s = team == 0 ? 1 : -1;
        float gx = team == 0 ? R() : L(), q = quick(i);
        think0[i] -= dt;
        // the one nearest to the ball goes, the others find a place
        int near = i;
        float bd = 1e9f;
        for (int j = team; j < F; j += 2) if (down[j] <= 0) {
            float d = dist(x[j], y[j], bx + bvx * 0.25f, by + bvy * 0.25f);
            // Nobody waits for a person who has put the phone down.
            if (j != i && human0(j) && sx[j] == 0 && sy[j] == 0) d += 260;
            if (d < bd) {
                bd = d;
                near = j;
            }
        }
        float px0, py0;
        want[i] = 0;
        if (owner == i) {
            px0 = gx;
            py0 = H / 2 + sin(t * 0.7f + i) * 80;
            float dg = dist(x[i], y[i], gx, H / 2), press = 1e9f;
            for (int j = 1 - team; j < F; j += 2) if (down[j] <= 0) {
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < press) {
                    press = d;
                    if (d < 150 && (x[j] - x[i]) * s > -20) py0 = y[i] + (y[i] > y[j] ? 220 : -220);
                }
            }
            if (charge[i] > 0) {
                // keep running while the shot is charged
                if (!human0(i) && charge[i] > (power[i] >= 1 ? 0.92f : 0.35f + q * 0.3f)) {
                    strike(i, s, rr(-1, 1));
                    charge[i] = 0;
                    hold[i] = false;
                }
            } else if (think0[i] < 0) {
                think0[i] = 0.32f - q * 0.15f;
                if (dg < 400 + q * 60 && Math.abs(y[i] - H / 2) < 230) want[i] = 2;
                else if (press < 95 && chance(0.55f)) want[i] = 1;
                else if (press < 130 && slideCool[i] <= 0 && chance(0.2f)) want[i] = -1;
            }
        } else if (near == i) {
            float lead = clamp(bd / 520, 0, 0.6f) * q;
            px0 = bx + bvx * lead;
            py0 = by + bvy * lead;
            if (owner >= 0 && owner % 2 != team && bd < 96 && slideCool[i] <= 0 && think0[i] < 0) {
                think0[i] = 0.3f;
                if (chance(0.25f + q * 0.4f)) want[i] = -1;
            }
        } else {
            boolean ours = owner >= 0 && owner % 2 == team;
            int row = i / 2;
            float dep = ours ? 210 : -160;
            px0 = clamp(bx + s * dep * (row == 1 ? 1 : 0.55f), L() + 120, R() - 120);
            py0 = H / 2 + (row == 1 ? -1 : row == 2 ? 1 : i % 4 < 2 ? 0.3f : -0.3f) * 165 + (by - H / 2) * 0.25f;
        }
        float dx = px0 - x[i], dy = py0 - y[i], l = Math.max(1, dist(0, 0, dx, dy)), k = l < 26 ? 0 : 1;
        mx[i] += (dx / l * k - mx[i]) * Math.min(1, dt * (5 + q * 6));
        my[i] += (dy / l * k - my[i]) * Math.min(1, dt * (5 + q * 6));
        if (!human0(i)) {
            if (want[i] == 2) charge[i] = 0.001f;
            else if (want[i] == 1) {
                charge[i] = 0.001f;
                strike(i, s, clamp((H / 2 - y[i]) / 100, -1, 1));
                charge[i] = 0;
            } else if (want[i] == -1) tackle(i, near == i && owner != i ? bx - x[i] : mx[i], near == i && owner != i ? by - y[i] : my[i]);
        }
    }

    boolean human0(int i) {
        return i < n && human[i];
    }

    void keeper(int i, float dt) {
        int team = i % 2, s = team == 0 ? 1 : -1;
        float line = team == 0 ? L() + 30 : R() - 30, py0 = H / 2 + clamp((by - H / 2) * 0.6f, -GOAL + 22, GOAL - 22), px0 = line + s * clamp(60 - Math.abs(bx - line) * 0.06f, 0, 40);
        boolean coming = bvx * s < -200 && Math.abs(bx - line) < 520;
        if (coming) {
            float tt = (line - bx) / bvx;
            py0 = clamp(by + bvy * tt, H / 2 - GOAL, H / 2 + GOAL);
        }
        dive[i] -= dt;
        float sp = coming ? 330 : 190;
        mx[i] = clamp((px0 - x[i]) / 20, -1, 1);
        my[i] = clamp((py0 - y[i]) / 14, -1, 1);
        vx[i] += (mx[i] * sp - vx[i]) * Math.min(1, dt * 10);
        vy[i] += (my[i] * sp - vy[i]) * Math.min(1, dt * 10);
        face[i] = ang(bx - x[i], by - y[i]);
        if (down[i] > 0) vx[i] = vy[i] = 0;
        x[i] += vx[i] * dt;
        y[i] = clamp(y[i] + vy[i] * dt, H / 2 - GOAL, H / 2 + GOAL);
        x[i] = team == 0 ? clamp(x[i], L() + 14, L() + 96) : clamp(x[i], R() - 96, R() - 14);
        if (owner == i) {
            think0[i] -= dt;
            if (think0[i] < 0) {
                // throw it to somebody who is free
                int to = team;
                float best = -1;
                for (int j = team; j < F; j += 2) {
                    float free = 1e9f;
                    for (int k = 1 - team; k < F; k += 2) free = Math.min(free, dist(x[j], y[j], x[k], y[k]));
                    if (free > best) {
                        best = free;
                        to = j;
                    }
                }
                float a0 = ang(x[to] - x[i], y[to] - y[i]);
                owner = -1;
                grab[i] = 0.6f;
                before = last;
                last = i;
                bvx = cos(a0) * 700;
                bvy = sin(a0) * 700;
                bvz = 170;
                bx = x[i] + cos(a0) * 34;
                by = y[i] + sin(a0) * 34;
                ping(Sfx.BALL, 0.7f, 0.9f);
            }
            return;
        }
        float d = dist(x[i], y[i], bx, by), v = dist(0, 0, bvx, bvy);
        if (owner >= 0 || grab[i] > 0 || down[i] > 0 || bz > 110) return;
        if (coming && d < 130 && dive[i] <= 0) {
            dive[i] = 0.45f;
            vy[i] = by > y[i] ? 420 : -420;
        }
        if (d < 38 + (dive[i] > 0 ? 20 : 0)) {
            if (storm > 1) {
                // a storm shot carries the keeper into the net
                down[i] = 1.6f;
                fx.burst(x[i], y[i], GOLD, 20, 500);
                snd(Sfx.CRASH);
                return;
            }
            float hold0 = clamp(1.15f - v / 1500 - (human0(last) ? 0.06f : 0), 0.25f, 1);
            grab[i] = 0.4f;
            if (chance(hold0)) {
                owner = i;
                think0[i] = 0.7f;
                storm = 0;
                if (v > 500) {
                    fx.say(x[i], y[i] - 60, "SAVED!", 32, WHITE);
                    snd(Sfx.APPLAUSE);
                }
            } else {
                bvx = -bvx * 0.4f + s * 120;
                bvy = rr(-340, 340);
                bvz = 150;
                storm = 0;
                ping(Sfx.BALL, 0.8f, 0.7f);
            }
        }
    }

    // ---------------------------------------------------------------- time

    protected void update(float dt) {
        clocks(dt);
        cheer = Math.max(0, cheer - dt);
        if (ending >= 0) {
            ending += dt;
            if (ending > 2.4f) finish();
            return;
        }
        if (rest > 0) {
            rest -= dt;
            if (scorer >= 0) {
                // the ball lies in the net while everybody cheers
                bvx *= 0.9f;
                bvy *= 0.9f;
                bz = Math.max(0, bz + bvz * dt);
                bvz -= 900 * dt;
                if (rest <= 0) {
                    int s0 = scorer % 2;
                    scorer = -1;
                    boolean over0 = stage == 1 && goals[s0] >= 5 || stage == 2 || clock <= 0 && goals[0] != goals[1];
                    if (over0) end();
                    else kickOff(1 - s0);
                }
            } else if (rest <= 0) snd(Sfx.WHISTLE);
            return;
        }
        float was = clock;
        clock -= dt;
        if (clock < 10 && clock > 0 && (int) clock != (int) was) snd(Sfx.HURRY);
        if (clock <= 0) {
            if (goals[0] != goals[1]) {
                end();
                return;
            }
            if (was > 0) {
                fx.say(W / 2, H / 2 - 120, "NEXT GOAL WINS!", 60, GOLD);
                snd(Sfx.GONG);
            }
        }
        for (int i = 0; i < P; i++) {
            slide[i] -= dt;
            slideCool[i] -= dt;
            down[i] -= dt;
            kick[i] -= dt;
            grab[i] -= dt;
            boost[i] -= dt;
            if (hold[i] || charge[i] > 0 && !human0(i)) charge[i] += dt;
        }
        for (int i = 0; i < F; i++) runner(i, dt);
        for (int i = F; i < P; i++) keeper(i, dt);
        for (int i = 0; i < P; i++) for (int j = 0; j < i; j++) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d > 46 || d < 0.1f || down[i] > 0 || down[j] > 0) continue;
            float o = (46 - d) / 2 / d;
            x[i] += (x[i] - x[j]) * o;
            y[i] += (y[i] - y[j]) * o;
            x[j] -= (x[i] - x[j]) * o;
            y[j] -= (y[i] - y[j]) * o;
        }
        ball(dt);
        for (int i = 0; i < n; i++) score[i] = goals[i % 2] - goals[1 - i % 2];
    }

    void end() {
        ending = 0;
        snd(Sfx.WHISTLE);
        snd(Sfx.CROWD);
        for (int i = 0; i < n; i++) score[i] = goals[i % 2] - goals[1 - i % 2];
    }

    void runner(int i, float dt) {
        boolean me = human0(i);
        if (me) {
            mx[i] = sx[i];
            my[i] = sy[i];
        } else think(i, dt);
        float grip = level == 2 ? 2.6f : 10, sp = (level == 1 ? 238 : 262) * (owner == i ? 0.9f : 1) * (charge[i] > 0.15f ? 0.6f : 1) * (boost[i] > 0 ? 1.5f : 1);
        if (down[i] > 0) {
            vx[i] *= 0.9f;
            vy[i] *= 0.9f;
            if (owner == i) owner = -1;
        } else if (slide[i] > 0) {
            vx[i] *= 1 - dt * 1.4f;
            vy[i] *= 1 - dt * 1.4f;
            fx.puff(x[i], y[i] + 16, level == 2 ? 0x99FFFFFF : level == 1 ? 0x99E8CB84 : 0x8874B060);
        } else {
            vx[i] += (mx[i] * sp - vx[i]) * Math.min(1, dt * grip);
            vy[i] += (my[i] * sp - vy[i]) * Math.min(1, dt * grip);
            if (dist(0, 0, mx[i], my[i]) > 0.25f) face[i] = turn(face[i], ang(mx[i], my[i]), dt * 11);
        }
        x[i] = clamp(x[i] + vx[i] * dt, L() + 22, R() - 22);
        y[i] = clamp(y[i] + vy[i] * dt, T + 20, D - 16);
        power[i] = Math.min(1, power[i] + dt * 0.022f);
        if (slide[i] > 0) for (int j = 1 - i % 2; j < F; j += 2) if (down[j] <= 0 && dist(x[i], y[i], x[j], y[j]) < 48) {
            boolean had = owner == j;
            down[j] = 0.75f;
            vx[j] = vx[i] * 0.5f;
            vy[j] = vy[i] * 0.5f;
            slide[i] = Math.min(slide[i], 0.1f);
            fx.burst(x[j], y[j], WHITE, 8, 240);
            power[i] = Math.min(1, power[i] + 0.25f);
            if (i < n || j < n) snd(Sfx.PUNCH);
            if (human0(j) && !mute) Sfx.vibrate(40);
            if (had) {
                owner = -1;
                grab[j] = 0.8f;
                bvx = vx[i] * 0.55f + rr(-80, 80);
                bvy = vy[i] * 0.55f + rr(-80, 80);
                before = last;
                last = i;
            }
        }
    }

    void ball(float dt) {
        storm -= dt;
        if (owner >= 0) {
            float reach = 30 + Math.abs(sin(t * 9)) * 5;
            float to = x[owner] + cos(face[owner]) * reach, ty0 = y[owner] + sin(face[owner]) * reach + 8;
            bx += (to - bx) * Math.min(1, dt * 22);
            by += (ty0 - by) * Math.min(1, dt * 22);
            bvx = vx[owner];
            bvy = vy[owner];
            bz = Math.max(0, bz - dt * 200);
            bx = clamp(bx, L() + 8, R() - 8);
            return;
        }
        float drag = level == 1 ? 1.7f : level == 2 ? 0.45f : 0.85f;
        if (bz <= 0.5f) {
            bvx *= 1 - dt * drag;
            bvy *= 1 - dt * drag;
        }
        if (storm > 0) {
            bvy += curl * dt * 4;
            tn = (tn + 1) % tx.length;
            tx[tn] = bx;
            ty[tn] = by;
            tz[tn] = bz;
        }
        bvz -= 900 * dt;
        bz += bvz * dt;
        if (bz < 0) {
            bz = 0;
            bvz = bvz < -120 ? -bvz * 0.5f : 0;
        }
        bx += bvx * dt;
        by += bvy * dt;
        boolean mouth = Math.abs(by - H / 2) < GOAL && bz < 120;
        if (bx < L() || bx > R()) {
            if (mouth) {
                goal(bx < L() ? 1 : 0);
                return;
            }
            bx = clamp(bx, L(), R());
            bvx = -bvx * 0.75f;
            ping(Sfx.BALL, 0.5f, 0.7f);
        }
        if (by < T || by > D) {
            by = clamp(by, T, D);
            bvy = -bvy * 0.8f;
            ping(Sfx.BALL, 0.5f, 0.7f);
        }
        if (storm > 1) return;
        int b0 = -1;
        float best = 40;
        for (int i = 0; i < F; i++) if (down[i] <= 0 && grab[i] <= 0 && bz < 60) {
            float d = dist(x[i], y[i], bx, by) - (slide[i] > 0 ? 14 : 0);
            if (d < best) {
                best = d;
                b0 = i;
            }
        }
        if (b0 >= 0 && dist(0, 0, bvx - vx[b0], bvy - vy[b0]) < 1050) {
            if (last >= 0 && last != b0 && last % 2 == b0 % 2) {
                power[b0] = Math.min(1, power[b0] + 0.12f);
                before = last;
            } else if (last >= 0 && last % 2 != b0 % 2) before = -1;
            owner = b0;
            last = b0;
            storm = 0;
            if (hold[b0]) charge[b0] = 0.001f;
        }
    }

    void goal(int team) {
        int by0 = last >= 0 && last % 2 == team ? last : -1;
        goals[team]++;
        scorer = team;
        rest = 2.3f;
        cheer = 2.6f;
        bvx = team == 0 ? 90 : -90;
        bvy *= 0.2f;
        owner = -1;
        fx.flash = 0.8f;
        fx.shake = 18;
        fx.punch = 1;
        fx.confetti(W);
        fx.say(W / 2, H / 2 - 70, "GOAL!", 130, TEAM[team]);
        if (by0 >= 0 && by0 < n) {
            own[by0]++;
            deed(by0, Progress.GOALS, 1);
            fx.say(W / 2, H / 2 + 40, NAME[by0], 54, COL[by0]);
            if (before >= 0 && before < n && before != by0 && before % 2 == team) fx.say(W / 2, H / 2 + 96, Tr.f("PASS: #", NAME[before]), 32, COL[before]);
        }
        snd(Sfx.CROWD);
        snd(Sfx.WHISTLE);
        if (!mute) Sfx.vibrate(120);
    }

    // ---------------------------------------------------------------- picture

    private Bitmap plate;
    /** Pixels per unit of the painted ground. */
    private static float ps0() {
        return fine ? 1.3f : 0.75f;
    }

    private void paintPitch() {
        plate = Bitmap.createBitmap(Math.round(W * ps0()), Math.round(H * ps0()), Bitmap.Config.RGB_565);
        Canvas c = new Canvas(plate);
        c.scale(ps0(), ps0());
        float keep = res;
        res = ps0();
        java.util.Random r = new java.util.Random(level + 4);
        int[] stand = {0xFF2F3A6E, 0xFFE8CB84, 0xFF3A5A8A, 0xFF4A4458}, g0 = {0xFF57B04F, 0xFFF0D898, 0xFFD6EEFC, 0xFF6A6E80}, g1 = {0xFF4DA247, 0xFFE8CC86, 0xFFC4E4F8, 0xFF626678};
        rect(c, 0, 0, W, H, stand[level]);
        if (level != 1) for (int side = 0; side < 2; side++) for (int row = 0; row < 3; row++) for (float x0 = 12 + row % 2 * 13; x0 < W; x0 += 26) {
            float y0 = side == 0 ? 14 + row * 23 : H - 12 - row * 23;
            int[] shirt = {0xFFFF5A4F, 0xFF3F9BFF, 0xFFFFD23F, 0xFFF2F4FA, 0xFF7CD06A, 0xFFB98CFF};
            int[] fur = {0xFFF27F30, 0xFF7F88A3, 0xFFB47D4C, 0xFFF8F6F3, 0xFFFFB0C6, 0xFF66BE45};
            circ(c, x0, y0 + 9, 10, shirt[r.nextInt(6)]);
            int f = fur[r.nextInt(6)];
            circ(c, x0 - 5, y0 - 7, 4, f);
            circ(c, x0 + 5, y0 - 7, 4, f);
            circ(c, x0, y0, 8, f);
        }
        else {
            gbox(c, 0, 0, W, 66, 0, 0xFF3FA8E0, 0xFF7FD8F0);
            for (int k = 0; k < 14; k++) line(c, r.nextFloat() * W, 10 + r.nextFloat() * 44, r.nextFloat() * W, 14 + r.nextFloat() * 44, 3, 0x66FFFFFF);
            for (int k = 0; k < 9; k++) {
                float x0 = 60 + k * W / 9;
                if (k % 2 == 0) Scene.palm(c, x0, H - 6, 0.6f);
                else {
                    circ(c, x0, H - 38, 30, k % 4 == 1 ? 0xFFFF6B5A : 0xFF4F9BE8);
                    for (int q = 0; q < 4; q++) line(c, x0, H - 38, x0 + cos(q * 1.57f) * 28, H - 38 + sin(q * 1.57f) * 28, 6, WHITE);
                }
            }
        }
        // boards with adverts
        obox(c, L() - 14, T - 26, R() + 14, D + 26, 34, level == 1 ? 0xFFC98A4A : level == 2 ? 0xFFF2F6FC : 0xFFE8ECF6);
        String[] ad = {"HONK COLA", "GOOSE AIR", "OISHA ROOM", "MEGA MART", "CAPY SPA"};
        for (int k = 0; k < 5; k++) {
            text(c, ad[k], L() + (R() - L()) * (k + 0.5f) / 5, T - 16, 15, level == 1 ? WHITE : 0xFF5A6488);
            text(c, ad[(k + 2) % 5], L() + (R() - L()) * (k + 0.5f) / 5, D + 14, 15, level == 1 ? WHITE : 0xFF5A6488);
        }
        for (int k = 0; k < 2; k++) {
            float gx = k == 0 ? L() : R(), o = k == 0 ? -66 : 0;
            obox(c, gx + o, H / 2 - GOAL - 6, gx + o + 66, H / 2 + GOAL + 6, 8, 0xFF39405E);
            for (float q = 0; q <= 66; q += 11) line(c, gx + o + q, H / 2 - GOAL, gx + o + q, H / 2 + GOAL, 1.6f, 0x99FFFFFF);
            for (float q = -GOAL; q <= GOAL; q += 13) line(c, gx + o, H / 2 + q, gx + o + 66, H / 2 + q, 1.6f, 0x99FFFFFF);
        }
        int m = 12;
        for (int k = 0; k < m; k++) rect(c, L() + (R() - L()) * k / m, T, L() + (R() - L()) * (k + 1) / m + 1, D, k % 2 == 0 ? g0[level] : g1[level]);
        Scene.skin(c, level == 0 ? Scene.GRASS : level == 1 ? Scene.SAND : level == 2 ? Scene.ICE : Scene.STONE, L(), T, R(), D, 0);
        if (level == 0) Scene.grass(c, L() + 6, T + 12, R() - 6, D - 2, 40, 0xFF55AC4D, r);
        for (int k = 0; k < 160; k++) {
            float x0 = L() + r.nextFloat() * (R() - L()), y0 = T + r.nextFloat() * (D - T);
            if (level == 0) line(c, x0, y0, x0 + 3, y0 - 6, 2, 0x3320502A);
            else if (level == 1) circ(c, x0, y0, 2 + r.nextFloat() * 3, 0x33A07030);
            else if (level == 2) line(c, x0, y0, x0 + 40 * r.nextFloat(), y0 + 16 * r.nextFloat(), 1.6f, 0x66FFFFFF);
            else if (k % 3 == 0) circ(c, x0, y0, 2 + r.nextFloat() * 4, 0x33202030);
        }
        int w0 = level == 1 ? 0xCCB07030 : level == 2 ? 0xCC4F8FE0 : 0xDDFFFFFF;
        frame(c, L(), T, R(), D, 4, 5, w0);
        line(c, W / 2, T, W / 2, D, 5, w0);
        ring(c, W / 2, H / 2, 84, 5, w0);
        circ(c, W / 2, H / 2, 8, w0);
        for (int k = 0; k < 2; k++) {
            float gx = k == 0 ? L() : R(), s = k == 0 ? 1 : -1;
            frame(c, Math.min(gx, gx + s * 170), H / 2 - 185, Math.max(gx, gx + s * 170), H / 2 + 185, 3, 5, w0);
            line(c, gx, H / 2 - GOAL, gx, H / 2 + GOAL, 9, WHITE);
            for (int e = -1; e <= 1; e += 2) dot(c, gx, H / 2 + e * GOAL, 9, WHITE);
        }
        if (level == 0) for (int k = 0; k < 4; k++) glow(c, k % 2 == 0 ? L() : R(), k < 2 ? T : D, 330, 0x33FFFFE0);
        res = keep;
    }

    @Override
    protected void world(Canvas c) {
        if (plate == null) paintPitch();
        image(c, plate, 0, 0, W, H);
        if (cheer > 0) for (int k = 0; k < 9; k++) {
            float x0 = (k + 0.5f) * W / 9, y0 = k % 2 == 0 ? 34 : H - 30;
            star(c, x0 + sin(t * 9 + k) * 20, y0 + cos(t * 11 + k) * 9, 12, t * 5 + k, k % 3 == 0 ? GOLD : TEAM[k % 2]);
        }
        if (storm > 0) for (int k = 0; k < tx.length; k++) {
            int q = (tn - k + tx.length * 2) % tx.length;
            if (tx[q] == 0) continue;
            float z = 1 - k / (float) tx.length;
            circ(c, tx[q], ty[q] - tz[q], 17 * z, alpha(storm > 0 && stormBy >= 0 ? k % 2 == 0 ? 0xFFFFE27A : 0xFFFF7A1E : WHITE, 0.55f * z));
        }
        shadow(c, bx, by + 8, 14);
        for (float y0 = T - 40; y0 < D + 50; y0 += 40) {
            for (int i = 0; i < P; i++) if (y[i] >= y0 && y[i] < y0 + 40) runner(c, i);
            if (by >= y0 && by < y0 + 40) ballPic(c, bx, by - bz - 6, 13 + bz * 0.02f);
        }
        fx.draw(c);
        signs(c);
    }

    private void ballPic(Canvas c, float x0, float y0, float r) {
        if (storm > 0 && stormBy >= 0) glow(c, x0, y0, 56, 0xEEFF8A2E);
        circ(c, x0, y0, r + 2.5f, INK);
        circ(c, x0, y0, r, WHITE);
        float a0 = (bx + by) * 0.04f;
        circ(c, x0, y0, r * 0.36f, 0xFF2A2C40);
        for (int k = 0; k < 5; k++) circ(c, x0 + cos(a0 + k * 1.2566f) * r * 0.78f, y0 + sin(a0 + k * 1.2566f) * r * 0.78f, r * 0.22f, 0xFF2A2C40);
    }

    private void runner(Canvas c, int i) {
        int team = i % 2;
        float run = dist(0, 0, vx[i], vy[i]) > 50 && slide[i] <= 0 && down[i] <= 0 ? t * 15 + i : 0, r = 25;
        oval(c, x[i], y[i] + 22, 31, 14, alpha(TEAM[team], 0.55f));
        oval(c, x[i], y[i] + 22, 22, 9, 0x55100818);
        if (i < n && human[i]) {
            ring(c, x[i], y[i] + 20, 33, 4, COL[i]);
            float q = 5 + sin(t * 6) * 3;
            poly(c, COL[i], x[i] - 9, y[i] - 66 - q, x[i] + 9, y[i] - 66 - q, x[i], y[i] - 54 - q);
        }
        if (power[i] >= 1) glow(c, x[i], y[i], 52, alpha(GOLD, 0.5f + 0.3f * sin(t * 10)));
        if (charge[i] > 0.15f) {
            float k = clamp((charge[i] - 0.15f) / 0.75f, 0, 1);
            arc(c, x[i], y[i], 40, -90, 360 * k, 7, k >= 1 ? 0xFFFF5F3A : GOLD);
        }
        for (int e = -1; e <= 1; e += 2) {
            float q = run == 0 ? 0 : sin(run + e * 1.57f) * 11;
            float hx = x[i] + e * 10 + cos(face[i]) * q + (kick[i] > 0 && e > 0 ? cos(face[i]) * 19 : 0), hy = y[i] + 20 + sin(face[i]) * q * 0.6f + (kick[i] > 0 && e > 0 ? sin(face[i]) * 12 : 0);
            circ(c, hx, hy, 8.5f, INK);
            circ(c, hx, hy, 6, TEAM[team]);
        }
        boolean keeper = i >= F;
        float lean = down[i] > 0 ? 80 : slide[i] > 0 ? (vx[i] > 0 ? -58 : 58) : keeper && dive[i] > 0 ? (vy[i] > 0 ? 40 : -40) : clamp(vx[i] * 0.04f, -11, 11), y0 = y[i] - (run != 0 ? Math.abs(sin(run)) * 5 : 0) - 2;
        c.save();
        c.rotate(lean, x[i], y0);
        Look.draw(c, look[i], x[i], y0, r, cos(face[i]), sin(face[i]), down[i] > 0 ? DIZZY : cheer > 0 && scorer % 2 == team && scorer >= 0 ? HAPPY : charge[i] > 0 || slide[i] > 0 ? ANGRY : CALM);
        if (keeper) for (int e = -1; e <= 1; e += 2) {
            float up0 = dive[i] > 0 ? -20 : 6;
            circ(c, x[i] + e * 27, y0 + up0, 10, INK);
            circ(c, x[i] + e * 27, y0 + up0, 7.5f, 0xFFFFE27A);
        }
        c.restore();
        if (i < n) otext(c, NAME[i], x[i], y[i] + 44, 15, COL[i]);
    }

    private void signs(Canvas c) {
        boolean mid = views > 1;
        float y0 = mid ? H / 2 : 30;
        for (int side = 0; side < (mid && table ? 2 : 1); side++) {
            c.save();
            if (side == 1) c.rotate(180, W / 2, H / 2);
            float yy = mid ? H - 32 : 32, xx = W / 2;
            obox(c, xx - 150, yy - 25, xx + 150, yy + 25, 18, 0xFF241A3E);
            gbox(c, xx - 144, yy - 19, xx - 62, yy + 19, 12, light(TEAM[0], 0.2f), TEAM[0]);
            gbox(c, xx + 62, yy - 19, xx + 144, yy + 19, 12, light(TEAM[1], 0.2f), TEAM[1]);
            otext(c, String.valueOf(goals[0]), xx - 103, yy, 32, WHITE);
            otext(c, String.valueOf(goals[1]), xx + 103, yy, 32, WHITE);
            String s = stage == 1 ? Tr.t("TO 5") : stage == 2 || clock <= 0 ? Tr.t("GOLDEN") : (int) clock / 60 + ":" + ((int) clock % 60 < 10 ? "0" : "") + (int) clock % 60;
            if (!mid) otext(c, s, xx + 206, yy, 27, clock < 15 && stage == 0 ? 0xFFFF8A8A : WHITE);
            else text(c, s, xx, yy, fit(s, 25, 112), clock < 15 && stage == 0 ? 0xFFFF8A8A : WHITE);
            c.restore();
        }
        if (ending >= 0) {
            int k = goals[0] > goals[1] ? 0 : 1;
            otext(c, Tr.f("# WINS!", Tr.t(SIDE[k])), W / 2, H / 2, 84, TEAM[k]);
        } else if (rest > 0 && scorer < 0 && t < 3) otext(c, SIDE[0], W * 0.27f, H / 2 - 100, 40, TEAM[0]);
        if (rest > 0 && scorer < 0 && t < 3) otext(c, SIDE[1], W * 0.73f, H / 2 - 100, 40, TEAM[1]);
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        float g = grip(v);
        if (human[i] && t < 9) text(c, "HOLD HIT FOR A STRONG SHOT. GLOWING: STORM SHOT!", w / 2, h - (views > 1 ? 74 : 16) * g, fit("HOLD HIT FOR A STRONG SHOT. GLOWING: STORM SHOT!", 16 * g, w * 0.55f), WHITE);
    }

    @Override
    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) {
            circ(c, x0, y0, s * 0.85f, col);
            circ(c, x0, y0, s * 0.3f, 0xFF2A2C40);
            for (int q = 0; q < 5; q++) circ(c, x0 + cos(q * 1.2566f - 1.57f) * s * 0.66f, y0 + sin(q * 1.2566f - 1.57f) * s * 0.66f, s * 0.17f, 0xFF2A2C40);
        } else super.icon(c, i, k, x0, y0, s, col);
    }

    @Override
    public int result() {
        // Goals ahead of the other team, for the best placed person.
        int b0 = 0;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) b0 = Math.max(b0, goals[i % 2] - goals[1 - i % 2]);
        return b0;
    }

    @Override
    public String summary() {
        int b0 = 0;
        for (int i = 1; i < n; i++) if (own[i] > own[b0]) b0 = i;
        String s = goals[0] + " : " + goals[1];
        return own[b0] == 0 ? s : s + "   " + Tr.f("TOP SCORER: # (#)", NAME[b0], own[b0]);
    }

    @Override
    public String scoreText(int i) {
        return Tr.f("GOALS: #", own[i]);
    }

    @Override
    public int poster() {
        return 14;
    }

    @Override
    public boolean posing() {
        return storm > 0.2f && Math.abs(bx - W / 2) > W * 0.2f && Math.abs(bx - W / 2) < W * 0.36f;
    }
}
