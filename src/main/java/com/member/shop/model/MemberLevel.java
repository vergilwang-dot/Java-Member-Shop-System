package com.member.shop.model;

public enum MemberLevel {
    BRONZE(1.0), 
    SILVER(0.9), 
    GOLD(0.8), 
    ADMIN(0.1);

    private final double discount;

    MemberLevel(double discount) {
        this.discount = discount;
    }

    public double getDiscount() {
        return discount;
    }
}
