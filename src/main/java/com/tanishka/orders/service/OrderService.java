package com.tanishka.orders.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tanishka.common.audit.AuditService;
import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import com.tanishka.common.security.AppUserPrincipal;
import com.tanishka.inventory.service.InventoryService;
import com.tanishka.orders.api.dto.OrderDto;
import com.tanishka.orders.api.dto.OrderSummaryDto;
import com.tanishka.orders.api.dto.TrackEvent;
import com.tanishka.orders.domain.Order;
import com.tanishka.orders.domain.OrderItem;
import com.tanishka.orders.domain.OrderStatusHistory;
import com.tanishka.orders.repo.OrderRepository;
import com.tanishka.orders.repo.OrderStatusHistoryRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final OrderStatusHistoryRepository statusHistoryRepo;
    private final OrderStateMachine stateMachine;
    private final InventoryService inventory;
    private final AuditService audit;

    public OrderService(OrderRepository orderRepo,
                        OrderStatusHistoryRepository statusHistoryRepo,
                        OrderStateMachine stateMachine,
                        InventoryService inventory,
                        AuditService audit) {
        this.orderRepo = orderRepo;
        this.statusHistoryRepo = statusHistoryRepo;
        this.stateMachine = stateMachine;
        this.inventory = inventory;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Page<OrderSummaryDto> listMyOrders(UUID userId, Pageable pageable) {
        return orderRepo.findByCustomerId(userId, pageable).map(OrderSummaryDto::from);
    }

    @Transactional(readOnly = true)
    public OrderDto getOrder(AppUserPrincipal principal, Long id) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Order not found: " + id));
        if (!o.getCustomerId().equals(principal.userId()) && !"STAFF".equals(principal.userType())) {
            throw ApiException.forbidden("Not your order");
        }
        return OrderDto.from(o);
    }

    @Transactional(readOnly = true)
    public List<TrackEvent> track(AppUserPrincipal principal, Long id) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Order not found: " + id));
        if (!o.getCustomerId().equals(principal.userId()) && !"STAFF".equals(principal.userType())) {
            throw ApiException.forbidden("Not your order");
        }
        return statusHistoryRepo.findByOrderIdOrderByCreatedAtAsc(id).stream()
                .map(TrackEvent::from)
                .toList();
    }

    @Transactional
    public OrderDto cancelOwn(AppUserPrincipal principal, Long id, String reason) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Order not found: " + id));
        if (!o.getCustomerId().equals(principal.userId())) {
            throw ApiException.forbidden("Not your order");
        }
        String from = o.getStatus();
        // customer may cancel only before PACKED
        if (!"PENDING".equals(from) && !"CONFIRMED".equals(from)) {
            throw new ApiException(ErrorCode.INVALID_STATE_TRANSITION, "Order can no longer be cancelled");
        }
        stateMachine.assertCanTransition(from, "CANCELLED");
        if ("CONFIRMED".equals(from)) {
            releaseAll(o);
        }
        o.setStatus("CANCELLED");
        statusHistoryRepo.save(new OrderStatusHistory(id, from, "CANCELLED", principal.userId(), reason));
        audit.record("order:cancel", "order", id, Map.of("from", from), Map.of("to", "CANCELLED"));
        return OrderDto.from(o);
    }

    @Transactional
    public OrderDto transition(Long id, String toStatus, String reason, UUID actorId) {
        Order o = orderRepo.findById(id)
                .orElseThrow(() -> ApiException.notFound("Order not found: " + id));
        String from = o.getStatus();
        stateMachine.assertCanTransition(from, toStatus);
        applySideEffects(o, from, toStatus);
        o.setStatus(toStatus);
        statusHistoryRepo.save(new OrderStatusHistory(id, from, toStatus, actorId, reason));
        audit.record("order:update_status", "order", id, Map.of("from", from), Map.of("to", toStatus));
        return OrderDto.from(o);
    }

    private void applySideEffects(Order o, String from, String to) {
        Long wh = inventory.defaultWarehouseId();
        switch (to) {
            case "CONFIRMED" -> {
                for (OrderItem item : o.getItems()) {
                    inventory.reserve(item.getVariantId(), wh, item.getQuantity(), "ORDER", o.getId());
                }
            }
            case "SHIPPED" -> {
                for (OrderItem item : o.getItems()) {
                    inventory.issue(item.getVariantId(), wh, item.getQuantity(), "ORDER", o.getId());
                }
            }
            case "CANCELLED" -> {
                if (from.equals("CONFIRMED") || from.equals("PACKED")) {
                    for (OrderItem item : o.getItems()) {
                        inventory.release(item.getVariantId(), wh, item.getQuantity(), "ORDER", o.getId());
                    }
                }
            }
            default -> {
            }
        }
    }

    private void releaseAll(Order o) {
        Long wh = inventory.defaultWarehouseId();
        for (OrderItem item : o.getItems()) {
            inventory.release(item.getVariantId(), wh, item.getQuantity(), "ORDER", o.getId());
        }
    }
}
