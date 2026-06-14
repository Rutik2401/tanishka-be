package com.tanishka.school.repo;

import com.tanishka.school.domain.District;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DistrictRepository extends JpaRepository<District, Long> {
    List<District> findByStateIdOrderByNameEnAsc(Long stateId);
}
