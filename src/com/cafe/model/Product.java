/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.cafe.model;

public class Product {
    private int productId;
    private String productName;
    private double price;
    private String category;
    private int availability;
    
    public Product() {}
    
    public Product(int productId, String productName, double price, String category, int availability) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.category = category;
        this.availability = availability;
    }
    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public int getAvailability() { return availability; }
    public void setAvailability(int availability) { this.availability = availability; }
    
    @Override
    public String toString() {
        return productName + " - $" + price + " (" + category + ")";
    }
}

