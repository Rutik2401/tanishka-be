package com.tanishka.catalog.service;

import com.tanishka.catalog.api.dto.CategoryDto;
import com.tanishka.catalog.api.dto.CategoryRequest;
import com.tanishka.catalog.api.dto.ImageDto;
import com.tanishka.catalog.api.dto.ImageRequest;
import com.tanishka.catalog.api.dto.ProductDetail;
import com.tanishka.catalog.api.dto.ProductRequest;
import com.tanishka.catalog.api.dto.VariantDto;
import com.tanishka.catalog.api.dto.VariantRequest;
import com.tanishka.catalog.domain.Category;
import com.tanishka.catalog.domain.Product;
import com.tanishka.catalog.domain.ProductImage;
import com.tanishka.catalog.domain.ProductVariant;
import com.tanishka.catalog.repo.CategoryRepository;
import com.tanishka.catalog.repo.ProductImageRepository;
import com.tanishka.catalog.repo.ProductRepository;
import com.tanishka.catalog.repo.ProductVariantRepository;
import com.tanishka.common.audit.AuditService;
import com.tanishka.common.error.ApiException;
import com.tanishka.common.error.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Admin writes for the catalogue. Every mutation is audited. */
@Service
@Transactional
public class CatalogAdminService {

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ProductVariantRepository variants;
    private final ProductImageRepository images;
    private final CatalogService catalogService;
    private final AuditService audit;

    public CatalogAdminService(CategoryRepository categories, ProductRepository products,
                               ProductVariantRepository variants, ProductImageRepository images,
                               CatalogService catalogService, AuditService audit) {
        this.categories = categories;
        this.products = products;
        this.variants = variants;
        this.images = images;
        this.catalogService = catalogService;
        this.audit = audit;
    }

    // --- Categories ---
    public CategoryDto createCategory(CategoryRequest req) {
        if (categories.existsBySlug(req.slug())) {
            throw new ApiException(ErrorCode.CONFLICT, "Category slug already exists: " + req.slug());
        }
        Category saved = categories.save(new Category(req.parentId(), req.slug(), req.nameEn(),
                req.nameMr(), req.kind(), req.iconUrl(), req.sortOrderOrDefault()));
        audit.record("category:create", "category", saved.getId(), null, req);
        return CategoryDto.from(saved);
    }

    public CategoryDto updateCategory(Long id, CategoryRequest req) {
        Category category = categories.findById(id)
                .orElseThrow(() -> ApiException.notFound("Category not found: " + id));
        category.update(req.nameEn(), req.nameMr(), req.kind(), req.iconUrl(),
                req.sortOrderOrDefault(), req.activeOrDefault());
        audit.record("category:update", "category", id, null, req);
        return CategoryDto.from(category);
    }

    // --- Products ---
    public ProductDetail createProduct(ProductRequest req) {
        if (products.existsByProductCode(req.productCode())) {
            throw new ApiException(ErrorCode.CONFLICT, "Product code already exists: " + req.productCode());
        }
        if (products.existsBySlug(req.slug())) {
            throw new ApiException(ErrorCode.CONFLICT, "Product slug already exists: " + req.slug());
        }
        requireCategory(req.categoryId());

        Product p = Product.create();
        apply(p, req);
        Product saved = products.save(p);
        audit.record("product:create", "product", saved.getId(), null, req);
        return catalogService.getBySlug(saved.getSlug());
    }

    public ProductDetail updateProduct(Long id, ProductRequest req) {
        Product p = products.findById(id)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + id));
        requireCategory(req.categoryId());
        apply(p, req);
        audit.record("product:update", "product", id, null, req);
        return catalogService.getBySlug(p.getSlug());
    }

    /** "Delete" = deactivate (hide), preserving history and order references. */
    public void deactivateProduct(Long id) {
        Product p = products.findById(id)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + id));
        p.setActive(false);
        audit.record("product:delete", "product", id, null, null);
    }

    public ProductDetail setPublished(Long id, boolean published) {
        Product p = products.findById(id)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + id));
        p.setActive(published);
        audit.record("product:publish", "product", id, null, published);
        return catalogService.getBySlug(p.getSlug());
    }

    // --- Variants ---
    public VariantDto addVariant(Long productId, VariantRequest req) {
        Product product = products.findById(productId)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + productId));
        if (variants.existsBySku(req.sku())) {
            throw new ApiException(ErrorCode.CONFLICT, "SKU already exists: " + req.sku());
        }
        ProductVariant saved = variants.save(
                new ProductVariant(productId, req.sku(), req.size(), req.color(), req.price()));
        audit.record("product:update", "product_variant", saved.getId(), null, req);
        return VariantDto.from(saved, product);
    }

    // --- Images ---
    public ImageDto addImage(Long productId, ImageRequest req) {
        products.findById(productId)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + productId));
        ProductImage saved = images.save(new ProductImage(productId, req.url(), req.altEn(), req.altMr(),
                req.sortOrderOrDefault(), req.primaryOrDefault()));
        audit.record("product:update", "product_image", saved.getId(), null, req);
        return ImageDto.from(saved);
    }

    // --- helpers ---
    private void requireCategory(Long categoryId) {
        if (!categories.existsById(categoryId)) {
            throw ApiException.notFound("Category not found: " + categoryId);
        }
    }

    private void apply(Product p, ProductRequest req) {
        p.setCategoryId(req.categoryId());
        p.setProductCode(req.productCode());
        p.setSlug(req.slug());
        p.setNameEn(req.nameEn());
        p.setNameMr(req.nameMr());
        p.setDescriptionEn(req.descriptionEn());
        p.setDescriptionMr(req.descriptionMr());
        p.setGender(req.gender());
        p.setBasePrice(req.basePrice());
        p.setHsnCode(req.hsnCode());
        p.setGstRate(req.gstRateOrDefault());
        p.setCombo(req.comboOrDefault());
        p.setActive(req.activeOrDefault());
        p.setSizeChartId(req.sizeChartId());
    }
}
