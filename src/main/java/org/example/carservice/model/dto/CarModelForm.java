package org.example.carservice.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO-форма создания и редактирования модели автомобиля.
 */
public class CarModelForm {

    @NotNull(message = "Выберите марку автомобиля")
    private Integer brandId;

    @NotBlank(message = "Введите название модели")
    @Size(max = 50, message = "Название модели не может превышать 50 символов")
    private String modelName = "";

    @Size(max = 30, message = "Поколение не может превышать 30 символов")
    private String generation = "";

    @NotBlank(message = "Укажите тип кузова")
    @Size(max = 30, message = "Тип кузова не может превышать 30 символов")
    private String bodyType = "Седан";

    public CarModelForm() {
    }

    public CarModelForm(Integer brandId, String modelName, String generation, String bodyType) {
        this.brandId = brandId;
        this.modelName = modelName;
        this.generation = generation == null ? "" : generation;
        this.bodyType = bodyType;
    }

    public Integer getBrandId() {
        return brandId;
    }

    public void setBrandId(Integer brandId) {
        this.brandId = brandId;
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
}
