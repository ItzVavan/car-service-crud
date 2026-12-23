package org.example.carservice.car.dto;

import jakarta.validation.constraints.*;

/**
 * DTO-форма создания и редактирования автомобиля.
 */
public class CarForm {

    @NotBlank(message = "Введите VIN-код автомобиля")
    @Pattern(regexp = "^[A-Za-z0-9]{17}$", message = "VIN должен содержать ровно 17 латинских букв и цифр")
    private String vin = "";

    @NotNull(message = "Выберите модель автомобиля")
    private Integer modelId;

    @NotBlank(message = "Введите государственный номер")
    @Size(max = 15, message = "Госномер не может превышать 15 символов")
    private String licensePlate = "";

    @NotNull(message = "Укажите год выпуска")
    @Min(value = 1950, message = "Год выпуска не может быть меньше 1950")
    @Max(value = 2030, message = "Год выпуска не может быть больше 2030")
    private Integer productionYear = 2022;

    @NotNull(message = "Укажите текущий пробег")
    @Min(value = 0, message = "Пробег не может быть отрицательным")
    private Integer currentMileage = 0;

    public CarForm() {
    }

    public CarForm(String vin, Integer modelId, String licensePlate, Integer productionYear, Integer currentMileage) {
        this.vin = vin;
        this.modelId = modelId;
        this.licensePlate = licensePlate;
        this.productionYear = productionYear;
        this.currentMileage = currentMileage;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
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
}
