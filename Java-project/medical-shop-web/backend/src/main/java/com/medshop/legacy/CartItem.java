package com.medshop.legacy;

public class CartItem {
    private int productId;
    private String productName;
    private double price;
    private int quantity;
    private double itemTotal;

    public CartItem(int productId, String productName, double price, int quantity, double itemTotal) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.itemTotal = itemTotal;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getItemTotal() {
        return itemTotal;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setItemTotal(double itemTotal) {
        this.itemTotal = itemTotal;
    }
}