package org.example.carservice.selection;

import org.example.carservice.brand.entity.CarBrand;
import org.example.carservice.car.entity.Car;
import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.compatibility.entity.PartCompatibility;
import org.example.carservice.compatibility.repository.PartCompatibilityRepository;
import org.example.carservice.defect.entity.InspectionPart;
import org.example.carservice.defect.repository.InspectionPartRepository;
import org.example.carservice.inspection.entity.CarInspection;
import org.example.carservice.inspection.service.CarInspectionService;
import org.example.carservice.model.entity.CarModel;
import org.example.carservice.model.service.CarModelService;
import org.example.carservice.part.entity.Part;
import org.example.carservice.part.repository.PartRepository;
import org.example.carservice.selection.dto.InspectionEstimateDto;
import org.example.carservice.selection.dto.PartSelectionForm;
import org.example.carservice.selection.dto.PartSelectionResult;
import org.example.carservice.selection.service.PartSelectionService;
import org.example.carservice.wearnorm.entity.WearNorm;
import org.example.carservice.wearnorm.repository.WearNormRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Комплексные модульные тесты алгоритма подбора автозапчастей по износу
 * и расчёта дефектовочной сметы ремонта ({@link PartSelectionService}).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис подбора запчастей и расчёта сметы (PartSelectionService)")
class PartSelectionServiceTest {

    @Mock
    private CarModelService modelService;
    @Mock
    private PartCategoryService categoryService;
    @Mock
    private CarInspectionService inspectionService;
    @Mock
    private WearNormRepository wearNormRepository;
    @Mock
    private PartCompatibilityRepository compatibilityRepository;
    @Mock
    private InspectionPartRepository inspectionPartRepository;
    @Mock
    private PartRepository partRepository;

    @InjectMocks
    private PartSelectionService service;

    private CarModel camry;
    private PartCategory brakePads;
    private Part oemInStock;
    private Part analogCheaperInStock;
    private Part oemOutOfStock;

    @BeforeEach
    void setUpFixtures() {
        CarBrand toyota = new CarBrand("Toyota", "Япония");
        toyota.setId(1);
        camry = new CarModel(toyota, "Camry", "XV70", "Седан");
        camry.setId(1);

        brakePads = new PartCategory("Тормозные колодки передние", "Тормозная система", null);
        brakePads.setId(1);

        oemInStock = new Part("04465-33480", brakePads, "Колодки Toyota OEM", "Toyota", new BigDecimal("7850.00"), 12);
        oemInStock.setId(1);

        analogCheaperInStock = new Part("GDB3674", brakePads, "Колодки TRW", "TRW", new BigDecimal("4900.00"), 8);
        analogCheaperInStock.setId(2);

        oemOutOfStock = new Part("04465-ZERO", brakePads, "Колодки OEM (нет на складе)", "Toyota", new BigDecimal("6500.00"), 0);
        oemOutOfStock.setId(3);
    }

    @Nested
    @DisplayName("Определение срочности замены по порогам износа")
    class UrgencyThresholdTests {

        @Test
        @DisplayName("0% и ниже 70% от норматива -> «Норма»")
        void returnsNormalBelowPlannedThreshold() {
            BigDecimal norm = new BigDecimal("80.00");
            assertEquals("Норма", service.determineUrgency(new BigDecimal("0.00"), norm));
            assertEquals("Норма", service.determineUrgency(new BigDecimal("55.99"), norm));
        }

        @Test
        @DisplayName("От 70% норматива до предела (не включая предел) -> «Плановая»")
        void returnsPlannedInMiddleBand() {
            BigDecimal norm = new BigDecimal("80.00");
            assertEquals("Плановая", service.determineUrgency(new BigDecimal("56.00"), norm));
            assertEquals("Плановая", service.determineUrgency(new BigDecimal("79.99"), norm));
        }

        @Test
        @DisplayName("Равно нормативу и до 100% -> «Критическая»")
        void returnsCriticalAtOrAboveNorm() {
            BigDecimal norm = new BigDecimal("80.00");
            assertEquals("Критическая", service.determineUrgency(new BigDecimal("80.00"), norm));
            assertEquals("Критическая", service.determineUrgency(new BigDecimal("100.00"), norm));
        }
    }

    @Nested
    @DisplayName("Подбор и сортировка совместимых запчастей")
    class PartSelectionTests {

        @Test
        @DisplayName("Использует норматив из БД и сортирует: в наличии -> OEM -> цена")
        void selectsWithDatabaseNormAndPreferOemOrdering() {
            WearNorm norm = new WearNorm(brakePads, camry, new BigDecimal("75.00"), 40000);
            when(modelService.findById(1)).thenReturn(camry);
            when(categoryService.findById(1)).thenReturn(brakePads);
            when(wearNormRepository.findByCategoryIdAndModelId(1, 1)).thenReturn(Optional.of(norm));
            when(compatibilityRepository.findByModelIdAndPartCategoryId(1, 1)).thenReturn(List.of(
                    new PartCompatibility(oemOutOfStock, camry, true, "Нет в наличии"),
                    new PartCompatibility(analogCheaperInStock, camry, false, "Аналог"),
                    new PartCompatibility(oemInStock, camry, true, "Оригинал")
            ));
            when(partRepository.findByCategoryIdOrderByUnitPriceAsc(1)).thenReturn(List.of(
                    analogCheaperInStock, oemOutOfStock, oemInStock
            ));

            PartSelectionResult result = service.selectParts(
                    new PartSelectionForm(1, 1, new BigDecimal("82.00"), false, true));

            assertTrue(result.normFromDatabase());
            assertEquals("Критическая", result.urgency());
            assertEquals(40000, result.recommendedReplaceKm());
            assertEquals(3, result.recommendedParts().size());
            assertTrue(result.otherCategoryParts().isEmpty());
            assertEquals("04465-33480", result.recommendedParts().get(0).articleOem());
            assertEquals("GDB3674", result.recommendedParts().get(1).articleOem());
            assertEquals("04465-ZERO", result.recommendedParts().get(2).articleOem());
        }

        @Test
        @DisplayName("При отсутствии норматива в БД применяет порог 75%, фильтр onlyInStock и сортировку по цене")
        void fallsBackToDefaultNormAndFiltersOutOfStock() {
            when(modelService.findById(1)).thenReturn(camry);
            when(categoryService.findById(1)).thenReturn(brakePads);
            when(wearNormRepository.findByCategoryIdAndModelId(1, 1)).thenReturn(Optional.empty());
            when(compatibilityRepository.findByModelIdAndPartCategoryId(1, 1)).thenReturn(List.of(
                    new PartCompatibility(oemOutOfStock, camry, true, null),
                    new PartCompatibility(oemInStock, camry, true, null),
                    new PartCompatibility(analogCheaperInStock, camry, false, null)
            ));
            when(partRepository.findByCategoryIdOrderByUnitPriceAsc(1)).thenReturn(List.of());

            PartSelectionResult result = service.selectParts(
                    new PartSelectionForm(1, 1, new BigDecimal("60.00"), true, false));

            assertFalse(result.normFromDatabase());
            assertEquals(PartSelectionService.DEFAULT_MAX_SAFE_WEAR_PCT, result.maxSafeWearPct());
            assertEquals("Плановая", result.urgency());
            assertEquals(2, result.recommendedParts().size());
            assertEquals("GDB3674", result.recommendedParts().get(0).articleOem());
            assertEquals("04465-33480", result.recommendedParts().get(1).articleOem());
        }

        @Test
        @DisplayName("Возвращает непривязанные детали той же категории в otherCategoryParts")
        void returnsUnlinkedPartsFromSameCategory() {
            when(modelService.findById(1)).thenReturn(camry);
            when(categoryService.findById(1)).thenReturn(brakePads);
            when(wearNormRepository.findByCategoryIdAndModelId(1, 1)).thenReturn(Optional.empty());
            when(compatibilityRepository.findByModelIdAndPartCategoryId(1, 1)).thenReturn(List.of());
            when(partRepository.findByCategoryIdOrderByUnitPriceAsc(1)).thenReturn(List.of(analogCheaperInStock));

            PartSelectionResult result = service.selectParts(
                    new PartSelectionForm(1, 1, new BigDecimal("50.00"), false, true));

            assertTrue(result.recommendedParts().isEmpty());
            assertEquals(1, result.otherCategoryParts().size());
            assertEquals("GDB3674", result.otherCategoryParts().get(0).articleOem());
        }
    }

    @Nested
    @DisplayName("Расчёт сметы ремонта по диагностическому осмотру")
    class InspectionEstimateTests {

        @Test
        @DisplayName("Суммирует только критические и плановые позиции, игнорирует «Норма», считает дефицит")
        void calculatesEstimateAccurately() {
            Car car = new Car("JTNB11HK303012345", camry, "А123ВС159", 2020, 84500);
            CarInspection inspection = new CarInspection(
                    car, LocalDateTime.of(2026, 10, 12, 10, 30), 84500, "Смирнов А.П.", "Требуется ремонт");
            inspection.setId(1);

            InspectionPart critInStock = new InspectionPart(inspection, brakePads, new BigDecimal("88.50"), oemInStock, "Критическая");
            critInStock.setId(1);
            InspectionPart plannedOutOfStock = new InspectionPart(inspection, brakePads, new BigDecimal("65.00"), oemOutOfStock, "Плановая");
            plannedOutOfStock.setId(2);
            InspectionPart normalItem = new InspectionPart(inspection, brakePads, new BigDecimal("20.00"), analogCheaperInStock, "Норма");
            normalItem.setId(3);
            InspectionPart critWithoutPart = new InspectionPart(inspection, brakePads, new BigDecimal("95.00"), null, "Критическая");
            critWithoutPart.setId(4);

            when(inspectionService.findById(1)).thenReturn(inspection);
            when(inspectionPartRepository.findByInspectionIdOrderByMeasuredWearPctDesc(1))
                    .thenReturn(List.of(critWithoutPart, critInStock, plannedOutOfStock, normalItem));

            InspectionEstimateDto estimate = service.calculateInspectionEstimate(1);

            assertEquals(4, estimate.totalItems());
            assertEquals(2, estimate.criticalCount());
            assertEquals(1, estimate.plannedCount());
            assertEquals(1, estimate.normalCount());
            assertEquals(1, estimate.missingStockCount());
            assertEquals(new BigDecimal("14350.00"), estimate.totalRepairPartsCost());
            assertEquals(new BigDecimal("7850.00"), estimate.criticalPartsCost());
        }

        @Test
        @DisplayName("Осмотр без записей дефектовки возвращает нулевую смету")
        void emptyInspectionReturnsZeroTotals() {
            Car car = new Car("JTNB11HK303012345", camry, "А123ВС159", 2020, 84500);
            CarInspection inspection = new CarInspection(car, LocalDateTime.now(), 84500, "Иванов И.И.", null);
            inspection.setId(2);

            when(inspectionService.findById(2)).thenReturn(inspection);
            when(inspectionPartRepository.findByInspectionIdOrderByMeasuredWearPctDesc(2)).thenReturn(List.of());

            InspectionEstimateDto estimate = service.calculateInspectionEstimate(2);

            assertEquals(0, estimate.totalItems());
            assertEquals(new BigDecimal("0.00"), estimate.totalRepairPartsCost());
            assertEquals(new BigDecimal("0.00"), estimate.criticalPartsCost());
        }
    }
}
