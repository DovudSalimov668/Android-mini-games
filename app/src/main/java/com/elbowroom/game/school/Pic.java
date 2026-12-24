package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.Look;
import com.elbowroom.game.Scene;

/** Small pictures of things for the shop and the soup: about 100 units high, around x, y. */
final class Pic {
    private Pic() {}

    private static float cos(double a) {
        return (float) Math.cos(a);
    }

    private static float sin(double a) {
        return (float) Math.sin(a);
    }

    static void draw(Canvas c, int k, float x, float y, float s) {
        c.save();
        c.translate(x, y);
        c.scale(s, s);
        if (k >= 100) Look.draw(c, new Look((k * 5 + 3) % 14, k - 100, 0, 0, 0, 0, k % 12), 0, 2, 32, 0, 0, HAPPY);
        else thing(c, k);
        c.restore();
    }

    private static void thing(Canvas c, int k) {
        switch (k) {
            case 0: Scene.house(c, 0, 42, 0.95f, 0xFFFFD9A0, 0xFFE0604A, false); break;
            case 1: Scene.pine(c, 0, 40, 0.9f, 0xFF3F9A62, false); break;
            case 2: Scene.tree(c, 0, 42, 0.9f, 0xFF5FBF5A); break;
            case 3: Scene.palm(c, -8, 44, 0.85f); break;
            case 4: Scene.cactus(c, 0, 42, 1.1f); break;
            case 5:
                obox(c, -13, -4, 13, 40, 10, 0xFFFFF0D8);
                arc(c, 0, 4, 22, 180, 180, 48, INK);
                pie(c, 0, 4, 42, 180, 180, 0xFFE83A48);
                for (int e = -1; e <= 1; e++) circ(c, e * 22, -10 - (e == 0 ? 14 : 0), 6, WHITE);
                break;
            case 6:
                dot(c, 0, 0, 38, 0xFF3F9BFF);
                for (int e = 0; e < 3; e++) pie(c, 0, 0, 38, e * 120, 60, e == 0 ? 0xFFFFD23F : e == 1 ? 0xFFFF5F6D : WHITE);
                circ(c, 0, 0, 9, WHITE);
                break;
            case 7: star(c, 0, 0, 48, 0, INK); star(c, 0, 0, 41, 0, GOLD); break;
            case 8:
                dot(c, 0, 0, 38, 0xFFFFE9A0);
                circ(c, -12, -8, 8, 0x33A08030);
                circ(c, 12, 10, 11, 0x33A08030);
                circ(c, 10, -20, 5, 0x33A08030);
                break;
            case 9:
                for (int e = 0; e < 8; e++) line(c, cos(e * 0.785) * 34, sin(e * 0.785) * 34, cos(e * 0.785) * 48, sin(e * 0.785) * 48, 8, 0xFFFFA82E);
                dot(c, 0, 0, 27, 0xFFFFD23F);
                break;
            case 10: heart(c, 0, 0, 40, INK); heart(c, 0, 0, 35, 0xFFFF4F6D); break;
            case 11: goose(c, 0, 40, 34, 1, false); break;
            case 12:
                poly(c, INK, 24, 0, 52, -26, 52, 26);
                poly(c, 0xFFFF8A3A, 28, 0, 48, -18, 48, 18);
                oval(c, -6, 0, 40, 27, INK);
                oval(c, -6, 0, 36, 23, 0xFFFF9A4A);
                for (int e = 0; e < 3; e++) arc(c, -4 + e * 12, 0, 13, 110, 140, 3, 0xFFE8702E);
                circ(c, -26, -5, 5, WHITE);
                circ(c, -27, -5, 2.6f, INK);
                break;
            case 13: wear(c, 1, 0, 30, 54); break;
            case 14: Scene.cloud(c, 0, 10, 0.62f, 0xFFE6F2FF); break;
            case 15:
                float[] w = {-20, 0, 20, 0, 0, 48};
                opoly(c, 0xFFE8B064, 5, w, 3);
                dot(c, -13, -10, 17, 0xFFFF9FC4);
                dot(c, 13, -10, 17, 0xFFA8E8C8);
                dot(c, 0, -29, 17, 0xFFFFF0C8);
                break;
            case 16:
                ring(c, -20, 0, 17, 15, INK);
                ring(c, -20, 0, 17, 9, GOLD);
                line(c, -2, 0, 44, 0, 15, INK);
                line(c, -2, 0, 43, 0, 9, GOLD);
                for (int e = 0; e < 2; e++) obox(c, 24 + e * 13, 2, 32 + e * 13, 18, 2, GOLD);
                break;
            case 17:
                for (int e = -1; e <= 1; e += 2) {
                    float[] p = {e * 14, 8, e * 33, 34, e * 14, 28};
                    opoly(c, 0xFFFF5F5F, 4, p, 3);
                }
                poly(c, 0xFFFFA82E, -10, 32, 10, 32, 0, 52);
                float[] h = {0, -50, 16, -26, 16, 32, -16, 32, -16, -26};
                opoly(c, 0xFFF2F5FC, 4, h, 5);
                poly(c, 0xFFFF5F5F, 0, -47, 14, -26, -14, -26);
                circ(c, 0, -6, 9, INK);
                circ(c, 0, -6, 6.5f, 0xFF5FD0FF);
                break;
            case 18:
                dot(c, 0, 0, 40, 0xFFE0604A);
                circ(c, 0, 0, 31, WHITE);
                for (int e = 0; e < 12; e++) line(c, cos(e * 0.5236) * 25, sin(e * 0.5236) * 25, cos(e * 0.5236) * 29, sin(e * 0.5236) * 29, 2.4f, INK);
                line(c, 0, 0, 0, -21, 5, INK);
                line(c, 0, 0, 13, 7, 5, INK);
                break;
            case 19: {
                float[] p = {-42, 10, 40, -26, 42, 10, 42, 32, -42, 32};
                opoly(c, 0xFFFFD23F, 5, p, 5);
                poly(c, 0xFFFFE58A, -42, 10, 40, -26, 42, 10);
                circ(c, -14, 22, 6, 0xFFE0A41E);
                circ(c, 14, 18, 8, 0xFFE0A41E);
                circ(c, 32, 26, 4, 0xFFE0A41E);
                break;
            }
            case 20:
                obox(c, -42, 4, 42, 38, 7, 0xFFC98A5A);
                obox(c, -42, -14, 42, 12, 9, 0xFFFFB8DC);
                for (int e = -2; e <= 2; e++) circ(c, e * 18, 13, 8, 0xFFFFB8DC);
                for (int e = -1; e <= 1; e++) {
                    line(c, e * 22, -14, e * 22, -32, 6, e == 0 ? 0xFF5FC8FF : 0xFFFFE27A);
                    oval(c, e * 22, -38, 4, 7, 0xFFFFA22E);
                }
                break;
            case 21:
                pie(c, 0, -20, 50, 0, 180, INK);
                pie(c, 0, -18, 45, 0, 180, 0xFF3F9A4A);
                pie(c, 0, -18, 38, 0, 180, 0xFFE8FFD8);
                pie(c, 0, -18, 34, 0, 180, 0xFFFF5A5F);
                for (int e = 0; e < 5; e++) oval(c, -20 + e * 10, -6 + e % 2 * 10, 2.4f, 4, INK);
                break;
            case 22:
                line(c, 0, -26, 6, -44, 7, 0xFF6A4A2A);
                oval(c, 18, -38, 13, 7, 0xFF5FBF4A);
                dot(c, 0, 4, 35, 0xFFFF4F4F);
                break;
            case 23:
                oval(c, 0, 0, 46, 31, INK);
                oval(c, 0, 0, 42, 27, 0xFFFFE23F);
                circ(c, 41, 0, 7, 0xFFFFE23F);
                circ(c, -41, 0, 6, 0xFFFFE23F);
                oval(c, -12, -11, 16, 6, 0x88FFFFFF);
                break;
            case 24: {
                for (int e = -1; e <= 1; e++) line(c, -24, -22, -30 + e * 14 - 6, -46 + Math.abs(e) * 6, 9, 0xFF4FAE4A);
                float[] p = {-34, -14, -14, -32, 6, -16, 42, 40, -14, 8};
                opoly(c, 0xFFFF8A2E, 5, p, 5);
                for (int e = 0; e < 3; e++) line(c, -14 + e * 13, -4 + e * 13, -6 + e * 13, -10 + e * 13, 3, 0xFFD8661A);
                break;
            }
            case 25:
                line(c, 0, -30, 0, 34, 6, 0xFF6A5A80);
                arc(c, 8, 34, 8, 0, 180, 6, 0xFF6A5A80);
                pie(c, 0, 2, 47, 180, 180, INK);
                for (int e = 0; e < 4; e++) pie(c, 0, 0, 43, 180 + e * 45, 45, e % 2 == 0 ? 0xFFFF5F8A : 0xFFFFE27A);
                break;
            case 26: {
                float[] p = {-20, -44, 20, -44, 38, -4, -38, -4};
                line(c, 0, -4, 0, 34, 8, 0xFF8A6A4A);
                obox(c, -22, 32, 22, 42, 4, 0xFF8A6A4A);
                glow(c, 0, 6, 44, 0x88FFF0A0);
                opoly(c, 0xFFFFC93F, 5, p, 4);
                break;
            }
            case 27:
                obox(c, -40, -30, 40, 32, 5, 0xFF4F7BE8);
                obox(c, -35, -34, 0, 26, 3, 0xFFFFFBF0);
                obox(c, 0, -34, 35, 26, 3, 0xFFFFFBF0);
                for (int e = 0; e < 4; e++) for (int f = -1; f <= 1; f += 2) line(c, f * 18 - 11, -22 + e * 12, f * 18 + 11, -22 + e * 12, 3, 0xFFB8B0D0);
                break;
            case 28:
                dot(c, 0, 26, 25, WHITE);
                dot(c, 0, -8, 18, WHITE);
                dot(c, 0, -34, 13, WHITE);
                circ(c, -5, -37, 2, INK);
                circ(c, 5, -37, 2, INK);
                poly(c, 0xFFFF8A2E, 0, -34, 18, -31, 0, -29);
                line(c, -14, -22, 14, -22, 6, 0xFFE8344F);
                break;
            case 29:
                obox(c, -26, -26, 24, 4, 12, 0xFFFF5F6D);
                box(c, -20, -20, -3, -2, 4, 0xFFBFEFFF);
                box(c, 2, -20, 18, -2, 4, 0xFFBFEFFF);
                obox(c, -46, -4, 46, 22, 9, 0xFFFF5F6D);
                for (int e = -1; e <= 1; e += 2) {
                    circ(c, e * 25, 22, 13, INK);
                    circ(c, e * 25, 22, 6, 0xFFC9D2E6);
                }
                break;
            case 30: {
                line(c, 0, -46, 0, 12, 6, 0xFF8A5A34);
                float[] v = {4, -42, 38, 4, 4, 4}, u = {-4, -34, -30, 4, -4, 4}, b = {-46, 12, 46, 12, 30, 38, -30, 38};
                opoly(c, 0xFFFFF6E8, 4, v, 3);
                opoly(c, 0xFFFFE0E4, 4, u, 3);
                opoly(c, 0xFFB0703A, 5, b, 4);
                break;
            }
            case 31:
                obox(c, -36, -16, 36, 32, 8, 0xFFE8344F);
                for (int e = 0; e < 5; e++) line(c, -32 + e * 16, -10, -24 + e * 16 - e % 2 * 16 + 8, 26, 3.4f, 0xFFFFE27A);
                oval(c, 0, -16, 39, 14, INK);
                oval(c, 0, -16, 35, 10.5f, 0xFFFFF4DC);
                line(c, -8, -20, -38, -46, 6, 0xFFC98A52);
                line(c, 10, -20, 38, -46, 6, 0xFFC98A52);
                break;
            case 32:
                obox(c, -35, -14, 35, 36, 5, 0xFF9A6BFF);
                obox(c, -40, -26, 40, -8, 5, 0xFFB98CFF);
                rect(c, -6, -26, 6, 36, GOLD);
                for (int e = -1; e <= 1; e += 2) oval(c, e * 13, -34, 13, 8, GOLD);
                break;
            case 33: {
                line(c, -28, -44, -28, 44, 7, 0xFF8A6A4A);
                float[] p = {-25, -42, 40, -34, 26, -16, 40, 2, -25, 2};
                opoly(c, 0xFFFF5F5F, 4, p, 5);
                break;
            }
            case 34:
                line(c, -16, 16, 6, -38, 5, 0xFF4F8A3A);
                line(c, 20, 18, 6, -38, 5, 0xFF4F8A3A);
                oval(c, 22, -36, 17, 8, 0xFF5FBF4A);
                dot(c, -17, 20, 18, 0xFFD8203F);
                dot(c, 20, 22, 18, 0xFFE8304A);
                break;
            case 35:
                c.save();
                c.rotate(-38);
                obox(c, -34, -10, 30, 10, 2, 0xFFFFC93F);
                rect(c, -34, -3, 30, 3, 0xFFE8A41E);
                obox(c, -46, -10, -34, 10, 3, 0xFFFF8FA6);
                float[] p = {30, -10, 50, 0, 30, 10};
                opoly(c, 0xFFFFE8C8, 3, p, 3);
                circ(c, 45, 0, 4, INK);
                c.restore();
                break;
            case 36: cow(c, 0, 6, 33, CALM); break;
            case 37:
                for (int e = -2; e <= 2; e++) line(c, 0, -18, e * 12, -46 + Math.abs(e) * 6, 8, 0xFF4FAE4A);
                oval(c, 0, 14, 28, 34, INK);
                oval(c, 0, 14, 24, 30, 0xFFFFB92E);
                for (int e = -2; e <= 2; e++) {
                    line(c, e * 10 - 12, -8 + Math.abs(e) * 3, e * 10 + 12, 36 - Math.abs(e) * 4, 2.4f, 0xFFD88A1A);
                    line(c, e * 10 + 12, -8 + Math.abs(e) * 3, e * 10 - 12, 36 - Math.abs(e) * 4, 2.4f, 0xFFD88A1A);
                }
                break;
            case 38:
                arc(c, 2, -26, 48, 25, 118, 27, INK);
                arc(c, 2, -26, 48, 27, 114, 20, 0xFFFFE23F);
                break;
            default:
                line(c, 0, 0, 0, 46, 7, 0xFF4F9A3A);
                oval(c, 14, 28, 13, 6, 0xFF5FBF4A);
                for (int e = 0; e < 6; e++) dot(c, cos(e * 1.047) * 21, -14 + sin(e * 1.047) * 21, 13, 0xFFFF8AC0);
                dot(c, 0, -14, 12, 0xFFFFD23F);
        }
    }
}
