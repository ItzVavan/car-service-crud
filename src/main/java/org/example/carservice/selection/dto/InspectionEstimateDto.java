package org.example.carservice.selection.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Итоговая дефектовочная смета стоимости запчастей по диагностическому осмотру.
 */
public record InspectionEstimateDto(
        Integer inspectionId,
        String inspectionLabel,
        String carDisplayName,
        String inspectorFio,
        int totalItems,
        int criticalCount,
        int plannedCount,
        int normalCount,
        int missingStockCount,
        BigDecimal totalRepairPartsCost,
        BigDecimal criticalPartsCost,
        List<InspectionEstimateItemDto> items
) {
}
