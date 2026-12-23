package org.example.carservice.selection.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO-форма запроса автоматического подбора запчастей по модели ТС и измеренному износу.
 */
public class PartSelectionForm {

    @NotNull(message = "Выберите модель автомобиля")
    private Integer modelId;

    @NotNull(message = "Выберите категорию узла")
    private Integer categoryId;

    @NotNull(message = "Укажите измеренный процент износа")
    @DecimalMin(value = "0.00", message = "Износ не может быть меньше 0%")
    @DecimalMax(value = "100.00", message = "Износ не может превышать 100%")
    @Digits(integer = 3, fraction = 2, message = "Максимум 3 цифры до запятой и 2 после")
    private BigDecimal measuredWearPct = new BigDecimal("60.00");

    private boolean onlyInStock = false;

    private boolean preferOem = true;

    public PartSelectionForm() {
    }

    public PartSelectionForm(Integer modelId, Integer categoryId, BigDecimal measuredWearPct,
                             boolean onlyInStock, boolean preferOem) {
        this.modelId = modelId;
        this.categoryId = categoryId;
        this.measuredWearPct = measuredWearPct;
        this.onlyInStock = onlyInStock;
        this.preferOem = preferOem;
    }

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getMeasuredWearPct() {
        return measuredWearPct;
    }

    public void setMeasuredWearPct(BigDecimal measuredWearPct) {
        this.measuredWearPct = measuredWearPct;
    }

    public boolean isOnlyInStock() {
        return onlyInStock;
    }

    public void setOnlyInStock(boolean onlyInStock) {
        this.onlyInStock = onlyInStock;
    }

    public boolean isPreferOem() {
        return preferOem;
    }

    public void setPreferOem(boolean preferOem) {
        this.preferOem = preferOem;
    }
}
