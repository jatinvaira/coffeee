package com.coffeee.model;

import java.math.BigDecimal;

public record TopProductStat(String productName, long unitsSold, BigDecimal revenue) {
}
