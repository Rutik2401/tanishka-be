package com.tanishka.catalog.repo;

import com.tanishka.catalog.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByActiveTrueOrderBySortOrderAscNameEnAsc();

    Optional<Category> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
