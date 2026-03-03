package com.revshop.model;

import java.time.LocalDateTime;

public class Favorite {
    private int favoriteId;
    private int userId;
    private int productId;
    private LocalDateTime addedAt;

    public Favorite(int favoriteId, int userId, int productId, LocalDateTime addedAt) {
        this.favoriteId = favoriteId;
        this.userId = userId;
        this.productId = productId;
        this.addedAt = addedAt;
    }

    public int getFavoriteId() {
        return favoriteId;
    }

    public void setFavoriteId(int favoriteId) {
        this.favoriteId = favoriteId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    @Override
    public String toString() {
        return "Favorite{" +
                "favoriteId=" + favoriteId +
                ", userId=" + userId +
                ", productId=" + productId +
                ", addedAt=" + addedAt +
                '}';
    }
}
