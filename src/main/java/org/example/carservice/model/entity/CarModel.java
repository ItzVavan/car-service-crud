package org.example.carservice.model.entity;

import jakarta.persistence.*;
import org.example.carservice.brand.entity.CarBrand;

/**
 * JPA-сущность модели автомобиля (таблица {@code car_models}).
 */
@Entity
@Table(name = "car_models")
public class CarModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "model_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private CarBrand brand;

    @Column(name = "model_name", nullable = false, length = 50)
    private String modelName;

    @Column(name = "generation", length = 30)
    private String generation;

    @Column(name = "body_type", nullable = false, length = 30)
    private String bodyType = "Седан";

    public CarModel() {
    }

    public CarModel(CarBrand brand, String modelName, String generation, String bodyType) {
        this.brand = brand;
        this.modelName = modelName;
        this.generation = generation;
        this.bodyType = bodyType;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public CarBrand getBrand() {
        return brand;
    }

    public void setBrand(CarBrand brand) {
        this.brand = brand;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getGeneration() {
        return generation;
    }

    public void setGeneration(String generation) {
        this.generation = generation;
    }

    public String getBodyType() {
        return bodyType;
    }

    public void setBodyType(String bodyType) {
        this.bodyType = bodyType;
    }

    /** @return читаемое имя модели для выпадающих списков */
    public String getDisplayName() {
        String base = (brand != null ? brand.getBrandName() + " " : "") + modelName;
        if (generation != null && !generation.isBlank()) {
            return base + " (" + generation + ")";
        }
        return base;
    }
}
