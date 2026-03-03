package com.revshop.model;

import com.revshop.enums.ProductStatus;
import com.revshop.model.Category;

import java.time.LocalDateTime;

public class Product {
    private int productId;
    private int sellerId;
    private int categoryId;
    private Category category; // reference to full category object
    private String productName;
    private int quantity;
    private double productPrice;
    private double discount;
    private String description;

    private ProductStatus status;
    private int inventoryThreshold;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    public Product(){}
    public Product(int productId, int sellerId, int categoryId, String productName, int quantity, double productPrice, double discount, String description, ProductStatus status, int inventoryThreshold, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.productId = productId;
        this.sellerId = sellerId;
        this.categoryId = categoryId;

        this.productName = productName;
        this.quantity = quantity;
        this.productPrice = productPrice;
        this.discount = discount;
        this.description = description;

        this.status = status;
        this.inventoryThreshold=inventoryThreshold;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getInventoryThreshold() {
        return inventoryThreshold;
    }

    public void setInventoryThreshold(int inventoryThreshold) {
        this.inventoryThreshold = inventoryThreshold;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getSellerId() {
        return sellerId;
    }

    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
        if (category != null) {
            this.categoryId = category.getCategoryId();
        }
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quanity) {
        this.quantity = quanity;
    }

    public double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }



    public ProductStatus getStatus() {
        return status;
    }

    public void setStatus(ProductStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", sellerId=" + sellerId +
                ", categoryId=" + categoryId +
                ", productName='" + productName + '\'' +
                ", quanity=" + quantity +
                ", productPrice=" + productPrice +
                ", discount=" + discount +
                ", description='" + description + '\'' +

                ", status=" + status +
                ", Inventory Threshold="+inventoryThreshold+
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
