package com.photoandvideoeditor.preference;

import android.content.Context;
import android.content.SharedPreferences;

public class Preference {

    private static final String QUSHOT = "QUSHOT";

    public static void setKeyboard(Context context, int i) {
        SharedPreferences.Editor edit = context.getSharedPreferences(QUSHOT, 0).edit();
        edit.putInt("height_of_keyboard", i);
        edit.apply();
    }

    public static int getKeyboard(Context context) {
        return context.getSharedPreferences(QUSHOT, 0).getInt("height_of_keyboard", -1);
    }

    public static void setHeightOfNotch(Context context, int i) {
        SharedPreferences.Editor edit = context.getSharedPreferences(QUSHOT, 0).edit();
        edit.putInt("height_of_notch", i);
        edit.apply();
    }

    public static int getHeightOfNotch(Context context) {
        return context.getSharedPreferences(QUSHOT, 0).getInt("height_of_notch", -1);
    }
}
