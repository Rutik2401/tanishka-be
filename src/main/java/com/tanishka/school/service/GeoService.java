package com.tanishka.school.service;

import com.tanishka.common.i18n.Locales;
import com.tanishka.school.api.dto.GeoNode;
import com.tanishka.school.repo.DistrictRepository;
import com.tanishka.school.repo.StateRepository;
import com.tanishka.school.repo.TalukaRepository;
import com.tanishka.school.repo.VillageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Read-only geography drill-down (state → district → taluka → village). */
@Service
@Transactional(readOnly = true)
public class GeoService {

    private final StateRepository states;
    private final DistrictRepository districts;
    private final TalukaRepository talukas;
    private final VillageRepository villages;

    public GeoService(StateRepository states, DistrictRepository districts,
                      TalukaRepository talukas, VillageRepository villages) {
        this.states = states;
        this.districts = districts;
        this.talukas = talukas;
        this.villages = villages;
    }

    public List<GeoNode> listStates() {
        return states.findAllByOrderByNameEnAsc().stream()
                .map(s -> GeoNode.of(s.getId(), Locales.pick(s.getNameMr(), s.getNameEn()), s.getNameEn(), s.getNameMr()))
                .toList();
    }

    public List<GeoNode> listDistricts(Long stateId) {
        return districts.findByStateIdOrderByNameEnAsc(stateId).stream()
                .map(d -> GeoNode.of(d.getId(), Locales.pick(d.getNameMr(), d.getNameEn()), d.getNameEn(), d.getNameMr()))
                .toList();
    }

    public List<GeoNode> listTalukas(Long districtId) {
        return talukas.findByDistrictIdOrderByNameEnAsc(districtId).stream()
                .map(t -> GeoNode.of(t.getId(), Locales.pick(t.getNameMr(), t.getNameEn()), t.getNameEn(), t.getNameMr()))
                .toList();
    }

    public List<GeoNode> listVillages(Long talukaId) {
        return villages.findByTalukaIdOrderByNameEnAsc(talukaId).stream()
                .map(v -> new GeoNode(v.getId(), Locales.pick(v.getNameMr(), v.getNameEn()),
                        v.getNameEn(), v.getNameMr(), v.getPincode()))
                .toList();
    }
}
