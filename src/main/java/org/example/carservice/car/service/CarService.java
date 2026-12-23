package org.example.carservice.car.service;

import org.example.carservice.car.dto.CarForm;
import org.example.carservice.car.dto.CarResponse;
import org.example.carservice.car.entity.Car;
import org.example.carservice.car.repository.CarRepository;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.model.service.CarModelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для реестра автомобилей.
 */
@Service
public class CarService {

    private final CarRepository repository;
    private final CarModelService modelService;

    public CarService(CarRepository repository, CarModelService modelService) {
        this.repository = repository;
        this.modelService = modelService;
    }

    public List<Car> findAll() {
        return repository.findAllByOrderByLicensePlateAsc();
    }

    public long count() {
        return repository.count();
    }

    public Car findByVin(String vin) {
        String normalized = vin.trim().toUpperCase();
        return repository.findById(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль с VIN " + normalized + " не найден"));
    }

    @Transactional
    public Car create(CarForm form) {
        String normalizedVin = form.getVin().trim().toUpperCase();
        String plate = form.getLicensePlate().trim().toUpperCase();

        if (repository.existsById(normalizedVin)) {
            throw new DuplicateResourceException("Автомобиль с VIN «" + normalizedVin + "» уже зарегистрирован");
        }
        if (repository.findByLicensePlateIgnoreCase(plate).isPresent()) {
            throw new DuplicateResourceException("Автомобиль с госномером «" + plate + "» уже зарегистрирован");
        }

        return repository.save(new Car(
                normalizedVin,
                modelService.findById(form.getModelId()),
                plate,
                form.getProductionYear(),
                form.getCurrentMileage()
        ));
    }

    @Transactional
    public Car update(String vin, CarForm form) {
        Car car = findByVin(vin);
        String plate = form.getLicensePlate().trim().toUpperCase();

        repository.findByLicensePlateIgnoreCase(plate)
                .filter(existing -> !existing.getVin().equals(car.getVin()))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Госномер «" + plate + "» уже занят другим автомобилем");
                });

        car.setModel(modelService.findById(form.getModelId()));
        car.setLicensePlate(plate);
        car.setProductionYear(form.getProductionYear());
        car.setCurrentMileage(form.getCurrentMileage());
        return repository.save(car);
    }

    @Transactional
    public void delete(String vin) {
        repository.delete(findByVin(vin));
    }

    public CarResponse toResponse(Car car) {
        return new CarResponse(
                car.getVin(),
                car.getModel().getId(),
                car.getModel().getDisplayName(),
                car.getLicensePlate(),
                car.getProductionYear(),
                car.getCurrentMileage()
        );
    }
}
