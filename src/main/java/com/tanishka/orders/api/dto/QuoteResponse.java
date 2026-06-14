package com.tanishka.orders.api.dto;

import java.util.List;

public record QuoteResponse(List<CartItemDto> items, OrderTotals totals) {
}
