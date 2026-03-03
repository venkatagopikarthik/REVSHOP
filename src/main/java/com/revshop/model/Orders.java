package com.revshop.model;

import com.revshop.enums.OrderStatus;

import java.time.LocalDateTime;

public class Orders {
    private  int orderId;
    private int userId;
    private LocalDateTime orders_at;
    private double totalAmount;
    private String shippingAddress;
    private String billingAddress;
    private OrderStatus status;
public Orders(){}
    public Orders(int orderId, int userId, LocalDateTime orders_at, double totalAmount, String shippingAddress, String billingAddress, OrderStatus status) {
        this.orderId = orderId;
        this.userId = userId;
        this.orders_at = orders_at;
        this.totalAmount = totalAmount;
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDateTime getOrders_at() {
        return orders_at;
    }

    public void setOrders_at(LocalDateTime orders_at) {
        this.orders_at = orders_at;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
