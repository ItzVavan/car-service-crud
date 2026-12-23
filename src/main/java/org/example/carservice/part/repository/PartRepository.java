package org.example.carservice.part.repository;

import org.example.carservice.part.entity.Part;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий Spring Data JPA для таблицы {@code parts}.
 */
public interface PartRepository extends JpaRepository<Part, Integer> {

    List<Part> findAllByOrderByPartNameAsc();

    List<Part> findByPartNameContainingIgnoreCaseOrArticleOemContainingIgnoreCaseOrderByPartNameAsc(
            String partName, String articleOem);

    Optional<Part> findByArticleOemIgnoreCase(String articleOem);

    /**
     * Возвращает все запчасти указанной категории, отсортированные по возрастанию цены.
     *
     * @param categoryId идентификатор категории узла
     * @return список запчастей категории
     */
    List<Part> findByCategoryIdOrderByUnitPriceAsc(Integer categoryId);
}
