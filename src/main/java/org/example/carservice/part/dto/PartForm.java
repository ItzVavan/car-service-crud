package org.example.carservice.part.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO-форма создания и редактирования запчасти.
 */
public class PartForm {

    @NotBlank(message = "Введите OEM-артикул")
    @Size(max = 40, message = "Артикул не может превышать 40 символов")
    private String articleOem = "";

    @NotNull(message = "Выберите категорию")
    private Integer categoryId;

    @NotBlank(message = "Введите наименование запчасти")
    @Size(max = 120, message = "Наименование не может превышать 120 символов")
    private String partName = "";

    @NotBlank(message = "Укажите бренд производителя")
    @Size(max = 60, message = "Бренд производителя не может превышать 60 символов")
    private String manufacturerBrand = "";

    @NotNull(message = "Укажите цену")
    @DecimalMin(value = "0.00", message = "Цена не может быть отрицательной")
    @Digits(integer = 8, fraction = 2, message = "Некорректный формат цены")
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @NotNull(message = "Укажите остаток на складе")
    @Min(value = 0, message = "Количество на складе не может быть отрицательным")
    private Integer stockQuantity = 0;

    public PartForm() {
    }

    public PartForm(String articleOem, Integer categoryId, String partName,
                    String manufacturerBrand, BigDecimal unitPrice, Integer stockQuantity) {
        this.articleOem = articleOem;
        this.categoryId = categoryId;
        this.partName = partName;
        this.manufacturerBrand = manufacturerBrand;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
    }

    public String getArticleOem() {
        return articleOem;
    }

    public void setArticleOem(String articleOem) {
        this.articleOem = articleOem;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getManufacturerBrand() {
        return manufacturerBrand;
    }

    public void setManufacturerBrand(String manufacturerBrand) {
        this.manufacturerBrand = manufacturerBrand;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
}
