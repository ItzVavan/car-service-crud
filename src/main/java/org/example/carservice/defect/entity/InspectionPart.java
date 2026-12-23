package org.example.carservice.defect.entity;

import jakarta.persistence.*;
import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.inspection.entity.CarInspection;
import org.example.carservice.part.entity.Part;

import java.math.BigDecimal;

/**
 * JPA-сущность позиции дефектовочной ведомости (таблица {@code inspection_parts}).
 */
@Entity
@Table(name = "inspection_parts")
public class InspectionPart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "inspection_id", nullable = false)
    private CarInspection inspection;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private PartCategory category;

    @Column(name = "measured_wear_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal measuredWearPct;

    @ManyToOne
    @JoinColumn(name = "recommended_part_id")
    private Part recommendedPart;

    @Column(name = "replacement_urgency", nullable = false, length = 30)
    private String replacementUrgency = "Норма";

    public InspectionPart() {
    }

    public InspectionPart(CarInspection inspection, PartCategory category, BigDecimal measuredWearPct,
                          Part recommendedPart, String replacementUrgency) {
        this.inspection = inspection;
        this.category = category;
        this.measuredWearPct = measuredWearPct;
        this.recommendedPart = recommendedPart;
        this.replacementUrgency = replacementUrgency;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public CarInspection getInspection() {
        return inspection;
    }

    public void setInspection(CarInspection inspection) {
        this.inspection = inspection;
    }

    public PartCategory getCategory() {
        return category;
    }

    public void setCategory(PartCategory category) {
        this.category = category;
    }

    public BigDecimal getMeasuredWearPct() {
        return measuredWearPct;
    }

    public void setMeasuredWearPct(BigDecimal measuredWearPct) {
        this.measuredWearPct = measuredWearPct;
    }

    public Part getRecommendedPart() {
        return recommendedPart;
    }

    public void setRecommendedPart(Part recommendedPart) {
        this.recommendedPart = recommendedPart;
    }

    public String getReplacementUrgency() {
        return replacementUrgency;
    }

    public void setReplacementUrgency(String replacementUrgency) {
        this.replacementUrgency = replacementUrgency;
    }
}
