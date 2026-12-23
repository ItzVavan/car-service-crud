package org.example.carservice.car;

import org.example.carservice.brand.entity.CarBrand;
import org.example.carservice.car.dto.CarForm;
import org.example.carservice.car.entity.Car;
import org.example.carservice.car.repository.CarRepository;
import org.example.carservice.car.service.CarService;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.model.entity.CarModel;
import org.example.carservice.model.service.CarModelService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты сервиса реестра автомобилей ({@link CarService}).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис автомобилей (CarService)")
class CarServiceTest {

    @Mock
    private CarRepository repository;

    @Mock
    private CarModelService modelService;

    @InjectMocks
    private CarService service;

    private CarModel sampleModel() {
        CarBrand brand = new CarBrand("Toyota", "Япония");
        brand.setId(1);
        CarModel model = new CarModel(brand, "Camry", "XV70", "Седан");
        model.setId(1);
        return model;
    }

    @Test
    @DisplayName("Регистрация автомобиля нормализует VIN и госномер в верхний регистр")
    void createNormalizesVinAndPlate() {
        CarForm form = new CarForm("jtnb11hk303012345", 1, "а123вс159", 2021, 50000);
        when(repository.existsById("JTNB11HK303012345")).thenReturn(false);
        when(repository.findByLicensePlateIgnoreCase("А123ВС159")).thenReturn(Optional.empty());
        when(modelService.findById(1)).thenReturn(sampleModel());
        when(repository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        Car saved = service.create(form);

        assertEquals("JTNB11HK303012345", saved.getVin());
        assertEquals("А123ВС159", saved.getLicensePlate());
    }

    @Test
    @DisplayName("Регистрация автомобиля отклоняет дубликат VIN")
    void createThrowsOnDuplicateVin() {
        when(repository.existsById("JTNB11HK303012345")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> service.create(new CarForm("JTNB11HK303012345", 1, "А123ВС159", 2020, 1000)));
    }

    @Test
    @DisplayName("Регистрация автомобиля отклоняет дубликат госномера")
    void createThrowsOnDuplicatePlate() {
        Car existing = new Car("WVWZZZ6RZHY054321", sampleModel(), "А123ВС159", 2020, 1000);
        when(repository.existsById("JTNB11HK303012345")).thenReturn(false);
        when(repository.findByLicensePlateIgnoreCase("А123ВС159")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateResourceException.class,
                () -> service.create(new CarForm("JTNB11HK303012345", 1, "А123ВС159", 2020, 1000)));
    }

    @Test
    @DisplayName("Поиск по несуществующему VIN выбрасывает ResourceNotFoundException")
    void findByVinThrowsWhenNotFound() {
        when(repository.findById("UNKNOWN0000000000")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findByVin("unknown0000000000"));
    }
}
