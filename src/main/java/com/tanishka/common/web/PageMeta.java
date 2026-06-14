package com.tanishka.common.web;

import org.springframework.data.domain.Page;

/** Pagination metadata for list responses. */
public record PageMeta(int page, int size, long totalElements, int totalPages) {

    public static PageMeta of(Page<?> page) {
        return new PageMeta(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
