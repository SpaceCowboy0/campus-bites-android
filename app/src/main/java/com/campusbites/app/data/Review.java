package com.campusbites.app.data;

public class Review {
    public final long id;
    public final long itemId;
    public final String reviewer;
    public final float rating;
    public final String comment;
    public final long createdAt;

    public Review(long id, long itemId, String reviewer, float rating, String comment, long createdAt) {
        this.id = id;
        this.itemId = itemId;
        this.reviewer = reviewer;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }
}
