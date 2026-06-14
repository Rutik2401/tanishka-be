package com.tanishka.orders.api;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tanishka.common.security.CurrentUser;
import com.tanishka.common.web.ApiResponse;
import com.tanishka.common.web.PageMeta;
import com.tanishka.orders.api.dto.CancelRequest;
import com.tanishka.orders.api.dto.OrderDto;
import com.tanishka.orders.api.dto.OrderSummaryDto;
import com.tanishka.orders.api.dto.TrackEvent;
import com.tanishka.orders.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Checkout & Orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("")
    @PreAuthorize("hasAuthority('order:view')")
    @Operation(summary = "List my orders")
    public ApiResponse<List<OrderSummaryDto>> list(@RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(size, 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderSummaryDto> p = orderService.listMyOrders(CurrentUser.require().userId(), pageable);
        return ApiResponse.ok(p.getContent(), PageMeta.of(p));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('order:view')")
    @Operation(summary = "Get order by id")
    public ApiResponse<OrderDto> get(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrder(CurrentUser.require(), id));
    }

    @GetMapping("/{id}/track")
    @PreAuthorize("hasAuthority('order:view')")
    @Operation(summary = "Track order status history")
    public ApiResponse<List<TrackEvent>> track(@PathVariable Long id) {
        return ApiResponse.ok(orderService.track(CurrentUser.require(), id));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('order:cancel')")
    @Operation(summary = "Cancel my order")
    public ApiResponse<OrderDto> cancel(@PathVariable Long id,
                                        @RequestBody(required = false) CancelRequest body) {
        return ApiResponse.ok(orderService.cancelOwn(CurrentUser.require(), id, body == null ? null : body.reason()));
    }
}
