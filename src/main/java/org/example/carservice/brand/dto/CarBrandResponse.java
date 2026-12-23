package org.example.carservice.brand.dto;

/**
 * DTO-ответ REST API для марки автомобиля.
 *
 * @param id идентификатор марки
 * @param brandName название марки
 * @param countryOrigin страна происхождения
 */
public record CarBrandResponse(Integer id, String brandName, String countryOrigin) {
}
