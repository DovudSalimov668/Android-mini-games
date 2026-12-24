package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A witch's kitchen of spelling: does the word need a soft sign, a hard sign, or nothing? */
public class MagicSign extends Lesson {
    static final String[] SIGN = {"Ь", "Ъ", "–"};
    static final int[] TINT = {0xFF5FD08A, 0xFFFF7A5A, 0xFFB9B4D8};
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], yes = new int[4], used = new int[4];
    final String[] word = new String[4], full = new String[4];
    final float[] pour = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.CAVE;
        paper = 0xFF5A4A8A;
        desk = 0xFF2F2350;
        limit = 75;
        for (int i = 0; i < n; i++) {
            bag[i] = new Bag(Words.SIGN[grade[i]].length);
            ask(i);
        }
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words.SIGN[grade[i]][at[i]].split("/");
        yes[i] = e[1].equals("ь") ? 0 : e[1].equals("ъ") ? 1 : 2;
        word[i] = e[0].replace('*', '_');
        full[i] = e[0].replace("*", yes[i] == 2 ? "" : e[1]);
        pour[i] = 0;
        stale[i] = false;
    }

    /** Why the word is written like that. */
    static String why(String gap, int yes, int grade) {
        int k = gap.indexOf('_');
        char p = gap.charAt(k - 1);
        boolean end = k == gap.length() - 1;
        if (yes == 1) return gap.startsWith("ад") || gap.startsWith("об_ект") ? "Ъ пишем и в некоторых иностранных словах: объект, адъютант." : "Ъ пишем после приставки на согласный перед Е, Ё, Ю, Я.";
        if (yes == 0) {
            if (grade == 3 && end) return gap.endsWith("еш_") || gap.endsWith("ёш_") || gap.startsWith("спиш") ? "Глагол с «ты» всегда с мягким знаком: ты читаешь." : gap.startsWith("настеж") ? "Наречие «настежь» пишем с мягким знаком." : gap.startsWith("береч") ? "Глагол «что делать?» на -чь пишем с Ь." : "Она моя: слова женского рода после шипящих пишем с Ь.";
            if (!end && "еёюяи".indexOf(gap.charAt(k + 1)) >= 0 && grade > 0) return "Разделительный Ь: в корне перед Е, Ё, Ю, Я, И. Здесь нет приставки.";
            return "Согласный перед ним мягкий, поэтому нужен Ь.";
        }
        if (grade == 3) return gap.startsWith("горяч") ? "Краткое прилагательное «какой?» – без мягкого знака." : "Он мой: слова мужского рода после шипящих пишем без Ь.";
        if (grade == 2) return "Перед гласными А, О, У, Э, И и перед согласными Ъ не пишем.";
        if (!end && (p == 'ч' || p == 'щ' || gap.charAt(k + 1) == 'ч' || gap.charAt(k + 1) == 'щ')) return "ЧК, ЧН, НЧ, ЩН, НЩ, ЧТ пишем без мягкого знака.";
        return "Согласный твёрдый, знак не нужен.";
    }

    float bx(int k) {
        return 192 + k * 159;
    }

    @Override
    protected void tapped(int i, float x, float y) {
        if (pour[i] > 0 || y < 196) return;
        int k = (int) clamp((x - 112) / 159, 0, 2);
        used[i] = k;
        if (k == yes[i]) {
            pour[i] = 0.01f;
            snd(Sfx.MAGIC);
            good(i, bx(k), 180);
            for (int q = 0; q < 3; q++) pop(i, MX + (q - 1) * 90, 130, TINT[k], 6);
        } else {
            snd(Sfx.SPLASH);
            bag[i].again(at[i]);
            bad(i, full[i], why(word[i], yes[i], grade[i]));
            stale[i] = true;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (pour[i] > 0 || !every(i, dt, 1.2f, 3.4f - sk[i] * 1.3f)) return;
        tapped(i, bx(knows(i) ? yes[i] : ri(3)), 260);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            if (stale[i] && card[i] <= 0) ask(i);
            if (pour[i] > 0) {
                pour[i] += dt * 1.3f;
                if (pour[i] > 1) ask(i);
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF6A56A8, 0xFF2F2458);
        java.util.Random r = new java.util.Random(5);
        for (int k = 0; k < 40; k++) star(c, -100 + r.nextFloat() * 800, r.nextFloat() * 190, 3 + r.nextFloat() * 4, r.nextFloat() * 3, 0x55FFF0A0);
        gbox(c, -500, 306, 1100, 800, 0, 0xFFA8754A, 0xFF6A4428);
        gbox(c, -500, 300, 1100, 314, 0, 0xFFD09A68, 0xFFA8754A);
    }

    protected void board(Canvas c, int i) {
        // the scroll
        obox(c, 146, 28, 556, 126, 8, 0xFFFFF0CC);
        for (int e = 0; e < 2; e++) obox(c, e == 0 ? 134 : 544, 18, e == 0 ? 158 : 568, 136, 11, 0xFFE8C48A);
        String fill = pour[i] > 0 ? yes[i] == 2 ? "" : SIGN[yes[i]].toLowerCase() : null;
        spell(c, word[i], MX, 78, 58, 360, 0xFF4A3020, pour[i] > 0 ? 0xFF2FA85A : 0xFFE8344F, -1, fill);
        text(c, "which sign is missing?", MX, 160, fit("which sign is missing?", 21, 420), 0xFFE0D0FF);
        for (int k = 0; k < 3; k++) {
            float x = bx(k), up = pour[i] > 0 && used[i] == k ? sin(Math.min(1, pour[i]) * 3.14f) * 24 : 0, y = 256 - up;
            oval(c, x, 306, 44, 8, 0x55100820);
            glow(c, x, y + 10, 62, alpha(TINT[k], 0.5f));
            obox(c, x - 13, y - 58, x + 13, y - 24, 5, light(TINT[k], 0.5f));
            obox(c, x - 11, y - 70, x + 11, y - 54, 4, 0xFFC98A52);
            dot(c, x, y + 8, 41, shade(TINT[k], 0.2f));
            pie(c, x, y + 8, 37, 0, 180, TINT[k]);
            oval(c, x, y + 8 + sin(time * 3 + k) * 1.5f, 37, 7, light(TINT[k], 0.3f));
            for (int q = 0; q < 3; q++) circ(c, x - 14 + q * 13, y + 30 - (time * 22 + q * 11) % 26, 3, 0x88FFFFFF);
            otext(c, SIGN[k], x, y + 8, 46, WHITE);
        }
    }
}
