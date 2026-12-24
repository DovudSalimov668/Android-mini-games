package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Draw a vegetable plot of the right size: area and perimeter. */
public class GardenPlot extends Quest {
    static final int CO = 13, RO = 8;
    static final float S = 26, GX = 124, GY = 78;
    final int[] area = new int[4], round = new int[4], ax = new int[4], ay = new int[4], bx = new int[4], by = new int[4];
    final boolean[] pull = new boolean[4], any = new boolean[4];

    protected void init() {
        theme = Scene.MEADOW;
        paper = 0xFFA8D878;
        desk = 0xFF5A7A3A;
        begin(80);
    }

    void ask(int i) {
        int w, h, l = lv(i), was = area[i] * 100 + round[i];
        do {
            w = 1 + ri(l == 0 ? 5 : 9);
            h = 1 + ri(l == 0 ? 3 : 7);
            area[i] = l == 1 && chance(0.45f) ? 0 : w * h;
            round[i] = l == 0 || l == 1 && area[i] > 0 ? 0 : 2 * (w + h);
        } while (w * h < 2 || area[i] * 100 + round[i] == was || l > 0 && w * h < 6);
        any[i] = pull[i] = false;
    }

    int wide(int i) {
        return Math.abs(ax[i] - bx[i]) + 1;
    }

    int high(int i) {
        return Math.abs(ay[i] - by[i]) + 1;
    }

    @Override
    void touch(int i, float x, float y) {
        if (x < GX - 14 || y < GY - 10) return;
        ax[i] = bx[i] = (int) clamp((x - GX) / S, 0, CO - 1);
        ay[i] = by[i] = (int) clamp((y - GY) / S, 0, RO - 1);
        pull[i] = any[i] = true;
        snd(Sfx.DIG);
    }

    @Override
    protected void move(int i, float x, float y) {
        if (!pull[i]) return;
        int p = (int) clamp((x - GX) / S, 0, CO - 1), q = (int) clamp((y - GY) / S, 0, RO - 1);
        if (p != bx[i] || q != by[i]) snd(Sfx.TICK);
        bx[i] = p;
        by[i] = q;
    }

    @Override
    protected void up(int i, float x, float y) {
        if (!pull[i]) return;
        pull[i] = false;
        if (open(i)) check(i);
    }

    private void check(int i) {
        int w = wide(i), h = high(i);
        if (w * h == 1) return;
        if ((area[i] == 0 || w * h == area[i]) && (round[i] == 0 || 2 * (w + h) == round[i])) {
            snd(Sfx.BUILD);
            win(i, GX + 170, GY + 90);
            return;
        }
        boolean byArea = area[i] > 0 && w * h != area[i];
        lose(i, byArea ? w + Sums.times() + h + " = " + w * h : "(" + w + " + " + h + ")" + Sums.times() + "2 = " + 2 * (w + h),
                byArea ? Tr.f("Area is length times width. We need #.", area[i]) : Tr.f("The perimeter is the way around: length plus width, times two. We need #.", round[i]));
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 2, 4.6f - sk[i] * 1.6f)) return;
        boolean ok = knows(i);
        for (int k = 0; k < 400; k++) {
            int w = 1 + ri(10), h = 1 + ri(7);
            if (ok && ((area[i] > 0 && w * h != area[i]) || (round[i] > 0 && 2 * (w + h) != round[i]))) continue;
            ax[i] = ri(CO - w + 1);
            ay[i] = ri(RO - h + 1);
            bx[i] = ax[i] + w - 1;
            by[i] = ay[i] + h - 1;
            any[i] = true;
            check(i);
            return;
        }
    }

    @Override
    protected int goal() {
        return 8;
    }

    @Override
    protected boolean pretty(int i) {
        return joy[i] > 0.3f && joy[i] < 0.7f && wide(i) * high(i) > 8;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFA8E07A, 0xFF6FB852);
        obox(c, GX - 8, GY - 8, GX + CO * S + 8, GY + RO * S + 8, 8, 0xFFB08050);
        for (int k = 0; k < CO * RO; k++) rect(c, GX + k % CO * S + 1, GY + k / CO * S + 1, GX + k % CO * S + S - 1, GY + k / CO * S + S - 1, (k % CO + k / CO) % 2 == 0 ? 0xFFC99A68 : 0xFFC08F5C);
        Scene.tree(c, 540, 316, 0.62f, 0xFF4FA84A);
    }

    protected void board(Canvas c, int i) {
        if (any[i]) {
            int l = Math.min(ax[i], bx[i]), t0 = Math.min(ay[i], by[i]), w = wide(i), h = high(i);
            float x = GX + l * S, y = GY + t0 * S;
            rect(c, x, y, x + w * S, y + h * S, 0xCC6A4428);
            for (int q = 0; q < h; q++) for (int p = 0; p < w; p++) {
                float cx0 = x + (p + 0.5f) * S, cy0 = y + (q + 0.5f) * S;
                if (joy[i] > 0) {
                    circ(c, cx0, cy0, 9 * Math.min(1, joy[i] * 5), 0xFFFF8A2E);
                    line(c, cx0, cy0 - 6, cx0 + 3, cy0 - 12, 3, 0xFF5FD05A);
                } else circ(c, cx0, cy0, 3, 0xFF8FDC6A);
            }
            frame(c, x, y, x + w * S, y + h * S, 3, 4, WHITE);
            otext(c, String.valueOf(w), x + w * S / 2, y - 9, 24, 0xFFFFE27A);
            otext(c, String.valueOf(h), x - 11, y + h * S / 2, 24, 0xFFFFE27A);
        }
        sign(c, MX, 36, 440, 54);
        String s = lv(i) == 0 ? Tr.f("A PLOT OF # SQUARES", area[i]) : round[i] == 0 ? Tr.f("AREA #", area[i]) : area[i] == 0 ? Tr.f("PERIMETER #", round[i]) : Tr.f("AREA #, PERIMETER #", area[i], round[i]);
        text(c, s, MX, 37, fit(s, 31, 410), 0xFF3A2A5E);
        text(c, "drag", 528, 110, 20, 0xFF2F5A24);
        text(c, "a plot", 528, 134, 20, 0xFF2F5A24);
        critter(c, i, 528, 188, 26, -1, 0, joy[i] > 0 ? HAPPY : CALM);
    }
}
