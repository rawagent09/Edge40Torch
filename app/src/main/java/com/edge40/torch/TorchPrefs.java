package com.edge40.torch;

import android.content.Context;
import android.content.SharedPreferences;

public final class TorchPrefs {

    private static final String PREF_NAME = "edge40_torch_prefs";
    private static final String KEY_LEVEL = "brightness_level";
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 9;
    public static final int DEFAULT_LEVEL = 5;

    private TorchPrefs() {}

    public static int getLevel(Context context) {
        SharedPreferences prefs =
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int saved = prefs.getInt(KEY_LEVEL, DEFAULT_LEVEL);
        return Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, saved));
    }

    public static void setLevel(Context context, int level) {
        int clamped = Math.max(MIN_LEVEL, Math.min(MAX_LEVEL, level));
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_LEVEL, clamped)
            .apply();
    }
}
