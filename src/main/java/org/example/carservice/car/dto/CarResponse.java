package org.example.carservice.car.dto;

/**
 * DTO-ответ REST API для автомобиля.
 */
public record CarResponse(
        String vin,
        Integer modelId,
        String modelDisplayName,
        String licensePlate,
        Integer productionYear,
        Integer currentMileage
) {
}
