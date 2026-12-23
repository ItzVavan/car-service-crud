package org.example.carservice.defect.dto;

import jakarta.validation.constraints.*;
import org.example.carservice.selection.model.DefectCondition;
import org.example.carservice.selection.model.DiagnosticMode;

import java.math.BigDecimal;

/**
 * DTO-форма создания и редактирования позиции дефектовочной ведомости.
 * Поддерживает линейный износ (%), бинарный механический дефект и расчёт по пробегу (км),
 * а также автоматическое определение срочности ({@code "Авто"}) и автоподбор запчасти.
 */
public class InspectionPartForm {

    @NotNull(message = "Выберите осмотр")
    private Integer inspectionId;

    @NotNull(message = "Выберите категорию узла")
    private Integer categoryId;

    private DiagnosticMode diagnosticMode;

    @DecimalMin(value = "0.00", message = "Износ не может быть меньше 0%")
    @DecimalMax(value = "100.00", message = "Износ не может превышать 100%")
    @Digits(integer = 3, fraction = 2, message = "Максимум 3 цифры до запятой и 2 после")
    private BigDecimal measuredWearPct = BigDecimal.ZERO;

    private DefectCondition defectCondition = DefectCondition.BROKEN;

    @Min(value = 0, message = "Пробег с последней замены не может быть отрицательным")
    private Integer kmSinceReplacement = 30000;

    private Integer recommendedPartId;

    @NotBlank(message = "Выберите срочность замены")
    @Pattern(regexp = "^(Авто|Норма|Плановая|Критическая)$",
            message = "Допустимые значения: Авто, Норма, Плановая, Критическая")
    private String replacementUrgency = "Авто";

    public InspectionPartForm() {
    }

    public InspectionPartForm(Integer inspectionId, Integer categoryId, BigDecimal measuredWearPct,
                              Integer recommendedPartId, String replacementUrgency) {
        this.inspectionId = inspectionId;
        this.categoryId = categoryId;
        this.measuredWearPct = measuredWearPct;
        this.recommendedPartId = recommendedPartId;
        this.replacementUrgency = replacementUrgency;
    }

    public Integer getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(Integer inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public DiagnosticMode getDiagnosticMode() {
        return diagnosticMode;
    }

    public void setDiagnosticMode(DiagnosticMode diagnosticMode) {
        this.diagnosticMode = diagnosticMode;
    }

    public BigDecimal getMeasuredWearPct() {
        return measuredWearPct;
    }

    public void setMeasuredWearPct(BigDecimal measuredWearPct) {
        this.measuredWearPct = measuredWearPct;
    }

    public DefectCondition getDefectCondition() {
        return defectCondition;
    }

    public void setDefectCondition(DefectCondition defectCondition) {
        this.defectCondition = defectCondition;
    }

    public Integer getKmSinceReplacement() {
        return kmSinceReplacement;
    }

    public void setKmSinceReplacement(Integer kmSinceReplacement) {
        this.kmSinceReplacement = kmSinceReplacement;
    }

    public Integer getRecommendedPartId() {
        return recommendedPartId;
    }

    public void setRecommendedPartId(Integer recommendedPartId) {
        this.recommendedPartId = recommendedPartId;
    }

    public String getReplacementUrgency() {
        return replacementUrgency;
    }

    public void setReplacementUrgency(String replacementUrgency) {
        this.replacementUrgency = replacementUrgency;
    }
}
