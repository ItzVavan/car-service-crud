package org.example.carservice.inspection.repository;

import org.example.carservice.inspection.entity.CarInspection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Репозиторий Spring Data JPA для таблицы {@code car_inspections}.
 */
public interface CarInspectionRepository extends JpaRepository<CarInspection, Integer> {

    List<CarInspection> findAllByOrderByInspectionDateDesc();
}
