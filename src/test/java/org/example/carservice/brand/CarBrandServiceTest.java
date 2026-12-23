package org.example.carservice.brand;

import org.example.carservice.brand.dto.CarBrandForm;
import org.example.carservice.brand.entity.CarBrand;
import org.example.carservice.brand.repository.CarBrandRepository;
import org.example.carservice.brand.service.CarBrandService;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты сервиса управления марками автомобилей ({@link CarBrandService}).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис марок автомобилей (CarBrandService)")
class CarBrandServiceTest {

    @Mock
    private CarBrandRepository repository;

    @InjectMocks
    private CarBrandService service;

    @Test
    @DisplayName("Создание марки: обрезает пробелы и сохраняет запись")
    void createTrimsAndSavesBrand() {
        CarBrandForm form = new CarBrandForm("  Mazda  ", "  Япония ");
        when(repository.findByBrandNameIgnoreCase("Mazda")).thenReturn(Optional.empty());
        when(repository.save(any(CarBrand.class))).thenAnswer(inv -> {
            CarBrand b = inv.getArgument(0);
            b.setId(10);
            return b;
        });

        CarBrand created = service.create(form);

        assertEquals(10, created.getId());
        assertEquals("Mazda", created.getBrandName());
        assertEquals("Япония", created.getCountryOrigin());
        verify(repository).save(any(CarBrand.class));
    }

    @Test
    @DisplayName("Создание марки: выбрасывает DuplicateResourceException при дубликате")
    void createThrowsOnDuplicateName() {
        when(repository.findByBrandNameIgnoreCase("Toyota"))
                .thenReturn(Optional.of(new CarBrand("Toyota", "Япония")));

        assertThrows(DuplicateResourceException.class,
                () -> service.create(new CarBrandForm("Toyota", "Япония")));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Обновление марки: разрешает сохранить прежнее название той же записи")
    void updateAllowsSameNameForSameRecord() {
        CarBrand existing = new CarBrand("Toyota", "Япония");
        existing.setId(1);
        when(repository.findById(1)).thenReturn(Optional.of(existing));
        when(repository.findByBrandNameIgnoreCase("Toyota")).thenReturn(Optional.of(existing));
        when(repository.save(any(CarBrand.class))).thenAnswer(inv -> inv.getArgument(0));

        CarBrand updated = service.update(1, new CarBrandForm("Toyota", "Japan"));

        assertEquals("Japan", updated.getCountryOrigin());
    }

    @Test
    @DisplayName("Обновление марки: запрещает переименование в уже занятое название")
    void updateRejectsConflictWithAnotherBrand() {
        CarBrand first = new CarBrand("Toyota", "Япония");
        first.setId(1);
        CarBrand second = new CarBrand("Kia", "Южная Корея");
        second.setId(2);

        when(repository.findById(1)).thenReturn(Optional.of(first));
        when(repository.findByBrandNameIgnoreCase("Kia")).thenReturn(Optional.of(second));

        assertThrows(DuplicateResourceException.class,
                () -> service.update(1, new CarBrandForm("Kia", "Япония")));
    }

    @Test
    @DisplayName("Поиск по пустой строке возвращает полный список, по запросу — фильтрует")
    void searchHandlesBlankAndNonBlankQueries() {
        when(repository.findAllByOrderByBrandNameAsc()).thenReturn(List.of(new CarBrand("Toyota", "Япония")));
        when(repository.findByBrandNameContainingIgnoreCaseOrderByBrandNameAsc("toy"))
                .thenReturn(List.of(new CarBrand("Toyota", "Япония")));

        assertEquals(1, service.search("   ").size());
        assertEquals(1, service.search(" toy ").size());
        verify(repository).findAllByOrderByBrandNameAsc();
        verify(repository).findByBrandNameContainingIgnoreCaseOrderByBrandNameAsc("toy");
    }

    @Test
    @DisplayName("Поиск/удаление несуществующего ID выбрасывает ResourceNotFoundException")
    void findAndDeleteThrowWhenMissing() {
        when(repository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(999));
        assertThrows(ResourceNotFoundException.class, () -> service.delete(999));
    }
}
