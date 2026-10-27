package com.coffeee.util;

import com.coffeee.model.Coupon;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure server-side order pricing calculator (discount, 5% GST tax, delivery fee).
 */
public final class OrderPricingUtil {

    public static final BigDecimal TAX_RATE = new BigDecimal("0.05");
    public static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("250.00");
    public static final BigDecimal STANDARD_DELIVERY_FEE = new BigDecimal("30.00");

    public record PricingBreakdown(
            BigDecimal subtotal,
            BigDecimal discountAmount,
            BigDecimal taxAmount,
            BigDecimal deliveryFee,
            BigDecimal totalAmount,
            String appliedCouponCode
    ) {
    }

    private OrderPricingUtil() {
    }

    public static PricingBreakdown calculate(BigDecimal rawSubtotal, Coupon coupon) {
        BigDecimal subtotal = rawSubtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        String appliedCode = null;

        if (coupon != null && coupon.isActive()
                && subtotal.compareTo(coupon.getMinOrder()) >= 0
                && coupon.getDiscountPercent() > 0) {
            discount = subtotal
                    .multiply(BigDecimal.valueOf(coupon.getDiscountPercent()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            appliedCode = coupon.getCode();
        }

        BigDecimal discountedSubtotal = subtotal.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal tax = discountedSubtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal delivery = discountedSubtotal.compareTo(FREE_DELIVERY_THRESHOLD) >= 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : STANDARD_DELIVERY_FEE;
        BigDecimal total = discountedSubtotal.add(tax).add(delivery).setScale(2, RoundingMode.HALF_UP);

        return new PricingBreakdown(subtotal, discount, tax, delivery, total, appliedCode);
    }
}
