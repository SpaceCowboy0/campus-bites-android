package com.campusbites.app.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class TimeUtils {

    public static final int OPEN_HOUR = 8;
    public static final int CLOSE_HOUR = 16;

    private TimeUtils() {
    }

    public static List<String> timeSlots() {
        List<String> slots = new ArrayList<>();
        for (int h = OPEN_HOUR; h < CLOSE_HOUR; h++) {
            slots.add(String.format(Locale.US, "%02d:00", h));
            slots.add(String.format(Locale.US, "%02d:30", h));
        }
        return slots;
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String displayDate(String dbDate) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dbDate);
            return new SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(d);
        } catch (ParseException e) {
            return dbDate;
        }
    }

    public static String displayTime(String hhmm) {
        try {
            Date d = new SimpleDateFormat("HH:mm", Locale.US).parse(hhmm);
            return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(d);
        } catch (ParseException e) {
            return hhmm;
        }
    }

    public static String displayShortDate(long millis) {
        return new SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(new Date(millis));
    }

    public static long toMillis(String date, String time) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(date + " " + time);
            return d == null ? 0 : d.getTime();
        } catch (ParseException e) {
            return 0;
        }
    }
}
