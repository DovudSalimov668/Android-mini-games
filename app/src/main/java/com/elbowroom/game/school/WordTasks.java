package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Little stories with numbers. Which sum tells the same story? */
public class WordTasks extends Quest {
    final String[] text = new String[4], why = new String[4];
    final String[][] opt = new String[4][3];
    final int[] yes = new int[4], value = new int[4], pic = new int[4], hit = {-1, -1, -1, -1};

    protected void init() {
        theme = Scene.FAIR;
        paper = 0xFFFFF4DC;
        desk = 0xFF8A5AA8;
        span = 1.5f;
        begin(120);
    }

    private static String p(int k, String a, String b, String c) {
        return Quest.many(k, a, b, c);
    }

    private void set(int i, int picture, String ru, String en, String good, int v, String bad1, String bad2, String rule) {
        text[i] = Tr.ru ? ru : en;
        pic[i] = picture;
        value[i] = v;
        why[i] = rule;
        int s = ri(3);
        yes[i] = s;
        opt[i][s] = good;
        opt[i][(s + 1) % 3] = bad1;
        opt[i][(s + 2) % 3] = bad2;
    }

    void ask(int i) {
        String was = text[i], t = Sums.times(), d = Sums.over();
        int g = grade[i];
        do {
            int a = 2 + ri(8), b = 2 + ri(8), m = Math.max(a, b) + 1, s = Math.min(a, b), k;
            if (g < 2) {
                k = ri(g == 0 ? 4 : 6);
                int x = g == 0 ? a + b : 20 + ri(40), y = g == 0 ? s : 5 + ri(14);
                if (k == 0) set(i, 22, "У лисы " + p(x, "яблоко", "яблока", "яблок") + ". Ей дали ещё " + y + ". Сколько яблок стало?", "The fox has " + x + " apples and gets " + y + " more. How many now?", x + " + " + y, x + y, x + " − " + y, y + " + " + y, "Got more: add.");
                else if (k == 1) set(i, 6, "На поле " + p(x, "мяч", "мяча", "мячей") + ". " + y + " из них унесли. Сколько осталось?", "There were " + x + " balls. " + y + " were taken away. How many are left?", x + " − " + y, x - y, x + " + " + y, y + " + " + y, "Taken away: subtract.");
                else if (k == 2) set(i, 7, "У кота " + p(x, "звезда", "звезды", "звёзд") + ", у енота на " + y + " меньше. Сколько у енота?", "The cat has " + x + " stars, the raccoon " + y + " less. How many has the raccoon?", x + " − " + y, x - y, x + " + " + y, x + " + " + x, "\"Less by\" means: subtract.");
                else if (k == 3) set(i, 39, "На клумбе " + p(x, "роза", "розы", "роз") + " и " + p(y, "тюльпан", "тюльпана", "тюльпанов") + ". Сколько всего цветов?", x + " roses and " + y + " tulips. How many flowers together?", x + " + " + y, x + y, x + " − " + y, x + " + " + x, "Together: add.");
                else if (k == 4) set(i, 35, "В коробке " + p(a, "карандаш", "карандаша", "карандашей") + ". Сколько карандашей в 3 коробках?", "There are " + a + " pencils in a box. How many in 3 boxes?", a + t + 3, a * 3, a + " + 3", a + 3 + " − 3", "The same number several times: multiply.");
                else set(i, 2, "Дуб старше берёзы на " + p(y, "год", "года", "лет") + ". Дубу " + p(x, "год", "года", "лет") + ". Сколько лет берёзе?", "The oak is " + x + " years old, the birch is " + y + " years younger. How old is the birch?", x + " − " + y, x - y, x + " + " + y, y + " + " + y, "\"Younger by\" means: subtract.");
            } else if (g == 2) {
                k = ri(12);
                int c = a * b;
                if (k == 0) set(i, 35, "В одной коробке " + p(a, "карандаш", "карандаша", "карандашей") + ". Сколько карандашей в " + b + " таких коробках?", "One box holds " + a + " pencils. How many are in " + b + " boxes?", a + t + b, c, a + " + " + b, c + d + a, "The same number several times: multiply.");
                else if (k == 1) set(i, 15, p(c, "конфету", "конфеты", "конфет") + " разложили поровну в " + p(a, "пакет", "пакета", "пакетов") + ". Сколько конфет в каждом?", c + " sweets go into " + a + " bags, the same in each. How many in one bag?", c + d + a, b, c + " − " + a, c + t + a, "Shared equally: divide.");
                else if (k == 2) set(i, 7, "У совы " + p(a, "значок", "значка", "значков") + ", а у волка в " + p(b, "раз", "раза", "раз") + " больше. Сколько у волка?", "The owl has " + a + " badges, the wolf " + b + " times as many. How many has the wolf?", a + t + b, c, a + " + " + b, c + " − " + a, "\"Times as many\": multiply.");
                else if (k == 3) set(i, 34, "У панды " + p(a, "вишня", "вишни", "вишен") + ", а у ёжика на " + b + " больше. Сколько у ёжика?", "The panda has " + a + " cherries, the hedgehog " + b + " more. How many has the hedgehog?", a + " + " + b, a + b, a + t + b, a + b + " − " + b, "\"More by\" means: add.");
                else if (k == 4) set(i, 27, "В шкафу " + p(c, "книга", "книги", "книг") + ", а на столе в " + p(a, "раз", "раза", "раз") + " меньше. Сколько на столе?", "There are " + c + " books in the cupboard and " + a + " times fewer on the table. How many are on the table?", c + d + a, b, c + " − " + a, c + t + a, "\"Times fewer\": divide.");
                else if (k == 5) set(i, 27, "Тетрадь стоит " + p(a, "рубль", "рубля", "рублей") + ". Сколько стоят " + p(b, "тетрадь", "тетради", "тетрадей") + "?", "A notebook costs " + a + " coins. What do " + b + " notebooks cost?", a + t + b, c, a + " + " + b, c + d + b, "Price times number is the cost.");
                else if (k == 6) set(i, 35, "За " + p(a, "одинаковую ручку", "одинаковые ручки", "одинаковых ручек") + " заплатили " + p(c, "рубль", "рубля", "рублей") + ". Сколько стоит одна?", a + " pens of the same kind cost " + c + " coins. What does one cost?", c + d + a, b, c + " − " + a, c + t + a, "Cost divided by number is the price.");
                else if (k == 7) set(i, 18, "Во сколько раз " + c + " больше, чем " + a + "?", "How many times is " + c + " bigger than " + a + "?", c + d + a, b, c + " − " + a, c + " + " + a, "\"How many times bigger\": divide.");
                else if (k == 8) set(i, 18, "На сколько " + c + " больше, чем " + a + "?", "By how much is " + c + " bigger than " + a + "?", c + " − " + a, c - a, c + d + a, c + " + " + a, "\"By how much\": subtract.");
                else if (k == 9) set(i, 0, "Длина сада " + m + "\u00a0м, ширина " + s + "\u00a0м. Найди площадь.", "A garden is " + m + " m long and " + s + " m wide. Find its area.", m + t + s, m * s, "(" + m + " + " + s + ")" + t + 2, m + " + " + s, "Area is length times width.");
                else if (k == 10) set(i, 0, "Длина сада " + m + "\u00a0м, ширина " + s + "\u00a0м. Сколько метров забора нужно вокруг?", "A garden is " + m + " m long and " + s + " m wide. How long is the fence around it?", "(" + m + " + " + s + ")" + t + 2, 2 * (m + s), m + t + s, m + " + " + s, "The perimeter is length plus width, times two.");
                else set(i, 29, "Нужно перевезти " + p(c, "пассажира", "пассажиров", "пассажиров") + ", по " + a + " в машине. Сколько машин нужно?", c + " passengers take cars, " + a + " in each. How many cars are needed?", c + d + a, b, c + " − " + a, c + t + a, "How many times it fits: divide.");
            } else {
                k = ri(8);
                int e = 5 + ri(20), big = a * b + 5 + ri(30), q = 2 + ri(4), x = q * (2 + ri(5)), y = q * (2 + ri(5));
                if (k == 0) set(i, 27, "Купили " + p(a, "тетрадь", "тетради", "тетрадей") + " по " + p(b, "рублю", "рубля", "рублей") + " и ручку за " + p(e, "рубль", "рубля", "рублей") + ". Сколько заплатили?", a + " notebooks at " + b + " coins and a pen for " + e + ". How much is it?", a + t + b + " + " + e, a * b + e, a + " + " + b + " + " + e, a + t + "(" + b + " + " + e + ")", "First the notebooks, then add the pen.");
                else if (k == 1) set(i, 20, "Было " + p(big, "рубль", "рубля", "рублей") + ". Купили " + p(a, "пирожок", "пирожка", "пирожков") + " по " + p(b, "рублю", "рубля", "рублей") + ". Сколько денег осталось?", "There were " + big + " coins. " + a + " pies cost " + b + " each. How much is left?", big + " − " + a + t + b, big - a * b, "(" + big + " − " + a + ")" + t + b, big + " − " + a + " − " + b, "First find the cost, then subtract it.");
                else if (k == 2) set(i, 15, "Смешали " + p(x, "красную конфету", "красные конфеты", "красных конфет") + " и " + p(y, "синюю", "синие", "синих") + " и разложили поровну на " + p(q, "тарелку", "тарелки", "тарелок") + ". Сколько на каждой?", x + " red and " + y + " blue sweets are shared equally on " + q + " plates. How many on each?", "(" + x + " + " + y + ")" + d + q, (x + y) / q, x + " + " + y + d + q, "(" + x + " + " + y + ")" + t + q, "First all together, then divide.");
                else if (k == 3) set(i, 29, "Машина едет " + 10 * (4 + a) + "\u00a0км в час. Сколько километров она проедет за " + p(b, "час", "часа", "часов") + "?", "A car drives " + 10 * (4 + a) + " km an hour. How far does it get in " + b + " hours?", 10 * (4 + a) + t + b, 10 * (4 + a) * b, 10 * (4 + a) + " + " + b, 10 * (4 + a) + d + b, "Distance is speed times time.");
                else if (k == 4) set(i, 6, "В " + p(a, "коробке", "коробках", "коробках") + " по " + p(b, "мячу", "мяча", "мячей") + ". " + s + " из них отдали. Сколько осталось?", a + " boxes with " + b + " balls each. " + s + " balls are given away. How many are left?", a + t + b + " − " + s, a * b - s, a + t + "(" + b + " − " + s + ")", a + " + " + b + " − " + s, "First all the balls, then subtract.");
                else if (k == 5) set(i, 22, "Собрали " + p(a, "корзину", "корзины", "корзин") + " по " + b + "\u00a0кг яблок и " + p(s, "корзину", "корзины", "корзин") + " по " + m + "\u00a0кг груш. Сколько килограммов всего?", a + " baskets with " + b + " kg of apples and " + s + " baskets with " + m + " kg of pears. How many kg together?", a + t + b + " + " + s + t + m, a * b + s * m, "(" + a + " + " + s + ")" + t + "(" + b + " + " + m + ")", a + " + " + b + " + " + s + " + " + m, "Work out both kinds, then add.");
                else if (k == 6) set(i, 30, "Корабль прошёл " + 20 * a * b + "\u00a0км за " + p(a, "час", "часа", "часов") + ". С какой скоростью он шёл?", "A ship made " + 20 * a * b + " km in " + a + " hours. How fast was it?", 20 * a * b + d + a, 20 * b, 20 * a * b + t + a, 20 * a * b + " − " + a, "Speed is distance divided by time.");
                else set(i, 0, "Площадь комнаты " + m * s + " кв.\u00a0м, ширина " + s + "\u00a0м. Найди длину.", "A room has " + m * s + " square metres and is " + s + " m wide. How long is it?", m * s + d + s, m, m * s + " − " + s, m * s + t + s, "Length is area divided by width.");
            }
        } while (text[i].equals(was) || value[i] < 0 || twice(i));
        hit[i] = -1;
    }

    /** Two options that say the same, or a wrong one that gives the right number by chance. */
    private boolean twice(int i) {
        for (int k = 0; k < 3; k++) {
            if (k != yes[i] && Sums.work(opt[i][k]) == value[i]) return true;
            for (int j = 0; j < k; j++) if (opt[i][j].equals(opt[i][k])) return true;
        }
        return false;
    }

    static float oy(int k) {
        return 200 + k * 50;
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 176) return;
        int k = (int) clamp((y - 176) / 50, 0, 2);
        hit[i] = k;
        if (k == yes[i]) win(i, 440, 150);
        else lose(i, opt[i][yes[i]] + " = " + value[i], Tr.t(why[i]));
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 4, 8.5f - sk[i] * 2.5f)) return;
        touch(i, MX, oy(knows(i) ? yes[i] : ri(3)));
    }

    @Override
    protected int goal() {
        return 6;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int r = -8; r < 20; r++) line(c, -500, 10 + r * 30, 1100, 10 + r * 30, 1.5f, 0x55B09AD8);
        for (int k = 0; k < 10; k++) star(c, -30 + k * 74, 24 + k * 97 % 300, 8, k, 0x33FFB02E);
    }

    protected void board(Canvas c, int i) {
        obox(c, 118, 16, 584, 162, 16, WHITE);
        Pic.draw(c, pic[i], 536, 90, 0.78f);
        float size = text[i].length() > 95 ? 20 : text[i].length() > 70 ? 22 : 25;
        para(c, text[i], 304, text[i].length() > 60 ? 42 : 58, size, 340, 0xFF3A2A5E);
        for (int k = 0; k < 3; k++) {
            boolean ok = joy[i] > 0 && k == yes[i];
            String s = opt[i][k] + (ok ? " = " + value[i] : "");
            slab(c, 150, oy(k) - 22, 552, oy(k) + 20, 12, 5, ok ? 0xFF4FD07A : joy[i] > 0 ? 0xFFB8B0CC : new int[]{0xFF7F8FE8, 0xFFE88A5A, 0xFF4FB8A8}[k]);
            otext(c, s, MX, oy(k) - 1, fit(s, 29, 380), WHITE);
        }
    }
}
