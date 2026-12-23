package org.example.carservice.brand.repository;

import org.example.carservice.brand.entity.CarBrand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий Spring Data JPA для таблицы {@code car_brands}.
 */
public interface CarBrandRepository extends JpaRepository<CarBrand, Integer> {

    /** @return все марки, отсортированные по алфавиту */
    List<CarBrand> findAllByOrderByBrandNameAsc();

    /** Ищет марки по части названия без учёта регистра. */
    List<CarBrand> findByBrandNameContainingIgnoreCaseOrderByBrandNameAsc(String query);

    /** Находит марку по точному названию без учёта регистра. */
    Optional<CarBrand> findByBrandNameIgnoreCase(String brandName);
}
