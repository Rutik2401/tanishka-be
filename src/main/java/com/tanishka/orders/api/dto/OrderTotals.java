package com.tanishka.orders.api.dto;

import java.math.BigDecimal;

public record OrderTotals(BigDecimal subtotal, BigDecimal discount, BigDecimal taxableValue, BigDecimal cgst,
                          BigDecimal sgst, BigDecimal igst, BigDecimal taxTotal, BigDecimal roundOff,
                          BigDecimal grandTotal) {
}
