package org.example.carservice.brand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO-форма создания и редактирования марки автомобиля.
 */
public class CarBrandForm {

    @NotBlank(message = "Введите название марки")
    @Size(max = 50, message = "Название марки не может превышать 50 символов")
    private String brandName = "";

    @NotBlank(message = "Введите страну происхождения")
    @Size(max = 50, message = "Название страны не может превышать 50 символов")
    private String countryOrigin = "";

    public CarBrandForm() {
    }

    public CarBrandForm(String brandName, String countryOrigin) {
        this.brandName = brandName;
        this.countryOrigin = countryOrigin;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getCountryOrigin() {
        return countryOrigin;
    }

    public void setCountryOrigin(String countryOrigin) {
        this.countryOrigin = countryOrigin;
    }
}
