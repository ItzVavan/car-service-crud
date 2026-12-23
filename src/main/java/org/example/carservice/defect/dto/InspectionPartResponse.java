package org.example.carservice.defect.dto;

import java.math.BigDecimal;

/**
 * DTO-ответ REST API для позиции дефектовочной ведомости.
 */
public record InspectionPartResponse(
        Integer id,
        Integer inspectionId,
        String inspectionLabel,
        Integer categoryId,
        String categoryName,
        BigDecimal measuredWearPct,
        Integer recommendedPartId,
        String recommendedPartName,
        String replacementUrgency
) {
}
