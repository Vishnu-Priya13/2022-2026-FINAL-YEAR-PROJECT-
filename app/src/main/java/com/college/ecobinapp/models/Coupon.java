package com.college.ecobinapp.models;

public class Coupon {
    private int id;
    private String userRef;
    private String couponCode;

    // Constructors
    public Coupon() {}

    public Coupon(int id, String userRef, String couponCode) {
        this.id = id;
        this.userRef = userRef;
        this.couponCode = couponCode;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserRef() {
        return userRef;
    }

    public void setUserRef(String userRef) {
        this.userRef = userRef;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }
}