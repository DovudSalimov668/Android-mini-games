package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** First-person arena shooter. Walls, floors, ceilings and shadows are computed pixel by pixel. */
public class BlackLab extends BigGame {
    static final int F = 6, G = 24, TX = 64, LM = 8, GOAL = 15;
    /** # wall, letters = other walls, L lamp, c coloured lamp, b barrel, 1-7 gun, h health, s armour, q quad, S start. */
    static final String[][] MAP = {{
            "########################",
            "#S...h#.......L...#...S#",
            "#.L...#..AA....AA.#.L..#",
            "#...........2..........#",
            "#..AA.#..AA....AA.#.AA.#",
            "#..A..#...........#..A.#",
            "###.#####..####..####.##",
            "#.....b.#..#..#..#.....#",
            "#..5....#..B..B..#..4..#",
            "#.......#..B.cB..#.....#",
            "#.L..C.....B..B.....L..#",
            "#....C..s........h..C..#",
            "#....C..h........s..C..#",
            "#..L.......B..B....LC..#",
            "#.....#....Bc.B...#....#",
            "#..3..#....B..B...#.6..#",
            "#.....#....#q.#..b#....#",
            "##.####..####.###.###.##",
            "#..A..#...........#..A.#",
            "#..AA.#..AA....AA.#.AA.#",
            "#..........1...........#",
            "#.L...#..AA....AA.#..L.#",
            "#S...s#.....L.....#h..S#",
            "########################"}, {
            "CCCCCCCCCCCCCCCCCCCCCCCC",
            "CS....L..CC..CC..L....SC",
            "C..CC....h....s....CC..C",
            "C..C...............cC..C",
            "C.....CC..BBBB..CC.....C",
            "CL....C...B.4B...C....LC",
            "C...2.....B..B......3..C",
            "C.....C...B..B...C.....C",
            "CCC..CC....c.....CC..CCC",
            "C......................C",
            "C.b..BBBB......BBBB..b.C",
            "C..h.B.............Bh..C",
            "C....B...c.qq..c...B...C",
            "C.b..BBBB......BBBB..b.C",
            "C......................C",
            "CCC..CC.....c....CC..CCC",
            "C.....C...B..B...C.....C",
            "C...5.....B..B......7..C",
            "CL....C...B6.B...C....LC",
            "C.....CC..BBBB..CC.....C",
            "C..C................C..C",
            "C..CC....s....h....CC..C",
            "CS....L..CC..CC..L....SC",
            "CCCCCCCCCCCCCCCCCCCCCCCC"}, {
            "DDDDDDDDDDDDDDDDDDDDDDDD",
            "DS..L...D........D..L.SD",
            "D.......D..L..h..D.....D",
            "D..DDD..D...DD......D..D",
            "D..D3D.................D",
            "D..D.......DAAD..D..D..D",
            "D..DDD..D..D..D..D..D..D",
            "D.......D..D.1D..D.....D",
            "DD..DDDDD........DDDD.DD",
            "D....c...............c.D",
            "D.b.....AA..s...AA.....D",
            "D.....................5D",
            "D4....A....qb....A.....D",
            "D.......AA..h...AA...b.D",
            "D.c................c...D",
            "DD.DDDD........DDDDD..DD",
            "D.....D..D.2D..D.......D",
            "D..D..D..D..D..D..DDD..D",
            "D..D..D..DAAD.....D.D..D",
            "D......................D",
            "D..D......DD...D..D7D..D",
            "D.....D..h..L..D..DDD..D",
            "DS.L..D........D...L..SD",
            "DDDDDDDDDDDDDDDDDDDDDDDD"}, {
            "EEEEEEEEEEEEEEEEEEEEEEEE",
            "ES...L.....EE.....L...SE",
            "E..EE..E...h....E..EE..E",
            "E..E...E.L.....LE...E..E",
            "E....b.EE..EE..EE.b....E",
            "EL..........3.........LE",
            "E..EEE..E.......E..EEE.E",
            "E....E..E..EEE..E..E...E",
            "E.h..E.....EcE.....E.s.E",
            "EE..EE..L..E.E..L..EE.EE",
            "E..........E.E.........E",
            "E..E..EE...q...b.EE..E.E",
            "E..E..EE.........EE..E.E",
            "E..........E.E.........E",
            "EE..EE..L..E.E..L..EE.EE",
            "E.s..E.....EcE.....E.h.E",
            "E....E..E..EEE..E..E...E",
            "E..EEE..E.......E..EEE.E",
            "EL..........5.........LE",
            "E....b.EE..EE..EE.b....E",
            "E..E...E.L..6..LE...E..E",
            "E..EE..E...s....E..EE..E",
            "ES...L.4...EE...7.L...SE",
            "EEEEEEEEEEEEEEEEEEEEEEEE"}, {
            "FFFFFFFFFFFFFFFFFFFFFFFF",
            "FS..F....L....L....F..SF",
            "F...F..............F...F",
            "F.L.F..F..F..F..F..F.L.F",
            "F......b....1.....b....F",
            "FFF.F..F..F..F..F..F.FFF",
            "F......................F",
            "F..F..FFF......FFF..F..F",
            "F.h..cF...L..L...Fc..s.F",
            "F..F..F..........F..F..F",
            "F.........FFFF.........F",
            "FL.3.....FF.qFF.....4.LF",
            "FL........F..F........LF",
            "F.........F..F.........F",
            "F..F..F..........F..F..F",
            "F.s..cF...L..L...Fc..h.F",
            "F..F..FFF......FFF..F..F",
            "F......................F",
            "FFF.F..F..F..F..F..F.FFF",
            "F......b...5.6....b....F",
            "F.L.F..F..F..F..F..F.L.F",
            "F...F.......7......F...F",
            "FS..F....L....L....F..SF",
            "FFFFFFFFFFFFFFFFFFFFFFFF"}};
    static final int[] FLOOR_TINT = {0xFF6E7A9A, 0xFF8A7466, 0xFF5E8A74, 0xFF9CB8D8, 0xFFB89A62}, FOG = {0x0A0C18, 0x140806, 0x06120E, 0x101C30, 0x1C1206};

    final byte[] wall = new byte[G * G];
    final float[] x = new float[F], y = new float[F], vx = new float[F], vy = new float[F], a0 = new float[F], hp = new float[F], arm = new float[F], cool = new float[F], dead = new float[F], hurt = new float[F], kick = new float[F],
            dash = new float[F], dashCool = new float[F], safe = new float[F], quad = new float[F], bob = new float[F], mark = new float[F], hurtFrom = new float[F], flash = new float[F];
    final int[] gun = new int[F], frags = new int[F], by = new int[F];
    final int[][] ammo = new int[F][Guns.COUNT];
    final Look[] look = new Look[F];
    final int[] team = new int[F];
    float clock = 300;
    /** Gun game: how far everybody has come on the ladder of weapons. */
    final int[] rung = new int[F];
    static final int[] LADDER = {Guns.PISTOL, Guns.SMG, Guns.SHOTGUN, Guns.RIFLE, Guns.LASER, Guns.MINIGUN, Guns.FLAMER, Guns.ROCKET};
    static final int[] SIDE = {0xFFFF5A4F, 0xFF3F9BFF};

    boolean mates(int i, int j) {
        return stage == 1 && i % 2 == j % 2;
    }

    int side(int k) {
        int q = 0;
        for (int i = 0; i < F; i++) if (i % 2 == k) q += frags[i];
        return q;
    }

    int goal() {
        return stage == 1 ? 30 : stage == 2 ? LADDER.length * 2 : GOAL;
    }

    /** What counts for player i: kills, those of the team, or steps on the ladder. */
    int points(int i) {
        return stage == 1 ? side(i % 2) : stage == 2 ? rung[i] : frags[i];
    }
    float[] startX = new float[16], startY = new float[16];
    int starts;

    static final int IT = 40;
    final float[] ix = new float[IT], iy = new float[IT], gone = new float[IT];
    final char[] ik = new char[IT];
    int items;
    /** Guns dropped by the fallen: they do not come back. */
    final boolean[] left = new boolean[IT];

    static final int B = 60;
    final float[] bx = new float[B], by0 = new float[B], bvx = new float[B], bvy = new float[B], bl = new float[B];
    final int[] bk = new int[B], bo = new int[B];
    static final int X = 24;
    final float[] ex = new float[X], ey = new float[X], et = new float[X], es = new float[X];
    final int[] ec = new int[X];
    int en;
    /** Tracers and rays: seen for a moment. */
    final String[] feed = new String[4];
    final int[] feedCol = new int[4];
    float feedT;

    public BlackLab() {
        split = true;
        labelA = "FIRE";
        labelB = "DODGE";
    }

    protected void init() {
        String[] m = MAP[level];
        lamps = 0;
        for (int j = 0; j < G; j++) for (int i = 0; i < G; i++) {
            char c = m[j].charAt(i);
            float px = i + 0.5f, py = j + 0.5f;
            wall[i + j * G] = (byte) (c == '#' ? 1 : c >= 'A' && c <= 'F' ? c - 'A' + 2 : 0);
            if (c == 'S') {
                startX[starts] = px;
                startY[starts++] = py;
            } else if (c == 'L' || c == 'c') {
                lampX[lamps] = px;
                lampY[lamps] = py;
                lampC[lamps++] = c == 'c' ? 1 : 0;
                lampAt[i + j * G] = 1;
            } else if (c != '.' && wall[i + j * G] == 0 && items < IT) {
                ik[items] = c;
                ix[items] = px;
                iy[items++] = py;
            }
        }
        // room for dropped guns
        for (int k = 0; k < 5 && items < IT; k++) ik[items++] = 'x';
        // more places to appear: free corners away from everything
        for (int k = 0; k < 200 && starts < 12; k++) {
            int i = 1 + ri(G - 2), j = 1 + ri(G - 2);
            if (wall[i + j * G] != 0) continue;
            startX[starts] = i + 0.5f;
            startY[starts++] = j + 0.5f;
        }
        for (int i = 0; i < F; i++) {
            look[i] = i < n ? Look.of[i] : Look.random(rnd, Look.HATS, Look.EXTRAS);
            if (i >= n) look[i].color = stage == 1 ? i % 2 : (i * 3 + 1) % Look.PAINT.length;
            x[i] = y[i] = -9;
        }
        for (int i = 0; i < F; i++) born(i);
        paint();
        bake();
    }

    void born(int i) {
        int best = 0;
        float bd = -1;
        for (int k = 0; k < starts; k++) {
            float d = 99;
            for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0) d = Math.min(d, dist(startX[k], startY[k], x[j], y[j]));
            d += rr(0, 3);
            if (d > bd) {
                bd = d;
                best = k;
            }
        }
        x[i] = startX[best];
        y[i] = startY[best];
        vx[i] = vy[i] = 0;
        // look into the widest corridor
        float wide = 0;
        for (int k = 0; k < 8; k++) {
            float d = ray(x[i], y[i], cos(k * 0.785f), sin(k * 0.785f));
            if (d > wide) {
                wide = d;
                a0[i] = k * 0.785f;
            }
        }
        hp[i] = 100;
        arm[i] = 0;
        dead[i] = 0;
        safe[i] = 1.6f;
        quad[i] = 0;
        gun[i] = 0;
        for (int k = 0; k < Guns.COUNT; k++) ammo[i][k] = 0;
        if (stage == 2) arm(i);
        path[i] = -1;
    }

    /** Gun game: hands over the weapon of the step. */
    void arm(int i) {
        gun[i] = LADDER[Math.min(LADDER.length - 1, rung[i] / 2)];
        ammo[i][gun[i]] = 999;
    }

    // ---------------------------------------------------------------- geometry

    boolean solid(float px, float py) {
        int i = (int) px, j = (int) py;
        return i < 0 || j < 0 || i >= G || j >= G || wall[i + j * G] != 0;
    }

    /** Distance to the next wall. */
    float ray(float px, float py, float dx, float dy) {
        int mx = (int) px, my = (int) py, sx0 = dx > 0 ? 1 : -1, sy0 = dy > 0 ? 1 : -1;
        float ddx = Math.abs(1 / (dx == 0 ? 1e-6f : dx)), ddy = Math.abs(1 / (dy == 0 ? 1e-6f : dy)), tx = (dx > 0 ? mx + 1 - px : px - mx) * ddx, ty = (dy > 0 ? my + 1 - py : py - my) * ddy, d = 0;
        for (int k = 0; k < 60; k++) {
            if (tx < ty) {
                d = tx;
                tx += ddx;
                mx += sx0;
            } else {
                d = ty;
                ty += ddy;
                my += sy0;
            }
            if (mx < 0 || my < 0 || mx >= G || my >= G || wall[mx + my * G] != 0) return d;
        }
        return d;
    }

    boolean sees(float px, float py, float qx, float qy) {
        float dx = qx - px, dy = qy - py, l = dist(0, 0, dx, dy);
        return l < 0.3f || ray(px, py, dx / l, dy / l) > l - 0.2f;
    }

    // ---------------------------------------------------------------- fighting

    protected void pressB(int i, boolean dn) {
        if (!dn || dashCool[i] > 0 || dead[i] > 0) return;
        float ca = cos(a0[i]), sa = sin(a0[i]), fx0 = -sy[i], st = Math.abs(sx[i]) > 0.25f ? sx[i] : Math.abs(sy[i]) > 0.25f ? 0 : chance(0.5f) ? 1 : -1, l = Math.max(0.3f, dist(0, 0, fx0, st));
        vx[i] = (ca * fx0 - sa * st) / l * 13;
        vy[i] = (sa * fx0 + ca * st) / l * 13;
        dash[i] = 0.2f;
        dashCool[i] = 1.1f;
        snd(Sfx.WHOOSH);
    }

    protected float ready(int i, int k) {
        return k == 1 ? 1 - clamp(dashCool[i] / 1.1f, 0, 1) : gun[i] == 0 ? 1 : clamp(ammo[i][gun[i]] / (float) Guns.AMMO[gun[i]], 0.02f, 1);
    }

    @Override
    public void swipe(int i, float d) {
        if (dead[i] <= 0) a0[i] += d * 0.0075f;
    }

    /** Volume for the nearest person. */
    float near(float px, float py) {
        float d = 99;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) d = Math.min(d, dist(px, py, x[i], y[i]));
        return clamp(1 - d / 15, 0, 1);
    }

    /** The one closest to the middle of the view. */
    int aimAt(int i, float cone) {
        int b0 = -1;
        float best = cone;
        for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !mates(i, j)) {
            float d = dist(x[i], y[i], x[j], y[j]), off = Math.abs(adiff(ang(x[j] - x[i], y[j] - y[i]), a0[i]));
            if (off > best || !sees(x[i], y[i], x[j], y[j])) continue;
            best = off;
            b0 = j;
        }
        return b0;
    }

    void fire(int i) {
        int g = gun[i];
        cool[i] = Guns.RATE[g];
        kick[i] = 1;
        flash[i] = 0.06f;
        float v0 = near(x[i], y[i]);
        if (v0 > 0.05f && !mute) Guns.sound(g, v0 * (i < n && human[i] ? 0.9f : 0.5f));
        float dmg = Guns.DMG[g] * (quad[i] > 0 ? 3 : 1);
        if (g == Guns.ROCKET || g == Guns.FLAMER) {
            shot(i, g, a0[i] + rr(-1, 1) * Guns.SPREAD[g]);
        } else for (int k = 0; k < Guns.PELLETS[g]; k++) {
            float h = a0[i] + rr(-1, 1) * Guns.SPREAD[g] * 0.6f, dx = cos(h), dy = sin(h), wd = ray(x[i], y[i], dx, dy);
            int goal = -1;
            float gd = wd;
            for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !mates(i, j)) {
                float rx = x[j] - x[i], ry = y[j] - y[i], along = rx * dx + ry * dy;
                if (along <= 0 || Math.abs(rx * dy - ry * dx) > 0.36f) continue;
                if (g == Guns.LASER && along < wd) harm(j, i, dmg * 1.6f, x[i], y[i]);
                else if (along < gd) {
                    gd = along;
                    goal = j;
                }
            }
            int box = -1;
            for (int q = 0; q < items; q++) if (ik[q] == 'b' && gone[q] <= 0) {
                float rx = ix[q] - x[i], ry = iy[q] - y[i], along = rx * dx + ry * dy;
                if (along > 0 && along < gd && Math.abs(rx * dy - ry * dx) < 0.3f) {
                    gd = along;
                    goal = -1;
                    box = q;
                }
            }
            if (goal >= 0) harm(goal, i, dmg * (g == Guns.SHOTGUN ? clamp(1.5f - gd * 0.11f, 0.35f, 1.4f) : 1), x[i], y[i]);
            spark(x[i] + dx * (gd - 0.12f), y[i] + dy * (gd - 0.12f), goal >= 0 ? 0xFFFF4F5D : g == Guns.LASER ? 0xFFFF7BF0 : 0xFFFFE27A, goal >= 0 ? 0.32f : 0.2f);
            if (g == Guns.LASER) for (float d = 0.7f; d < wd; d += 0.5f) spark(x[i] + dx * d, y[i] + dy * d, 0xFFFF9BF6, 0.12f);
            if (box >= 0) barrel(box, i);
        }
        if (g > 0 && --ammo[i][g] <= 0) {
            gun[i] = best(i);
            if (i < n && human[i]) snd(Sfx.RELOAD);
        }
    }

    int best(int i) {
        int[] rank = {Guns.ROCKET, Guns.MINIGUN, Guns.LASER, Guns.RIFLE, Guns.SHOTGUN, Guns.SMG, Guns.FLAMER};
        for (int g : rank) if (ammo[i][g] > 0) return g;
        return 0;
    }

    void shot(int i, int kind, float h) {
        for (int k = 0; k < B; k++) if (bl[k] <= 0) {
            bx[k] = x[i] + cos(h) * 0.5f;
            by0[k] = y[i] + sin(h) * 0.5f;
            float v = kind == Guns.ROCKET ? 11 : 8;
            bvx[k] = cos(h) * v;
            bvy[k] = sin(h) * v;
            bl[k] = kind == Guns.ROCKET ? 3 : 0.55f;
            bk[k] = kind;
            bo[k] = i;
            return;
        }
    }

    void spark(float px, float py, int col, float s) {
        en = (en + 1) % X;
        ex[en] = px;
        ey[en] = py;
        et[en] = s > 1 ? 0.4f : 0.16f;
        es[en] = s;
        ec[en] = col;
    }

    void barrel(int q, int who) {
        if (gone[q] > 0) return;
        gone[q] = 25;
        blast(ix[q], iy[q], who, 75, 3.1f);
    }

    void blast(float px, float py, int who, float dmg, float r) {
        spark(px, py, 0xFFFFA22E, 2.4f);
        spark(px + 0.3f, py, 0xFFFFE27A, 1.5f);
        if (near(px, py) > 0.05f) snd(Sfx.BOOM);
        for (int j = 0; j < F; j++) if (dead[j] <= 0) {
            float d = dist(px, py, x[j], y[j]);
            if (d > r || !sees(px, py, x[j], y[j])) continue;
            harm(j, who, dmg * (1 - d / r * 0.7f) * (j == who ? 0.45f : 1), px, py);
            float l = Math.max(0.2f, d);
            vx[j] += (x[j] - px) / l * 9;
            vy[j] += (y[j] - py) / l * 9;
        }
        for (int q = 0; q < items; q++) if (ik[q] == 'b' && gone[q] <= 0 && dist(px, py, ix[q], iy[q]) < r) barrel(q, who);
    }

    void harm(int j, int who, float dmg, float px, float py) {
        if (safe[j] > 0 || dead[j] > 0 || overT >= 0 || who != j && mates(who, j)) return;
        // Robots hit people a little softer.
        if (j < n && human[j] && !(who < n && human[who])) dmg *= 0.62f;
        float soak = Math.min(arm[j], dmg * 0.6f);
        arm[j] -= soak;
        hp[j] -= dmg - soak;
        hurt[j] = 1;
        hurtFrom[j] = ang(px - x[j], py - y[j]);
        by[j] = who;
        if (who < n && who != j) mark[who] = 1;
        if (j < n && human[j]) {
            snd(Sfx.HIT);
            if (!mute) Sfx.vibrate(25);
        } else if (who < n && human[who]) snd(Sfx.TICK);
        if (hp[j] > 0) return;
        dead[j] = 2.6f;
        for (int k = 0; k < 4; k++) spark(x[j] + rr(-0.3f, 0.3f), y[j] + rr(-0.3f, 0.3f), Look.PAINT[look[j].color], 0.6f);
        if (who == j) frags[j] = Math.max(0, frags[j] - 1);
        else {
            frags[who]++;
            deed(who, Progress.FRAGS, 1);
            if (stage == 2) {
                rung[who]++;
                if (rung[who] % 2 == 0 && rung[who] < goal()) {
                    ammo[who][gun[who]] = 0;
                    arm(who);
                    if (who < n && human[who]) snd(Sfx.POWER);
                }
            }
            if (who < n && human[who]) snd(Sfx.COIN);
        }
        // the fallen one leaves their gun
        if (gun[j] > 0 && stage != 2) for (int q = 0; q < items; q++) if (ik[q] == 'x') {
            left[q] = true;
            ik[q] = (char) ('0' + gun[j]);
            ix[q] = x[j];
            iy[q] = y[j];
            gone[q] = 0;
            break;
        }
        for (int k = 3; k > 0; k--) {
            feed[k] = feed[k - 1];
            feedCol[k] = feedCol[k - 1];
        }
        feed[0] = who == j ? Tr.f("# BLEW UP", name(j)) : name(who) + "  \u2694  " + name(j);
        feedCol[0] = who < n ? COL[who] : 0xFFD8D0FF;
        feedT = 4;
        if (j < n) snd(Sfx.VOICE + j);
        for (int i = 0; i < n; i++) score[i] = points(i);
        if (points(who) >= goal()) end();
    }

    String name(int i) {
        return i < n ? Tr.t(NAME[i]) : Tr.t(Look.ANIMAL_NAME[look[i].animal]);
    }

    void end() {
        if (overT < 0) finish();
    }

    // ---------------------------------------------------------------- robots

    /** Goal cell of the walk and steps from it. */
    final int[] path = new int[F];
    final float[] think = new float[F], strafe = new float[F], react = new float[F], err = new float[F];
    final byte[][] steps = new byte[F][G * G];
    final int[] queue = new int[G * G];
    final int[] foe = new int[F];

    void walkTo(int i, int cell) {
        byte[] s = steps[i];
        java.util.Arrays.fill(s, (byte) -1);
        int h = 0, e = 0;
        queue[e++] = cell;
        s[cell] = 0;
        while (h < e) {
            int c = queue[h++];
            for (int k = 0; k < 4; k++) {
                int d = c + (k == 0 ? 1 : k == 1 ? -1 : k == 2 ? G : -G);
                if (d < 0 || d >= G * G || wall[d] != 0 || s[d] >= 0) continue;
                s[d] = (byte) Math.min(126, s[c] + 1);
                queue[e++] = d;
            }
        }
        path[i] = cell;
    }

    protected void bot(int i, float dt) {
        if (human[i]) {
            robotHands = true;
            brain(i, dt);
        }
    }

    void brain(int i, float dt) {
        if (dead[i] > 0) return;
        float skill = i < n ? sk[i] : 0.35f + (i - n) * 0.12f;
        think[i] -= dt;
        react[i] -= dt;
        if (think[i] <= 0) {
            think[i] = rr(0.35f, 0.6f);
            int old = foe[i];
            foe[i] = -1;
            float best = 1e9f;
            for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !mates(i, j)) {
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < best && d < 15 && (Math.abs(adiff(ang(x[j] - x[i], y[j] - y[i]), a0[i])) < 1.2f || d < 3 || hurt[i] > 0.2f && by[i] == j) && sees(x[i], y[i], x[j], y[j])) {
                    best = d;
                    foe[i] = j;
                }
            }
            if (foe[i] >= 0 && foe[i] != old) react[i] = 0.55f - skill * 0.35f;
            err[i] = rr(-1, 1) * (0.2f - skill * 0.13f);
            if (chance(0.4f)) strafe[i] = rr(-1, 1) > 0 ? 1 : -1;
            // Where to go: something useful, or the nearest enemy
            int goal = -1;
            float value = 0;
            for (int q = 0; q < items; q++) {
                char k = ik[q];
                if (gone[q] > 0 || k == 'b' || k == 'x') continue;
                float w = k == 'h' ? (100 - hp[i]) / 40 : k == 's' ? (60 - arm[i]) / 50 : k == 'q' ? 2.4f : stage == 2 ? 0 : ammo[i][k - '0'] > 0 ? 0.2f : gun[i] == 0 ? 2.5f : 1;
                w /= 3 + dist(x[i], y[i], ix[q], iy[q]) * 0.6f;
                if (w > value) {
                    value = w;
                    goal = (int) ix[q] + (int) iy[q] * G;
                }
            }
            if (goal < 0 || value < 0.14f && gun[i] > 0) {
                float bd = 1e9f;
                for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0 && !mates(i, j) && dist(x[i], y[i], x[j], y[j]) < bd) {
                    bd = dist(x[i], y[i], x[j], y[j]);
                    goal = (int) x[j] + (int) y[j] * G;
                }
            }
            if (goal >= 0 && goal != path[i]) walkTo(i, goal);
        }
        float want = a0[i], fw = 0, side = 0;
        int cell = (int) x[i] + (int) y[i] * G;
        if (path[i] >= 0) {
            int next = cell;
            byte[] s = steps[i];
            for (int k = 0; k < 4; k++) {
                int d = cell + (k == 0 ? 1 : k == 1 ? -1 : k == 2 ? G : -G);
                if (d >= 0 && d < G * G && wall[d] == 0 && s[d] >= 0 && s[d] < s[next]) next = d;
            }
            float gx = next % G + 0.5f, gy = next / G + 0.5f;
            want = ang(gx - x[i], gy - y[i]);
            fw = next == cell && dist(gx, gy, x[i], y[i]) < 0.25f ? 0 : 1;
        }
        boolean shoot = false;
        if (foe[i] >= 0 && dead[foe[i]] <= 0 && sees(x[i], y[i], x[foe[i]], y[foe[i]])) {
            int j = foe[i];
            float d = dist(x[i], y[i], x[j], y[j]), to = ang(x[j] + vx[j] * (gun[i] == Guns.ROCKET ? d / 11 : 0) - x[i], y[j] + vy[j] * (gun[i] == Guns.ROCKET ? d / 11 : 0) - y[i]) + err[i];
            // Keep walking the path while looking at the enemy.
            float walk = want, keep = gun[i] == Guns.SHOTGUN || gun[i] == Guns.FLAMER ? 2.5f : 5;
            want = to;
            float off = adiff(walk, a0[i]);
            fw = d < keep ? -0.4f : cos(off) * 0.8f;
            side = d < keep + 4 ? strafe[i] * 0.8f : sin(off);
            shoot = react[i] <= 0 && Math.abs(adiff(to, a0[i])) < 0.16f && d < Guns.RANGE[gun[i]] / 48;
            if (chance(0.004f + (hurt[i] > 0.8f ? 0.03f : 0))) {
                leap(i);
            }
        }
        float tr = clamp(adiff(want, a0[i]), -1, 1) * (3.2f + skill * 4) * dt;
        if (Math.abs(adiff(want, a0[i])) > 1.1f && foe[i] < 0) fw *= 0.25f;
        a0[i] += clamp(tr, -dt * (3 + skill * 4), dt * (3 + skill * 4));
        mf[i] = fw;
        ms[i] = side;
        trig[i] = shoot;
    }

    private void leap(int i) {
        if (dashCool[i] > 0) return;
        vx[i] += -sin(a0[i]) * strafe[i] * 11;
        vy[i] += cos(a0[i]) * strafe[i] * 11;
        dash[i] = 0.2f;
        dashCool[i] = 1.8f;
    }

    final float[] mf = new float[F], ms = new float[F];
    final boolean[] trig = new boolean[F];

    protected void update(float dt) {
        clocks(dt);
        clock -= dt;
        feedT -= dt;
        if (clock < 0) end();
        else if (clock < 10 && (int) (clock + dt) != (int) clock) snd(Sfx.HURRY);
        for (int i = 0; i < F; i++) {
            cool[i] -= dt;
            dash[i] -= dt;
            dashCool[i] -= dt;
            safe[i] -= dt;
            quad[i] -= dt;
            flash[i] -= dt;
            hurt[i] = Math.max(0, hurt[i] - dt * 2);
            mark[i] = Math.max(0, mark[i] - dt * 5);
            kick[i] = Math.max(0, kick[i] - dt * 7);
            if (dead[i] > 0) {
                dead[i] -= dt;
                if (dead[i] <= 0) born(i);
                continue;
            }
            boolean me = i < n && human[i];
            if (me && !robotHands) {
                mf[i] = -sy[i];
                ms[i] = 0;
                trig[i] = a[i];
                int e = aimAt(i, a[i] ? 0.55f : 0.2f);
                if (a[i] && e >= 0) {
                    // Holding fire keeps the nearest enemy in view, the stick then steps sideways.
                    a0[i] += clamp(adiff(ang(x[e] - x[i], y[e] - y[i]), a0[i]), -dt * 2.6f, dt * 2.6f);
                    ms[i] = sx[i];
                } else a0[i] += sx[i] * Math.abs(sx[i]) * 3.3f * dt * (e >= 0 ? 0.6f : 1);
            } else if (!me) brain(i, dt);
            float sp = 4.3f * (quad[i] > 0 ? 1.15f : 1), ca = cos(a0[i]), sa = sin(a0[i]), l = Math.max(1, dist(0, 0, mf[i], ms[i])), wx = (ca * mf[i] - sa * ms[i]) / l * sp, wy = (sa * mf[i] + ca * ms[i]) / l * sp, k = Math.min(1, dt * (dash[i] > 0 ? 1.5f : 10));
            vx[i] += (wx - vx[i]) * k;
            vy[i] += (wy - vy[i]) * k;
            for (int j = 0; j < F; j++) if (j != i && dead[j] <= 0) {
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < 0.62f && d > 0.01f) {
                    vx[i] += (x[i] - x[j]) / d * 30 * dt;
                    vy[i] += (y[i] - y[j]) / d * 30 * dt;
                }
            }
            float r = 0.27f, nx = x[i] + vx[i] * dt, ny = y[i] + vy[i] * dt;
            if (!solid(nx + (vx[i] > 0 ? r : -r), y[i] - r) && !solid(nx + (vx[i] > 0 ? r : -r), y[i] + r)) x[i] = nx;
            if (!solid(x[i] - r, ny + (vy[i] > 0 ? r : -r)) && !solid(x[i] + r, ny + (vy[i] > 0 ? r : -r))) y[i] = ny;
            bob[i] += dist(0, 0, vx[i], vy[i]) * dt;
            if (trig[i] && cool[i] <= 0) fire(i);
            for (int q = 0; q < items; q++) if (gone[q] <= 0 && ik[q] != 'b' && ik[q] != 'x' && dist(x[i], y[i], ix[q], iy[q]) < 0.55f) take(i, q);
        }
        for (int q = 0; q < items; q++) gone[q] -= dt;
        for (int k = 0; k < X; k++) et[k] -= dt;
        for (int k = 0; k < B; k++) if (bl[k] > 0) {
            bl[k] -= dt;
            float px = bx[k] + bvx[k] * dt, py = by0[k] + bvy[k] * dt;
            boolean hit = solid(px, py);
            for (int j = 0; j < F && !hit; j++) if (j != bo[k] && dead[j] <= 0 && dist(px, py, x[j], y[j]) < 0.5f) {
                if (bk[k] == Guns.FLAMER) harm(j, bo[k], Guns.DMG[Guns.FLAMER] * (quad[bo[k]] > 0 ? 3 : 1), bx[k], by0[k]);
                hit = true;
            }
            for (int q = 0; q < items; q++) if (ik[q] == 'b' && gone[q] <= 0 && dist(px, py, ix[q], iy[q]) < 0.45f) {
                barrel(q, bo[k]);
                hit = true;
            }
            if (hit) {
                if (bk[k] == Guns.ROCKET) blast(bx[k], by0[k], bo[k], 85 * (quad[bo[k]] > 0 ? 2 : 1), 2.6f);
                bl[k] = 0;
            } else {
                bx[k] = px;
                by0[k] = py;
            }
        }
    }

    /** Set by tests: robots move people's characters too. */
    public boolean robotHands;

    void take(int i, int q) {
        char k = ik[q];
        if (k == 'h') {
            if (hp[i] >= 100) return;
            hp[i] = Math.min(100, hp[i] + 50);
            gone[q] = 18;
            if (i < n && human[i]) snd(Sfx.HEAL);
        } else if (k == 's') {
            if (arm[i] >= 100) return;
            arm[i] = Math.min(100, arm[i] + 50);
            gone[q] = 22;
            if (i < n && human[i]) snd(Sfx.METAL);
        } else if (k == 'q') {
            quad[i] = 12;
            gone[q] = 60;
            snd(Sfx.POWER);
        } else if (stage == 2) return;
        else {
            int g = k - '0';
            if (ammo[i][g] >= Guns.AMMO[g] * 1.5f) return;
            ammo[i][g] += Guns.AMMO[g];
            if (Guns.RARE[g] >= Guns.RARE[gun[i]]) gun[i] = g;
            if (left[q]) ik[q] = 'x';
            gone[q] = 14;
            if (i < n && human[i]) snd(Sfx.RELOAD);
        }
    }

    // ---------------------------------------------------------------- textures and light

    /** Walls 1..5, then floor, ceiling and lamp panel; 64 x 64 each. */
    private static int[][] tex;
    private static int texOf = -1;
    final float[] lampX = new float[40], lampY = new float[40];
    final int[] lampC = new int[40];
    int lamps;
    /** Light per eighth of a cell: red, green, blue as 0..256 each packed in ten bits. */
    private final int[] lm = new int[G * LM * G * LM];

    private void paint() {
        if (texOf == level && tex != null) return;
        texOf = level;
        if (tex == null) tex = new int[11][];
        Bitmap b = Bitmap.createBitmap(TX, TX, Bitmap.Config.ARGB_8888);
        java.util.Random r = new java.util.Random(4);
        float keep = res;
        res = 1;
        for (int k = 0; k < 11; k++) {
            Canvas c = new Canvas(b);
            b.eraseColor(0xFF000000);
            switch (k) {
                case 1:
                    // panels of the laboratory
                    gbox(c, 0, 0, 64, 64, 0, 0xFFAFBBD2, 0xFF7E8BA8);
                    for (int e = 0; e < 2; e++) {
                        rect(c, e * 32, 0, e * 32 + 1.5f, 64, 0xFF4E5A78);
                        rect(c, e * 32 + 1.5f, 0, e * 32 + 3, 64, 0xFFD2DCEE);
                        for (int f = 0; f < 2; f++) circ(c, e * 32 + 7, 8 + f * 46, 1.6f, 0xFF4E5A78);
                    }
                    rect(c, 0, 27, 64, 36, 0xFF38425E);
                    rect(c, 0, 29, 64, 34, 0xFF2FD0E8);
                    rect(c, 0, 58, 64, 64, 0xFF38425E);
                    break;
                case 2:
                    // machines with screens
                    rect(c, 0, 0, 64, 64, 0xFF3A425C);
                    box(c, 5, 8, 59, 40, 3, 0xFF141A2A);
                    for (int e = 0; e < 6; e++) rect(c, 9, 12 + e * 4.5f, 14 + r.nextInt(40), 14 + e * 4.5f, e % 3 == 0 ? 0xFFFFB02E : 0xFF4FFFA0);
                    for (int e = 0; e < 5; e++) circ(c, 11 + e * 10, 49, 3, e % 2 == 0 ? 0xFFFF4F5D : 0xFF5FD4FF);
                    rect(c, 0, 57, 64, 64, 0xFF22283C);
                    break;
                case 3:
                    // hazard blocks with a glowing core
                    gbox(c, 0, 0, 64, 64, 0, 0xFF6A5148, 0xFF453430);
                    for (int e = -1; e < 6; e++) poly(c, 0xFFFFB02E, e * 14, 12, e * 14 + 7, 12, e * 14 + 15, 0, e * 14 + 8, 0);
                    rect(c, 0, 12, 64, 14, 0xFF241A18);
                    box(c, 18, 22, 46, 54, 5, 0xFF1C1210);
                    gbox(c, 22, 26, 42, 50, 4, 0xFFFFE27A, 0xFFFF5A1E);
                    for (int e = 0; e < 3; e++) rect(c, 22, 31 + e * 7, 42, 33 + e * 7, 0xFF1C1210);
                    break;
                case 4:
                    // rusty bricks
                    rect(c, 0, 0, 64, 64, 0xFF33211E);
                    for (int f = 0; f < 6; f++) for (int e = -1; e < 4; e++) {
                        int q = r.nextInt(30);
                        gbox(c, e * 21 + f % 2 * 10 + 1, f * 10.7f + 1, e * 21 + f % 2 * 10 + 20, f * 10.7f + 9.6f, 1, 0xFF000000 | 150 + q << 16 | 78 + q / 2 << 8 | 58, 0xFF000000 | 112 + q << 16 | 54 + q / 2 << 8 | 44);
                    }
                    break;
                case 5:
                    // slimy stones of the sewers
                    rect(c, 0, 0, 64, 64, 0xFF1C2A28);
                    for (int f = 0; f < 4; f++) for (int e = -1; e < 3; e++) {
                        int q = r.nextInt(26);
                        gbox(c, e * 32 + f % 2 * 16 + 1, f * 16 + 1, e * 32 + f % 2 * 16 + 30, f * 16 + 14, 3, 0xFF000000 | 92 + q << 16 | 116 + q << 8 | 108 + q, 0xFF000000 | 62 + q << 16 | 84 + q << 8 | 80 + q);
                    }
                    for (int e = 0; e < 5; e++) box(c, 4 + e * 13, 0, 9 + e * 13, 10 + r.nextInt(30), 3, 0xCC6FD04A);
                    break;
                case 6:
                    // blocks of ice
                    rect(c, 0, 0, 64, 64, 0xFF7FA8D8);
                    for (int f = 0; f < 4; f++) for (int e = -1; e < 3; e++) {
                        gbox(c, e * 32 + f % 2 * 16 + 1, f * 16 + 1, e * 32 + f % 2 * 16 + 31, f * 16 + 15, 3, 0xFFE4F4FF, 0xFFA4C8EC);
                        line(c, e * 32 + f % 2 * 16 + 6, f * 16 + 11, e * 32 + f % 2 * 16 + 14, f * 16 + 4, 1.6f, WHITE);
                    }
                    for (int e = 0; e < 7; e++) poly(c, 0xFFF4FBFF, e * 10 - 2, 0, e * 10 + 7, 0, e * 10 + 2, 7 + r.nextInt(12));
                    break;
                case 7:
                    // golden blocks with a sun
                    rect(c, 0, 0, 64, 64, 0xFF6A4A20);
                    for (int f = 0; f < 3; f++) for (int e = -1; e < 2; e++) gbox(c, e * 43 + f % 2 * 21 + 1, f * 21.3f + 1, e * 43 + f % 2 * 21 + 41, f * 21.3f + 20, 2, 0xFFF0CC74, 0xFFB88A3C);
                    circ(c, 32, 31, 12, 0xFF8A5A20);
                    circ(c, 32, 31, 9.5f, 0xFFFFD85A);
                    for (int e = 0; e < 8; e++) line(c, 32 + cos(e * 0.785f) * 12, 31 + sin(e * 0.785f) * 12, 32 + cos(e * 0.785f) * 17, 31 + sin(e * 0.785f) * 17, 2.4f, 0xFFFFD85A);
                    break;
                case 8:
                    // floor
                    rect(c, 0, 0, 64, 64, FLOOR_TINT[level]);
                    for (int f = 0; f < 2; f++) for (int e = 0; e < 2; e++) gbox(c, e * 32 + 1, f * 32 + 1, e * 32 + 31, f * 32 + 31, 2, light(FLOOR_TINT[level], 0.1f + 0.08f * ((e + f) % 2)), shade(FLOOR_TINT[level], 0.12f));
                    for (int e = 0; e < 14; e++) circ(c, r.nextInt(64), r.nextInt(64), 1 + r.nextInt(3), 0x22000000);
                    break;
                case 9:
                    rect(c, 0, 0, 64, 64, new int[]{0xFF4A5470, 0xFF4A3834, 0xFF33463E, 0xFF5A7098, 0xFF5A4426}[level]);
                    for (int e = 0; e < 4; e++) {
                        rect(c, 0, e * 16, 64, e * 16 + 1.5f, 0x66000000);
                        rect(c, e * 16, 0, e * 16 + 1.5f, 64, 0x66000000);
                    }
                    box(c, 0, 26, 64, 38, 0, 0xFF2A3044);
                    break;
                case 10:
                    rect(c, 0, 0, 64, 64, 0xFF20263A);
                    box(c, 8, 8, 56, 56, 4, 0xFFFFFFFF);
                    break;
                default:
            }
            // dirt, scratches and a little wear
            if (k > 0 && k != 10) Scene.wear64(c, k);
            tex[k] = new int[TX * TX];
            b.getPixels(tex[k], 0, TX, 0, 0, TX, TX);
            // Pixels that shine by themselves lose their top bit.
            for (int q = 0; q < TX * TX; q++) {
                int u = q & 63, v = q >> 6, s = tex[k][q], g = s >> 8 & 255, r0 = s >> 16 & 255;
                if (k == 1 && v >= 29 && v < 34 || k == 2 && Math.max(g, r0) > 170 && v < 54 || k == 3 && u >= 22 && u < 42 && v >= 26 && v < 50 && r0 > 150 || k == 5 && g > r0 + 60 || k == 7 && r0 > 250 && u > 18 && u < 46 && v > 17 && v < 46) tex[k][q] = s & 0x7FFFFFFF;
            }
        }
        res = keep;
        b.recycle();
    }

    private void bake() {
        int m = G * LM;
        float[][] warm = {{1, 1, 1.12f}, {0.45f, 1.1f, 1.5f}}, tint = level == 1 ? new float[][]{{1.3f, 0.86f, 0.6f}, {1.6f, 0.42f, 0.24f}} : level == 2 ? new float[][]{{1, 1.12f, 0.8f}, {0.5f, 1.5f, 0.6f}} : level == 3 ? new float[][]{{0.86f, 1, 1.25f}, {0.5f, 0.8f, 1.7f}} : level == 4 ? new float[][]{{1.25f, 1.05f, 0.7f}, {1.6f, 0.9f, 0.3f}} : warm;
        float[] red = new float[m * m], green = new float[m * m], blue = new float[m * m];
        for (int k = 0; k < lamps; k++) {
            float r = lampC[k] == 0 ? 7.5f : 5.5f;
            float[] t0 = tint[lampC[k]];
            int i0 = Math.max(0, (int) ((lampX[k] - r) * LM)), i1 = Math.min(m - 1, (int) ((lampX[k] + r) * LM)), j0 = Math.max(0, (int) ((lampY[k] - r) * LM)), j1 = Math.min(m - 1, (int) ((lampY[k] + r) * LM));
            for (int j = j0; j <= j1; j++) for (int i = i0; i <= i1; i++) {
                float px = (i + 0.5f) / LM, py = (j + 0.5f) / LM, d = dist(px, py, lampX[k], lampY[k]);
                if (d > r || wall[(int) px + (int) py * G] != 0) continue;
                if (d > 0.1f && ray(lampX[k], lampY[k], (px - lampX[k]) / d, (py - lampY[k]) / d) < d - 0.05f) continue;
                float v = (1 - d / r) * (1 - d / r) * 1.25f;
                red[i + j * m] += v * t0[0];
                green[i + j * m] += v * t0[1];
                blue[i + j * m] += v * t0[2];
            }
        }
        // soften the edges of the shadows a little, within the room
        for (int j = 0; j < m; j++) for (int i = 0; i < m; i++) {
            float r = 0, g = 0, b0 = 0;
            int q = 0;
            for (int e = -1; e <= 1; e++) for (int f = -1; f <= 1; f++) {
                int u = i + e, v = j + f;
                if (u < 0 || v < 0 || u >= m || v >= m || wall[u / LM + v / LM * G] != 0) continue;
                r += red[u + v * m];
                g += green[u + v * m];
                b0 += blue[u + v * m];
                q++;
            }
            float z = q == 0 ? 0 : 250f / q;
            lm[i + j * m] = Math.min(360, (int) (r * z) + 96) << 20 | Math.min(360, (int) (g * z) + 92) << 10 | Math.min(360, (int) (b0 * z) + 104);
        }
    }

    // ---------------------------------------------------------------- the view

    private static final Bitmap[] SCREEN = new Bitmap[4];
    private static final int[][] PIX = new int[4][];
    private final float[] zbuf = new float[700];
    private static final float RS = 3;
    /** Small pictures of fighters and things for the software renderer. */
    private static final int SW = 72, SH = 80;
    private final int[][] front = new int[F][], rear = new int[F][];
    private static final java.util.HashMap<Integer, int[]> THING = new java.util.HashMap<Integer, int[]>();

    private int[] fighter(int i, boolean back) {
        int[][] q = back ? rear : front;
        if (q[i] != null) return q[i];
        Bitmap b = Bitmap.createBitmap(SW, SH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float keep = res;
        res = 1.4f;
        if (back) Look.drawRear(c, look[i], 34, 49, 19.5f);
        else {
            Look.draw(c, look[i], 34, 49, 19.5f, 0, 0.1f, ANGRY);
            Guns.draw(c, Guns.SMG, 40, 66, 2.9f, 15);
        }
        res = keep;
        q[i] = new int[SW * SH];
        b.getPixels(q[i], 0, SW, 0, 0, SW, SH);
        b.recycle();
        return q[i];
    }

    private static int[] thing(int k) {
        int[] p = THING.get(k);
        if (p != null) return p;
        Bitmap b = Bitmap.createBitmap(SW, SH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        float keep = res;
        res = 1;
        if (k >= '1' && k <= '7') {
            ring(c, 36, 60, 25, 3, Guns.TINT[k - '0']);
            Guns.draw(c, k - '0', 36, 58, -0.2f, 26);
        } else if (k == 'h') {
            obox(c, 14, 42, 58, 76, 5, WHITE);
            line(c, 26, 59, 46, 59, 9, 0xFFE8344F);
            line(c, 36, 49, 36, 69, 9, 0xFFE8344F);
        } else if (k == 's') {
            float[] q = {14, 44, 36, 36, 58, 44, 54, 66, 36, 78, 18, 66};
            opoly(c, 0xFF3FA0FF, 4, q, 6);
            star(c, 36, 57, 11, 0, WHITE);
        } else if (k == 'q') {
            for (int e = 0; e < 8; e++) line(c, 36, 48, 36 + cos(e * 0.785f) * 30, 48 + sin(e * 0.785f) * 30, 4, 0x88FF7BF0);
            dot(c, 36, 48, 18, 0xFFB05CFF);
            text(c, "x3", 36, 48, 20, WHITE);
        } else if (k == 'b') {
            obox(c, 14, 16, 58, 78, 8, 0xFFD8402E);
            rect(c, 14, 30, 58, 34, 0xFF7A1E1A);
            rect(c, 14, 60, 58, 64, 0xFF7A1E1A);
            poly(c, GOLD, 36, 35, 48, 57, 24, 57);
            line(c, 36, 41, 36, 49, 3, INK);
            circ(c, 36, 53, 1.8f, INK);
        } else if (k == 200) {
            for (int e = 0; e < 10; e++) {
                float r = 20 + e * 37 % 15;
                circ(c, 36 + cos(e * 0.63f) * 15, 42 + sin(e * 0.63f) * 15, r * 0.6f, e % 2 == 0 ? 0xFFFF7A1E : 0xFFFFB02E);
            }
            circ(c, 36, 42, 18, 0xFFFFE27A);
            circ(c, 36, 42, 10, WHITE);
        } else if (k == 201) {
            circ(c, 36, 42, 20, 0xFFFF7A1E);
            obox(c, 28, 30, 44, 54, 6, WHITE);
        }
        res = keep;
        p = new int[SW * SH];
        b.getPixels(p, 0, SW, 0, 0, SW, SH);
        b.recycle();
        THING.put(k, p);
        return p;
    }

    private final float[] order = new float[80];
    private final int[] what = new int[80];

    @Override
    protected void view(Canvas c, int q, float w, float h) {
        long began = System.nanoTime();
        int i = seat[q], bw = Math.round(w / (RS * coarse())), bh = Math.round(h / (RS * coarse()));
        if (SCREEN[q] == null || SCREEN[q].getWidth() != bw || SCREEN[q].getHeight() != bh) {
            SCREEN[q] = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            PIX[q] = new int[bw * bh];
        }
        int[] p = PIX[q];
        float px = x[i], py = y[i], h0 = a0[i];
        if (dead[i] > 0 && by[i] != i) {
            // watch the one who did it
            h0 = turn(h0, ang(x[by[i]] - px, y[by[i]] - py), (2.6f - dead[i]) * 3);
        }
        camPx = px;
        camPy = py;
        float ca = cos(h0), sa = sin(h0), foc = bw * 0.62f, eye = dead[i] > 0 ? Math.max(0.16f, 0.5f - (2.6f - dead[i]) * 0.5f) : 0.5f + sin(bob[i] * 5.5f) * 0.018f;
        int hz = bh / 2, boost = flash[i] > 0 ? 70 : 0;
        cast(p, bw, bh, hz, px, py, ca, sa, foc, eye, boost);
        int m = 0;
        for (int k = 0; k < F; k++) if (k != i && dead[k] <= 0) m = add(m, k, x[k], y[k], px, py, ca, sa);
        for (int k = 0; k < items; k++) if (gone[k] <= 0 && ik[k] != 'x' && (stage != 2 || ik[k] > '9' || ik[k] < '0')) m = add(m, 100 + k, ix[k], iy[k], px, py, ca, sa);
        for (int k = 0; k < B && m < 70; k++) if (bl[k] > 0) m = add(m, 200 + k, bx[k], by0[k], px, py, ca, sa);
        for (int k = 0; k < X && m < 78; k++) if (et[k] > 0) m = add(m, 300 + k, ex[k], ey[k], px, py, ca, sa);
        for (int k = 1; k < m; k++) {
            float dd = order[k];
            int ww = what[k], j = k - 1;
            while (j >= 0 && order[j] < dd) {
                order[j + 1] = order[j];
                what[j + 1] = what[j];
                j--;
            }
            order[j + 1] = dd;
            what[j + 1] = ww;
        }
        for (int k = 0; k < m; k++) {
            int id = what[k];
            float d = order[k];
            if (id < 100) {
                float rel = Math.abs(adiff(a0[id], ang(x[id] - px, y[id] - py)));
                float jump = Math.abs(sin(bob[id] * 5)) * 0.05f;
                sprite(p, bw, bh, hz, fighter(id, rel < 1.3f), x[id] - px, y[id] - py, ca, sa, foc, eye, d, 1, jump, hurt[id] > 0.7f ? 2 : safe[id] > 0 ? 3 : quad[id] > 0 ? 4 : 0, 0);
                if (flash[id] > 0) sprite(p, bw, bh, hz, thing(200), x[id] - px, y[id] - py, ca, sa, foc, eye, d - 0.05f, 0.4f, 0.26f, 1, 0);
            } else if (id < 200) {
                int z = id - 100;
                sprite(p, bw, bh, hz, thing(ik[z]), ix[z] - px, iy[z] - py, ca, sa, foc, eye, d, ik[z] == 'b' ? 0.74f : 0.5f, ik[z] == 'b' ? 0 : 0.06f + sin(t * 3 + z) * 0.03f, 0, 0);
            } else if (id < 300) {
                int z = id - 200;
                sprite(p, bw, bh, hz, thing(bk[z] == Guns.ROCKET ? 201 : 200), bx[z] - px, by0[z] - py, ca, sa, foc, eye, d, bk[z] == Guns.ROCKET ? 0.3f : 0.85f - bl[z], bk[z] == Guns.ROCKET ? 0.35f : 0.2f, 1, 0);
            } else {
                int z = id - 300;
                float s = es[z] * (es[z] > 1 ? 0.6f + (0.4f - et[z]) : 1);
                sprite(p, bw, bh, hz, thing(200), ex[z] - px, ey[z] - py, ca, sa, foc, eye, d, s, Math.max(0, 0.5f - s / 2), 1, es[z] > 1 ? 0 : ec[z]);
            }
        }
        SCREEN[q].setPixels(p, 0, bw, 0, 0, bw, bh);
        took(System.nanoTime() - began, q);
        c.drawBitmap(SCREEN[q], null, box4(w, h), RAW);
        if (dead[i] <= 0) hands(c, i, w, h);
        signs(c, i, q, w, h);
    }

    private static final android.graphics.RectF BOX4 = new android.graphics.RectF();
    private static final android.graphics.Paint RAW = new android.graphics.Paint();

    private static android.graphics.RectF box4(float w, float h) {
        BOX4.set(0, 0, w, h);
        return BOX4;
    }

    private int add(int m, int id, float qx, float qy, float px, float py, float ca, float sa) {
        float d = (qx - px) * ca + (qy - py) * sa;
        if (d < 0.25f || d > 20 || Math.abs((qy - py) * ca - (qx - px) * sa) > d + 1) return m;
        order[m] = d;
        what[m] = id;
        return m + 1;
    }

    /** Floor, ceiling and walls into the pixel buffer. */
    private void cast(int[] p, int bw, int bh, int hz, float px, float py, float ca, float sa, float foc, float eye, int boost) {
        int m = G * LM, fog = FOG[level], fr = fog >> 16 & 255, fg = fog >> 8 & 255, fb = fog & 255;
        int[] fl = tex[8], ce = tex[9], lampT = tex[10];
        for (int j = 0; j < bh; j++) {
            boolean down = j >= hz;
            float yy = down ? j - hz + 0.5f : hz - j - 0.5f, d = (down ? eye : 1 - eye) * foc / yy;
            int o = j * bw;
            if (d > 15) {
                java.util.Arrays.fill(p, o, o + bw, 0xFF000000 | fog);
                continue;
            }
            float st = d / foc, wx = px + ca * d + sa * bw / 2 * st, wy = py + sa * d - ca * bw / 2 * st;
            int u = (int) (wx * 65536), v = (int) (wy * 65536), du = (int) (-sa * st * 65536), dv = (int) (ca * st * 65536), dim = (int) (256 / (1 + d * d * 0.009f)), bst = (int) (boost / (1 + d * 0.7f));
            for (int i = 0; i < bw; i++) {
                int cx0 = u >> 16, cy0 = v >> 16;
                if (cx0 >= 0 && cy0 >= 0 && cx0 < G && cy0 < G) {
                    int tx0 = u >> 10 & 63, ty0 = v >> 10 & 63, lt = lm[(u >> 13) + (v >> 13) * m], s;
                    int lr = (lt >> 20) + bst, lg = (lt >> 10 & 1023) + bst, lb = (lt & 1023) + bst;
                    if (down) s = fl[ty0 << 6 | tx0];
                    else {
                        s = ce[ty0 << 6 | tx0];
                        lr = lr * 3 >> 2;
                        lg = lg * 3 >> 2;
                        lb = lb * 3 >> 2;
                        if (lampAt[cx0 + cy0 * G] != 0) {
                            s = lampT[ty0 << 6 | tx0];
                            if ((s & 255) > 200) lr = lg = lb = 330;
                        }
                    }
                    int r = ((s >> 16 & 255) * lr >> 8) * dim >> 8, g = ((s >> 8 & 255) * lg >> 8) * dim >> 8, b0 = ((s & 255) * lb >> 8) * dim >> 8;
                    r += fr * (256 - dim) >> 8;
                    g += fg * (256 - dim) >> 8;
                    b0 += fb * (256 - dim) >> 8;
                    p[o + i] = 0xFF000000 | (r > 255 ? 255 : r) << 16 | (g > 255 ? 255 : g) << 8 | (b0 > 255 ? 255 : b0);
                } else p[o + i] = 0xFF000000 | fog;
                u += du;
                v += dv;
            }
        }
        for (int i = 0; i < bw; i++) {
            float s = (i + 0.5f - bw / 2f) / foc, dx = ca - sa * s, dy = sa + ca * s;
            int mx = (int) px, my = (int) py, sx0 = dx > 0 ? 1 : -1, sy0 = dy > 0 ? 1 : -1, side = 0;
            float ddx = Math.abs(1 / (dx == 0 ? 1e-6f : dx)), ddy = Math.abs(1 / (dy == 0 ? 1e-6f : dy)), tx = (dx > 0 ? mx + 1 - px : px - mx) * ddx, ty = (dy > 0 ? my + 1 - py : py - my) * ddy, d = 0;
            int w = 0;
            for (int k = 0; k < 70 && w == 0; k++) {
                if (tx < ty) {
                    d = tx;
                    tx += ddx;
                    mx += sx0;
                    side = 0;
                } else {
                    d = ty;
                    ty += ddy;
                    my += sy0;
                    side = 1;
                }
                w = mx < 0 || my < 0 || mx >= G || my >= G ? 1 : wall[mx + my * G];
            }
            if (d < 0.02f) d = 0.02f;
            zbuf[i] = d;
            float hx = px + dx * d, hy = py + dy * d, f = side == 0 ? hy : hx;
            int tu = (int) ((f - (int) f) * TX) & 63, li = Math.min(m - 1, Math.max(0, (int) ((hx - (side == 0 ? sx0 * 0.07f : 0)) * LM))), lj = Math.min(m - 1, Math.max(0, (int) ((hy - (side == 1 ? sy0 * 0.07f : 0)) * LM)));
            int lt = lm[li + lj * m], dim = (int) (256 / (1 + d * d * 0.009f)), bst = (int) (boost / (1 + d * 0.7f));
            // faces of the other direction are a little darker, that gives the edges
            int lr = ((lt >> 20) + bst) * (side == 0 ? 256 : 205) >> 8, lg = ((lt >> 10 & 1023) + bst) * (side == 0 ? 256 : 205) >> 8, lb = ((lt & 1023) + bst) * (side == 0 ? 256 : 205) >> 8;
            lr = lr * dim >> 8;
            lg = lg * dim >> 8;
            lb = lb * dim >> 8;
            int ar = fr * (256 - dim) >> 8, ag = fg * (256 - dim) >> 8, ab = fb * (256 - dim) >> 8;
            float size = foc / d, top = hz - size * (1 - eye), bot = hz + size * eye;
            int y0 = Math.max(0, (int) Math.ceil(top - 0.5f)), y1 = Math.min(bh, (int) Math.ceil(bot - 0.5f)), step = (int) (TX * 65536 / size), v = (int) ((y0 + 0.5f - top) / size * TX * 65536);
            int[] tx1 = tex[w];
            for (int j = y0, o = i + y0 * bw; j < y1; j++, o += bw) {
                int s1 = tx1[(v >> 16 & 63) << 6 | tu];
                if (s1 >= 0) {
                    p[o] = 0xFF000000 | ((s1 >> 16 & 255) * dim >> 8) + ar << 16 | ((s1 >> 8 & 255) * dim >> 8) + ag << 8 | ((s1 & 255) * dim >> 8) + ab;
                    v += step;
                    continue;
                }
                int r = ((s1 >> 16 & 255) * lr >> 8) + ar, g = ((s1 >> 8 & 255) * lg >> 8) + ag, b0 = ((s1 & 255) * lb >> 8) + ab;
                p[o] = 0xFF000000 | (r > 255 ? 255 : r) << 16 | (g > 255 ? 255 : g) << 8 | (b0 > 255 ? 255 : b0);
                v += step;
            }
        }
    }

    private final byte[] lampAt = new byte[G * G];

    /** A flat picture that always faces the camera. mode: 1 glows, 2 hurt, 3 ghost, 4 triple power. */
    private void sprite(int[] p, int bw, int bh, int hz, int[] s, float rx, float ry, float ca, float sa, float foc, float eye, float d, float size, float up, int mode, int tint) {
        float side = ry * ca - rx * sa, sc = foc / d, w = size * sc * SW / SH, h = size * sc, x0 = bw / 2f + side * sc - w / 2, y0 = hz + (eye - up) * sc - h;
        int i0 = Math.max(0, (int) Math.ceil(x0)), i1 = Math.min(bw, (int) Math.ceil(x0 + w)), j0 = Math.max(0, (int) Math.ceil(y0)), j1 = Math.min(bh, (int) Math.ceil(y0 + h));
        if (i0 >= i1 || j0 >= j1) return;
        int lr = 330, lg = 330, lb = 330;
        if (mode != 1) {
            int m = G * LM, li = (int) clamp((rx + camPx) * LM, 0, m - 1), lj = (int) clamp((ry + camPy) * LM, 0, m - 1), lt = lm[li + lj * m], dim = (int) (256 / (1 + d * d * 0.009f));
            lr = ((lt >> 20) + 170) * dim >> 8;
            lg = ((lt >> 10 & 1023) + 170) * dim >> 8;
            lb = ((lt & 1023) + 170) * dim >> 8;
        }
        if (mode == 2) lr = 600;
        if (mode == 4) {
            lr += 90;
            lb += 160;
        }
        int tr = tint >> 16 & 255, tg = tint >> 8 & 255, tb = tint & 255;
        int du = (int) (SW * 65536 / w), dv = (int) (SH * 65536 / h);
        for (int i = i0; i < i1; i++) {
            if (d > zbuf[i]) continue;
            int u = (int) ((i - x0) * SW / w);
            if (u >= SW) continue;
            int v = (int) ((j0 - y0) * SH / h * 65536);
            for (int j = j0, o = i + j0 * bw; j < j1; j++, o += bw, v += dv) {
                int vv = v >> 16;
                if (vv >= SH) break;
                int q = s[vv * SW + u], al = q >>> 24;
                if (al < 90 || mode == 3 && (i + j & 1) == 0) continue;
                int r, g, b0;
                if (tint != 0) {
                    r = tr;
                    g = tg;
                    b0 = tb;
                } else {
                    r = (q >> 16 & 255) * lr >> 8;
                    g = (q >> 8 & 255) * lg >> 8;
                    b0 = (q & 255) * lb >> 8;
                }
                p[o] = 0xFF000000 | (r > 255 ? 255 : r) << 16 | (g > 255 ? 255 : g) << 8 | (b0 > 255 ? 255 : b0);
            }
        }
    }

    private float camPx, camPy;

    /** The gun in one's own paws. */
    private void hands(Canvas c, int i, float w, float h) {
        int g = gun[i], t0 = Guns.TINT[g], fur = look[i].coat(), sleeve = Look.PAINT[look[i].color];
        float s = h / 360, x0 = w / 2 + 46 * s + cos(bob[i] * 2.75f) * 9 * s, y0 = h + 8 * s + Math.abs(sin(bob[i] * 2.75f)) * 9 * s + kick[i] * 20 * s, mx = x0 - 34 * s, my = y0 - 104 * s;
        if (cool[i] > 0 && g == Guns.SHOTGUN) y0 += sin(clamp(cool[i] / 0.7f, 0, 1) * 3.14f) * 26 * s;
        if (flash[i] > 0) {
            glow(c, mx, my, 120 * s, alpha(t0, 0.9f));
            star(c, mx, my, rr(28, 44) * s, rr(0, 3), 0xFFFFF6C0);
        }
        float bw = g == Guns.ROCKET ? 38 : g == Guns.MINIGUN ? 34 : g == Guns.SHOTGUN ? 27 : g == Guns.FLAMER ? 30 : g == Guns.PISTOL ? 21 : 25;
        // the barrel runs away from the eye
        float[] body = {x0 - bw * 1.5f * s, y0, mx - bw * 0.62f * s, my + 8 * s, mx + bw * 0.62f * s, my + 8 * s, x0 + bw * 1.7f * s, y0};
        int base = g == Guns.LASER ? 0xFFDDE4F2 : g == Guns.ROCKET ? 0xFF5E7A4A : g == Guns.RIFLE ? 0xFF4F7A52 : g == Guns.FLAMER ? 0xFFB8283F : 0xFF5A6482;
        opoly(c, base, 5 * s, body, 4);
        gpoly(c, light(base, 0.3f), shade(base, 0.4f), body, 4);
        float[] ridge = {x0 - bw * 0.35f * s, y0, mx - bw * 0.16f * s, my + 8 * s, mx + bw * 0.16f * s, my + 8 * s, x0 + bw * 0.55f * s, y0};
        poly(c, g == Guns.LASER || g == Guns.MINIGUN ? t0 : light(base, 0.45f), ridge);
        if (g == Guns.MINIGUN) for (int k = 0; k < 5; k++) {
            float q = k * 1.2566f + bob[i] + (trig[i] ? t * 30 : 0);
            dot(c, mx + cos(q) * 11 * s, my + 6 * s + sin(q) * 9 * s, 5 * s, 0xFFB9C3D6);
        }
        else if (g == Guns.SHOTGUN) for (int e = -1; e <= 1; e += 2) dot(c, mx + e * 7 * s, my + 7 * s, 6 * s, 0xFF2A2C40);
        else dot(c, mx, my + 7 * s, (g == Guns.ROCKET ? 15 : 6) * s, 0xFF2A2C40);
        // sight, vents and a glowing charge
        obox(c, mx - 4 * s, my - 7 * s, mx + 4 * s, my + 4 * s, 2 * s, 0xFF2A2C40);
        for (int k = 0; k < 4; k++) {
            float q = 0.3f + k * 0.1f, vx0 = mx + (x0 - mx) * q, vy0 = my + (y0 - my) * q, hw = bw * (0.62f + q * 0.9f) * s;
            line(c, vx0 - hw * 0.72f, vy0, vx0 + hw * 0.72f, vy0, 3.4f * s, k == 3 ? t0 : 0x99201830);
        }
        // paws
        for (int e = 0; e < 2; e++) {
            float hx = e == 0 ? x0 - 31 * s : x0 + 36 * s, hy = e == 0 ? y0 - 38 * s : y0 - 8 * s;
            line(c, hx, hy, hx + (e == 0 ? -26 : 34) * s, hy + 60 * s, 31 * s, INK);
            line(c, hx, hy, hx + (e == 0 ? -26 : 34) * s, hy + 60 * s, 25 * s, sleeve);
            circ(c, hx, hy, 18 * s, INK);
            circ(c, hx, hy, 15 * s, fur);
            for (int f = -1; f <= 1; f++) line(c, hx + f * 8 * s, hy - 13 * s, hx + f * 7 * s, hy - 5 * s, 3 * s, INK);
        }
    }

    // ---------------------------------------------------------------- signs

    private void signs(Canvas c, int i, int q, float w, float h) {
        float g = grip(q), x0 = w / 2, y0 = h / 2;
        if (hurt[i] > 0) {
            rect(c, 0, 0, w, h, alpha(0xFFFF2A3A, hurt[i] * 0.28f));
            float d = hurtFrom[i] - a0[i] - 1.571f;
            arc(c, x0, y0, h * 0.3f, d * 57.3f - 22, 44, 9 * g, alpha(0xFFFF4F5D, hurt[i]));
        }
        if (quad[i] > 0) rect(c, 0, 0, w, h, alpha(0xFFB05CFF, 0.1f + 0.05f * sin(t * 9)));
        if (dead[i] > 0) {
            rect(c, 0, 0, w, h, 0x66300010);
            otext(c, by[i] == i ? "OOPS" : Tr.f("BEATEN BY #", name(by[i])), x0, h * 0.34f, 32 * g, 0xFFFF8A8A);
            otext(c, String.valueOf((int) Math.ceil(dead[i])), x0, h * 0.34f + 50 * g, 46 * g, WHITE);
            return;
        }
        int col = mark[i] > 0 ? 0xFFFF4F5D : aimAt(i, 0.12f) >= 0 ? 0xFFFF9A9A : WHITE;
        float s = (9 + kick[i] * 8) * g;
        for (int k = 0; k < 4; k++) line(c, x0 + cos(k * 1.571f) * s, y0 + sin(k * 1.571f) * s, x0 + cos(k * 1.571f) * (s + 9 * g), y0 + sin(k * 1.571f) * (s + 9 * g), 3 * g, col);
        if (mark[i] > 0) for (int k = 0; k < 4; k++) line(c, x0 + cos(k * 1.571f + 0.785f) * 7 * g, y0 + sin(k * 1.571f + 0.785f) * 7 * g, x0 + cos(k * 1.571f + 0.785f) * 17 * g, y0 + sin(k * 1.571f + 0.785f) * 17 * g, 3.5f * g, WHITE);
        for (int k = 0; k < F; k++) if (k != i && k < n && dead[k] <= 0) {
            float dx = x[k] - x[i], dy = y[k] - y[i], d = dx * cos(a0[i]) + dy * sin(a0[i]), sd = dy * cos(a0[i]) - dx * sin(a0[i]);
            if (d < 1 || Math.abs(sd) > d * 0.8f || !sees(x[i], y[i], x[k], y[k])) continue;
            float sc = w * 0.62f / d;
            otext(c, NAME[k], w / 2 + sd * sc, h / 2 - sc * 0.44f, clamp(sc * 0.1f, 11, 22) * Math.max(0.8f, g), mates(i, k) ? 0xFF7CF29A : COL[k]);
        }
    }

    @Override
    protected void hud(Canvas c, int q, float w, float h) {
        int i = seat[q];
        float g = grip(q), x0 = 14 * g, y0 = 24 * g;
        box(c, x0 - 4, y0 - 17 * g, x0 + 204 * g, y0 + 40 * g, 10 * g, 0x77100A1C);
        gbox(c, x0 + 2, y0 - 9 * g, x0 + 2 + 194 * g * Math.max(0.02f, hp[i] / 100), y0 + 8 * g, 5 * g, 0xFFFF8A92, 0xFFE8344F);
        if (arm[i] > 0) rect(c, x0 + 2, y0 + 9 * g, x0 + 2 + 194 * g * arm[i] / 100, y0 + 14 * g, 0xFF5FB4FF);
        text(c, String.valueOf(Math.max(0, Math.round(hp[i]))), x0 + 98 * g, y0 - 0.5f, 16 * g, WHITE);
        Guns.draw(c, gun[i], x0 + 24 * g, y0 + 28 * g, 0, 17 * g);
        String s = Tr.t(Guns.NAME[gun[i]]) + (gun[i] == 0 ? "" : "  " + ammo[i][gun[i]]);
        text(c, s, x0 + 122 * g, y0 + 28 * g, fit(s, 15 * g, 138 * g), Guns.TINT[gun[i]]);
        {
            int lead = 0;
            for (int k = 0; k < F; k++) if (points(k) > points(lead)) lead = k;
            otext(c, points(i) + " / " + goal(), w - 58 * g, 24 * g, 28 * g, points(i) == points(lead) ? GOLD : WHITE);
            text(c, (int) Math.max(0, clock) / 60 + ":" + (Math.max(0, clock) % 60 < 10 ? "0" : "") + (int) Math.max(0, clock) % 60, w - 58 * g, 52 * g, 18 * g, 0xFFD8D0FF);
            String rival = stage == 1 ? Tr.t(i % 2 == 0 ? "BLUE TEAM" : "RED TEAM") + " " + side(1 - i % 2) : name(lead) + " " + points(lead);
            if (stage == 1 || lead != i) text(c, rival, w - 58 * g, 74 * g, fit(rival, 14 * g, 110 * g), stage == 1 ? SIDE[1 - i % 2] : lead < n ? COL[lead] : 0xFFCDBDF0);
        }
        if (feedT > 0) for (int k = 0; k < (h > 500 ? 4 : 2); k++) if (feed[k] != null) text(c, feed[k], w / 2, (h > 500 ? 66 : 18) + k * 20 * g, 15 * g, alpha(feedCol[k], Math.min(1, feedT) * (1 - k * 0.22f)));
        if (quad[i] > 0) otext(c, "x3  " + (int) Math.ceil(quad[i]), w / 2, h * 0.24f, 30 * g, 0xFFD88CFF);
    }

    @Override
    public int result() {
        int b0 = 0;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) b0 = Math.max(b0, points(i));
        return b0;
    }

    @Override
    public String summary() {
        int b0 = 0;
        for (int i = 1; i < F; i++) if (frags[i] > frags[b0]) b0 = i;
        return Tr.f("BEST SHOT: #", name(b0)) + "  " + frags[b0];
    }

    @Override
    public int poster() {
        return 6;
    }

    @Override
    public boolean posing() {
        int m = 0;
        for (int j = 1; j < F; j++) if (dead[j] <= 0) {
            float d = dist(x[0], y[0], x[j], y[j]);
            if (d > 1.6f && d < 5 && Math.abs(adiff(ang(x[j] - x[0], y[j] - y[0]), a0[0])) < 0.42f && sees(x[0], y[0], x[j], y[j])) m++;
        }
        return m > 1 && dead[0] <= 0 && hurt[0] < 0.2f && ray(x[0], y[0], cos(a0[0]), sin(a0[0])) > 5;
    }
}
