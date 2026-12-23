package org.example.carservice.selection.model;

import org.example.carservice.category.entity.PartCategory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Режим диагностики узла автомобиля, соответствующий реальной практике автосервиса:
 * <ul>
 *     <li>{@link #LINEAR_WEAR} — измеримый линейный износ в процентах (колодки, тормозные диски, шины);</li>
 *     <li>{@link #BINARY_DEFECT} — оценка факта механической поломки без процентов (стойки стабилизатора, подвеска);</li>
 *     <li>{@link #MILEAGE_INTERVAL} — регламентная замена по пробегу с последней замены (свечи, фильтры, жидкости).</li>
 * </ul>
 */
public enum DiagnosticMode {

    LINEAR_WEAR("Линейный износ (%)", "Для узлов с измеримым износом: колодки, тормозные диски, шины"),
    BINARY_DEFECT("Факт поломки (да / нет)", "Для узлов без линейного износа: стойки стабилизатора, подвеска, пыльники"),
    MILEAGE_INTERVAL("Регламент по пробегу (км)", "Для расходников с заменой по километражу: свечи, фильтры, жидкости");

    private static final List<String> BINARY_KEYWORDS = List.of(
            "стойк", "стабилиз", "шаров", "сайлент", "рычаг",
            "амортиз", "пыльник", "подшипн", "шрус", "наконечник", "тяга"
    );

    private static final List<String> MILEAGE_KEYWORDS = List.of(
            "свеч", "фильтр", "масл", "ремен", "жидкост", "антифриз", "грм"
    );

    private final String displayName;
    private final String hint;

    DiagnosticMode(String displayName, String hint) {
        this.displayName = displayName;
        this.hint = hint;
    }

    /** @return человекочитаемое название режима диагностики */
    public String getDisplayName() {
        return displayName;
    }

    /** @return краткое пояснение для механика */
    public String getHint() {
        return hint;
    }

    /**
     * Автоматически определяет наиболее подходящий способ диагностики по категории узла.
     *
     * @param category категория узла (может быть null)
     * @return рекомендованный режим диагностики
     */
    public static DiagnosticMode detectForCategory(PartCategory category) {
        if (category == null) {
            return LINEAR_WEAR;
        }
        String name = category.getCategoryName() != null
                ? category.getCategoryName().toLowerCase(Locale.ROOT) : "";
        String system = category.getSystemType() != null
                ? category.getSystemType().toLowerCase(Locale.ROOT) : "";

        for (String keyword : BINARY_KEYWORDS) {
            if (name.contains(keyword)) {
                return BINARY_DEFECT;
            }
        }
        if (system.contains("подвеск") || system.contains("рулев") || system.contains("ходова")) {
            return BINARY_DEFECT;
        }

        for (String keyword : MILEAGE_KEYWORDS) {
            if (name.contains(keyword)) {
                return MILEAGE_INTERVAL;
            }
        }

        return LINEAR_WEAR;
    }

    /**
     * Форматирует сохранённое в БД значение {@code measured_wear_pct} в понятный для механика вид
     * с учётом физического смысла категории узла.
     *
     * @param category категория узла
     * @param storedWearPct числовой эквивалент износа/состояния (0..100)
     * @return читаемое описание состояния узла
     */
    public static String formatCondition(PartCategory category, BigDecimal storedWearPct) {
        BigDecimal pct = storedWearPct != null ? storedWearPct : BigDecimal.ZERO;
        DiagnosticMode mode = detectForCategory(category);
        return switch (mode) {
            case BINARY_DEFECT -> {
                if (pct.compareTo(new BigDecimal("80.00")) >= 0) {
                    yield "Дефект / сломан (под замену)";
                }
                if (pct.compareTo(new BigDecimal("40.00")) >= 0) {
                    yield "Начальный люфт / надрыв";
                }
                yield "Исправен (дефектов нет)";
            }
            case MILEAGE_INTERVAL -> "Выработка ресурса " + pct + " % (по пробегу)";
            case LINEAR_WEAR -> pct + " % износа";
        };
    }
}
