package com.campusbites.app.data;

public class FoodItem {
    public final long id;
    public final String name;
    public final String description;
    public final double price;
    public final int calories;
    public final String category;
    public final double avgRating;
    public final int reviewCount;

    public FoodItem(long id, String name, String description, double price, int calories,
                    String category, double avgRating, int reviewCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.calories = calories;
        this.category = category;
        this.avgRating = avgRating;
        this.reviewCount = reviewCount;
    }
}
