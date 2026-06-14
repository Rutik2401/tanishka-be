package com.tanishka.school.service;

import com.tanishka.catalog.api.dto.ProductCard;
import com.tanishka.catalog.service.CatalogQueryService;
import com.tanishka.common.error.ApiException;
import com.tanishka.school.api.dto.ClassCatalog;
import com.tanishka.school.api.dto.SchoolSummary;
import com.tanishka.school.domain.School;
import com.tanishka.school.domain.SchoolClassProduct;
import com.tanishka.school.repo.SchoolClassProductRepository;
import com.tanishka.school.repo.SchoolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** School lookup + class drill-down (the core differentiator). */
@Service
@Transactional(readOnly = true)
public class SchoolService {

    private final SchoolRepository schools;
    private final SchoolClassProductRepository classProducts;
    private final CatalogQueryService catalog;

    public SchoolService(SchoolRepository schools, SchoolClassProductRepository classProducts,
                         CatalogQueryService catalog) {
        this.schools = schools;
        this.classProducts = classProducts;
        this.catalog = catalog;
    }

    public List<SchoolSummary> search(Long villageId, String q) {
        List<School> result = (q == null || q.isBlank())
                ? schools.findByVillageIdAndActiveTrueOrderByNameEnAsc(villageId)
                : schools.search(villageId, q.trim());
        return result.stream().map(SchoolSummary::from).toList();
    }

    public SchoolSummary get(Long id) {
        return SchoolSummary.from(load(id));
    }

    public List<String> classes(Long id) {
        return load(id).getClasses();
    }

    public ClassCatalog classCatalog(Long schoolId, String classLabel) {
        School school = load(schoolId);
        List<SchoolClassProduct> mappings =
                classProducts.findBySchoolIdAndClassLabelOrderByMandatoryDesc(schoolId, classLabel);

        // Resolve product cards from the catalog module in one batch.
        List<Long> productIds = mappings.stream().map(SchoolClassProduct::getProductId).toList();
        Map<Long, ProductCard> cards = catalog.cardsByIds(productIds).stream()
                .collect(Collectors.toMap(ProductCard::id, Function.identity()));

        ProductCard uniformSet = null;
        List<ClassCatalog.ApprovedItem> items = new java.util.ArrayList<>();
        for (SchoolClassProduct m : mappings) {
            ProductCard card = cards.get(m.getProductId());
            if (card == null) continue; // product inactive/removed
            if (card.combo() && uniformSet == null) {
                uniformSet = card; // first combo = the hero uniform set
            } else {
                items.add(new ClassCatalog.ApprovedItem(card, m.isMandatory()));
            }
        }
        return new ClassCatalog(SchoolSummary.from(school), classLabel, uniformSet, items);
    }

    private School load(Long id) {
        return schools.findById(id)
                .orElseThrow(() -> ApiException.notFound("School not found: " + id));
    }
}
