package org.example.carservice.selection.dto;

import org.example.carservice.selection.model.DiagnosticMode;

import java.math.BigDecimal;
import java.util.List;

/**
 * Результат автоматического подбора запчастей и оценки состояния узла.
 */
public record PartSelectionResult(
        Integer modelId,
        String modelDisplayName,
        Integer categoryId,
        String categoryName,
        DiagnosticMode diagnosticMode,
        String diagnosticSummary,
        BigDecimal measuredWearPct,
        BigDecimal maxSafeWearPct,
        Integer recommendedReplaceKm,
        boolean normFromDatabase,
        String urgency,
        String verdictMessage,
        List<RecommendedPartDto> recommendedParts,
        List<RecommendedPartDto> otherCategoryParts
) {
}
