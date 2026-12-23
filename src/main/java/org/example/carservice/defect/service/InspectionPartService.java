package org.example.carservice.defect.service;

import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.compatibility.entity.PartCompatibility;
import org.example.carservice.compatibility.repository.PartCompatibilityRepository;
import org.example.carservice.defect.dto.InspectionPartForm;
import org.example.carservice.defect.dto.InspectionPartResponse;
import org.example.carservice.defect.entity.InspectionPart;
import org.example.carservice.defect.repository.InspectionPartRepository;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.inspection.entity.CarInspection;
import org.example.carservice.inspection.service.CarInspectionService;
import org.example.carservice.part.entity.Part;
import org.example.carservice.part.service.PartService;
import org.example.carservice.selection.model.DefectCondition;
import org.example.carservice.selection.model.DiagnosticMode;
import org.example.carservice.selection.service.PartSelectionService;
import org.example.carservice.wearnorm.entity.WearNorm;
import org.example.carservice.wearnorm.repository.WearNormRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Сервис бизнес-логики для дефектовочных ведомостей ({@code inspection_parts}).
 * Поддерживает три режима диагностики, автоматический расчёт срочности замены
 * по нормативам {@code wear_norms} и автоподбор лучшей совместимой запчасти со склада.
 */
@Service
public class InspectionPartService {

    private final InspectionPartRepository repository;
    private final CarInspectionService inspectionService;
    private final PartCategoryService categoryService;
    private final PartService partService;
    private final WearNormRepository wearNormRepository;
    private final PartCompatibilityRepository compatibilityRepository;

    public InspectionPartService(InspectionPartRepository repository,
                                 CarInspectionService inspectionService,
                                 PartCategoryService categoryService,
                                 PartService partService,
                                 WearNormRepository wearNormRepository,
                                 PartCompatibilityRepository compatibilityRepository) {
        this.repository = repository;
        this.inspectionService = inspectionService;
        this.categoryService = categoryService;
        this.partService = partService;
        this.wearNormRepository = wearNormRepository;
        this.compatibilityRepository = compatibilityRepository;
    }

    public List<InspectionPart> findAll() {
        return repository.findAllByOrderByIdDesc();
    }

    public List<InspectionPart> findCritical() {
        return repository.findByReplacementUrgencyOrderByMeasuredWearPctDesc("Критическая");
    }

    public long count() {
        return repository.count();
    }

    public InspectionPart findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Запись дефектовки с ID " + id + " не найдена"));
    }

    @Transactional
    public InspectionPart create(InspectionPartForm form) {
        CarInspection inspection = inspectionService.findById(form.getInspectionId());
        PartCategory category = categoryService.findById(form.getCategoryId());
        ResolvedAssessment assessment = resolveAssessment(form, inspection, category);
        Part recommended = resolveRecommendedPart(form, inspection, category, assessment.urgency());

        return repository.save(new InspectionPart(
                inspection,
                category,
                assessment.wearPct(),
                recommended,
                assessment.urgency()
        ));
    }

    @Transactional
    public InspectionPart update(Integer id, InspectionPartForm form) {
        InspectionPart entity = findById(id);
        CarInspection inspection = inspectionService.findById(form.getInspectionId());
        PartCategory category = categoryService.findById(form.getCategoryId());
        ResolvedAssessment assessment = resolveAssessment(form, inspection, category);
        Part recommended = resolveRecommendedPart(form, inspection, category, assessment.urgency());

        entity.setInspection(inspection);
        entity.setCategory(category);
        entity.setMeasuredWearPct(assessment.wearPct());
        entity.setRecommendedPart(recommended);
        entity.setReplacementUrgency(assessment.urgency());
        return repository.save(entity);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public InspectionPartResponse toResponse(InspectionPart entity) {
        return new InspectionPartResponse(
                entity.getId(),
                entity.getInspection().getId(),
                entity.getInspection().getDisplayLabel(),
                entity.getCategory().getId(),
                entity.getCategory().getCategoryName(),
                entity.getMeasuredWearPct(),
                entity.getRecommendedPart() != null ? entity.getRecommendedPart().getId() : null,
                entity.getRecommendedPart() != null ? entity.getRecommendedPart().getPartName() : null,
                entity.getReplacementUrgency()
        );
    }

    private ResolvedAssessment resolveAssessment(InspectionPartForm form,
                                                 CarInspection inspection,
                                                 PartCategory category) {
        Integer modelId = inspection.getCar().getModel().getId();
        Optional<WearNorm> normOpt = wearNormRepository.findByCategoryIdAndModelId(category.getId(), modelId);
        BigDecimal maxSafeWear = normOpt.map(WearNorm::getMaxSafeWearPct)
                .orElse(PartSelectionService.DEFAULT_MAX_SAFE_WEAR_PCT);
        int replaceKm = normOpt.map(WearNorm::getRecommendedReplaceKm)
                .orElse(PartSelectionService.DEFAULT_REPLACE_KM);

        DiagnosticMode mode = form.getDiagnosticMode() != null
                ? form.getDiagnosticMode()
                : DiagnosticMode.LINEAR_WEAR;

        BigDecimal wearPct;
        String autoUrgency;

        switch (mode) {
            case BINARY_DEFECT -> {
                DefectCondition condition = form.getDefectCondition() != null
                        ? form.getDefectCondition()
                        : DefectCondition.BROKEN;
                wearPct = condition.getWearEquivalent();
                autoUrgency = condition.getUrgency();
            }
            case MILEAGE_INTERVAL -> {
                int km = form.getKmSinceReplacement() != null ? Math.max(0, form.getKmSinceReplacement()) : 0;
                wearPct = calculateMileagePct(km, replaceKm);
                autoUrgency = determineMileageUrgency(km, replaceKm);
            }
            default -> {
                wearPct = form.getMeasuredWearPct() != null
                        ? form.getMeasuredWearPct().setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                autoUrgency = determineLinearUrgency(wearPct, maxSafeWear);
            }
        }

        String requested = form.getReplacementUrgency();
        String finalUrgency = (requested == null || requested.isBlank() || "Авто".equals(requested))
                ? autoUrgency
                : requested;

        return new ResolvedAssessment(wearPct, finalUrgency);
    }

    private Part resolveRecommendedPart(InspectionPartForm form,
                                        CarInspection inspection,
                                        PartCategory category,
                                        String finalUrgency) {
        if (form.getRecommendedPartId() != null) {
            return partService.findById(form.getRecommendedPartId());
        }
        // Автоподбор лучшей совместимой запчасти, если требуется замена и мастер не выбрал деталь вручную
        if (!"Критическая".equals(finalUrgency) && !"Плановая".equals(finalUrgency)) {
            return null;
        }
        Integer modelId = inspection.getCar().getModel().getId();
        List<PartCompatibility> compatibilities = compatibilityRepository
                .findByModelIdAndPartCategoryId(modelId, category.getId());
        return compatibilities.stream()
                .sorted(Comparator
                        .comparing((PartCompatibility c) -> c.getPart().getStockQuantity() != null && c.getPart().getStockQuantity() > 0).reversed()
                        .thenComparing(Comparator.comparing((PartCompatibility c) -> Boolean.TRUE.equals(c.getIsOem())).reversed())
                        .thenComparing(c -> c.getPart().getUnitPrice()))
                .map(PartCompatibility::getPart)
                .findFirst()
                .orElse(null);
    }

    private BigDecimal calculateMileagePct(int km, int replaceKm) {
        if (km <= 0 || replaceKm <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal hundred = new BigDecimal("100.00");
        BigDecimal pct = BigDecimal.valueOf(km)
                .multiply(hundred)
                .divide(BigDecimal.valueOf(replaceKm), 2, RoundingMode.HALF_UP);
        return pct.compareTo(hundred) > 0 ? hundred : pct;
    }

    private String determineMileageUrgency(int km, int replaceKm) {
        if (km >= replaceKm) {
            return "Критическая";
        }
        BigDecimal plannedKm = BigDecimal.valueOf(replaceKm).multiply(new BigDecimal("0.80"));
        if (BigDecimal.valueOf(km).compareTo(plannedKm) >= 0) {
            return "Плановая";
        }
        return "Норма";
    }

    private String determineLinearUrgency(BigDecimal wearPct, BigDecimal maxSafeWear) {
        if (wearPct.compareTo(maxSafeWear) >= 0) {
            return "Критическая";
        }
        BigDecimal planned = maxSafeWear.multiply(new BigDecimal("0.70")).setScale(2, RoundingMode.HALF_UP);
        if (wearPct.compareTo(planned) >= 0) {
            return "Плановая";
        }
        return "Норма";
    }

    private record ResolvedAssessment(BigDecimal wearPct, String urgency) {
    }
}
