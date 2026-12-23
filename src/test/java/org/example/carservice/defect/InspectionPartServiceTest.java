package org.example.carservice.defect;

import org.example.carservice.brand.entity.CarBrand;
import org.example.carservice.car.entity.Car;
import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.compatibility.entity.PartCompatibility;
import org.example.carservice.compatibility.repository.PartCompatibilityRepository;
import org.example.carservice.defect.dto.InspectionPartForm;
import org.example.carservice.defect.entity.InspectionPart;
import org.example.carservice.defect.repository.InspectionPartRepository;
import org.example.carservice.defect.service.InspectionPartService;
import org.example.carservice.inspection.entity.CarInspection;
import org.example.carservice.inspection.service.CarInspectionService;
import org.example.carservice.model.entity.CarModel;
import org.example.carservice.part.entity.Part;
import org.example.carservice.part.service.PartService;
import org.example.carservice.selection.model.DefectCondition;
import org.example.carservice.selection.model.DiagnosticMode;
import org.example.carservice.wearnorm.entity.WearNorm;
import org.example.carservice.wearnorm.repository.WearNormRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Модульные тесты сервиса дефектовочной ведомости ({@link InspectionPartService}):
 * авторасчёт срочности по 3 режимам, автоподбор запчасти и ручное переопределение.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис дефектовки (InspectionPartService)")
class InspectionPartServiceTest {

    @Mock
    private InspectionPartRepository repository;
    @Mock
    private CarInspectionService inspectionService;
    @Mock
    private PartCategoryService categoryService;
    @Mock
    private PartService partService;
    @Mock
    private WearNormRepository wearNormRepository;
    @Mock
    private PartCompatibilityRepository compatibilityRepository;

    @InjectMocks
    private InspectionPartService service;

    private CarModel vesta;
    private CarInspection inspection;
    private PartCategory stabilizerLinks;
    private PartCategory sparkPlugs;
    private Part stabilizerPart;

    @BeforeEach
    void setUp() {
        CarBrand lada = new CarBrand("Lada", "Россия");
        lada.setId(3);
        vesta = new CarModel(lada, "Vesta", "NG", "Универсал");
        vesta.setId(4);
        Car car = new Car("XTAGFL110NY198765", vesta, "М789ОР159", 2023, 32400);
        inspection = new CarInspection(car, LocalDateTime.now(), 32400, "Смирнов А.П.", "Стук подвески");
        inspection.setId(3);

        stabilizerLinks = new PartCategory("Стойки стабилизатора", "Подвеска", null);
        stabilizerLinks.setId(3);

        sparkPlugs = new PartCategory("Свечи зажигания", "Двигатель", null);
        sparkPlugs.setId(4);

        stabilizerPart = new Part("8450032650", stabilizerLinks, "Стойка Vesta", "Lada", new BigDecimal("1450.00"), 25);
        stabilizerPart.setId(5);
    }

    @Test
    @DisplayName("Бинарный дефект (сломанная стойка): автоматически ставит 100%, «Критическая» и подбирает запчасть")
    void binaryDefectAutoSetsCriticalAndPicksCompatiblePart() {
        when(inspectionService.findById(3)).thenReturn(inspection);
        when(categoryService.findById(3)).thenReturn(stabilizerLinks);
        when(wearNormRepository.findByCategoryIdAndModelId(3, 4)).thenReturn(Optional.empty());
        when(compatibilityRepository.findByModelIdAndPartCategoryId(4, 3))
                .thenReturn(List.of(new PartCompatibility(stabilizerPart, vesta, true, "Штатная")));
        when(repository.save(any(InspectionPart.class))).thenAnswer(inv -> inv.getArgument(0));

        InspectionPartForm form = new InspectionPartForm();
        form.setInspectionId(3);
        form.setCategoryId(3);
        form.setDiagnosticMode(DiagnosticMode.BINARY_DEFECT);
        form.setDefectCondition(DefectCondition.BROKEN);
        form.setReplacementUrgency("Авто");

        InspectionPart saved = service.create(form);

        assertEquals(new BigDecimal("100.00"), saved.getMeasuredWearPct());
        assertEquals("Критическая", saved.getReplacementUrgency());
        assertNotNull(saved.getRecommendedPart());
        assertEquals("8450032650", saved.getRecommendedPart().getArticleOem());
    }

    @Test
    @DisplayName("Регламент по пробегу: 51 000 км при норме 60 000 км -> 85.00% и «Плановая»")
    void mileageModeCalculatesWearAndPlannedUrgency() {
        when(inspectionService.findById(3)).thenReturn(inspection);
        when(categoryService.findById(4)).thenReturn(sparkPlugs);
        when(wearNormRepository.findByCategoryIdAndModelId(4, 4))
                .thenReturn(Optional.of(new WearNorm(sparkPlugs, vesta, new BigDecimal("80.00"), 60000)));
        when(compatibilityRepository.findByModelIdAndPartCategoryId(4, 4)).thenReturn(List.of());
        when(repository.save(any(InspectionPart.class))).thenAnswer(inv -> inv.getArgument(0));

        InspectionPartForm form = new InspectionPartForm();
        form.setInspectionId(3);
        form.setCategoryId(4);
        form.setDiagnosticMode(DiagnosticMode.MILEAGE_INTERVAL);
        form.setKmSinceReplacement(51000);
        form.setReplacementUrgency("Авто");

        InspectionPart saved = service.create(form);

        assertEquals(new BigDecimal("85.00"), saved.getMeasuredWearPct());
        assertEquals("Плановая", saved.getReplacementUrgency());
    }

    @Test
    @DisplayName("Ручное переопределение срочности мастером сохраняется даже при малом линейном износе")
    void respectsManualUrgencyOverrideByMechanic() {
        when(inspectionService.findById(3)).thenReturn(inspection);
        when(categoryService.findById(3)).thenReturn(stabilizerLinks);
        when(wearNormRepository.findByCategoryIdAndModelId(3, 4)).thenReturn(Optional.empty());
        when(compatibilityRepository.findByModelIdAndPartCategoryId(4, 3)).thenReturn(List.of());
        when(repository.save(any(InspectionPart.class))).thenAnswer(inv -> inv.getArgument(0));

        InspectionPartForm form = new InspectionPartForm(3, 3, new BigDecimal("15.00"), null, "Критическая");
        form.setDiagnosticMode(DiagnosticMode.LINEAR_WEAR);

        InspectionPart saved = service.create(form);

        assertEquals(new BigDecimal("15.00"), saved.getMeasuredWearPct());
        assertEquals("Критическая", saved.getReplacementUrgency());
    }
}
