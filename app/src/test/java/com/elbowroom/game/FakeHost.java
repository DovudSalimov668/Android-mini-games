package com.elbowroom.game;

import android.graphics.Bitmap;

import java.util.HashMap;
import java.util.Map;

/** A phone made of two maps. */
class FakeHost implements Shell.Host {
    static {
        Match.quick = true;
    }

    final Map<String, Integer> numbers = new HashMap<>();
    final Map<String, String> texts = new HashMap<>();
    int asked = -1, picks;

    static FakeHost with(int humans, int bots) {
        FakeHost h = new FakeHost();
        h.numbers.put("humans", humans);
        h.numbers.put("bots", bots);
        return h;
    }

    @Override
    public int get(String key, int fallback) {
        return numbers.containsKey(key) ? numbers.get(key) : fallback;
    }

    @Override
    public void put(String key, int value) {
        numbers.put(key, value);
    }

    @Override
    public String text(String key, String fallback) {
        return texts.containsKey(key) ? texts.get(key) : fallback;
    }

    @Override
    public void text(String key, String fallback, String value) {
        texts.put(key, value);
    }

    @Override
    public Bitmap preview(int id) {
        return null;
    }

    @Override
    public void askName(int player, String now) {
        asked = player;
    }

    @Override
    public void pickSongs() {
        picks++;
    }
}
