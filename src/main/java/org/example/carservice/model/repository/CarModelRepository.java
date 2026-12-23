package org.example.carservice.model.repository;

import org.example.carservice.model.entity.CarModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Репозиторий Spring Data JPA для таблицы {@code car_models}.
 */
public interface CarModelRepository extends JpaRepository<CarModel, Integer> {

    List<CarModel> findAllByOrderByBrandBrandNameAscModelNameAsc();
}
