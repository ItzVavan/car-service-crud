package org.example.carservice.wearnorm.repository;

import org.example.carservice.wearnorm.entity.WearNorm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий Spring Data JPA для таблицы {@code wear_norms}.
 */
public interface WearNormRepository extends JpaRepository<WearNorm, Integer> {

    /** @return все нормативы износа, отсортированные по ID */
    List<WearNorm> findAllByOrderByIdAsc();

    /**
     * Находит норматив износа для конкретной категории узла и модели автомобиля.
     *
     * @param categoryId идентификатор категории
     * @param modelId идентификатор модели автомобиля
     * @return норматив износа, если задан в базе данных
     */
    Optional<WearNorm> findByCategoryIdAndModelId(Integer categoryId, Integer modelId);
}
