package com.coffeee.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Coupon implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;
    private int discountPercent;
    private BigDecimal minOrder;
    private boolean active;

    public Coupon() {
    }

    public Coupon(String code, int discountPercent, BigDecimal minOrder, boolean active) {
        this.code = code;
        this.discountPercent = discountPercent;
        this.minOrder = minOrder;
        this.active = active;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public int getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(int discountPercent) { this.discountPercent = discountPercent; }

    public BigDecimal getMinOrder() { return minOrder; }
    public void setMinOrder(BigDecimal minOrder) { this.minOrder = minOrder; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
