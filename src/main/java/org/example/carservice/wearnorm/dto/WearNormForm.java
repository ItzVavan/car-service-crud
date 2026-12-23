package org.example.carservice.wearnorm.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO-форма создания и редактирования норматива износа.
 */
public class WearNormForm {

    @NotNull(message = "Выберите категорию запчастей")
    private Integer categoryId;

    @NotNull(message = "Выберите модель автомобиля")
    private Integer modelId;

    @NotNull(message = "Укажите допустимый процент износа")
    @DecimalMin(value = "0.00", message = "Процент износа не может быть меньше 0")
    @DecimalMax(value = "100.00", message = "Процент износа не может превышать 100")
    @Digits(integer = 3, fraction = 2, message = "Максимум 3 цифры до запятой и 2 после")
    private BigDecimal maxSafeWearPct = new BigDecimal("75.00");

    @NotNull(message = "Укажите рекомендуемый пробег замены")
    @Min(value = 1, message = "Пробег замены должен быть больше 0")
    private Integer recommendedReplaceKm = 40000;

    public WearNormForm() {
    }

    public WearNormForm(Integer categoryId, Integer modelId, BigDecimal maxSafeWearPct, Integer recommendedReplaceKm) {
        this.categoryId = categoryId;
        this.modelId = modelId;
        this.maxSafeWearPct = maxSafeWearPct;
        this.recommendedReplaceKm = recommendedReplaceKm;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }

    public BigDecimal getMaxSafeWearPct() {
        return maxSafeWearPct;
    }

    public void setMaxSafeWearPct(BigDecimal maxSafeWearPct) {
        this.maxSafeWearPct = maxSafeWearPct;
    }

    public Integer getRecommendedReplaceKm() {
        return recommendedReplaceKm;
    }

    public void setRecommendedReplaceKm(Integer recommendedReplaceKm) {
        this.recommendedReplaceKm = recommendedReplaceKm;
    }
}
