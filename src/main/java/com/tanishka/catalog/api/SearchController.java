package com.tanishka.catalog.api;

import com.tanishka.catalog.api.dto.ProductCard;
import com.tanishka.catalog.service.CatalogService;
import com.tanishka.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
@Tag(name = "Catalogue", description = "Categories, products, search")
public class SearchController {

    private final CatalogService catalogService;

    public SearchController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @Operation(summary = "Full-text product search (Postgres FTS + trigram fallback)")
    public ApiResponse<List<ProductCard>> search(
            @RequestParam("q") String q,
            @RequestParam(value = "limit", defaultValue = "20") int limit) {
        if (q == null || q.isBlank()) {
            return ApiResponse.ok(List.of());
        }
        return ApiResponse.ok(catalogService.search(q.trim(), PageRequest.of(0, Math.min(limit, 50))));
    }
}
