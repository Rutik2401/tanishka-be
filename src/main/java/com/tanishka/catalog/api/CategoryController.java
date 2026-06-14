package com.tanishka.catalog.api;

import com.tanishka.catalog.api.dto.CategoryDto;
import com.tanishka.catalog.service.CatalogService;
import com.tanishka.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Catalogue", description = "Categories, products, search")
public class CategoryController {

    private final CatalogService catalogService;

    public CategoryController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @Operation(summary = "List active categories")
    public ApiResponse<List<CategoryDto>> list() {
        return ApiResponse.ok(catalogService.listCategories());
    }
}
