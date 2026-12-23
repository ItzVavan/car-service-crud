package org.example.carservice.wearnorm.entity;

import jakarta.persistence.*;
import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.model.entity.CarModel;

import java.math.BigDecimal;

/**
 * JPA-сущность норматива износа узла для конкретной модели автомобиля (таблица {@code wear_norms}).
 */
@Entity
@Table(name = "wear_norms")
public class WearNorm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "norm_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private PartCategory category;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private CarModel model;

    @Column(name = "max_safe_wear_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxSafeWearPct;

    @Column(name = "recommended_replace_km", nullable = false)
    private Integer recommendedReplaceKm;

    public WearNorm() {
    }

    public WearNorm(PartCategory category, CarModel model, BigDecimal maxSafeWearPct, Integer recommendedReplaceKm) {
        this.category = category;
        this.model = model;
        this.maxSafeWearPct = maxSafeWearPct;
        this.recommendedReplaceKm = recommendedReplaceKm;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public PartCategory getCategory() {
        return category;
    }

    public void setCategory(PartCategory category) {
        this.category = category;
    }

    public CarModel getModel() {
        return model;
    }

    public void setModel(CarModel model) {
        this.model = model;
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
