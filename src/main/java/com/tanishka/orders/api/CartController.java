package com.tanishka.orders.api;

import com.tanishka.common.security.CurrentUser;
import com.tanishka.common.web.ApiResponse;
import com.tanishka.orders.api.dto.AddCartItemRequest;
import com.tanishka.orders.api.dto.CartDto;
import com.tanishka.orders.api.dto.UpdateCartItemRequest;
import com.tanishka.orders.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@Tag(name = "Cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("")
    @Operation(summary = "Get the current user's cart")
    public ApiResponse<CartDto> get() {
        UUID userId = CurrentUser.require().userId();
        return ApiResponse.ok(cartService.getCart(userId));
    }

    @PostMapping("/items")
    @Operation(summary = "Add an item to the cart")
    public ApiResponse<CartDto> add(@Valid @RequestBody AddCartItemRequest body) {
        UUID userId = CurrentUser.require().userId();
        return ApiResponse.ok(cartService.addItem(userId, body.variantId(), body.quantity()));
    }

    @PatchMapping("/items/{id}")
    @Operation(summary = "Update the quantity of a cart item")
    public ApiResponse<CartDto> update(@PathVariable Long id,
                                       @Valid @RequestBody UpdateCartItemRequest body) {
        UUID userId = CurrentUser.require().userId();
        return ApiResponse.ok(cartService.updateItem(userId, id, body.quantity()));
    }

    @DeleteMapping("/items/{id}")
    @Operation(summary = "Remove an item from the cart")
    public ApiResponse<CartDto> remove(@PathVariable Long id) {
        UUID userId = CurrentUser.require().userId();
        return ApiResponse.ok(cartService.removeItem(userId, id));
    }
}
