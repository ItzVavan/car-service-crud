package org.example.carservice.selection.service;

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
import org.example.carservice.selection.dto.*;
import org.example.carservice.wearnorm.entity.WearNorm;
import org.example.carservice.wearnorm.repository.WearNormRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Прикладной сервис автоматизированного подбора автозапчастей по модели ТС и степени износа,
 * а также расчёта стоимости ремонта по дефектовочной ведомости осмотра.
 */
@Service
public class PartSelectionService {

    /** Стандартный порог безопасного износа (%), используемый при отсутствии записи в {@code wear_norms}. */
    public static final BigDecimal DEFAULT_MAX_SAFE_WEAR_PCT = new BigDecimal("75.00");

    /** Доля от предельного порога, начиная с которой рекомендуется плановая замена (70%). */
    private static final BigDecimal PLANNED_THRESHOLD_RATIO = new BigDecimal("0.70");

    private final CarModelService modelService;
    private final PartCategoryService categoryService;
    private final CarInspectionService inspectionService;
    private final WearNormRepository wearNormRepository;
    private final PartCompatibilityRepository compatibilityRepository;
    private final InspectionPartRepository inspectionPartRepository;
    private final PartRepository partRepository;

    public PartSelectionService(CarModelService modelService,
                                PartCategoryService categoryService,
                                CarInspectionService inspectionService,
                                WearNormRepository wearNormRepository,
                                PartCompatibilityRepository compatibilityRepository,
                                InspectionPartRepository inspectionPartRepository,
                                PartRepository partRepository) {
        this.modelService = modelService;
        this.categoryService = categoryService;
        this.inspectionService = inspectionService;
        this.wearNormRepository = wearNormRepository;
        this.compatibilityRepository = compatibilityRepository;
        this.inspectionPartRepository = inspectionPartRepository;
        this.partRepository = partRepository;
    }

    /**
     * Определяет уровень срочности замены узла на основе измеренного износа и норматива.
     */
    public String determineUrgency(BigDecimal measuredWearPct, BigDecimal maxSafeWearPct) {
        if (measuredWearPct.compareTo(maxSafeWearPct) >= 0) {
            return "Критическая";
        }
        BigDecimal plannedThreshold = maxSafeWearPct.multiply(PLANNED_THRESHOLD_RATIO)
                .setScale(2, RoundingMode.HALF_UP);
        if (measuredWearPct.compareTo(plannedThreshold) >= 0) {
            return "Плановая";
        }
        return "Норма";
    }

    /**
     * Подбирает совместимые запчасти для указанной модели автомобиля, категории узла и износа.
     */
    public PartSelectionResult selectParts(PartSelectionForm form) {
        CarModel model = modelService.findById(form.getModelId());
        PartCategory category = categoryService.findById(form.getCategoryId());

        Optional<WearNorm> normOpt = wearNormRepository
                .findByCategoryIdAndModelId(category.getId(), model.getId());

        BigDecimal maxSafeWear = normOpt.map(WearNorm::getMaxSafeWearPct)
                .orElse(DEFAULT_MAX_SAFE_WEAR_PCT);
        Integer replaceKm = normOpt.map(WearNorm::getRecommendedReplaceKm).orElse(null);

        String urgency = determineUrgency(form.getMeasuredWearPct(), maxSafeWear);
        String verdictMessage = buildVerdictMessage(urgency, form.getMeasuredWearPct(), maxSafeWear);

        Comparator<RecommendedPartDto> comparator = Comparator
                .comparing(RecommendedPartDto::inStock).reversed();
        if (form.isPreferOem()) {
            comparator = comparator.thenComparing(
                    Comparator.comparing(RecommendedPartDto::isOem).reversed());
        }
        comparator = comparator
                .thenComparing(RecommendedPartDto::unitPrice)
                .thenComparing(RecommendedPartDto::articleOem);

        List<PartCompatibility> compatibilities = compatibilityRepository
                .findByModelIdAndPartCategoryId(model.getId(), category.getId());

        List<RecommendedPartDto> parts = compatibilities.stream()
                .map(this::toRecommendedPartDto)
                .filter(dto -> !form.isOnlyInStock() || dto.inStock())
                .sorted(comparator)
                .toList();

        Set<Integer> matchedPartIds = parts.stream()
                .map(RecommendedPartDto::partId)
                .collect(Collectors.toSet());

        List<RecommendedPartDto> otherCategoryParts = partRepository
                .findByCategoryIdOrderByUnitPriceAsc(category.getId()).stream()
                .filter(p -> !matchedPartIds.contains(p.getId()))
                .map(p -> {
                    int stock = p.getStockQuantity() != null ? p.getStockQuantity() : 0;
                    return new RecommendedPartDto(
                            p.getId(),
                            p.getArticleOem(),
                            p.getPartName(),
                            p.getManufacturerBrand(),
                            p.getUnitPrice(),
                            stock,
                            false,
                            "Не привязана к этой модели в part_compatibility",
                            stock > 0
                    );
                })
                .filter(dto -> !form.isOnlyInStock() || dto.inStock())
                .toList();

        return new PartSelectionResult(
                model.getId(),
                model.getDisplayName(),
                category.getId(),
                category.getCategoryName(),
                form.getMeasuredWearPct(),
                maxSafeWear,
                replaceKm,
                normOpt.isPresent(),
                urgency,
                verdictMessage,
                parts,
                otherCategoryParts
        );
    }

    /**
     * Рассчитывает смету стоимости рекомендованных запчастей по выбранному диагностическому осмотру.
     */
    public InspectionEstimateDto calculateInspectionEstimate(Integer inspectionId) {
        CarInspection inspection = inspectionService.findById(inspectionId);
        List<InspectionPart> records = inspectionPartRepository
                .findByInspectionIdOrderByMeasuredWearPctDesc(inspectionId);

        int criticalCount = 0;
        int plannedCount = 0;
        int normalCount = 0;
        int missingStockCount = 0;
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal criticalCost = BigDecimal.ZERO;

        List<InspectionEstimateItemDto> items = new ArrayList<>();

        for (InspectionPart record : records) {
            String urgency = record.getReplacementUrgency();
            boolean isCritical = "Критическая".equals(urgency);
            boolean isPlanned = "Плановая".equals(urgency);
            boolean needsReplacement = isCritical || isPlanned;

            if (isCritical) {
                criticalCount++;
            } else if (isPlanned) {
                plannedCount++;
            } else {
                normalCount++;
            }

            Part part = record.getRecommendedPart();
            BigDecimal price = part != null ? part.getUnitPrice() : BigDecimal.ZERO;
            boolean inStock = part != null && part.getStockQuantity() != null && part.getStockQuantity() > 0;
            String partLabel = part != null ? part.getDisplayLabel() : "Запчасть не назначена";

            if (needsReplacement && part != null) {
                totalCost = totalCost.add(price);
                if (isCritical) {
                    criticalCost = criticalCost.add(price);
                }
                if (!inStock) {
                    missingStockCount++;
                }
            }

            items.add(new InspectionEstimateItemDto(
                    record.getId(),
                    record.getCategory().getCategoryName(),
                    record.getMeasuredWearPct(),
                    urgency,
                    partLabel,
                    price,
                    inStock,
                    needsReplacement && part != null
            ));
        }

        return new InspectionEstimateDto(
                inspection.getId(),
                inspection.getDisplayLabel(),
                inspection.getCar().getModel().getDisplayName() + " (" + inspection.getCar().getLicensePlate() + ")",
                inspection.getInspectorFio(),
                records.size(),
                criticalCount,
                plannedCount,
                normalCount,
                missingStockCount,
                totalCost.setScale(2, RoundingMode.HALF_UP),
                criticalCost.setScale(2, RoundingMode.HALF_UP),
                items
        );
    }

    private RecommendedPartDto toRecommendedPartDto(PartCompatibility compatibility) {
        Part part = compatibility.getPart();
        int stock = part.getStockQuantity() != null ? part.getStockQuantity() : 0;
        return new RecommendedPartDto(
                part.getId(),
                part.getArticleOem(),
                part.getPartName(),
                part.getManufacturerBrand(),
                part.getUnitPrice(),
                stock,
                Boolean.TRUE.equals(compatibility.getIsOem()),
                compatibility.getInstallationNotes(),
                stock > 0
        );
    }

    private String buildVerdictMessage(String urgency, BigDecimal wearPct, BigDecimal maxSafeWear) {
        return switch (urgency) {
            case "Критическая" -> "Износ (" + wearPct + "%) достиг или превысил предел безопасности ("
                    + maxSafeWear + "%). Требуется немедленная замена узла.";
            case "Плановая" -> "Износ (" + wearPct + "%) приближается к нормативу ("
                    + maxSafeWear + "%). Рекомендуется плановая замена при ближайшем ТО.";
            default -> "Износ (" + wearPct + "%) находится в допустимых пределах (норма до "
                    + maxSafeWear + "%). Замена не требуется.";
        };
    }
}
