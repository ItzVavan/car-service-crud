package org.example.carservice.selection.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Результат автоматического подбора запчастей и оценки степени износа узла.
 */
public record PartSelectionResult(
        Integer modelId,
        String modelDisplayName,
        Integer categoryId,
        String categoryName,
        BigDecimal measuredWearPct,
        BigDecimal maxSafeWearPct,
        Integer recommendedReplaceKm,
        boolean normFromDatabase,
        String urgency,
        String verdictMessage,
        List<RecommendedPartDto> recommendedParts,
        List<RecommendedPartDto> otherCategoryParts
) {
    /**
     * Упрощённый конструктор для обратной совместимости.
     */
    public PartSelectionResult(
            Integer modelId,
            String modelDisplayName,
            Integer categoryId,
            String categoryName,
            BigDecimal measuredWearPct,
            BigDecimal maxSafeWearPct,
            Integer recommendedReplaceKm,
            boolean normFromDatabase,
            String urgency,
            String verdictMessage,
            List<RecommendedPartDto> recommendedParts
    ) {
        this(modelId, modelDisplayName, categoryId, categoryName, measuredWearPct,
                maxSafeWearPct, recommendedReplaceKm, normFromDatabase, urgency,
                verdictMessage, recommendedParts, List.of());
    }
}
