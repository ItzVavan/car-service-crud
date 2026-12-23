package org.example.carservice.car.entity;

import jakarta.persistence.*;
import org.example.carservice.model.entity.CarModel;

/**
 * JPA-сущность автомобиля (таблица {@code cars}).
 */
@Entity
@Table(name = "cars")
public class Car {

    @Id
    @Column(name = "vin", length = 17, nullable = false, columnDefinition = "CHAR(17)")
    private String vin;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private CarModel model;

    @Column(name = "license_plate", nullable = false, unique = true, length = 15)
    private String licensePlate;

    @Column(name = "production_year", nullable = false)
    private Integer productionYear;

    @Column(name = "current_mileage", nullable = false)
    private Integer currentMileage = 0;

    public Car() {
    }

    public Car(String vin, CarModel model, String licensePlate, Integer productionYear, Integer currentMileage) {
        this.vin = vin;
        this.model = model;
        this.licensePlate = licensePlate;
        this.productionYear = productionYear;
        this.currentMileage = currentMileage;
    }

    public String getVin() {
        return vin == null ? null : vin.trim();
    }

    public void setVin(String vin) {
        this.vin = vin == null ? null : vin.trim().toUpperCase();
    }

    public CarModel getModel() {
        return model;
    }

    public void setModel(CarModel model) {
        this.model = model;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public Integer getProductionYear() {
        return productionYear;
    }

    public void setProductionYear(Integer productionYear) {
        this.productionYear = productionYear;
    }

    public Integer getCurrentMileage() {
        return currentMileage;
    }

    public void setCurrentMileage(Integer currentMileage) {
        this.currentMileage = currentMileage;
    }

    /** @return читаемое описание автомобиля для выпадающих списков */
    public String getDisplayLabel() {
        return licensePlate + " — " + (model != null ? model.getDisplayName() : "") + " [" + getVin() + "]";
    }
}
