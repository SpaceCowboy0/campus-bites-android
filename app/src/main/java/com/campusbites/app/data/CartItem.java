package com.campusbites.app.data;

public class CartItem {
    public final long itemId;
    public final String name;
    public final String category;
    public final double unitPrice;
    public final int quantity;

    public CartItem(long itemId, String name, String category, double unitPrice, int quantity) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public double lineTotal() {
        return unitPrice * quantity;
    }
}
