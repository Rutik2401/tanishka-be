package com.tanishka.orders.api;

import com.tanishka.common.security.CurrentUser;
import com.tanishka.common.web.ApiResponse;
import com.tanishka.orders.api.dto.CheckoutQuoteRequest;
import com.tanishka.orders.api.dto.OrderDto;
import com.tanishka.orders.api.dto.PlaceOrderRequest;
import com.tanishka.orders.api.dto.QuoteResponse;
import com.tanishka.orders.service.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Checkout & Orders")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @Operation(summary = "Quote the current cart with tax and totals")
    @PostMapping("/api/v1/checkout/quote")
    public ApiResponse<QuoteResponse> quote(@RequestBody(required = false) CheckoutQuoteRequest req) {
        var userId = CurrentUser.require().userId();
        return ApiResponse.ok(checkoutService.quote(userId,
                req == null ? new CheckoutQuoteRequest(null, null, null) : req));
    }

    @Operation(summary = "Place an order from the current cart")
    @PostMapping("/api/v1/orders")
    @PreAuthorize("hasAuthority('order:create')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderDto> place(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PlaceOrderRequest body) {
        var userId = CurrentUser.require().userId();
        return ApiResponse.ok(checkoutService.placeOrder(userId, body, idempotencyKey));
    }
}
