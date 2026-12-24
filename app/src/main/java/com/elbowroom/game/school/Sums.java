package com.elbowroom.game.school;

import com.elbowroom.game.Tr;

import java.util.Random;

/** Sums that fit a school year: 0 up to twenty, 1 up to a hundred, 2 the times table, 3 everything together. */
final class Sums {
    String text;
    int value;

    /** The value of an expression with brackets, or -1 when it does not come out even. */
    static int work(String s) {
        s = s.replace(" ", "");
        while (s.indexOf('(') >= 0) {
            int b = s.indexOf(')'), a = s.lastIndexOf('(', b), v = work(s.substring(a + 1, b));
            if (v < 0) return -1;
            s = s.substring(0, a) + v + s.substring(b + 1);
        }
        int sum = 0, sign = 1, k = 0;
        while (k < s.length()) {
            int part = 0;
            char op = '*';
            while (true) {
                int from = k;
                while (k < s.length() && Character.isDigit(s.charAt(k))) k++;
                int v = Integer.parseInt(s.substring(from, k));
                if (from > 0 && op == '/') {
                    if (v == 0 || part % v != 0) return -1;
                    part /= v;
                } else part = op == '*' && part == 0 && (from == 0 || "+−".indexOf(s.charAt(from - 1)) >= 0) ? v : part * v;
                if (k >= s.length() || "+−".indexOf(s.charAt(k)) >= 0) break;
                op = ":÷".indexOf(s.charAt(k++)) >= 0 ? '/' : '*';
            }
            sum += sign * part;
            if (k < s.length()) sign = s.charAt(k++) == '+' ? 1 : -1;
        }
        return sum;
    }

    static String times() {
        return Tr.ru ? " · " : " × ";
    }

    static String over() {
        return Tr.ru ? " : " : " ÷ ";
    }

    private static int r(Random q, int a, int b) {
        return a + q.nextInt(b - a + 1);
    }

    /** done: right answers so far, the sums grow with them. */
    static Sums of(Random q, int grade, int done) {
        Sums s = new Sums();
        int k = q.nextInt(100);
        if (grade == 0) s.add(q, done < 6 ? 10 : 20, 1, k < 50);
        else if (grade == 1) {
            if (k < 60) s.tens(q, done);
            else s.table(r(q, 2, done < 6 ? 3 : 5), r(q, 2, 9));
        } else if (grade == 2) {
            if (k < 55) s.table(r(q, 2, 9), r(q, 3, 9));
            else if (k < 82) s.share(r(q, 2, 9), r(q, 2, 9));
            else s.add(q, 100, 11, k < 91);
        } else if (k < 30) {
            int a = r(q, 12, 29), b = r(q, 3, 6);
            s.text = a + times() + b;
            s.value = a * b;
        } else if (k < 55) {
            int a = r(q, 3, 9), b = r(q, 3, 9), d = r(q, 4, 19);
            boolean plus = q.nextBoolean() || a * b < d;
            // The product comes first in the head, wherever it stands.
            s.text = plus && q.nextBoolean() ? d + " + " + a + times() + b : a + times() + b + (plus ? " + " : " − ") + d;
            s.value = a * b + (plus ? d : -d);
        } else if (k < 75) {
            int a = r(q, 2, 6);
            s.share(a, r(q, 11, 99 / a));
        }
        else {
            int a = r(q, 12, 49) * 10, b = r(q, 11, 48) * 10;
            boolean plus = k < 88;
            s.text = plus ? a + " + " + b : a + b + " − " + b;
            s.value = plus ? a + b : a;
        }
        return s;
    }

    /** Plus or minus with nothing above max. */
    private void add(Random q, int max, int least, boolean plus) {
        int sum = r(q, Math.max(2 * least, max / 2 - 2), max), a = r(q, least, sum - least);
        text = plus ? a + " + " + (sum - a) : sum + " − " + a;
        value = plus ? sum : sum - a;
    }

    /** Up to a hundred: first with round numbers, then across the ten. */
    private void tens(Random q, int done) {
        int a = r(q, 2, 8) * 10, b;
        if (done < 5) {
            a += r(q, 1, 5);
            b = q.nextBoolean() ? r(q, 1, 9 - a / 10) * 10 : r(q, 1, 4);
        } else {
            a = r(q, 15, 70);
            b = r(q, 6, 29);
        }
        boolean plus = q.nextBoolean();
        text = plus ? a + " + " + b : a + b + " − " + b;
        value = plus ? a + b : a;
    }

    void table(int a, int b) {
        text = a + times() + b;
        value = a * b;
    }

    private void share(int a, int b) {
        text = a * b + over() + a;
        value = b;
    }

    /** A few answers in random order, the right one among them; the wrong ones are typical slips. */
    static int[] choices(Random q, int value, int count) {
        int[] c = new int[count];
        int at = q.nextInt(count);
        for (int k = 0; k < count; k++) {
            if (k == at) {
                c[k] = value;
                continue;
            }
            boolean twin;
            int tries = 0;
            do {
                int slip = q.nextInt(5), d = slip < 2 ? 1 : slip == 2 ? 2 : value > 20 ? 10 : 3;
                c[k] = value + (q.nextBoolean() ? d : -d) + (++tries > 12 ? q.nextInt(9) - 4 : 0);
                twin = c[k] < 0 || c[k] == value;
                for (int j = 0; j < k; j++) twin |= c[j] == c[k];
            } while (twin);
        }
        return c;
    }
}
