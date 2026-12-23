package org.example.carservice.model.dto;

/**
 * DTO-ответ REST API для модели автомобиля.
 */
public record CarModelResponse(
        Integer id,
        Integer brandId,
        String brandName,
        String modelName,
        String generation,
        String bodyType
) {
}
