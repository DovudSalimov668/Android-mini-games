package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Mining race: dig, carry the gems home, buy a better drill, dig deeper. Everybody shares one mine. */
public class DeepDig extends BigGame {
    static final int GW = 48, GH = 108, CORE = 100;
    static final float S = 48;
    /** Ground: 0 air, 1 dirt, 2 stone, 3 hard rock, 4..10 gems, 11 lava, 12 bedrock, 13 the core, 14 chest, 15 gas. */
    static final int AIR = 0, DIRT = 1, STONE = 2, ROCK = 3, COAL = 4, DIAMOND = 10, LAVA = 11, BED = 12, HEART = 13, CHEST = 14, GAS = 15;
    static final int[] WORTH = {0, 0, 0, 0, 5, 12, 25, 50, 90, 150, 300, 0, 0, 1000, 0, 0};
    static final int[] GEM = {0, 0, 0, 0, 0xFF3A3A48, 0xFFE08A4A, 0xFFD5DEEA, 0xFFFFC93C, 0xFF3FD08A, 0xFFFF4F6D, 0xFF8FE8FF};
    static final float[] HARD = {0, 0.26f, 0.5f, 1.05f, 0.42f, 0.46f, 0.55f, 0.65f, 0.8f, 0.95f, 1.2f, 0, 0, 5, 0.6f, 0.4f};

    static final int DRILL = 0, BAG = 1, CELL = 2, JET = 3, BOMBS = 4;
    static final String[] PART = {"DRILL", "BAG", "BATTERY", "JET", "DYNAMITE"};
    static final int[][] PRICE = {{60, 160, 380, 800}, {40, 110, 260, 560}, {40, 110, 260, 560}, {50, 130, 280, 520}, {25, 25, 25, 25}};
    static final float[] POWER = {1, 1.6f, 2.4f, 3.6f, 5.4f}, LAST = {55, 75, 100, 130, 170};
    static final int[] ROOM = {8, 14, 22, 34, 52};
    static final int[] GOAL = {1500, 0, 0};

    final byte[] map = new byte[GW * GH];
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], cell = new float[4], dig = new float[4], beam = new float[4], stun = new float[4], hp = new float[4], face = new float[4], shopT = new float[4], moved = new float[4], safe = new float[4], bombCool = new float[4], idle = new float[4];
    final int[][] have = new int[4][5];
    final int[] money = new int[4], earned = new int[4], load = new int[4], worth = new int[4], digX = new int[4], digY = new int[4], choice = new int[4], deep = new int[4], gems = new int[4], goalX = new int[4], goalY = new int[4];
    final boolean[] shop = new boolean[4], ground = new boolean[4], homeward = new boolean[4], hot = new boolean[4];
    float clock = 300, gravity = 1, ending = -1;

    static final int B = 14;
    final float[] bx = new float[B], by = new float[B], bvx = new float[B], bvy = new float[B], bt = new float[B];
    final int[] bo = new int[B];
    static final int X = 90;
    final float[] ex = new float[X], ey = new float[X], evx = new float[X], evy = new float[X], et = new float[X], el = new float[X], er = new float[X];
    final int[] ec = new int[X];
    int en;

    public DeepDig() {
        split = true;
        labelA = "DYNAMITE";
        labelB = "GO HOME";
    }

    protected void init() {
        gravity = stage == 1 ? 0.55f : 1;
        for (int j = 0; j < GH; j++) for (int i = 0; i < GW; i++) {
            float d = j / (float) CORE;
            int k = DIRT;
            float q = rnd.nextFloat();
            if (q < d * 0.75f) k = ROCK;
            else if (q < 0.18f + d * 0.6f) k = STONE;
            float g = rnd.nextFloat();
            if (j > 1 && g < (stage == 1 ? 0.2f : 0.15f)) {
                // Deeper ground holds better gems.
                int best = (int) (d * 7.4f + rr(-1.6f, 1.2f));
                k = COAL + Math.max(0, Math.min(6, best));
            }
            if (j > 14 && rnd.nextFloat() < (stage == 2 ? 0.075f : 0.028f) * (0.5f + d)) k = LAVA;
            if (j > 10 && rnd.nextFloat() < 0.012f) k = GAS;
            if (j > 6 && rnd.nextFloat() < 0.006f) k = CHEST;
            if (i == 0 || i == GW - 1 || j >= GH - 1) k = BED;
            if (j == 0 && Math.abs(i - 23.5f) < 4) k = BED;
            map[i + j * GW] = (byte) k;
        }
        // caves
        for (int k = 0; k < 26; k++) {
            int cx0 = 3 + ri(GW - 6), cy0 = 8 + ri(CORE - 14), r = 1 + ri(3);
            for (int j = -r; j <= r; j++) for (int i = -r - 1; i <= r + 1; i++) if (i * i + j * j * 2 <= r * r + 1 && at(cx0 + i, cy0 + j) != BED) set(cx0 + i, cy0 + j, AIR);
        }
        for (int j = CORE - 2; j <= CORE + 2; j++) for (int i = 20; i < 28; i++) set(i, j, i > 21 && i < 26 && j > CORE - 2 && j < CORE + 2 ? HEART : ROCK);
        for (int i = 0; i < n; i++) {
            x[i] = (17 + i * 4.6f) * S;
            y[i] = -20;
            cell[i] = 1;
            hp[i] = 1;
            have[i][BOMBS] = 2;
            digX[i] = -1;
            face[i] = 1;
            goalX[i] = -1;
        }
        for (int k = 0; k < 4; k++) camX[k] = Float.NaN;
    }

    int at(int i, int j) {
        return j < 0 ? AIR : i < 0 || i >= GW || j >= GH ? BED : map[i + j * GW];
    }

    void set(int i, int j, int k) {
        if (i < 0 || j < 0 || i >= GW || j >= GH) return;
        map[i + j * GW] = (byte) k;
        touch(i, j);
    }

    boolean solid(int i, int j) {
        int k = at(i, j);
        return k != AIR && k != LAVA;
    }

    boolean free(float px, float py) {
        float r = 16;
        return !solid((int) Math.floor((px - r) / S), (int) Math.floor((py - r) / S)) && !solid((int) Math.floor((px + r) / S), (int) Math.floor((py - r) / S))
                && !solid((int) Math.floor((px - r) / S), (int) Math.floor((py + r) / S)) && !solid((int) Math.floor((px + r) / S), (int) Math.floor((py + r) / S));
    }

    // ---------------------------------------------------------------- buttons

    protected void pressA(int i, boolean dn) {
        if (!dn || stun[i] > 0) return;
        if (shop[i]) {
            buy(i, choice[i]);
            return;
        }
        if (have[i][BOMBS] <= 0 || bombCool[i] > 0) {
            snd(Sfx.TICK);
            return;
        }
        for (int k = 0; k < B; k++) if (bt[k] <= 0) {
            bt[k] = 1.3f;
            bx[k] = x[i];
            by[k] = y[i];
            bvx[k] = sx[i] * 300;
            bvy[k] = sy[i] * 300 - 60;
            bo[k] = i;
            have[i][BOMBS]--;
            bombCool[i] = 0.5f;
            snd(Sfx.WHOOSH);
            return;
        }
    }

    protected void pressB(int i, boolean dn) {
        if (shop[i] && dn) leave(i);
    }

    protected float ready(int i, int k) {
        return k == 0 ? have[i][BOMBS] > 0 || shop[i] ? 1 : 0.001f : beam[i] > 0 ? beam[i] : 1;
    }

    void leave(int i) {
        shop[i] = false;
        shopT[i] = 1.5f;
        vy[i] = -260;
        vx[i] = i % 2 == 0 ? -240 : 240;
    }

    int price(int i, int k) {
        return k == BOMBS ? PRICE[k][0] : have[i][k] < 4 ? PRICE[k][have[i][k]] : 0;
    }

    boolean buy(int i, int k) {
        int p = price(i, k);
        if (p == 0 || money[i] < p || k == BOMBS && have[i][k] >= 9) {
            if (human[i]) snd(Sfx.BUZZ);
            return false;
        }
        money[i] -= p;
        have[i][k]++;
        if (k == CELL) cell[i] = 1;
        if (human[i]) snd(Sfx.BUILD);
        return true;
    }

    void home(int i, boolean safeTrip) {
        puffs(x[i], y[i], 12, LIGHT[i]);
        x[i] = (22.6f + i * 0.6f) * S;
        y[i] = -40;
        vx[i] = vy[i] = 0;
        beam[i] = 0;
        homeward[i] = false;
        goalX[i] = -1;
        if (!safeTrip) {
            worth[i] = worth[i] / 2;
            hp[i] = 1;
        }
        arrive(i);
        snd(Sfx.MAGIC);
    }

    void arrive(int i) {
        if (worth[i] > 0) {
            money[i] += worth[i];
            earned[i] += worth[i];
            say(i, "+" + worth[i], GOLD);
            if (human[i]) snd(Sfx.COIN);
        }
        worth[i] = load[i] = 0;
        cell[i] = 1;
        hp[i] = 1;
        shop[i] = true;
        choice[i] = 0;
        score[i] = earned[i];
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (stun[i] > 0) return;
        if (shop[i]) {
            if (!every(i, dt, 0.5f, 2)) return;
            // the drill first, then whatever is cheapest
            int[] order = {DRILL, BAG, CELL, JET};
            int want = order[0];
            for (int k : order) if (have[i][k] < have[i][want]) want = k;
            if (have[i][want] < 4 && money[i] >= price(i, want)) {
                buy(i, want);
                return;
            }
            if (have[i][BOMBS] < 2 && money[i] >= 60) {
                buy(i, BOMBS);
                return;
            }
            leave(i);
            return;
        }
        int cx0 = (int) Math.floor(x[i] / S), cy0 = (int) Math.floor(y[i] / S);
        if (load[i] >= ROOM[have[i][BAG]] || cell[i] < 0.16f || hp[i] < 0.35f || worth[i] > 0 && level == 0 && earned[i] + worth[i] >= GOAL[0]) homeward[i] = true;
        button(i, 1, homeward[i]);
        if (homeward[i]) {
            stick(i, 0, 0);
            return;
        }
        if (cy0 < 0) {
            // on the grass: walk to one's own hole
            int hole = new int[]{16, 31, 12, 35}[i];
            goalX[i] = -1;
            if (cx0 != hole && !(deep[i] > 1 && at(cx0, 0) == AIR)) stick(i, cx0 < hole ? 1 : -1, Math.abs(vx[i]) < 20 && t % 2 < 0.5f ? -1 : 0);
            else stick(i, clamp(((cx0 + 0.5f) * S - x[i]) / 14, -0.4f, 0.4f), 1);
            return;
        }
        if (goalX[i] < 0 || at(goalX[i], goalY[i]) == AIR || idle[i] > 2.5f || every(i, dt, 3, 1)) {
            idle[i] = 0;
            float best = -1e9f;
            int gx = cx0, gy = cy0 + 4;
            int r = 5 + Math.round(sk[i] * 3);
            for (int b0 = -2; b0 <= r; b0++) for (int a0 = -r; a0 <= r; a0++) {
                int k = at(cx0 + a0, cy0 + b0);
                if (k < COAL || k > DIAMOND && k != CHEST && k != HEART) continue;
                float v = (k == CHEST ? 90 : k == HEART ? 1000 : WORTH[k]) / (1.2f + Math.abs(a0) * 1.1f + Math.max(0, b0) + (b0 < 0 ? 5 : 0)) + rr(0, 2);
                if (v > best) {
                    best = v;
                    gx = cx0 + a0;
                    gy = cy0 + b0;
                }
            }
            if (best < 3 + cy0 * 0.09f || level == 1 && chance(0.6f)) {
                // nothing nice nearby: go down, in one's own part of the mine
                gx = (int) clamp(cx0 + ri(5) - 2 + (cy0 < 1 ? i % 2 == 0 ? -4 : 4 : 0), 2, GW - 3);
                gy = cy0 + 5;
                if (level == 1 && cy0 > CORE - 14) gx = 23;
            }
            goalX[i] = gx;
            goalY[i] = Math.min(gy, GH - 3);
        }
        int dx = goalX[i] - cx0, dy = goalY[i] - cy0;
        float px = (cx0 + 0.5f) * S - x[i];
        boolean lavaBelow = at(cx0, cy0 + 1) == LAVA || at(cx0, cy0 + 1) == AIR && at(cx0, cy0 + 2) == LAVA;
        if (dy > 0 && !lavaBelow && (Math.abs(dx) <= dy || dx == 0)) stick(i, clamp(px / 14, -0.4f, 0.4f), 1);
        else if (dy < 0 && Math.abs(dx) < 1) stick(i, clamp(px / 14, -0.4f, 0.4f), -1);
        else {
            int side = dx != 0 ? dx > 0 ? 1 : -1 : i % 2 == 0 ? 1 : -1;
            if (at(cx0 + side, cy0) == LAVA || at(cx0 + side, cy0) == BED) {
                goalX[i] = -1;
                side = -side;
            }
            stick(i, side, dy < 0 || at(cx0 + side, cy0 + 1) == LAVA ? -0.5f : 0);
        }
        if (Math.abs(vx[i]) + Math.abs(vy[i]) < 20 && dig[i] <= 0) idle[i] += dt;
        if (have[i][BOMBS] > 0 && chance(0.0016f)) {
            button(i, 0, true);
            button(i, 0, false);
        }
    }

    // ---------------------------------------------------------------- time

    protected void update(float dt) {
        clocks(dt);
        clock -= dt;
        for (int i = 0; i < n; i++) miner(i, dt);
        for (int k = 0; k < B; k++) if (bt[k] > 0) {
            bt[k] -= dt;
            bvy[k] += 900 * gravity * dt;
            float nx = bx[k] + bvx[k] * dt, ny = by[k] + bvy[k] * dt;
            if (solid((int) Math.floor(nx / S), (int) Math.floor(by[k] / S))) bvx[k] *= -0.4f;
            else bx[k] = nx;
            if (solid((int) Math.floor(bx[k] / S), (int) Math.floor((ny + 10) / S))) {
                bvy[k] *= -0.3f;
                bvx[k] *= 0.8f;
            } else by[k] = ny;
            if (bt[k] <= 0) blast(bx[k], by[k], bo[k], 2.6f);
        }
        for (int k = 0; k < X; k++) if (et[k] > 0) {
            et[k] -= dt;
            evy[k] += 500 * gravity * dt;
            ex[k] += evx[k] * dt;
            ey[k] += evy[k] * dt;
        }
        if (ending >= 0) {
            ending += dt;
            if (ending > 2.2f) finish();
            return;
        }
        boolean over0 = level == 2 && clock <= 0 || clock < -600;
        for (int i = 0; i < n; i++) over0 |= level == 0 && earned[i] >= GOAL[0];
        if (over0) end();
        else if (level == 2 && clock < 10 && (int) clock != (int) (clock + dt)) snd(Sfx.HURRY);
    }

    void end() {
        if (ending >= 0) return;
        ending = 0;
        snd(Sfx.GONG);
        for (int i = 0; i < n; i++) deeds[Progress.DEPTH] = Math.max(deeds[Progress.DEPTH], human[i] ? Math.min(CORE, deep[i]) : 0);
    }

    void miner(int i, float dt) {
        safe[i] -= dt;
        shopT[i] -= dt;
        bombCool[i] -= dt;
        if (shop[i]) {
            moved[i] -= dt;
            if (human[i]) {
                if (Math.abs(sx[i]) < 0.3f) moved[i] = 0;
                else if (moved[i] <= 0) {
                    choice[i] = (choice[i] + (sx[i] > 0 ? 1 : 4)) % 5;
                    moved[i] = 0.28f;
                    snd(Sfx.TICK);
                }
                if (sy[i] > 0.8f || sy[i] < -0.8f) leave(i);
            }
            return;
        }
        if (stun[i] > 0) {
            stun[i] -= dt;
            sx[i] *= 0.2f;
            sy[i] = 0;
        }
        // Holding the second button calls the lift.
        if (b[i] && stun[i] <= 0 && y[i] > S) {
            beam[i] += dt / 1.3f;
            if (beam[i] >= 1) {
                home(i, true);
                return;
            }
        } else beam[i] = Math.max(0, beam[i] - dt * 3);
        boolean fly = sy[i] < -0.35f && beam[i] <= 0;
        float jet = 1 + have[i][JET] * 0.2f, speed = 190 * jet;
        cell[i] -= dt / LAST[have[i][CELL]] * (y[i] < 0 ? 0 : fly ? 1.5f : 1);
        if (cell[i] <= 0) {
            say(i, "OUT OF POWER!", 0xFFFF8A8A);
            home(i, false);
            return;
        }
        float k = Math.min(1, dt * 9);
        vx[i] += ((beam[i] > 0 ? 0 : sx[i]) * speed - vx[i]) * k;
        if (fly) vy[i] += (sy[i] * 330 * jet - vy[i]) * Math.min(1, dt * 5);
        else vy[i] = Math.min(640, vy[i] + 1250 * gravity * dt);
        if (Math.abs(sx[i]) > 0.3f) face[i] = sx[i] > 0 ? 1 : -1;
        int cx0 = (int) Math.floor(x[i] / S), cy0 = (int) Math.floor(y[i] / S);
        ground[i] = solid(cx0, (int) Math.floor((y[i] + 20) / S)) || solid((int) Math.floor((x[i] - 14) / S), (int) Math.floor((y[i] + 20) / S)) || solid((int) Math.floor((x[i] + 14) / S), (int) Math.floor((y[i] + 20) / S));
        // which block is being pushed?
        int tx = -1, ty = -1;
        if (beam[i] <= 0 && stun[i] <= 0) {
            if (sy[i] > 0.5f && sy[i] >= Math.abs(sx[i]) && ground[i]) {
                tx = cx0;
                ty = cy0 + 1;
            } else if (Math.abs(sx[i]) > 0.45f && solid((int) Math.floor((x[i] + face[i] * 21) / S), cy0)) {
                tx = (int) Math.floor((x[i] + face[i] * 21) / S);
                ty = cy0;
            } else if (sy[i] < -0.6f && have[i][DRILL] > 1 && solid(cx0, (int) Math.floor((y[i] - 21) / S))) {
                tx = cx0;
                ty = (int) Math.floor((y[i] - 21) / S);
            }
        }
        int what = tx < 0 ? 0 : at(tx, ty);
        if (what > 0 && what != BED && what != LAVA) {
            if (tx != digX[i] || ty != digY[i]) dig[i] = 0;
            digX[i] = tx;
            digY[i] = ty;
            float before = dig[i];
            dig[i] += dt * POWER[have[i][DRILL]] / HARD[what];
            if ((int) (before * 5) != (int) (dig[i] * 5)) {
                if (human[i]) Sfx.play(Sfx.DIG, mute ? 0 : 0.4f, rr(0.85f, 1.2f));
                bits((tx + 0.5f) * S, (ty + 0.5f) * S, 3, soil(what, ty));
            }
            // slide into line with the block
            if (ty != cy0) x[i] += ((cx0 + 0.5f) * S - x[i]) * Math.min(1, dt * 10);
            if (dig[i] >= 1) {
                dig[i] = 0;
                digX[i] = -1;
                break0(i, tx, ty, what);
            }
        } else {
            dig[i] = 0;
            digX[i] = -1;
        }
        float nx = x[i] + vx[i] * dt, ny = y[i] + vy[i] * dt;
        if (free(nx, y[i])) x[i] = nx;
        else vx[i] = 0;
        if (free(x[i], ny)) y[i] = ny;
        else {
            if (vy[i] > 520 && human[i]) snd(Sfx.LAND);
            vy[i] = 0;
            // rest exactly on the block
            float rest = (float) Math.floor((y[i] + 16) / S) * S + S - 16.5f;
            if (rest > y[i] && rest - y[i] < 16 && free(x[i], rest)) y[i] = rest;
        }
        x[i] = clamp(x[i], S + 17, (GW - 1) * S - 17);
        if (y[i] < -420) {
            y[i] = -420;
            vy[i] = 0;
        }
        deep[i] = Math.max(deep[i], cy0);
        boolean lava = at(cx0, cy0) == LAVA || at(cx0, (int) Math.floor((y[i] + 17) / S)) == LAVA;
        hot[i] = lava;
        if (lava) {
            vy[i] = -330;
            harm(i, 0.22f, "HOT!");
        }
        if (y[i] < 10 && y[i] > -60 && Math.abs(x[i] / S - 24) < 1.5f && shopT[i] <= 0) arrive(i);
    }

    void harm(int i, float d, String s) {
        if (safe[i] > 0 || shop[i]) return;
        hp[i] -= d;
        safe[i] = 0.7f;
        say(i, s, 0xFFFF8A5A);
        if (human[i]) {
            snd(Sfx.HIT);
            if (!mute) Sfx.vibrate(40);
        }
        if (hp[i] <= 0) {
            say(i, "RESCUED!", 0xFFFF8A8A);
            home(i, false);
        }
    }

    void break0(int i, int tx, int ty, int what) {
        set(tx, ty, AIR);
        bits((tx + 0.5f) * S, (ty + 0.5f) * S, 7, soil(what, ty));
        if (what >= COAL && what <= DIAMOND) {
            if (load[i] >= ROOM[have[i][BAG]]) say(i, "THE BAG IS FULL!", 0xFFFFE27A);
            else {
                load[i]++;
                worth[i] += WORTH[what];
                gems[i]++;
                deed(i, Progress.GEMS, 1);
                say(i, "+" + WORTH[what], light(GEM[what], 0.4f));
                if (human[i]) Sfx.play(Sfx.COIN, mute ? 0 : 0.6f, 0.8f + (what - COAL) * 0.09f);
            }
        } else if (what == CHEST) {
            int gift = 40 + ty * 4;
            if (chance(0.5f)) {
                worth[i] += gift;
                say(i, Tr.f("TREASURE! +#", gift), GOLD);
            } else {
                have[i][BOMBS] = Math.min(9, have[i][BOMBS] + 3);
                cell[i] = 1;
                say(i, "SUPPLIES!", 0xFF7CF29A);
            }
            if (human[i]) snd(Sfx.CHEST);
        } else if (what == GAS) blast((tx + 0.5f) * S, (ty + 0.5f) * S, -1, 2);
        else if (what == HEART && ending < 0) {
            earned[i] += WORTH[HEART];
            money[i] += WORTH[HEART];
            score[i] = earned[i];
            say(i, "THE CORE!", GOLD);
            snd(Sfx.APPLAUSE);
            deep[i] = CORE;
            if (level == 1) {
                score[i] += 100000;
                end();
            }
        }
    }

    void blast(float px, float py, int who, float r) {
        near(Sfx.BOOM, px, py);
        for (int k = 0; k < 18; k++) spark(px, py, rr(-420, 420), rr(-460, 220), rr(5, 14), 0.6f, k % 3 == 0 ? 0xFFFFE27A : k % 3 == 1 ? 0xFFFF8A2E : 0xFF5A4A54);
        int cx0 = (int) Math.floor(px / S), cy0 = (int) Math.floor(py / S), m = (int) Math.ceil(r);
        for (int j = -m; j <= m; j++) for (int i = -m; i <= m; i++) {
            int k = at(cx0 + i, cy0 + j);
            if (i * i + j * j > r * r || k == AIR || k == BED || k == HEART || cy0 + j < 0) continue;
            if (k >= COAL && k <= DIAMOND && who >= 0) {
                if (load[who] < ROOM[have[who][BAG]]) {
                    load[who]++;
                    worth[who] += WORTH[k];
                    gems[who]++;
                    deed(who, Progress.GEMS, 1);
                }
            }
            set(cx0 + i, cy0 + j, AIR);
        }
        for (int i = 0; i < n; i++) if (!shop[i] && dist(px, py, x[i], y[i]) < (r + 0.6f) * S) {
            if (i == who) continue;
            stun[i] = 1;
            vx[i] = x[i] > px ? 380 : -380;
            vy[i] = -330;
            harm(i, 0.3f, "BOOM!");
        }
    }

    void near(int id, float px, float py) {
        float d = 1e9f;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) d = Math.min(d, dist(px, py, x[i], y[i]));
        float v = clamp(1.1f - d / 900, 0, 1);
        if (v > 0.05f && !mute) Sfx.play(id, v, 1);
    }

    /** Words above a player, seen in every picture. */
    final String[] word = new String[4];
    final float[] wordT = new float[4];
    final int[] wordCol = new int[4];

    void say(int i, String s, int col) {
        word[i] = s;
        wordT[i] = t + 1.1f;
        wordCol[i] = col;
    }

    void spark(float px, float py, float v0, float v1, float r, float life, int col) {
        en = (en + 1) % X;
        ex[en] = px;
        ey[en] = py;
        evx[en] = v0;
        evy[en] = v1;
        er[en] = r;
        et[en] = el[en] = life;
        ec[en] = col;
    }

    void bits(float px, float py, int m, int col) {
        for (int k = 0; k < m; k++) spark(px + rr(-14, 14), py + rr(-14, 14), rr(-130, 130), rr(-190, 20), rr(3, 6), 0.45f, col);
    }

    void puffs(float px, float py, int m, int col) {
        for (int k = 0; k < m; k++) spark(px, py, rr(-200, 200), rr(-260, 60), rr(4, 9), 0.5f, col);
    }

    // ---------------------------------------------------------------- the ground picture

    static final int CH = 12;
    /** Pixels per unit of the painted ground. */
    private static float cs0() {
        return fine ? 1 : 0.75f;
    }
    private final Bitmap[] chunk = new Bitmap[GW / CH * (GH / CH)];
    private final long[] seen = new long[chunk.length];
    private long clockC;
    private int alive0;
    private static final int[][] SOIL = {{0xFF9A6A42, 0xFF7E5236, 0xFF5E4038, 0xFF46344A, 0xFF382A48}, {0xFFA8ACC0, 0xFF8C90A8, 0xFF6E728E, 0xFF545876, 0xFF40425E}, {0xFF9A4A38, 0xFF823A30, 0xFF66302E, 0xFF4E262C, 0xFF3C1E2A}};

    int soil(int k, int j) {
        int[] s = SOIL[stage];
        float q = clamp(j / (float) CORE, 0, 0.999f) * 4;
        int c0 = mix(s[(int) q], s[(int) q + 1], q - (int) q);
        return k == STONE ? mix(c0, 0xFF8A8A98, 0.35f) : k == ROCK ? mix(shade(c0, 0.25f), 0xFF5A5A70, 0.4f) : c0;
    }

    /** A block has changed: it and its neighbours are painted again. */
    private void touch(int i, int j) {
        for (int b0 = -1; b0 <= 1; b0++) for (int a0 = -1; a0 <= 1; a0++) {
            int u = i + a0, v = j + b0;
            if (u < 0 || v < 0 || u >= GW || v >= GH) continue;
            int id = u / CH + v / CH * (GW / CH);
            if (id >= chunk.length || chunk[id] == null) continue;
            Canvas c = new Canvas(chunk[id]);
            c.scale(cs0(), cs0());
            c.translate(-(u / CH) * CH * S, -(v / CH) * CH * S);
            float keep = res;
            res = cs0();
            tile(c, u, v);
            res = keep;
        }
    }

    private Bitmap chunk(int id) {
        seen[id] = ++clockC;
        if (chunk[id] != null) return chunk[id];
        Bitmap b = null;
        if (alive0 >= 20) {
            // reuse the picture that has not been looked at for the longest time
            int old = -1;
            for (int k = 0; k < chunk.length; k++) if (chunk[k] != null && (old < 0 || seen[k] < seen[old])) old = k;
            b = chunk[old];
            chunk[old] = null;
        } else {
            b = Bitmap.createBitmap(Math.round(CH * S * cs0()), Math.round(CH * S * cs0()), Bitmap.Config.RGB_565);
            alive0++;
        }
        chunk[id] = b;
        Canvas c = new Canvas(b);
        float keep = res;
        res = cs0();
        c.scale(cs0(), cs0());
        int cx0 = id % (GW / CH) * CH, cy0 = id / (GW / CH) * CH;
        c.translate(-cx0 * S, -cy0 * S);
        for (int j = cy0; j < cy0 + CH; j++) for (int i = cx0; i < cx0 + CH; i++) tile(c, i, j);
        res = keep;
        return b;
    }

    private void tile(Canvas c, int i, int j) {
        float l = i * S, t0 = j * S;
        int k = at(i, j), h0 = (i * 7349 + j * 9151) & 1023;
        c.save();
        c.clipRect(l, t0, l + S, t0 + S);
        int back = shade(soil(DIRT, j), 0.62f);
        rect(c, l, t0, l + S, t0 + S, back);
        circ(c, l + h0 % 40 + 4, t0 + h0 / 3 % 40 + 4, 5, shade(back, 0.15f));
        if (k == LAVA) {
            rect(c, l, t0, l + S, t0 + S, 0xFFE84A12);
            circ(c, l + 14, t0 + 16, 11, 0xFFFF8A1E);
            circ(c, l + 34, t0 + 33, 9, 0xFFFFC93C);
        } else if (k != AIR) {
            int col = k == BED ? 0xFF3A3448 : soil(k >= COAL && k <= DIAMOND || k == CHEST || k == GAS ? j % 5 > 2 ? STONE : DIRT : k, j);
            if (k == HEART) col = 0xFFFFB02E;
            rect(c, l, t0, l + S, t0 + S, light(col, h0 % 5 * 0.014f));
            circ(c, l + h0 % 37 + 5, t0 + h0 / 5 % 37 + 5, 4 + h0 % 4, shade(col, 0.13f));
            circ(c, l + h0 / 7 % 37 + 5, t0 + h0 / 11 % 37 + 5, 3, light(col, 0.15f));
            Scene.earth(c, l, t0, S, k == STONE || k == ROCK || k == BED);
            // grit; bevelled edges for stone
            int seed = h0 * 31 + 7;
            for (int q = 0; q < 16; q++) {
                seed = seed * 1103515245 + 12345;
                float gx = l + (seed >>> 8 & 63) * S / 64, gy = t0 + (seed >>> 16 & 63) * S / 64;
                circ(c, gx, gy, 0.8f + (seed >>> 24 & 3) * 0.5f, q % 2 == 0 ? shade(col, 0.24f) : light(col, 0.2f));
            }
            if (k == STONE || k == ROCK || k == BED) {
                line(c, l + 4, t0 + 3, l + S - 5, t0 + 3, 2, light(col, 0.24f));
                line(c, l + 3, t0 + 4, l + 3, t0 + S - 5, 2, light(col, 0.14f));
                line(c, l + 4, t0 + S - 3, l + S - 4, t0 + S - 3, 2, shade(col, 0.28f));
            }
            if (k == STONE || k == ROCK || k == BED) {
                line(c, l + 6, t0 + 15, l + 24, t0 + 11, 3, shade(col, 0.2f));
                line(c, l + 24, t0 + 11, l + 42, t0 + 17, 3, shade(col, 0.2f));
                if (k != STONE) line(c, l + 13, t0 + 35, l + 38, t0 + 31, 3, shade(col, 0.25f));
            }
            // edges towards the open
            int rim = shade(col, 0.45f);
            if (!solid(i, j - 1)) {
                rect(c, l, t0, l + S, t0 + 6, j == 0 ? stage == 0 ? 0xFF5FBF4A : light(col, 0.3f) : light(col, 0.22f));
                if (j == 0 && stage == 0) for (int q = 0; q < 6; q++) line(c, l + q * 9 + 3, t0 + 6, l + q * 9 + 4, t0 + 13, 4, 0xFF4FA83E);
            }
            if (!solid(i, j + 1)) rect(c, l, t0 + S - 5, l + S, t0 + S, rim);
            if (!solid(i - 1, j)) rect(c, l, t0, l + 4, t0 + S, rim);
            if (!solid(i + 1, j)) rect(c, l + S - 4, t0, l + S, t0 + S, rim);
            float mx = l + S / 2, my = t0 + S / 2;
            if (k >= COAL && k <= DIAMOND) {
                int g = GEM[k];
                for (int q = 0; q < 3; q++) {
                    float gx = mx + (q - 1) * 12, gy = my + (q == 1 ? -7 : 7) + h0 % 5 - 2, z = k > 7 ? 9 : 7.5f;
                    float[] p = {gx, gy - z, gx + z * 0.85f, gy - z * 0.2f, gx + z * 0.4f, gy + z * 0.8f, gx - z * 0.4f, gy + z * 0.8f, gx - z * 0.85f, gy - z * 0.2f};
                    opoly(c, g, 3, p, 5);
                    circ(c, gx - z * 0.25f, gy - z * 0.3f, z * 0.24f, 0xCCFFFFFF);
                }
            } else if (k == CHEST) {
                obox(c, mx - 15, my - 9, mx + 15, my + 13, 4, 0xFFB0702E);
                rect(c, mx - 15, my - 1, mx + 15, my + 2, 0xFF6A4020);
                obox(c, mx - 4, my - 5, mx + 4, my + 5, 2, GOLD);
            } else if (k == GAS) {
                for (int q = 0; q < 3; q++) circ(c, mx + (q - 1) * 11, my + q % 2 * 8 - 3, 8, 0xAA8AD84A);
                text(c, "!", mx, my, 22, 0xFF2A4A1A);
            } else if (k == HEART) {
                circ(c, mx, my, 17, 0xFFFFE27A);
                circ(c, mx, my, 9, WHITE);
            }
        }
        c.restore();
    }

    // ---------------------------------------------------------------- picture

    private final float[] camX = new float[4], camY = new float[4];
    private final Lights[] lights = new Lights[4];

    @Override
    protected void view(Canvas c, int v, float w, float h) {
        int i = seat[v];
        float z = h > 500 ? 1.12f : 0.8f, hw = w / 2 / z, hh = h / 2 / z;
        if (Float.isNaN(camX[v])) {
            camX[v] = x[i];
            camY[v] = y[i];
        }
        camX[v] += (x[i] - camX[v]) * 0.14f;
        camY[v] += (y[i] + 26 - camY[v]) * 0.14f;
        float cx0 = clamp(camX[v], Math.min(hw, GW * S / 2), Math.max(GW * S - hw, GW * S / 2)), cy0 = Math.min(camY[v], GH * S - hh);
        int[] sky0 = {0xFF4FA8E8, 0xFF0A0A1E, 0xFF5A1A1E}, sky1 = {0xFFD8F0FF, 0xFF3A3A5E, 0xFFFF9A4A};
        gbox(c, 0, 0, w, h, 0, sky0[stage], sky1[stage]);
        if (cy0 - hh < 0) {
            if (stage == 1) {
                for (int k = 0; k < 40; k++) circ(c, k * 97.3f % w, k * 53.7f % h, 1.5f, 0xCCFFFFFF);
                Scene.planet(c, w * 0.8f, h * 0.24f, h * 0.1f, 0xFF4F9BE8);
            } else {
                if (stage == 0) {
                    glow(c, w * 0.78f, h * 0.2f, h * 0.42f, 0x99FFF6C0);
                    circ(c, w * 0.78f, h * 0.2f, h * 0.07f, 0xFFFFF6C8);
                }
                for (int k = 0; k < 5; k++) Scene.cloud(c, (k * 330 + t * (7 + k % 3 * 3)) % (w + 300) - 150, h * (0.14f + k % 3 * 0.09f), h * (0.0011f + k % 2 * 0.0006f), stage == 0 ? 0xFFEEF8FF : 0x99D88A7A);
            }
        }
        c.save();
        c.translate(w / 2, h / 2);
        c.scale(z, z);
        c.translate(-cx0, -cy0);
        int a0 = (int) Math.max(0, Math.floor((cx0 - hw) / (CH * S))), a1 = (int) Math.min(GW / CH - 1, Math.floor((cx0 + hw) / (CH * S))), b0 = (int) Math.max(0, Math.floor((cy0 - hh) / (CH * S))), b1 = (int) Math.min(GH / CH - 1, Math.floor((cy0 + hh) / (CH * S)));
        for (int b2 = b0; b2 <= b1; b2++) for (int a2 = a0; a2 <= a1; a2++) image(c, chunk(a2 + b2 * (GW / CH)), a2 * CH * S, b2 * CH * S, (a2 + 1) * CH * S + 0.5f, (b2 + 1) * CH * S + 0.5f);
        if (cy0 - hh < 120) house(c);
        for (int k = 0; k < n; k++) if (Math.abs(x[k] - cx0) < hw + 60 && Math.abs(y[k] - cy0) < hh + 60) pod(c, k, k == i);
        for (int k = 0; k < B; k++) if (bt[k] > 0) {
            circ(c, bx[k], by[k], 13, INK);
            circ(c, bx[k], by[k], 10, (int) (bt[k] * 10) % 2 == 0 ? 0xFFFF6B4A : 0xFFD8304A);
            star(c, bx[k] + 6, by[k] - 13, 8, t * 12, GOLD);
        }
        for (int k = 0; k < X; k++) if (et[k] > 0 && Math.abs(ex[k] - cx0) < hw && Math.abs(ey[k] - cy0) < hh) circ(c, ex[k], ey[k], er[k] * (0.3f + 0.7f * et[k] / el[k]), ec[k]);
        c.restore();
        // It gets darker the deeper one goes; the headlight helps.
        float dark = clamp((cy0 - 130) / 900, 0, 1);
        if (dark > 0.02f) {
            if (lights[v] == null) lights[v] = new Lights(64, 32, 0x06030E);
            Lights l = lights[v];
            l.begin(w, h, 1 - dark * 0.8f);
            for (int k = 0; k < n; k++) l.lamp(w / 2 + (x[k] - cx0) * z, h / 2 + (y[k] - cy0) * z, (k == i ? 235 + have[k][DRILL] * 14 : 130) * z, 1);
            for (int k = 0; k < B; k++) if (bt[k] > 0) l.lamp(w / 2 + (bx[k] - cx0) * z, h / 2 + (by[k] - cy0) * z, 130 * z, 0.6f);
            int u0 = (int) Math.floor((cx0 - hw) / S), u1 = (int) Math.floor((cx0 + hw) / S), v0 = (int) Math.floor((cy0 - hh) / S), v1 = (int) Math.floor((cy0 + hh) / S);
            for (int q = v0; q <= v1; q++) for (int p = u0; p <= u1; p++) {
                int k = at(p, q);
                if (k == LAVA || k == HEART) l.lamp(w / 2 + ((p + 0.5f) * S - cx0) * z, h / 2 + ((q + 0.5f) * S - cy0) * z, 105 * z, 0.5f);
            }
            l.draw(c, w, h, 240);
        }
        for (int k = 0; k < n; k++) if (wordT[k] > t && Math.abs(x[k] - cx0) < hw && Math.abs(y[k] - cy0) < hh) {
            float q = (wordT[k] - t) / 1.1f;
            otext(c, word[k], w / 2 + (x[k] - cx0) * z, h / 2 + (y[k] - cy0 - 44 - (1 - q) * 30) * z, 23, wordCol[k]);
        }
    }

    private void house(Canvas c) {
        float x0 = 24 * S;
        obox(c, x0 - 92, -112, x0 + 92, 0, 10, 0xFFE8C48A);
        for (int k = 0; k < 6; k++) gbox(c, x0 - 100 + k * 33.4f, -126, x0 - 100 + (k + 1) * 33.4f, -92, 6, k % 2 == 0 ? 0xFFFF6B5A : WHITE, k % 2 == 0 ? 0xFFD8483A : 0xFFD8DEEC);
        gbox(c, x0 - 26, -70, x0 + 26, 0, 8, 0xFF5A3A28, 0xFF3A2418);
        obox(c, x0 - 78, -72, x0 - 40, -40, 5, 0xFF9FE0FF);
        obox(c, x0 + 40, -72, x0 + 78, -40, 5, 0xFF9FE0FF);
        otext(c, "SHOP", x0, -146, 25, GOLD);
    }

    /** The digging machine with the animal in its glass dome. */
    private void pod(Canvas c, int i, boolean me) {
        if (shop[i]) return;
        float x0 = x[i], y0 = y[i], f = face[i], shake0 = dig[i] > 0 ? rr(-1.4f, 1.4f) : 0;
        int col = COL[i];
        x0 += shake0;
        if (sy[i] < -0.35f && beam[i] <= 0) for (int e = -1; e <= 1; e += 2) {
            poly(c, 0xFFFF8A2E, x0 + e * 12 - 6, y0 + 14, x0 + e * 12 + 6, y0 + 14, x0 + e * 12, y0 + 30 + rr(0, 12));
            poly(c, 0xFFFFE27A, x0 + e * 12 - 3, y0 + 14, x0 + e * 12 + 3, y0 + 14, x0 + e * 12, y0 + 23 + rr(0, 6));
        }
        // the drill points where it works
        float a0 = digX[i] >= 0 ? ang((digX[i] + 0.5f) * S - x[i], (digY[i] + 0.5f) * S - y[i]) : f > 0 ? 0 : 3.1416f;
        c.save();
        c.translate(x0, y0 + 4);
        c.rotate(a0 * 57.3f);
        int[] metal = {0xFFB9C3D6, 0xFFE0A03C, 0xFF7FD8E8, 0xFFB98CFF, 0xFFFF6B8A};
        float[] p = {12, -11, 34, 0, 12, 11};
        opoly(c, metal[have[i][DRILL]], 4, p, 3);
        for (int q = 0; q < 2; q++) {
            float u = (t * (dig[i] > 0 ? 9 : 1) + q * 0.5f) % 1, wd = 11 * (1 - u);
            line(c, 13 + u * 20, -wd, 13 + u * 20 + 3, wd, 2.5f, 0x88201830);
        }
        c.restore();
        obox(c, x0 - 18, y0 - 5, x0 + 18, y0 + 14, 8, light(col, 0.1f));
        for (int q = -1; q <= 1; q++) {
            circ(c, x0 + q * 12, y0 + 15, 6, INK);
            circ(c, x0 + q * 12, y0 + 15, 3, 0xFF8A93AE);
        }
        critter(c, i, x0, y0 - 11, 13.5f, f, clamp(sy[i], -1, 1), stun[i] > 0 ? DIZZY : dig[i] > 0 ? ANGRY : CALM);
        if (beam[i] > 0) {
            glow(c, x0, y0, 60, alpha(0xFF9FE8FF, beam[i]));
            rect(c, x0 - 20 * beam[i], y0 - 900, x0 + 20 * beam[i], y0 + 18, alpha(0xFFBFF4FF, 0.5f * beam[i]));
        }
        if (!me) otext(c, NAME[i], x0, y0 - 46, 16, COL[i]);
        if (digX[i] >= 0 && dig[i] > 0.02f) {
            float gx = (digX[i] + 0.5f) * S, gy = (digY[i] + 0.5f) * S;
            for (int q = 0; q < 4; q++) {
                float g = q * 1.57f + 0.5f;
                if (dig[i] > q * 0.22f) line(c, gx, gy, gx + cos(g) * 18, gy + sin(g) * 18, 3, 0xAA1A1020);
            }
        }
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        float g = grip(v), x0 = 14 * g, y0 = 22 * g;
        box(c, x0 - 4, y0 - 16 * g, x0 + 196 * g, y0 + 56 * g, 10 * g, 0x88100A1C);
        gauge(c, x0 + 18 * g, y0, g, cell[i], cell[i] < 0.25f ? 0xFFFF5F5F : 0xFFFFD23F, 0);
        gauge(c, x0 + 18 * g, y0 + 21 * g, g, hp[i], 0xFFFF6B8A, 1);
        gauge(c, x0 + 18 * g, y0 + 42 * g, g, load[i] / (float) ROOM[have[i][BAG]], 0xFF8FE8FF, 2);
        text(c, load[i] + " / " + ROOM[have[i][BAG]], x0 + 112 * g, y0 + 42 * g, 13 * g, WHITE);
        circ(c, w - 108 * g, 24 * g, 11 * g, INK);
        circ(c, w - 108 * g, 24 * g, 9 * g, GOLD);
        otext(c, level == 0 ? earned[i] + " / " + GOAL[0] : String.valueOf(earned[i]), w - 52 * g, 24 * g, fit(earned[i] + " / 1500", 24 * g, 88 * g), GOLD);
        if (worth[i] > 0) text(c, "+" + worth[i], w - 60 * g, 48 * g, 18 * g, 0xFF9FF0B0);
        text(c, Tr.f("DEPTH #", Math.max(0, (int) (y[i] / S))), w - 64 * g, 70 * g, 16 * g, 0xFFD8D0FF);
        for (int k = 0; k < have[i][BOMBS]; k++) circ(c, x0 + (8 + k * 17) * g, y0 + 72 * g, 6 * g, 0xFFFF6B4A);
        if (level == 2) otext(c, (int) Math.max(0, clock) / 60 + ":" + (Math.max(0, clock) % 60 < 10 ? "0" : "") + (int) Math.max(0, clock) % 60, w / 2 + (views == 1 ? 90 : 0), 24 * g, 26 * g, clock < 20 ? 0xFFFF8A8A : WHITE);
        // where the others are: marks on a little shaft
        float l = w - 13 * g, t0 = 92 * g, b0 = h * 0.52f;
        box(c, l - 4 * g, t0, l + 4 * g, b0, 4 * g, 0x99100A1C);
        for (int k = 0; k < n; k++) circ(c, l, t0 + (b0 - t0) * clamp(y[k] / S / CORE, 0, 1), (k == i ? 7 : 5) * g, COL[k]);
        if (shop[i] && human[i] && ending < 0) counter(c, i, w, h, g);
        if (beam[i] > 0) otext(c, "HOLD...", w / 2, h * 0.3f, 26 * g, 0xFFBFF4FF);
        if (ending >= 0) {
            int b1 = 0;
            for (int k = 1; k < n; k++) if (score[k] > score[b1]) b1 = k;
            otext(c, Tr.f("# WINS!", NAME[b1]), w / 2, h * 0.34f, fit("WINS!", 56 * g, w - 60), COL[b1]);
        } else if (t < 7 && !shop[i]) text(c, "PUSH THE STICK INTO THE GROUND TO DIG. STICK UP: FLY", w / 2, h - 14 * g, 15 * g, WHITE);
    }

    private void gauge(Canvas c, float x0, float y0, float g, float k, int col, int sign) {
        box(c, x0, y0 - 7 * g, x0 + 170 * g, y0 + 7 * g, 6 * g, 0xFF1A1028);
        if (k > 0.01f) box(c, x0 + 2 * g, y0 - 5 * g, x0 + 2 * g + 166 * g * Math.min(1, k), y0 + 5 * g, 4 * g, col);
        if (sign == 0) poly(c, 0xFFFFD23F, x0 - 7 * g, y0 - 8 * g, x0 - 14 * g, y0 + 2 * g, x0 - 10 * g, y0 + 2 * g, x0 - 12 * g, y0 + 8 * g, x0 - 5 * g, y0 - 2 * g, x0 - 9 * g, y0 - 2 * g);
        else if (sign == 1) heart(c, x0 - 9 * g, y0, 6 * g, 0xFFFF6B8A);
        else box(c, x0 - 15 * g, y0 - 5 * g, x0 - 4 * g, y0 + 6 * g, 3 * g, 0xFFC98A5A);
    }

    /** The shop: five things, chosen with the stick. */
    private void counter(Canvas c, int i, float w, float h, float g) {
        rect(c, 0, 0, w, h, 0x66100820);
        otext(c, "SHOP", w / 2, 30 * g, 30 * g, GOLD);
        float cw = Math.min(150, w * 0.158f), ch = cw * 1.12f, y0 = h * 0.44f;
        int[] col = {0xFFE0A03C, 0xFFC98A5A, 0xFFFFD23F, 0xFF5FD4FF, 0xFFFF6B4A};
        for (int k = 0; k < 5; k++) {
            boolean on = k == choice[i];
            float x0 = w / 2 + (k - 2) * (cw + 9), up = on ? 7 : 0, l = x0 - cw / 2, t0 = y0 - ch / 2 - up;
            int p = price(i, k);
            boolean can = p > 0 && money[i] >= p;
            if (on) glow(c, x0, y0, cw, alpha(col[k], 0.9f));
            obox(c, l, t0, l + cw, t0 + ch, 12, on ? 0xFF4A3A80 : 0xFF2E2450);
            if (on) frame(c, l, t0, l + cw, t0 + ch, 12, 4, col[k]);
            symbol(c, k, x0, t0 + ch * 0.3f, cw * 0.17f, col[k]);
            text(c, PART[k], x0, t0 + ch * 0.58f, fit(PART[k], cw * 0.15f, cw - 10), WHITE);
            if (k == BOMBS) text(c, "x" + have[i][k], x0, t0 + ch * 0.73f, cw * 0.13f, 0xFFCDBDF0);
            else for (int q = 0; q < 4; q++) box(c, x0 + (q - 2) * cw * 0.17f + 1, t0 + ch * 0.7f, x0 + (q - 1) * cw * 0.17f - 1, t0 + ch * 0.76f, 2, q < have[i][k] ? col[k] : 0xFF5A4A80);
            text(c, p == 0 ? Tr.t("MAX") : String.valueOf(p), x0, t0 + ch * 0.89f, cw * 0.17f, p == 0 ? 0xFF9A8AC0 : can ? GOLD : 0xFFFF7A7A);
        }
        text(c, Tr.f("COINS: #", money[i]), w / 2, y0 + ch / 2 + 20 * g, 21 * g, GOLD);
        if (h > 500 || t < 60) text(c, "FIRST BUTTON: BUY   SECOND BUTTON: DIG", w / 2, y0 + ch / 2 + 44 * g, fit("FIRST BUTTON: BUY   SECOND BUTTON: DIG", 16 * g, w * 0.5f), 0xFFCDBDF0);
    }

    private void symbol(Canvas c, int k, float x0, float y0, float s, int col) {
        if (k == DRILL) {
            float[] p = {x0 - s, y0 - s * 0.8f, x0 + s, y0 - s * 0.8f, x0, y0 + s};
            opoly(c, col, 4, p, 3);
            for (int q = 0; q < 2; q++) line(c, x0 - s * (0.6f - q * 0.25f), y0 - s * 0.35f + q * s * 0.5f, x0 + s * (0.6f - q * 0.25f), y0 - s * 0.15f + q * s * 0.5f, 3, INK);
        } else if (k == BAG) {
            obox(c, x0 - s * 0.85f, y0 - s * 0.4f, x0 + s * 0.85f, y0 + s, s * 0.4f, col);
            arc(c, x0, y0 - s * 0.45f, s * 0.45f, 180, 180, 5, col);
        } else if (k == CELL) {
            obox(c, x0 - s * 0.6f, y0 - s * 0.8f, x0 + s * 0.6f, y0 + s, 4, col);
            obox(c, x0 - s * 0.25f, y0 - s * 1.1f, x0 + s * 0.25f, y0 - s * 0.8f, 2, col);
            line(c, x0 - s * 0.25f, y0 + s * 0.1f, x0 + s * 0.25f, y0 + s * 0.1f, 4, INK);
            line(c, x0, y0 - s * 0.15f, x0, y0 + s * 0.35f, 4, INK);
        } else if (k == JET) {
            obox(c, x0 - s * 0.45f, y0 - s, x0 + s * 0.45f, y0 + s * 0.4f, s * 0.4f, col);
            poly(c, 0xFFFF8A2E, x0 - s * 0.4f, y0 + s * 0.5f, x0 + s * 0.4f, y0 + s * 0.5f, x0, y0 + s * 1.2f);
        } else {
            for (int q = -1; q <= 1; q++) obox(c, x0 + q * s * 0.5f - s * 0.22f, y0 - s * 0.6f, x0 + q * s * 0.5f + s * 0.22f, y0 + s * 0.9f, 3, col);
            star(c, x0 + s * 0.2f, y0 - s * 0.95f, s * 0.42f, t * 5, GOLD);
        }
    }

    @Override
    protected void icon(Canvas c, int i, int k, float x0, float y0, float s, int col) {
        if (k == 0) {
            if (shop[i]) circ(c, x0, y0, s * 0.8f, GOLD);
            else symbol(c, BOMBS, x0, y0, s * 0.8f, col == WHITE ? 0xFFFF6B4A : 0x88FF6B4A);
        } else {
            poly(c, col, x0 - s, y0, x0, y0 - s, x0 + s, y0);
            box(c, x0 - s * 0.62f, y0 - s * 0.05f, x0 + s * 0.62f, y0 + s * 0.85f, 3, col);
        }
    }

    @Override
    public int result() {
        int b0 = 0;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) b0 = Math.max(b0, level == 2 ? earned[i] : (level == 0 ? earned[i] >= GOAL[0] : score[i] >= 100000) ? Math.max(1, 10000 - Math.round(t * 10)) : 0);
        return b0;
    }

    @Override
    public String summary() {
        int b0 = 0;
        for (int i = 1; i < n; i++) if (deep[i] > deep[b0]) b0 = i;
        return Tr.f("DEEPEST: # (#)", NAME[b0], deep[b0]);
    }

    @Override
    public String scoreText(int i) {
        return Tr.f("# coins", earned[i]);
    }

    @Override
    public int poster() {
        return 12;
    }

    @Override
    public boolean posing() {
        int m = 0, cx0 = (int) (x[0] / S), cy0 = (int) (y[0] / S);
        for (int j = -4; j <= 5; j++) for (int i = -8; i <= 8; i++) if (at(cx0 + i, cy0 + j) > COAL && at(cx0 + i, cy0 + j) <= DIAMOND) m++;
        boolean clear = true;
        for (int k = 0; k < n; k++) clear &= beam[k] <= 0 && (k == 0 || dist(x[0], y[0], x[k], y[k]) > 70);
        return m > 14 && cy0 > 7 && cy0 < 60 && !shop[0] && dig[0] > 0 && clear;
    }
}
