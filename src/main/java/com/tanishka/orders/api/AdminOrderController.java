package com.tanishka.orders.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tanishka.common.security.CurrentUser;
import com.tanishka.common.web.ApiResponse;
import com.tanishka.orders.api.dto.OrderDto;
import com.tanishka.orders.api.dto.StatusUpdateRequest;
import com.tanishka.orders.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Admin · Orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAuthority('order:update_status')")
    @Operation(summary = "Update order status (staff)")
    public ApiResponse<OrderDto> updateStatus(@PathVariable Long id,
                                              @Valid @RequestBody StatusUpdateRequest body) {
        return ApiResponse.ok(orderService.transition(id, body.toStatus(), body.reason(),
                CurrentUser.require().userId()));
    }
}
