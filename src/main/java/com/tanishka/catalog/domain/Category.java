package com.tanishka.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_mr", nullable = false)
    private String nameMr;

    @Column(nullable = false)
    private String kind;

    @Column(name = "icon_url")
    private String iconUrl;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Category() {}

    public Category(Long parentId, String slug, String nameEn, String nameMr, String kind,
                    String iconUrl, int sortOrder) {
        this.parentId = parentId;
        this.slug = slug;
        this.nameEn = nameEn;
        this.nameMr = nameMr;
        this.kind = kind;
        this.iconUrl = iconUrl;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public Long getParentId() { return parentId; }
    public String getSlug() { return slug; }
    public String getNameEn() { return nameEn; }
    public String getNameMr() { return nameMr; }
    public String getKind() { return kind; }
    public String getIconUrl() { return iconUrl; }
    public int getSortOrder() { return sortOrder; }
    public boolean isActive() { return active; }

    public void update(String nameEn, String nameMr, String kind, String iconUrl, int sortOrder, boolean active) {
        this.nameEn = nameEn;
        this.nameMr = nameMr;
        this.kind = kind;
        this.iconUrl = iconUrl;
        this.sortOrder = sortOrder;
        this.active = active;
    }
}
