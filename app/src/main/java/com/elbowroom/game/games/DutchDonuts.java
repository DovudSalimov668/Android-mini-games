package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A falling-price auction. Wait for a bargain, or grab the box before someone else does. */
public class DutchDonuts extends MiniGame {
    final int[] coins = {100, 100, 100, 100};
    final float[] bid = new float[4];
    int lot, prize, buyer = -1, sum;
    boolean mystery;
    float price, top, show, wait;
    static final int LOTS = 8;
    /** 0 plain, 1 golden (double), 2 rotten (costs three donuts). */
    int sort;
    float thump;

    protected void init() {
        theme = Scene.STAGE;
        limit = 120;
        fresh();
    }

    void fresh() {
        lot++;
        buyer = -1;
        show = 0;
        wait = 1.1f;
        mystery = chance(0.3f);
        sort = lot > 1 && chance(0.25f) ? 1 : lot > 2 && chance(0.16f) ? 2 : 0;
        if (sort == 2) mystery = false;
        prize = mystery ? ri(13) : 2 + ri(8);
        if (sort == 1 && !mystery) prize = Math.min(9, prize) * 2;
        if (sort == 2) prize = -3;
        top = price = Math.min(99, Math.abs(mystery ? 6 : prize) * 9 + 24);
        int rest = 0;
        for (int i = 0; i < n; i++) rest += coins[i];
        for (int i = 0; i < n; i++) {
            if (sort == 2) {
                bid[i] = chance((1 - sk[i]) * 0.3f) ? rr(2, 9) : -1;
                continue;
            }
            float worth = (mystery ? 6 : prize) * (rest / (Math.max(1, LOTS - lot + 1) * 5.4f));
            bid[i] = Math.min(coins[i], worth * rr(0.8f, 1.2f) + err(i, 14));
            if (lot == LOTS && sort != 2) bid[i] = coins[i];
        }
    }

    protected void press(int i) {
        if (wait > 0 || show > 0) return;
        int p = Math.round(price);
        if (p > coins[i]) {
            fx.say(spawnX(i, 0.72f), spawnY(i, 0.5f) - 60, "TOO POOR", 24, 0xFFFF8080);
            snd(Sfx.BUZZ);
            return;
        }
        coins[i] -= p;
        buyer = i;
        show = 1.7f;
        thump = 1;
        fx.shake = 6;
        snd(Sfx.CHOP);
        if (prize > 0) {
            gain(i, prize, cx, cy - 130);
            snd(Sfx.TILL);
        } else if (prize < 0) {
            gain(i, prize, cx, cy - 130);
            snd(Sfx.BURP);
        } else {
            fx.say(cx, cy - 130, "EMPTY!", 44, 0xFFFF8080);
            snd(Sfx.LOSE);
        }
        fx.burst(cx, cy, COL[i], 22, 380);
    }

    protected void bot(int i, float dt) {
        if (wait <= 0 && show <= 0 && price <= bid[i] && price <= coins[i]) botTap(i);
    }

    protected void update(float dt) {
        thump = Math.max(0, thump - dt * 4);
        if (wait > 0) {
            wait -= dt;
            return;
        }
        if (show > 0) {
            show -= dt;
            if (show <= 0) {
                if (lot >= LOTS) finish();
                else fresh();
            }
            return;
        }
        float b = price;
        price -= top / 5.2f * dt;
        if ((int) (b / 5) != (int) (price / 5)) snd(Sfx.TICK);
        if (price <= 0) {
            price = 0;
            show = 1.2f;
            fx.say(cx, cy - 130, "UNSOLD", 40, WHITE);
        }
    }

    protected void ending() {
        // Ten coins left over buy a consolation crumb, enough to break ties.
        for (int i = 0; i < n; i++) score[i] += coins[i] * 0.004f;
    }

    void donut(Canvas c, float x, float y, float r, int k) {
        int ic = sort == 2 ? 0xFF8FA86A : sort == 1 ? GOLD : k % 3 == 0 ? 0xFFFF7FB8 : k % 3 == 1 ? 0xFF8A5236 : 0xFF8FE8D8;
        shadow(c, x, y + r, r);
        dot(c, x, y, r, 0xFFE8B06A);
        ring(c, x, y - 1, r * 0.6f, r * 0.5f, ic);
        arc(c, x, y - 1, r * 0.62f, 200, 70, r * 0.16f, 0x88FFFFFF);
        circ(c, x, y, r * 0.3f, 0xFF7A4A28);
        circ(c, x, y + 1, r * 0.22f, 0xFFF3E2BE);
        for (int q = 0; q < 6; q++) if (sort != 2) circ(c, x + cos(q * 1.05f + k) * r * 0.62f, y - 1 + sin(q * 1.05f + k) * r * 0.62f, r * 0.08f, q % 2 == 0 ? WHITE : 0xFF5FD4FF);
        if (sort == 2) for (int q = 0; q < 2; q++) circ(c, x + sin(time * 4 + q * 3 + k) * r, y - r + cos(time * 5 + q * 2) * r * 0.6f, 3, INK);
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        glow(c, cx, cy, 420, 0x55FFE9B0);
        obox(c, cx - 250, cy + 96, cx + 250, cy + 240, 12, 0xFFB5723A);
        gbox(c, cx - 236, cy + 110, cx + 236, cy + 232, 6, 0xFFA8622E, 0xFF7A4520);
        obox(c, cx - 272, cy + 80, cx + 272, cy + 104, 8, 0xFFD9A36A);
        for (int i = 0; i < n; i++) oval(c, spawnX(i, 0.72f), spawnY(i, 0.5f) + 46, 78, 26, alpha(COL[i], 0.7f));
    }

    public void draw(Canvas c) {
        boolean sealed = mystery && buyer < 0;
        if (sort == 1) glow(c, cx, cy, 330, alpha(GOLD, 0.6f + 0.2f * sin(time * 5)));
        c.save();
        c.translate(0, -thump * 10);
        if (sealed) {
            obox(c, cx - 150, cy - 118, cx + 150, cy + 82, 14, 0xFF8A6AE0);
            gbox(c, cx - 18, cy - 118, cx + 18, cy + 80, 0, 0xFFFFF0A0, GOLD);
            obox(c, cx - 164, cy - 132, cx + 164, cy - 94, 10, 0xFF9F82F0);
            for (int s = -1; s <= 1; s += 2) oval(c, cx + s * 34, cy - 146, 32, 18, GOLD);
            otext(c, "?", cx, cy + 4, 130, WHITE);
        } else {
            obox(c, cx - 194, cy - 122, cx + 194, cy + 82, 18, 0xFFFFF6E4);
            int m = Math.abs(prize), per = m > 10 ? 6 : 5;
            float r = m > 12 ? 24 : 28;
            for (int k = 0; k < m; k++) donut(c, cx - (Math.min(m, per) - 1) * r * 1.13f + k % per * r * 2.26f, cy - 66 + k / per * r * 2.2f, r, k);
        }
        c.restore();
        String label = sealed ? sort == 1 ? "GOLDEN MYSTERY BOX" : "MYSTERY BOX 0-12" : mystery ? Tr.f("IT WAS #!", prize) : sort == 2 ? "ROTTEN! DO NOT BUY" : Tr.f(sort == 1 ? "# GOLDEN DONUTS" : "# DONUTS", Math.abs(prize));
        otext(c, label, cx, cy + 146, 30, sort == 1 ? GOLD : sort == 2 ? 0xFFB9F27A : WHITE);
        float f = price / top;
        obox(c, cx - 206, ay + 78, cx + 206, ay + 102, 12, 0xFF3A2558);
        gbox(c, cx - 202, ay + 81, cx - 202 + 404 * Math.max(0.04f, f), ay + 98, 9, 0xFFFFF0A0, 0xFFFFA92E);
        banner(c, wait > 0 ? Tr.f("LOT # OF #", lot, LOTS) : Tr.f("# coins", Math.round(price)), ay + 38, 54, wait > 0 ? WHITE : GOLD);
        // the hammer
        float ham = -28 + thump * 62;
        c.save();
        c.rotate(ham, cx + 306, cy + 110);
        line(c, cx + 306, cy + 110, cx + 306, cy + 26, 13, INK);
        line(c, cx + 306, cy + 110, cx + 306, cy + 26, 7, 0xFFD9A36A);
        obox(c, cx + 266, cy, cx + 346, cy + 34, 8, 0xFFB5723A);
        c.restore();
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.72f), y = spawnY(i, 0.5f), q = buyer == i ? thump * 0.16f : 0;
            shadow(c, x, y + 44, 46);
            critter(c, i, x, y, 44, clamp((cx - x) / 100, -1, 1), 0, buyer == i ? prize > 0 ? HAPPY : DIZZY : show > 0 && buyer >= 0 ? ANGRY : CALM, 1 + q, 1 - q, 0);
            obox(c, x - 46, y + 58, x + 46, y + 90, 14, 0xFF3A2558);
            dot(c, x - 27, y + 73, 11, GOLD);
            text(c, String.valueOf(coins[i]), x + 13, y + 73, 27, coins[i] >= price ? WHITE : 0xFFFFA8A8);
        }
    }
}
