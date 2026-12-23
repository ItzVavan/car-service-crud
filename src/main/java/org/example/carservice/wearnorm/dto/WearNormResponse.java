package org.example.carservice.wearnorm.dto;

import java.math.BigDecimal;

/**
 * DTO-ответ REST API для норматива износа.
 */
public record WearNormResponse(
        Integer id,
        Integer categoryId,
        String categoryName,
        Integer modelId,
        String modelDisplayName,
        BigDecimal maxSafeWearPct,
        Integer recommendedReplaceKm
) {
}
