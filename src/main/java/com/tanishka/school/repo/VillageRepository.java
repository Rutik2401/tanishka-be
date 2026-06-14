package com.tanishka.school.repo;

import com.tanishka.school.domain.Village;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VillageRepository extends JpaRepository<Village, Long> {
    List<Village> findByTalukaIdOrderByNameEnAsc(Long talukaId);
}
