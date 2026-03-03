package com.revshop.model;
public class SellerDetails {

    private int sellerId;
    private int userId;
    private String businessName;
    private String businessAddress;
    private String gstNumber;

    public SellerDetails() {}

    public SellerDetails(int sellerId, int userId, String businessName,
                         String businessAddress, String gstNumber) {
        this.sellerId = sellerId;
        this.userId = userId;
        this.businessName = businessName;
        this.businessAddress = businessAddress;
        this.gstNumber = gstNumber;
    }

    // Getters and Setters
    public int getSellerId() { return sellerId; }
    public void setSellerId(int sellerId) { this.sellerId = sellerId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public String getBusinessAddress() { return businessAddress; }
    public void setBusinessAddress(String businessAddress) { this.businessAddress = businessAddress; }

    public String getGstNumber() { return gstNumber; }
    public void setGstNumber(String gstNumber) { this.gstNumber = gstNumber; }
}