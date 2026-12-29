package com.campusbites.app.util;

import com.campusbites.app.R;

public final class CategoryStyle {

    private CategoryStyle() {
    }

    public static int icon(String category) {
        if ("Snacks".equals(category)) {
            return R.drawable.ic_cat_snacks;
        }
        if ("Beverages".equals(category)) {
            return R.drawable.ic_cat_beverages;
        }
        if ("Desserts".equals(category)) {
            return R.drawable.ic_cat_desserts;
        }
        return R.drawable.ic_cat_meals;
    }

    public static int color(String category) {
        if ("Snacks".equals(category)) {
            return R.color.cat_snacks;
        }
        if ("Beverages".equals(category)) {
            return R.color.cat_beverages;
        }
        if ("Desserts".equals(category)) {
            return R.color.cat_desserts;
        }
        return R.color.cat_meals;
    }
}
