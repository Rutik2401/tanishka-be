package com.tanishka.school.api.dto;

/** A geography node (state/district/taluka/village) with localized + raw names. */
public record GeoNode(Long id, String name, String nameEn, String nameMr, String pincode) {

    public static GeoNode of(Long id, String name, String nameEn, String nameMr) {
        return new GeoNode(id, name, nameEn, nameMr, null);
    }
}
