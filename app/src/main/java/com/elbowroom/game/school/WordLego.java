package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Words are built of bricks: prefix, root, suffix, ending. */
public class WordLego extends Quest {
    static final String[] NAME4 = {"ПРИСТАВКА", "КОРЕНЬ", "СУФФИКС", "ОКОНЧАНИЕ"}, WHY = {"Приставка стоит перед корнем и меняет смысл слова.", "Корень – общая часть родственных слов.", "Суффикс стоит после корня и образует новое слово.", "Окончание меняется, когда изменяешь слово. Оно стоит в конце."};
    static final int[] TINT = {0xFFFF8A5A, 0xFF4F9BFF, 0xFF5FC878, 0xFFFFC23F};
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], want = new int[4];
    final String[][] part = new String[4][];
    final int[][] kind = new int[4][];
    final boolean[][] found = new boolean[4][6];
    final float[] beat = new float[4];

    protected void init() {
        theme = Scene.ROOM;
        paper = 0xFFD8F0FF;
        desk = 0xFF3F6A9A;
        for (int i = 0; i < n; i++) bag[i] = new Bag(Words3.PARTS[lv(i)].length);
        begin(80);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String s = Words3.PARTS[lv(i)][at[i]];
        String[] p = s.split("(?<=-)|(?=[\\^=])");
        part[i] = new String[p.length];
        kind[i] = new int[p.length];
        for (int k = 0; k < p.length; k++) {
            kind[i][k] = p[k].endsWith("-") ? 0 : p[k].startsWith("^") ? 2 : p[k].startsWith("=") ? 3 : 1;
            part[i][k] = p[k].replaceAll("[-^=]", "").toLowerCase();
            found[i][k] = false;
        }
        next(i);
    }

    private boolean next(int i) {
        int left = 0;
        for (int k = 0; k < part[i].length; k++) if (!found[i][k]) left++;
        // two questions are enough for one word
        if (left == 0 || part[i].length - left >= 2) return false;
        int k;
        do k = ri(part[i].length); while (found[i][k]);
        want[i] = kind[i][k];
        return true;
    }

    String whole(int i) {
        String s = "";
        for (String p : part[i]) s += p;
        return s;
    }

    float size(int i) {
        int m = 0;
        for (String p : part[i]) m += p.length();
        return Math.min(50, 400f / (m * 0.62f + part[i].length * 0.62f));
    }

    float bw(int i, int k) {
        return width(part[i][k], size(i)) + size(i) * 0.6f;
    }

    float bx(int i, int k) {
        float all = 0, x = 0;
        for (int q = 0; q < part[i].length; q++) {
            if (q < k) x += bw(i, q);
            all += bw(i, q);
        }
        return MX - all / 2 + x + bw(i, k) / 2;
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 120) return;
        for (int k = 0; k < part[i].length; k++) if (Math.abs(x - bx(i, k)) <= bw(i, k) / 2) {
            if (found[i][k]) return;
            if (kind[i][k] == want[i]) {
                found[i][k] = true;
                beat[i] = 1;
                snd(Sfx.BUILD);
                if (next(i)) good(i, bx(i, k), 130);
                else win(i, bx(i, k), 130);
            } else {
                String s = "";
                for (int q = 0; q < part[i].length; q++) s += (q > 0 ? "-" : "") + part[i][q];
                String w = "";
                for (int q = 0; q < part[i].length; q++) if (kind[i][q] == want[i]) w = part[i][q];
                bag[i].again(at[i]);
                lose(i, s, NAME4[want[i]].charAt(0) + NAME4[want[i]].substring(1).toLowerCase() + ": «" + w + "». " + WHY[want[i]]);
            }
            return;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1.2f, 3 - sk[i])) return;
        int k = ri(part[i].length);
        if (knows(i)) for (int q = 0; q < part[i].length; q++) if (kind[i][q] == want[i] && !found[i][q]) k = q;
        touch(i, bx(i, k), 200);
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) beat[i] = Math.max(0, beat[i] - dt * 4);
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && part[i].length > 2 && beat[i] <= 0 && (found[i][0] || found[i][1]);
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFE8F6FF, 0xFFA8D0F0);
        obox(c, 116, 262, 586, 300, 6, 0xFF5FBF6A);
        for (int k = 0; k < 13; k++) obox(c, 126 + k * 36, 252, 146 + k * 36, 264, 3, 0xFF6FCF7A);
    }

    /** The marks that are used at school. */
    static void mark(Canvas c, int kind, float x, float y, float w, int col) {
        if (kind == 0) {
            line(c, x - w / 2, y, x + w / 2, y, 4, col);
            line(c, x + w / 2, y, x + w / 2, y + 10, 4, col);
        } else if (kind == 1) arc(c, x, y + w * 0.42f + 8, w * 0.6f, 225, 90, 4, col);
        else if (kind == 2) {
            line(c, x - w * 0.36f, y + 11, x, y - 4, 4, col);
            line(c, x, y - 4, x + w * 0.36f, y + 11, 4, col);
        } else frame(c, x - Math.min(16, w / 2), y - 5, x + Math.min(16, w / 2), y + 14, 2, 3.5f, col);
    }

    protected void board(Canvas c, int i) {
        sign(c, MX, 54, 420, 76);
        int k0 = joy[i] > 0 ? -1 : want[i];
        String s = k0 < 0 ? whole(i) : "где " + NAME4[k0].toLowerCase() + "?";
        text(c, s, 326, 55, fit(s, 36, 320), 0xFF3A2A5E);
        if (k0 >= 0) mark(c, k0, 520, 48, 46, 0xFFE8344F);
        float z = size(i);
        for (int k = 0; k < part[i].length; k++) {
            float x = bx(i, k), w = bw(i, k), y = 208 - (found[i][k] ? beat[i] * 10 : 0) - (joy[i] > 0 ? Math.abs(sin(joy[i] * 7 + k)) * 8 : 0);
            int col = found[i][k] ? TINT[kind[i][k]] : 0xFFB8C4DC;
            for (float q = x - w / 2 + 14; q < x + w / 2 - 6; q += 26) obox(c, q - 7, y - 50, q + 9, y - 38, 3, light(col, 0.15f));
            obox(c, x - w / 2 + 1, y - 42, x + w / 2 - 1, y + 42, 7, col);
            text(c, part[i][k], x, y + 1, z, 0xFF2A2048);
            if (found[i][k]) mark(c, kind[i][k], x, 134, w * 0.8f, 0xFFE8344F);
        }
    }
}
