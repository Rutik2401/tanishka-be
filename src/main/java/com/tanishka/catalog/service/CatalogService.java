package com.tanishka.catalog.service;

import com.tanishka.catalog.api.dto.CategoryDto;
import com.tanishka.catalog.api.dto.ImageDto;
import com.tanishka.catalog.api.dto.ProductCard;
import com.tanishka.catalog.api.dto.ProductDetail;
import com.tanishka.catalog.api.dto.SellableVariant;
import com.tanishka.catalog.api.dto.VariantDto;
import com.tanishka.catalog.domain.Product;
import com.tanishka.catalog.domain.ProductImage;
import com.tanishka.catalog.domain.ProductVariant;
import com.tanishka.catalog.repo.CategoryRepository;
import com.tanishka.catalog.repo.ProductImageRepository;
import com.tanishka.catalog.repo.ProductRepository;
import com.tanishka.catalog.repo.ProductVariantRepository;
import com.tanishka.common.error.ApiException;
import com.tanishka.common.i18n.Locales;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Storefront catalogue reads + the cross-module {@link CatalogQueryService}. */
@Service
@Transactional(readOnly = true)
public class CatalogService implements CatalogQueryService {

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ProductVariantRepository variants;
    private final ProductImageRepository images;

    public CatalogService(CategoryRepository categories, ProductRepository products,
                          ProductVariantRepository variants, ProductImageRepository images) {
        this.categories = categories;
        this.products = products;
        this.variants = variants;
        this.images = images;
    }

    public List<CategoryDto> listCategories() {
        return categories.findByActiveTrueOrderBySortOrderAscNameEnAsc().stream()
                .map(CategoryDto::from).toList();
    }

    public Page<ProductCard> listProducts(Long categoryId, String gender, BigDecimal minPrice,
                                          BigDecimal maxPrice, Pageable pageable) {
        Page<Product> page = products.filter(categoryId, gender, minPrice, maxPrice, pageable);
        Map<Long, String> primary = primaryImages(page.getContent().stream().map(Product::getId).toList());
        return page.map(p -> toCard(p, primary.get(p.getId())));
    }

    public List<ProductCard> search(String q, Pageable pageable) {
        List<Product> found = products.search(q, pageable);
        Map<Long, String> primary = primaryImages(found.stream().map(Product::getId).toList());
        return found.stream().map(p -> toCard(p, primary.get(p.getId()))).toList();
    }

    public ProductDetail getBySlug(String slug) {
        Product product = products.findBySlug(slug)
                .filter(Product::isActive)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + slug));
        return assembleDetail(product);
    }

    public List<VariantDto> variantsOf(Long productId) {
        Product product = products.findById(productId)
                .orElseThrow(() -> ApiException.notFound("Product not found: " + productId));
        return variants.findByProductIdAndActiveTrueOrderBySizeAsc(productId).stream()
                .map(v -> VariantDto.from(v, product)).toList();
    }

    // --- CatalogQueryService ---
    @Override
    public List<ProductCard> cardsByIds(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) return List.of();
        Map<Long, Product> byId = products.findAllById(productIds).stream()
                .filter(Product::isActive)
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, String> primary = primaryImages(productIds);
        // Preserve requested order.
        return productIds.stream()
                .map(byId::get)
                .filter(p -> p != null)
                .map(p -> toCard(p, primary.get(p.getId())))
                .toList();
    }

    @Override
    public Map<Long, SellableVariant> sellableVariants(List<Long> variantIds) {
        if (variantIds == null || variantIds.isEmpty()) return Map.of();
        List<ProductVariant> vs = variants.findAllById(variantIds);
        Map<Long, Product> productById = products.findAllById(
                        vs.stream().map(ProductVariant::getProductId).distinct().toList()).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, SellableVariant> out = new java.util.HashMap<>();
        for (ProductVariant v : vs) {
            Product p = productById.get(v.getProductId());
            if (p == null) continue;
            BigDecimal price = v.getPrice() != null ? v.getPrice() : p.getBasePrice();
            boolean active = v.isActive() && p.isActive();
            out.put(v.getId(), new SellableVariant(v.getId(), p.getId(), p.getNameEn(),
                    v.getSku(), v.getSize(), price, p.getGstRate(), active));
        }
        return out;
    }

    // --- helpers ---
    private ProductDetail assembleDetail(Product product) {
        List<ImageDto> imgs = images.findByProductIdOrderBySortOrderAsc(product.getId()).stream()
                .map(ImageDto::from).toList();
        List<VariantDto> vars = variants.findByProductIdAndActiveTrueOrderBySizeAsc(product.getId()).stream()
                .map(v -> VariantDto.from(v, product)).toList();
        return ProductDetail.from(product, imgs, vars);
    }

    private ProductCard toCard(Product p, String primaryImageUrl) {
        return new ProductCard(
                p.getId(), p.getSlug(), Locales.pick(p.getNameMr(), p.getNameEn()),
                p.getBasePrice(), p.isCombo(), primaryImageUrl);
    }

    private Map<Long, String> primaryImages(List<Long> productIds) {
        if (productIds.isEmpty()) return Map.of();
        return images.findByProductIdInAndPrimaryTrue(productIds).stream()
                .collect(Collectors.toMap(ProductImage::getProductId, ProductImage::getUrl, (a, b) -> a));
    }
}
