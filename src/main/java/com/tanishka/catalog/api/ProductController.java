package com.tanishka.catalog.api;

import com.tanishka.catalog.api.dto.ProductCard;
import com.tanishka.catalog.api.dto.ProductDetail;
import com.tanishka.catalog.api.dto.VariantDto;
import com.tanishka.catalog.service.CatalogService;
import com.tanishka.common.web.ApiResponse;
import com.tanishka.common.web.PageMeta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Catalogue", description = "Categories, products, search")
public class ProductController {

    private static final int MAX_SIZE = 60;

    private final CatalogService catalogService;

    public ProductController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @Operation(summary = "List products with filters (category, gender, price) + pagination")
    public ApiResponse<List<ProductCard>> list(
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "gender", required = false) String gender,
            @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "sort", defaultValue = "basePrice,asc") String sort) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(size, MAX_SIZE), parseSort(sort));
        Page<ProductCard> result = catalogService.listProducts(categoryId, gender, minPrice, maxPrice, pageable);
        return ApiResponse.ok(result.getContent(), PageMeta.of(result));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get product detail by slug")
    public ApiResponse<ProductDetail> bySlug(@PathVariable String slug) {
        return ApiResponse.ok(catalogService.getBySlug(slug));
    }

    @GetMapping("/{id}/variants")
    @Operation(summary = "List active variants (SKUs) of a product")
    public ApiResponse<List<VariantDto>> variants(@PathVariable Long id) {
        return ApiResponse.ok(catalogService.variantsOf(id));
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts.length > 0 && !parts[0].isBlank() ? parts[0] : "basePrice";
        Sort.Direction dir = parts.length > 1 && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        // Allow-list sortable fields to avoid arbitrary property injection.
        String safeField = switch (field) {
            case "basePrice", "nameEn", "id" -> field;
            default -> "basePrice";
        };
        return Sort.by(dir, safeField);
    }
}
