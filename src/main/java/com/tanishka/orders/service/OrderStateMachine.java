package com.tanishka.orders.service;

import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class OrderStateMachine {

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "PENDING", Set.of("CONFIRMED", "CANCELLED"),
            "CONFIRMED", Set.of("PACKED", "CANCELLED"),
            "PACKED", Set.of("SHIPPED", "CANCELLED"),
            "SHIPPED", Set.of("DELIVERED"),
            "DELIVERED", Set.of("RETURNED")
    );

    public boolean isAllowed(String from, String to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public boolean isTerminal(String status) {
        if ("CANCELLED".equals(status) || "RETURNED".equals(status)) {
            return true;
        }
        return ALLOWED.getOrDefault(status, Set.of()).isEmpty();
    }

    public void assertCanTransition(String from, String to) {
        if (!isAllowed(from, to)) {
            throw new ApiException(ErrorCode.INVALID_STATE_TRANSITION,
                    "Cannot move order from " + from + " to " + to);
        }
    }
}
