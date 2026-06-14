package com.tanishka.orders.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartDto(String id, List<CartItemDto> items, BigDecimal subtotal, int totalQuantity) {
}
