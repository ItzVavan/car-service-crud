package org.example.carservice.selection.dto;

import java.math.BigDecimal;

/**
 * Карточка подобранной совместимой автозапчасти.
 *
 * @param partId идентификатор запчасти
 * @param articleOem артикул OEM
 * @param partName наименование запчасти
 * @param manufacturerBrand производитель
 * @param unitPrice цена за единицу
 * @param stockQuantity остаток на складе
 * @param isOem признак оригинальной детали
 * @param installationNotes примечания по установке
 * @param inStock признак наличия на складе ({@code stockQuantity > 0})
 */
public record RecommendedPartDto(
        Integer partId,
        String articleOem,
        String partName,
        String manufacturerBrand,
        BigDecimal unitPrice,
        Integer stockQuantity,
        boolean isOem,
        String installationNotes,
        boolean inStock
) {
}
