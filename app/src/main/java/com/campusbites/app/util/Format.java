package com.campusbites.app.util;

import java.util.Locale;

public final class Format {

    private Format() {
    }

    public static String price(double value) {
        return String.format(Locale.US, "SAR %.2f", value);
    }
}
