package org.example.carservice.compatibility.dto;

/**
 * DTO-ответ REST API для совместимости запчасти с моделью.
 */
public record PartCompatibilityResponse(
        Integer id,
        Integer partId,
        String partLabel,
        Integer modelId,
        String modelDisplayName,
        Boolean isOem,
        String installationNotes
) {
}
