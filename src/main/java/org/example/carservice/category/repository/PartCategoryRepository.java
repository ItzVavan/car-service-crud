package org.example.carservice.category.repository;

import org.example.carservice.category.entity.PartCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий Spring Data JPA для таблицы {@code part_categories}.
 */
public interface PartCategoryRepository extends JpaRepository<PartCategory, Integer> {

    List<PartCategory> findAllByOrderByCategoryNameAsc();

    Optional<PartCategory> findByCategoryNameIgnoreCase(String categoryName);
}
