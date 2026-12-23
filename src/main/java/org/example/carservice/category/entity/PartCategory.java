package org.example.carservice.category.entity;

import jakarta.persistence.*;
import org.example.carservice.selection.model.DiagnosticMode;

/**
 * JPA-сущность функциональной категории узлов и запчастей (таблица {@code part_categories}).
 */
@Entity
@Table(name = "part_categories")
public class PartCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer id;

    @Column(name = "category_name", nullable = false, unique = true, length = 80)
    private String categoryName;

    @Column(name = "system_type", nullable = false, length = 50)
    private String systemType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    public PartCategory() {
    }

    public PartCategory(String categoryName, String systemType, String description) {
        this.categoryName = categoryName;
        this.systemType = systemType;
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSystemType() {
        return systemType;
    }

    public void setSystemType(String systemType) {
        this.systemType = systemType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Возвращает рекомендованный режим диагностики для данной категории узла.
     *
     * @return {@link DiagnosticMode} для шаблонов и сервисов
     */
    @Transient
    public DiagnosticMode getDefaultDiagnosticMode() {
        return DiagnosticMode.detectForCategory(this);
    }
}
