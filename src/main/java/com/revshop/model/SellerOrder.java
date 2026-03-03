package com.revshop.model;

public class SellerOrder {
    private int orderId;
    private int productId;
    private int sellerId;
    private int quantity;
    private double priceAtPurchase;
    private double subtotal;
    private int userId;
    private String userName;
    private String userEmail;

    public SellerOrder() {}

    public SellerOrder(int orderId, int productId, int sellerId, int quantity,
                       double priceAtPurchase, double subtotal,
                       int userId, String userName, String userEmail) {
        this.orderId = orderId;
        this.productId = productId;
        this.sellerId = sellerId;
        this.quantity = quantity;
        this.priceAtPurchase = priceAtPurchase;
        this.subtotal = subtotal;
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
    }

    // getters and setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public int getSellerId() { return sellerId; }
    public void setSellerId(int sellerId) { this.sellerId = sellerId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPriceAtPurchase() { return priceAtPurchase; }
    public void setPriceAtPurchase(double priceAtPurchase) { this.priceAtPurchase = priceAtPurchase; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    @Override
    public String toString() {
        return String.format("Order %d | Product %d | Qty %d | Price %.2f | Subtotal %.2f | User %s (%d, %s)",
                orderId, productId, quantity, priceAtPurchase, subtotal,
                userName != null ? userName : "<unknown>", userId, userEmail != null ? userEmail : "");
    }
}
