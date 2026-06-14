package com.tanishka.school.api.dto;

import com.tanishka.common.i18n.Locales;
import com.tanishka.school.domain.School;

import java.util.List;

/** School projection for lists and detail in the drill-down. */
public record SchoolSummary(
        Long id,
        String name,
        String nameEn,
        String nameMr,
        String udiseCode,
        String schoolType,
        Long villageId,
        List<String> classes
) {
    public static SchoolSummary from(School s) {
        return new SchoolSummary(
                s.getId(),
                Locales.pick(s.getNameMr(), s.getNameEn()),
                s.getNameEn(),
                s.getNameMr(),
                s.getUdiseCode(),
                s.getSchoolType(),
                s.getVillageId(),
                s.getClasses());
    }
}
