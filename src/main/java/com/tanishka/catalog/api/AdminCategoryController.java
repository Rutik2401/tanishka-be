package com.tanishka.catalog.api;

import com.tanishka.catalog.api.dto.CategoryDto;
import com.tanishka.catalog.api.dto.CategoryRequest;
import com.tanishka.catalog.service.CatalogAdminService;
import com.tanishka.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/categories")
@Tag(name = "Admin · Catalogue", description = "Category & product management (RBAC-gated)")
public class AdminCategoryController {

    private final CatalogAdminService adminService;

    public AdminCategoryController(CatalogAdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('category:create')")
    @Operation(summary = "Create a category")
    public ApiResponse<CategoryDto> create(@Valid @RequestBody CategoryRequest req) {
        return ApiResponse.ok(adminService.createCategory(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('category:update')")
    @Operation(summary = "Update a category")
    public ApiResponse<CategoryDto> update(@PathVariable Long id, @Valid @RequestBody CategoryRequest req) {
        return ApiResponse.ok(adminService.updateCategory(id, req));
    }
}
