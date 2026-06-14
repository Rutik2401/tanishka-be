package com.tanishka.orders.service;

import com.tanishka.catalog.api.dto.SellableVariant;
import com.tanishka.catalog.service.CatalogQueryService;
import com.tanishka.common.audit.AuditService;
import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.inventory.service.InventoryService;
import com.tanishka.orders.api.dto.CartItemDto;
import com.tanishka.orders.api.dto.CheckoutQuoteRequest;
import com.tanishka.orders.api.dto.OrderDto;
import com.tanishka.orders.api.dto.OrderTotals;
import com.tanishka.orders.api.dto.PlaceOrderRequest;
import com.tanishka.orders.api.dto.QuoteResponse;
import com.tanishka.orders.domain.CartItem;
import com.tanishka.orders.domain.Order;
import com.tanishka.orders.domain.OrderItem;
import com.tanishka.orders.domain.OrderStatusHistory;
import com.tanishka.orders.repo.OrderRepository;
import com.tanishka.orders.repo.OrderStatusHistoryRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static java.math.RoundingMode.HALF_UP;

@Service
public class CheckoutService {

    private final CartService cartService;
    private final CatalogQueryService catalog;
    private final InventoryService inventory;
    private final TaxCalculator taxCalc;
    private final OrderNumberGenerator orderNumberGenerator;
    private final OrderRepository orderRepo;
    private final OrderStatusHistoryRepository statusHistoryRepo;
    private final AuditService audit;
    private final StringRedisTemplate redis;

    public CheckoutService(CartService cartService,
                           CatalogQueryService catalog,
                           InventoryService inventory,
                           TaxCalculator taxCalc,
                           OrderNumberGenerator orderNumberGenerator,
                           OrderRepository orderRepo,
                           OrderStatusHistoryRepository statusHistoryRepo,
                           AuditService audit,
                           StringRedisTemplate redis) {
        this.cartService = cartService;
        this.catalog = catalog;
        this.inventory = inventory;
        this.taxCalc = taxCalc;
        this.orderNumberGenerator = orderNumberGenerator;
        this.orderRepo = orderRepo;
        this.statusHistoryRepo = statusHistoryRepo;
        this.audit = audit;
        this.redis = redis;
    }

    @Transactional(readOnly = true)
    public QuoteResponse quote(UUID userId, CheckoutQuoteRequest req) {
        List<CartItem> items = cartService.itemsForUser(userId);
        List<Long> variantIds = items.stream().map(CartItem::getVariantId).toList();
        Map<Long, SellableVariant> sv = catalog.sellableVariants(variantIds);

        List<CartItemDto> cartItemDtos = new ArrayList<>();
        List<TaxCalculator.Line> lines = new ArrayList<>();
        for (CartItem item : items) {
            SellableVariant s = sv.get(item.getVariantId());
            if (s == null) {
                continue;
            }
            int qty = item.getQuantity();
            BigDecimal taxable = s.unitPrice().multiply(BigDecimal.valueOf(qty)).setScale(2, HALF_UP);
            BigDecimal tax = taxable.multiply(s.gstRate()).divide(BigDecimal.valueOf(100), 2, HALF_UP);
            BigDecimal lineTotal = taxable.add(tax);
            cartItemDtos.add(new CartItemDto(null, item.getVariantId(), s.productName(), s.sku(),
                    s.size(), s.unitPrice(), qty, lineTotal));
            lines.add(new TaxCalculator.Line(s.unitPrice(), s.gstRate(), qty));
        }

        OrderTotals totals = taxCalc.compute(lines, BigDecimal.ZERO, true);
        return new QuoteResponse(cartItemDtos, totals);
    }

    @Transactional
    public OrderDto placeOrder(UUID userId, PlaceOrderRequest req, String idempotencyKey) {
        boolean hasIdem = idempotencyKey != null && !idempotencyKey.isBlank();
        if (hasIdem) {
            String existing = redis.opsForValue().get("idem:order:" + idempotencyKey);
            if (existing != null) {
                return OrderDto.from(orderRepo.findById(Long.parseLong(existing))
                        .orElseThrow(() -> ApiException.notFound("Order not found")));
            }
        }

        List<CartItem> items = cartService.itemsForUser(userId);
        if (items.isEmpty()) {
            throw new ApiException(ErrorCode.CONFLICT, "Cart is empty");
        }

        List<Long> variantIds = items.stream().map(CartItem::getVariantId).toList();
        Map<Long, SellableVariant> sv = catalog.sellableVariants(variantIds);
        for (CartItem item : items) {
            Long vid = item.getVariantId();
            SellableVariant s = sv.get(vid);
            if (s == null || !s.active()) {
                throw ApiException.conflict("Product is not available: " + vid);
            }
        }

        Long warehouse = inventory.defaultWarehouseId();
        Map<Long, Integer> avail = inventory.availability(variantIds, warehouse);
        for (CartItem item : items) {
            Long vid = item.getVariantId();
            SellableVariant s = sv.get(vid);
            if (item.getQuantity() > avail.getOrDefault(vid, 0)) {
                throw new ApiException(ErrorCode.OUT_OF_STOCK, "Out of stock: " + s.productName());
            }
        }

        List<TaxCalculator.Line> lines = new ArrayList<>();
        for (CartItem item : items) {
            SellableVariant s = sv.get(item.getVariantId());
            lines.add(new TaxCalculator.Line(s.unitPrice(), s.gstRate(), item.getQuantity()));
        }
        OrderTotals totals = taxCalc.compute(lines, BigDecimal.ZERO, true);

        Order order = Order.create("RETAIL", userId, userId);
        order.setDelivery(req.addressId(), req.deliveryMode());
        order.setPaymentMethod(req.paymentMethod());
        order.setNotes(req.notes());
        order.setStatus("PENDING");
        order.setPaymentStatus("UNPAID");

        for (CartItem item : items) {
            Long vid = item.getVariantId();
            SellableVariant s = sv.get(vid);
            int qty = item.getQuantity();
            BigDecimal taxable = s.unitPrice().multiply(BigDecimal.valueOf(qty)).setScale(2, HALF_UP);
            BigDecimal tax = taxable.multiply(s.gstRate()).divide(BigDecimal.valueOf(100), 2, HALF_UP);
            BigDecimal lineTotal = taxable.add(tax);
            order.addItem(new OrderItem(vid, s.productName(), s.sku(), s.size(), qty,
                    s.unitPrice(), s.gstRate(), tax, lineTotal));
        }

        order.setTotals(totals.subtotal(), totals.discount(), totals.taxTotal(), totals.grandTotal());
        order.setOrderNumber(orderNumberGenerator.next());
        Order saved = orderRepo.save(order);

        statusHistoryRepo.save(new OrderStatusHistory(saved.getId(), null, "PENDING", userId, "placed"));

        audit.record("order:create", "order", saved.getId(), null,
                Map.of("orderNumber", saved.getOrderNumber(), "grandTotal", saved.getGrandTotal()));

        cartService.clear(userId);

        if (hasIdem) {
            redis.opsForValue().set("idem:order:" + idempotencyKey, saved.getId().toString(),
                    Duration.ofHours(24));
        }

        return OrderDto.from(saved);
    }
}
