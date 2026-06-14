package com.tanishka.orders.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class OrderNumberGenerator {

    @PersistenceContext
    private EntityManager em;

    public String next() {
        long n = ((Number) em.createNativeQuery("SELECT nextval('order_number_seq')").getSingleResult()).longValue();
        LocalDate d = LocalDate.now();
        int fyStart = d.getMonthValue() >= 4 ? d.getYear() : d.getYear() - 1;
        String fy = String.format("%02d", fyStart % 100);
        return String.format("TG-ORD-%s-%06d", fy, n);
    }
}
