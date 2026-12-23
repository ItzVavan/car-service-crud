package org.example.carservice.compatibility.repository;

import org.example.carservice.compatibility.entity.PartCompatibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Репозиторий Spring Data JPA для таблицы {@code part_compatibility}.
 */
public interface PartCompatibilityRepository extends JpaRepository<PartCompatibility, Integer> {

    /** @return все связи совместимости, отсортированные по ID */
    List<PartCompatibility> findAllByOrderByIdAsc();

    /**
     * Возвращает совместимые запчасти для указанной модели автомобиля и категории узла.
     *
     * @param modelId идентификатор модели автомобиля
     * @param categoryId идентификатор категории запчастей
     * @return список записей совместимости
     */
    List<PartCompatibility> findByModelIdAndPartCategoryId(Integer modelId, Integer categoryId);
}
