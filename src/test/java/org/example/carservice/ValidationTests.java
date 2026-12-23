package org.example.carservice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.example.carservice.brand.dto.CarBrandForm;
import org.example.carservice.car.dto.CarForm;
import org.example.carservice.category.dto.PartCategoryForm;
import org.example.carservice.compatibility.dto.PartCompatibilityForm;
import org.example.carservice.defect.dto.InspectionPartForm;
import org.example.carservice.inspection.dto.CarInspectionForm;
import org.example.carservice.model.dto.CarModelForm;
import org.example.carservice.part.dto.PartForm;
import org.example.carservice.selection.dto.PartSelectionForm;
import org.example.carservice.wearnorm.dto.WearNormForm;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Комплексные модульные тесты валидации DTO-форм (корректные данные, граничные значения и некорректный ввод).
 */
@DisplayName("Валидация входных форм (DTO)")
class ValidationTests {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Nested
    @DisplayName("Марки и модели автомобилей")
    class BrandAndModelValidation {

        @Test
        @DisplayName("Отклоняет пустые и пробельные поля марки")
        void brandFormRejectsBlankFields() {
            CarBrandForm form = new CarBrandForm("   ", "");
            Set<ConstraintViolation<CarBrandForm>> violations = validator.validate(form);
            assertEquals(2, violations.size());
        }

        @Test
        @DisplayName("Отклоняет слишком длинное название марки (> 50 символов)")
        void brandFormRejectsTooLongName() {
            CarBrandForm form = new CarBrandForm("A".repeat(51), "Япония");
            assertEquals(1, validator.validate(form).size());
        }

        @Test
        @DisplayName("Принимает корректную марку автомобиля")
        void brandFormAcceptsValidInput() {
            CarBrandForm form = new CarBrandForm("Toyota", "Япония");
            assertTrue(validator.validate(form).isEmpty());
        }

        @Test
        @DisplayName("Отклоняет модель без выбранной марки и названия")
        void modelFormRejectsMissingBrandAndName() {
            CarModelForm form = new CarModelForm(null, "", "XV70", "Седан");
            assertEquals(2, validator.validate(form).size());
        }
    }

    @Nested
    @DisplayName("Реестр автомобилей (VIN, год выпуска, пробег)")
    class CarValidation {

        @Test
        @DisplayName("Принимает корректный 17-значный VIN и граничные годы (1950 и 2030)")
        void carFormAcceptsBoundaryYearsAndZeroMileage() {
            CarForm minBoundary = new CarForm("JTNB11HK303012345", 1, "А123ВС159", 1950, 0);
            CarForm maxBoundary = new CarForm("WVWZZZ6RZHY054321", 2, "Е456КХ159", 2030, 500000);
            assertTrue(validator.validate(minBoundary).isEmpty());
            assertTrue(validator.validate(maxBoundary).isEmpty());
        }

        @Test
        @DisplayName("Отклоняет VIN короче и длиннее 17 символов, а также со спецсимволами")
        void carFormRejectsInvalidVinFormats() {
            assertFalse(validator.validate(new CarForm("SHORT16CHARS1234", 1, "А123ВС159", 2020, 1000)).isEmpty());
            assertFalse(validator.validate(new CarForm("TOOLONG18CHARS1234", 1, "А123ВС159", 2020, 1000)).isEmpty());
            assertFalse(validator.validate(new CarForm("JTNB11HK30301234-", 1, "А123ВС159", 2020, 1000)).isEmpty());
        }

        @Test
        @DisplayName("Отклоняет год выпуска вне диапазона 1950..2030 и отрицательный пробег")
        void carFormRejectsOutOfRangeYearAndNegativeMileage() {
            CarForm badLow = new CarForm("JTNB11HK303012345", 1, "А123ВС159", 1949, -1);
            CarForm badHigh = new CarForm("JTNB11HK303012345", 1, "А123ВС159", 2031, 0);
            assertEquals(2, validator.validate(badLow).size());
            assertEquals(1, validator.validate(badHigh).size());
        }
    }

    @Nested
    @DisplayName("Осмотры, категории, нормы износа и запчасти")
    class DomainEntitiesValidation {

        @Test
        @DisplayName("Отклоняет осмотр с отрицательным пробегом и пустым диагностом")
        void inspectionFormRejectsNegativeOdometerAndBlankInspector() {
            CarInspectionForm form = new CarInspectionForm("JTNB11HK303012345", LocalDateTime.now(), -10, " ", "");
            assertEquals(2, validator.validate(form).size());
        }

        @Test
        @DisplayName("Отклоняет категорию без названия и системы автомобиля")
        void categoryFormRejectsBlankValues() {
            PartCategoryForm form = new PartCategoryForm("", "", "Описание");
            assertEquals(2, validator.validate(form).size());
        }

        @Test
        @DisplayName("Проверяет граничные значения норматива износа (0%, 100%, 100.01%, пробег 0)")
        void wearNormChecksBoundaries() {
            assertTrue(validator.validate(new WearNormForm(1, 1, new BigDecimal("0.00"), 1)).isEmpty());
            assertTrue(validator.validate(new WearNormForm(1, 1, new BigDecimal("100.00"), 100000)).isEmpty());
            assertEquals(2, validator.validate(new WearNormForm(1, 1, new BigDecimal("100.01"), 0)).size());
            assertEquals(1, validator.validate(new WearNormForm(1, 1, new BigDecimal("-0.01"), 10000)).size());
        }

        @Test
        @DisplayName("Отклоняет запчасть с отрицательной ценой и отрицательным остатком")
        void partFormRejectsNegativePriceAndStock() {
            PartForm form = new PartForm("ART-1", 1, "Колодки", "TRW", new BigDecimal("-5.00"), -1);
            assertEquals(2, validator.validate(form).size());
        }

        @Test
        @DisplayName("Отклоняет совместимость без запчасти или модели")
        void compatibilityFormRequiresPartAndModel() {
            PartCompatibilityForm form = new PartCompatibilityForm(null, null, true, "");
            assertEquals(2, validator.validate(form).size());
        }

        @Test
        @DisplayName("Проверяет допустимые статусы срочности («Авто», «Норма», «Критическая») и границы износа в дефектовке")
        void defectFormValidatesUrgencyAndWear() {
            assertTrue(validator.validate(new InspectionPartForm(1, 1, new BigDecimal("85.50"), 1, "Критическая")).isEmpty());
            assertTrue(validator.validate(new InspectionPartForm(1, 1, new BigDecimal("0.00"), null, "Авто")).isEmpty());
            assertEquals(2, validator.validate(new InspectionPartForm(1, 1, new BigDecimal("120.50"), null, "Срочно")).size());
        }

        @Test
        @DisplayName("Проверяет форму калькулятора подбора запчастей (включая отрицательный пробег)")
        void selectionFormValidatesInput() {
            assertTrue(validator.validate(new PartSelectionForm(1, 1, new BigDecimal("75.00"), true, true)).isEmpty());
            PartSelectionForm invalid = new PartSelectionForm(null, null, new BigDecimal("105.00"), false, false);
            invalid.setKmSinceReplacement(-100);
            assertEquals(4, validator.validate(invalid).size());
        }
    }
}
