package org.example.carservice.part;

import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.part.dto.PartForm;
import org.example.carservice.part.entity.Part;
import org.example.carservice.part.repository.PartRepository;
import org.example.carservice.part.service.PartService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты сервиса каталога запчастей ({@link PartService}).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис каталога запчастей (PartService)")
class PartServiceTest {

    @Mock
    private PartRepository repository;

    @Mock
    private PartCategoryService categoryService;

    @InjectMocks
    private PartService service;

    @Test
    @DisplayName("Создание запчасти приводит OEM-артикул к верхнему регистру")
    void createUppercasesArticle() {
        PartCategory cat = new PartCategory("Колодки", "Тормозная система", null);
        cat.setId(1);
        when(repository.findByArticleOemIgnoreCase("GDB3674")).thenReturn(Optional.empty());
        when(categoryService.findById(1)).thenReturn(cat);
        when(repository.save(any(Part.class))).thenAnswer(inv -> inv.getArgument(0));

        Part saved = service.create(new PartForm("gdb3674", 1, "Колодки TRW", "TRW", new BigDecimal("4900.00"), 5));

        assertEquals("GDB3674", saved.getArticleOem());
        assertEquals(5, saved.getStockQuantity());
    }

    @Test
    @DisplayName("Создание запчасти с существующим артикулом выбрасывает DuplicateResourceException")
    void createRejectsDuplicateArticle() {
        Part existing = new Part("GDB3674", new PartCategory(), "Колодки", "TRW", BigDecimal.TEN, 1);
        when(repository.findByArticleOemIgnoreCase("GDB3674")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateResourceException.class,
                () -> service.create(new PartForm("gdb3674", 1, "Дубликат", "TRW", BigDecimal.TEN, 1)));
    }

    @Test
    @DisplayName("Поиск отсутствующей запчасти выбрасывает ResourceNotFoundException")
    void findByIdThrowsWhenMissing() {
        when(repository.findById(404)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(404));
    }
}
