package org.example.carservice.car.repository;

import org.example.carservice.car.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий Spring Data JPA для таблицы {@code cars}.
 */
public interface CarRepository extends JpaRepository<Car, String> {

    List<Car> findAllByOrderByLicensePlateAsc();

    Optional<Car> findByLicensePlateIgnoreCase(String licensePlate);
}
