package com.tanishka.orders.service;

import com.tanishka.catalog.api.dto.SellableVariant;
import com.tanishka.catalog.service.CatalogQueryService;
import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.orders.api.dto.CartDto;
import com.tanishka.orders.api.dto.CartItemDto;
import com.tanishka.orders.domain.Cart;
import com.tanishka.orders.domain.CartItem;
import com.tanishka.orders.repo.CartItemRepository;
import com.tanishka.orders.repo.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepo;
    private final CartItemRepository cartItemRepo;
    private final CatalogQueryService catalog;

    public CartService(CartRepository cartRepo,
                       CartItemRepository cartItemRepo,
                       CatalogQueryService catalog) {
        this.cartRepo = cartRepo;
        this.cartItemRepo = cartItemRepo;
        this.catalog = catalog;
    }

    private Cart resolveCart(UUID userId) {
        return cartRepo.findByUserId(userId)
                .orElseGet(() -> cartRepo.save(Cart.forUser(userId)));
    }

    @Transactional(readOnly = true)
    public CartDto getCart(UUID userId) {
        Cart cart = resolveCart(userId);
        List<CartItem> items = cartItemRepo.findByCartId(cart.getId());
        Map<Long, SellableVariant> map = catalog.sellableVariants(
                items.stream().map(CartItem::getVariantId).toList());

        List<CartItemDto> dtos = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalQuantity = 0;

        for (CartItem item : items) {
            int qty = item.getQuantity();
            SellableVariant sv = map.get(item.getVariantId());
            String name;
            String sku;
            String size;
            BigDecimal unitPrice;
            BigDecimal lineTotal;
            if (sv != null) {
                name = sv.productName();
                sku = sv.sku();
                size = sv.size();
                unitPrice = sv.unitPrice();
                lineTotal = sv.unitPrice()
                        .multiply(BigDecimal.valueOf(qty))
                        .setScale(2, RoundingMode.HALF_UP);
            } else {
                name = "";
                sku = "";
                size = "";
                unitPrice = BigDecimal.ZERO;
                lineTotal = BigDecimal.ZERO;
            }
            dtos.add(new CartItemDto(item.getId(), item.getVariantId(), name, sku, size,
                    unitPrice, qty, lineTotal));
            subtotal = subtotal.add(lineTotal);
            totalQuantity += qty;
        }

        return new CartDto(cart.getId().toString(), dtos, subtotal, totalQuantity);
    }

    @Transactional
    public CartDto addItem(UUID userId, Long variantId, int quantity) {
        if (quantity < 1) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Quantity must be at least 1");
        }
        Map<Long, SellableVariant> map = catalog.sellableVariants(List.of(variantId));
        SellableVariant sv = map.get(variantId);
        if (sv == null || !sv.active()) {
            throw ApiException.conflict("Product is not available");
        }
        Cart cart = resolveCart(userId);
        CartItem existing = cartItemRepo.findByCartIdAndVariantId(cart.getId(), variantId)
                .orElse(null);
        if (existing != null) {
            existing.addQuantity(quantity);
            cartItemRepo.save(existing);
        } else {
            cartItemRepo.save(new CartItem(cart.getId(), variantId, quantity));
        }
        return getCart(userId);
    }

    @Transactional
    public CartDto updateItem(UUID userId, Long itemId, int quantity) {
        CartItem item = cartItemRepo.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Cart item not found"));
        Cart cart = resolveCart(userId);
        if (!item.getCartId().equals(cart.getId())) {
            throw ApiException.forbidden("Not your cart item");
        }
        if (quantity < 1) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Quantity must be at least 1");
        }
        item.setQuantity(quantity);
        cartItemRepo.save(item);
        return getCart(userId);
    }

    @Transactional
    public CartDto removeItem(UUID userId, Long itemId) {
        CartItem item = cartItemRepo.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Cart item not found"));
        Cart cart = resolveCart(userId);
        if (!item.getCartId().equals(cart.getId())) {
            throw ApiException.forbidden("Not your cart item");
        }
        cartItemRepo.delete(item);
        return getCart(userId);
    }

    @Transactional(readOnly = true)
    public List<CartItem> itemsForUser(UUID userId) {
        Cart cart = resolveCart(userId);
        return cartItemRepo.findByCartId(cart.getId());
    }

    @Transactional
    public void clear(UUID userId) {
        Cart cart = resolveCart(userId);
        cartItemRepo.deleteByCartId(cart.getId());
    }
}
