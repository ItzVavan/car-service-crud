package org.example.carservice.part.dto;

import java.math.BigDecimal;

/**
 * DTO-ответ REST API для запчасти.
 */
public record PartResponse(
        Integer id,
        String articleOem,
        Integer categoryId,
        String categoryName,
        String partName,
        String manufacturerBrand,
        BigDecimal unitPrice,
        Integer stockQuantity
) {
}
