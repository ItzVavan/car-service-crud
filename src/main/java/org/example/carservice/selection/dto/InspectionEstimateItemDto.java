package org.example.carservice.selection.dto;

import java.math.BigDecimal;

/**
 * Позиция дефектовочной сметы по диагностическому осмотру.
 */
public record InspectionEstimateItemDto(
        Integer recordId,
        String categoryName,
        BigDecimal measuredWearPct,
        String conditionDisplay,
        String replacementUrgency,
        String recommendedPartLabel,
        BigDecimal unitPrice,
        boolean inStock,
        boolean includedInEstimate
) {
}
