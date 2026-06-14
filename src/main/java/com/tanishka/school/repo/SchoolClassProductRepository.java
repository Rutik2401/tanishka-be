package com.tanishka.school.repo;

import com.tanishka.school.domain.SchoolClassProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SchoolClassProductRepository extends JpaRepository<SchoolClassProduct, Long> {

    List<SchoolClassProduct> findBySchoolIdAndClassLabelOrderByMandatoryDesc(Long schoolId, String classLabel);
}
