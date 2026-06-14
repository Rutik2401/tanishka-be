package com.tanishka.school.repo;

import com.tanishka.school.domain.Taluka;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TalukaRepository extends JpaRepository<Taluka, Long> {
    List<Taluka> findByDistrictIdOrderByNameEnAsc(Long districtId);
}
