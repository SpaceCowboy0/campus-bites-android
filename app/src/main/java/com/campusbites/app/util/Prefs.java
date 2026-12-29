package com.campusbites.app.util;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {

    private static final String FILE = "campus_bites_prefs";
    private static final String KEY_NAME = "student_name";
    private static final String KEY_ID = "student_id";

    private Prefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static String studentName(Context context) {
        return prefs(context).getString(KEY_NAME, "");
    }

    public static String studentId(Context context) {
        return prefs(context).getString(KEY_ID, "");
    }

    public static void saveStudent(Context context, String name, String id) {
        prefs(context).edit().putString(KEY_NAME, name).putString(KEY_ID, id).apply();
    }

    public static void saveName(Context context, String name) {
        prefs(context).edit().putString(KEY_NAME, name).apply();
    }
}
