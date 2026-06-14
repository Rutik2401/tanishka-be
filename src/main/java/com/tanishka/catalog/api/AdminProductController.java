package com.tanishka.catalog.api;

import com.tanishka.catalog.api.dto.ImageDto;
import com.tanishka.catalog.api.dto.ImageRequest;
import com.tanishka.catalog.api.dto.ProductDetail;
import com.tanishka.catalog.api.dto.ProductRequest;
import com.tanishka.catalog.api.dto.VariantDto;
import com.tanishka.catalog.api.dto.VariantRequest;
import com.tanishka.catalog.service.CatalogAdminService;
import com.tanishka.common.web.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/products")
@Tag(name = "Admin · Catalogue", description = "Category & product management (RBAC-gated)")
public class AdminProductController {

    private final CatalogAdminService adminService;

    public AdminProductController(CatalogAdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('product:create')")
    @Operation(summary = "Create a product")
    public ApiResponse<ProductDetail> create(@Valid @RequestBody ProductRequest req) {
        return ApiResponse.ok(adminService.createProduct(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('product:update')")
    @Operation(summary = "Update a product")
    public ApiResponse<ProductDetail> update(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
        return ApiResponse.ok(adminService.updateProduct(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('product:delete')")
    @Operation(summary = "Deactivate (hide) a product")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        adminService.deactivateProduct(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAuthority('product:publish')")
    @Operation(summary = "Publish or unpublish a product")
    public ApiResponse<ProductDetail> publish(@PathVariable Long id,
                                              @RequestParam(defaultValue = "true") boolean published) {
        return ApiResponse.ok(adminService.setPublished(id, published));
    }

    @PostMapping("/{id}/variants")
    @PreAuthorize("hasAuthority('product:update')")
    @Operation(summary = "Add a variant (SKU) to a product")
    public ApiResponse<VariantDto> addVariant(@PathVariable Long id, @Valid @RequestBody VariantRequest req) {
        return ApiResponse.ok(adminService.addVariant(id, req));
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasAuthority('product:update')")
    @Operation(summary = "Attach an image (by storage URL) to a product")
    public ApiResponse<ImageDto> addImage(@PathVariable Long id, @Valid @RequestBody ImageRequest req) {
        return ApiResponse.ok(adminService.addImage(id, req));
    }
}
