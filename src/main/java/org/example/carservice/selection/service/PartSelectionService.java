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
import org.example.carservice.selection.model.DefectCondition;
import org.example.carservice.selection.model.DiagnosticMode;
import org.example.carservice.wearnorm.entity.WearNorm;
import org.example.carservice.wearnorm.repository.WearNormRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Прикладной сервис диагностики узлов, автоматизированного подбора автозапчастей
 * и расчёта дефектовочной сметы ремонта.
 * Поддерживает три реальных способа оценки узла: линейный износ (%),
 * механический дефект (да/нет) и регламентный пробег (км).
 */
@Service
public class PartSelectionService {

    /** Стандартный порог безопасного износа (%), используемый при отсутствии записи в {@code wear_norms}. */
    public static final BigDecimal DEFAULT_MAX_SAFE_WEAR_PCT = new BigDecimal("75.00");

    /** Стандартный интервал регламентной замены (км), если в {@code wear_norms} запись отсутствует. */
    public static final int DEFAULT_REPLACE_KM = 40_000;

    /** Доля от предельного порога линейного износа, начиная с которой рекомендуется плановая замена (70%). */
    private static final BigDecimal PLANNED_WEAR_RATIO = new BigDecimal("0.70");

    /** Доля от регламентного пробега, начиная с которой рекомендуется плановая замена (80%). */
    private static final BigDecimal PLANNED_MILEAGE_RATIO = new BigDecimal("0.80");

    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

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
     * Определяет уровень срочности замены узла при линейном износе.
     *
     * @param measuredWearPct измеренный процент износа (0..100)
     * @param maxSafeWearPct предельно допустимый безопасный износ (%)
     * @return {@code "Критическая"}, {@code "Плановая"} или {@code "Норма"}
     */
    public String determineUrgency(BigDecimal measuredWearPct, BigDecimal maxSafeWearPct) {
        if (measuredWearPct.compareTo(maxSafeWearPct) >= 0) {
            return "Критическая";
        }
        BigDecimal plannedThreshold = maxSafeWearPct.multiply(PLANNED_WEAR_RATIO)
                .setScale(2, RoundingMode.HALF_UP);
        if (measuredWearPct.compareTo(plannedThreshold) >= 0) {
            return "Плановая";
        }
        return "Норма";
    }

    /**
     * Рассчитывает выработку ресурса (0..100%) по пройденному пробегу относительно регламента замены.
     *
     * @param kmSinceReplacement пробег с последней замены (км)
     * @param recommendedReplaceKm регламентный интервал замены (км)
     * @return процент выработки ресурса, ограниченный сверху 100.00%
     */
    public BigDecimal calculateMileageWearPct(int kmSinceReplacement, int recommendedReplaceKm) {
        if (kmSinceReplacement <= 0 || recommendedReplaceKm <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal pct = BigDecimal.valueOf(kmSinceReplacement)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(recommendedReplaceKm), 2, RoundingMode.HALF_UP);
        return pct.compareTo(HUNDRED) > 0 ? HUNDRED : pct;
    }

    /**
     * Определяет срочность замены расходника по пробегу с последней замены.
     *
     * @param kmSinceReplacement пробег с последней замены (км)
     * @param recommendedReplaceKm регламентный пробег замены (км)
     * @return {@code "Критическая"}, {@code "Плановая"} или {@code "Норма"}
     */
    public String determineMileageUrgency(int kmSinceReplacement, int recommendedReplaceKm) {
        if (kmSinceReplacement >= recommendedReplaceKm) {
            return "Критическая";
        }
        BigDecimal plannedKm = BigDecimal.valueOf(recommendedReplaceKm)
                .multiply(PLANNED_MILEAGE_RATIO);
        if (BigDecimal.valueOf(kmSinceReplacement).compareTo(plannedKm) >= 0) {
            return "Плановая";
        }
        return "Норма";
    }

    /**
     * Подбирает совместимые запчасти для указанной модели автомобиля, категории узла и результатов диагностики.
     */
    public PartSelectionResult selectParts(PartSelectionForm form) {
        CarModel model = modelService.findById(form.getModelId());
        PartCategory category = categoryService.findById(form.getCategoryId());

        Optional<WearNorm> normOpt = wearNormRepository
                .findByCategoryIdAndModelId(category.getId(), model.getId());

        BigDecimal maxSafeWear = normOpt.map(WearNorm::getMaxSafeWearPct)
                .orElse(DEFAULT_MAX_SAFE_WEAR_PCT);
        int replaceKm = normOpt.map(WearNorm::getRecommendedReplaceKm)
                .orElse(DEFAULT_REPLACE_KM);

        DiagnosticMode mode = form.getDiagnosticMode() != null
                ? form.getDiagnosticMode()
                : DiagnosticMode.detectForCategory(category);

        BigDecimal effectiveWearPct;
        String urgency;
        String diagnosticSummary;
        String verdictMessage;

        switch (mode) {
            case BINARY_DEFECT -> {
                DefectCondition condition = form.getDefectCondition() != null
                        ? form.getDefectCondition()
                        : DefectCondition.BROKEN;
                effectiveWearPct = condition.getWearEquivalent();
                urgency = condition.getUrgency();
                diagnosticSummary = "Проверка дефекта (без %): " + condition.getLabel();
                verdictMessage = switch (condition) {
                    case BROKEN -> "Выявлена механическая неисправность узла (люфт, стук, течь или разрушение). Требуется немедленная замена.";
                    case MINOR_DEFECT -> "Зафиксирован начальный механический дефект. Рекомендуется плановая замена при ближайшем ТО.";
                    case OK -> "Механических дефектов не обнаружено. Узел исправен, замена не требуется.";
                };
            }
            case MILEAGE_INTERVAL -> {
                int km = form.getKmSinceReplacement() != null ? Math.max(0, form.getKmSinceReplacement()) : 0;
                effectiveWearPct = calculateMileageWearPct(km, replaceKm);
                urgency = determineMileageUrgency(km, replaceKm);
                diagnosticSummary = "Регламент по пробегу: " + km + " км из " + replaceKm + " км (выработка " + effectiveWearPct + "%)";
                verdictMessage = switch (urgency) {
                    case "Критическая" -> "Пробег с последней замены (" + km + " км) достиг или превысил регламент (" + replaceKm + " км). Требуется замена расходника.";
                    case "Плановая" -> "Пробег (" + km + " км) превышает 80% от регламента (" + replaceKm + " км). Рекомендуется плановая замена.";
                    default -> "Пробег (" + km + " км) в пределах регламента (" + replaceKm + " км). Замена пока не требуется.";
                };
            }
            default -> {
                effectiveWearPct = form.getMeasuredWearPct() != null
                        ? form.getMeasuredWearPct().setScale(2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                urgency = determineUrgency(effectiveWearPct, maxSafeWear);
                diagnosticSummary = "Линейный износ: " + effectiveWearPct + "% при пороге " + maxSafeWear + "%";
                verdictMessage = buildLinearVerdictMessage(urgency, effectiveWearPct, maxSafeWear);
            }
        }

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
                mode,
                diagnosticSummary,
                effectiveWearPct,
                maxSafeWear,
                normOpt.map(WearNorm::getRecommendedReplaceKm).orElse(replaceKm),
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
                    record.getConditionDisplay(),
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

    private String buildLinearVerdictMessage(String urgency, BigDecimal wearPct, BigDecimal maxSafeWear) {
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
