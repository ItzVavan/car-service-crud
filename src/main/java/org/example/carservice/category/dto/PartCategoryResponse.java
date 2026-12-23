package org.example.carservice.category.dto;

/**
 * DTO-ответ REST API для категории запчастей.
 */
public record PartCategoryResponse(
        Integer id,
        String categoryName,
        String systemType,
        String description
) {
}
