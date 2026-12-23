package org.example.carservice.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO-форма создания и редактирования категории запчастей.
 */
public class PartCategoryForm {

    @NotBlank(message = "Введите название категории")
    @Size(max = 80, message = "Название категории не может превышать 80 символов")
    private String categoryName = "";

    @NotBlank(message = "Укажите систему автомобиля")
    @Size(max = 50, message = "Название системы не может превышать 50 символов")
    private String systemType = "";

    @Size(max = 1000, message = "Описание не может превышать 1000 символов")
    private String description = "";

    public PartCategoryForm() {
    }

    public PartCategoryForm(String categoryName, String systemType, String description) {
        this.categoryName = categoryName;
        this.systemType = systemType;
        this.description = description == null ? "" : description;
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
}
