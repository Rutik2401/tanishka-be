package com.tanishka.school.repo;

import com.tanishka.school.domain.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SchoolRepository extends JpaRepository<School, Long> {

    List<School> findByVillageIdAndActiveTrueOrderByNameEnAsc(Long villageId);

    /** Typeahead by name (en/mr) or UDISE within a village. */
    @Query("""
            SELECT s FROM School s
            WHERE s.villageId = :villageId AND s.active = true
              AND (:q IS NULL
                   OR LOWER(s.nameEn) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR s.nameMr LIKE CONCAT('%', :q, '%')
                   OR s.udiseCode LIKE CONCAT('%', :q, '%'))
            ORDER BY s.nameEn ASC
            """)
    List<School> search(@Param("villageId") Long villageId, @Param("q") String q);
}
