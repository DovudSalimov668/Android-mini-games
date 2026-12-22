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

    protected void init() {
        limit = 120;
        fresh();
    }

    void fresh() {
        lot++;
        buyer = -1;
        show = 0;
        wait = 1.1f;
        mystery = chance(0.3f);
        prize = mystery ? ri(13) : 2 + ri(8);
        top = price = Math.min(99, (mystery ? 6 : prize) * 9 + 24);
        int rest = 0;
        for (int i = 0; i < n; i++) rest += coins[i];
        for (int i = 0; i < n; i++) {
            float worth = (mystery ? 6 : prize) * (rest / (Math.max(1, LOTS - lot + 1) * 5.4f));
            bid[i] = Math.min(coins[i], worth * rr(0.8f, 1.2f) + err(i, 14));
            if (lot == LOTS) bid[i] = coins[i];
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
        if (prize > 0) gain(i, prize, cx, cy - 130);
        else {
            fx.say(cx, cy - 130, "EMPTY!", 44, 0xFFFF8080);
            snd(Sfx.LOSE);
        }
        fx.burst(cx, cy, COL[i], 22, 380);
    }

    protected void bot(int i, float dt) {
        if (wait <= 0 && show <= 0 && price <= bid[i] && price <= coins[i]) botTap(i);
    }

    protected void update(float dt) {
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
        circ(c, x, y, r + 3, INK);
        circ(c, x, y, r, 0xFFE2A25B);
        circ(c, x, y, r * 0.84f, k % 3 == 0 ? 0xFFFF7FB8 : k % 3 == 1 ? 0xFF8A5236 : 0xFF9BE8D8);
        circ(c, x, y, r * 0.34f, INK);
        circ(c, x, y, r * 0.24f, CREAM);
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFFE8627C);
        stripes(c, W, H, 80, 0, 0xFFEE6F88);
        obox(c, cx - 190, cy - 92, cx + 190, cy + 112, 20, mystery && buyer < 0 ? 0xFF6A4FB3 : CREAM);
        if (mystery && buyer < 0) otext(c, "?", cx, cy + 8, 150, GOLD);
        else for (int k = 0; k < prize; k++) donut(c, cx - 140 + k % 5 * 70, cy - 48 + k / 5 * 62, 26, k);
        text(c, mystery ? buyer >= 0 ? "IT WAS " + prize + "!" : "MYSTERY BOX 0-12" : prize + " DONUTS", cx, cy + 142, 28, WHITE);
        float f = price / top;
        obox(c, cx - 200, ay + 78, cx + 200, ay + 98, 10, 0xFF9A3850);
        box(c, cx - 200, ay + 78, cx - 200 + 400 * Math.max(0.03f, f), ay + 98, 10, GOLD);
        otext(c, wait > 0 ? "LOT " + lot + " OF " + LOTS : Math.round(price) + " coins", cx, ay + 38, 52, WHITE);
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.72f), y = spawnY(i, 0.5f);
            shadow(c, x, y + 44, 42);
            critter(c, i, x, y, 42, clamp((cx - x) / 100, -1, 1), 0, buyer == i ? prize > 0 ? HAPPY : DIZZY : show > 0 && buyer >= 0 ? ANGRY : CALM);
            dot(c, x - 26, y + 72, 13, GOLD);
            otext(c, String.valueOf(coins[i]), x + 16, y + 72, 32, coins[i] >= price ? WHITE : 0xFFFFA8A8);
        }
    }
}
