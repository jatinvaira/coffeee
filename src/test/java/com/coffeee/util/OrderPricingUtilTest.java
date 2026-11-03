package com.coffeee.util;

import com.coffeee.model.Coupon;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderPricingUtilTest {

    @Test
    void chargesDeliveryBelowThresholdAndAppliesGst() {
        OrderPricingUtil.PricingBreakdown b = OrderPricingUtil.calculate(new BigDecimal("200.00"), null);
        assertEquals(new BigDecimal("200.00"), b.subtotal());
        assertEquals(new BigDecimal("0.00"), b.discountAmount());
        assertEquals(new BigDecimal("10.00"), b.taxAmount());
        assertEquals(new BigDecimal("30.00"), b.deliveryFee());
        assertEquals(new BigDecimal("240.00"), b.totalAmount());
        assertNull(b.appliedCouponCode());
    }

    @Test
    void waivesDeliveryAboveThresholdAndAppliesActiveCoupon() {
        Coupon coupon = new Coupon("WELCOME20", 20, new BigDecimal("300.00"), true);
        OrderPricingUtil.PricingBreakdown b = OrderPricingUtil.calculate(new BigDecimal("400.00"), coupon);
        assertEquals(new BigDecimal("400.00"), b.subtotal());
        assertEquals(new BigDecimal("80.00"), b.discountAmount());
        // Discounted subtotal = 320.00 -> 5% GST = 16.00 -> free delivery (>= 250)
        assertEquals(new BigDecimal("16.00"), b.taxAmount());
        assertEquals(new BigDecimal("0.00"), b.deliveryFee());
        assertEquals(new BigDecimal("336.00"), b.totalAmount());
        assertEquals("WELCOME20", b.appliedCouponCode());
    }

    @Test
    void ignoresCouponWhenMinimumOrderNotMet() {
        Coupon coupon = new Coupon("WELCOME20", 20, new BigDecimal("300.00"), true);
        OrderPricingUtil.PricingBreakdown b = OrderPricingUtil.calculate(new BigDecimal("200.00"), coupon);
        assertEquals(new BigDecimal("0.00"), b.discountAmount());
        assertNull(b.appliedCouponCode());
    }
}
